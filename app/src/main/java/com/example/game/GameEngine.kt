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
    private val onRunEnded: (wave: Int, kills: Int) -> Unit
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
        val bonusStartGold = (perms[PermBuffId.PERM_START_GOLD] ?: 0) * 35
        val bonusCoreHp = (perms[PermBuffId.PERM_CORE_HP] ?: 0) * 2
        map = newMap
        wave = 1
        status = GameStatus.PREPARING
        gold = 260 + bonusStartGold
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
                isBossWave && i % 3 == 2 -> MonsterKind.SHIELDED
                wave >= 5 && i % 6 == 5 -> MonsterKind.ELITE
                wave >= 4 && i % 5 == 4 -> MonsterKind.ARMORED
                wave >= 3 && i % 4 == 3 -> MonsterKind.SHIELDED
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
            onSfx(GameSfx.WAVE_START)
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
        frameVersion++
        return true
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
                spawnFloatingText(cx, cy - 0.2f, "能量豆·产双倍阳光!", 0xFF4ADE80, true)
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
                addGold(110)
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
        val permPierce = (perms[PermBuffId.PERM_PIERCE] ?: 0) * 0.04f
        val permReach = (perms[PermBuffId.PERM_RANGE] ?: 0) * 0.03f
        val permAura = (perms[PermBuffId.PERM_AURA] ?: 0) * 0.06f
        val permGold = (perms[PermBuffId.PERM_GOLD_GAIN] ?: 0) * 0.04f

        val relicAtk = RelicCatalog.totalStacks(relics, RelicId.GLOBAL_ATK) * 0.18f + permAtk
        val relicSpd = RelicCatalog.totalStacks(relics, RelicId.GLOBAL_SPD) * 0.14f + permSpd
        val relicCrit = RelicCatalog.totalStacks(relics, RelicId.CRIT_BLESSING) * 0.09f + permCrit
        val relicCritDmg = RelicCatalog.totalStacks(relics, RelicId.CRIT_BLESSING) * 0.25f + permCritDmg
        val relicPierce = RelicCatalog.totalStacks(relics, RelicId.ARMOR_CRACK) * 0.16f + permPierce
        val relicReach = RelicCatalog.totalStacks(relics, RelicId.LONG_REACH) * 0.12f + permReach
        val relicAuraOverdrive = RelicCatalog.totalStacks(relics, RelicId.AURA_OVERDRIVE) * 0.28f + permAura

        val overdriveAmp = if (tower.overdriveTimer > 0f) 1.8f else 1f
        val selfAuraAmp = (1f + mitama.auraAmp +
            (if (mitama.activeFourSet == MitamaSet.NURI) 0.35f else 0f) +
            relicAuraOverdrive) * overdriveAmp

        val emitAtk = BalanceFormulas.auraStatAtLevel(type.auraAtkBonus, tower.level) * selfAuraAmp
        val emitSpd = BalanceFormulas.auraStatAtLevel(type.auraSpdBonus, tower.level) * selfAuraAmp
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
            val otherRange = other.type.rangeTiles * (1f + otherMitama.rangePct + relicReach)
            val dist = hypot((tower.gx - other.gx).toFloat(), (tower.gy - other.gy).toFloat())
            if (dist <= otherRange + 0.05f) {
                val amp = (1f + otherMitama.auraAmp +
                    (if (otherMitama.activeFourSet == MitamaSet.NURI) 0.35f else 0f) +
                    relicAuraOverdrive) * (if (other.overdriveTimer > 0f) 1.8f else 1f)
                sumAtk += BalanceFormulas.auraStatAtLevel(other.type.auraAtkBonus, other.level) * amp
                sumSpd += BalanceFormulas.auraStatAtLevel(other.type.auraSpdBonus, other.level) * amp
                sumCritRate += BalanceFormulas.auraStatAtLevel(other.type.auraCritRateBonus, other.level) * amp
                sumCritDmg += BalanceFormulas.auraStatAtLevel(other.type.auraCritDmgBonus, other.level) * amp
                sumPierce += BalanceFormulas.auraStatAtLevel(other.type.auraPierceBonus, other.level) * amp
                sumRange += BalanceFormulas.auraStatAtLevel(other.type.auraRangeBonus, other.level) * amp
                auraSources++
            }
        }

        val kyouBonus = if (mitama.activeFourSet == MitamaSet.KYOUKOTSU) {
            ((gold / 100) * 0.08f).coerceAtMost(0.48f)
        } else 0f

        val tombCritDmg = if (mitama.activeFourSet == MitamaSet.TOMB_GUARD) {
            (maxCoreHp - coreHp).coerceAtLeast(0) * 0.04f
        } else 0f

        val overdriveDmgMult = if (tower.overdriveTimer > 0f) 1.65 else 1.0
        val overdriveRateMult = if (tower.overdriveTimer > 0f) 2.6f else 1.0f
        val overdrivePierceBonus = if (tower.overdriveTimer > 0f) 0.30f else 0f

        val baseDmg = BalanceFormulas.towerDamageAtLevel(type.baseDamage, tower.level)
        val totalDmg = (baseDmg + mitama.atkFlat) * (1f + mitama.atkPct + relicAtk + sumAtk + kyouBonus) * overdriveDmgMult

        val baseRate = BalanceFormulas.towerRateAtLevel(type.attackRate, tower.level)
        val debuffMult = if (tower.slowAuraTimer > 0f) (1f - tower.slowAuraFactor).coerceAtLeast(0.35f) else 1f
        val totalRate = baseRate * (1f + mitama.atkSpdPct + relicSpd + sumSpd) * debuffMult * overdriveRateMult

        val totalRange = type.rangeTiles * (1f + mitama.rangePct + relicReach + sumRange)

        val totalCritRate = (0.05f + mitama.critRate + relicCrit + sumCritRate).coerceIn(0f, 1f)
        val totalCritDmg = 1.6f + mitama.critDmg + relicCritDmg + sumCritDmg + tombCritDmg

        val clawsBonus = if (mitama.activeFourSet == MitamaSet.CLAWS) 0.28f else 0f
        val trueSpark = RelicCatalog.totalStacks(relics, RelicId.TRUE_SPARK) * 0.10f
        val totalPierce = (type.basePierce + mitama.pierce + relicPierce + sumPierce + clawsBonus + trueSpark + overdrivePierceBonus)
            .coerceIn(0f, 0.92f)

        val goldBonus = mitama.goldBonus + RelicCatalog.totalStacks(relics, RelicId.EXTRA_BOUNTY) * 0.18f + permGold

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
            activeFourSet = mitama.activeFourSet
        )
    }

    fun getAuraLinks(): List<Triple<TowerInstance, TowerInstance, Long>> {
        val links = mutableListOf<Triple<TowerInstance, TowerInstance, Long>>()
        val relicReach = RelicCatalog.totalStacks(relics, RelicId.LONG_REACH) * 0.12f
        for (aura in towers) {
            if (!aura.type.emitsAura) continue
            val auraMitama = MitamaGenerator.computeBonus(equippedSoulsProvider(aura.id))
            val r = aura.type.rangeTiles * (1f + auraMitama.rangePct + relicReach)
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

        // Decrement boss/curse debuffs on towers
        towers.forEach { t ->
            if (t.sealTimer > 0f) t.sealTimer = (t.sealTimer - dt).coerceAtLeast(0f)
            if (t.slowAuraTimer > 0f) {
                t.slowAuraTimer = (t.slowAuraTimer - dt).coerceAtLeast(0f)
                if (t.slowAuraTimer <= 0f) t.slowAuraFactor = 0f
            }
        }

        // PvZ Falling Sun & Sunflower bonus sun
        sunSpawnTimer -= dt
        if (sunSpawnTimer <= 0f) {
            val sunflowers = towers.filter { it.type == TowerType.GALE_FAN }
            sunSpawnTimer = (10.0f - sunflowers.size * 1.9f).coerceAtLeast(4.2f)
            if (sunOrbs.size < 3) {
                val sunVal = (25 + wave).coerceAtMost(45)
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
        pathIndex: Int = 0
    ) {
        val bossType = if (kind == MonsterKind.BOSS) BossType.forBossWave(wave) else null
        val affixes = if (isSummoned) emptyList() else MonsterAffix.rollForMonster(wave, kind)

        var hpMult = (bossType?.hpMult ?: kind.hpMult) * hpScale
        var armorMult = bossType?.armorMult ?: kind.armorMult
        var speedMult = bossType?.speedMult ?: kind.speedMult
        var goldMult = kind.goldMult
        var shieldRatio = when {
            bossType != null -> 0.28
            kind == MonsterKind.SHIELDED -> 0.42
            kind == MonsterKind.ELITE -> 0.22
            else -> 0.0
        }

        affixes.forEach { affix ->
            when (affix) {
                MonsterAffix.SWIFT -> speedMult *= 1.24f
                MonsterAffix.IRON_SKIN -> armorMult *= 1.45
                MonsterAffix.VIGOROUS -> hpMult *= 1.40
                MonsterAffix.BOUNTY_MARK -> {
                    hpMult *= 1.25
                    goldMult *= 1.60f
                }
                MonsterAffix.SHIELDED -> shieldRatio += 0.35
                else -> Unit
            }
        }

        val baseHp = BalanceFormulas.monsterBaseHp(wave) * hpMult
        val baseArmor = BalanceFormulas.monsterBaseArmor(wave) * armorMult
        val waveSpeedBonus = (1f + (wave - 1) * 0.006f).coerceAtMost(1.55f)
        val speed = 1.14f * speedMult * waveSpeedBonus
        val goldBonus = RelicCatalog.totalStacks(relics, RelicId.EXTRA_BOUNTY) * 0.18f
        val reward = if (isSummoned) {
            (BalanceFormulas.goldPerKill(wave, kind, goldBonus) * 0.45).roundToInt().coerceAtLeast(1)
        } else {
            (BalanceFormulas.goldPerKill(wave, kind, goldBonus) * (goldMult / kind.goldMult)).roundToInt().coerceAtLeast(2)
        }
        val shield = baseHp * shieldRatio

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
                speedTilesPerSec = speed,
                goldReward = reward,
                affixes = affixes,
                shield = shield,
                maxShield = shield,
                bossType = bossType,
                skillCooldown = bossType?.skillCooldown?.times(0.35f) ?: 0f,
                skillMaxCooldown = bossType?.skillCooldown ?: 0f,
                isSummoned = isSummoned,
                pathIndex = safeIdx,
                tileAttackCooldown = if (bossType != null) 1.5f else 0f
            )
        )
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
            if (m.hp <= 0.0) continue
            m.spawnAge += dt
            if (m.hitFlash > 0f) m.hitFlash = (m.hitFlash - dt * 6f).coerceAtLeast(0f)
            if (m.frenzyTimer > 0f) m.frenzyTimer = (m.frenzyTimer - dt).coerceAtLeast(0f)
            if (m.damageReductionTimer > 0f) m.damageReductionTimer = (m.damageReductionTimer - dt).coerceAtLeast(0f)

            // REGEN affix
            if (MonsterAffix.REGEN in m.affixes && m.hp < m.maxHp) {
                m.hp = (m.hp + m.maxHp * 0.018 * dt).coerceAtMost(m.maxHp)
            }

            // DoTs with Fireproof / Antidote affixes
            if (m.burnTimer > 0f) {
                m.burnTimer -= dt
                val fireMult = if (MonsterAffix.FIREPROOF in m.affixes) 0.4 else 1.0
                m.hp -= m.burnDps * fireMult * dt
            }
            if (m.poisonTimer > 0f) {
                m.poisonTimer -= dt
                val poisonMult = if (MonsterAffix.ANTIDOTE in m.affixes) 0.4 else 1.0
                m.hp -= m.poisonDps * poisonMult * dt
            }
            if (m.hp <= 0.0) {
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
            val effSpeed = m.speedTilesPerSec * speedBonus * conveyorMult * (1f - m.slowAmount.coerceIn(0f, 0.72f))
            m.progress += effSpeed * dt
            if (m.progress >= maxProg) {
                val end = mPath.last()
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
                // 毒雾喷吐: slow ALL towers within 4.2 tiles by 45% for 4.0s & heal 10% HP
                val affected = towers.filter { hypot(it.gx + 0.5f - m.x, it.gy + 0.5f - m.y) <= 4.2f }
                affected.forEach { t ->
                    t.slowAuraTimer = maxOf(t.slowAuraTimer, 4.0f)
                    t.slowAuraFactor = maxOf(t.slowAuraFactor, 0.45f)
                    beams.add(BeamEffect(nextId(), listOf(m.x to m.y, t.gx + 0.5f to t.gy + 0.5f), boss.accentHex, 0.55f, 0.55f, 3.6f))
                    spawnFloatingText(t.gx + 0.5f, t.gy + 0.05f, "毒雾-45%速", boss.accentHex)
                }
                val healAmt = m.maxHp * 0.10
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
                // 震地重拳: seal 3 nearest/strongest towers for 3.2s + gain 18% rock shield
                val gainShield = m.maxHp * 0.18
                m.shield += gainShield
                m.maxShield = maxOf(m.maxShield, m.shield)
                val victims = towers
                    .sortedBy { hypot(it.gx + 0.5f - m.x, it.gy + 0.5f - m.y) }
                    .take(3)
                victims.forEach { t ->
                    t.sealTimer = maxOf(t.sealTimer, 3.2f)
                    beams.add(BeamEffect(nextId(), listOf(m.x to m.y, t.gx + 0.5f to t.gy + 0.5f), boss.accentHex, 0.65f, 0.65f, 5.2f))
                    rings.add(RingEffect(nextId(), t.gx + 0.5f, t.gy + 0.5f, 1.4f, boss.accentHex, 0.45f, 0.45f))
                    spawnFloatingText(t.gx + 0.5f, t.gy + 0.05f, "震地封印!", 0xFFFF6B35, isLarge = true)
                }
            }

            BossType.YUKI_ONNA -> {
                // 暴风雪域: gain 28% maxHP frost shield, freeze 3 nearest towers for 2.8s & slow surrounding towers
                val gainShield = m.maxHp * 0.28
                m.shield += gainShield
                m.maxShield = maxOf(m.maxShield, m.shield)
                val sorted = towers.sortedBy { hypot(it.gx + 0.5f - m.x, it.gy + 0.5f - m.y) }
                sorted.take(3).forEach { t ->
                    t.sealTimer = maxOf(t.sealTimer, 2.8f)
                    beams.add(BeamEffect(nextId(), listOf(m.x to m.y, t.gx + 0.5f to t.gy + 0.5f), 0xFF90E0EF, 0.60f, 0.60f, 4.6f))
                    rings.add(RingEffect(nextId(), t.gx + 0.5f, t.gy + 0.5f, 1.3f, 0xFF90E0EF, 0.45f, 0.45f))
                    spawnFloatingText(t.gx + 0.5f, t.gy + 0.05f, "暴雪冰封!", 0xFF90E0EF, isLarge = true)
                }
                sorted.drop(3).filter { hypot(it.gx + 0.5f - m.x, it.gy + 0.5f - m.y) <= 4.5f }.forEach { t ->
                    t.slowAuraTimer = maxOf(t.slowAuraTimer, 3.5f)
                    t.slowAuraFactor = maxOf(t.slowAuraFactor, 0.35f)
                }
            }

            BossType.SHUTEN -> {
                // 怒火冲锋: heal 12% HP, +18% permanent armor, +60% frenzy 3.2s, seal nearest high-level tower 2.2s
                val healAmt = m.maxHp * 0.12
                m.hp = (m.hp + healAmt).coerceAtMost(m.maxHp)
                m.baseArmor *= 1.18
                m.frenzyTimer = 3.2f
                towers.maxByOrNull { it.level * 10 - hypot(it.gx + 0.5f - m.x, it.gy + 0.5f - m.y) }?.let { t ->
                    if (hypot(t.gx + 0.5f - m.x, t.gy + 0.5f - m.y) <= 5.5f) {
                        t.sealTimer = maxOf(t.sealTimer, 2.2f)
                        beams.add(BeamEffect(nextId(), listOf(m.x to m.y, t.gx + 0.5f to t.gy + 0.5f), 0xFFFF7F2A, 0.55f, 0.55f, 4.8f))
                        spawnFloatingText(t.gx + 0.5f, t.gy + 0.05f, "怒焰封锁!", 0xFFFF7F2A, isLarge = true)
                    }
                }
                spawnFloatingText(m.x, m.y - 0.25f, "回血·狂暴·甲+18%!", 0xFFF4A261, isLarge = true)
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
                // 惊涛骇浪: ALL monsters gain +45% speed & 25% shield, Boss heals 8% + 45% dmg reduction 3.5s
                m.damageReductionTimer = 3.5f
                m.hp = (m.hp + m.maxHp * 0.08).coerceAtMost(m.maxHp)
                monsters.forEach { ally ->
                    ally.frenzyTimer = maxOf(ally.frenzyTimer, 3.0f)
                    ally.shield += ally.maxHp * 0.25
                    ally.maxShield = maxOf(ally.maxShield, ally.shield)
                    if (ally.id != m.id) {
                        beams.add(BeamEffect(nextId(), listOf(m.x to m.y, ally.x to ally.y), 0xFF00B4D8, 0.45f, 0.45f, 2.6f))
                    }
                }
                spawnFloatingText(m.x, m.y - 0.25f, "全军加盾加速!", 0xFF90E0EF, isLarge = true)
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
            tower.cooldown -= dt
            if (tower.cooldown > 0f) {
                if (tower.type.isLaser && tower.lastTargetId != null) {
                    val t = monsters.firstOrNull { it.id == tower.lastTargetId }
                    if (t != null) {
                        tower.angleRad = atan2(t.y - (tower.gy + 0.5f), t.x - (tower.gx + 0.5f))
                    }
                }
                continue
            }

            val tx = tower.gx + 0.5f
            val ty = tower.gy + 0.5f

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

            val hits = if (stats.activeFourSet == MitamaSet.SCARLET && Random.nextFloat() < 0.20f) 2 else 1
            repeat(hits) {
                fireTower(tower, stats, targetMonster, targetObstacle, splashAmp, extraChain)
            }
        }
    }

    private fun pickMonsterTarget(tower: TowerInstance, range: Float): Monster? {
        val tx = tower.gx + 0.5f
        val ty = tower.gy + 0.5f
        val inRange = monsters.filter { hypot(it.x - tx, it.y - ty) <= range }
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
                tower.laserRamp = (tower.laserRamp + 0.14f).coerceAtMost(1.8f)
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

        when {
            tower.type.isPulse -> {
                val r = tower.type.splashRadiusTiles * splashAmp
                rings.add(RingEffect(nextId(), tx, ty, r, tower.type.accentHex, 0.34f, 0.34f))
                val targets = monsters.filter { hypot(it.x - tx, it.y - ty) <= r }
                targets.forEach { m ->
                    applyHitToMonster(tower, stats, m, dmg * splashAmp, isCrit, stats.pierce)
                }
                if (targets.isEmpty() && targetObstacle != null) {
                    val obsTargets = obstacles
                        .filter { hypot(it.gx + 0.5f - tx, it.gy + 0.5f - ty) <= r }
                        .ifEmpty { listOf(targetObstacle) }
                    obsTargets.toList().forEach { obs ->
                        applyHitToObstacle(obs, dmg, tower)
                    }
                }
            }

            tower.type.chainCount > 0 && targetMonster != null -> {
                val jumps = tower.type.chainCount + extraChain
                val points = mutableListOf(tx to ty)
                val hitIds = mutableSetOf<Long>()
                var current: Monster? = targetMonster
                var bounceDmg = dmg
                repeat(jumps) {
                    val m = current ?: return@repeat
                    hitIds.add(m.id)
                    points.add(m.x to m.y)
                    applyHitToMonster(tower, stats, m, bounceDmg, isCrit, stats.pierce)
                    bounceDmg *= 0.86
                    current = monsters
                        .filter { it.id !in hitIds && hypot(it.x - m.x, it.y - m.y) <= 2.9f }
                        .minByOrNull { hypot(it.x - m.x, it.y - m.y) }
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
                applyHitToMonster(tower, stats, targetMonster, dmg, isCrit, stats.pierce)
            }

            tower.type.isLaser && targetObstacle != null -> {
                beams.add(BeamEffect(nextId(), listOf(tx to ty, targetObstacle.gx + 0.5f to targetObstacle.gy + 0.5f), tower.type.accentHex, 0.14f, 0.14f, 4.0f))
                applyHitToObstacle(targetObstacle, dmg, tower)
            }

            tower.type.multiTargets > 1 && targetMonster != null -> {
                val targets = monsters
                    .filter { hypot(it.x - tx, it.y - ty) <= stats.rangeTiles }
                    .sortedByDescending { it.progress }
                    .take(tower.type.multiTargets)
                targets.forEach { m ->
                    projectiles.add(
                        Projectile(
                            id = nextId(), towerId = tower.id, type = tower.type,
                            x = tx, y = ty, startX = tx, startY = ty,
                            targetMonsterId = m.id, targetObstacleId = null,
                            targetX = m.x, targetY = m.y, speedTilesPerSec = 9.5f,
                            damage = dmg, isCrit = isCrit, pierce = stats.pierce,
                            effectHit = stats.effectHit, goldPerHit = tower.type.goldPerHit
                        )
                    )
                }
            }

            else -> {
                val projSpeed = when (tower.type) {
                    TowerType.METEOR_MORTAR -> 7.6f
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
                        pierce = stats.pierce, effectHit = stats.effectHit, goldPerHit = tower.type.goldPerHit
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
                    val r = p.type.splashRadiusTiles * splashAmp
                    rings.add(RingEffect(nextId(), p.targetX, p.targetY, r, p.type.accentHex, 0.28f, 0.28f))
                    monsters.filter { hypot(it.x - p.targetX, it.y - p.targetY) <= r }.forEach { m ->
                        applyHitToMonster(tower, stats, m, p.damage * splashAmp, p.isCrit, p.pierce)
                    }
                    if (targetO != null) applyHitToObstacle(targetO, p.damage, tower)
                } else {
                    if (targetM != null && tower != null && stats != null) {
                        applyHitToMonster(tower, stats, targetM, p.damage, p.isCrit, p.pierce)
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

    private fun applyHitToMonster(
        tower: TowerInstance,
        stats: ComputedTowerStats,
        monster: Monster,
        rawDamage: Double,
        isCrit: Boolean,
        pierce: Float
    ) {
        if (monster.hp <= 0.0) return

        // PHASE_DODGE affix: 14% chance to dodge non-homing projectiles
        if (!tower.type.isHoming && !tower.type.isTrueDamage && MonsterAffix.PHASE_DODGE in monster.affixes && Random.nextFloat() < 0.14f) {
            spawnFloatingText(monster.x, monster.y - 0.2f, "闪避", 0xFFB8C0FF)
            return
        }

        val hpRatio = (monster.hp / monster.maxHp).toFloat()
        var dmg = rawDamage

        // CRIT_GUARD affix reduces crit bonus
        if (isCrit && MonsterAffix.CRIT_GUARD in monster.affixes) {
            dmg *= 0.70
        }

        if (stats.activeFourSet == MitamaSet.SHADOW && hpRatio > 0.70f) dmg *= 1.32
        if (stats.activeFourSet == MitamaSet.WATCHER && hpRatio < 0.35f) dmg *= 1.42

        val bossStacks = RelicCatalog.totalStacks(relics, RelicId.BOSS_SLAYER)
        if (bossStacks > 0 && (monster.kind == MonsterKind.BOSS || monster.kind == MonsterKind.ELITE)) {
            dmg *= (1.0 + bossStacks * 0.32)
        }

        // BLOOD_FRENZY affix increases armor as HP falls
        val bloodArmorMult = if (MonsterAffix.BLOOD_FRENZY in monster.affixes) {
            val lostSteps = floor((1f - hpRatio) / 0.2f).coerceAtLeast(0f)
            1.0 + lostSteps * 0.15
        } else 1.0

        val shredMult = if (MonsterAffix.ANTI_ARMOR_SHRED in monster.affixes) 0.5f else 1.0f
        var finalDmg = BalanceFormulas.applyArmor(
            rawDamage = dmg,
            armor = monster.baseArmor * bloodArmorMult,
            armorShred = monster.armorShred * shredMult,
            pierce = pierce,
            isTrueDamage = tower.type.isTrueDamage
        )

        // GOLDEN_CARAPACE affix: first 2.2s -40% dmg
        if (MonsterAffix.GOLDEN_CARAPACE in monster.affixes && monster.spawnAge < 2.2f) {
            finalDmg *= 0.60
        }
        // Arakawa boss dmg reduction aura (45%)
        if (monster.damageReductionTimer > 0f) {
            finalDmg *= 0.55
        }

        if (isCrit && stats.activeFourSet == MitamaSet.SED_GIRL) {
            finalDmg += (monster.hp * 0.04).coerceAtMost(rawDamage * 1.4)
        }

        // Absorb with shield first!
        var hitShield = false
        if (monster.shield > 0.0) {
            val absorbed = finalDmg.coerceAtMost(monster.shield)
            monster.shield -= absorbed
            finalDmg -= absorbed
            hitShield = absorbed > 0.0
        }

        monster.hp -= finalDmg
        monster.hitFlash = 1f
        when {
            isCrit -> onSfx(GameSfx.HIT_CRIT)
            hitShield -> onSfx(GameSfx.SHIELD_HIT)
            else -> onSfx(GameSfx.MONSTER_HIT)
        }

        // REFLECT_CURSE affix: slows nearby towers slightly on hit
        if (MonsterAffix.REFLECT_CURSE in monster.affixes && Random.nextFloat() < 0.22f) {
            towers.firstOrNull { it.id == tower.id }?.let { t ->
                t.slowAuraTimer = maxOf(t.slowAuraTimer, 1.2f)
                t.slowAuraFactor = maxOf(t.slowAuraFactor, 0.10f)
            }
        }

        // Debuffs with HASTE_RESIST & UNSTOPPABLE
        val resist = if (MonsterAffix.HASTE_RESIST in monster.affixes) 0.55f else 1.0f
        val unstoppable = MonsterAffix.UNSTOPPABLE in monster.affixes
        val slowBoost = 1f + RelicCatalog.totalStacks(relics, RelicId.SLOW_BOOST) * 0.25f

        if (tower.type.slowPercent > 0f) {
            val s = (tower.type.slowPercent * slowBoost).coerceAtMost(0.70f)
            if (s >= monster.slowAmount) monster.slowAmount = s
            monster.slowTimer = maxOf(monster.slowTimer, tower.type.slowDuration * resist)
        }
        if (tower.type.burnDpsRatio > 0f) {
            monster.burnDps = maxOf(monster.burnDps, finalDmg * tower.type.burnDpsRatio)
            monster.burnTimer = 3.2f
        }
        if (tower.type.poisonDpsRatio > 0f) {
            monster.poisonDps = (monster.poisonDps + finalDmg * tower.type.poisonDpsRatio * 0.45)
                .coerceAtMost(finalDmg * 1.8)
            monster.poisonTimer = 4.0f
        }
        if (tower.type.armorShredRatio > 0f) {
            monster.armorShred = (monster.armorShred + tower.type.armorShredRatio * 0.5f)
                .coerceAtMost(0.70f)
        }

        val hitBonus = 1f + stats.effectHit
        if (!unstoppable) {
            if (tower.type.freezeChance > 0f && Random.nextFloat() < tower.type.freezeChance * hitBonus) {
                monster.freezeTimer = maxOf(monster.freezeTimer, 1.15f * slowBoost * resist)
            }
            if (tower.type.stunChance > 0f && Random.nextFloat() < tower.type.stunChance * hitBonus) {
                monster.stunTimer = maxOf(monster.stunTimer, tower.type.stunDuration * resist)
            }
            if (stats.activeFourSet == MitamaSet.SNOW_SPIRIT && Random.nextFloat() < 0.14f * hitBonus) {
                monster.freezeTimer = maxOf(monster.freezeTimer, 1.0f * resist)
            }
            val freezeTouchStacks = RelicCatalog.totalStacks(relics, RelicId.FREEZE_TOUCH)
            if (freezeTouchStacks > 0 && Random.nextFloat() < freezeTouchStacks * 0.06f) {
                monster.freezeTimer = maxOf(monster.freezeTimer, 0.7f * resist)
            }
        }

        if (tower.type.goldPerHit > 0) addGold(tower.type.goldPerHit)

        if (isCrit && finalDmg > 0.5) {
            spawnFloatingText(
                monster.x + (Random.nextFloat() - 0.5f) * 0.3f,
                monster.y - 0.2f,
                "暴${BalanceFormulas.formatCompact(finalDmg)}",
                0xFFFFD166
            )
        }

        if (monster.hp <= 0.0) {
            handleMonsterDeath(monster, tower)
            monsters.remove(monster)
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

    private fun handleMonsterDeath(monster: Monster, killer: TowerInstance?) {
        kills++
        killer?.let { it.kills++ }
        val soulGoldBonus = killer?.let { computeTowerStats(it).goldBonus } ?: 0f
        val extraGold = (monster.goldReward * (1f + soulGoldBonus * 0.4f)).roundToInt().coerceAtLeast(monster.goldReward)
        addGold(extraGold)
        onSfx(if (monster.kind == MonsterKind.BOSS) GameSfx.BOSS_WARN else GameSfx.MONSTER_KO)
        spawnFloatingText(monster.x, monster.y - 0.1f, "+$extraGold", 0xFFFFE066)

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
                spawnFloatingText(monster.x, monster.y - 0.45f, "击破${monster.bossType?.displayName ?: "首领"}! +能量豆&芯片", 0xFFFF6B6B, true)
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
        val hasFortuneCat = towers.any { computeTowerStats(it).activeFourSet == MitamaSet.FORTUNE_CAT }
        val fortuneInterest = if (hasFortuneCat) 0.08f else 0f
        val totalInterestRate = (interestRelic + fortuneInterest).coerceAtMost(0.20f)
        if (totalInterestRate > 0f) {
            val interestGold = (gold * totalInterestRate).roundToInt().coerceAtMost(90)
            if (interestGold > 0) addGold(interestGold)
        }

        val luckyCats = towers.filter { it.type == TowerType.LUCKY_CAT }
        if (luckyCats.isNotEmpty()) {
            val catGold = luckyCats.sumOf { (6 + it.level * 1.4).roundToInt().coerceAtMost(28) }
            addGold(catGold)
        }

        onEssenceEarned(4 + (wave / 5))
        if (wave % 5 == 0) onMagatamaEarned(30)
        onWaveMilestone(wave, kills)
        spawnFloatingText(
            map.cols * 0.5f,
            map.rows * 0.35f,
            "第${wave}波击退! +${clearGold}金",
            0xFFF5C542,
            true
        )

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
            frameVersion = frameVersion
        )
    }
}
