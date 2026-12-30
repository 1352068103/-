package com.example.game

import java.util.UUID
import kotlin.math.atan2
import kotlin.math.floor
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.random.Random

class GameEngine(
    initialMap: GameMapDef,
    private val onSoulDropped: (MitamaSoul) -> Unit,
    private val onEssenceEarned: (Int) -> Unit,
    private val onMagatamaEarned: (Int) -> Unit,
    private val onBossDefeated: () -> Unit,
    private val onWaveMilestone: (wave: Int, kills: Int) -> Unit,
    private val onRunEnded: (wave: Int, kills: Int) -> Unit,
    private val onKillMilestone: (kills: Int) -> Unit = {},
    private val onTreasureBunnyDefeated: () -> Unit = {}
) {
    private var idSeq = 1L
    var zombieEvolutionPoints: Int = 0
        private set

    fun purchaseZombieTech(id: String): Boolean {
        if (difficulty != DifficultyMode.ZOMBIE) return false
        val cost = when (id) {
            "infection" -> 2
            "horde" -> 2
            "fortification" -> 3
            "infection_advanced" -> 3
            "horde_advanced" -> 3
            "fortification_advanced" -> 4
            else -> return false
        }
        val alreadyOwned = when (id) {
            "infection" -> zombieInfectionStudy
            "horde" -> zombieHordeStudy
            "fortification" -> zombieFortificationStudy
            "infection_advanced" -> zombieInfectionStudy && zombieInfectionMastery
            "horde_advanced" -> zombieHordeStudy && zombieHordeMastery
            else -> zombieFortificationStudy && zombieFortificationMastery
        }
        val prerequisiteMet = when (id) {
            "infection_advanced" -> zombieInfectionStudy
            "horde_advanced" -> zombieHordeStudy
            "fortification_advanced" -> zombieFortificationStudy
            else -> true
        }
        if (!prerequisiteMet || alreadyOwned || zombieEvolutionPoints < cost) return false
        zombieEvolutionPoints -= cost
        when (id) {
            "infection" -> zombieInfectionStudy = true
            "horde" -> zombieHordeStudy = true
            "fortification" -> zombieFortificationStudy = true
            "infection_advanced" -> zombieInfectionMastery = true
            "horde_advanced" -> zombieHordeMastery = true
            "fortification_advanced" -> zombieFortificationMastery = true
        }
        spawnFloatingText(0.5f, 0.5f, "🧬 科技解锁！", 0xFF67E8F9, true)
        onSfx(GameSfx.SHOOT_BOOM)
        return true
    }
    private fun nextId(): Long = idSeq++

    var map: GameMapDef = initialMap
        private set
    var difficulty: DifficultyMode = DifficultyMode.STANDARD
        private set

    var wave: Int = 1
        private set
    var status: GameStatus = GameStatus.PREPARING
        private set
    var gold: Int = 140
        private set
    var coreHp: Int = 20
        private set
    var maxCoreHp: Int = 20
        private set
    var speedMultiplier: Int = 1
    var kills: Int = 0
        private set
    var autoNextWave: Boolean = true
    var nextWaveTimer: Float = 0f
        private set
    var droppedSoulsThisRun: Int = 0
        private set
    var waveGoldEarned: Int = 0
        private set
    var totalGoldEarned: Int = 0
        private set
    var focusedObstacleId: Long? = null
    var bossSkillBanner: String? = null
        private set
    var bossSkillBannerTimer: Float = 0f
        private set
    var plantFood: Int = 1
        private set
    var lawnmowersLeft: Int = 1
        private set
    var activeWaveEvent: WaveEvent = WaveEvent.NONE
        private set
    var nextWaveFormation: WaveFormation = WaveFormation.BALANCED
        private set
    var relicRerollsLeft: Int = 2
        private set

    val towers = mutableListOf<TowerInstance>()
    val monsters = mutableListOf<Monster>()
    val obstacles = mutableListOf<MapObstacle>()
    val projectiles = mutableListOf<Projectile>()
    val beams = mutableListOf<BeamEffect>()
    val rings = mutableListOf<RingEffect>()
    val floatingTexts = mutableListOf<FloatingText>()
    val groundZones = mutableListOf<GroundZone>()
    val revealedTerrainTiles = mutableMapOf<Pair<Int, Int>, TerrainTileKind>()
    val sunOrbs = mutableListOf<SunOrb>()
    val lawnmowers = mutableListOf<LawnmowerSweep>()
    val relics = mutableListOf<RoguelikeRelic>()
    var pendingRelicChoices: List<RoguelikeRelic> = emptyList()

    private var sunSpawnTimer: Float = 5.5f
    private var chronoRiftTimer: Float = 9.0f
    private val lawnmowerHitBossIds = HashMap<Long, MutableSet<Long>>()
    private var comboCount: Int = 0
    private var comboTimer: Float = 0f
    private val comboMaxTimer: Float = 3.5f
    private var stormCharge: Float = 0f
    private var zombieInfectionStudy = false
    private var zombieHordeStudy = false
    private var zombieFortificationStudy = false
    private var zombieInfectionMastery = false
    private var zombieHordeMastery = false
    private var zombieFortificationMastery = false

    private val spawnQueue = ArrayDeque<MonsterKind>()
    private val bossTypeQueue = ArrayDeque<BossType>()
    private var spawnTimer = 0f
    private var spawnRouteCursor = 0
    private var frameVersion = 0L

    var equippedSoulsProvider: (String) -> List<MitamaSoul> = { emptyList() }
    var permBuffLevelsProvider: () -> Map<PermBuffId, Int> = { emptyMap() }
    var onSfx: (GameSfx) -> Unit = {}

    init {
        reset(initialMap, DifficultyMode.STANDARD)
    }

    fun reset(
        newMap: GameMapDef = map,
        newDifficulty: DifficultyMode = difficulty,
        startingRelics: List<RoguelikeRelic> = emptyList()
    ) {
        val perms = permBuffLevelsProvider()
        val bonusStartGold = (perms[PermBuffId.PERM_START_GOLD] ?: 0) * 20
        val bonusCoreHp = (perms[PermBuffId.PERM_CORE_HP] ?: 0) * 2
        map = newMap
        difficulty = newDifficulty
        zombieEvolutionPoints = 0
        zombieInfectionStudy = false
        zombieHordeStudy = false
        zombieFortificationStudy = false
        zombieInfectionMastery = false
        zombieHordeMastery = false
        zombieFortificationMastery = false
        wave = 1
        gold = 140 + bonusStartGold
        coreHp = 20 + bonusCoreHp
        maxCoreHp = 20 + bonusCoreHp
        kills = 0
        nextWaveTimer = 0f
        droppedSoulsThisRun = 0
        waveGoldEarned = 0
        totalGoldEarned = 0
        focusedObstacleId = null
        bossSkillBanner = null
        bossSkillBannerTimer = 0f
        plantFood = 1
        lawnmowersLeft = 1
        sunSpawnTimer = 5.5f
        chronoRiftTimer = 9.0f
        lawnmowerHitBossIds.clear()
        comboCount = 0
        comboTimer = 0f
        stormCharge = 0f
        activeWaveEvent = WaveEvent.NONE
        nextWaveFormation = determineWaveFormation(1)
        relicRerollsLeft = 2
        spawnQueue.clear()
        bossTypeQueue.clear()
        spawnTimer = 0f
        spawnRouteCursor = 0

        towers.clear()
        monsters.clear()
        projectiles.clear()
        beams.clear()
        rings.clear()
        floatingTexts.clear()
        groundZones.clear()
        revealedTerrainTiles.clear()
        sunOrbs.clear()
        lawnmowers.clear()
        relics.clear()
        startingRelics.forEach { sr ->
            val idx = relics.indexOfFirst { it.id == sr.id }
            if (idx >= 0) {
                relics[idx] = relics[idx].copy(stacks = relics[idx].stacks + sr.stacks)
            } else {
                relics.add(sr.copy(stacks = maxOf(1, sr.stacks)))
            }
        }

        obstacles.clear()
        newMap.obstacles.forEach { (gx, gy, kind) ->
            obstacles.add(
                MapObstacle(
                    id = nextId(),
                    gx = gx,
                    gy = gy,
                    kind = kind,
                    maxHp = kind.baseHp * difficulty.hpMult.coerceAtMost(1.5),
                    hp = kind.baseHp * difficulty.hpMult.coerceAtMost(1.5)
                )
            )
        }

        // Wave 1 Opening Roguelike Relic Draft so every run begins with a distinct build direction!
        pendingRelicChoices = RelicCatalog.pickThree(wave = 1, existingRelics = emptyList())
        status = GameStatus.RELIC_PICK
        frameVersion++
    }

    private fun determineWaveFormation(w: Int): WaveFormation {
        if (w % 10 == 0) return WaveFormation.BOSS_ASSAULT
        if (w <= 1) return WaveFormation.BALANCED
        val arcaneMinWave = maxOf(7, shieldMonsterMinWave(difficulty))
        return when (w % 6) {
            2 -> WaveFormation.RUSH_SWARM
            4 -> if (w >= 4) WaveFormation.IRON_PHALANX else WaveFormation.BALANCED
            1 -> if (w >= arcaneMinWave) WaveFormation.ARCANE_SHIELD else WaveFormation.BALANCED
            5 -> if (w >= 5) WaveFormation.ELITE_VANGUARD else WaveFormation.BALANCED
            else -> WaveFormation.BALANCED
        }
    }

    fun getTerrainAt(gx: Int, gy: Int): TerrainTileKind? =
        revealedTerrainTiles[gx to gy] ?: map.terrainTiles[gx to gy]

    fun startNextWave() {
        if (status == GameStatus.GAME_OVER || status == GameStatus.RELIC_PICK) return
        if (spawnQueue.isNotEmpty() || monsters.isNotEmpty()) {
            if (status == GameStatus.RUNNING) return
        }
        waveGoldEarned = 0
        spawnQueue.clear()
        bossTypeQueue.clear()
        val formation = nextWaveFormation
        val isBossWave = wave % 10 == 0
        activeWaveEvent = if (!isBossWave && difficulty == DifficultyMode.ZOMBIE) {
            val shouldEvent = wave == 3 || (wave >= 4 && Random.nextFloat() < 0.72f)
            if (shouldEvent) listOf(WaveEvent.ZOMBIE_HORDE_SURGE, WaveEvent.ZOMBIE_NIGHT_RUSH, WaveEvent.ZOMBIE_INFESTATION, WaveEvent.ZOMBIE_SUPPLY_CACHE, WaveEvent.ZOMBIE_BLOOD_MOON).random() else WaveEvent.NONE
        } else if (!isBossWave) {
            val shouldEvent = wave == 3 || (wave >= 4 && Random.nextFloat() < 0.62f)
            if (shouldEvent) WaveEvent.entries.filter { it != WaveEvent.NONE && it !in setOf(WaveEvent.ZOMBIE_HORDE_SURGE, WaveEvent.ZOMBIE_NIGHT_RUSH, WaveEvent.ZOMBIE_INFESTATION, WaveEvent.ZOMBIE_SUPPLY_CACHE, WaveEvent.ZOMBIE_BLOOD_MOON) }.random() else WaveEvent.NONE
        } else WaveEvent.NONE
        val baseCount = BalanceFormulas.monsterCountForWave(wave)
        val count = when (difficulty) {
            DifficultyMode.SIEGE -> (baseCount * 1.55f).roundToInt().coerceAtLeast(baseCount + 8)
            DifficultyMode.ZOMBIE -> {
                val hordeMult = if (activeWaveEvent == WaveEvent.ZOMBIE_HORDE_SURGE) 2.07f else 1.70f
                (baseCount * hordeMult).roundToInt().coerceAtLeast(baseCount + 10)
            }
            else -> baseCount
        }
        val shieldMinWave = shieldMonsterMinWave(difficulty)
        val bossCountForWave = rollWaveBossCount(wave)
        val bossTypes = pickBossTypesForWave(wave, bossCountForWave)
        bossTypes.forEach { bossTypeQueue.addLast(it) }

        val queuedList = ArrayList<MonsterKind>(count + bossCountForWave)
        for (i in 0 until count) {
            val kind = when {
                isBossWave && i == count - 1 -> MonsterKind.BOSS
                isBossWave && i == count - 2 -> MonsterKind.ELITE
                isBossWave && i % 3 == 1 -> MonsterKind.ARMORED
                isBossWave && wave >= maxOf(10, shieldMinWave) && i % 3 == 2 -> MonsterKind.SHIELDED
                formation == WaveFormation.RUSH_SWARM -> when {
                    wave >= 6 && i == count - 1 -> MonsterKind.ELITE
                    i % 2 == 0 -> MonsterKind.FAST
                    else -> MonsterKind.SWARM
                }
                formation == WaveFormation.IRON_PHALANX -> when {
                    wave >= 4 && i == count - 1 -> MonsterKind.ELITE
                    i % 3 != 2 -> MonsterKind.ARMORED
                    else -> MonsterKind.NORMAL
                }
                formation == WaveFormation.ARCANE_SHIELD -> when {
                    wave >= 7 && i == count - 1 -> MonsterKind.ELITE
                    i % 3 == 0 -> MonsterKind.SHIELDED
                    i % 3 == 1 -> MonsterKind.SWARM
                    else -> MonsterKind.FAST
                }
                formation == WaveFormation.ELITE_VANGUARD -> when {
                    i % 4 == 3 -> MonsterKind.ELITE
                    i % 3 == 1 -> MonsterKind.ARMORED
                    wave >= shieldMinWave && i % 3 == 2 -> MonsterKind.SHIELDED
                    else -> MonsterKind.FAST
                }
                else -> when {
                    wave >= 5 && i % 6 == 5 -> MonsterKind.ELITE
                    wave >= 3 && i % 5 == 4 -> MonsterKind.ARMORED
                    wave >= shieldMinWave && i % 4 == 3 -> MonsterKind.SHIELDED
                    wave >= 2 && i % 3 == 2 -> MonsterKind.FAST
                    wave >= 2 && i % 4 == 1 -> MonsterKind.SWARM
                    else -> MonsterKind.NORMAL
                }
            }
            queuedList.add(kind)
        }

        // After wave 40, spread any additional/ambush bosses smoothly through the back half of the wave
        val existingBosses = queuedList.count { it == MonsterKind.BOSS }
        val extraBossesToInsert = (bossCountForWave - existingBosses).coerceAtLeast(0)
        if (extraBossesToInsert > 0) {
            val startIdx = (queuedList.size / 3).coerceAtLeast(1)
            val span = (queuedList.size - startIdx).coerceAtLeast(1)
            for (k in 0 until extraBossesToInsert) {
                val targetPos = (startIdx + (span * (k + 1)) / (extraBossesToInsert + 1) + k)
                    .coerceIn(0, queuedList.size)
                queuedList.add(targetPos, MonsterKind.BOSS)
            }
        }
        queuedList.forEach { spawnQueue.addLast(it) }

        spawnTimer = 0.1f
        status = GameStatus.RUNNING
        nextWaveTimer = 0f
        val spawns = map.spawnPoints
        if (isBossWave || bossCountForWave > 0) {
            activeWaveEvent = WaveEvent.NONE
            val leadBoss = bossTypes.firstOrNull() ?: BossType.forBossWave(wave)
            onSfx(GameSfx.BOSS_WARN)
            val bannerText = when {
                bossCountForWave >= 2 && isBossWave ->
                    "⚠️ 多重首领降临! ${leadBoss.displayName}领衔 · 共${bossCountForWave}位首领!"
                bossCountForWave >= 2 ->
                    "⚠️ 突发首领群袭! ${leadBoss.displayName}等${bossCountForWave}位首领降临!"
                isBossWave ->
                    "${leadBoss.displayName} · ${leadBoss.title} 降临!"
                else ->
                    "⚠️ 突袭首领! ${leadBoss.displayName} 闯入第${wave}波!"
            }
            showBossBanner(bannerText, if (bossCountForWave >= 2) 3.8f else 3.2f)
            val mainSpawn = spawns.first()
            spawnFloatingText(
                mainSpawn.first + 0.5f,
                mainSpawn.second + 0.1f,
                if (bossCountForWave >= 2) "第${wave}波 · ${bossCountForWave}首领齐袭!" else "第${wave}波 · ${leadBoss.displayName}!",
                leadBoss.accentHex,
                isLarge = true
            )
        } else {
            onSfx(GameSfx.WAVE_START)
            if (activeWaveEvent != WaveEvent.NONE) {
                showBossBanner("${activeWaveEvent.emoji} ${activeWaveEvent.displayName} · ${activeWaveEvent.shortDesc}", 3.0f)
                when (activeWaveEvent) {
                    WaveEvent.CANDY_RAIN -> {
                        if (plantFood < 5) plantFood++
                        repeat(2) {
                            val sx = 2f + Random.nextFloat() * (map.cols - 4f)
                            val sy = 1.0f + Random.nextFloat() * (map.rows - 2.0f)
                            val sunVal = (32 + wave * 2).coerceAtMost(110)
                            sunOrbs.add(SunOrb(nextId(), sx, sy, sunVal, 11f, 11f))
                        }
                        spawnFloatingText(map.cols * 0.5f, map.rows * 0.35f, "🍬 能量豆+1 & 阳光雨!", 0xFF4ADE80, true)
                    }
                    WaveEvent.TREASURE_GOBLIN -> {
                        spawnMonster(MonsterKind.FAST, pathIndex = 0, hpScale = 2.9, isTreasure = true)
                        spawnFloatingText(spawns.first().first + 0.5f, spawns.first().second + 0.1f, "🎁 闪光宝箱兔现身!", 0xFFEC4899, true)
                    }
                    WaveEvent.ZOMBIE_SUPPLY_CACHE -> {
                        gold += 90
                        totalGoldEarned += 90
                        waveGoldEarned += 90
                        if (plantFood < 5) plantFood++
                        spawnFloatingText(map.cols * 0.5f, map.rows * 0.35f, "📦 幸存者补给 +90金币 · 能量豆+1", 0xFF4ADE80, true)
                    }
                    WaveEvent.ZOMBIE_HORDE_SURGE -> spawnFloatingText(map.cols * 0.5f, map.rows * 0.35f, "🧟 多路尸潮正在逼近！", 0xFF84CC16, true)
                    WaveEvent.ZOMBIE_NIGHT_RUSH -> spawnFloatingText(map.cols * 0.5f, map.rows * 0.35f, "🌑 快尸暴走！减速与范围控制就位！", 0xFF94A3B8, true)
                    WaveEvent.ZOMBIE_INFESTATION -> spawnFloatingText(map.cols * 0.5f, map.rows * 0.35f, "☣️ 尸体将吸引更多感染者啃食！", 0xFF84CC16, true)
                    WaveEvent.ZOMBIE_BLOOD_MOON -> spawnFloatingText(map.cols * 0.5f, map.rows * 0.35f, "🩸 变异体活动增强！优先击杀特殊感染者！", 0xFFEF4444, true)
                    else -> {
                        val mainSpawn = spawns.first()
                        spawnFloatingText(mainSpawn.first + 0.5f, mainSpawn.second + 0.1f, "${activeWaveEvent.emoji} ${activeWaveEvent.displayName}!", activeWaveEvent.colorHex, true)
                    }
                }
            } else {
                // Give every non-boss wave a readable tactical callout before the lane fills.
                showBossBanner(
                    "${formation.emoji} ${formation.displayName} · ${formation.hint}",
                    2.8f
                )
                spawns.forEach { sp ->
                    spawnFloatingText(
                        sp.first + 0.5f,
                        sp.second + 0.1f,
                        "第${wave}波 · ${formation.displayName}",
                        formation.colorHex,
                        isLarge = false
                    )
                }
            }
        }
        if (difficulty == DifficultyMode.ZOMBIE && wave >= 5 && wave % 5 == 0 && !isBossWave) {
            showBossBanner("🧟 尸潮狂涌！感染者正在加速集结！", 3.4f)
            map.spawnPoints.forEach { sp ->
                rings.add(RingEffect(nextId(), sp.first + 0.5f, sp.second + 0.5f, 1.35f, 0xFF8BC34A, 0.55f, 0.55f))
            }
        }
        frameVersion++
    }

    private fun showBossBanner(text: String, duration: Float = 2.6f) {
        bossSkillBanner = text
        bossSkillBannerTimer = duration
    }

    fun togglePause() {
        status = when (status) {
            GameStatus.RUNNING -> GameStatus.PAUSED
            GameStatus.PAUSED -> GameStatus.RUNNING
            else -> status
        }
        frameVersion++
    }

    fun canBuildAt(gx: Int, gy: Int): Boolean {
        if (gx < 0 || gy < 0 || gx >= map.cols || gy >= map.rows) return false
        if ((gx to gy) in map.allPathTiles) return false
        if ((gx to gy) in map.waterTiles) return false
        if ((gx to gy) in map.decorTrees) return false
        if (obstacles.any { it.gx == gx && it.gy == gy }) return false
        if (towers.any { it.gx == gx && it.gy == gy }) return false
        return true
    }

    fun placeTower(type: TowerType, gx: Int, gy: Int): TowerInstance? {
        if (!canBuildAt(gx, gy)) return null
        if (gold < type.cost) return null
        gold -= type.cost
        val tower = TowerInstance(
            id = UUID.randomUUID().toString(),
            type = type,
            gx = gx,
            gy = gy,
            level = 1,
            totalInvestedGold = type.cost,
            durability = 240.0 + type.cost * 0.55,
            maxDurability = 240.0 + type.cost * 0.55
        )
        towers.add(tower)
        val terrain = getTerrainAt(gx, gy)
        rings.add(RingEffect(nextId(), gx + 0.5f, gy + 0.5f, 1.35f, terrain?.colorHex ?: type.accentHex, 0.36f, 0.36f))
        if (terrain != null) {
            spawnFloatingText(gx + 0.5f, gy + 0.1f, "✨${terrain.label}", terrain.colorHex, true)
        }
        onSfx(GameSfx.BUILD)
        frameVersion++
        return tower
    }

    fun getUpgradeCost(tower: TowerInstance): Int {
        val baseCost = BalanceFormulas.upgradeCost(tower.type, tower.level)
        val discountStacks = RelicCatalog.totalStacks(relics, RelicId.CHEAP_UPGRADE).coerceAtMost(3)
        val mult = (1f - discountStacks * 0.18f).coerceAtLeast(0.46f)
        return (baseCost * mult).roundToInt().coerceAtLeast(14)
    }

    fun upgradeTower(towerId: String): Boolean {
        val tower = towers.firstOrNull { it.id == towerId } ?: return false
        val cost = getUpgradeCost(tower)
        if (gold < cost) return false
        gold -= cost
        tower.level += 1
        tower.totalInvestedGold += cost
        val durabilityGain = tower.maxDurability * 0.12
        tower.maxDurability += durabilityGain
        tower.durability = (tower.durability + durabilityGain).coerceAtMost(tower.maxDurability)
        tower.pulseAnim = 1f
        rings.add(RingEffect(nextId(), tower.gx + 0.5f, tower.gy + 0.5f, 1.5f, 0xFFF5C542, 0.42f, 0.42f))
        spawnFloatingText(tower.gx + 0.5f, tower.gy + 0.1f, "Lv.${tower.level}", 0xFFF5C542, true)
        onSfx(GameSfx.UPGRADE)
        if (tower.level % 10 == 0) {
            val breakthroughGold = BalanceFormulas.evolutionMilestoneGold(tower.level)
            addGold(breakthroughGold)
            spawnFloatingText(tower.gx + 0.5f, tower.gy - 0.15f, "★ Lv.${tower.level} 专属进化解锁! +${breakthroughGold}金", 0xFFFF7A00, true)
            rings.add(RingEffect(nextId(), tower.gx + 0.5f, tower.gy + 0.5f, 2.0f, 0xFFFF7A00, 0.55f, 0.55f))
        }
        frameVersion++
        return true
    }

    fun evolveTower(towerId: String, evo: TowerEvolution): Boolean {
        val tower = towers.firstOrNull { it.id == towerId } ?: return false
        if (!tower.canEvolveNow()) return false
        if (evo !in TowerEvolution.forTower(tower.type)) return false
        val chosenPath = tower.chosenEvolution()
        if (chosenPath != null && chosenPath != evo) return false
        tower.evolutions = tower.evolutions + evo
        tower.pulseAnim = 1.2f
        val stacks = tower.evolutionStacks(evo)
        rings.add(RingEffect(nextId(), tower.gx + 0.5f, tower.gy + 0.5f, 2.4f, evo.accentHex, 0.65f, 0.65f))
        spawnFloatingText(
            tower.gx + 0.5f,
            tower.gy - 0.12f,
            "${evo.emoji} ${evo.displayName}${if (stacks > 1) " Lv.$stacks" else ""}!",
            evo.accentHex,
            true
        )
        onSfx(GameSfx.GACHA_WISH)
        frameVersion++
        return true
    }

    fun computeActiveSynergies(): List<ActiveSynergy> {
        val atkCnt = towers.count { it.type.category == TowerCategory.ATTACK }
        val ctrlCnt = towers.count { it.type.category == TowerCategory.CONTROL }
        val supCnt = towers.count { it.type.category == TowerCategory.SUPPORT }
        val uniqueCnt = towers.map { it.type }.toSet().size

        val list = mutableListOf<ActiveSynergy>()
        if (atkCnt > 0) {
            val tier = when {
                atkCnt >= 6 -> 2
                atkCnt >= 3 -> 1
                else -> 0
            }
            list.add(
                ActiveSynergy(
                    id = "atk", emoji = "⚔️", name = "火力网", count = atkCnt,
                    nextThreshold = if (atkCnt < 3) 3 else 6, tier = tier,
                    desc = when (tier) {
                        2 -> "攻击塔伤害+36%"
                        1 -> "攻击塔伤害+16%"
                        else -> "3/6攻击塔加伤"
                    },
                    accentHex = 0xFFEF4444
                )
            )
        }
        if (ctrlCnt > 0) {
            val tier = when {
                ctrlCnt >= 4 -> 2
                ctrlCnt >= 2 -> 1
                else -> 0
            }
            list.add(
                ActiveSynergy(
                    id = "ctrl", emoji = "🧊", name = "控制链", count = ctrlCnt,
                    nextThreshold = if (ctrlCnt < 2) 2 else 4, tier = tier,
                    desc = when (tier) {
                        2 -> "全怪易伤+32%"
                        1 -> "全怪易伤+14%"
                        else -> "2/4控制塔易伤"
                    },
                    accentHex = 0xFF06B6D4
                )
            )
        }
        if (supCnt > 0) {
            val tier = when {
                supCnt >= 2 -> 2
                supCnt >= 1 -> 1
                else -> 0
            }
            list.add(
                ActiveSynergy(
                    id = "sup", emoji = "📣", name = "光环阵", count = supCnt,
                    nextThreshold = 2, tier = tier,
                    desc = when (tier) {
                        2 -> "光环效果+45%"
                        else -> "光环效果+20%"
                    },
                    accentHex = 0xFFF59E0B
                )
            )
        }
        if (uniqueCnt >= 2) {
            val tier = when {
                uniqueCnt >= 10 -> 3
                uniqueCnt >= 7 -> 2
                uniqueCnt >= 4 -> 1
                else -> 0
            }
            list.add(
                ActiveSynergy(
                    id = "mix", emoji = "🌈", name = "百花齐放", count = uniqueCnt,
                    nextThreshold = when {
                        uniqueCnt < 4 -> 4
                        uniqueCnt < 7 -> 7
                        else -> 10
                    },
                    tier = tier,
                    desc = when (tier) {
                        3 -> "暴击+28% 金币+45%"
                        2 -> "暴击+18% 金币+28%"
                        1 -> "暴击+10% 金币+15%"
                        else -> "4/7/10种塔暴击&金"
                    },
                    accentHex = 0xFFEC4899
                )
            )
        }
        return list
    }

    fun sellTower(towerId: String): Int {
        val idx = towers.indexOfFirst { it.id == towerId }
        if (idx < 0) return 0
        val tower = towers.removeAt(idx)
        val refund = (tower.totalInvestedGold * 0.75f).roundToInt()
        gold += refund
        spawnFloatingText(tower.gx + 0.5f, tower.gy + 0.2f, "+$refund", 0xFFFFD166, true)
        frameVersion++
        return refund
    }

    fun cycleTargetMode(towerId: String) {
        val tower = towers.firstOrNull { it.id == towerId } ?: return
        val modes = TargetMode.entries
        val next = modes[(modes.indexOf(tower.targetMode) + 1) % modes.size]
        tower.targetMode = next
        frameVersion++
    }

    fun collectSunAt(wx: Float, wy: Float): Int? {
        val hitIdx = sunOrbs.indices.minByOrNull { i ->
            val o = sunOrbs[i]
            hypot(o.x - wx, o.y - wy)
        } ?: return null
        val orb = sunOrbs[hitIdx]
        if (hypot(orb.x - wx, orb.y - wy) > 0.95f) return null
        sunOrbs.removeAt(hitIdx)
        addGold(orb.goldValue)
        onSfx(GameSfx.COIN)
        rings.add(RingEffect(nextId(), orb.x, orb.y, 1.15f, 0xFFFFD84D, 0.36f, 0.36f))
        spawnFloatingText(orb.x, orb.y - 0.15f, "+${orb.goldValue}阳光", 0xFFFFE066, true)
        frameVersion++
        return orb.goldValue
    }

    fun activatePlantFood(towerId: String): Boolean {
        if (plantFood <= 0) return false
        val tower = towers.firstOrNull { it.id == towerId } ?: return false
        plantFood--
        val overloadStacks = RelicCatalog.totalStacks(relics, RelicId.ARCANE_OVERLOAD)
        val duration = 5.0f + overloadStacks * 3.0f
        tower.sealTimer = 0f
        tower.slowAuraTimer = 0f
        tower.slowAuraFactor = 0f
        tower.overdriveTimer = duration
        tower.cooldown = 0f
        tower.pulseAnim = 1f

        val cx = tower.gx + 0.5f
        val cy = tower.gy + 0.5f
        rings.add(RingEffect(nextId(), cx, cy, 2.2f, 0xFF4ADE80, 0.55f, 0.55f))
        rings.add(RingEffect(nextId(), cx, cy, 1.4f, 0xFFFFE066, 0.40f, 0.40f))
        when (tower.type) {
            TowerType.GALE_FAN -> {
                val sunVal = (26 + wave).coerceAtMost(50)
                repeat(2) { i ->
                    val sx = (cx + if (i == 0) -0.45f else 0.45f).coerceIn(0.6f, map.cols - 0.6f)
                    val sy = (cy + 0.35f).coerceIn(0.6f, map.rows - 0.6f)
                    sunOrbs.add(SunOrb(nextId(), sx, sy, sunVal, 9.5f, 9.5f))
                }
                addGold(40)
                spawnFloatingText(cx, cy - 0.2f, "能量豆·双阳光+40金!", 0xFF4ADE80, true)
            }
            TowerType.LUCKY_CAT -> {
                addGold(55)
                spawnFloatingText(cx, cy - 0.2f, "能量豆·战鼓狂欢+55金!", 0xFFFFE066, true)
            }
            TowerType.HEALER_BELL -> {
                towers.filter { hypot((it.gx - tower.gx).toFloat(), (it.gy - tower.gy).toFloat()) <= 3.8f }
                    .forEach { it.durability = it.maxDurability }
                spawnFloatingText(cx, cy - 0.2f, "能量豆·全域急救!", 0xFF65BFA5, true)
            }
            else -> {
                spawnFloatingText(cx, cy - 0.2f, "能量豆超载 ${duration.roundToInt()}s!", 0xFF4ADE80, true)
            }
        }
        onSfx(GameSfx.UPGRADE)
        frameVersion++
        return true
    }

    fun rerollRelicChoices(): Boolean {
        if (status != GameStatus.RELIC_PICK) return false
        if (relicRerollsLeft > 0) {
            relicRerollsLeft--
            onSfx(GameSfx.UI_CLICK)
        } else if (gold >= 45) {
            gold -= 45
            onSfx(GameSfx.COIN)
        } else {
            return false
        }
        val prevIds = pendingRelicChoices.map { it.id }.toSet()
        var nextPick = RelicCatalog.pickThree(wave = wave, existingRelics = relics)
        if (nextPick.map { it.id }.toSet() == prevIds) {
            nextPick = RelicCatalog.pickThree(wave = wave, existingRelics = relics)
        }
        pendingRelicChoices = nextPick
        frameVersion++
        return true
    }

    fun chooseRelic(relic: RoguelikeRelic) {
        val idx = relics.indexOfFirst { it.id == relic.id }
        if (idx >= 0) {
            relics[idx] = relics[idx].copy(stacks = relics[idx].stacks + 1)
        } else {
            relics.add(relic.copy(stacks = 1))
        }
        when (relic.id) {
            RelicId.RADISH_AEGIS -> {
                maxCoreHp += 3
                coreHp = (coreHp + 6).coerceAtMost(maxCoreHp)
            }
            RelicId.ARCANE_OVERLOAD -> {
                plantFood = (plantFood + 2).coerceAtMost(5)
            }
            RelicId.CURSED_GLASS_CANNON -> {
                maxCoreHp = (maxCoreHp / 2).coerceAtLeast(5)
                coreHp = coreHp.coerceAtMost(maxCoreHp)
            }
            RelicId.CURSED_IRON_TRIAL -> {
                addGold(260)
                onEssenceEarned((280 * difficulty.rewardMult).roundToInt())
            }
            RelicId.DEBT_TO_POWER -> {
                maxCoreHp = (maxCoreHp * 0.80f).toInt().coerceAtLeast(5)
                coreHp = coreHp.coerceAtMost(maxCoreHp)
            }
            else -> Unit
        }
        pendingRelicChoices = emptyList()
        status = GameStatus.PREPARING
        // Wave 1 starter draft should never force-timer-start before the player builds their opener
        nextWaveTimer = if (wave > 1 && autoNextWave) 2.5f else 0f
        frameVersion++
    }

    private fun addGold(amount: Int) {
        gold += amount
        waveGoldEarned += amount
        totalGoldEarned += amount
    }

    fun computeTowerStats(tower: TowerInstance): ComputedTowerStats {
        val type = tower.type
        val souls = equippedSoulsProvider(tower.id)
        val mitama = MitamaGenerator.computeBonus(souls)

        val perms = permBuffLevelsProvider()
        val permAtk = (perms[PermBuffId.PERM_ATK] ?: 0) * 0.05f
        val permSpd = (perms[PermBuffId.PERM_SPD] ?: 0) * 0.04f
        val permCrit = (perms[PermBuffId.PERM_CRIT] ?: 0) * 0.025f
        val permCritDmg = (perms[PermBuffId.PERM_CRIT_DMG] ?: 0) * 0.08f
        val permPierce = (perms[PermBuffId.PERM_PIERCE] ?: 0) * 0.02f
        val permReach = (perms[PermBuffId.PERM_RANGE] ?: 0) * 0.03f
        val permAura = (perms[PermBuffId.PERM_AURA] ?: 0) * 0.06f
        val permGold = (perms[PermBuffId.PERM_GOLD_GAIN] ?: 0) * 0.04f

        // Terrain tile modifiers!
        val terrain = getTerrainAt(tower.gx, tower.gy)
        var terrainAtk = 0f
        var terrainSpd = 0f
        var terrainCrit = 0f
        var terrainCritDmg = 0f
        var terrainPierce = 0f
        var terrainRange = 0f
        var terrainGoldPerHit = 0
        when (terrain) {
            TerrainTileKind.HIGH_GROUND -> {
                terrainRange = 0.25f
                terrainCrit = 0.18f
            }
            TerrainTileKind.MANA_NEXUS -> {
                terrainSpd = 0.28f
                terrainPierce = 0.10f
            }
            TerrainTileKind.GOLD_VEIN -> {
                terrainGoldPerHit = 2
            }
            TerrainTileKind.VOLCANO_FORGE -> {
                terrainAtk = 0.35f
                terrainCritDmg = 0.35f
                terrainSpd = -0.10f
            }
            null -> Unit
        }

        // Spatial Roguelike Relics: LONE_WOLF & ELITE_SQUAD
        val loneWolfStacks = RelicCatalog.totalStacks(relics, RelicId.LONE_WOLF)
        val adjacentCount = towers.count { other ->
            other.id != tower.id && hypot((other.gx - tower.gx).toFloat(), (other.gy - tower.gy).toFloat()) <= 1.55f
        }
        val isLoneWolf = loneWolfStacks > 0 && adjacentCount == 0
        val loneWolfAtk = if (isLoneWolf) loneWolfStacks * 0.55f else 0f
        val loneWolfRange = if (isLoneWolf) loneWolfStacks * 0.22f else 0f

        val squadStacks = RelicCatalog.totalStacks(relics, RelicId.ELITE_SQUAD)
        val squadSpd = squadStacks * adjacentCount * 0.16f
        val squadCritDmg = squadStacks * adjacentCount * 0.22f

        val bossSlayerPierce = RelicCatalog.totalStacks(relics, RelicId.BOSS_SLAYER) * 0.12f
        val cursedCannonStacks = RelicCatalog.totalStacks(relics, RelicId.CURSED_GLASS_CANNON)
        val cursedBountyStacks = RelicCatalog.totalStacks(relics, RelicId.CURSED_BLOOD_BOUNTY)

        val genericRelicAtk = relics.sumOf { it.atkPct.toDouble() * it.stacks }.toFloat()
        val genericRelicRate = relics.sumOf { it.ratePct.toDouble() * it.stacks }.toFloat()
        val genericRelicRange = relics.sumOf { it.rangePct.toDouble() * it.stacks }.toFloat()
        val genericRelicCrit = relics.sumOf { it.critRatePct.toDouble() * it.stacks }.toFloat()
        val genericRelicCritDamage = relics.sumOf { it.critDamagePct.toDouble() * it.stacks }.toFloat()
        val genericRelicPierce = relics.sumOf { it.piercePct.toDouble() * it.stacks }.toFloat()
        val genericRelicGold = relics.sumOf { it.goldPct.toDouble() * it.stacks }.toFloat()
        val genericRelicAura = relics.sumOf { it.auraPct.toDouble() * it.stacks }.toFloat()
        val relicAtk = permAtk + terrainAtk + loneWolfAtk + cursedCannonStacks * 0.55f + genericRelicAtk + mitama.atkPct
        val relicSpd = permSpd + terrainSpd + squadSpd + cursedCannonStacks * 0.20f + genericRelicRate + mitama.atkSpdPct
        val relicCrit = permCrit + terrainCrit + genericRelicCrit + (if (tower.overdriveTimer > 0f && RelicCatalog.totalStacks(relics, RelicId.ARCANE_OVERLOAD) > 0) 0.50f else 0f)
        val relicCritDmg = permCritDmg + terrainCritDmg + squadCritDmg + cursedBountyStacks * 0.40f + genericRelicCritDamage
        val relicPierce = permPierce + terrainPierce + bossSlayerPierce + genericRelicPierce
        val relicReach = permReach + terrainRange + loneWolfRange

        val synergies = computeActiveSynergies()
        val atkSynBonus = when (synergies.firstOrNull { it.id == "atk" }?.tier ?: 0) {
            2 -> if (type.category == TowerCategory.ATTACK) 0.36f else 0f
            1 -> if (type.category == TowerCategory.ATTACK) 0.16f else 0f
            else -> 0f
        }
        val supSynAmp = when (synergies.firstOrNull { it.id == "sup" }?.tier ?: 0) {
            2 -> 0.45f
            1 -> 0.20f
            else -> 0f
        }
        val mixTier = synergies.firstOrNull { it.id == "mix" }?.tier ?: 0
        val mixCritBonus = when (mixTier) { 3 -> 0.28f; 2 -> 0.18f; 1 -> 0.10f; else -> 0f }
        val mixGoldBonus = when (mixTier) { 3 -> 0.45f; 2 -> 0.28f; 1 -> 0.15f; else -> 0f }

        // Tower Evolution stat bonuses
        val evoCritCannon = tower.evolutionStacks(TowerEvolution.CRIT_CANNON)
        val evoRapid = tower.evolutionStacks(TowerEvolution.RAPID_OVERCLOCK)
        val evoBlast = tower.evolutionStacks(TowerEvolution.BLAST_EXPAND)
        val evoShatter = tower.evolutionStacks(TowerEvolution.SHATTER_ICE)
        val evoPulse = tower.evolutionStacks(TowerEvolution.PULSE_RING)
        val evoMegaAura = tower.evolutionStacks(TowerEvolution.MEGA_AURA)
        val evoGoldRain = tower.evolutionStacks(TowerEvolution.GOLD_RAIN)
        val evoWarDrum = tower.evolutionStacks(TowerEvolution.WAR_DRUM)
        val tailoredEvos = tower.evolutions.filter { it.ownerType == tower.type }
        val tailoredDamage = tailoredEvos.sumOf { it.damagePct.toDouble() }.toFloat()
        val tailoredRate = tailoredEvos.sumOf { it.ratePct.toDouble() }.toFloat()
        val tailoredRange = tailoredEvos.sumOf { it.rangePct.toDouble() }.toFloat()
        val tailoredCritRate = tailoredEvos.sumOf { it.critRatePct.toDouble() }.toFloat()
        val tailoredCritDamage = tailoredEvos.sumOf { it.critDamagePct.toDouble() }.toFloat()
        val tailoredPierce = tailoredEvos.sumOf { it.piercePct.toDouble() }.toFloat()
        val tailoredSplash = tailoredEvos.sumOf { it.splashPct.toDouble() }.toFloat()
        val tailoredGold = tailoredEvos.sumOf { it.goldPct.toDouble() }.toFloat()
        val tailoredAura = tailoredEvos.sumOf { it.auraPct.toDouble() }.toFloat()

        val eventSpdBonus = if (activeWaveEvent == WaveEvent.HASTE_STORM) 0.35f else 0f
        val eventCritBonus = if (activeWaveEvent == WaveEvent.CRIT_PARTY) 0.25f else 0f
        val eventCritDmgBonus = if (activeWaveEvent == WaveEvent.CRIT_PARTY) 0.35f else 0f

        val relicAuraOverdrive = RelicCatalog.totalStacks(relics, RelicId.AURA_OVERDRIVE) * 0.45f + genericRelicAura + permAura + supSynAmp + evoMegaAura * 0.50f + tailoredAura
        val overdriveAmp = if (tower.overdriveTimer > 0f) 1.7f else 1f
        val selfAuraAmp = (1f + mitama.auraAmp + relicAuraOverdrive) * overdriveAmp

        val emitAtk = BalanceFormulas.auraStatAtLevel(type.auraAtkBonus, tower.level) * selfAuraAmp
        val emitSpd = (BalanceFormulas.auraStatAtLevel(type.auraSpdBonus, tower.level) + evoWarDrum * 0.25f) * selfAuraAmp
        val emitCritRate = BalanceFormulas.auraStatAtLevel(type.auraCritRateBonus, tower.level) * selfAuraAmp
        val emitCritDmg = BalanceFormulas.auraStatAtLevel(type.auraCritDmgBonus, tower.level) * selfAuraAmp
        val emitPierce = BalanceFormulas.auraStatAtLevel(type.auraPierceBonus, tower.level) * selfAuraAmp
        val emitRange = BalanceFormulas.auraStatAtLevel(type.auraRangeBonus, tower.level) * selfAuraAmp

        var sumAtk = 0f
        var sumSpd = 0f
        var sumCritRate = 0f
        var sumCritDmg = 0f
        var sumPierce = 0f
        var sumRange = 0f
        val eligibleAuras = mutableListOf<TowerInstance>()
        for (other in towers) {
            if (other.id == tower.id || !other.type.emitsAura) continue
            val otherRange = getAuraRangeTiles(other)
            val dist = hypot((tower.gx - other.gx).toFloat(), (tower.gy - other.gy).toFloat())
            if (dist <= otherRange + 0.05f) {
                eligibleAuras.add(other)
            }
        }
        val auraSources = eligibleAuras.size
        eligibleAuras.sortByDescending { it.level }
        val effectiveAuras = eligibleAuras.take(3)
        val auraWeights = listOf(1.0f, 0.45f, 0.20f)

        effectiveAuras.forEachIndexed { index, other ->
            val otherMitama = MitamaGenerator.computeBonus(equippedSoulsProvider(other.id))
            val otherWarDrum = other.evolutionStacks(TowerEvolution.WAR_DRUM)
            val otherMega = other.evolutionStacks(TowerEvolution.MEGA_AURA)
            val otherOverdrive = RelicCatalog.totalStacks(relics, RelicId.AURA_OVERDRIVE) * 0.45f + genericRelicAura + permAura + supSynAmp + otherMega * 0.50f
            val weight = auraWeights[index]
            val amp = (1f + otherMitama.auraAmp + otherOverdrive) * (if (other.overdriveTimer > 0f) 1.7f else 1f) * weight
            sumAtk += BalanceFormulas.auraStatAtLevel(other.type.auraAtkBonus, other.level) * amp
            sumSpd += (BalanceFormulas.auraStatAtLevel(other.type.auraSpdBonus, other.level) + otherWarDrum * 0.25f) * amp
            sumCritRate += BalanceFormulas.auraStatAtLevel(other.type.auraCritRateBonus, other.level) * amp
            sumCritDmg += BalanceFormulas.auraStatAtLevel(other.type.auraCritDmgBonus, other.level) * amp
            sumPierce += BalanceFormulas.auraStatAtLevel(other.type.auraPierceBonus, other.level) * amp
            sumRange += BalanceFormulas.auraStatAtLevel(other.type.auraRangeBonus, other.level) * amp
        }

        val overdriveDmgMult = if (tower.overdriveTimer > 0f) 1.35 else 1.0
        val overdriveRateMult = if (tower.overdriveTimer > 0f) 2.0f else 1.0f
        val overdrivePierceBonus = if (tower.overdriveTimer > 0f) 0.12f else 0f

        val comboAtkBonus = when {
            comboCount >= 100 -> 0.30f
            comboCount >= 50 -> 0.15f
            else -> 0f
        }
        val comboSpdBonus = when {
            comboCount >= 100 -> 0.45f
            comboCount >= 50 -> 0.30f
            comboCount >= 25 -> 0.18f
            comboCount >= 10 -> 0.10f
            else -> 0f
        }
        val comboCritBonus = when {
            comboCount >= 100 -> 0.20f
            comboCount >= 50 -> 0.15f
            comboCount >= 25 -> 0.08f
            else -> 0f
        }
        val comboGoldBonus = when {
            comboCount >= 100 -> 0.30f
            comboCount >= 25 -> 0.18f
            comboCount >= 10 -> 0.08f
            else -> 0f
        }

        val rawCritRate = 0.05f + relicCrit + sumCritRate + mitama.critRate + comboCritBonus + mixCritBonus + eventCritBonus + evoCritCannon * 0.24f + tailoredCritRate
        val totalCritRate = rawCritRate.coerceIn(0f, 1f)
        val excessCrit = (rawCritRate - 1f).coerceAtLeast(0f)
        val convInfo = equipSkillInfo(souls, MitamaSet.CRIT_CONVERTER)
        val critConvBonus = if (convInfo.first > 0f) excessCrit * (3.0f * convInfo.first) else 0f
        val totalCritDmg = 1.6f + relicCritDmg + sumCritDmg + mitama.critDmg + eventCritDmgBonus + evoCritCannon * 0.70f + tailoredCritDamage

        val baseDmg = BalanceFormulas.towerDamageAtLevel(type.baseDamage, tower.level)
        val supportGoldRainAtk = if (type.category == TowerCategory.SUPPORT) evoGoldRain * 0.30f else 0f
        val totalDmg = baseDmg * (1f + relicAtk + sumAtk + comboAtkBonus + atkSynBonus + evoShatter * 0.48f + evoBlast * 0.38f + tailoredDamage + critConvBonus + supportGoldRainAtk).coerceAtLeast(0.3f) * overdriveDmgMult

        val baseRate = BalanceFormulas.towerRateAtLevel(type.attackRate, tower.level)
        val debuffMult = if (tower.slowAuraTimer > 0f) (1f - tower.slowAuraFactor).coerceAtLeast(0.35f) else 1f
        val maxAllowedRate = maxOf(type.attackRate * 3.1f, 4.5f)
        val totalRate = (baseRate * (1f + relicSpd + sumSpd + comboSpdBonus + eventSpdBonus + evoPulse * 0.40f + evoRapid * 0.38f + tailoredRate).coerceAtLeast(0.4f) * debuffMult * overdriveRateMult)
            .coerceAtMost(maxAllowedRate)

        val rawRange = if (type.emitsAura) {
            getAuraRangeTiles(tower)
        } else {
            type.rangeTiles * (1f + relicReach + genericRelicRange + sumRange + mitama.rangePct + evoShatter * 0.22f + evoRapid * 0.18f + tailoredRange)
        }
        val maxAllowedRange = if (type.emitsAura) 5.5f else maxOf(type.rangeTiles * 1.90f, type.rangeTiles + 3.0f)
        val totalRange = rawRange.coerceAtMost(maxAllowedRange)

        val totalPierce = (type.basePierce + relicPierce + sumPierce + mitama.pierce + evoRapid * 0.12f + tailoredPierce + overdrivePierceBonus)
            .coerceIn(0f, 0.75f)

        val goldBonus = permGold + comboGoldBonus + mixGoldBonus + mitama.goldBonus + cursedBountyStacks * 0.55f + genericRelicGold + evoGoldRain * 0.40f + tailoredGold + (terrainGoldPerHit * 0f)

        return ComputedTowerStats(
            damage = totalDmg,
            attackRate = totalRate,
            rangeTiles = totalRange,
            critRate = totalCritRate,
            critDmg = totalCritDmg,
            pierce = totalPierce,
            auraAtkBonus = sumAtk,
            auraSpdBonus = sumSpd,
            auraCritRateBonus = sumCritRate,
            auraCritDmgBonus = sumCritDmg,
            auraPierceBonus = sumPierce,
            auraRangeBonus = sumRange,
            emitAtkBonus = emitAtk,
            emitSpdBonus = emitSpd,
            emitCritRateBonus = emitCritRate,
            emitCritDmgBonus = emitCritDmg,
            emitPierceBonus = emitPierce,
            emitRangeBonus = emitRange,
            stackedAuraSources = auraSources,
            effectHit = mitama.effectHit,
            goldBonus = goldBonus,
            activeTwoSets = mitama.activeTwoSets,
            activeFourSet = mitama.activeFourSet,
            radiantCount = mitama.radiantCount,
            overcappedCrit = excessCrit,
            terrainTile = terrain,
            isLoneWolf = isLoneWolf
        )
    }

    private fun equipSkillInfo(souls: List<MitamaSoul>, target: MitamaSet): Pair<Float, Boolean> {
        var count = 0
        var anyRadiant = false
        for (i in 0 until minOf(3, souls.size)) {
            val s = souls[i]
            if (s.set == target) {
                count++
                if (s.isRadiant) anyRadiant = true
            }
        }
        if (count == 0) return 0f to false
        // Duplicate copies provide a small diminishing bonus; Radiant is a side-grade,
        // not a second full multiplier. This keeps all proc effects below runaway scaling.
        val power = (0.72f + (count - 1) * 0.10f + (if (anyRadiant) 0.10f else 0f))
            .coerceAtMost(0.92f)
        return power to anyRadiant
    }

    fun getAuraRangeTiles(aura: TowerInstance): Float {
        if (!aura.type.emitsAura) return aura.type.rangeTiles
        val perms = permBuffLevelsProvider()
        val permReach = (perms[PermBuffId.PERM_RANGE] ?: 0) * 0.03f
        val relicOverdriveReach = RelicCatalog.totalStacks(relics, RelicId.AURA_OVERDRIVE) * 0.20f
        val genericRelicRange = relics.sumOf { it.rangePct.toDouble() * it.stacks }.toFloat()
        val megaAura = aura.evolutionStacks(TowerEvolution.MEGA_AURA)
        val tailoredReach = aura.evolutions.filter { it.ownerType == aura.type }.sumOf { it.rangePct.toDouble() }.toFloat()
        val terrainReach = if (getTerrainAt(aura.gx, aura.gy) == TerrainTileKind.HIGH_GROUND) 0.25f else 0f
        return aura.type.rangeTiles * (1f + permReach + relicOverdriveReach + genericRelicRange + terrainReach + megaAura * 0.35f + tailoredReach)
    }

    fun getBuildPreviewRange(type: TowerType): Float {
        val perms = permBuffLevelsProvider()
        val permReach = (perms[PermBuffId.PERM_RANGE] ?: 0) * 0.03f
        val relicOverdriveReach = if (type.emitsAura) RelicCatalog.totalStacks(relics, RelicId.AURA_OVERDRIVE) * 0.20f else 0f
        val genericRelicRange = relics.sumOf { it.rangePct.toDouble() * it.stacks }.toFloat()
        return type.rangeTiles * (1f + permReach + relicOverdriveReach + genericRelicRange)
    }

    fun getBuildPreviewMinRange(type: TowerType): Float = type.minRangeTiles

    fun getAuraLinks(): List<Triple<TowerInstance, TowerInstance, Long>> {
        val links = mutableListOf<Triple<TowerInstance, TowerInstance, Long>>()
        for (aura in towers) {
            if (!aura.type.emitsAura) continue
            val r = getAuraRangeTiles(aura)
            for (target in towers) {
                if (target.id == aura.id) continue
                val d = hypot((target.gx - aura.gx).toFloat(), (target.gy - aura.gy).toFloat())
                if (d <= r + 0.05f) {
                    links.add(Triple(aura, target, aura.type.accentHex))
                }
            }
        }
        return links
    }

    fun tick(rawDt: Float) {
        val frameTime = SimulationTiming.resolve(rawDt, speedMultiplier)
        val dt = frameTime.simulationDelta

        updateEffects(frameTime.frameDelta)
        towers.forEach {
            if (it.pulseAnim > 0f) it.pulseAnim = (it.pulseAnim - frameTime.frameDelta * 2.5f).coerceAtLeast(0f)
            if (it.overdriveTimer > 0f) it.overdriveTimer = (it.overdriveTimer - dt).coerceAtLeast(0f)
        }

        if (status == GameStatus.PREPARING) {
            if (autoNextWave && nextWaveTimer > 0f && wave > 1) {
                nextWaveTimer -= frameTime.frameDelta
                if (nextWaveTimer <= 0f) startNextWave()
            }
            updateTowers(dt, allowMonsters = false)
            updateProjectiles(dt)
            updateGroundZones(dt)
            updateLawnmowers(dt)
            frameVersion++
            return
        }

        if (status != GameStatus.RUNNING) return

        // Decay combo fever timer
        if (comboTimer > 0f) {
            comboTimer = (comboTimer - dt).coerceAtLeast(0f)
            if (comboTimer <= 0f) comboCount = 0
        }

        // Relic: CHRONO_RIFT — periodic map-wide 1.2s freeze + 4% missing-HP TRUE burst!
        val chronoStacks = RelicCatalog.totalStacks(relics, RelicId.CHRONO_RIFT)
        if (chronoStacks > 0 && monsters.isNotEmpty()) {
            chronoRiftTimer -= dt
            if (chronoRiftTimer <= 0f) {
                chronoRiftTimer = 9.0f
                val cx = map.cols * 0.5f
                val cy = map.rows * 0.5f
                rings.add(RingEffect(nextId(), cx, cy, 11.5f, 0xFF3B82F6, 0.65f, 0.65f))
                spawnFloatingText(cx, cy - 0.5f, "⏳ 时停裂缝 · 冻结全场!", 0xFF60A5FA, true)
                monsters.toList().forEach { m ->
                    val freezeDur = if (m.bossType != null) 0.65f else 1.2f
                    m.freezeTimer = maxOf(m.freezeTimer, freezeDur)
                    val missingHp = (m.maxHp - m.hp).coerceAtLeast(m.maxHp * 0.12)
                    val riftDmg = missingHp * 0.04 * chronoStacks
                    applySecondaryDamage(m, riftDmg, DamageType.TRUE, 1f, null)
                }
            }
        }

        // Decrement boss/curse debuffs on towers + WAR_DRUM evolution mini-overdrive pulse!
        towers.forEach { t ->
            if (t.sealTimer > 0f) t.sealTimer = (t.sealTimer - dt).coerceAtLeast(0f)
            if (t.slowAuraTimer > 0f) {
                t.slowAuraTimer = (t.slowAuraTimer - dt).coerceAtLeast(0f)
                if (t.slowAuraTimer <= 0f) t.slowAuraFactor = 0f
            }
            val drumStacks = t.evolutionStacks(TowerEvolution.WAR_DRUM)
            if (drumStacks > 0) {
                t.warDrumTimer -= dt
                if (t.warDrumTimer <= 0f) {
                    t.warDrumTimer = (6.5f - drumStacks * 1.2f).coerceAtLeast(3.8f)
                    val allies = towers.filter { other ->
                        other.id != t.id && other.type.category == TowerCategory.ATTACK &&
                            hypot((other.gx - t.gx).toFloat(), (other.gy - t.gy).toFloat()) <= getAuraRangeTiles(t) + 0.4f
                    }
                    allies.forEach { ally ->
                        ally.overdriveTimer = maxOf(ally.overdriveTimer, 1.8f + drumStacks * 0.6f)
                        rings.add(RingEffect(nextId(), ally.gx + 0.5f, ally.gy + 0.5f, 0.9f, 0xFFEC4899, 0.35f, 0.35f))
                    }
                    if (allies.isNotEmpty()) {
                        spawnFloatingText(t.gx + 0.5f, t.gy.toFloat(), "🥁 狂热节拍!", 0xFFEC4899)
                    }
                }
            }
        }

        // PvZ Falling Sun & Sunflower bonus sun
        sunSpawnTimer -= dt
        if (sunSpawnTimer <= 0f) {
            val sunflowers = towers.filter { it.type == TowerType.GALE_FAN }
            val goldRushScale = if (activeWaveEvent == WaveEvent.GOLD_RUSH) 0.58f else 1f
            sunSpawnTimer = (10.5f - sunflowers.size * 1.9f).coerceAtLeast(4.5f) * goldRushScale
            if (sunOrbs.size < if (activeWaveEvent == WaveEvent.GOLD_RUSH) 6 else 3) {
                val sunVal = (16 + wave * 0.8f).toInt().coerceAtMost(35)
                val (sx, sy) = if (sunflowers.isNotEmpty() && Random.nextFloat() < 0.72f) {
                    val f = sunflowers[Random.nextInt(sunflowers.size)]
                    (f.gx + 0.5f + (Random.nextFloat() - 0.5f) * 0.7f).coerceIn(0.8f, map.cols - 0.8f) to
                        (f.gy + 0.5f + (Random.nextFloat() - 0.5f) * 0.5f).coerceIn(0.8f, map.rows - 0.8f)
                } else {
                    (2f + Random.nextFloat() * (map.cols - 4f)) to (1.0f + Random.nextFloat() * (map.rows - 2.0f))
                }
                sunOrbs.add(SunOrb(nextId(), sx, sy, sunVal, 9.5f, 9.5f))
            }
        }
        val orbIt = sunOrbs.iterator()
        while (orbIt.hasNext()) {
            val orb = orbIt.next()
            orb.life -= dt
            if (orb.life <= 0f) {
                val autoGold = (orb.goldValue * 0.5f).roundToInt().coerceAtLeast(8)
                addGold(autoGold)
                spawnFloatingText(orb.x, orb.y - 0.1f, "+${autoGold}阳光", 0xFFFFD166)
                orbIt.remove()
            }
        }

        if (spawnQueue.isNotEmpty()) {
            spawnTimer -= dt
            if (spawnTimer <= 0f) {
                val kind = spawnQueue.removeFirst()
                val routeIdx = spawnRouteCursor % map.paths.size
                spawnRouteCursor++
                val bossOverride = if (kind == MonsterKind.BOSS && bossTypeQueue.isNotEmpty()) {
                    bossTypeQueue.removeFirst()
                } else null
                spawnMonster(kind, pathIndex = routeIdx, bossTypeOverride = bossOverride)
                // Formations now have distinct battlefield pacing, not just different enemy recipes.
                // Swarms arrive in rapid bursts; armor advances in deliberate heavy waves;
                // shield and elite formations keep pressure between those extremes.
                val baseInterval = when {
                    difficulty == DifficultyMode.SIEGE -> 0.28f
                    difficulty == DifficultyMode.ZOMBIE -> if (kind == MonsterKind.SWARM || kind == MonsterKind.FAST) 0.19f else 0.27f
                    kind == MonsterKind.SWARM -> 0.23f
                    wave % 10 == 0 -> 0.54f
                    nextWaveFormation == WaveFormation.RUSH_SWARM -> 0.29f
                    nextWaveFormation == WaveFormation.IRON_PHALANX -> 0.56f
                    nextWaveFormation == WaveFormation.ARCANE_SHIELD -> 0.35f
                    nextWaveFormation == WaveFormation.ELITE_VANGUARD -> 0.38f
                    else -> 0.41f
                }
                val multiScale = when (map.paths.size) {
                    1 -> 1.0f
                    2 -> 0.86f
                    3 -> 0.78f
                    else -> 0.72f
                }
                val modeInterval = when (difficulty) {
                    DifficultyMode.SIEGE -> 0.78f
                    DifficultyMode.ZOMBIE -> 0.72f
                    else -> 1f
                }
                val zombieSurgeScale = if (
                    difficulty == DifficultyMode.ZOMBIE && wave >= 5 &&
                    wave % 5 == 0 && wave % 10 != 0
                ) 0.76f else 1f
                spawnTimer = baseInterval * multiScale * modeInterval * zombieSurgeScale
            }
        }

        updateMonsters(dt)
        updateGroundZones(dt)
        updateLawnmowers(dt)
        updateTowers(dt, allowMonsters = true)
        updateProjectiles(dt)

        if (spawnQueue.isEmpty() && monsters.isEmpty() && status == GameStatus.RUNNING) {
            onWaveCleared()
        }

        frameVersion++
    }

    private fun updateGroundZones(dt: Float) {
        if (groundZones.isEmpty()) return
        val it = groundZones.iterator()
        while (it.hasNext()) {
            val z = it.next()
            z.life -= dt
            if (z.life <= 0f) {
                it.remove()
                continue
            }
            z.tickTimer -= dt
            val doTick = z.tickTimer <= 0f
            if (doTick) z.tickTimer = 0.40f
            if (z.kind == GroundZoneKind.CORROSION) {
                towers.filter {
                    hypot(it.gx + 0.5f - z.x, it.gy + 0.5f - z.y) <= z.radius
                }.forEach { tower ->
                    tower.corrosionTimer = maxOf(tower.corrosionTimer, 0.65f)
                }
            }
            val affected = monsters.filter { it.hp > 0.0 && hypot(it.x - z.x, it.y - z.y) <= z.radius }
            val zoneOwner = if (doTick) towers.firstOrNull { t -> t.id == z.ownerTowerId } else null
            val zonePierce = if (z.kind == GroundZoneKind.MUD && zoneOwner != null) computeTowerStats(zoneOwner).pierce else 0f
            for (m in affected) {
                if (z.kind == GroundZoneKind.MUD) {
                    m.slowAmount = maxOf(m.slowAmount, z.slowAmount)
                    m.slowTimer = maxOf(m.slowTimer, 0.55f)
                    if (doTick && z.dps > 0.0) {
                        applySecondaryDamage(m, z.dps * 0.40, DamageType.PHYSICAL, zonePierce, zoneOwner)
                    }
                } else if (z.kind == GroundZoneKind.NAPALM) {
                    m.dodgeDisabledTimer = maxOf(m.dodgeDisabledTimer, 1.0f)
                    if (doTick) {
                        val fireMult = if (MonsterAffix.FIREPROOF in m.affixes) 0.4 else 1.0
                        applySecondaryDamage(m, z.dps * 0.40 * fireMult, DamageType.TRUE, 1f, zoneOwner)
                    }
                }
            }
        }
    }

    private fun spawnGroundZone(
        x: Float,
        y: Float,
        radius: Float,
        kind: GroundZoneKind,
        dps: Double,
        slowAmount: Float,
        life: Float,
        ownerTowerId: String
    ) {
        if (groundZones.count { it.kind == kind } >= 6) {
            val idx = groundZones.indexOfFirst { it.kind == kind }
            if (idx >= 0) groundZones.removeAt(idx)
        }
        groundZones.add(
            GroundZone(
                id = nextId(),
                x = x,
                y = y,
                radius = radius,
                kind = kind,
                dps = dps,
                slowAmount = slowAmount,
                life = life,
                maxLife = life,
                ownerTowerId = ownerTowerId
            )
        )
    }

    private fun updateLawnmowers(dt: Float) {
        if (lawnmowers.isEmpty()) return
        val it = lawnmowers.iterator()
        while (it.hasNext()) {
            val lm = it.next()
            val mPath = map.paths[lm.pathIndex.coerceIn(0, map.paths.lastIndex)]
            lm.progress -= 10.5f * dt
            if (lm.progress <= 0f) {
                lawnmowerHitBossIds.remove(lm.id)
                it.remove()
                continue
            }
            val idx = lm.progress.toInt().coerceIn(0, mPath.lastIndex - 1)
            val frac = lm.progress - idx
            val p1 = mPath[idx]
            val p2 = mPath[idx + 1]
            lm.x = p1.first + (p2.first - p1.first) * frac + 0.5f
            lm.y = p1.second + (p2.second - p1.second) * frac + 0.5f

            val hitBossSet = lawnmowerHitBossIds.getOrPut(lm.id) { HashSet() }
            val current = monsters.toList()
            for (m in current) {
                if (m.hp <= 0.0) continue
                if (hypot(m.x - lm.x, m.y - lm.y) <= 0.95f) {
                    if (m.bossType != null) {
                        if (hitBossSet.add(m.id)) {
                            val dmg = m.maxHp * 0.30
                            m.hp -= dmg
                            m.stunTimer = maxOf(m.stunTimer, 2.2f)
                            m.hitFlash = 1f
                            rings.add(RingEffect(nextId(), m.x, m.y, 1.5f, 0xFFFF595E, 0.35f, 0.35f))
                            spawnFloatingText(m.x, m.y - 0.3f, "割草机重创!", 0xFFFF595E, true)
                            if (m.hp <= 0.0 && monsters.remove(m)) {
                                handleMonsterDeath(m, null)
                            }
                        }
                    } else {
                        m.hp = 0.0
                        rings.add(RingEffect(nextId(), m.x, m.y, 1.0f, 0xFFFF595E, 0.25f, 0.25f))
                        if (monsters.remove(m)) {
                            handleMonsterDeath(m, null)
                        }
                    }
                }
            }
        }
    }

    private fun spawnMonster(
        kind: MonsterKind,
        atProgress: Float = 0f,
        isSummoned: Boolean = false,
        hpScale: Double = 1.0,
        pathIndex: Int = 0,
        isTreasure: Boolean = false,
        bossTypeOverride: BossType? = null
    ) {
        val bossType = if (kind == MonsterKind.BOSS) (bossTypeOverride ?: BossType.forBossWave(wave)) else null
        val affixes = if (isSummoned || isTreasure) emptyList() else MonsterAffix.rollForMonster(wave, kind, difficulty)

        var hpMult = (bossType?.hpMult ?: kind.hpMult) * hpScale
        var armorMult = bossType?.armorMult ?: kind.armorMult
        val magicResistMult = bossType?.magicResistMult ?: kind.magicResistMult
        var speedMult = bossType?.speedMult ?: kind.speedMult
        var goldMult = kind.goldMult
        val isRottingBrute = difficulty == DifficultyMode.ZOMBIE &&
            kind == MonsterKind.ELITE && !isSummoned && wave >= 8 &&
            Random.nextFloat() < if (activeWaveEvent == WaveEvent.ZOMBIE_BLOOD_MOON) 0.34f else 0.22f
        val isZombieScreamer = difficulty == DifficultyMode.ZOMBIE &&
            kind == MonsterKind.FAST && !isSummoned && wave >= 6 &&
            Random.nextFloat() < if (activeWaveEvent == WaveEvent.ZOMBIE_BLOOD_MOON) 0.28f else 0.18f
        val isZombieExploder = difficulty == DifficultyMode.ZOMBIE &&
            kind == MonsterKind.FAST && !isSummoned && wave >= 7 &&
            !isZombieScreamer && Random.nextFloat() < 0.12f
        val isZombieBroodmother = difficulty == DifficultyMode.ZOMBIE &&
            kind == MonsterKind.ELITE && !isSummoned && wave >= 10 &&
            !isRottingBrute && Random.nextFloat() < 0.12f
        val isZombieArmoredKing = difficulty == DifficultyMode.ZOMBIE &&
            kind == MonsterKind.ARMORED && !isSummoned && wave >= 15 &&
            Random.nextFloat() < 0.10f
        if (isZombieScreamer) {
            hpMult *= 1.85
            armorMult *= 1.12
            speedMult *= 0.82f
        }
        if (isRottingBrute) {
            hpMult *= 3.2
            armorMult *= 1.30
            speedMult *= 0.52f
        }
        if (isZombieExploder) {
            hpMult *= 1.25
            speedMult *= 1.08f
            goldMult *= 1.25f
        }
        if (isZombieBroodmother) {
            hpMult *= 1.85
            armorMult *= 1.10
            speedMult *= 0.78f
            goldMult *= 1.55f
        }
        if (isZombieArmoredKing) {
            hpMult *= 2.30
            armorMult *= 1.75
            speedMult *= 0.62f
            goldMult *= 1.80f
        }

        val typedMinWave = typedShieldMinWave(difficulty)
        val trueEliteMinWave = trueShieldEliteMinWave(difficulty)
        var physRatio = when {
            bossType != null -> 0.16
            wave >= typedMinWave && kind == MonsterKind.ARMORED -> 0.28
            wave >= typedMinWave && kind == MonsterKind.ELITE -> 0.20
            else -> 0.0
        }
        var magicRatio = when {
            bossType != null -> 0.16
            wave >= typedMinWave && kind == MonsterKind.SHIELDED -> 0.32
            wave >= typedMinWave && kind == MonsterKind.ELITE -> 0.20
            else -> 0.0
        }
        var trueRatio = when {
            bossType != null -> 0.10
            wave >= trueEliteMinWave && kind == MonsterKind.ELITE -> 0.14
            else -> 0.0
        }

        affixes.forEach { affix ->
            when (affix) {
                MonsterAffix.SWIFT -> speedMult *= 1.24f
                MonsterAffix.IRON_SKIN -> armorMult *= if (bossType != null) 1.25 else 1.45
                MonsterAffix.VIGOROUS -> hpMult *= if (bossType != null) 1.22 else 1.40
                MonsterAffix.BOUNTY_MARK -> {
                    hpMult *= 1.25
                    goldMult *= 1.60f
                }
                MonsterAffix.SHIELDED -> {
                    val scale = if (bossType != null) 0.5 else 1.0
                    physRatio += 0.20 * scale
                    magicRatio += 0.20 * scale
                    trueRatio += 0.10 * scale
                }
                else -> Unit
            }
        }

        val cursedArmorMult = 1.0 + RelicCatalog.totalStacks(relics, RelicId.CURSED_IRON_TRIAL) * 0.30
        val cursedSpeedMult = 1f + RelicCatalog.totalStacks(relics, RelicId.CURSED_BLOOD_BOUNTY) * 0.16f

        val baseHp = BalanceFormulas.monsterBaseHp(wave, difficulty) * hpMult
        val baseArmor = BalanceFormulas.monsterBaseArmor(wave, difficulty) * armorMult * cursedArmorMult
        val baseMagicResist = BalanceFormulas.monsterBaseMagicResist(wave, difficulty) * magicResistMult * cursedArmorMult
        val waveSpeedBonus = (1f + (wave - 1) * 0.007f).coerceAtMost(1.65f)
        val speed = 1.15f * speedMult * waveSpeedBonus * difficulty.speedMult * cursedSpeedMult
        val genericRelicGold = relics.sumOf { it.goldPct.toDouble() * it.stacks }.toFloat()
        val goldBonus = RelicCatalog.totalStacks(relics, RelicId.CURSED_BLOOD_BOUNTY) * 0.55f + genericRelicGold
        val reward = if (isSummoned) {
            (BalanceFormulas.goldPerKill(wave, kind, goldBonus) * 0.45).roundToInt().coerceAtLeast(1)
        } else {
            (BalanceFormulas.goldPerKill(wave, kind, goldBonus) * (goldMult / kind.goldMult)).roundToInt().coerceAtLeast(2)
        }
        val physShield = baseHp * physRatio
        val magicShield = baseHp * magicRatio
        val trueShield = baseHp * trueRatio
        val hitShield = if (kind == MonsterKind.SHIELDED && (wave >= shieldMonsterMinWave(difficulty) || nextWaveFormation == WaveFormation.ARCANE_SHIELD)) {
            (4 + wave / 6).coerceAtMost(14)
        } else 0
        val extraLaps = if (bossType != null) (if (map.path.size >= 55) 1 else 2) else 0
        val maxLaps = if (bossType != null) extraLaps + 1 else 1

        val safeIdx = pathIndex.coerceIn(0, map.paths.lastIndex)
        val path = map.paths[safeIdx]
        val clampedProg = atProgress.coerceIn(0f, (path.size - 1).toFloat())
        val idx = clampedProg.toInt().coerceIn(0, path.lastIndex - 1)
        val frac = clampedProg - idx
        val p1 = path[idx]
        val p2 = path[idx + 1]
        val sx = p1.first + (p2.first - p1.first) * frac + 0.5f
        val sy = p1.second + (p2.second - p1.second) * frac + 0.5f

        monsters.add(
            Monster(
                id = nextId(),
                kind = kind,
                wave = wave,
                progress = clampedProg,
                x = sx,
                y = sy,
                maxHp = baseHp,
                hp = baseHp,
                baseArmor = baseArmor,
                baseMagicResist = baseMagicResist,
                speedTilesPerSec = speed,
                goldReward = reward,
                affixes = affixes,
                physShield = physShield,
                maxPhysShield = physShield,
                magicShield = magicShield,
                maxMagicShield = magicShield,
                trueShield = trueShield,
                maxTrueShield = trueShield,
                hitShield = hitShield,
                maxHitShield = hitShield,
                bossType = bossType,
                skillCooldown = when {
                    isSummoned -> 0f
                    bossType != null -> bossType.skillCooldown * 0.35f
                    else -> kind.skillCooldown * 0.55f
                },
                skillMaxCooldown = if (isSummoned) 0f else (bossType?.skillCooldown ?: kind.skillCooldown),
                isSummoned = isSummoned,
                pathIndex = safeIdx,
                tileAttackCooldown = if (bossType != null) 1.8f else 0f,
                lapsRemaining = extraLaps,
                maxLaps = maxLaps,
                isTreasure = isTreasure,
                isZombieInfected = difficulty == DifficultyMode.ZOMBIE,
                isRottingBrute = isRottingBrute,
                isZombieScreamer = isZombieScreamer,
                isZombieExploder = isZombieExploder,
                isZombieBroodmother = isZombieBroodmother,
                isZombieArmoredKing = isZombieArmoredKing,
                zombieScreamCooldown = 3.2f + Random.nextFloat() * 1.2f,
                zombieBroodCooldown = 5.5f + Random.nextFloat() * 1.5f
            )
        )
        if (isRottingBrute) {
            rings.add(RingEffect(nextId(), sx, sy, 1.65f, 0xFF9BC53D, 0.65f, 0.65f))
            spawnFloatingText(sx, sy - 0.65f, "☣ 腐烂巨尸！", 0xFFB7D94B, true)
        }
        if (isZombieExploder) spawnFloatingText(sx, sy - 0.52f, "💣 爆裂感染者", 0xFFFF8A65, true)
        if (isZombieBroodmother) spawnFloatingText(sx, sy - 0.52f, "🪱 寄生母体", 0xFFD8A4E8, true)
        if (isZombieArmoredKing) spawnFloatingText(sx, sy - 0.52f, "👑 装甲尸王", 0xFFB8A6FF, true)
    }

    private fun absorbByShield(monster: Monster, rawDmg: Double, type: DamageType): Pair<Double, Boolean> {
        val shieldBreakMult = 1.0 + RelicCatalog.totalStacks(relics, RelicId.SHIELD_BREAKER) * 1.0
        var remaining = rawDmg
        var hitShield = false
        when (type) {
            DamageType.PHYSICAL -> if (monster.physShield > 0.0) {
                val effDmg = remaining * shieldBreakMult
                val absorbed = effDmg.coerceAtMost(monster.physShield)
                monster.physShield -= absorbed
                remaining = (effDmg - absorbed) / shieldBreakMult
                hitShield = absorbed > 0.0
            }
            DamageType.MAGIC -> if (monster.magicShield > 0.0) {
                val effDmg = remaining * shieldBreakMult
                val absorbed = effDmg.coerceAtMost(monster.magicShield)
                monster.magicShield -= absorbed
                remaining = (effDmg - absorbed) / shieldBreakMult
                hitShield = absorbed > 0.0
            }
            DamageType.TRUE -> if (monster.trueShield > 0.0) {
                val effDmg = remaining * shieldBreakMult
                val absorbed = effDmg.coerceAtMost(monster.trueShield)
                monster.trueShield -= absorbed
                remaining = (effDmg - absorbed) / shieldBreakMult
                hitShield = absorbed > 0.0
            }
        }
        return remaining.coerceAtLeast(0.0) to hitShield
    }

    private fun updateMonsters(dt: Float) {
        if (difficulty == DifficultyMode.SIEGE) {

        // Enemies can stop beside a tower and batter it down in the siege expedition.
        towers.toList().forEach { tower ->
            val underAttack = monsters.any {
                it.hp > 0.0 && hypot(it.x - (tower.gx + 0.5f), it.y - (tower.gy + 0.5f)) <= 1.18f
            }
            if (underAttack) {
                tower.siegeRecoveryDelay = 4.5f
            } else if (tower.siegeRecoveryDelay > 0f) {
                tower.siegeRecoveryDelay = (tower.siegeRecoveryDelay - dt).coerceAtLeast(0f)
            } else if (tower.durability < tower.maxDurability) {
                tower.durability = (tower.durability + tower.maxDurability * 0.035 * dt).coerceAtMost(tower.maxDurability)
            }
        }

        }
        monsters.forEach { it.warlordBoosted = false }
        val warlords = monsters.filter { MonsterAffix.WARLORD_AURA in it.affixes }
        for (wl in warlords) {
            for (other in monsters) {
                if (other.id != wl.id && hypot(other.x - wl.x, other.y - wl.y) <= 2.5f) {
                    other.warlordBoosted = true
                }
            }
        }

        val currentMonsters = monsters.toList()
        val deadMonsters = mutableListOf<Monster>()
        val leakedMonsters = mutableListOf<Monster>()

        for (m in currentMonsters) {
            if (!m.hp.isFinite() || m.hp <= 0.0) {
                m.hp = 0.0
                deadMonsters.add(m)
                continue
            }
            m.spawnAge += dt

            // Broodmothers hatch at most three fragile runners. Summons never reproduce.
            if (difficulty == DifficultyMode.ZOMBIE && m.isZombieBroodmother && m.zombieBroodHatches < 3 &&
                m.stunTimer <= 0f && m.freezeTimer <= 0f) {
                m.zombieBroodCooldown -= dt
                if (m.zombieBroodCooldown <= 0f) {
                    m.zombieBroodHatches++
                    m.zombieBroodCooldown = 6.8f
                    spawnMonster(
                        kind = MonsterKind.SWARM,
                        atProgress = m.progress,
                        isSummoned = true,
                        hpScale = 0.30,
                        pathIndex = m.pathIndex
                    )
                    rings.add(RingEffect(nextId(), m.x, m.y, 1.55f, 0xFFB65FCF, 0.38f, 0.38f))
                    spawnFloatingText(m.x, m.y - 0.48f, "🪱 寄生孵化 ${m.zombieBroodHatches}/3", 0xFFD8A4E8, true)
                }
            }

            // Zombie-only screamer: briefly accelerates a capped group of nearby infected.
            if (difficulty == DifficultyMode.ZOMBIE && m.isZombieScreamer) {
                m.zombieScreamCooldown -= dt
                if (m.zombieScreamCooldown <= 0f) {
                    m.zombieScreamCooldown = 7.2f
                    val rallied = monsters
                        .filter {
                            it.id != m.id && it.hp > 0.0 && it.isZombieInfected &&
                                it.pathIndex == m.pathIndex &&
                                it.frenzyTimer < 1.35f &&
                                hypot(it.x - m.x, it.y - m.y) <= if (zombieHordeMastery) 4.7f else if (zombieHordeStudy) 4.0f else 3.25f
                        }
                        .sortedBy { hypot(it.x - m.x, it.y - m.y) }
                        .take(if (zombieHordeMastery) 9 else if (zombieHordeStudy) 7 else 5)
                    var corrosionRallied = 0
                    rallied.forEach { ally ->
                        val standingInCorrosion = groundZones.any { zone ->
                            zone.kind == GroundZoneKind.CORROSION &&
                                hypot(ally.x - zone.x, ally.y - zone.y) <= zone.radius
                        }
                        ally.frenzyTimer = maxOf(ally.frenzyTimer, if (standingInCorrosion) 2.35f else if (zombieHordeMastery) 2.2f else if (zombieHordeStudy) 1.7f else 1.35f)
                        if (standingInCorrosion) corrosionRallied++
                        // The scream synchronizes nearby plague carriers, hastening their next heal pulse.
                        if (ally.kind == MonsterKind.SHIELDED) {
                            ally.zombieAuraCooldown = (ally.zombieAuraCooldown - 2.0f).coerceAtLeast(0.25f)
                        }
                    }
                    if (rallied.isNotEmpty()) {
                        rings.add(RingEffect(nextId(), m.x, m.y, 3.25f, 0xFFFF4D6D, 0.52f, 0.52f))
                        val syncedCarriers = rallied.count { it.kind == MonsterKind.SHIELDED }
                        val callout = when {
                            corrosionRallied > 0 && syncedCarriers > 0 -> "📢 腐蚀共振！尸群狂奔·瘟疫加速"
                            corrosionRallied > 0 -> "📢 腐蚀共振！感染者冲刺"
                            syncedCarriers > 0 -> "📢 尖啸共振！尸群冲刺·瘟疫加速"
                            else -> "📢 尖啸号令！尸群冲刺"
                        }
                        spawnFloatingText(m.x, m.y - 0.55f, callout, 0xFFFF8296, true)
                    }
                }
            }

            // Zombie-only special infected: shielded carriers pulse a modest healing aura.
            // The cooldown and target cap keep the effect readable and prevent runaway sustain.
            if (difficulty == DifficultyMode.ZOMBIE && m.kind == MonsterKind.SHIELDED) {
                m.zombieAuraCooldown -= dt
                if (m.zombieAuraCooldown <= 0f) {
                    m.zombieAuraCooldown = if (zombieInfectionMastery) 3.2f else if (zombieInfectionStudy) 4.0f else 4.8f
                    val healed = monsters
                        .filter {
                            it.id != m.id && it.hp > 0.0 &&
                                it.pathIndex == m.pathIndex &&
                                hypot(it.x - m.x, it.y - m.y) <= 2.35f &&
                                it.hp < it.maxHp
                        }
                        .sortedBy { it.hp / it.maxHp }
                        .take(if (zombieInfectionMastery) 5 else if (zombieInfectionStudy) 4 else 3)
                    healed.forEach { ally ->
                        ally.hp = (ally.hp + ally.maxHp * if (zombieInfectionMastery) 0.065 else if (zombieInfectionStudy) 0.05 else 0.035).coerceAtMost(ally.maxHp)
                        // Plague carriers also reinforce nearby infected with a small dual shield.
                        val guardShield = ally.maxHp * if (zombieInfectionMastery) 0.05 else if (zombieInfectionStudy) 0.04 else 0.025
                        ally.physShield = (ally.physShield + guardShield).coerceAtMost(ally.maxHp * 0.18)
                        ally.maxPhysShield = maxOf(ally.maxPhysShield, ally.physShield)
                        ally.magicShield = (ally.magicShield + guardShield).coerceAtMost(ally.maxHp * 0.18)
                        ally.maxMagicShield = maxOf(ally.maxMagicShield, ally.magicShield)
                    }
                    if (healed.isNotEmpty()) {
                        rings.add(RingEffect(nextId(), m.x, m.y, 2.35f, 0xFF84CC16, 0.42f, 0.42f))
                        rings.add(RingEffect(nextId(), m.x, m.y, 1.85f, 0xFF67E8F9, 0.32f, 0.32f))
                        spawnFloatingText(m.x, m.y - 0.45f, "☣ 瘟疫孢子！治疗·护盾", 0xFF84CC16, true)
                    }
                }
            }
            if (m.hitFlash > 0f) m.hitFlash = (m.hitFlash - dt * 6f).coerceAtLeast(0f)
            if (m.frenzyTimer > 0f) m.frenzyTimer = (m.frenzyTimer - dt).coerceAtLeast(0f)
            if (m.damageReductionTimer > 0f) m.damageReductionTimer = (m.damageReductionTimer - dt).coerceAtLeast(0f)
            if (m.grievousWoundsTimer > 0f) m.grievousWoundsTimer = (m.grievousWoundsTimer - dt).coerceAtLeast(0f)
            if (m.shockedTimer > 0f) m.shockedTimer = (m.shockedTimer - dt).coerceAtLeast(0f)
            if (m.bountyMarkTimer > 0f) m.bountyMarkTimer = (m.bountyMarkTimer - dt).coerceAtLeast(0f)
            if (m.dodgeDisabledTimer > 0f) m.dodgeDisabledTimer = (m.dodgeDisabledTimer - dt).coerceAtLeast(0f)
            if (m.knockbackResistTimer > 0f) m.knockbackResistTimer = (m.knockbackResistTimer - dt).coerceAtLeast(0f)
            if (m.vulnTimer > 0f) {
                m.vulnTimer = (m.vulnTimer - dt).coerceAtLeast(0f)
                if (m.vulnTimer <= 0f) m.vulnRatio = 0f
            }

            // Boss Phase 2 Enrage at 50% HP!
            val boss = m.bossType
            if (boss != null && !m.enrageTriggered && m.hp < m.maxHp * 0.50) {
                m.enrageTriggered = true
                m.frenzyTimer = maxOf(m.frenzyTimer, 4.0f)
                m.physShield += m.maxHp * 0.08
                m.maxPhysShield = maxOf(m.maxPhysShield, m.physShield)
                m.magicShield += m.maxHp * 0.08
                m.maxMagicShield = maxOf(m.maxMagicShield, m.magicShield)
                showBossBanner("⚠️ ${boss.displayName} 进入半血狂暴二阶段!", 2.8f)
                rings.add(RingEffect(nextId(), m.x, m.y, 3.0f, 0xFFFF3B30, 0.65f, 0.65f))
                spawnFloatingText(m.x, m.y - 0.55f, "⚡二阶段狂暴!", 0xFFFF3B30, true)
                onSfx(GameSfx.BOSS_WARN)
            }

            // REGEN affix
            if (MonsterAffix.REGEN in m.affixes && m.hp < m.maxHp) {
                val regenRate = if (boss != null) 0.005 else 0.018
                val healMult = if (m.grievousWoundsTimer > 0f) 0.25 else 1.0
                m.hp = (m.hp + m.maxHp * regenRate * healMult * dt).coerceAtMost(m.maxHp)
            }

            // DoTs: Burn = TRUE damage, Poison = shared MAGIC DoT
            if (m.burnTimer > 0f && m.burnStacks > 0) {
                m.burnTimer -= dt
                val fireMult = if (MonsterAffix.FIREPROOF in m.affixes) 0.4 else 1.0
                val rawTrue = m.burnDps * m.burnStacks * fireMult * dt
                val (afterShield, _) = absorbByShield(m, rawTrue, DamageType.TRUE)
                m.hp -= afterShield
                if (m.burnTimer <= 0f) {
                    m.burnStacks = 0
                    m.burnDps = 0.0
                }
            }
            if (m.poisonTimer > 0f && m.poisonStacks > 0) {
                m.poisonTimer -= dt
                m.poisonTickTimer -= dt
                if (m.poisonTickTimer <= 0f) {
                    m.poisonTickTimer = 1.0f
                    var rawPoison = m.hp * 0.004 * m.poisonStacks
                    val poisonCrit = Random.nextFloat() < m.poisonCritRate
                    if (poisonCrit) {
                        val critMult = if (MonsterAffix.CRIT_GUARD in m.affixes) m.poisonCritDmg * 0.70 else m.poisonCritDmg.toDouble()
                        rawPoison *= critMult
                    }
                    val mitigated = BalanceFormulas.applyMagicResist(rawPoison, m.baseMagicResist, 0f, m.magicShred)
                    val poisonMult = if (MonsterAffix.ANTIDOTE in m.affixes) 0.4 else 1.0
                    val (afterShield, _) = absorbByShield(m, mitigated * poisonMult, DamageType.MAGIC)
                    m.hp -= afterShield
                    if (afterShield > 0.5 && (poisonCrit || m.poisonStacks >= 3)) {
                        spawnFloatingText(
                            m.x + (Random.nextFloat() - 0.5f) * 0.25f,
                            m.y - 0.35f,
                            if (poisonCrit) "毒暴${BalanceFormulas.formatCompact(afterShield)}" else "毒×${m.poisonStacks} ${BalanceFormulas.formatCompact(afterShield)}",
                            if (poisonCrit) 0xFFBEF264 else 0xFF84CC16
                        )
                    }
                }
                if (m.poisonTimer <= 0f) {
                    m.poisonStacks = 0
                    m.poisonTickTimer = 0f
                }
            }
            if (!m.hp.isFinite() || m.hp <= 0.0) {
                m.hp = 0.0
                deadMonsters.add(m)
                continue
            }

            if (boss != null) {
                m.skillCooldown -= dt
                if (m.skillCooldown <= 0f) {
                    triggerBossSkill(m, boss)
                    m.skillCooldown = if (m.enrageTriggered) boss.skillCooldown * 0.78f else boss.skillCooldown
                }
                m.tileAttackCooldown -= dt
                if (m.tileAttackCooldown <= 0f) {
                    triggerBossTileBlockAttack(m, boss)
                    m.tileAttackCooldown = (3.8f - wave * 0.015f).coerceAtLeast(2.5f)
                }
            }

            if (m.slowTimer > 0f) {
                m.slowTimer -= dt
                if (m.slowTimer <= 0f) m.slowAmount = 0f
            }
            if (m.freezeTimer > 0f) {
                m.freezeTimer -= dt
                continue
            }
            if (m.stunTimer > 0f) {
                m.stunTimer -= dt
                continue
            }

            // Non-boss archetype skills are interruptible by hard crowd control.
            if (boss == null && m.skillMaxCooldown > 0f) {
                m.skillCooldown -= dt
                if (m.skillCooldown <= 0f) {
                    triggerMonsterSkill(m)
                    m.skillCooldown = m.skillMaxCooldown
                }
            }

            val hpRatio = (m.hp / m.maxHp).toFloat()
            var speedBonus = if (m.enrageTriggered) 0.18f else 0f
            if (m.frenzyTimer > 0f) {
                speedBonus += when (boss) {
                    BossType.TENGU -> 1.10f
                    BossType.SHUTEN -> 0.60f
                    else -> if (m.kind == MonsterKind.FAST) 0.95f else 0.45f
                }
            }
            if (MonsterAffix.SPRINT_BURST in m.affixes && hpRatio < 0.40f) speedBonus += 0.45f
            if (MonsterAffix.BLOOD_FRENZY in m.affixes) {
                val lostSteps = floor((1f - hpRatio) / 0.2f).coerceAtLeast(0f)
                speedBonus += lostSteps * 0.08f
            }
            if (m.warlordBoosted) speedBonus += 0.18f
            if (m.kind == MonsterKind.SWARM) {
                val nearbySwarm = monsters.count {
                    it.id != m.id && it.hp > 0.0 && it.kind == MonsterKind.SWARM &&
                        it.pathIndex == m.pathIndex && hypot(it.x - m.x, it.y - m.y) <= 1.65f
                }
                speedBonus += (nearbySwarm * 0.09f).coerceAtMost(0.36f)
            }

            val mPath = map.paths[m.pathIndex.coerceIn(0, map.paths.lastIndex)]
            val maxProg = (mPath.size - 1).toFloat()

            if (difficulty == DifficultyMode.SIEGE) {
                val siegeTarget = towers
                    .filter { it.durability > 0.0 }
                    .minByOrNull { hypot(it.gx + 0.5f - m.x, it.gy + 0.5f - m.y) }
                if (siegeTarget != null) {
                    val distance = hypot(siegeTarget.gx + 0.5f - m.x, siegeTarget.gy + 0.5f - m.y)
                    if (distance <= 1.18f) {
                        // Slow effects also weaken siege pressure: slowed monsters wind up attacks more slowly.
                        val siegeAttackRate = 1f - m.slowAmount.coerceIn(0f, 0.72f) * 0.65f
                        m.siegeAttackCooldown -= dt * siegeAttackRate
                        if (m.siegeAttackCooldown <= 0f) {
                            // Each monster owns its siegeAttackCooldown, so every attacker
                            // contributes its own hit. Never gate all attackers behind one tower cooldown.
                            val siegeDamage = (m.kind.coreDamage * 8.0 + wave * 1.25)
                                .coerceAtLeast(10.0)
                            siegeTarget.durability = (siegeTarget.durability - siegeDamage).coerceAtLeast(0.0)
                            siegeTarget.siegeRecoveryDelay = 4.5f
                            spawnFloatingText(
                                siegeTarget.gx + 0.5f,
                                siegeTarget.gy + 0.1f,
                                "-${siegeDamage.toInt()} 耐久",
                                0xFFFF595E,
                                true
                            )
                            rings.add(RingEffect(nextId(), siegeTarget.gx + 0.5f, siegeTarget.gy + 0.5f, 0.95f, 0xFFE63946, 0.28f, 0.28f))
                            m.siegeAttackCooldown = when (m.kind) {
                                MonsterKind.SWARM, MonsterKind.FAST -> 1.8f
                                MonsterKind.BOSS, MonsterKind.ELITE -> 3.0f
                                else -> 2.4f
                            }
                            if (siegeTarget.durability <= 0.0 && towers.remove(siegeTarget)) {
                                spawnFloatingText(siegeTarget.gx + 0.5f, siegeTarget.gy - 0.1f, "防御塔被摧毁!", 0xFFFF3B30, true)
                                showBossBanner("💥 ${siegeTarget.type.displayName} 被怪潮拆毁！", 2.0f)
                                onSfx(GameSfx.SHOOT_BOOM)
                            }
                        }
                        continue
                    }
                }
            }


            val curTile = mPath[m.progress.toInt().coerceIn(0, mPath.lastIndex)]
            val conveyorMult = map.conveyorTiles[curTile]?.speedMult ?: 1f
            val slowEventMult = when (activeWaveEvent) {
                WaveEvent.SLOW_MO -> 0.75f
                WaveEvent.ZOMBIE_NIGHT_RUSH -> 1.18f
                else -> 1f
            }
            // Zombie-only corpse terrain: infected allies surge through a brute's corrosive remains.
            // The bonus is a single capped multiplier, regardless of overlapping corrosion pools.
            val corrosionSurge = if (
                difficulty == DifficultyMode.ZOMBIE && m.isZombieInfected &&
                groundZones.any { zone ->
                    zone.kind == GroundZoneKind.CORROSION &&
                        hypot(m.x - zone.x, m.y - zone.y) <= zone.radius
                }
            ) 1.18f else 1f
            val effSpeed = m.speedTilesPerSec * (1f + speedBonus) * conveyorMult * slowEventMult * corrosionSurge * (1f - m.slowAmount.coerceIn(0f, 0.72f))
            m.progress += effSpeed * dt
            if (m.progress >= maxProg) {
                val end = mPath.last()
                if (boss != null && m.lapsRemaining > 0) {
                    m.lapsRemaining -= 1
                    val lapNow = m.maxLaps - m.lapsRemaining
                    m.progress = 0f
                    val startPt = mPath.first()
                    m.x = startPt.first + 0.5f
                    m.y = startPt.second + 0.5f
                    rings.add(RingEffect(nextId(), end.first + 0.5f, end.second + 0.5f, 2.2f, boss.accentHex, 0.55f, 0.55f))
                    rings.add(RingEffect(nextId(), m.x, m.y, 2.0f, boss.accentHex, 0.55f, 0.55f))
                    showBossBanner("${boss.displayName} 巡逻第 $lapNow/${m.maxLaps} 圈！", 2.4f)
                    spawnFloatingText(m.x, m.y - 0.3f, "第${lapNow}/${m.maxLaps}圈!", boss.accentHex, true)
                    onSfx(GameSfx.BOSS_WARN)
                    continue
                }
                if (lawnmowersLeft > 0) {
                    lawnmowersLeft--
                    lawnmowers.add(
                        LawnmowerSweep(
                            id = nextId(),
                            pathIndex = m.pathIndex,
                            progress = maxProg,
                            x = end.first + 0.5f,
                            y = end.second + 0.5f
                        )
                    )
                    onSfx(GameSfx.SHOOT_BOOM)
                    spawnFloatingText(end.first + 0.5f, end.second + 0.1f, "割草机冲锋!", 0xFFFF595E, true)
                    rings.add(RingEffect(nextId(), end.first + 0.5f, end.second + 0.5f, 2.2f, 0xFFFF595E, 0.55f, 0.55f))
                    if (boss != null) {
                        m.progress = (maxProg - 2.6f).coerceAtLeast(0f)
                        val pIdx = m.progress.toInt().coerceIn(0, mPath.lastIndex - 1)
                        val pFrac = m.progress - pIdx
                        m.x = mPath[pIdx].first + (mPath[pIdx + 1].first - mPath[pIdx].first) * pFrac + 0.5f
                        m.y = mPath[pIdx].second + (mPath[pIdx + 1].second - mPath[pIdx].second) * pFrac + 0.5f
                    } else {
                        m.hp = 0.0
                        deadMonsters.add(m)
                    }
                    continue
                }
                val extraSoul = if (MonsterAffix.SOUL_STEAL in m.affixes) 1 else 0
                val rawDamage = (boss?.coreDamage ?: m.kind.coreDamage) + extraSoul
                val dmg = if (difficulty == DifficultyMode.ZOMBIE && zombieFortificationStudy) {
                    (rawDamage * if (zombieFortificationMastery) 0.65f else 0.80f).toInt().coerceAtLeast(1)
                } else rawDamage
                coreHp = (coreHp - dmg).coerceAtLeast(0)
                onSfx(GameSfx.CORE_HIT)
                spawnFloatingText(end.first + 0.5f, end.second + 0.2f, "-$dmg", 0xFFFF3B30, true)
                rings.add(RingEffect(nextId(), end.first + 0.5f, end.second + 0.5f, 1.8f, 0xFFFF3B30, 0.45f, 0.45f))
                leakedMonsters.add(m)
                if (coreHp <= 0) {
                    status = GameStatus.GAME_OVER
                    onRunEnded(wave, kills)
                    return
                }
                continue
            }

            val idx = m.progress.toInt().coerceIn(0, mPath.lastIndex - 1)
            val frac = m.progress - idx
            val p1 = mPath[idx]
            val p2 = mPath[idx + 1]
            m.x = p1.first + (p2.first - p1.first) * frac + 0.5f
            m.y = p1.second + (p2.second - p1.second) * frac + 0.5f
        }

        if (leakedMonsters.isNotEmpty()) {
            val leakIds = leakedMonsters.map { it.id }.toSet()
            monsters.removeAll { it.id in leakIds }
        }
        deadMonsters.forEach { m ->
            if (monsters.remove(m)) {
                handleMonsterDeath(m, null)
            }
        }
    }

    private fun triggerMonsterSkill(m: Monster) {
        if (m.isSummoned || m.hp <= 0.0) return
        val nearby = monsters.filter {
            it.id != m.id && it.hp > 0.0 && it.bossType == null && it.pathIndex == m.pathIndex &&
                hypot(it.x - m.x, it.y - m.y) <= if (difficulty == DifficultyMode.ZOMBIE && m.isZombieArmoredKing) 3.0f else 2.2f
        }
        when (m.kind) {
            MonsterKind.FAST -> {
                m.frenzyTimer = maxOf(m.frenzyTimer, 0.85f)
                rings.add(RingEffect(nextId(), m.x, m.y, 1.25f, m.kind.accentHex, 0.34f, 0.34f))
                spawnFloatingText(m.x, m.y - 0.42f, "蹦蹦冲刺!", m.kind.accentHex, true)
            }
            MonsterKind.ARMORED -> {
                val king = difficulty == DifficultyMode.ZOMBIE && m.isZombieArmoredKing
                m.damageReductionTimer = maxOf(m.damageReductionTimer, if (king) 1.8f else 1.35f)
                nearby.filter {
                    !king || hypot(it.x - m.x, it.y - m.y) <= 3.0f
                }.forEach { it.damageReductionTimer = maxOf(it.damageReductionTimer, if (king) 1.45f else 1.0f) }
                rings.add(RingEffect(nextId(), m.x, m.y, if (king) 3.0f else 2.2f, if (king) 0xFFB8A6FF else m.kind.accentHex, 0.48f, 0.48f))
                spawnFloatingText(m.x, m.y - 0.42f, if (king) "👑 尸王铁壁！" else "龟壳护阵!", if (king) 0xFFB8A6FF else m.kind.accentHex, true)
            }
            MonsterKind.SHIELDED -> {
                val recipients = nearby + m
                var shieldedCount = 0
                recipients.forEach { ally ->
                    val cap = maxOf(ally.maxMagicShield, ally.maxHp * 0.12)
                    val added = (ally.maxHp * 0.06).coerceAtMost((cap - ally.magicShield).coerceAtLeast(0.0))
                    if (added > 0.0) {
                        ally.magicShield += added
                        ally.maxMagicShield = maxOf(ally.maxMagicShield, cap)
                        shieldedCount++
                    }
                }
                rings.add(RingEffect(nextId(), m.x, m.y, 2.2f, m.kind.accentHex, 0.48f, 0.48f))
                spawnFloatingText(m.x, m.y - 0.42f, if (shieldedCount > 0) "泡泡分发×$shieldedCount!" else "泡泡护盾已满!", m.kind.accentHex, true)
            }
            MonsterKind.ELITE -> {
                m.frenzyTimer = maxOf(m.frenzyTimer, 1.9f)
                nearby.forEach { it.frenzyTimer = maxOf(it.frenzyTimer, 1.9f) }
                rings.add(RingEffect(nextId(), m.x, m.y, 3.0f, m.kind.accentHex, 0.50f, 0.50f))
                spawnFloatingText(m.x, m.y - 0.52f, "冲锋号令!", m.kind.accentHex, true)
            }
            else -> Unit
        }
        onSfx(
            when (m.kind) {
                MonsterKind.FAST -> GameSfx.SHOOT_POP
                MonsterKind.ARMORED, MonsterKind.SHIELDED -> GameSfx.SHIELD_HIT
                MonsterKind.ELITE -> GameSfx.BOSS_WARN
                else -> GameSfx.MONSTER_HIT
            }
        )
    }

    private fun triggerBossSkill(m: Monster, boss: BossType) {
        showBossBanner("${boss.displayName}【${boss.skillName}】", 2.4f)
        spawnFloatingText(m.x, m.y - 0.65f, "★${boss.skillName}★", boss.accentHex, isLarge = true)
        rings.add(RingEffect(nextId(), m.x, m.y, 4.2f, boss.ringHex, 0.85f, 0.85f))
        rings.add(RingEffect(nextId(), m.x, m.y, 2.4f, boss.accentHex, 0.55f, 0.55f))
        onSfx(GameSfx.BOSS_WARN)

        when (boss) {
            BossType.OROCHI -> {
                val affected = towers.filter { hypot(it.gx + 0.5f - m.x, it.gy + 0.5f - m.y) <= 4.2f }
                affected.forEach { t ->
                    t.slowAuraTimer = maxOf(t.slowAuraTimer, 3.0f)
                    t.slowAuraFactor = maxOf(t.slowAuraFactor, 0.35f)
                    beams.add(BeamEffect(nextId(), listOf(m.x to m.y, t.gx + 0.5f to t.gy + 0.5f), boss.accentHex, 0.55f, 0.55f, 3.6f))
                    spawnFloatingText(t.gx + 0.5f, t.gy + 0.05f, "毒雾-35%速", boss.accentHex)
                }
                val healMult = if (m.grievousWoundsTimer > 0f) 0.25 else 1.0
                val healAmt = m.maxHp * 0.04 * healMult
                m.hp = (m.hp + healAmt).coerceAtMost(m.maxHp)
                spawnFloatingText(m.x, m.y - 0.25f, "+${BalanceFormulas.formatCompact(healAmt)}", 0xFF8FF06E, isLarge = true)
            }

            BossType.TENGU -> {
                m.slowAmount = 0f
                m.slowTimer = 0f
                m.freezeTimer = 0f
                m.stunTimer = 0f
                m.frenzyTimer = 2.5f
                monsters.filter { it.id != m.id && hypot(it.x - m.x, it.y - m.y) <= 4.0f }.forEach { ally ->
                    ally.frenzyTimer = maxOf(ally.frenzyTimer, 2.2f)
                }
                val bossPath = map.paths[m.pathIndex.coerceIn(0, map.paths.lastIndex)]
                repeat(4) { i ->
                    val offset = if (i == 0) 0.55f else -0.45f * i
                    spawnMonster(
                        MonsterKind.FAST,
                        atProgress = (m.progress + offset).coerceIn(0f, (bossPath.size - 2).toFloat()),
                        isSummoned = true,
                        hpScale = 0.9,
                        pathIndex = m.pathIndex
                    )
                }
                spawnFloatingText(m.x, m.y - 0.25f, "狂飙+唤4兔!", boss.accentHex, isLarge = true)
            }

            BossType.IBARAKI -> {
                val gainShield = m.maxHp * 0.10
                m.physShield += gainShield
                m.maxPhysShield = maxOf(m.maxPhysShield, m.physShield)
                val victims = towers.sortedBy { hypot(it.gx + 0.5f - m.x, it.gy + 0.5f - m.y) }.take(2)
                victims.forEach { t ->
                    t.sealTimer = maxOf(t.sealTimer, 2.2f)
                    beams.add(BeamEffect(nextId(), listOf(m.x to m.y, t.gx + 0.5f to t.gy + 0.5f), boss.accentHex, 0.65f, 0.65f, 5.2f))
                    rings.add(RingEffect(nextId(), t.gx + 0.5f, t.gy + 0.5f, 1.4f, boss.accentHex, 0.45f, 0.45f))
                    spawnFloatingText(t.gx + 0.5f, t.gy + 0.05f, "震地封印!", 0xFFFF6B35, isLarge = true)
                }
            }

            BossType.YUKI_ONNA -> {
                // Refresh the blizzard shields, but never let repeated casts stack them forever.
                // The boss already starts with typed shields, so cap the combined pools at
                // 28% max HP (magic) and 18% max HP (true) respectively.
                val gainMagic = m.maxHp * 0.12
                val gainTrue = m.maxHp * 0.08
                val magicShieldCap = m.maxHp * 0.28
                val trueShieldCap = m.maxHp * 0.18
                m.magicShield = (m.magicShield + gainMagic).coerceAtMost(magicShieldCap)
                m.maxMagicShield = maxOf(m.maxMagicShield, magicShieldCap)
                m.trueShield = (m.trueShield + gainTrue).coerceAtMost(trueShieldCap)
                m.maxTrueShield = maxOf(m.maxTrueShield, trueShieldCap)
                val sorted = towers.sortedBy { hypot(it.gx + 0.5f - m.x, it.gy + 0.5f - m.y) }
                sorted.take(2).forEach { t ->
                    t.sealTimer = maxOf(t.sealTimer, 2.0f)
                    beams.add(BeamEffect(nextId(), listOf(m.x to m.y, t.gx + 0.5f to t.gy + 0.5f), 0xFF90E0EF, 0.60f, 0.60f, 4.6f))
                    rings.add(RingEffect(nextId(), t.gx + 0.5f, t.gy + 0.5f, 1.3f, 0xFF90E0EF, 0.45f, 0.45f))
                    spawnFloatingText(t.gx + 0.5f, t.gy + 0.05f, "暴雪冰封!", 0xFF90E0EF, isLarge = true)
                }
                sorted.drop(2).filter { hypot(it.gx + 0.5f - m.x, it.gy + 0.5f - m.y) <= 4.5f }.forEach { t ->
                    t.slowAuraTimer = maxOf(t.slowAuraTimer, 2.8f)
                    t.slowAuraFactor = maxOf(t.slowAuraFactor, 0.30f)
                }
            }

            BossType.SHUTEN -> {
                val healMult = if (m.grievousWoundsTimer > 0f) 0.25 else 1.0
                val healAmt = m.maxHp * 0.05 * healMult
                m.hp = (m.hp + healAmt).coerceAtMost(m.maxHp)
                val armorCap = BalanceFormulas.monsterBaseArmor(m.wave, difficulty) * boss.armorMult * 1.8
                m.baseArmor = (m.baseArmor * 1.06).coerceAtMost(armorCap)
                m.frenzyTimer = 3.0f
                towers.maxByOrNull { it.level * 10 - hypot(it.gx + 0.5f - m.x, it.gy + 0.5f - m.y) }?.let { t ->
                    if (hypot(t.gx + 0.5f - m.x, t.gy + 0.5f - m.y) <= 5.5f) {
                        t.sealTimer = maxOf(t.sealTimer, 1.8f)
                        beams.add(BeamEffect(nextId(), listOf(m.x to m.y, t.gx + 0.5f to t.gy + 0.5f), 0xFFFF7F2A, 0.55f, 0.55f, 4.8f))
                        spawnFloatingText(t.gx + 0.5f, t.gy + 0.05f, "怒焰封锁!", 0xFFFF7F2A, isLarge = true)
                    }
                }
                spawnFloatingText(m.x, m.y - 0.25f, "回血·狂暴·甲+6%!", 0xFFF4A261, isLarge = true)
            }

            BossType.TAMAMO -> {
                m.slowAmount = 0f
                m.slowTimer = 0f
                m.freezeTimer = 0f
                m.stunTimer = 0f
                m.burnTimer = 0f
                m.poisonTimer = 0f
                val oldX = m.x
                val oldY = m.y
                val bossPath = map.paths[m.pathIndex.coerceIn(0, map.paths.lastIndex)]
                m.progress = (m.progress + 2.5f).coerceAtMost((bossPath.size - 2).toFloat())
                val idx = m.progress.toInt().coerceIn(0, bossPath.lastIndex - 1)
                val frac = m.progress - idx
                val p1 = bossPath[idx]
                val p2 = bossPath[idx + 1]
                m.x = p1.first + (p2.first - p1.first) * frac + 0.5f
                m.y = p1.second + (p2.second - p1.second) * frac + 0.5f
                beams.add(BeamEffect(nextId(), listOf(oldX to oldY, m.x to m.y), boss.accentHex, 0.65f, 0.65f, 6.0f))
                rings.add(RingEffect(nextId(), m.x, m.y, 2.2f, boss.accentHex, 0.55f, 0.55f))
                repeat(3) { i ->
                    val off = if (i == 0) 0.45f else -0.55f * i
                    spawnMonster(
                        MonsterKind.SHIELDED,
                        atProgress = (m.progress + off).coerceIn(0f, (bossPath.size - 2).toFloat()),
                        isSummoned = true,
                        hpScale = 0.95,
                        pathIndex = m.pathIndex
                    )
                }
                spawnFloatingText(m.x, m.y - 0.25f, "闪现突进!", boss.accentHex, isLarge = true)
            }

            BossType.ARAKAWA -> {
                m.damageReductionTimer = 2.5f
                val healMult = if (m.grievousWoundsTimer > 0f) 0.25 else 1.0
                m.hp = (m.hp + m.maxHp * 0.04 * healMult).coerceAtMost(m.maxHp)
                monsters.forEach { ally ->
                    ally.frenzyTimer = maxOf(ally.frenzyTimer, 2.8f)
                    val sPct = if (ally.id == m.id) 0.06 else 0.12
                    val tPct = if (ally.id == m.id) 0.04 else 0.08
                    ally.physShield += ally.maxHp * sPct
                    ally.maxPhysShield = maxOf(ally.maxPhysShield, ally.physShield)
                    ally.magicShield += ally.maxHp * sPct
                    ally.maxMagicShield = maxOf(ally.maxMagicShield, ally.magicShield)
                    ally.trueShield += ally.maxHp * tPct
                    ally.maxTrueShield = maxOf(ally.maxTrueShield, ally.trueShield)
                    if (ally.id != m.id) {
                        beams.add(BeamEffect(nextId(), listOf(m.x to m.y, ally.x to ally.y), 0xFF00B4D8, 0.45f, 0.45f, 2.6f))
                    }
                }
                spawnFloatingText(m.x, m.y - 0.25f, "全军三盾加速!", 0xFF90E0EF, isLarge = true)
            }
        }

        // Every boss cast has a short recovery window: attentive players can punish
        // the animation instead of treating the boss as a permanent stat wall.
        m.vulnRatio = maxOf(m.vulnRatio, 0.12f)
        m.vulnTimer = maxOf(m.vulnTimer, 1.5f)
        rings.add(RingEffect(nextId(), m.x, m.y, 1.8f, 0xFFFFE066, 0.45f, 0.45f))
        spawnFloatingText(m.x, m.y - 0.45f, "技能后摇·破绽!", 0xFFFFE066, isLarge = true)
    }

    private fun triggerBossTileBlockAttack(m: Monster, boss: BossType) {
        val maxBossBlocks = 8
        val currentBossBlocks = obstacles.count { it.kind == ObstacleKind.BOSS_BLOCK }
        if (currentBossBlocks >= maxBossBlocks) return

        val wanted = (if (wave >= 30) 3 else 2).coerceAtMost(maxBossBlocks - currentBossBlocks)
        val targets = mutableListOf<Pair<Int, Int>>()

        val unblockedTowers = towers.filter { t -> obstacles.none { it.gx == t.gx && it.gy == t.gy } }
        if (unblockedTowers.size >= 2 && Random.nextFloat() < 0.48f) {
            val victimTower = unblockedTowers
                .filter { hypot(it.gx + 0.5f - m.x, it.gy + 0.5f - m.y) <= 5.5f }
                .minByOrNull { hypot(it.gx + 0.5f - m.x, it.gy + 0.5f - m.y) }
            if (victimTower != null) {
                targets.add(victimTower.gx to victimTower.gy)
            }
        }

        val emptyCandidates = mutableListOf<Pair<Int, Int>>()
        for (gy in 0 until map.rows) {
            for (gx in 0 until map.cols) {
                if (canBuildAt(gx, gy) && (gx to gy) !in targets) {
                    emptyCandidates.add(gx to gy)
                }
            }
        }
        emptyCandidates.sortBy { (gx, gy) ->
            val dBoss = hypot(gx + 0.5f - m.x, gy + 0.5f - m.y)
            if (dBoss <= 5.5f) dBoss else dBoss + 10f
        }
        for (pt in emptyCandidates) {
            if (targets.size >= wanted) break
            targets.add(pt)
        }

        if (targets.isEmpty()) return
        val blockHp = (BalanceFormulas.monsterBaseHp(wave, difficulty) * 1.45).coerceAtLeast(360.0)
        targets.forEach { (gx, gy) ->
            val hasTower = towers.any { it.gx == gx && it.gy == gy }
            obstacles.add(
                MapObstacle(
                    id = nextId(),
                    gx = gx,
                    gy = gy,
                    kind = ObstacleKind.BOSS_BLOCK,
                    maxHp = blockHp,
                    hp = blockHp
                )
            )
            val tx = gx + 0.5f
            val ty = gy + 0.5f
            beams.add(BeamEffect(nextId(), listOf(m.x to m.y, tx to ty), boss.ringHex, 0.55f, 0.55f, 4.6f))
            rings.add(RingEffect(nextId(), tx, ty, 1.45f, 0xFFFF4D5E, 0.45f, 0.45f))
            spawnFloatingText(tx, ty - 0.1f, if (hasTower) "塔被封锁!" else "封锁地块!", 0xFFFF6B6B, isLarge = true)
        }
        onSfx(GameSfx.SHOOT_BOOM)
        if (bossSkillBanner == null) {
            showBossBanner("${boss.displayName}封锁地块！点击方块集火解地", 2.2f)
        }
        frameVersion++
    }

    fun tapObstacleAt(gx: Int, gy: Int): String? {
        val obstacle = obstacles.firstOrNull { it.gx == gx && it.gy == gy } ?: return null
        if (obstacle.kind == ObstacleKind.BOSS_BLOCK) {
            focusedObstacleId = obstacle.id
            val tapDmg = (obstacle.maxHp * 0.09).coerceAtLeast(30.0)
            val ox = obstacle.gx + 0.5f
            val oy = obstacle.gy + 0.5f
            rings.add(RingEffect(nextId(), ox, oy, 0.9f, 0xFFFFD84D, 0.25f, 0.25f))
            applyHitToObstacle(obstacle, tapDmg, null)
            val stillAlive = obstacles.any { it.id == obstacle.id }
            if (stillAlive) {
                spawnFloatingText(ox, oy - 0.15f, "-${BalanceFormulas.formatCompact(tapDmg)}", 0xFFFFE066)
            }
            frameVersion++
            return if (stillAlive) "集火破块解地！" else "解地成功！"
        } else {
            focusedObstacleId = if (focusedObstacleId == obstacle.id) null else obstacle.id
            frameVersion++
            return if (focusedObstacleId != null) "集火清除：${obstacle.kind.label}" else "取消集火"
        }
    }

    private fun updateTowers(dt: Float, allowMonsters: Boolean) {
        val splashStacks = RelicCatalog.totalStacks(relics, RelicId.SPLASH_AMP)
        val genericSplash = relics.sumOf { it.splashPct.toDouble() * it.stacks }.toFloat()
        val splashRadiusAmp = 1f + splashStacks * 0.24f + genericSplash
        val splashDmgAmp = 1f + splashStacks * 0.22f + genericSplash
        val extraChain = RelicCatalog.totalStacks(relics, RelicId.CONDUCTIVE_CHAIN) * 2

        for (tower in towers) {
            if (tower.type == TowerType.HEALER_BELL) {
                if (tower.sealTimer <= 0f) {
                    val radius = 2.8f + (tower.level - 1) * 0.12f
                    towers.filter { it.id != tower.id && it.durability < it.maxDurability }
                        .filter { hypot((it.gx - tower.gx).toFloat(), (it.gy - tower.gy).toFloat()) <= radius }
                        .sortedBy { it.durability / it.maxDurability.coerceAtLeast(1.0) }
                        .forEach { ally ->
                            // Full Healer Bell repair is preserved; independent monster siege attacks
                            // now provide the counter-pressure against barricade stall strategies.
                            val heal = (16.0 + tower.level * 2.0) * dt
                            ally.durability = (ally.durability + heal).coerceAtMost(ally.maxDurability)
                        }
                }
                continue
            }
            if (tower.sealTimer > 0f) continue
            if (obstacles.any { it.gx == tower.gx && it.gy == tower.gy }) continue
            tower.corrosionTimer = (tower.corrosionTimer - dt).coerceAtLeast(0f)
            val baseStats = computeTowerStats(tower)
            val stats = if (tower.corrosionTimer > 0f) {
                baseStats.copy(damage = baseStats.damage * 0.72)
            } else baseStats
            if (stats.attackRate <= 0f || stats.damage <= 0.0) continue

            val towerSouls = equippedSoulsProvider(tower.id)
            val tx = tower.gx + 0.5f
            val ty = tower.gy + 0.5f

            // SUSANOO (超级炮): accumulates orbital charge while idle (up to +2.0 = 3.0x TRUE blast)
            if (tower.type == TowerType.SUSANOO && tower.idleCharge < 2.0f) {
                tower.idleCharge = (tower.idleCharge + dt * 0.28f).coerceAtMost(2.0f)
            }

            // 日炎圣焰盾 (Sunfire): periodic AoE TRUE burn ring + ally cooldown haste!
            val sunfireInfo = equipSkillInfo(towerSouls, MitamaSet.SUNFIRE_AURA)
            if (sunfireInfo.first > 0f && allowMonsters) {
                tower.sunfireTimer -= dt
                if (tower.sunfireTimer <= 0f) {
                    tower.sunfireTimer = 2.2f
                    val nearby = monsters.filter { it.hp > 0.0 && hypot(it.x - tx, it.y - ty) <= 2.8f }
                    if (nearby.isNotEmpty()) {
                        rings.add(RingEffect(nextId(), tx, ty, 2.8f, 0xFFF97316, 0.38f, 0.38f))
                        val burnBurst = stats.damage * 1.20 * sunfireInfo.first
                        nearby.forEach { m ->
                            m.burnStacks = (m.burnStacks + 1).coerceAtMost(3)
                            m.burnDps = maxOf(m.burnDps, stats.damage * 0.25 * sunfireInfo.first)
                            m.burnTimer = maxOf(m.burnTimer, 3.0f)
                            applySecondaryDamage(m, burnBurst, DamageType.TRUE, stats.pierce, tower)
                        }
                        val cdShave = if (sunfireInfo.second) 0.75f else 0.50f
                        towers.filter { it.id != tower.id && hypot((it.gx - tower.gx).toFloat(), (it.gy - tower.gy).toFloat()) <= 2.8f }
                            .forEach { ally -> ally.cooldown = (ally.cooldown - cdShave).coerceAtLeast(0f) }
                        spawnFloatingText(tx, ty - 0.25f, "☀️圣焰", 0xFFF97316)
                    }
                }
            }

            tower.cooldown -= dt
            if (tower.cooldown > 0f) {
                if (tower.type.isLaser && tower.lastTargetId != null) {
                    val t = monsters.firstOrNull { it.id == tower.lastTargetId }
                    if (t != null) {
                        tower.angleRad = atan2(t.y - ty, t.x - tx)
                    }
                }
                continue
            }

            val minRange = tower.type.minRangeTiles
            val monsterTarget = if (allowMonsters) pickMonsterTarget(tower, stats.rangeTiles, minRange) else null
            val focusedTarget = if (focusedObstacleId != null) {
                obstacles.firstOrNull {
                    val d = hypot(it.gx + 0.5f - tx, it.gy + 0.5f - ty)
                    it.id == focusedObstacleId && d in minRange..stats.rangeTiles
                }
            } else null

            val autoObstacleTarget = if (focusedTarget == null && monsterTarget == null) {
                obstacles
                    .filter {
                        val d = hypot(it.gx + 0.5f - tx, it.gy + 0.5f - ty)
                        d in minRange..stats.rangeTiles
                    }
                    .minWithOrNull(
                        compareByDescending<MapObstacle> { it.kind == ObstacleKind.BOSS_BLOCK }
                            .thenByDescending { it.kind.goldBonus }
                            .thenBy { hypot(it.gx + 0.5f - tx, it.gy + 0.5f - ty) }
                    )
            } else null

            val targetMonster: Monster?
            val targetObstacle: MapObstacle?

            val monsterFrac = monsterTarget?.let { m ->
                val len = map.paths[m.pathIndex.coerceIn(0, map.paths.lastIndex)].lastIndex.coerceAtLeast(1)
                m.progress / len
            } ?: 0f
            val monsterThreshold = if (focusedTarget?.kind == ObstacleKind.BOSS_BLOCK) 0.86f else 0.72f
            if (focusedTarget != null && (monsterTarget == null || monsterFrac < monsterThreshold)) {
                targetMonster = null
                targetObstacle = focusedTarget
            } else if (monsterTarget != null) {
                targetMonster = monsterTarget
                targetObstacle = null
            } else if (autoObstacleTarget != null) {
                targetMonster = null
                targetObstacle = autoObstacleTarget
            } else {
                targetMonster = null
                targetObstacle = null
            }

            if (targetMonster == null && targetObstacle == null) {
                tower.laserRamp = 0f
                tower.lastTargetId = null
                continue
            }

            val aimX = targetMonster?.x ?: (targetObstacle!!.gx + 0.5f)
            val aimY = targetMonster?.y ?: (targetObstacle!!.gy + 0.5f)
            tower.angleRad = atan2(aimY - ty, aimX - tx)
            tower.cooldown = 1f / stats.attackRate
            tower.attackCount++

            if (MitamaSet.COMP_TEAR in stats.activeTwoSets && Random.nextFloat() < 0.15f) {
                tower.cooldown *= 0.65f
            }

            val blueInfo = equipSkillInfo(towerSouls, MitamaSet.BLUE_BUFF)
            if (blueInfo.first > 0f && tower.attackCount % 2 == 0) {
                tower.cooldown *= if (blueInfo.second) 0.42f else 0.50f
                if (targetMonster != null) {
                    val starCount = if (blueInfo.second) 3 else 2
                    val starDmg = stats.damage * 0.60 * blueInfo.first
                    monsters.filter { it.hp > 0.0 && hypot(it.x - tx, it.y - ty) <= stats.rangeTiles + 1.0f }
                        .sortedBy { hypot(it.x - tx, it.y - ty) }
                        .take(starCount)
                        .forEach { m ->
                            beams.add(BeamEffect(nextId(), listOf(tx to ty, m.x to m.y), 0xFF2563EB, 0.18f, 0.18f, 2.8f))
                            applySecondaryDamage(m, starDmg, DamageType.MAGIC, stats.pierce, tower)
                        }
                }
            }

            val shojinInfo = equipSkillInfo(towerSouls, MitamaSet.SHOJIN)
            if (shojinInfo.first > 0f && targetMonster != null &&
                Random.nextFloat() < (if (shojinInfo.second) 0.45f else 0.40f)
            ) {
                tower.cooldown *= 0.72f
                val waveDmg = stats.damage * 0.95 * shojinInfo.first
                rings.add(RingEffect(nextId(), targetMonster.x, targetMonster.y, 1.45f, 0xFF29B6F6, 0.26f, 0.26f))
                beams.add(BeamEffect(nextId(), listOf(tx to ty, targetMonster.x to targetMonster.y), 0xFF38BDF8, 0.22f, 0.22f, 3.6f))
                monsters.filter { it.hp > 0.0 && hypot(it.x - targetMonster.x, it.y - targetMonster.y) <= 1.55f }
                    .take(4)
                    .forEach { m -> applySecondaryDamage(m, waveDmg, DamageType.TRUE, stats.pierce, tower) }
            }

            fireTower(tower, stats, targetMonster, targetObstacle, splashRadiusAmp, splashDmgAmp, extraChain)

            val hurricaneInfo = equipSkillInfo(towerSouls, MitamaSet.HURRICANE)
            if (hurricaneInfo.first > 0f && targetMonster != null) {
                val splitMax = if (hurricaneInfo.second) 3 else 2
                val splitDmg = stats.damage * 0.65 * hurricaneInfo.first
                monsters.filter { it.hp > 0.0 && it.id != targetMonster.id && hypot(it.x - tx, it.y - ty) <= stats.rangeTiles + 0.6f }
                    .sortedByDescending { it.progress }
                    .take(splitMax)
                    .forEach { alt ->
                        projectiles.add(
                            Projectile(
                                id = nextId(), towerId = tower.id, type = tower.type,
                                x = tx, y = ty, startX = tx, startY = ty,
                                targetMonsterId = alt.id, targetObstacleId = null,
                                targetX = alt.x, targetY = alt.y, speedTilesPerSec = 12.5f,
                                damage = splitDmg, isCrit = false, pierce = stats.pierce,
                                effectHit = stats.effectHit, goldPerHit = 0, triggerEquipSkill = false
                            )
                        )
                    }
            }

            if (MitamaSet.COMP_BOW in stats.activeTwoSets && targetMonster != null && Random.nextFloat() < 0.28f) {
                projectiles.add(
                    Projectile(
                        id = nextId(), towerId = tower.id, type = tower.type,
                        x = tx, y = ty, startX = tx, startY = ty,
                        targetMonsterId = targetMonster.id, targetObstacleId = null,
                        targetX = targetMonster.x, targetY = targetMonster.y, speedTilesPerSec = 13f,
                        damage = stats.damage * 0.65, isCrit = false, pierce = stats.pierce,
                        effectHit = stats.effectHit, goldPerHit = 0, triggerEquipSkill = false
                    )
                )
            }
        }
    }

    private fun pickMonsterTarget(tower: TowerInstance, range: Float, minRange: Float = 0f): Monster? {
        val tx = tower.gx + 0.5f
        val ty = tower.gy + 0.5f
        val inRange = monsters.filter {
            if (it.hp <= 0.0) return@filter false
            val d = hypot(it.x - tx, it.y - ty)
            d <= range && d >= minRange
        }
        if (inRange.isEmpty()) return null
        return when (tower.targetMode) {
            TargetMode.FIRST -> inRange.maxByOrNull { m ->
                val len = map.paths[m.pathIndex.coerceIn(0, map.paths.lastIndex)].lastIndex.coerceAtLeast(1)
                m.progress / len
            }
            TargetMode.STRONG -> inRange.maxByOrNull { it.maxHp }
            TargetMode.CLOSE -> inRange.minByOrNull { hypot(it.x - tx, it.y - ty) }
            TargetMode.LOW_HP -> inRange.minByOrNull { it.hp }
        }
    }

    private fun fireTower(
        tower: TowerInstance,
        stats: ComputedTowerStats,
        targetMonster: Monster?,
        targetObstacle: MapObstacle?,
        splashRadiusAmp: Float,
        splashDmgAmp: Float,
        extraChain: Int
    ) {
        val tx = tower.gx + 0.5f
        val ty = tower.gy + 0.5f
        val talismanForceCrit = tower.type == TowerType.TALISMAN && targetMonster != null &&
            ((targetMonster.hp / targetMonster.maxHp) < 0.55 || targetMonster.kind == MonsterKind.FAST)
        val isCrit = talismanForceCrit || Random.nextFloat() < stats.critRate
        var dmg = stats.damage * (if (isCrit) stats.critDmg.toDouble() else 1.0)
        val terrainGold = if (stats.terrainTile == TerrainTileKind.GOLD_VEIN) 2 else 0
        val effectiveGoldPerHit = tower.type.goldPerHit + terrainGold

        if (tower.type.isLaser) {
            if (targetMonster != null && tower.lastTargetId == targetMonster.id) {
                tower.laserRamp = (tower.laserRamp + 0.20f).coerceAtMost(2.4f)
            } else {
                tower.laserRamp = 0f
                tower.lastTargetId = targetMonster?.id
            }
            dmg *= (1f + tower.laserRamp)
        }

        // SUSANOO (超级炮): consumes accumulated idle orbital charge!
        if (tower.type == TowerType.SUSANOO && tower.idleCharge > 0.05f) {
            val chargeMult = 1.0 + tower.idleCharge
            dmg *= chargeMult
            if (tower.idleCharge >= 0.8f) {
                spawnFloatingText(tx, ty - 0.35f, "⚡${String.format("%.1f", chargeMult)}x蓄能天雷!", 0xFF64DFDF, true)
            }
            tower.idleCharge = 0f
        }

        // KUNAI (瓶子炮): focus target ramping +12%/stack (max 10 = +120%) + every 6th hit piercing electromagnetic beam!
        if (tower.type == TowerType.KUNAI && targetMonster != null) {
            if (tower.focusTargetId == targetMonster.id) {
                tower.focusStacks = (tower.focusStacks + 1).coerceAtMost(10)
            } else {
                // Retargeting costs momentum, but does not erase the tower's entire focus build-up.
                tower.focusTargetId = targetMonster.id
                tower.focusStacks = (tower.focusStacks / 2).coerceAtLeast(0)
            }
            dmg *= (1.0 + tower.focusStacks * 0.12)
            if (tower.attackCount % 6 == 0) {
                val beamTargets = monsters
                    .filter { it.hp > 0.0 && hypot(it.x - tx, it.y - ty) <= stats.rangeTiles + 0.8f }
                    .sortedBy { if (it.id == targetMonster.id) -1f else hypot(it.x - targetMonster.x, it.y - targetMonster.y) }
                    .take(3)
                if (beamTargets.isNotEmpty()) {
                    val pts = mutableListOf(tx to ty) + beamTargets.map { it.x to it.y }
                    beams.add(BeamEffect(nextId(), pts, 0xFF34D399, 0.24f, 0.24f, 3.8f))
                    beamTargets.forEach { bt ->
                        applySecondaryDamage(bt, dmg * 0.90, DamageType.PHYSICAL, stats.pierce, tower)
                    }
                    spawnFloatingText(targetMonster.x, targetMonster.y - 0.35f, "⚡穿刺电磁束!", 0xFF6EE7B7)
                }
            }
        }

        val fireSfx = when {
            tower.type.isLaser || tower.type.chainCount > 0 -> GameSfx.SHOOT_ZAP
            tower.type.splashRadiusTiles >= 1.4f || tower.type == TowerType.METEOR_MORTAR -> GameSfx.SHOOT_BOOM
            else -> GameSfx.SHOOT_POP
        }
        onSfx(fireSfx)

        val evoBlast = tower.evolutionStacks(TowerEvolution.BLAST_EXPAND)
        val clusterStacks = tower.evolutionStacks(TowerEvolution.CLUSTER_CORE)
        val tailoredEvos = tower.evolutions.filter { it.ownerType == tower.type }
        val tailoredChain = tailoredEvos.sumOf { it.chainBonus }
        val tailoredControl = tailoredEvos.sumOf { it.controlPct.toDouble() }.toFloat()

        when {
            tower.type.isPulse -> {
                val tailoredSplash = tower.evolutions.filter { it.ownerType == tower.type }.sumOf { it.splashPct.toDouble() }.toFloat()
                val r = if (tower.type.emitsAura) stats.rangeTiles else stats.rangeTiles * splashRadiusAmp * (1f + evoBlast * 0.38f + tailoredSplash)
                rings.add(RingEffect(nextId(), tx, ty, r, tower.type.accentHex, 0.34f, 0.34f))
                val targets = monsters.filter { it.hp > 0.0 && hypot(it.x - tx, it.y - ty) <= r }
                val clusterMult = if (clusterStacks > 0) 1.0 + (targets.size - 1).coerceIn(0, 6) * 0.14 * clusterStacks else 1.0
                targets.forEachIndexed { idx, m ->
                    // GALE_FAN (光环太阳花): Flare pulse strips 1 extra hitShield & disables PHASE_DODGE for 3.5s!
                    if (tower.type == TowerType.GALE_FAN) {
                        m.dodgeDisabledTimer = maxOf(m.dodgeDisabledTimer, 3.5f)
                        if (m.hitShield > 0) {
                            m.hitShield = (m.hitShield - 1).coerceAtLeast(0)
                        }
                    }
                    applyHitToMonster(tower, stats, m, dmg * splashDmgAmp * clusterMult, isCrit, stats.pierce, triggerEquipSkill = idx == 0, goldPerHitOverride = if (idx == 0) effectiveGoldPerHit else 0)
                }
                if (targets.isEmpty() && targetObstacle != null) {
                    val obsTargets = obstacles
                        .filter { hypot(it.gx + 0.5f - tx, it.gy + 0.5f - ty) <= r }
                        .ifEmpty { listOf(targetObstacle) }
                    obsTargets.toList().forEach { obs ->
                        applyHitToObstacle(obs, dmg, tower)
                    }
                }
                if (effectiveGoldPerHit > 0 && (targets.isNotEmpty() || targetObstacle != null)) {
                    addGold(effectiveGoldPerHit)
                }
            }

            tower.type.chainCount > 0 && targetMonster != null -> {
                val jumps = tower.type.chainCount + extraChain + evoBlast * 2 + tailoredChain
                val points = mutableListOf(tx to ty)
                val hitIds = mutableSetOf<Long>()
                val chainedTargets = mutableListOf<Monster>()
                var current: Monster? = targetMonster
                repeat(jumps) {
                    val m = current ?: return@repeat
                    hitIds.add(m.id)
                    points.add(m.x to m.y)
                    chainedTargets.add(m)
                    current = monsters
                        .filter { it.hp > 0.0 && it.id !in hitIds && hypot(it.x - m.x, it.y - m.y) <= 3.1f }
                        .minByOrNull { hypot(it.x - m.x, it.y - m.y) }
                }
                val clusterMult = if (clusterStacks > 0) 1.0 + (chainedTargets.size - 1).coerceIn(0, 6) * 0.14 * clusterStacks else 1.0
                val multiChainBonus = if (tower.type == TowerType.LIGHTNING_PILLAR && chainedTargets.size >= 3) 1.15 else 1.0
                val decay = if (tower.type == TowerType.LIGHTNING_PILLAR) 0.94 else 0.87
                var bounceDmg = dmg * clusterMult * multiChainBonus
                chainedTargets.forEachIndexed { jumpIdx, m ->
                    applyHitToMonster(tower, stats, m, bounceDmg, isCrit, stats.pierce, triggerEquipSkill = jumpIdx == 0, goldPerHitOverride = if (jumpIdx == 0) effectiveGoldPerHit else 0)
                    bounceDmg *= decay
                }
                beams.add(
                    BeamEffect(
                        nextId(), points, tower.type.accentHex, 0.22f, 0.22f,
                        if (tower.type == TowerType.SUSANOO) 5f else 3.2f
                    )
                )
            }

            tower.type.chainCount > 0 && targetObstacle != null -> {
                val points = listOf(tx to ty, targetObstacle.gx + 0.5f to targetObstacle.gy + 0.5f)
                beams.add(
                    BeamEffect(
                        nextId(), points, tower.type.accentHex, 0.20f, 0.20f,
                        if (tower.type == TowerType.SUSANOO) 4.6f else 3.0f
                    )
                )
                applyHitToObstacle(targetObstacle, dmg, tower)
            }

            tower.type.isLaser && targetMonster != null -> {
                // SOLAR_BEAM melts BOTH Armor & Magic Resist up to 60%!
                targetMonster.armorShred = (targetMonster.armorShred + 0.08f).coerceAtMost(0.60f)
                targetMonster.magicShred = (targetMonster.magicShred + 0.08f).coerceAtMost(0.60f)
                beams.add(BeamEffect(nextId(), listOf(tx to ty, targetMonster.x to targetMonster.y), tower.type.accentHex, 0.14f, 0.14f, 4.2f))
                applyHitToMonster(tower, stats, targetMonster, dmg, isCrit, stats.pierce, triggerEquipSkill = true, goldPerHitOverride = effectiveGoldPerHit)
            }

            tower.type.isLaser && targetObstacle != null -> {
                beams.add(BeamEffect(nextId(), listOf(tx to ty, targetObstacle.gx + 0.5f to targetObstacle.gy + 0.5f), tower.type.accentHex, 0.14f, 0.14f, 4.0f))
                applyHitToObstacle(targetObstacle, dmg, tower)
            }

            tower.type.multiTargets > 1 && targetMonster != null -> {
                val targets = monsters
                    .filter { it.hp > 0.0 && hypot(it.x - tx, it.y - ty) <= stats.rangeTiles }
                    .sortedByDescending { it.progress }
                    .take(tower.type.multiTargets + tailoredChain)
                val singleFocus = targets.size == 1
                val perArrowDmg = if (singleFocus) dmg * 0.68 else dmg
                val arrowsToFire = tower.type.multiTargets + tailoredChain
                for (i in 0 until arrowsToFire) {
                    val m = targets[i % targets.size]
                    projectiles.add(
                        Projectile(
                            id = nextId(), towerId = tower.id, type = tower.type,
                            x = tx, y = ty, startX = tx, startY = ty,
                            targetMonsterId = m.id, targetObstacleId = null,
                            targetX = m.x, targetY = m.y, speedTilesPerSec = 10.5f,
                            damage = perArrowDmg, isCrit = isCrit, pierce = stats.pierce,
                            effectHit = stats.effectHit,
                            goldPerHit = if (i == 0) effectiveGoldPerHit else 0,
                            triggerEquipSkill = i == 0
                        )
                    )
                }
            }

            else -> {
                val projSpeed = when (tower.type) {
                    TowerType.METEOR_MORTAR -> 11.0f
                    TowerType.KUNAI, TowerType.ARMOR_BREAKER -> 14f
                    else -> 10.5f
                }
                val bounce = (if (tower.type == TowerType.TALISMAN) 1 else 0) + tailoredChain
                projectiles.add(
                    Projectile(
                        id = nextId(), towerId = tower.id, type = tower.type,
                        x = tx, y = ty, startX = tx, startY = ty,
                        targetMonsterId = targetMonster?.id, targetObstacleId = targetObstacle?.id,
                        targetX = targetMonster?.x ?: (targetObstacle!!.gx + 0.5f),
                        targetY = targetMonster?.y ?: (targetObstacle!!.gy + 0.5f),
                        speedTilesPerSec = projSpeed, damage = dmg, isCrit = isCrit,
                        pierce = stats.pierce, effectHit = stats.effectHit,
                        goldPerHit = effectiveGoldPerHit,
                        triggerEquipSkill = true,
                        bounceCountLeft = bounce
                    )
                )
            }
        }

        // Evolution: DOUBLE_SHOT fires extra homing sub-shots!
        val doubleStacks = tower.evolutionStacks(TowerEvolution.DOUBLE_SHOT)
        if (doubleStacks > 0 && targetMonster != null) {
            repeat(doubleStacks) {
                val alt = monsters.filter { it.hp > 0.0 && hypot(it.x - tx, it.y - ty) <= stats.rangeTiles }
                    .sortedByDescending { it.id != targetMonster.id }
                    .firstOrNull() ?: targetMonster
                projectiles.add(
                    Projectile(
                        id = nextId(), towerId = tower.id, type = tower.type,
                        x = tx, y = ty, startX = tx, startY = ty,
                        targetMonsterId = alt.id, targetObstacleId = null,
                        targetX = alt.x, targetY = alt.y,
                        speedTilesPerSec = 11.5f, damage = dmg * 0.65, isCrit = isCrit,
                        pierce = stats.pierce, effectHit = stats.effectHit, goldPerHit = 0,
                        triggerEquipSkill = false
                    )
                )
            }
        }
    }

    private fun updateProjectiles(dt: Float) {
        val splashStacks = RelicCatalog.totalStacks(relics, RelicId.SPLASH_AMP)
        val splashRadiusAmp = 1f + splashStacks * 0.24f
        val splashDmgAmp = 1f + splashStacks * 0.22f
        val newProjectiles = mutableListOf<Projectile>()
        val it = projectiles.iterator()
        while (it.hasNext()) {
            val p = it.next()
            val targetM = p.targetMonsterId?.let { id -> monsters.firstOrNull { it.id == id } }
            val targetO = p.targetObstacleId?.let { id -> obstacles.firstOrNull { it.id == id } }
            if (targetM != null) {
                p.targetX = targetM.x
                p.targetY = targetM.y
            } else if (targetO != null) {
                p.targetX = targetO.gx + 0.5f
                p.targetY = targetO.gy + 0.5f
            }

            val dx = p.targetX - p.x
            val dy = p.targetY - p.y
            val dist = hypot(dx, dy)
            val step = p.speedTilesPerSec * dt

            if (dist <= step + 0.15f) {
                val tower = towers.firstOrNull { it.id == p.towerId }
                val stats = tower?.let { computeTowerStats(it) }
                if (p.type.splashRadiusTiles > 0f && stats != null && tower != null) {
                    val evoBlast = tower.evolutionStacks(TowerEvolution.BLAST_EXPAND)
                    val clusterStacks = tower.evolutionStacks(TowerEvolution.CLUSTER_CORE)
                    val tailoredSplash = tower.evolutions.filter { it.ownerType == tower.type }.sumOf { it.splashPct.toDouble() }.toFloat()
                    val r = p.type.splashRadiusTiles * splashRadiusAmp * (1f + evoBlast * 0.38f + tailoredSplash)
                    rings.add(RingEffect(nextId(), p.targetX, p.targetY, r, p.type.accentHex, 0.28f, 0.28f))

                    // Spawn persistent Ground Zones for FLAME_CANNON (NAPALM) & FROST_ORB (MUD)!
                    if (p.type == TowerType.FLAME_CANNON) {
                        spawnGroundZone(p.targetX, p.targetY, r * 0.88f, GroundZoneKind.NAPALM, stats.damage * 0.35, 0f, 3.5f, tower.id)
                    } else if (p.type == TowerType.FROST_ORB) {
                        // Mud remains useful after the slow is applied: it chips away at clustered waves.
                        spawnGroundZone(p.targetX, p.targetY, r * 0.88f, GroundZoneKind.MUD, stats.damage * 0.20, 0.45f, 3.5f, tower.id)
                    }

                    val hitList = monsters.filter { it.hp > 0.0 && hypot(it.x - p.targetX, it.y - p.targetY) <= r }
                    val clusterMult = if (clusterStacks > 0) 1.0 + (hitList.size - 1).coerceIn(0, 6) * 0.14 * clusterStacks else 1.0
                    hitList.forEachIndexed { idx, m ->
                        applyHitToMonster(
                            tower, stats, m,
                            p.damage * splashDmgAmp * clusterMult,
                            p.isCrit, p.pierce,
                            triggerEquipSkill = p.triggerEquipSkill && idx == 0,
                            goldPerHitOverride = if (idx == 0) p.goldPerHit else 0
                        )
                    }
                    if (targetO != null) applyHitToObstacle(targetO, p.damage, tower)
                } else {
                    if (targetM != null && tower != null && stats != null) {
                        applyHitToMonster(
                            tower, stats, targetM,
                            p.damage, p.isCrit, p.pierce,
                            triggerEquipSkill = p.triggerEquipSkill,
                            goldPerHitOverride = p.goldPerHit
                        )
                        // TALISMAN ricochet bounce!
                        if (p.bounceCountLeft > 0) {
                            val alt = monsters
                                .filter { it.hp > 0.0 && it.id != targetM.id && hypot(it.x - targetM.x, it.y - targetM.y) <= 2.6f }
                                .minByOrNull { hypot(it.x - targetM.x, it.y - targetM.y) }
                            if (alt != null) {
                                newProjectiles.add(
                                    Projectile(
                                        id = nextId(), towerId = p.towerId, type = p.type,
                                        x = targetM.x, y = targetM.y, startX = targetM.x, startY = targetM.y,
                                        targetMonsterId = alt.id, targetObstacleId = null,
                                        targetX = alt.x, targetY = alt.y, speedTilesPerSec = 11.5f,
                                        damage = p.damage * 0.78, isCrit = p.isCrit, pierce = p.pierce,
                                        effectHit = p.effectHit, goldPerHit = 0, triggerEquipSkill = false,
                                        bounceCountLeft = p.bounceCountLeft - 1
                                    )
                                )
                            }
                        }
                    } else if (targetO != null && tower != null) {
                        applyHitToObstacle(targetO, p.damage, tower)
                    }
                }
                it.remove()
            } else {
                p.x += (dx / dist) * step
                p.y += (dy / dist) * step
            }
        }
        if (newProjectiles.isNotEmpty()) {
            projectiles.addAll(newProjectiles)
        }
    }

    private fun applySecondaryDamage(
        target: Monster,
        rawDmg: Double,
        type: DamageType,
        pierce: Float,
        killer: TowerInstance?
    ) {
        if (!target.hp.isFinite() || target.hp <= 0.0) {
            target.hp = 0.0
            if (monsters.remove(target)) handleMonsterDeath(target, killer)
            return
        }
        val safeRaw = if (rawDmg.isFinite() && rawDmg > 0.0) rawDmg else return
        if (target.hitShield > 0) {
            val shieldBreak = 1 + RelicCatalog.totalStacks(relics, RelicId.SHIELD_BREAKER)
            target.hitShield = (target.hitShield - shieldBreak).coerceAtLeast(0)
            target.hitFlash = 0.8f
            if (target.hitShield == 0) {
                rings.add(RingEffect(nextId(), target.x, target.y, 1.3f, 0xFFC084FC, 0.38f, 0.38f))
                spawnFloatingText(target.x, target.y - 0.25f, "次数盾破!", 0xFFE9D5FF, true)
            }
            return
        }
        val mitigated = when (type) {
            DamageType.TRUE -> safeRaw
            DamageType.MAGIC -> BalanceFormulas.applyMagicResist(safeRaw, target.baseMagicResist, pierce, target.magicShred)
            DamageType.PHYSICAL -> BalanceFormulas.applyArmor(safeRaw, target.baseArmor, target.armorShred, pierce, false)
        }
        val (afterShield, _) = absorbByShield(target, mitigated, type)
        var dmgToApply = if (afterShield.isFinite() && afterShield > 0.0) afterShield else 0.0
        if (target.bossType != null && dmgToApply > target.maxHp * 0.20) {
            dmgToApply = target.maxHp * 0.20
        }
        if (dmgToApply > 0.0) {
            val siegeDamageBonus = if (difficulty == DifficultyMode.SIEGE) 1.65 else 1.0
            target.hp -= dmgToApply * siegeDamageBonus
        }
        target.hitFlash = 0.8f
        if (!target.hp.isFinite() || target.hp <= 0.0) {
            target.hp = 0.0
            if (monsters.remove(target)) {
                handleMonsterDeath(target, killer)
            }
        }
    }

    private fun applyHitToMonster(
        tower: TowerInstance,
        stats: ComputedTowerStats,
        monster: Monster,
        rawDamage: Double,
        isCrit: Boolean,
        pierce: Float,
        triggerEquipSkill: Boolean = true,
        goldPerHitOverride: Int = tower.type.goldPerHit
    ) {
        if (!monster.hp.isFinite() || monster.hp <= 0.0) {
            monster.hp = 0.0
            if (monsters.remove(monster)) handleMonsterDeath(monster, tower)
            return
        }

        // Hit-count shield (次数盾)
        if (monster.hitShield > 0) {
            val shieldBreak = 1 + RelicCatalog.totalStacks(relics, RelicId.SHIELD_BREAKER)
            monster.hitShield = (monster.hitShield - shieldBreak).coerceAtLeast(0)
            monster.hitFlash = 1f
            onSfx(GameSfx.SHIELD_HIT)
            if (monster.hitShield == 0) {
                rings.add(RingEffect(nextId(), monster.x, monster.y, 1.3f, 0xFFC084FC, 0.38f, 0.38f))
                spawnFloatingText(monster.x, monster.y - 0.25f, "次数盾破!", 0xFFE9D5FF, true)
            } else if (monster.hitShield % 3 == 0 || monster.hitShield <= 2) {
                spawnFloatingText(monster.x, monster.y - 0.2f, "盾${monster.hitShield}", 0xFFC4B5FD)
            }
            return
        }

        // PHASE_DODGE affix (disabled if GALE_FAN flare or FLAME_CANNON napalm stripped it!)
        if (!tower.type.isHoming && !tower.type.isTrueDamage &&
            monster.dodgeDisabledTimer <= 0f &&
            MonsterAffix.PHASE_DODGE in monster.affixes && Random.nextFloat() < 0.14f
        ) {
            spawnFloatingText(monster.x, monster.y - 0.2f, "闪避", 0xFFB8C0FF)
            return
        }

        val hpRatio = (monster.hp / monster.maxHp).toFloat()
        var dmg = rawDamage

        // TALISMAN (星星塔): +40% bonus vs fast or <55% HP
        if (tower.type == TowerType.TALISMAN && (hpRatio < 0.55f || monster.kind == MonsterKind.FAST)) {
            dmg *= 1.40
        }

        // Relic: EXECUTIONER (+35% vs <45% HP)
        val execStacks = RelicCatalog.totalStacks(relics, RelicId.EXECUTIONER)
        if (execStacks > 0 && hpRatio < 0.45f) {
            dmg *= (1.0 + execStacks * 0.35)
        }

        if (isCrit && MonsterAffix.CRIT_GUARD in monster.affixes) {
            dmg *= 0.70
        }

        val bossStacks = RelicCatalog.totalStacks(relics, RelicId.BOSS_SLAYER)
        val critCannonBossStacks = tower.evolutionStacks(TowerEvolution.CRIT_CANNON)
        if ((bossStacks > 0 || critCannonBossStacks > 0) && (monster.kind == MonsterKind.BOSS || monster.kind == MonsterKind.ELITE)) {
            dmg *= (1.0 + bossStacks * 0.45 + critCannonBossStacks * 0.35)
        }

        // GOLD_VEIN terrain: +25% bonus vs shields
        val hasAnyTypedShield = monster.physShield > 0.0 || monster.magicShield > 0.0 || monster.trueShield > 0.0
        if (hasAnyTypedShield && stats.terrainTile == TerrainTileKind.GOLD_VEIN) {
            dmg *= 1.25
        }

        val bloodArmorMult = if (MonsterAffix.BLOOD_FRENZY in monster.affixes) {
            val lostSteps = floor((1f - hpRatio) / 0.2f).coerceAtLeast(0f)
            1.0 + lostSteps * 0.15
        } else 1.0

        val shredMult = if (MonsterAffix.ANTI_ARMOR_SHRED in monster.affixes) 0.5f else 1.0f
        val dmgType = if (tower.type.isTrueDamage) DamageType.TRUE else tower.type.damageType
        var finalDmg = when (dmgType) {
            DamageType.TRUE -> dmg
            DamageType.MAGIC -> BalanceFormulas.applyMagicResist(
                rawDamage = dmg,
                magicResist = monster.baseMagicResist,
                pierce = pierce,
                magicShred = monster.magicShred * shredMult
            )
            DamageType.PHYSICAL -> BalanceFormulas.applyArmor(
                rawDamage = dmg,
                armor = monster.baseArmor * bloodArmorMult,
                armorShred = monster.armorShred * shredMult,
                pierce = pierce,
                isTrueDamage = false
            )
        }

        if (MonsterAffix.GOLDEN_CARAPACE in monster.affixes && monster.spawnAge < 2.2f) {
            finalDmg *= 0.60
        }
        if (monster.damageReductionTimer > 0f) {
            finalDmg *= 0.65
        }

        val ctrlTier = computeActiveSynergies().firstOrNull { it.id == "ctrl" }?.tier ?: 0
        if (ctrlTier > 0) {
            finalDmg *= if (ctrlTier == 2) 1.32 else 1.14
        }
        if (monster.vulnTimer > 0f && monster.vulnRatio > 0f) {
            finalDmg *= (1.0 + monster.vulnRatio)
        }
        if (monster.shockedTimer > 0f) {
            finalDmg *= 1.15
        }
        if (monster.bountyMarkTimer > 0f) {
            finalDmg *= 1.15
        }

        // BLIZZARD SHATTER SYNERGY: Physical or METEOR_MORTAR hitting a frozen enemy triggers +35% Shatter bonus!
        val wasFrozen = monster.freezeTimer > 0f
        if (wasFrozen && (dmgType == DamageType.PHYSICAL || tower.type == TowerType.METEOR_MORTAR)) {
            finalDmg *= 1.35
            if (triggerEquipSkill) {
                spawnFloatingText(monster.x, monster.y - 0.34f, "❄️碎冰!", 0xFF7DD3FC)
            }
        }

        val shatterEvo = tower.evolutionStacks(TowerEvolution.SHATTER_ICE)
        if (shatterEvo > 0) {
            monster.armorShred = maxOf(monster.armorShred, (0.25f * shatterEvo).coerceAtMost(0.60f))
        }

        // Last line of defense: missing core health converts into a capped tower damage surge.
        val zombieLastStandBonus = if (difficulty == DifficultyMode.ZOMBIE && maxCoreHp > 0) {
            ((1.0 - coreHp.toDouble() / maxCoreHp.toDouble()).coerceIn(0.0, 1.0) * 0.75)
        } else 0.0
        finalDmg *= (1.0 + zombieLastStandBonus)
        val (remainingDmg, hitShield) = absorbByShield(monster, finalDmg, dmgType)
        finalDmg = if (remainingDmg.isFinite() && remainingDmg > 0.0) remainingDmg else 0.0
        // Cataclysm monsters are durable, but tower hits must remain visibly meaningful.
        if (difficulty == DifficultyMode.SIEGE) finalDmg *= 1.65
        if (monster.bossType != null && finalDmg > monster.maxHp * 0.20) {
            finalDmg = monster.maxHp * 0.20
        }

        monster.hp -= finalDmg
        // FROST_ORBIT: hits can crystallize targets; stacks improve proc chance, bosses resist duration.
        val frostOrbitStacks = RelicCatalog.totalStacks(relics, RelicId.FROST_ORBIT)
        if (frostOrbitStacks > 0 && monster.hp > 0.0 &&
            Random.nextFloat() < (0.14f * frostOrbitStacks).coerceAtMost(0.35f)
        ) {
            val freezeDuration = if (monster.bossType != null) 0.25f else 0.80f
            monster.freezeTimer = maxOf(monster.freezeTimer, freezeDuration)
            monster.slowAmount = maxOf(monster.slowAmount, 0.45f)
            monster.slowTimer = maxOf(monster.slowTimer, freezeDuration + 0.35f)
            rings.add(RingEffect(nextId(), monster.x, monster.y, 0.85f, 0xFF7DD3FC, 0.22f, 0.22f))
        }
        monster.hitFlash = 1f
        when {
            isCrit -> onSfx(GameSfx.HIT_CRIT)
            hitShield -> onSfx(GameSfx.SHIELD_HIT)
            else -> onSfx(GameSfx.MONSTER_HIT)
        }

        // Relic: SHATTER_ICE_NOVA — physical/mortar hits on frozen monsters trigger 1.6-tile 65% TRUE nova!
        val shatterRelicStacks = RelicCatalog.totalStacks(relics, RelicId.SHATTER_ICE_NOVA)
        if (shatterRelicStacks > 0 && wasFrozen && monster.hp > 0.0 &&
            (dmgType == DamageType.PHYSICAL || tower.type == TowerType.METEOR_MORTAR)
        ) {
            val novaDmg = stats.damage * 0.65 * shatterRelicStacks
            rings.add(RingEffect(nextId(), monster.x, monster.y, 1.6f, 0xFF06B6D4, 0.28f, 0.28f))
            monsters.filter { it.hp > 0.0 && hypot(it.x - monster.x, it.y - monster.y) <= 1.6f }.forEach { other ->
                applySecondaryDamage(other, novaDmg, DamageType.TRUE, pierce, tower)
            }
        }

        // ARMOR_BREAKER (鱼刺塔): deals bonus TRUE damage scaling with enemy armor (0.45 * armor)!
        if (tower.type == TowerType.ARMOR_BREAKER && monster.hp > 0.0 && triggerEquipSkill) {
            val armorBonusTrue = (monster.baseArmor * 0.45).coerceAtMost(stats.damage * 2.2)
            if (armorBonusTrue > 2.0) {
                applySecondaryDamage(monster, armorBonusTrue, DamageType.TRUE, 1f, tower)
            }
        }

        // LIGHTNING_PILLAR (闪电球): applies SHOCKED (4s) + Conductive Arc on every 2 hits (or 45% under CONDUCTIVE_CHAIN)!
        if (tower.type == TowerType.LIGHTNING_PILLAR && monster.hp > 0.0) {
            monster.shockedTimer = maxOf(monster.shockedTimer, 4.0f)
        } else if (monster.shockedTimer > 0f && monster.hp > 0.0) {
            monster.shockedHitCounter++
            val condStacks = RelicCatalog.totalStacks(relics, RelicId.CONDUCTIVE_CHAIN)
            val arcProcs = monster.shockedHitCounter % 2 == 0 || (condStacks > 0 && Random.nextFloat() < 0.45f)
            if (arcProcs) {
                val arcTarget = monsters
                    .filter { it.hp > 0.0 && it.id != monster.id && hypot(it.x - monster.x, it.y - monster.y) <= 2.4f }
                    .minByOrNull { hypot(it.x - monster.x, it.y - monster.y) }
                if (arcTarget != null) {
                    val arcDmg = stats.damage * 0.42 * (1f + condStacks * 0.40f)
                    beams.add(BeamEffect(nextId(), listOf(monster.x to monster.y, arcTarget.x to arcTarget.y), 0xFF60A5FA, 0.16f, 0.16f, 2.5f))
                    applySecondaryDamage(arcTarget, arcDmg, DamageType.MAGIC, pierce, tower)
                }
            }
        }

        // ELEMENTAL REACTION: burning + shocked targets overload every third follow-up hit.
        // This rewards pairing Flame Cannon with Lightning Pillar without adding passive stat soup.
        if (tower.type == TowerType.FLAME_CANNON && monster.hp > 0.0 &&
            monster.shockedTimer > 0f && monster.burnDps > 0.0 &&
            monster.shockedHitCounter > 0 && monster.shockedHitCounter % 3 == 0
        ) {
            val overloadDamage = stats.damage * 0.72
            val overloadRadius = 1.45f
            rings.add(RingEffect(nextId(), monster.x, monster.y, overloadRadius, 0xFFFF9F43, 0.30f, 0.30f))
            spawnFloatingText(monster.x, monster.y - 0.48f, "⚡🔥过载爆燃!", 0xFFFFB454, isLarge = true)
            monsters.filter {
                it.hp > 0.0 && hypot(it.x - monster.x, it.y - monster.y) <= overloadRadius
            }.forEach { other ->
                applySecondaryDamage(
                    other,
                    overloadDamage * if (other.id == monster.id) 0.45 else 0.72,
                    DamageType.TRUE,
                    pierce,
                    tower
                )
                if (other.id != monster.id) {
                    beams.add(BeamEffect(nextId(), listOf(monster.x to monster.y, other.x to other.y), 0xFFFFA34A, 0.14f, 0.14f, 2.2f))
                }
            }
            onSfx(GameSfx.SHOOT_BOOM)
        }

        // LUCKY_CAT (招财战鼓猫): applies 4.5s Bounty Mark (+15% dmg taken & +30% kill gold)
        if (tower.type == TowerType.LUCKY_CAT && monster.hp > 0.0) {
            monster.bountyMarkTimer = maxOf(monster.bountyMarkTimer, 4.5f)
        }

        // Relic: ECHO_CAST — 22% chance (up to 45%) to launch a 75% arcane echo bolt!
        val echoStacks = RelicCatalog.totalStacks(relics, RelicId.ECHO_CAST)
        if (echoStacks > 0 && triggerEquipSkill && monster.hp > 0.0 &&
            Random.nextFloat() < (echoStacks * 0.22f).coerceAtMost(0.45f)
        ) {
            val echoDmg = stats.damage * 0.75
            beams.add(BeamEffect(nextId(), listOf(tower.gx + 0.5f to tower.gy + 0.5f, monster.x to monster.y), 0xFFA855F7, 0.18f, 0.18f, 2.8f))
            applySecondaryDamage(monster, echoDmg, DamageType.MAGIC, pierce, tower)
        }

        // Relic: KNOCKBACK_GALE + FROST_ORB 4th hit knockback!
        val canKnock = monster.bossType == null && MonsterAffix.UNSTOPPABLE !in monster.affixes &&
            monster.knockbackResistTimer <= 0f && monster.hp > 0.0
        if (canKnock) {
            val frostOrbKnock = tower.type == TowerType.FROST_ORB && triggerEquipSkill && tower.attackCount % 4 == 0
            val galeRelicKnock = isCrit && RelicCatalog.totalStacks(relics, RelicId.KNOCKBACK_GALE) > 0 && Random.nextFloat() < 0.22f
            if (frostOrbKnock || galeRelicKnock) {
                val pushTiles = if (frostOrbKnock) 0.70f else 0.65f
                val mPath = map.paths[monster.pathIndex.coerceIn(0, map.paths.lastIndex)]
                monster.progress = (monster.progress - pushTiles).coerceAtLeast(0f)
                val pIdx = monster.progress.toInt().coerceIn(0, mPath.lastIndex - 1)
                val pFrac = monster.progress - pIdx
                monster.x = mPath[pIdx].first + (mPath[pIdx + 1].first - mPath[pIdx].first) * pFrac + 0.5f
                monster.y = mPath[pIdx].second + (mPath[pIdx + 1].second - mPath[pIdx].second) * pFrac + 0.5f
                monster.knockbackResistTimer = 1.5f
                spawnFloatingText(monster.x, monster.y - 0.28f, "⬅️击退", 0xFF2EC4B6)
            }
        }

        // Evolution: AFTERSHOCK
        val aftershockEvo = tower.evolutionStacks(TowerEvolution.AFTERSHOCK)
        if (aftershockEvo > 0 && triggerEquipSkill) {
            val shockDmg = stats.damage * 0.70 * aftershockEvo
            rings.add(RingEffect(nextId(), monster.x, monster.y, 1.70f, 0xFF8B5CF6, 0.30f, 0.30f))
            monsters.filter { it.hp > 0.0 && hypot(it.x - monster.x, it.y - monster.y) <= 1.70f }.forEach { other ->
                other.armorShred = maxOf(other.armorShred, (0.24f * aftershockEvo).coerceAtMost(0.55f))
                applySecondaryDamage(other, shockDmg, DamageType.TRUE, pierce, tower)
            }
            spawnFloatingText(monster.x, monster.y - 0.38f, "🌋余震-${BalanceFormulas.formatCompact(shockDmg)}", 0xFFC084FC)
        }

        // ─── Pure Skill-Based Equipment Effects ───
        val towerSouls = equippedSoulsProvider(tower.id)

        val botrkInfo = equipSkillInfo(towerSouls, MitamaSet.GIANT_SLAYER)
        if (botrkInfo.first > 0f && monster.hp > 0.0) {
            val pct = 0.040 * botrkInfo.first
            val rawBotrk = (monster.hp * pct).coerceAtMost(stats.damage * (if (monster.bossType != null) 3.2 else 4.0) * botrkInfo.first)
            if (rawBotrk > 1.0) {
                applySecondaryDamage(monster, rawBotrk, DamageType.PHYSICAL, pierce, tower)
                rings.add(RingEffect(nextId(), monster.x, monster.y, 0.72f, 0xFFE53935, 0.18f, 0.18f))
                if (triggerEquipSkill) {
                    spawnFloatingText(monster.x, monster.y - 0.30f, "末世-${BalanceFormulas.formatCompact(rawBotrk)}", 0xFFFF6B6B)
                }
            }
        }

        val jeweledInfo = equipSkillInfo(towerSouls, MitamaSet.JEWELED_GAUNTLET)
        if (jeweledInfo.first > 0f && monster.hp > 0.0) {
            val hasTyped = monster.physShield > 0.0 || monster.magicShield > 0.0 || monster.trueShield > 0.0
            val mult = if (hasTyped) 2.0 else 1.0
            val burstDmg = stats.damage * 0.55 * jeweledInfo.first * mult
            applySecondaryDamage(monster, burstDmg, DamageType.MAGIC, pierce, tower)
            if (hasTyped && monster.physShield > 0.0) {
                monster.physShield = (monster.physShield - burstDmg * 0.6).coerceAtLeast(0.0)
            }
        }

        val bloodGoldInfo = equipSkillInfo(towerSouls, MitamaSet.BLOOD_GOLD)
        if (bloodGoldInfo.first > 0f && triggerEquipSkill) {
            addGold(if (bloodGoldInfo.second) 3 else 2)
        }

        val morelloInfo = equipSkillInfo(towerSouls, MitamaSet.MORELLO)
        if (morelloInfo.first > 0f && monster.hp > 0.0) {
            val burnR = if (morelloInfo.second) 1.7f else 1.3f
            val burnRate = stats.damage * 0.36 * morelloInfo.first
            monsters.filter { it.hp > 0.0 && hypot(it.x - monster.x, it.y - monster.y) <= burnR }.forEach { other ->
                other.burnStacks = (other.burnStacks + 1).coerceAtMost(5)
                other.burnDps = maxOf(other.burnDps, burnRate)
                other.burnTimer = 5.0f
                other.grievousWoundsTimer = maxOf(other.grievousWoundsTimer, 5.0f)
            }
        }

        if (MitamaSet.COMP_ROD in stats.activeTwoSets && monster.hp > 0.0) {
            val rodDmg = stats.damage * 0.25
            monsters.filter { it.hp > 0.0 && it.id != monster.id && hypot(it.x - monster.x, it.y - monster.y) <= 0.85f }
                .forEach { other -> applySecondaryDamage(other, rodDmg, DamageType.MAGIC, pierce, tower) }
        }
        if (MitamaSet.COMP_GLOVE in stats.activeTwoSets && triggerEquipSkill && Random.nextFloat() < 0.28f) {
            val sparkTarget = monsters.filter { it.hp > 0.0 && it.id != monster.id && hypot(it.x - monster.x, it.y - monster.y) <= 2.4f }.firstOrNull()
            if (sparkTarget != null) {
                beams.add(BeamEffect(nextId(), listOf(monster.x to monster.y, sparkTarget.x to sparkTarget.y), 0xFFEC4899, 0.16f, 0.16f, 2.4f))
                applySecondaryDamage(sparkTarget, stats.damage * 0.55, DamageType.MAGIC, pierce, tower)
            }
        }
        if (MitamaSet.COMP_BELT in stats.activeTwoSets && monster.hp > 0.0) {
            monster.burnStacks = maxOf(monster.burnStacks, 1)
            monster.burnDps = maxOf(monster.burnDps, stats.damage * 0.22)
            monster.burnTimer = maxOf(monster.burnTimer, 3.0f)
        }
        if (MitamaSet.COMP_ARMOR in stats.activeTwoSets && monster.hp > 0.0 && Random.nextFloat() < 0.25f) {
            monster.slowAmount = maxOf(monster.slowAmount, 0.25f)
            monster.slowTimer = maxOf(monster.slowTimer, 1.6f)
        }
        if (MitamaSet.COMP_SPATULA in stats.activeTwoSets && triggerEquipSkill && Random.nextFloat() < 0.30f) {
            addGold(2)
        }

        if (triggerEquipSkill) {
            val atkNum = tower.attackCount.coerceAtLeast(1)

            val shivInfo = equipSkillInfo(towerSouls, MitamaSet.STATIKK_SHIV)
            val shivFreq = 2
            if (shivInfo.first > 0f && atkNum % shivFreq == 0) {
                val bounces = if (shivInfo.second) 5 else 4
                val arcDmg = stats.damage * 0.82 * shivInfo.first
                val pts = mutableListOf(monster.x to monster.y)
                val arcTargets = monsters.filter { it.hp > 0.0 && hypot(it.x - monster.x, it.y - monster.y) <= 3.1f }
                    .sortedBy { if (it.id == monster.id) -1f else hypot(it.x - monster.x, it.y - monster.y) }
                    .take(bounces)
                arcTargets.forEach { other ->
                    pts.add(other.x to other.y)
                    other.armorShred = maxOf(other.armorShred, 0.25f)
                    applySecondaryDamage(other, arcDmg, DamageType.MAGIC, pierce, tower)
                }
                if (pts.size >= 2) {
                    beams.add(BeamEffect(nextId(), pts, 0xFF00B4D8, 0.26f, 0.26f, 3.8f))
                    spawnFloatingText(monster.x, monster.y - 0.38f, "⚡电刀!", 0xFF38BDF8)
                }
            }

            val ludenInfo = equipSkillInfo(towerSouls, MitamaSet.RABADON)
            val ludenFreq = 2
            if (ludenInfo.first > 0f && atkNum % ludenFreq == 0) {
                val blastDmg = stats.damage * 1.45 * ludenInfo.first
                rings.add(RingEffect(nextId(), monster.x, monster.y, 1.85f, 0xFF7C3AED, 0.34f, 0.34f))
                monsters.filter { it.hp > 0.0 && hypot(it.x - monster.x, it.y - monster.y) <= 1.85f }.forEach { other ->
                    applySecondaryDamage(other, blastDmg, DamageType.MAGIC, pierce, tower)
                }
                val missileCount = if (ludenInfo.second) 5 else 4
                val missileDmg = stats.damage * 0.45 * ludenInfo.first
                monsters.filter { it.hp > 0.0 && hypot(it.x - monster.x, it.y - monster.y) <= 3.3f }
                    .sortedBy { it.id == monster.id }
                    .take(missileCount)
                    .forEach { other ->
                        beams.add(BeamEffect(nextId(), listOf(monster.x to monster.y, other.x to other.y), 0xFFA855F7, 0.22f, 0.22f, 2.8f))
                        applySecondaryDamage(other, missileDmg, DamageType.MAGIC, pierce, tower)
                    }
                spawnFloatingText(monster.x, monster.y - 0.42f, "🔮回响!", 0xFFC084FC, isLarge = true)
            }

            val ieInfo = equipSkillInfo(towerSouls, MitamaSet.INFINITY_EDGE)
            val ieFreq = 3
            if (ieInfo.first > 0f && atkNum % ieFreq == 0) {
                val cleaveDmg = stats.damage * 2.40 * ieInfo.first
                rings.add(RingEffect(nextId(), monster.x, monster.y, 1.35f, 0xFFFFA000, 0.32f, 0.32f))
                monsters.filter { it.hp > 0.0 && hypot(it.x - monster.x, it.y - monster.y) <= 1.35f }.forEach { other ->
                    applySecondaryDamage(other, cleaveDmg, DamageType.TRUE, pierce, tower)
                }
                spawnFloatingText(monster.x, monster.y - 0.44f, "🗡️天罚!${BalanceFormulas.formatCompact(cleaveDmg)}", 0xFFFFD166, isLarge = true)
            }

            val guinsooInfo = equipSkillInfo(towerSouls, MitamaSet.GUINSOO)
            if (guinsooInfo.first > 0f) {
                tower.guinsooStacks++
                val targetStacks = 3
                if (tower.guinsooStacks >= targetStacks) {
                    tower.guinsooStacks = 0
                    val bolts = if (guinsooInfo.second) 3 else 2
                    val boltDmg = stats.damage * 0.85 * guinsooInfo.first
                    monsters.filter { it.hp > 0.0 && hypot(it.x - monster.x, it.y - monster.y) <= 3.0f }
                        .take(bolts)
                        .ifEmpty { if (monster.hp > 0.0) listOf(monster) else emptyList() }
                        .forEach { other ->
                            beams.add(BeamEffect(nextId(), listOf(tower.gx + 0.5f to tower.gy + 0.5f, other.x to other.y), 0xFFFF5722, 0.22f, 0.22f, 3.0f))
                            applySecondaryDamage(other, boltDmg, DamageType.TRUE, pierce, tower)
                        }
                    spawnFloatingText(monster.x, monster.y - 0.34f, "🔥幻影×$bolts!", 0xFFFF8A65)
                }
            }

            val lwInfo = equipSkillInfo(towerSouls, MitamaSet.LAST_WHISPER)
            val lwFreq = 2
            if (lwInfo.first > 0f && atkNum % lwFreq == 0 && monster.hp > 0.0) {
                monster.armorShred = maxOf(monster.armorShred, 0.40f)
                val snipeDmg = stats.damage * 0.90 * lwInfo.first
                applySecondaryDamage(monster, snipeDmg, DamageType.TRUE, pierce, tower)
                beams.add(BeamEffect(nextId(), listOf(tower.gx + 0.5f to tower.gy + 0.5f, monster.x to monster.y), 0xFFFB7185, 0.20f, 0.20f, 3.6f))
                spawnFloatingText(monster.x, monster.y - 0.34f, "🎯穿甲!${BalanceFormulas.formatCompact(snipeDmg)}", 0xFFFDA4AF)
            }

            val fhInfo = equipSkillInfo(towerSouls, MitamaSet.FROZEN_HEART)
            val fhFreq = 2
            if (fhInfo.first > 0f && atkNum % fhFreq == 0) {
                val freezeChance = if (fhInfo.second) 0.55f else 0.38f
                rings.add(RingEffect(nextId(), monster.x, monster.y, 1.9f, 0xFF0EA5E9, 0.34f, 0.34f))
                monsters.filter { it.hp > 0.0 && hypot(it.x - monster.x, it.y - monster.y) <= 1.9f }.forEach { other ->
                    other.slowAmount = maxOf(other.slowAmount, 0.55f)
                    other.slowTimer = maxOf(other.slowTimer, 2.8f)
                    if (MonsterAffix.UNSTOPPABLE !in other.affixes && Random.nextFloat() < freezeChance) {
                        other.freezeTimer = maxOf(other.freezeTimer, 1.2f)
                    }
                    applySecondaryDamage(other, stats.damage * 0.45 * fhInfo.first, DamageType.MAGIC, pierce, tower)
                }
            }

            val crownInfo = equipSkillInfo(towerSouls, MitamaSet.SPATULA_CROWN)
            val crownFreq = 3
            if (crownInfo.first > 0f && atkNum % crownFreq == 0) {
                val target = monsters.filter { it.hp > 0.0 }.maxByOrNull { it.hp }
                if (target != null) {
                    val thunderDmg = stats.damage * 1.25 * crownInfo.first
                    if (target.hitShield > 0) target.hitShield = (target.hitShield - (if (crownInfo.second) 3 else 2)).coerceAtLeast(0)
                    if (MonsterAffix.UNSTOPPABLE !in target.affixes) target.stunTimer = maxOf(target.stunTimer, 0.8f)
                    beams.add(BeamEffect(nextId(), listOf(target.x to 0f, target.x to target.y), 0xFFFFB703, 0.32f, 0.32f, 4.4f))
                    rings.add(RingEffect(nextId(), target.x, target.y, 1.5f, 0xFFFFB703, 0.36f, 0.36f))
                    applySecondaryDamage(target, thunderDmg, DamageType.TRUE, pierce, tower)
                    spawnFloatingText(target.x, target.y - 0.42f, "👑天雷!${BalanceFormulas.formatCompact(thunderDmg)}", 0xFFFFE066, isLarge = true)
                }
            }

            val thievesInfo = equipSkillInfo(towerSouls, MitamaSet.THIEVES_GLOVES)
            if (thievesInfo.first > 0f) {
                val rolls = 1
                repeat(rolls) {
                    when (Random.nextInt(4)) {
                        0 -> if (monster.hp > 0.0) {
                            beams.add(BeamEffect(nextId(), listOf(monster.x to 0f, monster.x to monster.y), 0xFFF43F5E, 0.24f, 0.24f, 3.2f))
                            applySecondaryDamage(monster, stats.damage * 0.78 * thievesInfo.first, DamageType.TRUE, pierce, tower)
                        }
                        1 -> {
                            rings.add(RingEffect(nextId(), monster.x, monster.y, 1.4f, 0xFF38BDF8, 0.26f, 0.26f))
                            monsters.filter { it.hp > 0.0 && hypot(it.x - monster.x, it.y - monster.y) <= 1.4f }.forEach { other ->
                                other.slowAmount = maxOf(other.slowAmount, 0.45f)
                                other.slowTimer = maxOf(other.slowTimer, 1.8f)
                            }
                        }
                        2 -> if (monster.hp > 0.0) {
                            monster.armorShred = maxOf(monster.armorShred, 0.45f)
                            applySecondaryDamage(monster, stats.damage * 0.58 * thievesInfo.first, DamageType.TRUE, 0.90f, tower)
                        }
                        else -> addGold(if (thievesInfo.second) 7 else 5)
                    }
                }
            }

            if (MitamaSet.COMP_SWORD in stats.activeTwoSets && atkNum % 3 == 0 && monster.hp > 0.0) {
                applySecondaryDamage(monster, stats.damage * 0.45, DamageType.PHYSICAL, pierce, tower)
                rings.add(RingEffect(nextId(), monster.x, monster.y, 0.8f, 0xFFF59E0B, 0.18f, 0.18f))
            }

            val convInfo = equipSkillInfo(towerSouls, MitamaSet.CRIT_CONVERTER)
            if (convInfo.first > 0f && isCrit) {
                val cleaveDmg = stats.damage * (0.45 + minOf(stats.overcappedCrit, 2.0f) * 0.65) * convInfo.first
                rings.add(RingEffect(nextId(), monster.x, monster.y, 1.15f, 0xFFE11D48, 0.24f, 0.24f))
                monsters.filter { it.hp > 0.0 && hypot(it.x - monster.x, it.y - monster.y) <= 1.15f }.forEach { other ->
                    applySecondaryDamage(other, cleaveDmg, DamageType.TRUE, pierce, tower)
                }
                spawnFloatingText(monster.x, monster.y - 0.36f, "💢溢暴-${BalanceFormulas.formatCompact(cleaveDmg)}", 0xFFFB7185)
            }
        }

        if (MonsterAffix.REFLECT_CURSE in monster.affixes && Random.nextFloat() < 0.22f) {
            towers.firstOrNull { it.id == tower.id }?.let { t ->
                t.slowAuraTimer = maxOf(t.slowAuraTimer, 1.2f)
                t.slowAuraFactor = maxOf(t.slowAuraFactor, 0.10f)
            }
        }

        val resist = if (MonsterAffix.HASTE_RESIST in monster.affixes) 0.55f else 1.0f
        val unstoppable = MonsterAffix.UNSTOPPABLE in monster.affixes
        val tailoredControl = tower.evolutions.filter { it.ownerType == tower.type }.sumOf { it.controlPct.toDouble() }.toFloat()
        val genericControl = relics.sumOf { it.controlPct.toDouble() * it.stacks }.toFloat()
        val ctrlDurScale = 1f + tower.evolutionStacks(TowerEvolution.PULSE_RING) * 0.38f + tailoredControl + genericControl

        val vulnEvo = tower.evolutionStacks(TowerEvolution.VULN_CURSE)
        if (vulnEvo > 0) {
            monster.vulnRatio = maxOf(monster.vulnRatio, (0.22f * vulnEvo).coerceAtMost(0.42f))
            monster.vulnTimer = maxOf(monster.vulnTimer, 4.0f * ctrlDurScale)
        }

        if (tower.type.slowPercent > 0f) {
            val s = tower.type.slowPercent.coerceAtMost(0.70f)
            if (s >= monster.slowAmount) monster.slowAmount = s
            monster.slowTimer = maxOf(monster.slowTimer, tower.type.slowDuration * resist * ctrlDurScale)
        }
        if (tower.type.burnDpsRatio > 0f) {
            val alreadyMaxBurn = monster.burnStacks >= 3
            monster.burnStacks = (monster.burnStacks + 1).coerceAtMost(3)
            monster.burnDps = maxOf(monster.burnDps, rawDamage * tower.type.burnDpsRatio)
            monster.burnTimer = 3.5f
            if (tower.type == TowerType.FLAME_CANNON) {
                monster.dodgeDisabledTimer = maxOf(monster.dodgeDisabledTimer, 3.5f)
                if (alreadyMaxBurn && monster.hp > 0.0) {
                    val popDmg = rawDamage * 0.65
                    applySecondaryDamage(monster, popDmg, DamageType.TRUE, pierce, tower)
                    if (triggerEquipSkill) {
                        spawnFloatingText(monster.x, monster.y - 0.34f, "🔥爆燃-${BalanceFormulas.formatCompact(popDmg)}", 0xFFFF9F1C)
                    }
                }
            }
        }
        if (tower.type.poisonDpsRatio > 0f && monster.hp > 0.0) {
            // POISON_LANTERN inflicts 75% Grievous Wounds (anti-heal)!
            monster.grievousWoundsTimer = maxOf(monster.grievousWoundsTimer, 4.0f * ctrlDurScale)
            monster.poisonCritRate = maxOf(monster.poisonCritRate, stats.critRate)
            monster.poisonCritDmg = maxOf(monster.poisonCritDmg, stats.critDmg)
            monster.poisonTimer = maxOf(monster.poisonTimer, 4.5f * ctrlDurScale)
            if (monster.poisonTickTimer <= 0f) monster.poisonTickTimer = 1.0f
            monster.poisonStacks = (monster.poisonStacks + 1).coerceAtMost(5)
            if (monster.poisonStacks >= 5) {
                monster.poisonStacks = 0
                var burstRaw = monster.hp * tower.type.poisonDpsRatio.toDouble()
                val burstCrit = Random.nextFloat() < monster.poisonCritRate
                if (burstCrit) {
                    val critMult = if (MonsterAffix.CRIT_GUARD in monster.affixes) monster.poisonCritDmg * 0.70 else monster.poisonCritDmg.toDouble()
                    burstRaw *= critMult
                }
                val poisonMult = if (MonsterAffix.ANTIDOTE in monster.affixes) 0.4 else 1.0
                val mitigated = BalanceFormulas.applyMagicResist(burstRaw * poisonMult, monster.baseMagicResist, stats.pierce, monster.magicShred)
                val (afterShield, _) = absorbByShield(monster, mitigated, DamageType.MAGIC)
                if (afterShield.isFinite() && afterShield > 0.0) {
                    monster.hp -= afterShield
                }
                rings.add(RingEffect(nextId(), monster.x, monster.y, 0.95f, 0xFF84CC16, 0.28f, 0.28f))
                if (afterShield > 0.5) {
                    spawnFloatingText(
                        monster.x + (Random.nextFloat() - 0.5f) * 0.22f,
                        monster.y - 0.35f,
                        if (burstCrit) "毒暴!${BalanceFormulas.formatCompact(afterShield)}" else "满毒-${BalanceFormulas.formatCompact(afterShield)}",
                        if (burstCrit) 0xFFBEF264 else 0xFF84CC16,
                        isLarge = burstCrit
                    )
                }
            }
        }
        if (tower.type.armorShredRatio > 0f) {
            monster.armorShred = (monster.armorShred + tower.type.armorShredRatio * 0.5f).coerceAtMost(0.70f)
        }

        val hitBonus = 1f + stats.effectHit
        val bossCcMult = if (monster.bossType != null) {
            when {
                wave >= 60 -> 0.35f
                wave >= 30 -> 0.55f
                else -> 0.80f
            }
        } else 1.0f

        if (!unstoppable) {
            if (tower.type.freezeChance > 0f && Random.nextFloat() < tower.type.freezeChance * hitBonus) {
                monster.freezeTimer = maxOf(monster.freezeTimer, 1.15f * resist * ctrlDurScale * bossCcMult)
            }
            if (tower.type.stunChance > 0f && Random.nextFloat() < tower.type.stunChance * hitBonus) {
                monster.stunTimer = maxOf(monster.stunTimer, tower.type.stunDuration * resist * ctrlDurScale * bossCcMult)
            }
        }

        if (!tower.type.isPulse && goldPerHitOverride > 0) addGold(goldPerHitOverride)

        if (isCrit && finalDmg > 0.5) {
            spawnFloatingText(
                monster.x + (Random.nextFloat() - 0.5f) * 0.3f,
                monster.y - 0.2f,
                "暴${BalanceFormulas.formatCompact(finalDmg)}",
                0xFFFFD166
            )
        }

        if (!monster.hp.isFinite() || monster.hp <= 0.0) {
            monster.hp = 0.0
            if (monsters.remove(monster)) {
                handleMonsterDeath(monster, tower)
            }
            return
        }

        val postHpRatio = (monster.hp / monster.maxHp).toFloat()
        if (!monster.poleVaultUsed && !monster.isSummoned &&
            MonsterAffix.POLE_VAULT in monster.affixes && postHpRatio < 0.80f
        ) {
            monster.poleVaultUsed = true
            val mPath = map.paths[monster.pathIndex.coerceIn(0, map.paths.lastIndex)]
            val maxSafe = (mPath.size - 2.2f).coerceAtLeast(0f)
            val oldX = monster.x
            val oldY = monster.y
            monster.progress = (monster.progress + 2.2f).coerceAtMost(maxSafe)
            val pIdx = monster.progress.toInt().coerceIn(0, mPath.lastIndex - 1)
            val pFrac = monster.progress - pIdx
            monster.x = mPath[pIdx].first + (mPath[pIdx + 1].first - mPath[pIdx].first) * pFrac + 0.5f
            monster.y = mPath[pIdx].second + (mPath[pIdx + 1].second - mPath[pIdx].second) * pFrac + 0.5f
            beams.add(BeamEffect(nextId(), listOf(oldX to oldY, monster.x to monster.y), 0xFFE76F51, 0.42f, 0.42f, 3.6f))
            spawnFloatingText(monster.x, monster.y - 0.3f, "撑杆跃进!", 0xFFE76F51, true)
        }
        if (!monster.impThrowUsed && !monster.isSummoned &&
            MonsterAffix.IMP_THROW in monster.affixes && postHpRatio < 0.50f
        ) {
            monster.impThrowUsed = true
            val mPath = map.paths[monster.pathIndex.coerceIn(0, map.paths.lastIndex)]
            val maxSafe = (mPath.size - 2.2f).coerceAtLeast(0f)
            val targetProg = (monster.progress + 2.8f).coerceAtMost(maxSafe)
            val pIdx = targetProg.toInt().coerceIn(0, mPath.lastIndex - 1)
            val pFrac = targetProg - pIdx
            val landX = mPath[pIdx].first + (mPath[pIdx + 1].first - mPath[pIdx].first) * pFrac + 0.5f
            val landY = mPath[pIdx].second + (mPath[pIdx + 1].second - mPath[pIdx].second) * pFrac + 0.5f
            beams.add(BeamEffect(nextId(), listOf(monster.x to monster.y, landX to landY), 0xFF8338EC, 0.48f, 0.48f, 3.4f))
            repeat(2) { i ->
                spawnMonster(
                    MonsterKind.SWARM,
                    atProgress = (targetProg - i * 0.45f).coerceIn(0f, maxSafe),
                    isSummoned = true,
                    hpScale = 0.72,
                    pathIndex = monster.pathIndex
                )
            }
            spawnFloatingText(monster.x, monster.y - 0.3f, "投掷小鬼!", 0xFF8338EC, true)
        }
    }

    private fun applyHitToObstacle(obstacle: MapObstacle, dmg: Double, @Suppress("UNUSED_PARAMETER") tower: TowerInstance?) {
        obstacle.hp -= dmg
        obstacle.hitFlash = 1f
        onSfx(GameSfx.MONSTER_HIT)
        if (obstacle.hp <= 0.0) {
            val idx = obstacles.indexOfFirst { it.id == obstacle.id }
            if (idx >= 0) {
                obstacles.removeAt(idx)
                if (focusedObstacleId == obstacle.id) focusedObstacleId = null
                val reward = obstacle.kind.goldBonus
                addGold(reward)
                if (obstacle.kind == ObstacleKind.BOSS_BLOCK) {
                    val freedTower = towers.firstOrNull { it.gx == obstacle.gx && it.gy == obstacle.gy }
                    if (freedTower != null) freedTower.pulseAnim = 1f
                    spawnFloatingText(
                        obstacle.gx + 0.5f,
                        obstacle.gy + 0.2f,
                        if (freedTower != null) "解地救塔 +${reward}金!" else "解地成功 +${reward}金!",
                        0xFF4ADE80,
                        true
                    )
                    rings.add(RingEffect(nextId(), obstacle.gx + 0.5f, obstacle.gy + 0.5f, 1.8f, 0xFF4ADE80, 0.48f, 0.48f))
                    onEssenceEarned(5)
                } else {
                    spawnFloatingText(obstacle.gx + 0.5f, obstacle.gy + 0.2f, "+${reward}金", 0xFFFFD166, true)
                    rings.add(RingEffect(nextId(), obstacle.gx + 0.5f, obstacle.gy + 0.5f, 1.6f, 0xFFF5C542, 0.45f, 0.45f))

                    // Reveal any Hidden Tactical Terrain under this obstacle!
                    val key = obstacle.gx to obstacle.gy
                    val hiddenTerrain = map.hiddenTerrainTiles[key]
                    if (hiddenTerrain != null && key !in revealedTerrainTiles) {
                        revealedTerrainTiles[key] = hiddenTerrain
                        rings.add(RingEffect(nextId(), obstacle.gx + 0.5f, obstacle.gy + 0.5f, 2.1f, hiddenTerrain.colorHex, 0.65f, 0.65f))
                        spawnFloatingText(obstacle.gx + 0.5f, obstacle.gy - 0.15f, "✨解锁${hiddenTerrain.label}!", hiddenTerrain.colorHex, true)
                        showBossBanner("✨ 清除障碍解锁隐藏地形：【${hiddenTerrain.label}】(${hiddenTerrain.desc})", 2.8f)
                    }

                    if (obstacle.kind == ObstacleKind.SHRINE_SEAL || obstacle.kind == ObstacleKind.GOLDEN_CHEST) {
                        dropMitamaSoul(guaranteedHigh = obstacle.kind == ObstacleKind.SHRINE_SEAL, forceComponent = obstacle.kind == ObstacleKind.GOLDEN_CHEST)
                        onEssenceEarned((12 * difficulty.rewardMult).roundToInt())
                        if (plantFood < 5 && Random.nextFloat() < 0.35f) {
                            plantFood++
                            spawnFloatingText(obstacle.gx + 0.5f, obstacle.gy - 0.1f, "+1 能量豆!", 0xFF4ADE80, true)
                        }
                    }
                }
            }
        }
    }

    fun activateCarrotStorm(): Boolean {
        if (stormCharge < 100f) return false
        if (status != GameStatus.RUNNING && status != GameStatus.PREPARING) return false
        if (monsters.isEmpty() && obstacles.none { it.kind == ObstacleKind.BOSS_BLOCK }) return false

        stormCharge = 0f
        onSfx(GameSfx.SHOOT_BOOM)
        val cx = map.cols * 0.5f
        val cy = map.rows * 0.5f
        rings.add(RingEffect(nextId(), cx, cy, 12.0f, 0xFFFFD84D, 0.72f, 0.72f))
        rings.add(RingEffect(nextId(), cx, cy, 7.5f, 0xFFFF595E, 0.52f, 0.52f))
        spawnFloatingText(cx, cy - 0.6f, "⚡萝卜神雷·全屏破盾!⚡", 0xFFFFE066, true)

        val targets = monsters.toList()
        var slain = 0
        var textCount = 0
        for (m in targets) {
            if (!m.hp.isFinite() || m.hp <= 0.0) {
                m.hp = 0.0
                if (monsters.remove(m)) {
                    slain++
                    handleMonsterDeath(m, null)
                }
                continue
            }
            val hadAnyShield = m.hitShield > 0 || m.physShield > 0.0 || m.magicShield > 0.0 || m.trueShield > 0.0
            if (m.bossType == null) {
                m.hitShield = 0
                m.physShield = 0.0
                m.magicShield = 0.0
                m.trueShield = 0.0
            } else {
                if (m.hitShield > 0) {
                    val strip = maxOf(4, (m.hitShield * 0.5f).roundToInt())
                    m.hitShield = (m.hitShield - strip).coerceAtLeast(0)
                }
                m.physShield *= 0.40
                m.magicShield *= 0.40
                m.trueShield *= 0.40
            }
            val stormDmg = m.maxHp * (if (m.bossType != null) 0.12 else 0.25) + BalanceFormulas.monsterBaseHp(wave, difficulty) * 0.45
            m.hp -= stormDmg
            m.stunTimer = maxOf(m.stunTimer, if (m.bossType != null) 1.2f else 1.8f)
            m.hitFlash = 1f
            rings.add(RingEffect(nextId(), m.x, m.y, 1.55f, if (hadAnyShield) 0xFF38BDF8 else 0xFFFFD84D, 0.42f, 0.42f))
            beams.add(BeamEffect(nextId(), listOf(m.x to 0.0f, m.x to m.y), 0xFFFFF3B0, 0.36f, 0.36f, 4.0f))
            if (textCount < 14) {
                textCount++
                val tag = if (hadAnyShield) "⚡破盾 -${BalanceFormulas.formatCompact(stormDmg)}" else "⚡-${BalanceFormulas.formatCompact(stormDmg)}"
                spawnFloatingText(m.x, m.y - 0.35f, tag, if (hadAnyShield) 0xFF38BDF8 else 0xFFFFE066, isLarge = hadAnyShield || m.bossType != null)
            }
            if (!m.hp.isFinite() || m.hp <= 0.0) {
                m.hp = 0.0
                if (monsters.remove(m)) {
                    slain++
                    handleMonsterDeath(m, null)
                }
            }
        }
        obstacles.filter { it.kind == ObstacleKind.BOSS_BLOCK }.toList().forEach { ob ->
            applyHitToObstacle(ob, ob.maxHp * 0.55, null)
        }
        if (slain >= 6 && plantFood < 5) {
            plantFood++
            spawnFloatingText(cx, cy + 0.4f, "神雷连杀+$slain · 获1能量豆!", 0xFF4ADE80, true)
        }
        frameVersion++
        return true
    }

    private fun triggerComboFinisher(combo: Int) {
        val damageRatio = BalanceFormulas.comboFinisherDamageRatio(combo)
        if (damageRatio <= 0.0 || monsters.isEmpty()) return

        val cx = map.cols * 0.5f
        val cy = map.rows * 0.5f
        val color = when {
            combo >= 100 -> 0xFFFF3E6C
            combo >= 50 -> 0xFFFF8A32
            combo >= 25 -> 0xFFFFC247
            else -> 0xFF71D7FF
        }
        val stun = when {
            combo >= 100 -> 0.90f
            combo >= 50 -> 0.70f
            combo >= 25 -> 0.52f
            else -> 0.35f
        }
        rings.add(RingEffect(nextId(), cx, cy, 12.5f, color, 0.62f, 0.62f))
        val burstDamage = BalanceFormulas.monsterBaseHp(wave, difficulty) * damageRatio
        val targets = monsters.toList()
        targets.forEach { target ->
            if (target.hp > 0.0) {
                target.stunTimer = maxOf(target.stunTimer, stun)
                applySecondaryDamage(target, burstDamage, DamageType.TRUE, 1f, null)
            }
        }
        spawnFloatingText(
            cx, cy - 0.65f,
            when {
                combo >= 100 -> "💥 百连终结！全场震荡！"
                combo >= 50 -> "🔥 $combo 连击 · 狂热爆发！"
                combo >= 25 -> "⚡ $combo 连击 · 震荡冲击！"
                else -> "✨ 十连击 · 追击冲击！"
            },
            color,
            isLarge = combo >= 25
        )
        onSfx(GameSfx.SHOOT_BOOM)
    }

    private fun handleMonsterDeath(monster: Monster, killer: TowerInstance?) {
        kills++
        killer?.let { it.kills++ }
        if (kills % 300 == 0) {
            onKillMilestone(kills)
            spawnFloatingText(monster.x, monster.y - 0.65f, "${kills}杀! 免费5抽!", 0xFFFFD83B, true)
        }

        // Mutated infected yield research samples when eliminated.
        if (difficulty == DifficultyMode.ZOMBIE && !monster.isSummoned) {
            val samples = when {
                monster.isRottingBrute -> 2
                monster.isZombieScreamer || monster.isZombieExploder -> 1
                monster.isZombieBroodmother || monster.isZombieArmoredKing -> 2
                else -> 0
            }
            if (samples > 0) {
                zombieEvolutionPoints += samples
                rings.add(RingEffect(nextId(), monster.x, monster.y, 1.15f, 0xFF67E8F9, 0.36f, 0.36f))
                spawnFloatingText(monster.x, monster.y - 0.55f, "🧬 研究样本 +$samples", 0xFF67E8F9, true)
            }
        }

        // Zombie apocalypse: nearby undead briefly feed on fallen corpses.
        if (difficulty == DifficultyMode.ZOMBIE) {
            val feeders = monsters
                .filter { it.hp > 0.0 && it.id != monster.id && hypot(it.x - monster.x, it.y - monster.y) <= 1.65f }
                .sortedBy { hypot(it.x - monster.x, it.y - monster.y) }
                .take(if (activeWaveEvent == WaveEvent.ZOMBIE_INFESTATION) 6 else 4)
            feeders.forEach { zombie ->
                val feedRatio = if (activeWaveEvent == WaveEvent.ZOMBIE_INFESTATION) 0.055 else 0.035
                zombie.hp = (zombie.hp + zombie.maxHp * feedRatio).coerceAtMost(zombie.maxHp)
                zombie.frenzyTimer = maxOf(zombie.frenzyTimer, if (activeWaveEvent == WaveEvent.ZOMBIE_INFESTATION) 2.0f else 1.6f)
            }
            if (feeders.isNotEmpty()) {
                rings.add(RingEffect(nextId(), monster.x, monster.y, 1.7f, 0xFF84CC16, 0.30f, 0.30f))
                spawnFloatingText(monster.x, monster.y - 0.25f, "☣ 啃食尸体!", 0xFF84CC16)
            }
        }

        // Exploders leave a brief corrosive blast that disables nearby tower attacks.
        if (monster.isZombieExploder && difficulty == DifficultyMode.ZOMBIE) {
            spawnGroundZone(
                x = monster.x,
                y = monster.y,
                radius = 1.85f,
                kind = GroundZoneKind.CORROSION,
                dps = 0.0,
                slowAmount = 0f,
                life = 4.2f,
                ownerTowerId = ""
            )
            rings.add(RingEffect(nextId(), monster.x, monster.y, 1.85f, 0xFFFF7043, 0.52f, 0.52f))
            spawnFloatingText(monster.x, monster.y - 0.48f, "💥 爆裂感染！炮塔短暂瘫痪", 0xFFFF8A65, true)
        }

        // Zombie apocalypse: elite infected burst into a pair of fragile runners.
        // Summons cannot split again, preventing an exponential spawn loop.
        if (monster.isRottingBrute && difficulty == DifficultyMode.ZOMBIE) {
            spawnGroundZone(
                x = monster.x,
                y = monster.y,
                radius = 2.65f,
                kind = GroundZoneKind.CORROSION,
                dps = 0.0,
                slowAmount = 0f,
                life = 7.5f,
                ownerTowerId = ""
            )
            rings.add(RingEffect(nextId(), monster.x, monster.y, 2.65f, 0xFF9BC53D, 0.78f, 0.78f))
            spawnFloatingText(monster.x, monster.y - 0.55f, "☣ 腐蚀尸液！炮塔攻击-28%", 0xFFB7D94B, true)
        }

        if (
            difficulty == DifficultyMode.ZOMBIE &&
            monster.kind == MonsterKind.ELITE &&
            !monster.isRottingBrute &&
            !monster.isZombieBroodmother &&
            !monster.isSummoned &&
            monster.wave >= 5
        ) {
            repeat(2) {
                spawnMonster(
                    kind = MonsterKind.SWARM,
                    atProgress = monster.progress,
                    isSummoned = true,
                    hpScale = 0.42,
                    pathIndex = monster.pathIndex
                )
            }
            rings.add(RingEffect(nextId(), monster.x, monster.y, 2.0f, 0xFF65A30D, 0.38f, 0.38f))
            spawnFloatingText(monster.x, monster.y - 0.45f, "☣ 尸爆裂变！", 0xFF84CC16, true)
        }

        // TALISMAN (星星塔): refunds 40% cooldown on kill!
        if (killer != null && killer.type == TowerType.TALISMAN) {
            killer.cooldown *= 0.60f
        }

        // Plague Spread: POISON_LANTERN innate poison spread OR PLAGUE_SPREAD relic spreads burn + poison!
        val plagueRelicStacks = RelicCatalog.totalStacks(relics, RelicId.PLAGUE_SPREAD)
        if ((monster.poisonStacks > 0 && (killer?.type == TowerType.POISON_LANTERN || plagueRelicStacks > 0)) ||
            (monster.burnStacks > 0 && plagueRelicStacks > 0)
        ) {
            val spreadTargets = monsters
                .filter { it.hp > 0.0 && it.id != monster.id && hypot(it.x - monster.x, it.y - monster.y) <= 2.0f }
                .take(4)
            spreadTargets.forEach { other ->
                if (monster.poisonStacks > 0) {
                    other.poisonStacks = (other.poisonStacks + monster.poisonStacks).coerceAtMost(5)
                    other.poisonTimer = maxOf(other.poisonTimer, 4.0f)
                    other.grievousWoundsTimer = maxOf(other.grievousWoundsTimer, 3.0f)
                    if (other.poisonTickTimer <= 0f) other.poisonTickTimer = 0.8f
                }
                if (plagueRelicStacks > 0 && monster.burnStacks > 0) {
                    other.burnStacks = maxOf(other.burnStacks, monster.burnStacks)
                    other.burnDps = maxOf(other.burnDps, monster.burnDps)
                    other.burnTimer = maxOf(other.burnTimer, 3.0f)
                }
            }
            if (spreadTargets.isNotEmpty()) {
                rings.add(RingEffect(nextId(), monster.x, monster.y, 1.8f, 0xFF84CC16, 0.25f, 0.25f))
            }
        }

        // TOXIC_CLOUD: slain enemies burst into a lingering poison patch that infects nearby survivors.
        val toxicCloudStacks = RelicCatalog.totalStacks(relics, RelicId.TOXIC_CLOUD)
        if (toxicCloudStacks > 0) {
            val cloudRadius = (1.35f + toxicCloudStacks * 0.18f).coerceAtMost(2.0f)
            val cloudTargets = monsters.filter {
                it.hp > 0.0 && hypot(it.x - monster.x, it.y - monster.y) <= cloudRadius
            }
            cloudTargets.forEach { other ->
                other.poisonStacks = (other.poisonStacks + toxicCloudStacks).coerceAtMost(5)
                other.poisonDps = maxOf(other.poisonDps, 5.0 * toxicCloudStacks)
                other.poisonTimer = maxOf(other.poisonTimer, 3.0f + toxicCloudStacks * 0.5f)
                if (other.poisonTickTimer <= 0f) other.poisonTickTimer = 0.8f
                other.grievousWoundsTimer = maxOf(other.grievousWoundsTimer, 2.0f)
            }
            rings.add(RingEffect(nextId(), monster.x, monster.y, cloudRadius, 0xFF65A30D, 0.34f, 0.34f))
            if (cloudTargets.isNotEmpty()) {
                spawnFloatingText(monster.x, monster.y - 0.3f, "☣ 毒云扩散!", 0xFF84CC16)
            }
        }

        // Combo Fever & Storm Charge (boosted by RADISH_AEGIS!)
        comboCount++
        comboTimer = comboMaxTimer
        val aegisChargeMult = 1f + RelicCatalog.totalStacks(relics, RelicId.RADISH_AEGIS) * 0.45f
        val chargeGain = when (monster.kind) {
            MonsterKind.BOSS -> 30f
            MonsterKind.ELITE -> 12f
            MonsterKind.ARMORED, MonsterKind.SHIELDED -> 5f
            else -> 2.8f
        } * aegisChargeMult
        stormCharge = (stormCharge + chargeGain).coerceAtMost(100f)

        // Combo milestones now create visible battlefield finishers, not only passive stats.
        if (comboCount == 10 || comboCount == 25 || comboCount == 50 || comboCount == 100) {
            triggerComboFinisher(comboCount)
        }

        val feverMult = when {
            comboCount >= 100 -> 1.30f
            comboCount >= 25 -> 1.18f
            comboCount >= 10 -> 1.08f
            else -> 1f
        }
        val eventGoldMult = if (activeWaveEvent == WaveEvent.GOLD_RUSH) 1.8f else 1.0f
        val bountyMarkMult = if (monster.bountyMarkTimer > 0f) 1.30f else 1.0f
        val extraGold = (monster.goldReward * feverMult * eventGoldMult * bountyMarkMult).roundToInt().coerceAtLeast(monster.goldReward)
        addGold(extraGold)
        onSfx(if (monster.kind == MonsterKind.BOSS) GameSfx.BOSS_WARN else GameSfx.MONSTER_KO)
        spawnFloatingText(monster.x, monster.y - 0.1f, "+$extraGold", 0xFFFFE066)

        if (killer != null) {
            val kSouls = equippedSoulsProvider(killer.id)
            val bgInfo = equipSkillInfo(kSouls, MitamaSet.BLOOD_GOLD)
            if (bgInfo.first > 0f) {
                val kStats = computeTowerStats(killer)
                val blastDmg = kStats.damage * 0.70 * bgInfo.first
                val killGold = if (bgInfo.second) 8 else 5
                addGold(killGold)
                rings.add(RingEffect(nextId(), monster.x, monster.y, 1.5f, 0xFFF59E0B, 0.28f, 0.28f))
                monsters.filter { it.hp > 0.0 && it.id != monster.id && hypot(it.x - monster.x, it.y - monster.y) <= 1.5f }.forEach { other ->
                    applySecondaryDamage(other, blastDmg, DamageType.TRUE, kStats.pierce, killer)
                }
                spawnFloatingText(monster.x, monster.y - 0.3f, "🪙+${killGold}金", 0xFFFACC15)
            }
        }

        if (monster.isTreasure) {
            val jackpot = (160 + wave * 12).coerceAtMost(900)
            addGold(jackpot)
            dropMitamaSoul(guaranteedHigh = true)
            onMagatamaEarned((25 * difficulty.rewardMult).roundToInt())
            onTreasureBunnyDefeated()
            rings.add(RingEffect(nextId(), monster.x, monster.y, 2.8f, 0xFFEC4899, 0.65f, 0.65f))
            spawnFloatingText(monster.x, monster.y - 0.65f, "🎁 宝箱爆奖 +${jackpot}金 & +1抽!", 0xFFEC4899, true)
            showBossBanner("🎁 击破闪光宝箱兔！+${jackpot}金 + 装备 + 免费1抽!", 2.8f)
        }

        if (comboCount % 15 == 0) {
            val orbVal = (32 + wave * 2).coerceAtMost(140)
            if (sunOrbs.size < 6) {
                sunOrbs.add(SunOrb(nextId(), monster.x.coerceIn(1f, map.cols - 1f), monster.y.coerceIn(1f, map.rows - 1f), orbVal, 10f, 10f))
            }
            rings.add(RingEffect(nextId(), monster.x, monster.y, 2.2f, 0xFFFFD84D, 0.50f, 0.50f))
            spawnFloatingText(monster.x, monster.y - 0.45f, "${comboCount}连击爆金!", 0xFFFFD84D, true)
        }
        if (comboCount > 0 && comboCount % 80 == 0 && plantFood < 5) {
            plantFood++
            spawnFloatingText(monster.x, monster.y - 0.85f, "${comboCount}连击! +1 能量豆!", 0xFF4ADE80, true)
            showBossBanner("🔥 ${comboCount}连击奖励！赠送 1 颗能量豆!", 2.2f)
        }
        if (comboCount == 25 || comboCount == 50 || comboCount == 100) {
            val banner = when (comboCount) {
                25 -> "连击×25 · 狂热开启! 攻速+18% 暴击+8%"
                50 -> "连击×50 · 极速狂潮! 攻速+30% 攻击+15%"
                else -> "连击×100 · 无双爆发! 全塔攻速+45%!"
            }
            showBossBanner(banner, 2.2f)
        }

        if (!monster.isSummoned && MonsterAffix.SPLITTER in monster.affixes) {
            repeat(2) { i ->
                spawnMonster(
                    MonsterKind.SWARM,
                    atProgress = (monster.progress - 0.2f - i * 0.28f).coerceAtLeast(0f),
                    isSummoned = true,
                    hpScale = 0.65,
                    pathIndex = monster.pathIndex
                )
            }
        }

        val dropMult = difficulty.rewardMult
        when (monster.kind) {
            MonsterKind.BOSS -> {
                dropMitamaSoul(guaranteedHigh = wave >= 20, forceComponent = wave < 15)
                onEssenceEarned(((34 + wave / 2) * dropMult).roundToInt())
                onMagatamaEarned(((50 + (wave / 10) * 10) * dropMult).roundToInt())
                onBossDefeated()
                if (plantFood < 5) plantFood++
                spawnFloatingText(monster.x, monster.y - 0.45f, "击破${monster.bossType?.displayName ?: "首领"}! 装备掉落", 0xFFFF6B6B, true)
            }
            MonsterKind.ELITE -> {
                if (Random.nextFloat() < 0.28f * dropMult.coerceAtMost(1.5f)) {
                    dropMitamaSoul(guaranteedHigh = wave >= 30, forceComponent = wave < 25)
                }
                if (plantFood < 5 && Random.nextFloat() < 0.35f) {
                    plantFood++
                    spawnFloatingText(monster.x, monster.y - 0.35f, "+1 能量豆", 0xFF4ADE80, true)
                }
                onEssenceEarned((6 * dropMult).roundToInt())
            }
            else -> {
                if (!monster.isSummoned && Random.nextFloat() < 0.008f) {
                    dropMitamaSoul(guaranteedHigh = false, forceComponent = true)
                }
            }
        }
    }

    private fun dropMitamaSoul(guaranteedHigh: Boolean = false, forceComponent: Boolean = false) {
        val soul = MitamaGenerator.generate(
            wave = wave,
            guaranteedHigh = guaranteedHigh,
            forceComponent = forceComponent
        )
        droppedSoulsThisRun++
        onSoulDropped(soul)
    }

    fun addPlantFood(amount: Int = 1): Boolean {
        if (plantFood >= 5) return false
        plantFood = (plantFood + amount).coerceAtMost(5)
        spawnFloatingText(map.cols * 0.5f, map.rows * 0.5f, "+$amount 能量豆!", 0xFF4ADE80, true)
        frameVersion++
        return true
    }

    fun addLawnmower(): Boolean {
        if (lawnmowersLeft >= 2) return false
        lawnmowersLeft++
        spawnFloatingText(map.cols * 0.5f, map.rows * 0.5f, "+1 备用割草机!", 0xFFFF595E, true)
        frameVersion++
        return true
    }

    fun chargeCarrotStormFull(): Boolean {
        stormCharge = 100f
        spawnFloatingText(map.cols * 0.5f, map.rows * 0.5f, "⚡神雷充能 100%!", 0xFFFFE066, true)
        frameVersion++
        return true
    }

    private fun onWaveCleared() {
        val clearGold = BalanceFormulas.waveClearGold(wave)
        addGold(clearGold)

        // Relic: WAVE_INTEREST — 8% interest per stack (capped 120 * stacks)
        val interestStacks = RelicCatalog.totalStacks(relics, RelicId.WAVE_INTEREST)
        if (interestStacks > 0) {
            val rate = (0.08f * interestStacks).coerceAtMost(0.24f)
            val interestGold = (gold * rate).roundToInt().coerceAtMost(120 * interestStacks)
            if (interestGold > 0) {
                addGold(interestGold)
                spawnFloatingText(map.cols * 0.35f, map.rows * 0.28f, "🏦利息 +${interestGold}金", 0xFFFACC15)
            }
        }

        // Relic: FAST_LEVELING — free +1 level to random tower per stack!
        val fastLevelStacks = RelicCatalog.totalStacks(relics, RelicId.FAST_LEVELING)
        if (fastLevelStacks > 0 && towers.isNotEmpty()) {
            repeat(fastLevelStacks) {
                val target = towers.random()
                target.level += 1
                target.pulseAnim = 1f
                rings.add(RingEffect(nextId(), target.gx + 0.5f, target.gy + 0.5f, 1.5f, 0xFF26A65B, 0.45f, 0.45f))
                spawnFloatingText(target.gx + 0.5f, target.gy + 0.05f, "⬆️历练 Lv.${target.level}", 0xFF4ADE80, true)
            }
        }

        towers.forEach { t ->
            val crownInfo = equipSkillInfo(equippedSoulsProvider(t.id), MitamaSet.SPATULA_CROWN)
            if (crownInfo.first > 0f) {
                addGold(if (crownInfo.second) 24 else 16)
            }
            t.guinsooStacks = 0
        }

        val supportGoldTowers = towers.filter { it.type == TowerType.GALE_FAN || it.type == TowerType.LUCKY_CAT }
        if (supportGoldTowers.isNotEmpty()) {
            val supGold = supportGoldTowers.sumOf {
                val rainMult = 1f + it.evolutionStacks(TowerEvolution.GOLD_RAIN) * 0.40f
                ((4 + it.level * 1.0) * rainMult).roundToInt().coerceAtMost(24)
            }
            addGold(supGold)
        }
        towers.filter { it.evolutionStacks(TowerEvolution.GOLD_RAIN) > 0 }.forEach { t ->
            val st = t.evolutionStacks(TowerEvolution.GOLD_RAIN)
            val valSun = (28 + wave * 1.5).roundToInt() * st
            sunOrbs.add(SunOrb(nextId(), t.gx + 0.5f, t.gy + 0.5f, valSun.coerceAtMost(140), 11f, 11f))
        }

        onEssenceEarned(((4 + wave / 5) * difficulty.rewardMult).roundToInt())
        if (wave % 5 == 0) onMagatamaEarned((30 * difficulty.rewardMult).roundToInt())
        onWaveMilestone(wave, kills)
        if (wave % 20 == 0) {
            spawnFloatingText(
                map.cols * 0.5f,
                map.rows * 0.25f,
                "第${wave}波大奖! 光明成装 + 免费5抽!",
                0xFFFFD83B,
                true
            )
        } else {
            spawnFloatingText(
                map.cols * 0.5f,
                map.rows * 0.35f,
                "第${wave}波击退! +${clearGold}金",
                0xFFF5C542,
                true
            )
        }

        val clearedWave = wave
        wave += 1
        nextWaveFormation = determineWaveFormation(wave)

        if (clearedWave % 3 == 0) {
            pendingRelicChoices = RelicCatalog.pickThree(wave = wave, existingRelics = relics)
            status = GameStatus.RELIC_PICK
        } else {
            status = GameStatus.PREPARING
            nextWaveTimer = if (autoNextWave) 3.2f else 0f
        }
        frameVersion++
    }

    private fun spawnFloatingText(x: Float, y: Float, text: String, colorHex: Long, isLarge: Boolean = false) {
        if (floatingTexts.size > 52) floatingTexts.removeAt(0)
        val life = if (isLarge) 1.35f else 0.78f
        floatingTexts.add(FloatingText(nextId(), x, y, text, colorHex, life, life, isLarge))
    }

    private fun updateEffects(dt: Float) {
        if (bossSkillBannerTimer > 0f) {
            bossSkillBannerTimer = (bossSkillBannerTimer - dt).coerceAtLeast(0f)
            if (bossSkillBannerTimer <= 0f) bossSkillBanner = null
        }
        val bIt = beams.iterator()
        while (bIt.hasNext()) {
            val b = bIt.next()
            b.life -= dt
            if (b.life <= 0f) bIt.remove()
        }
        val rIt = rings.iterator()
        while (rIt.hasNext()) {
            val r = rIt.next()
            r.life -= dt
            if (r.life <= 0f) rIt.remove()
        }
        val tIt = floatingTexts.iterator()
        while (tIt.hasNext()) {
            val t = tIt.next()
            t.life -= dt
            t.y -= dt * 0.75f
            if (t.life <= 0f) tIt.remove()
        }
        obstacles.forEach {
            if (it.hitFlash > 0f) it.hitFlash = (it.hitFlash - dt * 5f).coerceAtLeast(0f)
        }
    }

    fun snapshot(): GameSnapshot {
        val nextBossWave = ((wave - 1) / 10 + 1) * 10
        val activeBoss = monsters.firstOrNull { it.bossType != null }
        val activeBossCount = monsters.count { it.bossType != null } + spawnQueue.count { it == MonsterKind.BOSS }
        return GameSnapshot(
            map = map,
            difficulty = difficulty,
            wave = wave,
            status = status,
            gold = gold,
            coreHp = coreHp,
            maxCoreHp = maxCoreHp,
            speedMultiplier = speedMultiplier,
            kills = kills,
            remainingToSpawn = spawnQueue.size,
            autoNextWave = autoNextWave,
            nextWaveTimer = nextWaveTimer,
            towers = towers.toList(),
            monsters = monsters.toList(),
            obstacles = obstacles.toList(),
            projectiles = projectiles.toList(),
            beams = beams.toList(),
            rings = rings.toList(),
            floatingTexts = floatingTexts.toList(),
            groundZones = groundZones.toList(),
            revealedTerrainTiles = revealedTerrainTiles.toMap(),
            relics = relics.toList(),
            pendingRelicChoices = pendingRelicChoices,
            relicRerollsLeft = relicRerollsLeft,
            focusedObstacleId = focusedObstacleId,
            droppedSoulsThisRun = droppedSoulsThisRun,
            monsterHpMultPreview = BalanceFormulas.twentyWaveDoubleMultiplier(wave),
            monsterArmorPreview = BalanceFormulas.monsterBaseArmor(wave, difficulty),
            monsterMagicResistPreview = BalanceFormulas.monsterBaseMagicResist(wave, difficulty),
            waveGoldEarned = waveGoldEarned,
            totalGoldEarned = totalGoldEarned,
            activeBoss = activeBoss,
            activeBossCount = activeBossCount,
            bossSkillBanner = bossSkillBanner,
            bossSkillBannerTimer = bossSkillBannerTimer,
            unlockedAffixCount = MonsterAffix.unlockedForWave(wave).size,
            nextBossWave = nextBossWave,
            nextBossType = BossType.forBossWave(nextBossWave),
            nextWaveFormation = nextWaveFormation,
            plantFood = plantFood,
            lawnmowersLeft = lawnmowersLeft,
            sunOrbs = sunOrbs.toList(),
            lawnmowers = lawnmowers.toList(),
            comboCount = comboCount,
            comboTimer = comboTimer,
            comboMaxTimer = comboMaxTimer,
            stormCharge = stormCharge,
            activeWaveEvent = activeWaveEvent,
            activeSynergies = computeActiveSynergies(),
            zombieEvolutionPoints = zombieEvolutionPoints,
            zombieLastStandBonus = if (difficulty == DifficultyMode.ZOMBIE && maxCoreHp > 0) ((1.0 - coreHp.toDouble() / maxCoreHp.toDouble()).coerceIn(0.0, 1.0) * 0.75).toFloat() else 0f,
            zombieInfectionStudy = zombieInfectionStudy,
            zombieHordeStudy = zombieHordeStudy,
            zombieFortificationStudy = zombieFortificationStudy,
            zombieInfectionMastery = zombieInfectionMastery,
            zombieHordeMastery = zombieHordeMastery,
            zombieFortificationMastery = zombieFortificationMastery,
            frameVersion = frameVersion
        )
    }

    companion object {
        internal fun shieldMonsterMinWave(difficulty: DifficultyMode): Int = when (difficulty) {
            DifficultyMode.STANDARD -> 6
            DifficultyMode.CHALLENGE -> 7
            DifficultyMode.INFERNO -> 12
            DifficultyMode.SIEGE -> 8
            DifficultyMode.ZOMBIE -> 7
        }

        internal fun typedShieldMinWave(difficulty: DifficultyMode): Int = when (difficulty) {
            DifficultyMode.STANDARD -> 6
            DifficultyMode.CHALLENGE -> 7
            DifficultyMode.INFERNO -> 12
            DifficultyMode.SIEGE -> 8
            DifficultyMode.ZOMBIE -> 7
        }

        internal fun trueShieldEliteMinWave(difficulty: DifficultyMode): Int = when (difficulty) {
            DifficultyMode.STANDARD -> 8
            DifficultyMode.CHALLENGE -> 9
            DifficultyMode.INFERNO -> 14
            DifficultyMode.SIEGE -> 10
            DifficultyMode.ZOMBIE -> 9
        }

        internal fun rollWaveBossCount(wave: Int, random: Random = Random.Default): Int {
            val isBossWave = wave % 10 == 0
            if (wave <= 40) return if (isBossWave) 1 else 0

            val wavesPast40 = wave - 40
            var totalBosses = if (isBossWave) 1 else 0

            if (isBossWave) {
                val extraChance = (0.25f + wavesPast40 * 0.01f).coerceAtMost(0.95f)
                val maxBosses = (2 + wavesPast40 / 20).coerceAtMost(6)
                var slotChance = extraChance
                while (totalBosses < maxBosses) {
                    if (random.nextFloat() < slotChance) {
                        totalBosses++
                        slotChance *= 0.68f
                    } else {
                        break
                    }
                }
            } else {
                val firstAmbushChance = (0.08f + wavesPast40 * 0.008f).coerceAtMost(0.58f)
                if (random.nextFloat() < firstAmbushChance) {
                    totalBosses = 1
                    val maxAmbushBosses = (1 + wavesPast40 / 18).coerceAtMost(5)
                    var extraChance = (0.14f + wavesPast40 * 0.009f).coerceAtMost(0.82f)
                    while (totalBosses < maxAmbushBosses) {
                        if (random.nextFloat() < extraChance) {
                            totalBosses++
                            extraChance *= 0.65f
                        } else {
                            break
                        }
                    }
                }
            }
            return totalBosses
        }

        internal fun pickBossTypesForWave(
            wave: Int,
            count: Int,
            random: Random = Random.Default
        ): List<BossType> {
            if (count <= 0) return emptyList()
            val lead = BossType.forBossWave(wave)
            val result = ArrayList<BossType>(count)
            result.add(lead)
            if (count == 1) return result
            val others = BossType.entries.filter { it != lead }.shuffled(random)
            var idx = 0
            while (result.size < count) {
                result.add(others[idx % others.size])
                idx++
            }
            return result
        }
    }
}
