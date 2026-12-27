package com.example.game

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.MitamaDatabase
import com.example.data.MitamaRepository
import com.example.data.PlayerProfileEntity
import com.example.data.serializeMapBestWaves
import com.example.data.serializePermBuffs
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class HubTab(val label: String) {
    STORY("主线剧情"),
    GACHA("幸运扭蛋"),
    SKINS("塔的外观"),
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
    val bgmEnabled: Boolean = true,
    val sfxEnabled: Boolean = true,
    val showStoryIntro: Boolean = false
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
                repository.saveSoul(soul)
                repository.updateProfile { p ->
                    p.copy(
                        totalSoulsObtained = p.totalSoulsObtained + 1,
                        hasEpicOrMythicSoul = p.hasEpicOrMythicSoul ||
                            soul.rarity == MitamaRarity.EPIC ||
                            soul.rarity == MitamaRarity.MYTHIC
                    )
                }
                showToast("获得 ${soul.rarity.label}·${soul.set.displayName} (${soul.slotRoman()}号位)")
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
                repository.updateProfile { it.copy(bossesDefeated = it.bossesDefeated + 1) }
            }
        },
        onWaveMilestone = { wave, kills ->
            val activeMapId = engine.map.id
            viewModelScope.launch {
                repository.updateProfile { p ->
                    val mapWaves = p.mapBestWaves().toMutableMap()
                    mapWaves[activeMapId] = maxOf(mapWaves[activeMapId] ?: 0, wave)
                    p.copy(
                        bestWave = maxOf(p.bestWave, wave),
                        totalKills = maxOf(p.totalKills, kills),
                        mapBestWavesSerialized = serializeMapBestWaves(mapWaves)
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

    fun refreshSnapshot() {
        _snapshot.value = engine.snapshot()
    }

    fun selectMap(mapId: String) {
        viewModelScope.launch {
            repository.updateProfile { it.copy(selectedMapId = mapId) }
        }
    }

    fun startNewGame(mapId: String? = null) {
        val targetId = mapId ?: profileFlow.value.selectedMapId
        val mapDef = MapDefinitions.ALL_MAPS.firstOrNull { it.id == targetId } ?: MapDefinitions.SAKURA_GARDEN
        _equippedMap.value = emptyMap()
        engine.reset(mapDef)
        audioEngine.setTrack(mapDef.theme.bgmTrack)
        _ui.update {
            it.copy(
                screen = AppScreen.BATTLE,
                selectedTowerId = null,
                shrineTargetTowerId = null,
                selectedBuildType = null,
                pendingBuildTile = null,
                selectedCategory = TowerCategory.ATTACK,
                showRelicSheet = false,
                showCodexSheet = false,
                showStoryIntro = true
            )
        }
        refreshSnapshot()
    }

    fun dismissStoryIntro() {
        _ui.update { it.copy(showStoryIntro = false) }
    }

    fun goToTitle() {
        audioEngine.setTrack(BgmTrack.LOBBY)
        _ui.update { it.copy(screen = AppScreen.TITLE, selectedTowerId = null, showStoryIntro = false) }
    }

    fun openShrine(forTowerId: String? = null) {
        audioEngine.setTrack(BgmTrack.LOBBY)
        _ui.update {
            it.copy(
                screen = AppScreen.SHRINE,
                shrineTargetTowerId = forTowerId ?: it.selectedTowerId,
                selectedSoulId = soulsFlow.value.firstOrNull()?.id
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
        val existingTower = engine.towers.firstOrNull { it.gx == gx && it.gy == gy }
        if (existingTower != null) {
            _ui.update { it.copy(selectedTowerId = existingTower.id, pendingBuildTile = null) }
            refreshSnapshot()
            return
        }

        val obstacle = engine.obstacles.firstOrNull { it.gx == gx && it.gy == gy }
        if (obstacle != null) {
            engine.focusedObstacleId = if (engine.focusedObstacleId == obstacle.id) null else obstacle.id
            _ui.update { it.copy(pendingBuildTile = null) }
            showToast(if (engine.focusedObstacleId != null) "集火清除：${obstacle.kind.label}" else "取消集火")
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
            val lv = engine.towers.firstOrNull { it.id == id }?.level ?: 1
            if (lv > profileFlow.value.maxTowerLevelEver) {
                viewModelScope.launch {
                    repository.updateProfile { it.copy(maxTowerLevelEver = maxOf(it.maxTowerLevelEver, lv)) }
                }
            }
        }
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
            showToast("能量豆大招已激活！攻速×2.6 攻击×1.65 持续7秒")
        } else {
            showToast("能量豆不足（击杀精英/首领或开宝箱掉落）")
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
        showToast("获得祝福：${relic.name}")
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
        val buffLevels = profile.permBuffLevels().toMutableMap()
        var pity = profile.pityCounter
        var refundMagatama = 0
        var refundEssence = 0
        var gotEpic = profile.hasEpicOrMythicSoul
        val waveRef = maxOf(profile.bestWave, engine.wave)

        repeat(count) {
            val res = GachaPool.rollOne(waveRef, pity, ownedSkins, buffLevels)
            results.add(res)
            if (res.kind == GachaItemKind.TOWER_SKIN && res.skinId != null) {
                if (res.isDuplicateRefund) {
                    refundMagatama += 80
                    refundEssence += 40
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
            repository.saveSouls(newSouls)
            repository.updateProfile { p ->
                p.copy(
                    magatama = p.magatama - cost + refundMagatama,
                    soulEssence = p.soulEssence + refundEssence,
                    totalPulls = p.totalPulls + count,
                    pityCounter = pity,
                    unlockedSkinsSerialized = ownedSkins.joinToString(",") { it.name },
                    permBuffsSerialized = serializePermBuffs(buffLevels),
                    hasEpicOrMythicSoul = gotEpic,
                    totalSoulsObtained = p.totalSoulsObtained + newSouls.size
                )
            }
            _ui.update { it.copy(gachaResults = results) }
        }
    }

    fun clearGachaResults() {
        _ui.update { it.copy(gachaResults = emptyList()) }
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
            if (bonusChip != null) repository.saveSoul(bonusChip)
            repository.updateProfile { p ->
                p.copy(
                    magatama = p.magatama + tier.rewardDiamonds,
                    soulEssence = p.soulEssence + tier.rewardEssence,
                    claimedStorySerialized = nextClaimed.joinToString(","),
                    totalSoulsObtained = p.totalSoulsObtained + (if (bonusChip != null) 1 else 0),
                    hasEpicOrMythicSoul = p.hasEpicOrMythicSoul || (bonusChip != null)
                )
            }
            val chipTip = bonusChip?.let { " + ${it.rarity.label}·${it.set.displayName}" } ?: ""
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

    fun equipSoulToTargetTower(soul: MitamaSoul) {
        val towerId = _ui.value.shrineTargetTowerId ?: run {
            showToast("请先在战斗中选中一座防御塔")
            return
        }
        _equippedMap.update { current ->
            val mutable = current.mapValues { it.value.toMutableMap() }.toMutableMap()
            mutable.values.forEach { slotMap -> slotMap.entries.removeAll { it.value == soul.id } }
            val targetSlots = mutable.getOrPut(towerId) { mutableMapOf() }
            targetSlots[soul.slot] = soul.id
            mutable
        }
        showToast("已装备至${soul.slotRoman()}号位：${soul.set.displayName}")
        refreshSnapshot()
    }

    fun unequipSoul(soulId: String) {
        _equippedMap.update { current ->
            val mutable = current.mapValues { it.value.toMutableMap() }.toMutableMap()
            mutable.values.forEach { slotMap -> slotMap.entries.removeAll { it.value == soulId } }
            mutable
        }
        refreshSnapshot()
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
            showToast("没有空闲芯片可供装配")
            return
        }
        val preferredSet = when (tower.type.category) {
            TowerCategory.SUPPORT -> if (tower.type == TowerType.LUCKY_CAT) MitamaSet.FORTUNE_CAT else MitamaSet.NURI
            TowerCategory.CONTROL -> MitamaSet.SNOW_SPIRIT
            TowerCategory.ATTACK -> MitamaSet.SED_GIRL
        }
        val newSlots = mutableMapOf<Int, String>()
        for (slot in 1..6) {
            val picked = available
                .filter { it.slot == slot }
                .sortedWith(
                    compareByDescending<MitamaSoul> { it.set == preferredSet }
                        .thenByDescending { it.rarity.stars }
                        .thenByDescending { it.level }
                )
                .firstOrNull()
            if (picked != null) newSlots[slot] = picked.id
        }
        _equippedMap.update { it + (towerId to newSlots) }
        showToast("已为 ${tower.type.displayName} 智能装配芯片")
        refreshSnapshot()
    }

    fun enhanceSoul(soulId: String) {
        val soul = soulsFlow.value.firstOrNull { it.id == soulId } ?: return
        if (soul.level >= 15) {
            showToast("已达满级 +15")
            return
        }
        val cost = soul.enhanceCost()
        if (profileFlow.value.soulEssence < cost) {
            showToast("星尘不足，需要 $cost")
            return
        }
        val enhanced = MitamaGenerator.enhance(soul)
        viewModelScope.launch {
            repository.updateProfile { p ->
                p.copy(
                    soulEssence = p.soulEssence - cost,
                    maxSoulLevelEver = maxOf(p.maxSoulLevelEver, enhanced.level)
                )
            }
            repository.saveSoul(enhanced)
            showToast(if (enhanced.level % 3 == 0) "强化 +${enhanced.level} 副属性提升!" else "强化至 +${enhanced.level}")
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
        val cost = 45
        if (profileFlow.value.soulEssence < cost) {
            showToast("星尘不足，锻造需 $cost 星尘")
            return
        }
        val waveRef = maxOf(profileFlow.value.bestWave, engine.wave)
        val soul = MitamaGenerator.generate(wave = waveRef, forcedSet = forcedSet)
        viewModelScope.launch {
            repository.updateProfile { p ->
                p.copy(
                    soulEssence = p.soulEssence - cost,
                    totalSoulsObtained = p.totalSoulsObtained + 1,
                    hasEpicOrMythicSoul = p.hasEpicOrMythicSoul ||
                        soul.rarity == MitamaRarity.EPIC ||
                        soul.rarity == MitamaRarity.MYTHIC
                )
            }
            repository.saveSoul(soul)
            _ui.update { it.copy(selectedSoulId = soul.id) }
            showToast("锻造获得 ${soul.rarity.label}·${soul.set.displayName}")
        }
    }

    fun salvageCommonSouls() {
        val equippedIds = _equippedMap.value.values.flatMap { it.values }.toSet()
        val toDelete = soulsFlow.value.filter {
            (it.rarity == MitamaRarity.COMMON || it.rarity == MitamaRarity.FINE) &&
                !it.locked &&
                it.id !in equippedIds
        }
        if (toDelete.isEmpty()) {
            showToast("没有可分解的未锁定良/优芯片")
            return
        }
        val refund = toDelete.sumOf { it.rarity.salvageValue + it.level * 4 }
        viewModelScope.launch {
            repository.deleteSouls(toDelete.map { it.id })
            repository.updateProfile { it.copy(soulEssence = it.soulEssence + refund) }
            showToast("分解 ${toDelete.size} 件芯片，获 $refund 星尘")
        }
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
