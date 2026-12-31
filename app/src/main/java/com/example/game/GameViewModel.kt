package com.example.game

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.MitamaDatabase
import com.example.data.MitamaRepository
import com.example.data.PlayerProfileEntity
import com.example.data.serializeMapBestWaves
import com.example.data.serializePermBuffs
import com.example.data.serializeCarrotOutfitDuplicates
import com.example.data.serializeSkinDuplicates
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.random.Random

enum class HubTab(val label: String) {
    STORY("主线剧情"),
    GACHA("幸运扭蛋"),
    SHOP("兑换商店"),
    RECHARGE("模拟充钱"),
    WARDROBE("萝卜衣柜"),
    SKINS("炮塔外观"),
    ACHIEVEMENTS("成就堂")
}

data class UiControlState(
    val screen: AppScreen = AppScreen.TITLE,
    val selectedBuildType: TowerType? = null,
    val pendingBuildTile: Pair<Int, Int>? = null,
    val selectedCategory: TowerCategory = TowerCategory.ATTACK,
    val selectedTowerId: String? = null,
    val shrineTargetTowerId: String? = null,
    val selectedSoulId: String? = null,
    val showRelicSheet: Boolean = false,
    val showCodexSheet: Boolean = false,
    val toastMessage: String? = null,
    val soulFilterSet: MitamaSet? = null,
    val soulFilterSlot: Int? = null,
    val hubTab: HubTab = HubTab.GACHA,
    val hubReturnScreen: AppScreen = AppScreen.TITLE,
    val gachaResults: List<GachaPullResult> = emptyList(),
    val gachaResultsTitle: String? = null,
    val gachaResultsShowPullAgain: Boolean = true,
    val gachaResultsIsOutfitPool: Boolean = false,
    val bgmEnabled: Boolean = true,
    val sfxEnabled: Boolean = true,
    val showStoryIntro: Boolean = false,
    val autoCraftEnabled: Boolean = true,
    val evolutionDialogTowerId: String? = null,
    val selectedDifficulty: DifficultyMode = DifficultyMode.STANDARD,
    val lastRechargeReceipt: SimulatedRechargeReceipt? = null
)

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = MitamaRepository(MitamaDatabase.getInstance(application))
    val audioEngine = GameAudioEngine(application)

    val soulsFlow: StateFlow<List<MitamaSoul>> = repository.soulsFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val profileFlow: StateFlow<PlayerProfileEntity> = repository.profileFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, PlayerProfileEntity())

    private val _ui = MutableStateFlow(UiControlState())
    val ui: StateFlow<UiControlState> = _ui.asStateFlow()

    private val _equippedMap = MutableStateFlow<Map<String, Map<Int, String>>>(emptyMap())
    val equippedMap: StateFlow<Map<String, Map<Int, String>>> = _equippedMap.asStateFlow()

    val engine: GameEngine = GameEngine(
        initialMap = MapDefinitions.SAKURA_GARDEN,
        onSoulDropped = { soul ->
            viewModelScope.launch {
                val fused = saveWithOptionalAutoCraft(listOf(soul))
                val totalNew = if (fused.isNotEmpty()) fused.size else 1
                repository.updateProfile { p ->
                    p.copy(
                        totalSoulsObtained = p.totalSoulsObtained + totalNew,
                        hasEpicOrMythicSoul = p.hasEpicOrMythicSoul ||
                            soul.rarity == MitamaRarity.EPIC ||
                            soul.rarity == MitamaRarity.MYTHIC ||
                            fused.any { !it.set.isComponent }
                    )
                }
                if (fused.isNotEmpty()) {
                    val last = fused.last()
                    val tag = if (last.isRadiant) "光明!" else "自动合成!"
                    showToast("$tag ${last.set.emoji}${last.set.displayName}")
                } else {
                    showToast("获得 ${soul.set.emoji}${soul.set.displayName}")
                }
            }
        },
        onEssenceEarned = { amount ->
            viewModelScope.launch {
                repository.updateProfile { it.copy(soulEssence = it.soulEssence + amount) }
            }
        },
        onMagatamaEarned = { amount ->
            viewModelScope.launch {
                repository.updateProfile { it.copy(magatama = it.magatama + amount) }
            }
        },
        onBossDefeated = {
            viewModelScope.launch {
                repository.updateProfile { p ->
                    p.copy(
                        bossesDefeated = p.bossesDefeated + 1,
                        runeDust = p.runeDust + 15
                    )
                }
                grantFreePulls(
                    count = 1,
                    showPopup = false,
                    toastPrefix = "👑 首领击破！+15金晶 & 免费1抽"
                )
            }
        },
        onWaveMilestone = { wave, kills ->
            val activeMapId = engine.map.id
            val voucherReward = if (engine.difficulty == DifficultyMode.INFERNO) {
                SimulatedRechargeCatalog.WAVE_CLEAR_REWARD_TICKETS
            } else 0
            viewModelScope.launch {
                repository.updateProfile { p ->
                    p.copy(
                        totalKills = maxOf(p.totalKills, kills),
                        rechargeVoucherBalance = p.rechargeVoucherBalance + voucherReward
                    )
                }
                if (voucherReward > 0) showToast("🔥 炼狱通关奖励：+${voucherReward}充值券")
                if (wave > 0 && wave % 20 == 0) {
                    val radiantItem = MitamaGenerator.generate(
                        wave = wave,
                        forcedSet = MitamaSet.COMPLETED.random(),
                        forcedRarity = MitamaRarity.MYTHIC
                    )
                    grantFreePulls(
                        count = 5,
                        bonusItem = radiantItem,
                        showPopup = true,
                        popupTitle = "🎁 第${wave}波大奖！光明成装 + 免费5抽",
                        toastPrefix = "🎁 第${wave}波大奖！"
                    )
                }
            }
        },
        onRunEnded = { wave, kills ->
            val activeMapId = engine.map.id
            viewModelScope.launch {
                repository.updateProfile { profile ->
                    val mapWaves = profile.mapBestWaves().toMutableMap()
                    mapWaves[activeMapId] = maxOf(mapWaves[activeMapId] ?: 0, wave)
                    profile.copy(
                        bestWave = maxOf(profile.bestWave, wave),
                        totalKills = profile.totalKills + kills,
                        runsPlayed = profile.runsPlayed + 1,
                        mapBestWavesSerialized = serializeMapBestWaves(mapWaves)
                    )
                }
            }
        },
        onKillMilestone = { kills ->
            viewModelScope.launch {
                repository.updateProfile { p ->
                    p.copy(
                        magatama = p.magatama + 50,
                        runeDust = p.runeDust + 25
                    )
                }
                showToast("🎉 ${kills}杀奖励！+50钻石 +25金晶")
            }
        },
        onTreasureBunnyDefeated = {
            viewModelScope.launch {
                grantFreePulls(
                    count = 1,
                    showPopup = false,
                    toastPrefix = "🎁 击破宝箱兔！免费1抽"
                )
            }
        }
    )

    private val _snapshot = MutableStateFlow(engine.snapshot())
    val snapshot: StateFlow<GameSnapshot> = _snapshot.asStateFlow()

    @Volatile private var soulByIdCache: Map<String, MitamaSoul> = emptyMap()
    @Volatile private var equippedSoulsCache: Map<String, List<MitamaSoul>> = emptyMap()
    @Volatile private var permBuffLevelsCache: Map<PermBuffId, Int> = emptyMap()

    private fun rebuildEquippedSoulsCache() {
        val byId = soulByIdCache
        val eq = _equippedMap.value
        if (eq.isEmpty() || byId.isEmpty()) {
            equippedSoulsCache = emptyMap()
            return
        }
        equippedSoulsCache = eq.mapValues { (_, slots) ->
            slots.values.mapNotNull { byId[it] }
        }
    }

    init {
        engine.equippedSoulsProvider = { towerId ->
            equippedSoulsCache[towerId] ?: emptyList()
        }
        engine.permBuffLevelsProvider = {
            permBuffLevelsCache
        }
        engine.onSfx = { sfx -> audioEngine.play(sfx) }
        viewModelScope.launch {
            soulsFlow.collect { list ->
                soulByIdCache = list.associateBy { it.id }
                rebuildEquippedSoulsCache()
            }
        }
        viewModelScope.launch {
            _equippedMap.collect {
                rebuildEquippedSoulsCache()
            }
        }
        viewModelScope.launch {
            profileFlow.collect { profile ->
                permBuffLevelsCache = profile.permBuffLevels()
            }
        }
        viewModelScope.launch {
            repository.ensureInitialized(MitamaGenerator.generateStarterSouls())
        }
    }

    fun getEquippedSoulsForTower(towerId: String): List<MitamaSoul> =
        equippedSoulsCache[towerId] ?: emptyList()

    fun stepFrame(dtSeconds: Float) {
        if (_ui.value.screen != AppScreen.BATTLE) return
        val st = engine.status
        if (st == GameStatus.PAUSED || st == GameStatus.GAME_OVER || st == GameStatus.RELIC_PICK) return
        engine.tick(dtSeconds)
        _snapshot.value = engine.snapshot()
    }

    fun navigateToSurvival() {
        _ui.update { it.copy(screen = AppScreen.SURVIVAL) }
    }

    fun navigateToTitle() {
        _ui.update { it.copy(screen = AppScreen.TITLE) }
    }

    fun refreshSnapshot() {
        _snapshot.value = engine.snapshot()
    }

    fun selectMap(mapId: String) {
        viewModelScope.launch {
            repository.updateProfile { it.copy(selectedMapId = mapId) }
        }
    }

    fun selectDifficulty(difficulty: DifficultyMode) {
        _ui.update { it.copy(selectedDifficulty = difficulty) }
        if (difficulty == DifficultyMode.SIEGE) {
            viewModelScope.launch {
                repository.updateProfile { it.copy(selectedMapId = MapDefinitions.CATACLYSM_MARCH.id) }
            }
        }
    }

    fun startNewGame(mapId: String? = null, difficulty: DifficultyMode = _ui.value.selectedDifficulty) {
        val targetId = if (difficulty == DifficultyMode.SIEGE) {
            MapDefinitions.CATACLYSM_MARCH.id
        } else {
            mapId ?: profileFlow.value.selectedMapId
        }
        val mapDef = MapDefinitions.ALL_MAPS.firstOrNull { it.id == targetId } ?: MapDefinitions.SAKURA_GARDEN
        _equippedMap.value = emptyMap()
        val startingGoldenRelics = profileFlow.value.unlockedGoldenRelicIds().mapNotNull { relicId ->
            RelicCatalog.ALL.firstOrNull { it.id == relicId }
        }
        engine.reset(mapDef, difficulty, startingRelics = startingGoldenRelics)
        audioEngine.setTrack(mapDef.theme.bgmTrack)
        when (difficulty) {
            DifficultyMode.SIEGE -> showToast("☠️ 灾厄长征开启！敌军数量+55%，怪物会主动攻击防御塔！")
            DifficultyMode.ZOMBIE -> showToast("☣ 末日尸潮开启！尸群数量+70%，附近丧尸会啃食尸体恢复生命！")
            else -> Unit
        }
        if (startingGoldenRelics.isNotEmpty()) {
            val names = startingGoldenRelics.take(2).joinToString("、") { it.name }
            showToast("✨ 已生效 ${startingGoldenRelics.size} 个金色肉鸽天赋：$names")
        }
        _ui.update {
            it.copy(
                screen = AppScreen.BATTLE,
                selectedDifficulty = difficulty,
                selectedTowerId = null,
                shrineTargetTowerId = null,
                selectedBuildType = null,
                pendingBuildTile = null,
                selectedCategory = TowerCategory.ATTACK,
                showRelicSheet = false,
                showCodexSheet = false,
                showStoryIntro = difficulty != DifficultyMode.ZOMBIE && difficulty != DifficultyMode.SIEGE && StoryCatalog.findForMap(mapDef.id) != null
            )
        }
        refreshSnapshot()
    }

    fun dismissStoryIntro() {
        _ui.update { it.copy(showStoryIntro = false) }
    }

    fun exitToTitle(saveWaveRecord: Boolean) {
        if (saveWaveRecord && engine.wave > 0) {
            val wave = engine.wave
            val activeMapId = engine.map.id
            viewModelScope.launch {
                repository.updateProfile { profile ->
                    val mapWaves = profile.mapBestWaves().toMutableMap()
                    mapWaves[activeMapId] = maxOf(mapWaves[activeMapId] ?: 0, wave)
                    profile.copy(
                        bestWave = maxOf(profile.bestWave, wave),
                        mapBestWavesSerialized = serializeMapBestWaves(mapWaves)
                    )
                }
            }
        }
        goToTitle()
    }

    fun goToTitle() {
        audioEngine.setTrack(BgmTrack.LOBBY)
        _ui.update { it.copy(screen = AppScreen.TITLE, selectedTowerId = null, showStoryIntro = false) }
    }

    fun openShrine(forTowerId: String? = null) {
        audioEngine.setTrack(BgmTrack.LOBBY)
        _ui.update {
            val resolvedTowerId = forTowerId
                ?: it.selectedTowerId
                ?: if (engine.status != GameStatus.GAME_OVER) engine.towers.firstOrNull()?.id else null
            val equippedIds = _equippedMap.value.values.flatMap { m -> m.values }.toSet()
            val defaultSoulId = soulsFlow.value.firstOrNull { s -> s.id !in equippedIds }?.id
                ?: soulsFlow.value.firstOrNull()?.id
            it.copy(
                screen = AppScreen.SHRINE,
                shrineTargetTowerId = resolvedTowerId,
                selectedSoulId = defaultSoulId
            )
        }
    }

    fun closeShrine() {
        val returnScreen = if (engine.status == GameStatus.GAME_OVER || engine.towers.isEmpty() && engine.wave == 1 && engine.status == GameStatus.PREPARING && _ui.value.shrineTargetTowerId == null) {
            AppScreen.TITLE
        } else {
            AppScreen.BATTLE
        }
        audioEngine.setTrack(if (returnScreen == AppScreen.BATTLE) engine.map.theme.bgmTrack else BgmTrack.LOBBY)
        _ui.update { it.copy(screen = returnScreen) }
        refreshSnapshot()
    }

    fun openHub(tab: HubTab) {
        val current = _ui.value.screen
        val backTarget = if (current == AppScreen.HUB) _ui.value.hubReturnScreen else current
        audioEngine.setTrack(BgmTrack.LOBBY)
        _ui.update { it.copy(screen = AppScreen.HUB, hubTab = tab, hubReturnScreen = backTarget) }
    }

    fun selectHubTab(tab: HubTab) {
        _ui.update { it.copy(hubTab = tab) }
    }

    fun closeHub() {
        val dest = _ui.value.hubReturnScreen
        audioEngine.setTrack(if (dest == AppScreen.BATTLE) engine.map.theme.bgmTrack else BgmTrack.LOBBY)
        _ui.update { it.copy(screen = dest) }
        refreshSnapshot()
    }

    fun selectCategory(category: TowerCategory) {
        _ui.update { it.copy(selectedCategory = category, selectedTowerId = null) }
    }

    fun selectBuildType(type: TowerType?) {
        val pending = _ui.value.pendingBuildTile
        // Classic Carrot Fantasy workflow: if player already tapped an empty buildable tile,
        // tapping any tower card immediately builds it right there with zero extra confirmation!
        if (type != null && pending != null && engine.canBuildAt(pending.first, pending.second)) {
            placeTowerAt(type, pending.first, pending.second, keepBuildMode = false)
            return
        }
        _ui.update {
            it.copy(
                selectedBuildType = type,
                selectedTowerId = null,
                pendingBuildTile = if (type == null) null else it.pendingBuildTile
            )
        }
    }

    fun clearPlacement() {
        _ui.update { it.copy(selectedBuildType = null, pendingBuildTile = null, selectedTowerId = null) }
    }

    fun confirmPendingBuild() {
        val type = _ui.value.selectedBuildType ?: return
        val tile = _ui.value.pendingBuildTile ?: return
        placeTowerAt(type, tile.first, tile.second, keepBuildMode = false)
    }

    private fun placeTowerAt(type: TowerType, gx: Int, gy: Int, keepBuildMode: Boolean) {
        if (!engine.canBuildAt(gx, gy)) {
            showToast("这里无法建造炮塔")
            _ui.update { it.copy(pendingBuildTile = null) }
            return
        }
        val placed = engine.placeTower(type, gx, gy)
        if (placed != null) {
            _ui.update {
                it.copy(
                    pendingBuildTile = null,
                    selectedTowerId = null,
                    selectedBuildType = if (keepBuildMode && engine.gold >= type.cost) type else null
                )
            }
            val count = engine.towers.size
            if (count > profileFlow.value.maxTowersBuiltRun) {
                viewModelScope.launch {
                    repository.updateProfile { it.copy(maxTowersBuiltRun = maxOf(it.maxTowersBuiltRun, count)) }
                }
            }
            checkAuraAchievement(placed)
            refreshSnapshot()
        } else {
            showToast("金币不足，需要 ${type.cost} 金")
        }
    }

    fun handleTileTap(gx: Int, gy: Int) {
        val obstacleMsg = engine.tapObstacleAt(gx, gy)
        if (obstacleMsg != null) {
            _ui.update { it.copy(selectedTowerId = null, pendingBuildTile = null) }
            showToast(obstacleMsg)
            refreshSnapshot()
            return
        }

        val existingTower = engine.towers.firstOrNull { it.gx == gx && it.gy == gy }
        if (existingTower != null) {
            _ui.update { it.copy(selectedTowerId = existingTower.id, pendingBuildTile = null) }
            refreshSnapshot()
            return
        }

        val buildType = _ui.value.selectedBuildType
        val canBuild = engine.canBuildAt(gx, gy)
        if (!canBuild) {
            _ui.update { it.copy(selectedTowerId = null, pendingBuildTile = null) }
            val conveyor = engine.map.conveyorTiles[gx to gy]
            if (conveyor != null && buildType == null) {
                showToast(
                    if (conveyor == ConveyorKind.BOOST) "顺风加速带：怪兽经过移速 ×1.85"
                    else "逆流减速带：怪兽经过移速 ×0.62"
                )
            } else {
                showToast("道路/水域/障碍上不能放塔")
            }
            return
        }

        if (buildType != null) {
            // Instant single-tap build with zero two-step confirmation!
            placeTowerAt(buildType, gx, gy, keepBuildMode = false)
        } else {
            // Carrot Fantasy tap-empty-tile-first workflow: highlight tile and prompt tower selection!
            _ui.update { it.copy(selectedTowerId = null, pendingBuildTile = gx to gy) }
            engine.getTerrainAt(gx, gy)?.let { terrain ->
                showToast("${terrain.label} · ${terrain.desc}")
            }
        }
    }

    private fun checkAuraAchievement(tower: TowerInstance) {
        val stacks = engine.towers.maxOfOrNull { engine.computeTowerStats(it).stackedAuraSources } ?: 0
        if (stacks > profileFlow.value.maxAuraStacksEver) {
            viewModelScope.launch {
                repository.updateProfile { it.copy(maxAuraStacksEver = maxOf(it.maxAuraStacksEver, stacks)) }
            }
        }
    }

    fun upgradeSelectedTower() {
        val id = _ui.value.selectedTowerId ?: return
        if (!engine.upgradeTower(id)) {
            showToast("金币不足以继续升级")
        } else {
            val tower = engine.towers.firstOrNull { it.id == id }
            val lv = tower?.level ?: 1
            if (lv > profileFlow.value.maxTowerLevelEver) {
                viewModelScope.launch {
                    repository.updateProfile { it.copy(maxTowerLevelEver = maxOf(it.maxTowerLevelEver, lv)) }
                }
            }
            if (tower != null && tower.canEvolveNow()) {
                _ui.update { it.copy(evolutionDialogTowerId = tower.id) }
            }
        }
        refreshSnapshot()
    }

    fun openEvolutionDialog(towerId: String) {
        _ui.update { it.copy(evolutionDialogTowerId = towerId) }
    }

    fun dismissEvolutionDialog() {
        _ui.update { it.copy(evolutionDialogTowerId = null) }
    }

    fun pickTowerEvolution(towerId: String, evo: TowerEvolution) {
        if (engine.evolveTower(towerId, evo)) {
            audioEngine.play(GameSfx.GACHA_WISH)
            showToast("🎉 进化成功：${evo.emoji} ${evo.displayName}!")
        }
        _ui.update { it.copy(evolutionDialogTowerId = null) }
        refreshSnapshot()
    }

    fun sellSelectedTower() {
        val id = _ui.value.selectedTowerId ?: return
        _equippedMap.update { it - id }
        engine.sellTower(id)
        _ui.update { it.copy(selectedTowerId = null) }
        refreshSnapshot()
    }

    fun cycleSelectedTowerTarget() {
        val id = _ui.value.selectedTowerId ?: return
        engine.cycleTargetMode(id)
        refreshSnapshot()
    }

    fun collectSunAt(wx: Float, wy: Float): Boolean {
        val collected = engine.collectSunAt(wx, wy) ?: return false
        refreshSnapshot()
        showToast("拾取阳光 +${collected} 金币")
        return true
    }

    fun usePlantFoodOnSelectedTower() {
        val id = _ui.value.selectedTowerId ?: return
        if (engine.activatePlantFood(id)) {
            refreshSnapshot()
            showToast("能量豆超载已激活！攻速×2.0 攻击×1.35")
        } else {
            showToast("能量豆不足（击杀精英/首领或开宝箱掉落）")
        }
    }

    fun activateCarrotStorm() {
        val snap = engine.snapshot()
        when {
            snap.stormCharge < 100f ->
                showToast("神雷尚未充能完成（当前 ${snap.stormCharge.toInt()}%，击杀怪兽蓄力）")
            snap.status == GameStatus.PAUSED ->
                showToast("游戏暂停中，恢复战斗后即可释放神雷")
            snap.monsters.isEmpty() && snap.obstacles.none { it.kind == ObstacleKind.BOSS_BLOCK } ->
                showToast("场上暂无怪兽，等怪兽出现再释放神雷！")
            engine.activateCarrotStorm() -> {
                audioEngine.play(GameSfx.SHOOT_BOOM)
                refreshSnapshot()
                showToast("⚡ 萝卜神雷爆发！全屏破盾+重创眩晕")
            }
            else ->
                showToast("当前状态下暂时无法释放神雷")
        }
    }

    fun startNextWave() {
        engine.startNextWave()
        refreshSnapshot()
    }

    fun togglePause() {
        engine.togglePause()
        refreshSnapshot()
    }

    fun cycleSpeed() {
        engine.speedMultiplier = when (engine.speedMultiplier) {
            1 -> 2
            2 -> 3
            else -> 1
        }
        refreshSnapshot()
    }

    fun chooseRelic(relic: RoguelikeRelic) {
        engine.chooseRelic(relic)
        refreshSnapshot()
        showToast("获得祝福：${relic.emoji}${relic.name}")
    }

    fun rerollRelicChoices() {
        val hadFree = engine.relicRerollsLeft > 0
        if (engine.rerollRelicChoices()) {
            refreshSnapshot()
            showToast(if (hadFree) "已免费刷新祝福！" else "消耗 45 金币刷新祝福！")
        } else {
            showToast("刷新次数已用完且金币不足 45 金")
        }
    }

    fun toggleRelicSheet(show: Boolean) {
        _ui.update { it.copy(showRelicSheet = show) }
    }

    fun toggleCodexSheet(show: Boolean) {
        _ui.update { it.copy(showCodexSheet = show) }
    }

    // ---- Gacha / Skins / Achievements Actions ----

    fun performGachaPull(count: Int) {
        val cost = if (count == 10) GachaPool.TEN_COST else GachaPool.SINGLE_COST
        val profile = profileFlow.value
        if (profile.magatama < cost) {
            showToast("钻石不足，需要 $cost 钻石")
            return
        }
        audioEngine.play(GameSfx.GACHA_WISH)

        val results = mutableListOf<GachaPullResult>()
        val newSouls = mutableListOf<MitamaSoul>()
        val ownedSkins = profile.unlockedSkins().toMutableSet()
        val skinDups = profile.skinDuplicates().toMutableMap()
        val buffLevels = profile.permBuffLevels().toMutableMap()
        val goldenRelics = profile.unlockedGoldenRelicIds().toMutableSet()
        var pity = profile.pityCounter
        var refundMagatama = 0
        var refundEssence = 0
        var gotEpic = profile.hasEpicOrMythicSoul
        val waveRef = maxOf(profile.bestWave, engine.wave)

        repeat(count) {
            val res = GachaPool.rollOne(waveRef, pity, ownedSkins, buffLevels, goldenRelics)
            results.add(res)
            if (res.kind == GachaItemKind.GOLDEN_RELIC && res.relic != null) {
                if (res.isDuplicateRefund) {
                    refundMagatama += 100
                    refundEssence += 40
                } else {
                    goldenRelics.add(res.relic.id)
                    gotEpic = true
                    pity = 0
                }
            } else if (res.kind == GachaItemKind.TOWER_SKIN && res.skinId != null) {
                if (res.isDuplicateRefund) {
                    // Store duplicate cosmetic so player can inspect & decompose it for Gold Dust!
                    skinDups[res.skinId] = (skinDups[res.skinId] ?: 0) + 1
                } else {
                    ownedSkins.add(res.skinId)
                    pity = 0
                }
            } else if (res.kind == GachaItemKind.PERM_BUFF && res.buffId != null) {
                if (res.isDuplicateRefund) {
                    refundMagatama += 65
                    refundEssence += 35
                } else {
                    buffLevels[res.buffId] = (buffLevels[res.buffId] ?: 0) + 1
                    pity = 0
                }
            } else if (res.kind == GachaItemKind.MITAMA && res.soul != null) {
                newSouls.add(res.soul)
                if (res.soul.rarity == MitamaRarity.EPIC || res.soul.rarity == MitamaRarity.MYTHIC) {
                    gotEpic = true
                    pity = 0
                } else {
                    pity += 1
                }
            } else {
                pity += 1
            }
        }

        viewModelScope.launch {
            val fused = saveWithOptionalAutoCraft(newSouls)
            repository.updateProfile { p ->
                p.copy(
                    magatama = p.magatama - cost + refundMagatama,
                    soulEssence = p.soulEssence + refundEssence,
                    totalPulls = p.totalPulls + count,
                    pityCounter = pity,
                    unlockedSkinsSerialized = ownedSkins.joinToString(",") { it.name },
                    skinDuplicatesSerialized = serializeSkinDuplicates(skinDups),
                    permBuffsSerialized = serializePermBuffs(buffLevels),
                    unlockedGoldenRelicsSerialized = goldenRelics.joinToString(",") { it.name },
                    hasEpicOrMythicSoul = gotEpic || fused.isNotEmpty(),
                    totalSoulsObtained = p.totalSoulsObtained + newSouls.size
                )
            }
            if (fused.isNotEmpty()) {
                val names = fused.take(3).joinToString("、") { "${it.set.emoji}${it.set.displayName}" }
                showToast("自动合成 ${fused.size} 件成装：$names")
            }
            _ui.update {
                it.copy(
                    gachaResults = results,
                    gachaResultsTitle = null,
                    gachaResultsShowPullAgain = true
                )
            }
        }
    }

    private suspend fun grantFreePulls(
        count: Int,
        bonusItem: MitamaSoul? = null,
        showPopup: Boolean,
        popupTitle: String? = null,
        toastPrefix: String
    ) {
        val profile = profileFlow.value
        val results = mutableListOf<GachaPullResult>()
        val newSouls = mutableListOf<MitamaSoul>()
        val ownedSkins = profile.unlockedSkins().toMutableSet()
        val skinDups = profile.skinDuplicates().toMutableMap()
        val buffLevels = profile.permBuffLevels().toMutableMap()
        val goldenRelics = profile.unlockedGoldenRelicIds().toMutableSet()
        var pity = profile.pityCounter
        var refundMagatama = 0
        var refundEssence = 0
        var gotEpic = profile.hasEpicOrMythicSoul
        val waveRef = maxOf(profile.bestWave, engine.wave)

        if (bonusItem != null) {
            newSouls.add(bonusItem)
            gotEpic = true
            results.add(
                GachaPullResult(
                    kind = GachaItemKind.MITAMA,
                    title = "${bonusItem.tierLabel}·${bonusItem.set.displayName}",
                    subtitle = bonusItem.summaryLine(),
                    rarityColorHex = 0xFFFF3B6B,
                    soul = bonusItem
                )
            )
        }

        repeat(count) {
            val res = GachaPool.rollOne(waveRef, pity, ownedSkins, buffLevels, goldenRelics)
            results.add(res)
            if (res.kind == GachaItemKind.GOLDEN_RELIC && res.relic != null) {
                if (res.isDuplicateRefund) {
                    refundMagatama += 100
                    refundEssence += 40
                } else {
                    goldenRelics.add(res.relic.id)
                    gotEpic = true
                    pity = 0
                }
            } else if (res.kind == GachaItemKind.TOWER_SKIN && res.skinId != null) {
                if (res.isDuplicateRefund) {
                    skinDups[res.skinId] = (skinDups[res.skinId] ?: 0) + 1
                } else {
                    ownedSkins.add(res.skinId)
                    pity = 0
                }
            } else if (res.kind == GachaItemKind.PERM_BUFF && res.buffId != null) {
                if (res.isDuplicateRefund) {
                    refundMagatama += 65
                    refundEssence += 35
                } else {
                    buffLevels[res.buffId] = (buffLevels[res.buffId] ?: 0) + 1
                    pity = 0
                }
            } else if (res.kind == GachaItemKind.MITAMA && res.soul != null) {
                newSouls.add(res.soul)
                if (res.soul.rarity == MitamaRarity.EPIC || res.soul.rarity == MitamaRarity.MYTHIC) {
                    gotEpic = true
                    pity = 0
                } else {
                    pity += 1
                }
            } else {
                pity += 1
            }
        }

        audioEngine.play(GameSfx.GACHA_WISH)
        val fused = saveWithOptionalAutoCraft(newSouls)
        repository.updateProfile { p ->
            p.copy(
                magatama = p.magatama + refundMagatama,
                soulEssence = p.soulEssence + refundEssence,
                totalPulls = p.totalPulls + count,
                pityCounter = pity,
                unlockedSkinsSerialized = ownedSkins.joinToString(",") { it.name },
                skinDuplicatesSerialized = serializeSkinDuplicates(skinDups),
                permBuffsSerialized = serializePermBuffs(buffLevels),
                unlockedGoldenRelicsSerialized = goldenRelics.joinToString(",") { it.name },
                hasEpicOrMythicSoul = gotEpic || fused.isNotEmpty(),
                totalSoulsObtained = p.totalSoulsObtained + newSouls.size
            )
        }
        if (showPopup) {
            _ui.update {
                it.copy(
                    gachaResults = results,
                    gachaResultsTitle = popupTitle,
                    gachaResultsShowPullAgain = false
                )
            }
            if (bonusItem != null) {
                showToast("$toastPrefix 送${bonusItem.set.emoji}${bonusItem.set.displayName}+十连!")
            }
        } else {
            val highCount = results.count { it.kind == GachaItemKind.TOWER_SKIN || (it.soul?.rarity?.stars ?: 0) >= 5 }
            val hiTip = if (highCount > 0) "（出${highCount}金!）" else ""
            val craftTip = if (fused.isNotEmpty()) "·合成${fused.size}件" else ""
            showToast("$toastPrefix 已入袋$hiTip$craftTip")
        }
    }

    fun performCarrotOutfitPull(count: Int) {
        val cost = if (count == 10) CarrotOutfitGachaPool.TEN_COST else CarrotOutfitGachaPool.SINGLE_COST
        val profile = profileFlow.value
        if (profile.magatama < cost) {
            showToast("钻石不足，换装${if (count == 10) "十连" else "单抽"}需 $cost 钻石")
            return
        }
        audioEngine.play(GameSfx.GACHA_WISH)

        val owned = profile.unlockedCarrotOutfitIds().toMutableSet()
        val dups = profile.carrotOutfitDuplicates().toMutableMap()
        var pity = profile.outfitPityCounter
        val results = mutableListOf<GachaPullResult>()
        var newCount = 0

        repeat(count) {
            val res = CarrotOutfitGachaPool.rollOne(pity, owned)
            results.add(res)
            val id = res.carrotOutfitId ?: return@repeat
            val outfit = CarrotOutfitCatalog.findById(id)
            if (res.isDuplicateRefund) {
                dups[id] = (dups[id] ?: 0) + 1
            } else {
                owned.add(id)
                newCount++
            }
            pity = if (outfit.rarity == TowerSkinRarity.EPIC || outfit.rarity == TowerSkinRarity.MYTHIC) 0 else pity + 1
        }

        viewModelScope.launch {
            repository.updateProfile { p ->
                p.copy(
                    magatama = p.magatama - cost,
                    totalPulls = p.totalPulls + count,
                    outfitPityCounter = pity,
                    unlockedCarrotOutfitsSerialized = owned.joinToString(","),
                    carrotOutfitDuplicatesSerialized = serializeCarrotOutfitDuplicates(dups)
                )
            }
            _ui.update {
                it.copy(
                    gachaResults = results,
                    gachaResultsTitle = "👗 衣服大混池 · ${count}连（新获${newCount}件）",
                    gachaResultsShowPullAgain = true,
                    gachaResultsIsOutfitPool = true
                )
            }
        }
    }

    fun equipCarrotMix(hatId: String, dressId: String, propId: String, auraId: String) {
        val mixId = CarrotApparelCatalog.createMixId(hatId, dressId, propId, auraId)
        val outfit = CarrotOutfitCatalog.findById(mixId)
        audioEngine.play(GameSfx.GACHA_WISH)
        viewModelScope.launch {
            repository.updateProfile { it.copy(activeCarrotOutfitId = mixId) }
            showToast("已穿上暖暖混搭：${outfit.name}!")
        }
    }

    fun selectCarrotOutfit(outfitId: String) {
        if (outfitId.startsWith("mix:")) {
            val outfit = CarrotOutfitCatalog.findById(outfitId)
            audioEngine.play(GameSfx.GACHA_WISH)
            viewModelScope.launch {
                repository.updateProfile { it.copy(activeCarrotOutfitId = outfitId) }
                showToast("已穿上暖暖混搭：${outfit.name}!")
            }
            return
        }
        val outfit = CarrotOutfitCatalog.findById(outfitId)
        if (outfitId != CarrotOutfitCatalog.DEFAULT_ID && !CarrotApparelCatalog.isItemUnlocked(profileFlow.value.unlockedCarrotOutfitIds(), outfitId)) {
            showToast("请先在「衣服大混池」抽取解锁【${outfit.name}】")
            return
        }
        audioEngine.play(GameSfx.GACHA_WISH)
        viewModelScope.launch {
            repository.updateProfile { it.copy(activeCarrotOutfitId = outfit.id) }
            showToast("已给大萝卜穿上 ${outfit.propEmoji}${outfit.name}!")
        }
    }

    fun salvageDuplicateCarrotOutfit(outfitId: String) {
        val outfit = CarrotOutfitCatalog.findById(outfitId)
        val res = CosmeticSalvage.salvageCarrotOutfit(profileFlow.value, outfitId, allowLastCopy = false)
            ?: return
        audioEngine.play(GameSfx.GACHA_WISH)
        viewModelScope.launch {
            repository.updateProfile {
                CosmeticSalvage.salvageCarrotOutfit(it, outfitId, allowLastCopy = false)?.updatedProfile ?: it
            }
            showToast("拆分重复【${outfit.name}】：+${res.dustGained}金晶 +${res.diamondsGained}钻石")
        }
    }

    fun salvageOwnedCarrotOutfit(outfitId: String) {
        if (outfitId == CarrotOutfitCatalog.DEFAULT_ID && (profileFlow.value.carrotOutfitDuplicates()[outfitId] ?: 0) <= 0) {
            showToast("经典小萝卜是初始装扮，不可拆分")
            return
        }
        val outfit = CarrotOutfitCatalog.findById(outfitId)
        val res = CosmeticSalvage.salvageCarrotOutfit(profileFlow.value, outfitId, allowLastCopy = true)
            ?: run {
                showToast("暂无可拆分的【${outfit.name}】")
                return
            }
        audioEngine.play(GameSfx.GACHA_WISH)
        viewModelScope.launch {
            repository.updateProfile {
                CosmeticSalvage.salvageCarrotOutfit(it, outfitId, allowLastCopy = true)?.updatedProfile ?: it
            }
            val resetMsg = if (res.wasEquippedReset) "（已换回经典装扮）" else ""
            showToast("拆分【${outfit.name}】$resetMsg：+${res.dustGained}金晶 +${res.diamondsGained}钻石")
        }
    }

    fun salvageAllDuplicateCarrotOutfits() {
        val res = CosmeticSalvage.salvageAllDuplicateCarrotOutfits(profileFlow.value)
        if (res == null) {
            showToast("暂无重复萝卜装扮可拆分")
            return
        }
        audioEngine.play(GameSfx.GACHA_WISH)
        viewModelScope.launch {
            repository.updateProfile {
                CosmeticSalvage.salvageAllDuplicateCarrotOutfits(it)?.updatedProfile ?: it
            }
            showToast("拆分 ${res.salvagedCount} 件重复装扮：+${res.dustGained}金晶 +${res.diamondsGained}钻石")
        }
    }

    fun salvageExcessCarrotOutfits(maxRarity: TowerSkinRarity) {
        val res = CosmeticSalvage.salvageExcessCarrotOutfits(profileFlow.value, maxRarity)
        if (res == null) {
            showToast("暂无可批量拆分的闲置装扮")
            return
        }
        audioEngine.play(GameSfx.GACHA_WISH)
        viewModelScope.launch {
            repository.updateProfile {
                CosmeticSalvage.salvageExcessCarrotOutfits(it, maxRarity)?.updatedProfile ?: it
            }
            showToast("批量拆分 ${res.salvagedCount} 件外观：+${res.dustGained}金晶 +${res.diamondsGained}钻石")
        }
    }

    fun clearGachaResults() {
        _ui.update {
            it.copy(
                gachaResults = emptyList(),
                gachaResultsTitle = null,
                gachaResultsShowPullAgain = true,
                gachaResultsIsOutfitPool = false
            )
        }
    }

    fun selectTowerSkin(skinId: TowerSkinId) {
        if (skinId !in profileFlow.value.unlockedSkins()) {
            showToast("请先在扭蛋机抽取解锁此外观")
            return
        }
        viewModelScope.launch {
            repository.updateProfile { it.copy(activeSkinName = skinId.name) }
            showToast("已装备塔外观：${skinId.displayName}")
        }
    }

    fun claimAchievement(id: AchievementId) {
        val profile = profileFlow.value
        val claimed = profile.claimedAchievements()
        if (id in claimed) return
        if (profile.achievementProgress(id) < id.target) {
            showToast("尚未达成该成就")
            return
        }
        val nextClaimed = claimed + id
        viewModelScope.launch {
            repository.updateProfile { p ->
                p.copy(
                    magatama = p.magatama + id.rewardMagatama,
                    soulEssence = p.soulEssence + id.rewardEssence,
                    claimedAchievementsSerialized = nextClaimed.joinToString(",") { it.name }
                )
            }
            showToast("领取 ${id.displayName}：+${id.rewardMagatama}钻石 +${id.rewardEssence}星尘")
        }
    }

    fun claimStoryReward(tier: StoryRewardTier) {
        val profile = profileFlow.value
        val claimed = profile.claimedStoryRewards()
        if (tier.id in claimed) return
        if (profile.bestWaveForMap(tier.mapId) < tier.targetWave) {
            showToast("该地图需守住第 ${tier.targetWave} 波")
            return
        }
        val nextClaimed = claimed + tier.id
        val bonusChip = tier.rewardChipRarity?.let { rarity ->
            MitamaGenerator.generate(wave = maxOf(tier.targetWave, 15), forcedRarity = rarity)
        }
        audioEngine.play(GameSfx.GACHA_WISH)
        viewModelScope.launch {
            val fused = if (bonusChip != null) saveWithOptionalAutoCraft(listOf(bonusChip)) else emptyList()
            repository.updateProfile { p ->
                p.copy(
                    magatama = p.magatama + tier.rewardDiamonds,
                    soulEssence = p.soulEssence + tier.rewardEssence,
                    claimedStorySerialized = nextClaimed.joinToString(","),
                    totalSoulsObtained = p.totalSoulsObtained + (if (bonusChip != null) 1 else 0),
                    hasEpicOrMythicSoul = p.hasEpicOrMythicSoul || (bonusChip != null)
                )
            }
            val chipTip = when {
                fused.isNotEmpty() -> " · 自动合成 ${fused.first().set.emoji}${fused.first().set.displayName}"
                bonusChip != null -> " + ${bonusChip.set.emoji}${bonusChip.set.displayName}"
                else -> ""
            }
            showToast("领取【${tier.label}】：+${tier.rewardDiamonds}钻石 +${tier.rewardEssence}星尘$chipTip")
        }
    }

    // ---- Mitama Shrine Actions ----

    fun selectSoul(soulId: String?) {
        _ui.update { it.copy(selectedSoulId = soulId) }
    }

    fun setSoulFilter(set: MitamaSet?, slot: Int?) {
        _ui.update { it.copy(soulFilterSet = set, soulFilterSlot = slot) }
    }

    fun equipSoulToTargetTower(soul: MitamaSoul, preferredSlot: Int? = null) {
        val towerId = _ui.value.shrineTargetTowerId
            ?: engine.towers.firstOrNull()?.id?.also { autoId ->
                _ui.update { it.copy(shrineTargetTowerId = autoId) }
            }
            ?: run {
                showToast("请先在战斗中放置一座防御塔")
                return
            }
        var assignedSlot = 1
        _equippedMap.update { current ->
            val mutable = current.mapValues { it.value.toMutableMap() }.toMutableMap()
            mutable.values.forEach { slotMap -> slotMap.entries.removeAll { it.value == soul.id } }
            val targetSlots = mutable.getOrPut(towerId) { mutableMapOf() }
            assignedSlot = when {
                preferredSlot != null && preferredSlot in 1..3 -> preferredSlot
                else -> (1..3).firstOrNull { !targetSlots.containsKey(it) } ?: 3
            }
            targetSlots[assignedSlot] = soul.id
            mutable
        }
        rebuildEquippedSoulsCache()
        _ui.update { it.copy(selectedSoulId = soul.id) }
        showToast("已装备至第${assignedSlot}格：${soul.set.emoji}${soul.set.displayName}")
        refreshSnapshot()
    }

    fun unequipSoul(soulId: String) {
        _equippedMap.update { current ->
            val mutable = current.mapValues { it.value.toMutableMap() }.toMutableMap()
            mutable.values.forEach { slotMap -> slotMap.entries.removeAll { it.value == soulId } }
            mutable
        }
        rebuildEquippedSoulsCache()
        refreshSnapshot()
    }

    fun craftEquipment(idA: String, idB: String) {
        if (idA == idB) return
        val equippedIds = _equippedMap.value.values.flatMap { it.values }.toSet()
        val a = soulsFlow.value.firstOrNull { it.id == idA } ?: return
        val b = soulsFlow.value.firstOrNull { it.id == idB } ?: return
        if (!a.set.isComponent || !b.set.isComponent) {
            showToast("只有两件基础散件才能二合一合成!")
            return
        }
        if (a.locked || b.locked) {
            showToast("请先解锁参与合成的散件")
            return
        }
        if (a.id in equippedIds || b.id in equippedIds) {
            showToast("请先从防御塔卸下散件再合成")
            return
        }
        val crafted = MitamaGenerator.craft(a, b) ?: return
        audioEngine.play(GameSfx.GACHA_WISH)
        viewModelScope.launch {
            repository.deleteSouls(listOf(a.id, b.id))
            repository.saveSoul(crafted)
            repository.updateProfile { p ->
                p.copy(
                    totalSoulsObtained = p.totalSoulsObtained + 1,
                    hasEpicOrMythicSoul = true
                )
            }
            _ui.update { it.copy(selectedSoulId = crafted.id) }
            val prefix = if (crafted.isRadiant) "光明!" else "合成成功!"
            showToast("$prefix 获得 ${crafted.set.emoji}${crafted.set.displayName}")
        }
    }

    fun craftByRecipe(target: MitamaSet) {
        if (target.isComponent) return
        val equippedIds = _equippedMap.value.values.flatMap { it.values }.toSet()
        val freeComponents = soulsFlow.value.filter { it.set.isComponent && !it.locked && it.id !in equippedIds }
        val pair: Pair<MitamaSoul, MitamaSoul>? = if (target == MitamaSet.SPATULA_CROWN) {
            val spat = freeComponents.firstOrNull { it.set == MitamaSet.COMP_SPATULA }
            val other = freeComponents.firstOrNull { it.id != spat?.id }
            if (spat != null && other != null) spat to other else null
        } else {
            val ra = target.recipeA
            val rb = target.recipeB
            if (ra == null || rb == null) null
            else if (ra == rb) {
                val matches = freeComponents.filter { it.set.id == ra }
                if (matches.size >= 2) matches[0] to matches[1] else null
            } else {
                val first = freeComponents.firstOrNull { it.set.id == ra }
                val second = freeComponents.firstOrNull { it.set.id == rb && it.id != first?.id }
                if (first != null && second != null) first to second else null
            }
        }
        if (pair == null) {
            showToast("背包空闲散件不足，无法合成【${target.displayName}】")
            return
        }
        craftEquipment(pair.first.id, pair.second.id)
    }

    fun toggleAutoCraft() {
        val next = !_ui.value.autoCraftEnabled
        _ui.update { it.copy(autoCraftEnabled = next) }
        if (next) {
            val equippedIds = _equippedMap.value.values.flatMap { it.values }.toSet()
            val freeCnt = soulsFlow.value.count { it.set.isComponent && !it.locked && it.id !in equippedIds }
            if (freeCnt >= 2) {
                autoCraftAll(silentIfEmpty = true)
            } else {
                showToast("已开启自动合成（凑满2件散件自动合）")
            }
        } else {
            showToast("已关闭自动合成")
        }
    }

    fun autoCraftAll(silentIfEmpty: Boolean = false) {
        val equippedIds = _equippedMap.value.values.flatMap { it.values }.toSet()
        val pool = soulsFlow.value
            .filter { it.set.isComponent && !it.locked && it.id !in equippedIds }
            .sortedByDescending { it.set == MitamaSet.COMP_SPATULA }
            .toMutableList()
        if (pool.size < 2) {
            if (!silentIfEmpty) showToast("至少需要 2 件空闲散件才能合成")
            return
        }
        val toDelete = mutableListOf<String>()
        val created = mutableListOf<MitamaSoul>()
        while (pool.size >= 2) {
            val a = pool.removeAt(0)
            val b = pool.removeAt(0)
            val crafted = MitamaGenerator.craft(a, b) ?: continue
            toDelete.add(a.id)
            toDelete.add(b.id)
            created.add(crafted)
        }
        if (created.isEmpty()) return
        audioEngine.play(GameSfx.GACHA_WISH)
        viewModelScope.launch {
            repository.deleteSouls(toDelete)
            repository.saveSouls(created)
            repository.updateProfile { p ->
                p.copy(
                    totalSoulsObtained = p.totalSoulsObtained + created.size,
                    hasEpicOrMythicSoul = true
                )
            }
            _ui.update { it.copy(selectedSoulId = created.last().id) }
            val radiantCnt = created.count { it.isRadiant }
            val names = created.take(3).joinToString("、") { "${it.set.emoji}${it.set.displayName}" }
            val radTip = if (radiantCnt > 0) "（含${radiantCnt}件光明!）" else ""
            showToast("合成 ${created.size} 件$radTip：$names")
        }
    }

    /**
     * Saves incoming equipment and, when autoCraftEnabled is ON, immediately fuses
     * any 2 free unlocked basic components into completed items (zero extra clicks!).
     */
    private suspend fun saveWithOptionalAutoCraft(incoming: List<MitamaSoul>): List<MitamaSoul> {
        if (incoming.isEmpty()) return emptyList()
        if (!_ui.value.autoCraftEnabled) {
            repository.saveSouls(incoming)
            return emptyList()
        }
        val equippedIds = _equippedMap.value.values.flatMap { it.values }.toSet()
        val existingIds = soulsFlow.value.map { it.id }.toSet()
        val freeComponents = (soulsFlow.value + incoming)
            .filter { it.set.isComponent && !it.locked && it.id !in equippedIds }
            .sortedByDescending { it.set == MitamaSet.COMP_SPATULA }
            .toMutableList()

        val consumedExistingIds = mutableListOf<String>()
        val consumedIncomingIds = mutableSetOf<String>()
        val created = mutableListOf<MitamaSoul>()

        while (freeComponents.size >= 2) {
            val a = freeComponents.removeAt(0)
            val b = freeComponents.removeAt(0)
            val crafted = MitamaGenerator.craft(a, b) ?: continue
            if (a.id in existingIds) consumedExistingIds.add(a.id) else consumedIncomingIds.add(a.id)
            if (b.id in existingIds) consumedExistingIds.add(b.id) else consumedIncomingIds.add(b.id)
            created.add(crafted)
        }

        val toSave = incoming.filter { it.id !in consumedIncomingIds } + created
        if (consumedExistingIds.isNotEmpty()) repository.deleteSouls(consumedExistingIds)
        if (toSave.isNotEmpty()) repository.saveSouls(toSave)
        return created
    }

    fun autoEquipBestSetForTower(towerId: String) {
        val tower = engine.towers.firstOrNull { it.id == towerId } ?: return
        val usedByOthers = _equippedMap.value
            .filterKeys { it != towerId }
            .values
            .flatMap { it.values }
            .toSet()
        val available = soulsFlow.value.filter { it.id !in usedByOthers }
        if (available.isEmpty()) {
            showToast("没有空闲装备可供装配")
            return
        }
        val preferred = when (tower.type.category) {
            TowerCategory.SUPPORT -> setOf(MitamaSet.SUNFIRE_AURA, MitamaSet.SPATULA_CROWN, MitamaSet.BLOOD_GOLD, MitamaSet.BLUE_BUFF)
            TowerCategory.CONTROL -> setOf(MitamaSet.FROZEN_HEART, MitamaSet.MORELLO, MitamaSet.STATIKK_SHIV, MitamaSet.SPATULA_CROWN)
            TowerCategory.ATTACK -> setOf(MitamaSet.CRIT_CONVERTER, MitamaSet.GIANT_SLAYER, MitamaSet.STATIKK_SHIV, MitamaSet.RABADON, MitamaSet.INFINITY_EDGE, MitamaSet.HURRICANE, MitamaSet.GUINSOO, MitamaSet.SHOJIN, MitamaSet.JEWELED_GAUNTLET, MitamaSet.LAST_WHISPER, MitamaSet.THIEVES_GLOVES)
        }
        val picked = available
            .sortedWith(
                compareByDescending<MitamaSoul> { it.isRadiant }
                    .thenByDescending { !it.set.isComponent }
                    .thenByDescending { it.set in preferred }
                    .thenByDescending { it.rarity.stars }
            )
            .take(3)
        val newSlots = mutableMapOf<Int, String>()
        picked.forEachIndexed { idx, item -> newSlots[idx + 1] = item.id }
        _equippedMap.update { it + (towerId to newSlots) }
        rebuildEquippedSoulsCache()
        showToast("已为 ${tower.type.displayName} 快装 ${picked.size} 件装备")
        refreshSnapshot()
    }

    fun enhanceSoul(soulId: String) {
        val soul = soulsFlow.value.firstOrNull { it.id == soulId } ?: return
        if (soul.set.isComponent) {
            showToast("基础散件请先二合一合成成装!")
            return
        }
        if (soul.isRadiant) {
            showToast("已是光明至臻装备!")
            return
        }
        val cost = soul.enhanceCost()
        if (profileFlow.value.soulEssence < cost) {
            showToast("星尘不足，升级光明需 $cost 星尘")
            return
        }
        val enhanced = MitamaGenerator.enhance(soul)
        audioEngine.play(GameSfx.GACHA_WISH)
        viewModelScope.launch {
            repository.updateProfile { p ->
                p.copy(
                    soulEssence = p.soulEssence - cost,
                    maxSoulLevelEver = maxOf(p.maxSoulLevelEver, 15)
                )
            }
            repository.saveSoul(enhanced)
            showToast("升级成功！${enhanced.set.emoji}${enhanced.set.displayName} 已晋升光明!")
            refreshSnapshot()
        }
    }

    fun toggleLockSoul(soulId: String) {
        val soul = soulsFlow.value.firstOrNull { it.id == soulId } ?: return
        viewModelScope.launch {
            repository.saveSoul(soul.copy(locked = !soul.locked))
        }
    }

    fun forgeRandomSoul(forcedSet: MitamaSet? = null) {
        val cost = 35
        if (profileFlow.value.soulEssence < cost) {
            showToast("星尘不足，抽取散件需 $cost 星尘")
            return
        }
        val waveRef = maxOf(profileFlow.value.bestWave, engine.wave)
        val pick = forcedSet?.takeIf { it.isComponent } ?: MitamaSet.COMPONENTS.random()
        val soul = MitamaGenerator.generate(wave = waveRef, forcedSet = pick)
        viewModelScope.launch {
            val fused = saveWithOptionalAutoCraft(listOf(soul))
            repository.updateProfile { p ->
                p.copy(
                    soulEssence = p.soulEssence - cost,
                    totalSoulsObtained = p.totalSoulsObtained + 1,
                    hasEpicOrMythicSoul = p.hasEpicOrMythicSoul || fused.isNotEmpty()
                )
            }
            if (fused.isNotEmpty()) {
                val crafted = fused.last()
                _ui.update { it.copy(selectedSoulId = crafted.id) }
                audioEngine.play(GameSfx.GACHA_WISH)
                val prefix = if (crafted.isRadiant) "光明!" else "自动合成!"
                showToast("$prefix 获得 ${crafted.set.emoji}${crafted.set.displayName}")
            } else {
                _ui.update { it.copy(selectedSoulId = soul.id) }
                showToast("获得散件 ${soul.set.emoji}${soul.set.displayName}")
            }
        }
    }

    fun salvageSingleSoul(soulId: String) {
        val equippedIds = _equippedMap.value.values.flatMap { it.values }.toSet()
        val soul = soulsFlow.value.firstOrNull { it.id == soulId } ?: return
        if (soul.locked) {
            showToast("请先解锁该装备再分解")
            return
        }
        if (soul.id in equippedIds) {
            showToast("请先从防御塔卸下再分解")
            return
        }
        val essRefund = if (soul.set.isComponent) 14 else if (soul.isRadiant) 90 else 45
        val dustRefund = if (soul.set.isComponent) 8 else if (soul.isRadiant) 85 else 35
        viewModelScope.launch {
            repository.deleteSouls(listOf(soul.id))
            repository.updateProfile {
                it.copy(
                    soulEssence = it.soulEssence + essRefund,
                    runeDust = it.runeDust + dustRefund
                )
            }
            _ui.update {
                if (it.selectedSoulId == soul.id) it.copy(selectedSoulId = null) else it
            }
            showToast("分解 ${soul.set.emoji}${soul.set.displayName}：+${essRefund}星尘 +${dustRefund}金晶")
        }
    }

    fun salvageCommonSouls() {
        val equippedIds = _equippedMap.value.values.flatMap { it.values }.toSet()
        val toDelete = soulsFlow.value.filter {
            it.set.isComponent && !it.locked && it.id !in equippedIds
        }
        if (toDelete.isEmpty()) {
            showToast("没有可分解的空闲散件")
            return
        }
        val essRefund = toDelete.size * 14
        val dustRefund = toDelete.size * 8
        viewModelScope.launch {
            repository.deleteSouls(toDelete.map { it.id })
            repository.updateProfile {
                it.copy(
                    soulEssence = it.soulEssence + essRefund,
                    runeDust = it.runeDust + dustRefund
                )
            }
            showToast("分解 ${toDelete.size} 件散件：+${essRefund}星尘 +${dustRefund}金晶")
        }
    }

    fun salvageRareSouls() {
        val equippedIds = _equippedMap.value.values.flatMap { it.values }.toSet()
        val toDelete = soulsFlow.value.filter {
            !it.set.isComponent && !it.isRadiant && !it.locked && it.id !in equippedIds
        }
        if (toDelete.isEmpty()) {
            showToast("没有可分解的空闲普通成装")
            return
        }
        val essRefund = toDelete.size * 45
        val dustRefund = toDelete.size * 35
        viewModelScope.launch {
            repository.deleteSouls(toDelete.map { it.id })
            repository.updateProfile {
                it.copy(
                    soulEssence = it.soulEssence + essRefund,
                    runeDust = it.runeDust + dustRefund
                )
            }
            showToast("分解 ${toDelete.size} 件成装：+${essRefund}星尘 +${dustRefund}金晶")
        }
    }

    fun salvageDuplicateSkin(skinId: TowerSkinId) {
        val res = CosmeticSalvage.salvageTowerSkin(profileFlow.value, skinId, allowLastCopy = false)
        if (res == null) {
            showToast("没有可拆分的重复【${skinId.displayName}】")
            return
        }
        audioEngine.play(GameSfx.GACHA_WISH)
        viewModelScope.launch {
            repository.updateProfile {
                CosmeticSalvage.salvageTowerSkin(it, skinId, allowLastCopy = false)?.updatedProfile ?: it
            }
            showToast("拆分重复【${skinId.displayName}】：+${res.dustGained}金晶 +${res.diamondsGained}钻石")
        }
    }

    fun salvageOwnedTowerSkin(skinId: TowerSkinId) {
        if (skinId == TowerSkinId.DEFAULT && (profileFlow.value.skinDuplicates()[skinId] ?: 0) <= 0) {
            showToast("阳光原木是初始塔皮肤，不可拆分")
            return
        }
        val res = CosmeticSalvage.salvageTowerSkin(profileFlow.value, skinId, allowLastCopy = true)
        if (res == null) {
            showToast("暂无可拆分的【${skinId.displayName}】")
            return
        }
        audioEngine.play(GameSfx.GACHA_WISH)
        viewModelScope.launch {
            repository.updateProfile {
                CosmeticSalvage.salvageTowerSkin(it, skinId, allowLastCopy = true)?.updatedProfile ?: it
            }
            val resetMsg = if (res.wasEquippedReset) "（已换回阳光原木）" else ""
            showToast("拆分【${skinId.displayName}】$resetMsg：+${res.dustGained}金晶 +${res.diamondsGained}钻石")
        }
    }

    fun salvageAllDuplicateSkins() {
        val res = CosmeticSalvage.salvageAllDuplicateSkins(profileFlow.value)
        if (res == null) {
            showToast("暂无重复外观可拆分")
            return
        }
        audioEngine.play(GameSfx.GACHA_WISH)
        viewModelScope.launch {
            repository.updateProfile {
                CosmeticSalvage.salvageAllDuplicateSkins(it)?.updatedProfile ?: it
            }
            showToast("拆分 ${res.salvagedCount} 件重复外观：+${res.dustGained}金晶 +${res.diamondsGained}钻石")
        }
    }

    fun salvageExcessTowerSkins(maxRarity: TowerSkinRarity) {
        val res = CosmeticSalvage.salvageExcessSkins(profileFlow.value, maxRarity)
        if (res == null) {
            showToast("暂无可批量拆分的闲置塔外观")
            return
        }
        audioEngine.play(GameSfx.GACHA_WISH)
        viewModelScope.launch {
            repository.updateProfile {
                CosmeticSalvage.salvageExcessSkins(it, maxRarity)?.updatedProfile ?: it
            }
            showToast("批量拆分 ${res.salvagedCount} 件塔外观：+${res.dustGained}金晶 +${res.diamondsGained}钻石")
        }
    }

    // ---- Shop: Exchange Gold Dust for Completed / Radiant Equipment ----

    fun exchangeSpecificComponent(component: MitamaSet) {
        val cost = 40
        if (profileFlow.value.runeDust < cost) {
            showToast("金晶不足，兑换散件需 $cost 金晶")
            return
        }
        val target = if (component.isComponent) component else MitamaSet.COMP_SWORD
        val soul = MitamaGenerator.generate(
            wave = 1,
            forcedSet = target,
            forcedRarity = MitamaRarity.COMMON
        )
        audioEngine.play(GameSfx.GACHA_WISH)
        viewModelScope.launch {
            val fused = saveWithOptionalAutoCraft(listOf(soul))
            repository.updateProfile { p ->
                p.copy(
                    runeDust = p.runeDust - cost,
                    totalSoulsObtained = p.totalSoulsObtained + (if (fused.isNotEmpty()) fused.size else 1),
                    hasEpicOrMythicSoul = p.hasEpicOrMythicSoul || fused.any { !it.set.isComponent }
                )
            }
            if (fused.isNotEmpty()) {
                val f = fused.first()
                showToast("兑换并自动合成了：${f.set.emoji}${f.set.displayName}")
            } else {
                showToast("兑换成功！获得 ${soul.set.emoji}${soul.set.displayName}")
            }
            _ui.update { it.copy(selectedSoulId = soul.id) }
        }
    }

    fun upgradeSoulToRadiant(soulId: String) {
        val cost = 80
        if (profileFlow.value.runeDust < cost) {
            showToast("金晶不足，光明觉醒需 $cost 金晶")
            return
        }
        val soul = soulsFlow.value.firstOrNull { it.id == soulId } ?: run {
            showToast("未找到目标装备")
            return
        }
        if (soul.set.isComponent) {
            showToast("基础散件需先二合一成装，再进行光明觉醒！")
            return
        }
        if (soul.isRadiant) {
            showToast("该装备已是光明至臻神装！")
            return
        }
        val enhanced = MitamaGenerator.enhance(soul)
        audioEngine.play(GameSfx.GACHA_WISH)
        viewModelScope.launch {
            repository.saveSoul(enhanced)
            repository.updateProfile { p ->
                p.copy(
                    runeDust = p.runeDust - cost,
                    hasEpicOrMythicSoul = true
                )
            }
            rebuildEquippedSoulsCache()
            refreshSnapshot()
            showToast("✨ 光明至臻锻造成功！${enhanced.set.emoji}${enhanced.set.displayName}")
        }
    }

    fun buyTacticalPlantFood() {
        val cost = 25
        if (profileFlow.value.runeDust < cost) {
            showToast("金晶不足，需 $cost 金晶")
            return
        }
        if (engine.plantFood >= 5) {
            showToast("能量豆已满(5/5)，无需购买")
            return
        }
        viewModelScope.launch {
            repository.updateProfile { it.copy(runeDust = it.runeDust - cost) }
            engine.addPlantFood(1)
            audioEngine.play(GameSfx.UPGRADE)
            refreshSnapshot()
            showToast("战备补充成功：能量豆 +1！")
        }
    }

    fun buyTacticalLawnmower() {
        val cost = 45
        if (profileFlow.value.runeDust < cost) {
            showToast("金晶不足，需 $cost 金晶")
            return
        }
        if (engine.lawnmowersLeft >= 2) {
            showToast("已有充足割草机(2/2)")
            return
        }
        viewModelScope.launch {
            repository.updateProfile { it.copy(runeDust = it.runeDust - cost) }
            engine.addLawnmower()
            audioEngine.play(GameSfx.BUILD)
            refreshSnapshot()
            showToast("备用割草机配置完成！")
        }
    }

    fun buyTacticalStormCharge() {
        val cost = 35
        if (profileFlow.value.runeDust < cost) {
            showToast("金晶不足，需 $cost 金晶")
            return
        }
        viewModelScope.launch {
            repository.updateProfile { it.copy(runeDust = it.runeDust - cost) }
            engine.chargeCarrotStormFull()
            audioEngine.play(GameSfx.SHOOT_BOOM)
            refreshSnapshot()
            showToast("⚡ 萝卜神雷已立即充能至 100%！")
        }
    }

    fun exchangeRandomGoldenRune() {
        val cost = 100
        if (profileFlow.value.runeDust < cost) {
            showToast("金晶不足，需要 $cost 金晶（分解装备/重复外观获得）")
            return
        }
        val waveRef = maxOf(profileFlow.value.bestWave, engine.wave, 15)
        val rarity = if (Random.nextFloat() < 0.35f) MitamaRarity.MYTHIC else MitamaRarity.EPIC
        val soul = MitamaGenerator.generate(
            wave = waveRef,
            forcedSet = MitamaSet.COMPLETED.random(),
            forcedRarity = rarity
        )
        audioEngine.play(GameSfx.GACHA_WISH)
        viewModelScope.launch {
            repository.saveSoul(soul)
            repository.updateProfile { p ->
                p.copy(
                    runeDust = p.runeDust - cost,
                    totalSoulsObtained = p.totalSoulsObtained + 1,
                    hasEpicOrMythicSoul = true
                )
            }
            _ui.update { it.copy(selectedSoulId = soul.id) }
            showToast("兑换成功！${soul.tierLabel}·${soul.set.emoji}${soul.set.displayName}")
        }
    }

    fun exchangeMythicRune() {
        val cost = 240
        if (profileFlow.value.runeDust < cost) {
            showToast("金晶不足，需要 $cost 金晶")
            return
        }
        val waveRef = maxOf(profileFlow.value.bestWave, engine.wave, 20)
        val soul = MitamaGenerator.generate(
            wave = waveRef,
            forcedSet = MitamaSet.COMPLETED.random(),
            forcedRarity = MitamaRarity.MYTHIC
        )
        audioEngine.play(GameSfx.GACHA_WISH)
        viewModelScope.launch {
            repository.saveSoul(soul)
            repository.updateProfile { p ->
                p.copy(
                    runeDust = p.runeDust - cost,
                    totalSoulsObtained = p.totalSoulsObtained + 1,
                    hasEpicOrMythicSoul = true
                )
            }
            _ui.update { it.copy(selectedSoulId = soul.id) }
            showToast("光明兑换！获得 光明·${soul.set.emoji}${soul.set.displayName}")
        }
    }

    fun exchangeSelectedSetGoldenRune(set: MitamaSet, slot: Int?, useDiamonds: Boolean = false) {
        val costDust = 120
        val costDia = 300
        val profile = profileFlow.value
        if (useDiamonds) {
            if (profile.magatama < costDia) {
                showToast("钻石不足，自选成装需要 $costDia 钻石")
                return
            }
        } else {
            if (profile.runeDust < costDust) {
                showToast("金晶不足，自选成装需要 $costDust 金晶")
                return
            }
        }
        val target = if (set.isComponent) MitamaSet.INFINITY_EDGE else set
        val waveRef = maxOf(profileFlow.value.bestWave, engine.wave, 15)
        val rarity = if (Random.nextFloat() < 0.28f) MitamaRarity.MYTHIC else MitamaRarity.EPIC
        val soul = MitamaGenerator.generate(
            wave = waveRef,
            forcedSet = target,
            forcedSlot = (slot ?: 1).coerceIn(1, 3),
            forcedRarity = rarity
        )
        audioEngine.play(GameSfx.GACHA_WISH)
        viewModelScope.launch {
            repository.saveSoul(soul)
            repository.updateProfile { p ->
                p.copy(
                    runeDust = if (useDiamonds) p.runeDust else p.runeDust - costDust,
                    magatama = if (useDiamonds) p.magatama - costDia else p.magatama,
                    totalSoulsObtained = p.totalSoulsObtained + 1,
                    hasEpicOrMythicSoul = true
                )
            }
            _ui.update { it.copy(selectedSoulId = soul.id) }
            showToast("自选兑换成功！${soul.tierLabel}·${soul.set.emoji}${soul.set.displayName}")
        }
    }

    fun exchangeDiamondsForDust() {
        val cost = 120
        val gain = 45
        if (profileFlow.value.magatama < cost) {
            showToast("钻石不足，需要 $cost 钻石")
            return
        }
        viewModelScope.launch {
            repository.updateProfile { p ->
                p.copy(magatama = p.magatama - cost, runeDust = p.runeDust + gain)
            }
            showToast("兑换成功：+${gain} 金晶")
        }
    }

    fun exchangeDustForEssence() {
        val cost = 40
        val gain = 120
        if (profileFlow.value.runeDust < cost) {
            showToast("金晶不足，需要 $cost 金晶")
            return
        }
        viewModelScope.launch {
            repository.updateProfile { p ->
                p.copy(runeDust = p.runeDust - cost, soulEssence = p.soulEssence + gain)
            }
            showToast("兑换成功：+${gain} 星尘")
        }
    }

    // ---- Simulated Recharge Center (voucher-funded single-player rewards) ----

    fun performSimulatedRecharge(
        pack: SimulatedRechargePack,
        method: SimulatedPaymentMethod
    ) {
        val profile = profileFlow.value
        if (profile.rechargeVoucherBalance < pack.priceTickets) {
            showToast("充值券不足：需要 ${pack.priceTickets}，当前只有 ${profile.rechargeVoucherBalance}")
            return
        }
        val firstBought = profile.simulatedFirstPurchasedIds()
        val isFirst = pack.id !in firstBought
        val diamondsGained = pack.effectiveDiamonds(isFirst)
        val bonusSoul = pack.bonusGearRarity?.let { rar ->
            MitamaGenerator.generate(
                wave = maxOf(profile.bestWave, engine.wave, 20),
                forcedSet = MitamaSet.COMPLETED.random(),
                forcedRarity = rar
            )
        }
        val nextFirstIds = if (isFirst) firstBought + pack.id else firstBought
        audioEngine.play(GameSfx.GACHA_WISH)

        viewModelScope.launch {
            var purchased = false
            repository.updateProfile { p ->
                if (p.rechargeVoucherBalance < pack.priceTickets) {
                    p
                } else {
                    purchased = true
                    p.copy(
                        magatama = p.magatama + diamondsGained,
                        soulEssence = p.soulEssence + pack.essence,
                        runeDust = p.runeDust + pack.runeDust,
                        rechargeVoucherBalance = p.rechargeVoucherBalance - pack.priceTickets,
                        simulatedRechargeYuan = p.simulatedRechargeYuan + pack.priceTickets,
                        simulatedFirstPurchasedIdsSerialized = nextFirstIds.joinToString(","),
                        totalSoulsObtained = p.totalSoulsObtained + (if (bonusSoul != null) 1 else 0),
                        hasEpicOrMythicSoul = p.hasEpicOrMythicSoul || bonusSoul != null
                    )
                }
            }
            if (!purchased) {
                showToast("充值券余额已变化，请重新确认兑换")
                return@launch
            }
            if (bonusSoul != null) repository.saveSoul(bonusSoul)
            val gearName = bonusSoul?.let { "${it.tierLabel}·${it.set.emoji}${it.set.displayName}" }
            _ui.update {
                it.copy(
                    lastRechargeReceipt = SimulatedRechargeReceipt(
                        packTitle = pack.title,
                        priceTickets = pack.priceTickets,
                        paymentMethod = method,
                        diamondsGained = diamondsGained,
                        wasFirstDouble = isFirst && pack.firstPurchaseDoubleDiamonds,
                        essenceGained = pack.essence,
                        runeDustGained = pack.runeDust,
                        bonusGearName = gearName
                    )
                )
            }
            showToast("🎟️ 兑换成功！消耗${pack.priceTickets}充值券，+${diamondsGained}钻石 +${pack.runeDust}金晶")
        }
    }

    fun dismissRechargeReceipt() {
        _ui.update { it.copy(lastRechargeReceipt = null) }
    }

    fun dismissToast() {
        _ui.update { it.copy(toastMessage = null) }
    }

    fun playClick() {
        audioEngine.play(GameSfx.UI_CLICK)
    }

    fun toggleBgm() {
        val next = !_ui.value.bgmEnabled
        audioEngine.setBgmEnabled(next)
        _ui.update { it.copy(bgmEnabled = next) }
        playClick()
    }

    fun toggleSfx() {
        val next = !_ui.value.sfxEnabled
        audioEngine.setSfxEnabled(next)
        _ui.update { it.copy(sfxEnabled = next) }
        if (next) audioEngine.play(GameSfx.UI_CLICK)
    }

    override fun onCleared() {
        audioEngine.release()
        super.onCleared()
    }

    private fun showToast(msg: String) {
        _ui.update { it.copy(toastMessage = msg) }
    }
}
