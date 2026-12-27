package com.example.game

import java.util.UUID
import kotlin.math.atan2
import kotlin.math.floor
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sqrt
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
    private fun nextId(): Long = idSeq++

    var map: GameMapDef = initialMap
        private set

    var wave: Int = 1
        private set
    var status: GameStatus = GameStatus.PREPARING
        private set
    var gold: Int = 260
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

    val towers = mutableListOf<TowerInstance>()
    val monsters = mutableListOf<Monster>()
    val obstacles = mutableListOf<MapObstacle>()
    val projectiles = mutableListOf<Projectile>()
    val beams = mutableListOf<BeamEffect>()
    val rings = mutableListOf<RingEffect>()
    val floatingTexts = mutableListOf<FloatingText>()
    val sunOrbs = mutableListOf<SunOrb>()
    val lawnmowers = mutableListOf<LawnmowerSweep>()
    val relics = mutableListOf<RoguelikeRelic>()
    var pendingRelicChoices: List<RoguelikeRelic> = emptyList()

    private var sunSpawnTimer: Float = 5.0f
    private val lawnmowerHitBossIds = HashMap<Long, MutableSet<Long>>()
    private var comboCount: Int = 0
    private var comboTimer: Float = 0f
    private val comboMaxTimer: Float = 3.5f
    private var stormCharge: Float = 30f // Start partly charged so player reaches first burst fast!

    private val spawnQueue = ArrayDeque<MonsterKind>()
    private var spawnTimer = 0f
    private var spawnRouteCursor = 0
    private var frameVersion = 0L

    var equippedSoulsProvider: (String) -> List<MitamaSoul> = { emptyList() }
    var permBuffLevelsProvider: () -> Map<PermBuffId, Int> = { emptyMap() }
    var onSfx: (GameSfx) -> Unit = {}

    init {
        reset(initialMap)
    }

    fun reset(newMap: GameMapDef = map) {
        val perms = permBuffLevelsProvider()
        val bonusStartGold = (perms[PermBuffId.PERM_START_GOLD] ?: 0) * 20
        val bonusCoreHp = (perms[PermBuffId.PERM_CORE_HP] ?: 0) * 2
        map = newMap
        wave = 1
        status = GameStatus.PREPARING
        gold = 135 + bonusStartGold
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
        sunSpawnTimer = 5.0f
        lawnmowerHitBossIds.clear()
        comboCount = 0
        comboTimer = 0f
        stormCharge = 30f
        activeWaveEvent = WaveEvent.NONE
        spawnQueue.clear()
        spawnTimer = 0f
        spawnRouteCursor = 0

        towers.clear()
        monsters.clear()
        projectiles.clear()
        beams.clear()
        rings.clear()
        floatingTexts.clear()
        sunOrbs.clear()
        lawnmowers.clear()
        relics.clear()
        pendingRelicChoices = emptyList()

        obstacles.clear()
        newMap.obstacles.forEach { (gx, gy, kind) ->
            obstacles.add(
                MapObstacle(
                    id = nextId(),
                    gx = gx,
                    gy = gy,
                    kind = kind,
                    maxHp = kind.baseHp,
                    hp = kind.baseHp
                )
            )
        }
        frameVersion++
    }

    fun startNextWave() {
        if (status == GameStatus.GAME_OVER || status == GameStatus.RELIC_PICK) return
        if (spawnQueue.isNotEmpty() || monsters.isNotEmpty()) {
            if (status == GameStatus.RUNNING) return
        }
        waveGoldEarned = 0
        spawnQueue.clear()
        val count = BalanceFormulas.monsterCountForWave(wave)
        val isBossWave = wave % 10 == 0
        for (i in 0 until count) {
            val kind = when {
                isBossWave && i == count - 1 -> MonsterKind.BOSS
                isBossWave && i == count - 2 -> MonsterKind.ELITE
                isBossWave && i % 3 == 1 -> MonsterKind.ARMORED
                isBossWave && wave > 10 && i % 3 == 2 -> MonsterKind.SHIELDED
                wave >= 5 && i % 6 == 5 -> MonsterKind.ELITE
                wave >= 4 && i % 5 == 4 -> MonsterKind.ARMORED
                wave > 10 && i % 4 == 3 -> MonsterKind.SHIELDED
                wave >= 2 && i % 3 == 2 -> MonsterKind.FAST
                wave >= 2 && i % 4 == 1 -> MonsterKind.SWARM
                else -> MonsterKind.NORMAL
            }
            spawnQueue.addLast(kind)
        }
        spawnTimer = 0.1f
        status = GameStatus.RUNNING
        nextWaveTimer = 0f
        val spawns = map.spawnPoints
        if (isBossWave) {
            activeWaveEvent = WaveEvent.NONE
            val boss = BossType.forBossWave(wave)
            onSfx(GameSfx.BOSS_WARN)
            showBossBanner("${boss.displayName} · ${boss.title} 降临!", 3.2f)
            val mainSpawn = spawns.first()
            spawnFloatingText(
                mainSpawn.first + 0.5f,
                mainSpawn.second + 0.1f,
                "第${wave}波 · ${boss.displayName}!",
                boss.accentHex,
                isLarge = true
            )
        } else {
            // Roll fun random Wave Event starting Wave 3 (guaranteed on Wave 3 so players enjoy it quickly!)
            val shouldEvent = wave == 3 || (wave >= 4 && Random.nextFloat() < 0.65f)
            activeWaveEvent = if (shouldEvent) {
                val pool = WaveEvent.entries.filter { it != WaveEvent.NONE }
                pool.random()
            } else {
                WaveEvent.NONE
            }
            onSfx(GameSfx.WAVE_START)
            if (activeWaveEvent != WaveEvent.NONE) {
                showBossBanner("${activeWaveEvent.emoji} ${activeWaveEvent.displayName} · ${activeWaveEvent.shortDesc}", 3.0f)
                when (activeWaveEvent) {
                    WaveEvent.CANDY_RAIN -> {
                        if (plantFood < 5) plantFood++
                        repeat(3) {
                            val sx = 2f + Random.nextFloat() * (map.cols - 4f)
                            val sy = 1.0f + Random.nextFloat() * (map.rows - 2.0f)
                            val sunVal = (40 + wave * 2).coerceAtMost(140)
                            sunOrbs.add(SunOrb(nextId(), sx, sy, sunVal, 11f, 11f))
                        }
                        spawnFloatingText(map.cols * 0.5f, map.rows * 0.35f, "🍬 能量豆+1 & 阳光雨!", 0xFF4ADE80, true)
                    }
                    WaveEvent.TREASURE_GOBLIN -> {
                        spawnMonster(MonsterKind.FAST, pathIndex = 0, hpScale = 2.8, isTreasure = true)
                        spawnFloatingText(spawns.first().first + 0.5f, spawns.first().second + 0.1f, "🎁 闪光宝箱兔现身!", 0xFFEC4899, true)
                    }
                    else -> {
                        val mainSpawn = spawns.first()
                        spawnFloatingText(mainSpawn.first + 0.5f, mainSpawn.second + 0.1f, "${activeWaveEvent.emoji} ${activeWaveEvent.displayName}!", activeWaveEvent.colorHex, true)
                    }
                }
            } else {
                spawns.forEach { sp ->
                    spawnFloatingText(
                        sp.first + 0.5f,
                        sp.second + 0.1f,
                        "第${wave}波",
                        0xFFFFE066,
                        isLarge = false
                    )
                }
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
            totalInvestedGold = type.cost
        )
        towers.add(tower)
        rings.add(RingEffect(nextId(), gx + 0.5f, gy + 0.5f, 1.3f, type.accentHex, 0.35f, 0.35f))
        onSfx(GameSfx.BUILD)
        frameVersion++
        return tower
    }

    fun getUpgradeCost(tower: TowerInstance): Int {
        val baseCost = BalanceFormulas.upgradeCost(tower.type, tower.level)
        val discountStacks = RelicCatalog.totalStacks(relics, RelicId.CHEAP_UPGRADE)
        val mult = (1f - discountStacks * 0.12f).coerceAtLeast(0.52f)
        return (baseCost * mult).roundToInt().coerceAtLeast(15)
    }

    fun upgradeTower(towerId: String): Boolean {
        val tower = towers.firstOrNull { it.id == towerId } ?: return false
        val cost = getUpgradeCost(tower)
        if (gold < cost) return false
        gold -= cost
        tower.level += 1
        tower.totalInvestedGold += cost
        tower.pulseAnim = 1f
        rings.add(RingEffect(nextId(), tower.gx + 0.5f, tower.gy + 0.5f, 1.5f, 0xFFF5C542, 0.42f, 0.42f))
        spawnFloatingText(tower.gx + 0.5f, tower.gy + 0.1f, "Lv.${tower.level}", 0xFFF5C542, true)
        onSfx(GameSfx.UPGRADE)
        if (tower.level == 5 || tower.level == 10) {
            val tag = if (tower.level == 5) "可进阶进化!" else "可二次觉醒!"
            spawnFloatingText(tower.gx + 0.5f, tower.gy - 0.15f, "★ $tag", 0xFFFF7A00, true)
            rings.add(RingEffect(nextId(), tower.gx + 0.5f, tower.gy + 0.5f, 2.0f, 0xFFFF7A00, 0.55f, 0.55f))
        }
        frameVersion++
        return true
    }

    fun evolveTower(towerId: String, evo: TowerEvolution): Boolean {
        val tower = towers.firstOrNull { it.id == towerId } ?: return false
        if (!tower.canEvolveNow()) return false
        if (evo !in TowerEvolution.forTower(tower.type)) return false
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
                        2 -> "攻击塔伤害+42%"
                        1 -> "攻击塔伤害+18%"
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
                        2 -> "全怪易伤+35%"
                        1 -> "全怪易伤+15%"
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
                    nextThreshold = if (supCnt < 2) 2 else 2, tier = tier,
                    desc = when (tier) {
                        2 -> "光环效果+55%"
                        else -> "光环效果+25%"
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
                        3 -> "暴击+32% 金币+50%"
                        2 -> "暴击+22% 金币+30%"
                        1 -> "暴击+12% 金币+15%"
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
        tower.sealTimer = 0f
        tower.slowAuraTimer = 0f
        tower.slowAuraFactor = 0f
        tower.overdriveTimer = 7.0f
        tower.cooldown = 0f
        tower.pulseAnim = 1f

        val cx = tower.gx + 0.5f
        val cy = tower.gy + 0.5f
        rings.add(RingEffect(nextId(), cx, cy, 2.2f, 0xFF4ADE80, 0.55f, 0.55f))
        rings.add(RingEffect(nextId(), cx, cy, 1.4f, 0xFFFFE066, 0.40f, 0.40f))
        when (tower.type) {
            TowerType.GALE_FAN -> {
                val sunVal = (30 + wave).coerceAtMost(55)
                repeat(2) { i ->
                    val sx = (cx + if (i == 0) -0.45f else 0.45f).coerceIn(0.6f, map.cols - 0.6f)
                    val sy = (cy + 0.35f).coerceIn(0.6f, map.rows - 0.6f)
                    sunOrbs.add(SunOrb(nextId(), sx, sy, sunVal, 9.5f, 9.5f))
                }
                addGold(45)
                spawnFloatingText(cx, cy - 0.2f, "能量豆·双阳光+45金!", 0xFF4ADE80, true)
            }
            TowerType.LUCKY_CAT -> {
                addGold(45)
                spawnFloatingText(cx, cy - 0.2f, "能量豆·招财+45金!", 0xFFFFE066, true)
            }
            else -> {
                spawnFloatingText(cx, cy - 0.2f, "能量豆大招 7s!", 0xFF4ADE80, true)
            }
        }
        onSfx(GameSfx.UPGRADE)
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
            RelicId.RADISH_HEAL -> {
                maxCoreHp += 2
                coreHp = (coreHp + 6).coerceAtMost(maxCoreHp)
            }
            RelicId.SOUL_MAGNET -> onEssenceEarned(35)
            RelicId.LUCKY_CHARM -> {
                addGold(65)
                onEssenceEarned(25)
            }
            else -> Unit
        }
        pendingRelicChoices = emptyList()
        status = GameStatus.PREPARING
        nextWaveTimer = if (autoNextWave) 2.5f else 0f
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

        val relicAtk = RelicCatalog.totalStacks(relics, RelicId.GLOBAL_ATK) * 0.18f + permAtk
        val relicSpd = RelicCatalog.totalStacks(relics, RelicId.GLOBAL_SPD) * 0.14f + permSpd
        val relicCrit = RelicCatalog.totalStacks(relics, RelicId.CRIT_BLESSING) * 0.09f + permCrit
        val relicCritDmg = RelicCatalog.totalStacks(relics, RelicId.CRIT_BLESSING) * 0.25f + permCritDmg
        val relicPierce = RelicCatalog.totalStacks(relics, RelicId.ARMOR_CRACK) * 0.08f + permPierce
        val relicReach = RelicCatalog.totalStacks(relics, RelicId.LONG_REACH) * 0.12f + permReach
        val synergies = computeActiveSynergies()
        val atkSynBonus = when (synergies.firstOrNull { it.id == "atk" }?.tier ?: 0) {
            2 -> if (type.category == TowerCategory.ATTACK) 0.42f else 0f
            1 -> if (type.category == TowerCategory.ATTACK) 0.18f else 0f
            else -> 0f
        }
        val supSynAmp = when (synergies.firstOrNull { it.id == "sup" }?.tier ?: 0) {
            2 -> 0.55f
            1 -> 0.25f
            else -> 0f
        }
        val mixTier = synergies.firstOrNull { it.id == "mix" }?.tier ?: 0
        val mixCritBonus = when (mixTier) { 3 -> 0.32f; 2 -> 0.22f; 1 -> 0.12f; else -> 0f }
        val mixGoldBonus = when (mixTier) { 3 -> 0.50f; 2 -> 0.30f; 1 -> 0.15f; else -> 0f }

        // Tower Evolution stat bonuses
        val evoCritCannon = tower.evolutionStacks(TowerEvolution.CRIT_CANNON)
        val evoRapid = tower.evolutionStacks(TowerEvolution.RAPID_OVERCLOCK)
        val evoBlast = tower.evolutionStacks(TowerEvolution.BLAST_EXPAND)
        val evoShatter = tower.evolutionStacks(TowerEvolution.SHATTER_ICE)
        val evoPulse = tower.evolutionStacks(TowerEvolution.PULSE_RING)
        val evoMegaAura = tower.evolutionStacks(TowerEvolution.MEGA_AURA)
        val evoGoldRain = tower.evolutionStacks(TowerEvolution.GOLD_RAIN)
        val evoWarDrum = tower.evolutionStacks(TowerEvolution.WAR_DRUM)

        // Wave Event bonuses
        val eventSpdBonus = if (activeWaveEvent == WaveEvent.HASTE_STORM) 0.40f else 0f
        val eventCritBonus = if (activeWaveEvent == WaveEvent.CRIT_PARTY) 0.30f else 0f
        val eventCritDmgBonus = if (activeWaveEvent == WaveEvent.CRIT_PARTY) 0.40f else 0f

        val relicAuraOverdrive = RelicCatalog.totalStacks(relics, RelicId.AURA_OVERDRIVE) * 0.28f + permAura + supSynAmp + evoMegaAura * 0.45f

        val overdriveAmp = if (tower.overdriveTimer > 0f) 1.8f else 1f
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
        var auraSources = 0

        for (other in towers) {
            if (other.id == tower.id || !other.type.emitsAura) continue
            val otherMitama = MitamaGenerator.computeBonus(equippedSoulsProvider(other.id))
            val otherWarDrum = other.evolutionStacks(TowerEvolution.WAR_DRUM)
            val otherRange = getAuraRangeTiles(other)
            val dist = hypot((tower.gx - other.gx).toFloat(), (tower.gy - other.gy).toFloat())
            if (dist <= otherRange + 0.05f) {
                val amp = (1f + otherMitama.auraAmp + relicAuraOverdrive) * (if (other.overdriveTimer > 0f) 1.8f else 1f)
                sumAtk += BalanceFormulas.auraStatAtLevel(other.type.auraAtkBonus, other.level) * amp
                sumSpd += (BalanceFormulas.auraStatAtLevel(other.type.auraSpdBonus, other.level) + otherWarDrum * 0.25f) * amp
                sumCritRate += BalanceFormulas.auraStatAtLevel(other.type.auraCritRateBonus, other.level) * amp
                sumCritDmg += BalanceFormulas.auraStatAtLevel(other.type.auraCritDmgBonus, other.level) * amp
                sumPierce += BalanceFormulas.auraStatAtLevel(other.type.auraPierceBonus, other.level) * amp
                sumRange += BalanceFormulas.auraStatAtLevel(other.type.auraRangeBonus, other.level) * amp
                auraSources++
            }
        }

        val overdriveDmgMult = if (tower.overdriveTimer > 0f) 1.65 else 1.0
        val overdriveRateMult = if (tower.overdriveTimer > 0f) 2.6f else 1.0f
        val overdrivePierceBonus = if (tower.overdriveTimer > 0f) 0.15f else 0f

        val comboAtkBonus = when {
            comboCount >= 100 -> 0.35f
            comboCount >= 50 -> 0.18f
            else -> 0f
        }
        val comboSpdBonus = when {
            comboCount >= 100 -> 0.55f
            comboCount >= 50 -> 0.38f
            comboCount >= 25 -> 0.24f
            comboCount >= 10 -> 0.12f
            else -> 0f
        }
        val comboCritBonus = when {
            comboCount >= 100 -> 0.22f
            comboCount >= 50 -> 0.18f
            comboCount >= 25 -> 0.10f
            else -> 0f
        }
        val comboGoldBonus = when {
            comboCount >= 100 -> 0.35f
            comboCount >= 25 -> 0.20f
            comboCount >= 10 -> 0.10f
            else -> 0f
        }

        val rawCritRate = 0.05f + relicCrit + sumCritRate + comboCritBonus + mixCritBonus + eventCritBonus + evoCritCannon * 0.22f
        val totalCritRate = rawCritRate.coerceIn(0f, 1f)
        val excessCrit = (rawCritRate - 1f).coerceAtLeast(0f)
        val convInfo = equipSkillInfo(souls, MitamaSet.CRIT_CONVERTER)
        val critConvBonus = if (convInfo.first > 0f) excessCrit * (3.0f * convInfo.first) else 0f
        val totalCritDmg = 1.6f + relicCritDmg + sumCritDmg + eventCritDmgBonus + evoCritCannon * 0.65f

        // Pure skill-based equipment: zero flat/percent stat bloat from items!
        val baseDmg = BalanceFormulas.towerDamageAtLevel(type.baseDamage, tower.level)
        val totalDmg = baseDmg * (1f + relicAtk + sumAtk + comboAtkBonus + atkSynBonus + evoShatter * 0.45f + evoBlast * 0.36f + critConvBonus) * overdriveDmgMult

        val baseRate = BalanceFormulas.towerRateAtLevel(type.attackRate, tower.level)
        val debuffMult = if (tower.slowAuraTimer > 0f) (1f - tower.slowAuraFactor).coerceAtLeast(0.35f) else 1f
        val totalRate = baseRate * (1f + relicSpd + sumSpd + comboSpdBonus + eventSpdBonus + evoPulse * 0.38f + evoRapid * 0.35f) * debuffMult * overdriveRateMult

        val totalRange = if (type.emitsAura) {
            getAuraRangeTiles(tower)
        } else {
            type.rangeTiles * (1f + relicReach + sumRange + evoShatter * 0.20f + evoRapid * 0.15f)
        }

        val trueSpark = RelicCatalog.totalStacks(relics, RelicId.TRUE_SPARK) * 0.05f
        val totalPierce = (type.basePierce + relicPierce + sumPierce + trueSpark + overdrivePierceBonus)
            .coerceIn(0f, 0.92f)

        val goldBonus = RelicCatalog.totalStacks(relics, RelicId.EXTRA_BOUNTY) * 0.18f + permGold + comboGoldBonus + mixGoldBonus + evoGoldRain * 0.30f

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
            overcappedCrit = excessCrit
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
        val power = 1f + (count - 1) * 0.65f + (if (anyRadiant) 0.50f else 0f)
        return power to anyRadiant
    }

    fun getAuraRangeTiles(aura: TowerInstance): Float {
        if (!aura.type.emitsAura) return aura.type.rangeTiles
        val perms = permBuffLevelsProvider()
        val permReach = (perms[PermBuffId.PERM_RANGE] ?: 0) * 0.03f
        val relicReach = RelicCatalog.totalStacks(relics, RelicId.LONG_REACH) * 0.12f
        val megaAura = aura.evolutionStacks(TowerEvolution.MEGA_AURA)
        return aura.type.rangeTiles * (1f + relicReach + permReach + megaAura * 0.35f)
    }

    fun getBuildPreviewRange(type: TowerType): Float {
        val perms = permBuffLevelsProvider()
        val permReach = (perms[PermBuffId.PERM_RANGE] ?: 0) * 0.03f
        val relicReach = RelicCatalog.totalStacks(relics, RelicId.LONG_REACH) * 0.12f
        return type.rangeTiles * (1f + relicReach + permReach)
    }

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
        val dt = (rawDt.coerceIn(0f, 0.05f)) * speedMultiplier

        updateEffects(rawDt.coerceIn(0f, 0.05f))
        towers.forEach {
            if (it.pulseAnim > 0f) it.pulseAnim = (it.pulseAnim - rawDt * 2.5f).coerceAtLeast(0f)
            if (it.overdriveTimer > 0f) it.overdriveTimer = (it.overdriveTimer - dt).coerceAtLeast(0f)
        }

        if (status == GameStatus.PREPARING) {
            if (autoNextWave && nextWaveTimer > 0f) {
                nextWaveTimer -= rawDt
                if (nextWaveTimer <= 0f) startNextWave()
            }
            updateTowers(dt, allowMonsters = false)
            updateProjectiles(dt)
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
                            hypot((other.gx - t.gx).toFloat(), (other.gy - t.gy).toFloat()) <= t.type.rangeTiles + 0.6f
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

        // PvZ Falling Sun & Sunflower bonus sun (extra fast during GOLD_RUSH!)
        sunSpawnTimer -= dt
        if (sunSpawnTimer <= 0f) {
            val sunflowers = towers.filter { it.type == TowerType.GALE_FAN }
            val goldRushScale = if (activeWaveEvent == WaveEvent.GOLD_RUSH) 0.58f else 1f
            sunSpawnTimer = (10.0f - sunflowers.size * 1.9f).coerceAtLeast(4.2f) * goldRushScale
            if (sunOrbs.size < if (activeWaveEvent == WaveEvent.GOLD_RUSH) 6 else 3) {
                val sunVal = (18 + wave * 0.8f).toInt().coerceAtMost(36)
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
                val autoGold = (orb.goldValue * 0.5f).roundToInt().coerceAtLeast(10)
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
                spawnMonster(kind, pathIndex = routeIdx)
                val baseInterval = when {
                    kind == MonsterKind.SWARM -> 0.24f
                    wave % 10 == 0 -> 0.56f
                    else -> 0.42f
                }
                // Slightly snappier cadence when spawning from multiple gates simultaneously
                val multiScale = when (map.paths.size) {
                    1 -> 1.0f
                    2 -> 0.86f
                    3 -> 0.78f
                    else -> 0.72f
                }
                spawnTimer = baseInterval * multiScale
            }
        }

        updateMonsters(dt)
        updateLawnmowers(dt)
        updateTowers(dt, allowMonsters = true)
        updateProjectiles(dt)

        if (spawnQueue.isEmpty() && monsters.isEmpty() && status == GameStatus.RUNNING) {
            onWaveCleared()
        }

        frameVersion++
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
                            val dmg = m.maxHp * 0.35
                            m.hp -= dmg
                            m.stunTimer = maxOf(m.stunTimer, 2.5f)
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
        isTreasure: Boolean = false
    ) {
        val bossType = if (kind == MonsterKind.BOSS) BossType.forBossWave(wave) else null
        val affixes = if (isSummoned || isTreasure) emptyList() else MonsterAffix.rollForMonster(wave, kind)

        var hpMult = (bossType?.hpMult ?: kind.hpMult) * hpScale
        var armorMult = bossType?.armorMult ?: kind.armorMult
        val magicResistMult = bossType?.magicResistMult ?: kind.magicResistMult
        var speedMult = bossType?.speedMult ?: kind.speedMult
        var goldMult = kind.goldMult

        var physRatio = when {
            bossType != null -> 0.14
            wave > 10 && kind == MonsterKind.ARMORED -> 0.28
            wave > 10 && kind == MonsterKind.ELITE -> 0.18
            else -> 0.0
        }
        var magicRatio = when {
            bossType != null -> 0.14
            wave > 10 && kind == MonsterKind.SHIELDED -> 0.32
            wave > 10 && kind == MonsterKind.ELITE -> 0.18
            else -> 0.0
        }
        var trueRatio = when {
            bossType != null -> 0.10
            wave > 10 && kind == MonsterKind.ELITE -> 0.12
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

        val baseHp = BalanceFormulas.monsterBaseHp(wave) * hpMult
        val baseArmor = BalanceFormulas.monsterBaseArmor(wave) * armorMult
        val baseMagicResist = BalanceFormulas.monsterBaseMagicResist(wave) * magicResistMult
        val waveSpeedBonus = (1f + (wave - 1) * 0.006f).coerceAtMost(1.55f)
        val speed = 1.14f * speedMult * waveSpeedBonus
        val goldBonus = RelicCatalog.totalStacks(relics, RelicId.EXTRA_BOUNTY) * 0.18f
        val reward = if (isSummoned) {
            (BalanceFormulas.goldPerKill(wave, kind, goldBonus) * 0.45).roundToInt().coerceAtLeast(1)
        } else {
            (BalanceFormulas.goldPerKill(wave, kind, goldBonus) * (goldMult / kind.goldMult)).roundToInt().coerceAtLeast(2)
        }
        val physShield = baseHp * physRatio
        val magicShield = baseHp * magicRatio
        val trueShield = baseHp * trueRatio
        val hitShield = if (wave > 10 && kind == MonsterKind.SHIELDED) (6 + wave / 7).coerceAtMost(14) else 0
        val bossLaps = if (bossType != null) 2 else 0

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
                skillCooldown = bossType?.skillCooldown?.times(0.35f) ?: 0f,
                skillMaxCooldown = bossType?.skillCooldown ?: 0f,
                isSummoned = isSummoned,
                pathIndex = safeIdx,
                tileAttackCooldown = if (bossType != null) 1.5f else 0f,
                lapsRemaining = bossLaps,
                isTreasure = isTreasure
            )
        )
    }

    private fun absorbByShield(monster: Monster, rawDmg: Double, type: DamageType): Pair<Double, Boolean> {
        var remaining = rawDmg
        var hitShield = false
        when (type) {
            DamageType.PHYSICAL -> if (monster.physShield > 0.0) {
                val absorbed = remaining.coerceAtMost(monster.physShield)
                monster.physShield -= absorbed
                remaining -= absorbed
                hitShield = absorbed > 0.0
            }
            DamageType.MAGIC -> if (monster.magicShield > 0.0) {
                val absorbed = remaining.coerceAtMost(monster.magicShield)
                monster.magicShield -= absorbed
                remaining -= absorbed
                hitShield = absorbed > 0.0
            }
            DamageType.TRUE -> if (monster.trueShield > 0.0) {
                val absorbed = remaining.coerceAtMost(monster.trueShield)
                monster.trueShield -= absorbed
                remaining -= absorbed
                hitShield = absorbed > 0.0
            }
        }
        return remaining to hitShield
    }

    private fun updateMonsters(dt: Float) {
        // Pre-compute Warlord aura boost flag for all monsters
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
            if (m.hitFlash > 0f) m.hitFlash = (m.hitFlash - dt * 6f).coerceAtLeast(0f)
            if (m.frenzyTimer > 0f) m.frenzyTimer = (m.frenzyTimer - dt).coerceAtLeast(0f)
            if (m.damageReductionTimer > 0f) m.damageReductionTimer = (m.damageReductionTimer - dt).coerceAtLeast(0f)
            if (m.grievousWoundsTimer > 0f) m.grievousWoundsTimer = (m.grievousWoundsTimer - dt).coerceAtLeast(0f)
            if (m.vulnTimer > 0f) {
                m.vulnTimer = (m.vulnTimer - dt).coerceAtLeast(0f)
                if (m.vulnTimer <= 0f) m.vulnRatio = 0f
            }

            // REGEN affix (capped softer on Bosses, and reduced 75% under Morello 重伤)
            if (MonsterAffix.REGEN in m.affixes && m.hp < m.maxHp) {
                val regenRate = if (m.bossType != null) 0.005 else 0.018
                val healMult = if (m.grievousWoundsTimer > 0f) 0.25 else 1.0
                m.hp = (m.hp + m.maxHp * regenRate * healMult * dt).coerceAtMost(m.maxHp)
            }

            // DoTs: Burn = TRUE damage (max 3 stacks), Poison = shared debuff across towers (0.6%/stack DoT, 3% burst when hitting 5 stacks)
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
                    var rawPoison = m.hp * 0.006 * m.poisonStacks
                    val poisonCrit = Random.nextFloat() < m.poisonCritRate
                    if (poisonCrit) {
                        val critMult = if (MonsterAffix.CRIT_GUARD in m.affixes) m.poisonCritDmg * 0.70 else m.poisonCritDmg.toDouble()
                        rawPoison *= critMult
                    }
                    val mitigated = BalanceFormulas.applyMagicResist(rawPoison, m.baseMagicResist, 0f)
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

            // Boss exclusive active skill & tile-blocking attack ticks!
            val boss = m.bossType
            if (boss != null) {
                m.skillCooldown -= dt
                if (m.skillCooldown <= 0f) {
                    triggerBossSkill(m, boss)
                    m.skillCooldown = boss.skillCooldown
                }
                m.tileAttackCooldown -= dt
                if (m.tileAttackCooldown <= 0f) {
                    triggerBossTileBlockAttack(m, boss)
                    m.tileAttackCooldown = (3.6f - wave * 0.015f).coerceAtLeast(2.4f)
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

            // Speed modifiers from affixes & boss frenzy
            val hpRatio = (m.hp / m.maxHp).toFloat()
            var speedBonus = 1f
            if (m.frenzyTimer > 0f) {
                speedBonus += when (boss) {
                    BossType.TENGU -> 1.10f
                    BossType.SHUTEN -> 0.60f
                    else -> 0.45f
                }
            }
            if (MonsterAffix.SPRINT_BURST in m.affixes && hpRatio < 0.40f) speedBonus += 0.45f
            if (MonsterAffix.BLOOD_FRENZY in m.affixes) {
                val lostSteps = floor((1f - hpRatio) / 0.2f).coerceAtLeast(0f)
                speedBonus += lostSteps * 0.08f
            }
            if (m.warlordBoosted) speedBonus += 0.18f

            val mPath = map.paths[m.pathIndex.coerceIn(0, map.paths.lastIndex)]
            val maxProg = (mPath.size - 1).toFloat()
            val curTile = mPath[m.progress.toInt().coerceIn(0, mPath.lastIndex)]
            val conveyorMult = map.conveyorTiles[curTile]?.speedMult ?: 1f
            val slowEventMult = if (activeWaveEvent == WaveEvent.SLOW_MO) 0.70f else 1f
            val effSpeed = m.speedTilesPerSec * speedBonus * conveyorMult * slowEventMult * (1f - m.slowAmount.coerceIn(0f, 0.72f))
            m.progress += effSpeed * dt
            if (m.progress >= maxProg) {
                val end = mPath.last()
                // Boss patrols 3 full laps around the map before attacking the Carrot Core!
                if (m.bossType != null && m.lapsRemaining > 0) {
                    m.lapsRemaining -= 1
                    val lapNow = 3 - m.lapsRemaining
                    m.progress = 0f
                    val startPt = mPath.first()
                    m.x = startPt.first + 0.5f
                    m.y = startPt.second + 0.5f
                    rings.add(RingEffect(nextId(), end.first + 0.5f, end.second + 0.5f, 2.2f, m.bossType.accentHex, 0.55f, 0.55f))
                    rings.add(RingEffect(nextId(), m.x, m.y, 2.0f, m.bossType.accentHex, 0.55f, 0.55f))
                    showBossBanner("${m.bossType.displayName} 绕场第 $lapNow/3 圈！", 2.4f)
                    spawnFloatingText(m.x, m.y - 0.3f, "第${lapNow}/3圈!", m.bossType.accentHex, true)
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
                    if (m.bossType != null) {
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
                val dmg = (m.bossType?.coreDamage ?: m.kind.coreDamage) + extraSoul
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

    private fun triggerBossSkill(m: Monster, boss: BossType) {
        showBossBanner("${boss.displayName}【${boss.skillName}】", 2.4f)
        spawnFloatingText(m.x, m.y - 0.65f, "★${boss.skillName}★", boss.accentHex, isLarge = true)
        rings.add(RingEffect(nextId(), m.x, m.y, 4.2f, boss.ringHex, 0.85f, 0.85f))
        rings.add(RingEffect(nextId(), m.x, m.y, 2.4f, boss.accentHex, 0.55f, 0.55f))
        onSfx(GameSfx.BOSS_WARN)

        when (boss) {
            BossType.OROCHI -> {
                // 毒雾喷吐: slow ALL towers within 4.2 tiles by 35% for 3.0s & heal 4% HP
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
                // 羽刃旋风: cleanse CC, dash +110% speed for 2.5s, boost nearby allies & summon 4 fast rabbits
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
                // 震地重拳: seal 2 nearest towers for 2.2s + gain 10% physical shield
                val gainShield = m.maxHp * 0.10
                m.physShield += gainShield
                m.maxPhysShield = maxOf(m.maxPhysShield, m.physShield)
                val victims = towers
                    .sortedBy { hypot(it.gx + 0.5f - m.x, it.gy + 0.5f - m.y) }
                    .take(2)
                victims.forEach { t ->
                    t.sealTimer = maxOf(t.sealTimer, 2.2f)
                    beams.add(BeamEffect(nextId(), listOf(m.x to m.y, t.gx + 0.5f to t.gy + 0.5f), boss.accentHex, 0.65f, 0.65f, 5.2f))
                    rings.add(RingEffect(nextId(), t.gx + 0.5f, t.gy + 0.5f, 1.4f, boss.accentHex, 0.45f, 0.45f))
                    spawnFloatingText(t.gx + 0.5f, t.gy + 0.05f, "震地封印!", 0xFFFF6B35, isLarge = true)
                }
            }

            BossType.YUKI_ONNA -> {
                // 暴风雪域: gain 12% magic shield + 8% true shield, freeze 2 nearest towers for 2.0s & slow surrounding towers
                val gainMagic = m.maxHp * 0.12
                val gainTrue = m.maxHp * 0.08
                m.magicShield += gainMagic
                m.maxMagicShield = maxOf(m.maxMagicShield, m.magicShield)
                m.trueShield += gainTrue
                m.maxTrueShield = maxOf(m.maxTrueShield, m.trueShield)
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
                // 怒火冲锋: heal 5% HP, +6% armor (capped at 1.8x base), +60% frenzy 3.0s, seal nearest high-level tower 1.8s
                val healMult = if (m.grievousWoundsTimer > 0f) 0.25 else 1.0
                val healAmt = m.maxHp * 0.05 * healMult
                m.hp = (m.hp + healAmt).coerceAtMost(m.maxHp)
                val armorCap = BalanceFormulas.monsterBaseArmor(m.wave) * boss.armorMult * 1.8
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
                // 幻影狐王: cleanse all DoTs/CC, blink forward 2.5 tiles with beam trail, summon 3 shielded bubbles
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
                // 惊涛骇浪: ALL monsters gain +45% speed & modest shield, Boss heals 4% + 35% dmg reduction 2.5s
                m.damageReductionTimer = 2.5f
                m.hp = (m.hp + m.maxHp * 0.04).coerceAtMost(m.maxHp)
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
    }

    private fun triggerBossTileBlockAttack(m: Monster, boss: BossType) {
        val maxBossBlocks = 8
        val currentBossBlocks = obstacles.count { it.kind == ObstacleKind.BOSS_BLOCK }
        if (currentBossBlocks >= maxBossBlocks) return

        val wanted = (if (wave >= 30) 3 else 2).coerceAtMost(maxBossBlocks - currentBossBlocks)
        val targets = mutableListOf<Pair<Int, Int>>()

        // Optionally encase 1 tower tile if at least 2 unblocked towers remain (no soft-lock!)
        val unblockedTowers = towers.filter { t -> obstacles.none { it.gx == t.gx && it.gy == t.gy } }
        if (unblockedTowers.size >= 2 && Random.nextFloat() < 0.48f) {
            val victimTower = unblockedTowers
                .filter { hypot(it.gx + 0.5f - m.x, it.gy + 0.5f - m.y) <= 5.5f }
                .minByOrNull { hypot(it.gx + 0.5f - m.x, it.gy + 0.5f - m.y) }
            if (victimTower != null) {
                targets.add(victimTower.gx to victimTower.gy)
            }
        }

        // Fill remaining slots with empty buildable tiles near Boss/path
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
        val blockHp = (BalanceFormulas.monsterBaseHp(wave) * 1.45).coerceAtLeast(320.0)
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

    /** Tap an obstacle: Boss blocks take direct tap damage + lock tower focus; normal obstacles toggle focus. */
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
        val splashAmp = 1f + RelicCatalog.totalStacks(relics, RelicId.SPLASH_AMP) * 0.18f
        val extraChain = RelicCatalog.totalStacks(relics, RelicId.CHAIN_PLUS)

        for (tower in towers) {
            if (tower.sealTimer > 0f) continue
            if (obstacles.any { it.gx == tower.gx && it.gy == tower.gy }) continue
            val stats = computeTowerStats(tower)
            if (stats.attackRate <= 0f || stats.damage <= 0.0) continue

            val towerSouls = equippedSoulsProvider(tower.id)
            val tx = tower.gx + 0.5f
            val ty = tower.gy + 0.5f

            // 日炎圣焰盾 (Sunfire): periodic AoE TRUE burn ring + ally cooldown haste!
            val sunfireInfo = equipSkillInfo(towerSouls, MitamaSet.SUNFIRE_AURA)
            if (sunfireInfo.first > 0f && allowMonsters) {
                tower.sunfireTimer -= dt
                if (tower.sunfireTimer <= 0f) {
                    tower.sunfireTimer = if (sunfireInfo.second) 1.5f else 2.2f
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

            val monsterTarget = if (allowMonsters) pickMonsterTarget(tower, stats.rangeTiles) else null
            val focusedTarget = if (focusedObstacleId != null) {
                obstacles.firstOrNull {
                    it.id == focusedObstacleId &&
                        hypot(it.gx + 0.5f - tx, it.gy + 0.5f - ty) <= stats.rangeTiles
                }
            } else null

            // Auto-clear Boss blocks first, then gold mines/chests whenever no monsters are in range!
            val autoObstacleTarget = if (focusedTarget == null && monsterTarget == null) {
                obstacles
                    .filter { hypot(it.gx + 0.5f - tx, it.gy + 0.5f - ty) <= stats.rangeTiles }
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

            // Skill: 魔力水滴 (COMP_TEAR): 25% chance to halve cooldown
            if (MitamaSet.COMP_TEAR in stats.activeTwoSets && Random.nextFloat() < 0.25f) {
                tower.cooldown *= 0.5f
            }

            // Skill: 蓝霸符瞬星 (BLUE_BUFF): every 2 attacks refunds 65%/80% CD & fires 2/3 arcane stars!
            val blueInfo = equipSkillInfo(towerSouls, MitamaSet.BLUE_BUFF)
            if (blueInfo.first > 0f && tower.attackCount % 2 == 0) {
                tower.cooldown *= if (blueInfo.second) 0.20f else 0.35f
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

            // Skill: 青龙疾风矛 (SHOJIN): 40%/60% chance to unleash sweeping sword wave & cut CD
            val shojinInfo = equipSkillInfo(towerSouls, MitamaSet.SHOJIN)
            if (shojinInfo.first > 0f && targetMonster != null &&
                Random.nextFloat() < (if (shojinInfo.second) 0.60f else 0.40f)
            ) {
                tower.cooldown *= 0.72f
                val waveDmg = stats.damage * 0.95 * shojinInfo.first
                rings.add(RingEffect(nextId(), targetMonster.x, targetMonster.y, 1.45f, 0xFF29B6F6, 0.26f, 0.26f))
                beams.add(BeamEffect(nextId(), listOf(tx to ty, targetMonster.x to targetMonster.y), 0xFF38BDF8, 0.22f, 0.22f, 3.6f))
                monsters.filter { it.hp > 0.0 && hypot(it.x - targetMonster.x, it.y - targetMonster.y) <= 1.55f }
                    .take(4)
                    .forEach { m -> applySecondaryDamage(m, waveDmg, DamageType.TRUE, stats.pierce, tower) }
            }

            // Fire primary attack!
            fireTower(tower, stats, targetMonster, targetObstacle, splashAmp, extraChain)

            // Skill: 飓风分裂箭 (HURRICANE): split homing wind arrows to 2 (Radiant 3) other monsters!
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

            // Skill: 速射弓弦 (COMP_BOW): 28% chance to fire 1 extra 65% arrow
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

    private fun pickMonsterTarget(tower: TowerInstance, range: Float): Monster? {
        val tx = tower.gx + 0.5f
        val ty = tower.gy + 0.5f
        val inRange = monsters.filter { it.hp > 0.0 && hypot(it.x - tx, it.y - ty) <= range }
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
        splashAmp: Float,
        extraChain: Int
    ) {
        val tx = tower.gx + 0.5f
        val ty = tower.gy + 0.5f
        val isCrit = Random.nextFloat() < stats.critRate
        var dmg = stats.damage * (if (isCrit) stats.critDmg.toDouble() else 1.0)
        if (tower.type.isLaser) {
            if (targetMonster != null && tower.lastTargetId == targetMonster.id) {
                tower.laserRamp = (tower.laserRamp + 0.16f).coerceAtMost(2.0f)
            } else {
                tower.laserRamp = 0f
                tower.lastTargetId = targetMonster?.id
            }
            dmg *= (1f + tower.laserRamp)
        }

        val fireSfx = when {
            tower.type.isLaser || tower.type.chainCount > 0 -> GameSfx.SHOOT_ZAP
            tower.type.splashRadiusTiles >= 1.4f || tower.type == TowerType.METEOR_MORTAR -> GameSfx.SHOOT_BOOM
            else -> GameSfx.SHOOT_POP
        }
        onSfx(fireSfx)

        val evoBlast = tower.evolutionStacks(TowerEvolution.BLAST_EXPAND)
        val clusterStacks = tower.evolutionStacks(TowerEvolution.CLUSTER_CORE)

        when {
            tower.type.isPulse -> {
                val r = if (tower.type.emitsAura) stats.rangeTiles else stats.rangeTiles * splashAmp * (1f + evoBlast * 0.38f)
                rings.add(RingEffect(nextId(), tx, ty, r, tower.type.accentHex, 0.34f, 0.34f))
                val targets = monsters.filter { it.hp > 0.0 && hypot(it.x - tx, it.y - ty) <= r }
                val clusterMult = if (clusterStacks > 0) 1.0 + (targets.size - 1).coerceIn(0, 6) * 0.12 * clusterStacks else 1.0
                targets.forEachIndexed { idx, m ->
                    applyHitToMonster(tower, stats, m, dmg * splashAmp * clusterMult, isCrit, stats.pierce, triggerEquipSkill = idx == 0)
                }
                if (targets.isEmpty() && targetObstacle != null) {
                    val obsTargets = obstacles
                        .filter { hypot(it.gx + 0.5f - tx, it.gy + 0.5f - ty) <= r }
                        .ifEmpty { listOf(targetObstacle) }
                    obsTargets.toList().forEach { obs ->
                        applyHitToObstacle(obs, dmg, tower)
                    }
                }
                if (tower.type.goldPerHit > 0 && (targets.isNotEmpty() || targetObstacle != null)) {
                    addGold(tower.type.goldPerHit)
                }
            }

            tower.type.chainCount > 0 && targetMonster != null -> {
                val jumps = tower.type.chainCount + extraChain + evoBlast * 2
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
                val clusterMult = if (clusterStacks > 0) 1.0 + (chainedTargets.size - 1).coerceIn(0, 6) * 0.12 * clusterStacks else 1.0
                val multiChainBonus = if (tower.type == TowerType.LIGHTNING_PILLAR && chainedTargets.size >= 3) 1.12 else 1.0
                val decay = if (tower.type == TowerType.LIGHTNING_PILLAR) 0.93 else 0.87
                var bounceDmg = dmg * clusterMult * multiChainBonus
                chainedTargets.forEachIndexed { jumpIdx, m ->
                    applyHitToMonster(tower, stats, m, bounceDmg, isCrit, stats.pierce, triggerEquipSkill = jumpIdx == 0)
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
                beams.add(BeamEffect(nextId(), listOf(tx to ty, targetMonster.x to targetMonster.y), tower.type.accentHex, 0.14f, 0.14f, 4.2f))
                applyHitToMonster(tower, stats, targetMonster, dmg, isCrit, stats.pierce, triggerEquipSkill = true)
            }

            tower.type.isLaser && targetObstacle != null -> {
                beams.add(BeamEffect(nextId(), listOf(tx to ty, targetObstacle.gx + 0.5f to targetObstacle.gy + 0.5f), tower.type.accentHex, 0.14f, 0.14f, 4.0f))
                applyHitToObstacle(targetObstacle, dmg, tower)
            }

            tower.type.multiTargets > 1 && targetMonster != null -> {
                val targets = monsters
                    .filter { it.hp > 0.0 && hypot(it.x - tx, it.y - ty) <= stats.rangeTiles }
                    .sortedByDescending { it.progress }
                    .take(tower.type.multiTargets)
                targets.forEachIndexed { idx, m ->
                    projectiles.add(
                        Projectile(
                            id = nextId(), towerId = tower.id, type = tower.type,
                            x = tx, y = ty, startX = tx, startY = ty,
                            targetMonsterId = m.id, targetObstacleId = null,
                            targetX = m.x, targetY = m.y, speedTilesPerSec = 9.5f,
                            damage = dmg, isCrit = isCrit, pierce = stats.pierce,
                            effectHit = stats.effectHit, goldPerHit = tower.type.goldPerHit,
                            triggerEquipSkill = idx == 0
                        )
                    )
                }
            }

            else -> {
                val projSpeed = when (tower.type) {
                    TowerType.METEOR_MORTAR -> 11.5f
                    TowerType.KUNAI, TowerType.ARMOR_BREAKER -> 14f
                    else -> 10.5f
                }
                projectiles.add(
                    Projectile(
                        id = nextId(), towerId = tower.id, type = tower.type,
                        x = tx, y = ty, startX = tx, startY = ty,
                        targetMonsterId = targetMonster?.id, targetObstacleId = targetObstacle?.id,
                        targetX = targetMonster?.x ?: (targetObstacle!!.gx + 0.5f),
                        targetY = targetMonster?.y ?: (targetObstacle!!.gy + 0.5f),
                        speedTilesPerSec = projSpeed, damage = dmg, isCrit = isCrit,
                        pierce = stats.pierce, effectHit = stats.effectHit, goldPerHit = tower.type.goldPerHit,
                        triggerEquipSkill = true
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
                        speedTilesPerSec = 11.5f, damage = dmg * 0.60, isCrit = isCrit,
                        pierce = stats.pierce, effectHit = stats.effectHit, goldPerHit = tower.type.goldPerHit,
                        triggerEquipSkill = false
                    )
                )
            }
        }
    }

    private fun updateProjectiles(dt: Float) {
        val splashAmp = 1f + RelicCatalog.totalStacks(relics, RelicId.SPLASH_AMP) * 0.18f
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
            val dist = sqrt(dx * dx + dy * dy)
            val step = p.speedTilesPerSec * dt

            if (dist <= step + 0.15f) {
                val tower = towers.firstOrNull { it.id == p.towerId }
                val stats = tower?.let { computeTowerStats(it) }
                if (p.type.splashRadiusTiles > 0f && stats != null && tower != null) {
                    val evoBlast = tower.evolutionStacks(TowerEvolution.BLAST_EXPAND)
                    val clusterStacks = tower.evolutionStacks(TowerEvolution.CLUSTER_CORE)
                    val r = p.type.splashRadiusTiles * splashAmp * (1f + evoBlast * 0.38f)
                    rings.add(RingEffect(nextId(), p.targetX, p.targetY, r, p.type.accentHex, 0.28f, 0.28f))
                    val hitList = monsters.filter { it.hp > 0.0 && hypot(it.x - p.targetX, it.y - p.targetY) <= r }
                    val clusterMult = if (clusterStacks > 0) 1.0 + (hitList.size - 1).coerceIn(0, 6) * 0.12 * clusterStacks else 1.0
                    hitList.forEachIndexed { idx, m ->
                        applyHitToMonster(tower, stats, m, p.damage * splashAmp * clusterMult, p.isCrit, p.pierce, triggerEquipSkill = p.triggerEquipSkill && idx == 0)
                    }
                    if (targetO != null) applyHitToObstacle(targetO, p.damage, tower)
                } else {
                    if (targetM != null && tower != null && stats != null) {
                        applyHitToMonster(tower, stats, targetM, p.damage, p.isCrit, p.pierce, triggerEquipSkill = p.triggerEquipSkill)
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
            target.hitShield -= 1
            target.hitFlash = 0.8f
            if (target.hitShield == 0) {
                rings.add(RingEffect(nextId(), target.x, target.y, 1.3f, 0xFFC084FC, 0.38f, 0.38f))
                spawnFloatingText(target.x, target.y - 0.25f, "次数盾破!", 0xFFE9D5FF, true)
            }
            return
        }
        val mitigated = when (type) {
            DamageType.TRUE -> safeRaw
            DamageType.MAGIC -> BalanceFormulas.applyMagicResist(safeRaw, target.baseMagicResist, pierce)
            DamageType.PHYSICAL -> BalanceFormulas.applyArmor(safeRaw, target.baseArmor, target.armorShred, pierce, false)
        }
        val (afterShield, _) = absorbByShield(target, mitigated, type)
        if (afterShield.isFinite() && afterShield > 0.0) {
            target.hp -= afterShield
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
        triggerEquipSkill: Boolean = true
    ) {
        if (!monster.hp.isFinite() || monster.hp <= 0.0) {
            monster.hp = 0.0
            if (monsters.remove(monster)) handleMonsterDeath(monster, tower)
            return
        }

        // Hit-count shield (次数盾): blocks 1 full attack per charge regardless of damage!
        if (monster.hitShield > 0) {
            monster.hitShield -= 1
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

        // PHASE_DODGE affix: 14% chance to dodge non-homing projectiles
        if (!tower.type.isHoming && !tower.type.isTrueDamage && MonsterAffix.PHASE_DODGE in monster.affixes && Random.nextFloat() < 0.14f) {
            spawnFloatingText(monster.x, monster.y - 0.2f, "闪避", 0xFFB8C0FF)
            return
        }

        val hpRatio = (monster.hp / monster.maxHp).toFloat()
        var dmg = rawDamage

        // TALISMAN (星星塔): +35% bonus damage vs fast or <55% HP enemies!
        if (tower.type == TowerType.TALISMAN && (hpRatio < 0.55f || monster.kind == MonsterKind.FAST)) {
            dmg *= 1.35
        }

        // CRIT_GUARD affix reduces crit bonus
        if (isCrit && MonsterAffix.CRIT_GUARD in monster.affixes) {
            dmg *= 0.70
        }

        val bossStacks = RelicCatalog.totalStacks(relics, RelicId.BOSS_SLAYER)
        val critCannonBossStacks = tower.evolutionStacks(TowerEvolution.CRIT_CANNON)
        if ((bossStacks > 0 || critCannonBossStacks > 0) && (monster.kind == MonsterKind.BOSS || monster.kind == MonsterKind.ELITE)) {
            dmg *= (1.0 + bossStacks * 0.32 + critCannonBossStacks * 0.32)
        }

        // BLOOD_FRENZY affix increases armor as HP falls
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
                pierce = pierce
            )
            DamageType.PHYSICAL -> BalanceFormulas.applyArmor(
                rawDamage = dmg,
                armor = monster.baseArmor * bloodArmorMult,
                armorShred = monster.armorShred * shredMult,
                pierce = pierce,
                isTrueDamage = false
            )
        }

        // GOLDEN_CARAPACE affix: first 2.2s -40% dmg
        if (MonsterAffix.GOLDEN_CARAPACE in monster.affixes && monster.spawnAge < 2.2f) {
            finalDmg *= 0.60
        }
        // Arakawa boss dmg reduction aura (35%)
        if (monster.damageReductionTimer > 0f) {
            finalDmg *= 0.65
        }

        // 控制链 synergy vulnerability bonus + VULN_CURSE debuff!
        val ctrlTier = computeActiveSynergies().firstOrNull { it.id == "ctrl" }?.tier ?: 0
        if (ctrlTier > 0) {
            finalDmg *= if (ctrlTier == 2) 1.35 else 1.15
        }
        if (monster.vulnTimer > 0f && monster.vulnRatio > 0f) {
            finalDmg *= (1.0 + monster.vulnRatio)
        }

        // Evolution: SHATTER_ICE shreds armor on hit!
        val shatterEvo = tower.evolutionStacks(TowerEvolution.SHATTER_ICE)
        if (shatterEvo > 0) {
            monster.armorShred = maxOf(monster.armorShred, (0.22f * shatterEvo).coerceAtMost(0.55f))
        }

        // Absorb with matching typed shield ONLY (physical / magic / true)!
        val (remainingDmg, hitShield) = absorbByShield(monster, finalDmg, dmgType)
        finalDmg = if (remainingDmg.isFinite() && remainingDmg > 0.0) remainingDmg else 0.0

        monster.hp -= finalDmg
        monster.hitFlash = 1f
        when {
            isCrit -> onSfx(GameSfx.HIT_CRIT)
            hitShield -> onSfx(GameSfx.SHIELD_HIT)
            else -> onSfx(GameSfx.MONSTER_HIT)
        }

        // Evolution: AFTERSHOCK (群攻分支余震裂变) detonates 1.65-tile 65% TRUE shockwave + 20% shred!
        val aftershockEvo = tower.evolutionStacks(TowerEvolution.AFTERSHOCK)
        if (aftershockEvo > 0 && triggerEquipSkill) {
            val shockDmg = stats.damage * 0.65 * aftershockEvo
            rings.add(RingEffect(nextId(), monster.x, monster.y, 1.65f, 0xFF8B5CF6, 0.30f, 0.30f))
            monsters.filter { it.hp > 0.0 && hypot(it.x - monster.x, it.y - monster.y) <= 1.65f }.forEach { other ->
                other.armorShred = maxOf(other.armorShred, (0.20f * aftershockEvo).coerceAtMost(0.50f))
                applySecondaryDamage(other, shockDmg, DamageType.TRUE, pierce, tower)
            }
            spawnFloatingText(monster.x, monster.y - 0.38f, "🌋余震-${BalanceFormulas.formatCompact(shockDmg)}", 0xFFC084FC)
        }

        // ─── Pure Skill-Based Equipment Effects (NO raw stat bloat!) ───
        val towerSouls = equippedSoulsProvider(tower.id)

        // 1) 末世破败刃 (GIANT_SLAYER): every hit deals 5.5% (Radiant 8.25%) current-HP physical damage!
        val botrkInfo = equipSkillInfo(towerSouls, MitamaSet.GIANT_SLAYER)
        if (botrkInfo.first > 0f && monster.hp > 0.0) {
            val pct = 0.055 * botrkInfo.first
            val rawBotrk = (monster.hp * pct).coerceAtMost(stats.damage * (if (monster.bossType != null) 4.8 else 6.8) * botrkInfo.first)
            if (rawBotrk > 1.0) {
                applySecondaryDamage(monster, rawBotrk, DamageType.PHYSICAL, pierce, tower)
                rings.add(RingEffect(nextId(), monster.x, monster.y, 0.72f, 0xFFE53935, 0.18f, 0.18f))
                if (triggerEquipSkill) {
                    spawnFloatingText(monster.x, monster.y - 0.30f, "末世-${BalanceFormulas.formatCompact(rawBotrk)}", 0xFFFF6B6B)
                }
            }
        }

        // 2) 冥火破盾套 (JEWELED_GAUNTLET): every hit deals 55% (Radiant 82%) MAGIC burst (2x vs shields!)
        val jeweledInfo = equipSkillInfo(towerSouls, MitamaSet.JEWELED_GAUNTLET)
        if (jeweledInfo.first > 0f && monster.hp > 0.0) {
            val hasTypedShield = monster.physShield > 0.0 || monster.magicShield > 0.0 || monster.trueShield > 0.0
            val mult = if (hasTypedShield) 2.0 else 1.0
            val burstDmg = stats.damage * 0.55 * jeweledInfo.first * mult
            applySecondaryDamage(monster, burstDmg, DamageType.MAGIC, pierce, tower)
            if (hasTypedShield && monster.physShield > 0.0) {
                monster.physShield = (monster.physShield - burstDmg * 0.6).coerceAtLeast(0.0)
            }
        }

        // 3) 聚宝点金剑 (BLOOD_GOLD): +2g (Radiant +3g) per hit (kill blast handled in handleMonsterDeath)
        val bloodGoldInfo = equipSkillInfo(towerSouls, MitamaSet.BLOOD_GOLD)
        if (bloodGoldInfo.first > 0f && triggerEquipSkill) {
            addGold(if (bloodGoldInfo.second) 3 else 2)
        }

        // 4) 鬼书炼狱炎 (MORELLO): 1.3g/1.7g dark burn (max 5 stacks, 5.0s) + 75% Grievous Wounds (heal block)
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

        // Component mini-skills on hit:
        if (MitamaSet.COMP_ROD in stats.activeTwoSets && monster.hp > 0.0) {
            val rodDmg = stats.damage * 0.40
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

        // N-th attack & once-per-shot炫酷大招技能 (电刀 / 卢登回响 / 无尽天罚 / 鬼索幻影 / 穿甲狙击 / 极寒冰心 / 神雷皇冠 / 星陨乱舞)
        if (triggerEquipSkill) {
            val atkNum = tower.attackCount.coerceAtLeast(1)

            // 电刀 (STATIKK_SHIV): every 2nd (Radiant every) attack chains 4/5 enemies for 115%*pwr MAGIC + breaks 1 hitShield + shreds 25% armor
            val shivInfo = equipSkillInfo(towerSouls, MitamaSet.STATIKK_SHIV)
            val shivFreq = if (shivInfo.second) 1 else 2
            if (shivInfo.first > 0f && atkNum % shivFreq == 0) {
                val bounces = if (shivInfo.second) 5 else 4
                val arcDmg = stats.damage * 1.15 * shivInfo.first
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

            // 卢登的回响 (RABADON): every 2nd (Radiant every) attack blasts 1.85-tile 145%*pwr MAGIC + launches 4/6 missiles!
            val ludenInfo = equipSkillInfo(towerSouls, MitamaSet.RABADON)
            val ludenFreq = if (ludenInfo.second) 1 else 2
            if (ludenInfo.first > 0f && atkNum % ludenFreq == 0) {
                val blastDmg = stats.damage * 1.45 * ludenInfo.first
                rings.add(RingEffect(nextId(), monster.x, monster.y, 1.85f, 0xFF7C3AED, 0.34f, 0.34f))
                monsters.filter { it.hp > 0.0 && hypot(it.x - monster.x, it.y - monster.y) <= 1.85f }.forEach { other ->
                    applySecondaryDamage(other, blastDmg, DamageType.MAGIC, pierce, tower)
                }
                val missileCount = if (ludenInfo.second) 6 else 4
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

            // 无尽天罚剑 (INFINITY_EDGE): every 3rd (Radiant 2nd) attack deals 240%*pwr TRUE cleave in 1.35 tiles!
            val ieInfo = equipSkillInfo(towerSouls, MitamaSet.INFINITY_EDGE)
            val ieFreq = if (ieInfo.second) 2 else 3
            if (ieInfo.first > 0f && atkNum % ieFreq == 0) {
                val cleaveDmg = stats.damage * 2.40 * ieInfo.first
                rings.add(RingEffect(nextId(), monster.x, monster.y, 1.35f, 0xFFFFA000, 0.32f, 0.32f))
                monsters.filter { it.hp > 0.0 && hypot(it.x - monster.x, it.y - monster.y) <= 1.35f }.forEach { other ->
                    applySecondaryDamage(other, cleaveDmg, DamageType.TRUE, pierce, tower)
                }
                spawnFloatingText(monster.x, monster.y - 0.44f, "🗡️天罚!${BalanceFormulas.formatCompact(cleaveDmg)}", 0xFFFFD166, isLarge = true)
            }

            // 鬼索幻影刃 (GUINSOO): stacks 1..3 (Radiant 2), fires 2/3 phantom bolts (85%*pwr TRUE)
            val guinsooInfo = equipSkillInfo(towerSouls, MitamaSet.GUINSOO)
            if (guinsooInfo.first > 0f) {
                tower.guinsooStacks++
                val targetStacks = if (guinsooInfo.second) 2 else 3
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

            // 穿甲狙击弓 (LAST_WHISPER): every 2nd (Radiant every) attack deals 165%*pwr TRUE snipe + shreds 40% armor!
            val lwInfo = equipSkillInfo(towerSouls, MitamaSet.LAST_WHISPER)
            val lwFreq = if (lwInfo.second) 1 else 2
            if (lwInfo.first > 0f && atkNum % lwFreq == 0 && monster.hp > 0.0) {
                monster.armorShred = maxOf(monster.armorShred, 0.40f)
                val snipeDmg = stats.damage * 1.65 * lwInfo.first
                applySecondaryDamage(monster, snipeDmg, DamageType.TRUE, pierce, tower)
                beams.add(BeamEffect(nextId(), listOf(tower.gx + 0.5f to tower.gy + 0.5f, monster.x to monster.y), 0xFFFB7185, 0.20f, 0.20f, 3.6f))
                spawnFloatingText(monster.x, monster.y - 0.34f, "🎯穿甲!${BalanceFormulas.formatCompact(snipeDmg)}", 0xFFFDA4AF)
            }

            // 极寒冰心甲 (FROZEN_HEART): every 2nd (Radiant every) attack triggers 1.9-tile frost nova!
            val fhInfo = equipSkillInfo(towerSouls, MitamaSet.FROZEN_HEART)
            val fhFreq = if (fhInfo.second) 1 else 2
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

            // 神雷金铲冠 (SPATULA_CROWN): every 3rd (Radiant 2nd) attack drops sky thunder on strongest enemy!
            val crownInfo = equipSkillInfo(towerSouls, MitamaSet.SPATULA_CROWN)
            val crownFreq = if (crownInfo.second) 2 else 3
            if (crownInfo.first > 0f && atkNum % crownFreq == 0) {
                val target = monsters.filter { it.hp > 0.0 }.maxByOrNull { it.hp }
                if (target != null) {
                    val thunderDmg = stats.damage * 2.10 * crownInfo.first
                    if (target.hitShield > 0) target.hitShield = (target.hitShield - (if (crownInfo.second) 3 else 2)).coerceAtLeast(0)
                    if (MonsterAffix.UNSTOPPABLE !in target.affixes) target.stunTimer = maxOf(target.stunTimer, 0.8f)
                    beams.add(BeamEffect(nextId(), listOf(target.x to 0f, target.x to target.y), 0xFFFFB703, 0.32f, 0.32f, 4.4f))
                    rings.add(RingEffect(nextId(), target.x, target.y, 1.5f, 0xFFFFB703, 0.36f, 0.36f))
                    applySecondaryDamage(target, thunderDmg, DamageType.TRUE, pierce, tower)
                    spawnFloatingText(target.x, target.y - 0.42f, "👑天雷!${BalanceFormulas.formatCompact(thunderDmg)}", 0xFFFFE066, isLarge = true)
                }
            }

            // 星陨万能套 (THIEVES_GLOVES): each attack triggers 1 (Radiant 2) random bonus skill!
            val thievesInfo = equipSkillInfo(towerSouls, MitamaSet.THIEVES_GLOVES)
            if (thievesInfo.first > 0f) {
                val rolls = if (thievesInfo.second) 2 else 1
                repeat(rolls) {
                    when (Random.nextInt(4)) {
                        0 -> if (monster.hp > 0.0) {
                            beams.add(BeamEffect(nextId(), listOf(monster.x to 0f, monster.x to monster.y), 0xFFF43F5E, 0.24f, 0.24f, 3.2f))
                            applySecondaryDamage(monster, stats.damage * 1.20 * thievesInfo.first, DamageType.TRUE, pierce, tower)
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
                            applySecondaryDamage(monster, stats.damage * 0.80 * thievesInfo.first, DamageType.TRUE, 0.90f, tower)
                        }
                        else -> {
                            addGold(if (thievesInfo.second) 7 else 5)
                        }
                    }
                }
            }

            // 破刃小刀 (COMP_SWORD) mini-skill: every 2nd attack adds 90% physical cleave
            if (MitamaSet.COMP_SWORD in stats.activeTwoSets && atkNum % 2 == 0 && monster.hp > 0.0) {
                applySecondaryDamage(monster, stats.damage * 0.90, DamageType.PHYSICAL, pierce, tower)
                rings.add(RingEffect(nextId(), monster.x, monster.y, 0.8f, 0xFFF59E0B, 0.18f, 0.18f))
            }

            // 溢暴转攻刃 (CRIT_CONVERTER): triggers crimson true-damage cleave on crit (scales with overcapped crit)!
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

        // REFLECT_CURSE affix: slows nearby towers slightly on hit
        if (MonsterAffix.REFLECT_CURSE in monster.affixes && Random.nextFloat() < 0.22f) {
            towers.firstOrNull { it.id == tower.id }?.let { t ->
                t.slowAuraTimer = maxOf(t.slowAuraTimer, 1.2f)
                t.slowAuraFactor = maxOf(t.slowAuraFactor, 0.10f)
            }
        }

        // Debuffs with HASTE_RESIST, UNSTOPPABLE & PULSE_RING duration scaling
        val resist = if (MonsterAffix.HASTE_RESIST in monster.affixes) 0.55f else 1.0f
        val unstoppable = MonsterAffix.UNSTOPPABLE in monster.affixes
        val slowBoost = 1f + RelicCatalog.totalStacks(relics, RelicId.SLOW_BOOST) * 0.25f
        val ctrlDurScale = 1f + tower.evolutionStacks(TowerEvolution.PULSE_RING) * 0.35f

        val vulnEvo = tower.evolutionStacks(TowerEvolution.VULN_CURSE)
        if (vulnEvo > 0) {
            monster.vulnRatio = maxOf(monster.vulnRatio, (0.18f * vulnEvo).coerceAtMost(0.36f))
            monster.vulnTimer = maxOf(monster.vulnTimer, 3.5f * ctrlDurScale)
        }

        if (tower.type.slowPercent > 0f) {
            val s = (tower.type.slowPercent * slowBoost).coerceAtMost(0.70f)
            if (s >= monster.slowAmount) monster.slowAmount = s
            monster.slowTimer = maxOf(monster.slowTimer, tower.type.slowDuration * resist * ctrlDurScale)
        }
        if (tower.type.burnDpsRatio > 0f) {
            val alreadyMaxBurn = monster.burnStacks >= 3
            monster.burnStacks = (monster.burnStacks + 1).coerceAtMost(3)
            monster.burnDps = maxOf(monster.burnDps, rawDamage * tower.type.burnDpsRatio)
            monster.burnTimer = 3.5f
            if (tower.type == TowerType.FLAME_CANNON && alreadyMaxBurn && monster.hp > 0.0) {
                val popDmg = rawDamage * 0.60
                applySecondaryDamage(monster, popDmg, DamageType.TRUE, pierce, tower)
                if (triggerEquipSkill) {
                    spawnFloatingText(monster.x, monster.y - 0.34f, "🔥爆燃-${BalanceFormulas.formatCompact(popDmg)}", 0xFFFF9F1C)
                }
            }
        }
        if (tower.type.poisonDpsRatio > 0f && monster.hp > 0.0) {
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
                val mitigated = BalanceFormulas.applyMagicResist(burstRaw * poisonMult, monster.baseMagicResist, stats.pierce)
                val (afterShield, _) = absorbByShield(monster, mitigated, DamageType.MAGIC)
                if (afterShield.isFinite() && afterShield > 0.0) {
                    monster.hp -= afterShield
                }
                rings.add(RingEffect(nextId(), monster.x, monster.y, 0.95f, 0xFF84CC16, 0.28f, 0.28f))
                if (afterShield > 0.5) {
                    spawnFloatingText(
                        monster.x + (Random.nextFloat() - 0.5f) * 0.22f,
                        monster.y - 0.35f,
                        if (burstCrit) "毒爆!${BalanceFormulas.formatCompact(afterShield)}" else "满毒-${BalanceFormulas.formatCompact(afterShield)}",
                        if (burstCrit) 0xFFBEF264 else 0xFF84CC16,
                        isLarge = burstCrit
                    )
                }
            }
        }
        if (tower.type.armorShredRatio > 0f) {
            monster.armorShred = (monster.armorShred + tower.type.armorShredRatio * 0.5f)
                .coerceAtMost(0.70f)
        }

        val hitBonus = 1f + stats.effectHit
        if (!unstoppable) {
            if (tower.type.freezeChance > 0f && Random.nextFloat() < tower.type.freezeChance * hitBonus) {
                monster.freezeTimer = maxOf(monster.freezeTimer, 1.15f * slowBoost * resist * ctrlDurScale)
            }
            if (tower.type.stunChance > 0f && Random.nextFloat() < tower.type.stunChance * hitBonus) {
                monster.stunTimer = maxOf(monster.stunTimer, tower.type.stunDuration * resist * ctrlDurScale)
            }
            val freezeTouchStacks = RelicCatalog.totalStacks(relics, RelicId.FREEZE_TOUCH)
            if (freezeTouchStacks > 0 && Random.nextFloat() < freezeTouchStacks * 0.06f) {
                monster.freezeTimer = maxOf(monster.freezeTimer, 0.7f * resist)
            }
        }

        if (!tower.type.isPulse && tower.type.goldPerHit > 0) addGold(tower.type.goldPerHit)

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

        // PvZ-inspired Pole-Vault & Imp-Throw reactive affixes!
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
                    if (obstacle.kind == ObstacleKind.SHRINE_SEAL || obstacle.kind == ObstacleKind.GOLDEN_CHEST || Random.nextFloat() < 0.35f) {
                        dropMitamaSoul(guaranteedHigh = obstacle.kind == ObstacleKind.SHRINE_SEAL)
                        onEssenceEarned(12)
                        if ((obstacle.kind == ObstacleKind.SHRINE_SEAL || obstacle.kind == ObstacleKind.GOLDEN_CHEST) &&
                            plantFood < 5 && Random.nextFloat() < 0.35f
                        ) {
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
            // True Shield Shatter: completely shatter non-boss shields, heavily strip boss shields
            if (m.bossType == null) {
                m.hitShield = 0
                m.physShield = 0.0
                m.magicShield = 0.0
                m.trueShield = 0.0
            } else {
                if (m.hitShield > 0) {
                    val strip = maxOf(5, (m.hitShield * 0.6f).roundToInt())
                    m.hitShield = (m.hitShield - strip).coerceAtLeast(0)
                }
                m.physShield *= 0.30
                m.magicShield *= 0.30
                m.trueShield *= 0.30
            }
            // Deal hefty true damage directly to HP (% maxHP + wave flat)
            val stormDmg = m.maxHp * (if (m.bossType != null) 0.20 else 0.45) + BalanceFormulas.monsterBaseHp(wave) * 0.85
            m.hp -= stormDmg
            m.stunTimer = maxOf(m.stunTimer, if (m.bossType != null) 1.6f else 2.5f)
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
        // Also blast Boss blocking cubes for extra relief!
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

    private fun handleMonsterDeath(monster: Monster, killer: TowerInstance?) {
        kills++
        killer?.let { it.kills++ }
        if (kills % 300 == 0) {
            onKillMilestone(kills)
            spawnFloatingText(monster.x, monster.y - 0.65f, "${kills}杀! 免费5抽!", 0xFFFFD83B, true)
        }
        // Advance Combo Fever & Storm Charge!
        comboCount++
        comboTimer = comboMaxTimer
        val chargeGain = when (monster.kind) {
            MonsterKind.BOSS -> 35f
            MonsterKind.ELITE -> 14f
            MonsterKind.ARMORED, MonsterKind.SHIELDED -> 6f
            else -> 3.5f
        }
        stormCharge = (stormCharge + chargeGain).coerceAtMost(100f)

        val feverMult = when {
            comboCount >= 100 -> 1.35f
            comboCount >= 25 -> 1.20f
            comboCount >= 10 -> 1.10f
            else -> 1f
        }
        val eventGoldMult = if (activeWaveEvent == WaveEvent.GOLD_RUSH) 2.0f else 1.0f
        val extraGold = (monster.goldReward * feverMult * eventGoldMult).roundToInt().coerceAtLeast(monster.goldReward)
        addGold(extraGold)
        onSfx(if (monster.kind == MonsterKind.BOSS) GameSfx.BOSS_WARN else GameSfx.MONSTER_KO)
        spawnFloatingText(monster.x, monster.y - 0.1f, "+$extraGold", 0xFFFFE066)

        // 聚宝点金剑 (BLOOD_GOLD): golden kill explosion +5/+8 gold!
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

        // Treasure Bunny jackpot!
        if (monster.isTreasure) {
            val jackpot = (160 + wave * 12).coerceAtMost(900)
            addGold(jackpot)
            dropMitamaSoul(guaranteedHigh = true)
            onMagatamaEarned(25)
            onTreasureBunnyDefeated()
            rings.add(RingEffect(nextId(), monster.x, monster.y, 2.8f, 0xFFEC4899, 0.65f, 0.65f))
            spawnFloatingText(monster.x, monster.y - 0.65f, "🎁 宝箱爆奖 +${jackpot}金 & +1抽!", 0xFFEC4899, true)
            showBossBanner("🎁 击破闪光宝箱兔！+${jackpot}金 + 装备 + 免费1抽!", 2.8f)
        }

        // Juicy bonus gold orb on every 15-kill streak!
        if (comboCount % 15 == 0) {
            val orbVal = (35 + wave * 2).coerceAtMost(160)
            if (sunOrbs.size < 6) {
                sunOrbs.add(SunOrb(nextId(), monster.x.coerceIn(1f, map.cols - 1f), monster.y.coerceIn(1f, map.rows - 1f), orbVal, 10f, 10f))
            }
            rings.add(RingEffect(nextId(), monster.x, monster.y, 2.2f, 0xFFFFD84D, 0.50f, 0.50f))
            spawnFloatingText(monster.x, monster.y - 0.45f, "${comboCount}连击爆金!", 0xFFFFD84D, true)
        }
        // Extra Plant Food reward every 80 combo streak!
        if (comboCount > 0 && comboCount % 80 == 0 && plantFood < 5) {
            plantFood++
            spawnFloatingText(monster.x, monster.y - 0.85f, "${comboCount}连击! +1 能量豆!", 0xFF4ADE80, true)
            showBossBanner("🔥 ${comboCount}连击奖励！赠送 1 颗能量豆!", 2.2f)
        }
        if (comboCount == 25 || comboCount == 50 || comboCount == 100) {
            val banner = when (comboCount) {
                25 -> "连击×25 · 狂热开启! 攻速+24% 暴击+10%"
                50 -> "连击×50 · 极速狂潮! 攻速+38% 攻击+18%"
                else -> "连击×100 · 无双爆发! 全塔攻速+55%!"
            }
            showBossBanner(banner, 2.2f)
        }

        // SPLITTER affix: spawn 2 small paper spirits on death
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

        val soulMagnet = 1f + RelicCatalog.totalStacks(relics, RelicId.SOUL_MAGNET) * 0.25f
        when (monster.kind) {
            MonsterKind.BOSS -> {
                dropMitamaSoul(guaranteedHigh = true)
                dropMitamaSoul(guaranteedHigh = false)
                onEssenceEarned(32 + wave / 2)
                onMagatamaEarned(60 + (wave / 10) * 10)
                onBossDefeated()
                if (plantFood < 5) plantFood++
                spawnFloatingText(monster.x, monster.y - 0.45f, "击破${monster.bossType?.displayName ?: "首领"}! +3抽&装备", 0xFFFF6B6B, true)
            }
            MonsterKind.ELITE -> {
                if (Random.nextFloat() < 0.55f * soulMagnet) {
                    dropMitamaSoul(guaranteedHigh = wave >= 20)
                }
                if (plantFood < 5 && Random.nextFloat() < 0.45f) {
                    plantFood++
                    spawnFloatingText(monster.x, monster.y - 0.35f, "+1 能量豆", 0xFF4ADE80, true)
                }
                onEssenceEarned(6)
            }
            else -> {
                if (!monster.isSummoned && Random.nextFloat() < 0.032f * soulMagnet) {
                    dropMitamaSoul(guaranteedHigh = false)
                }
            }
        }
    }

    private fun dropMitamaSoul(guaranteedHigh: Boolean) {
        val soul = MitamaGenerator.generate(wave = wave, guaranteedHigh = guaranteedHigh)
        droppedSoulsThisRun++
        onSoulDropped(soul)
    }

    private fun onWaveCleared() {
        val clearGold = BalanceFormulas.waveClearGold(wave)
        addGold(clearGold)

        val interestRelic = RelicCatalog.totalStacks(relics, RelicId.WAVE_INTEREST) * 0.05f
        val totalInterestRate = interestRelic.coerceAtMost(0.20f)
        if (totalInterestRate > 0f) {
            val interestGold = (gold * totalInterestRate).roundToInt().coerceAtMost(60)
            if (interestGold > 0) addGold(interestGold)
        }
        // 👑神雷金铲冠 wave-end gold bonus (+16 / Radiant +24 per crown)
        towers.forEach { t ->
            val crownInfo = equipSkillInfo(equippedSoulsProvider(t.id), MitamaSet.SPATULA_CROWN)
            if (crownInfo.first > 0f) {
                addGold(if (crownInfo.second) 24 else 16)
            }
        }
        // Reset per-wave Guinsoo stacks so each wave ramps cleanly
        towers.forEach { it.guinsooStacks = 0 }

        val supportGoldTowers = towers.filter { it.type == TowerType.GALE_FAN || it.type == TowerType.LUCKY_CAT }
        if (supportGoldTowers.isNotEmpty()) {
            val supGold = supportGoldTowers.sumOf {
                val rainMult = 1f + it.evolutionStacks(TowerEvolution.GOLD_RAIN) * 0.30f
                ((4 + it.level * 1.0) * rainMult).roundToInt().coerceAtMost(22)
            }
            addGold(supGold)
        }
        // Evolution: GOLD_RAIN support towers spawn a fat sun orb every cleared wave!
        towers.filter { it.evolutionStacks(TowerEvolution.GOLD_RAIN) > 0 }.forEach { t ->
            val st = t.evolutionStacks(TowerEvolution.GOLD_RAIN)
            val valSun = (28 + wave * 1.5).roundToInt() * st
            sunOrbs.add(SunOrb(nextId(), t.gx + 0.5f, t.gy + 0.5f, valSun.coerceAtMost(140), 11f, 11f))
        }

        onEssenceEarned(4 + (wave / 5))
        if (wave % 5 == 0) onMagatamaEarned(30)
        onWaveMilestone(wave, kills)
        if (wave % 20 == 0) {
            spawnFloatingText(
                map.cols * 0.5f,
                map.rows * 0.25f,
                "第${wave}波大奖! 光明成装 + 免费十连!",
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

        if (clearedWave % 5 == 0) {
            pendingRelicChoices = RelicCatalog.pickThree()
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
        return GameSnapshot(
            map = map,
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
            relics = relics.toList(),
            pendingRelicChoices = pendingRelicChoices,
            focusedObstacleId = focusedObstacleId,
            droppedSoulsThisRun = droppedSoulsThisRun,
            monsterHpMultPreview = BalanceFormulas.twentyWaveDoubleMultiplier(wave),
            monsterArmorPreview = BalanceFormulas.monsterBaseArmor(wave),
            monsterMagicResistPreview = BalanceFormulas.monsterBaseMagicResist(wave),
            waveGoldEarned = waveGoldEarned,
            totalGoldEarned = totalGoldEarned,
            activeBoss = activeBoss,
            bossSkillBanner = bossSkillBanner,
            bossSkillBannerTimer = bossSkillBannerTimer,
            unlockedAffixCount = MonsterAffix.unlockedForWave(wave).size,
            nextBossWave = nextBossWave,
            nextBossType = BossType.forBossWave(nextBossWave),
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
            frameVersion = frameVersion
        )
    }
}
