package com.example

import com.example.data.PlayerProfileEntity
import com.example.game.BalanceFormulas
import com.example.game.DifficultyMode
import com.example.game.GameEngine
import com.example.game.GameStatus
import com.example.game.MapDefinitions
import com.example.game.BossType
import com.example.game.ApparelCategory
import com.example.game.CarrotApparelCatalog
import com.example.game.CarrotAuraStyle
import com.example.game.CarrotOutfitCatalog
import com.example.game.CarrotOutfitGachaPool
import com.example.game.CosmeticSalvage
import com.example.game.GachaItemKind
import com.example.game.GachaPool
import com.example.game.MitamaRarity
import com.example.game.Monster
import com.example.game.MonsterAffix
import com.example.game.MonsterKind
import com.example.game.RelicCatalog
import com.example.game.RelicRarity
import com.example.game.SimulatedRechargeCatalog
import com.example.game.TerrainTileKind
import com.example.game.TowerInstance
import com.example.game.TowerSkinId
import com.example.game.TowerSkinRarity
import com.example.game.TowerType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class ExampleUnitTest {

    private fun createEngine(
        map: com.example.game.GameMapDef = MapDefinitions.SUNNY_ORCHARD,
        difficulty: DifficultyMode = DifficultyMode.STANDARD
    ): GameEngine {
        return GameEngine(
            initialMap = map,
            onSoulDropped = {},
            onEssenceEarned = {},
            onMagatamaEarned = {},
            onBossDefeated = {},
            onWaveMilestone = { _, _ -> },
            onRunEnded = { _, _ -> }
        ).also {
            it.reset(map, difficulty)
        }
    }

    @Test
    fun `difficulty scales enemy hp armor magic resist and speed`() {
        val w = 10
        val stdHp = BalanceFormulas.monsterBaseHp(w, DifficultyMode.STANDARD)
        val chalHp = BalanceFormulas.monsterBaseHp(w, DifficultyMode.CHALLENGE)
        val infHp = BalanceFormulas.monsterBaseHp(w, DifficultyMode.INFERNO)
        assertTrue(chalHp > stdHp)
        assertTrue(infHp > chalHp)

        val stdArmor = BalanceFormulas.monsterBaseArmor(w, DifficultyMode.STANDARD)
        val infArmor = BalanceFormulas.monsterBaseArmor(w, DifficultyMode.INFERNO)
        assertTrue(infArmor > stdArmor)

        val stdSpeed = BalanceFormulas.monsterSpeed(w, MonsterKind.NORMAL, DifficultyMode.STANDARD)
        val infSpeed = BalanceFormulas.monsterSpeed(w, MonsterKind.NORMAL, DifficultyMode.INFERNO)
        assertTrue(infSpeed > stdSpeed)

        val fullMrDmg = BalanceFormulas.applyMagicResist(100.0, 100.0, magicShred = 0f, pierce = 0f)
        val shreddedMrDmg = BalanceFormulas.applyMagicResist(100.0, 100.0, magicShred = 0.6f, pierce = 0f)
        assertTrue(shreddedMrDmg > fullMrDmg)
    }

    @Test
    fun `all 5 maps have valid terrain tiles and hidden terrain under obstacles`() {
        assertEquals(5, MapDefinitions.ALL_MAPS.size)
        for (map in MapDefinitions.ALL_MAPS) {
            assertTrue("${map.name} paths empty", map.paths.isNotEmpty())
            assertTrue("${map.name} mechanicTag blank", map.mechanicTag.isNotBlank())
            assertTrue("${map.name} terrainTiles empty", map.terrainTiles.isNotEmpty())
            assertTrue("${map.name} hiddenTerrainTiles empty", map.hiddenTerrainTiles.isNotEmpty())

            val pathSet = map.allPathTiles
            val obsSet = map.obstacles.map { it.first to it.second }.toSet()
            for (tile in map.terrainTiles.keys) {
                assertFalse("${map.name} terrain overlaps path", tile in pathSet)
                assertFalse("${map.name} terrain overlaps water", tile in map.waterTiles)
                assertFalse("${map.name} terrain overlaps trees", tile in map.decorTrees)
                assertFalse("${map.name} terrain overlaps obstacles", tile in obsSet)
            }
            for (hiddenTile in map.hiddenTerrainTiles.keys) {
                assertTrue("${map.name} hiddenTerrain must sit under an obstacle", hiddenTile in obsSet)
            }
        }
    }

    @Test
    fun `relic catalog has 100 relics and wave 1 excludes cursed pacts`() {
        assertEquals(100, RelicCatalog.ALL.size)
        assertTrue(RelicCatalog.ALL.count { it.rarity == RelicRarity.CURSED } >= 3)
        val wave1Picks = RelicCatalog.pickThree(wave = 1, existingRelics = emptyList())
        assertEquals(3, wave1Picks.size)
        assertEquals(3, wave1Picks.map { it.id }.distinct().size)
        assertTrue(wave1Picks.none { it.isCursed })
        assertTrue(wave1Picks.any { it.rarity == RelicRarity.EPIC || it.rarity == RelicRarity.RARE })
    }

    @Test
    fun `wave 1 starts in relic pick with rerolls then enters preparing`() {
        val engine = createEngine()
        assertEquals(GameStatus.RELIC_PICK, engine.status)
        assertEquals(2, engine.relicRerollsLeft)
        assertEquals(3, engine.pendingRelicChoices.size)

        val rerolled = engine.rerollRelicChoices()
        assertTrue(rerolled)
        assertEquals(1, engine.relicRerollsLeft)

        val chosen = engine.pendingRelicChoices.first()
        engine.chooseRelic(chosen)
        assertEquals(GameStatus.PREPARING, engine.status)
        assertEquals(0f, engine.nextWaveTimer, 0.001f)
        assertEquals(1, engine.relics.size)
    }

    @Test
    fun `all 14 tower types are buildable and lucky cat emits crit range aura`() {
        assertEquals(14, TowerType.BUILDABLE.size)
        assertTrue(TowerType.LUCKY_CAT in TowerType.BUILDABLE)
        assertTrue(TowerType.LUCKY_CAT.auraCritRateBonus > 0f)
        assertTrue(TowerType.LUCKY_CAT.auraCritDmgBonus > 0f)
        assertTrue(TowerType.LUCKY_CAT.auraRangeBonus > 0f)

        val engine = createEngine()
        engine.chooseRelic(engine.pendingRelicChoices.first())
        // Give enough gold to place Lucky Cat and Kunai adjacent to each other on empty grass
        val map = engine.map
        val occupied = map.allPathTiles + map.waterTiles + map.decorTrees +
            map.obstacles.map { it.first to it.second }.toSet()
        var pairFound: Pair<Pair<Int, Int>, Pair<Int, Int>>? = null
        outer@ for (y in 0 until map.rows) {
            for (x in 0 until map.cols - 1) {
                val p1 = x to y
                val p2 = (x + 1) to y
                if (p1 !in occupied && p2 !in occupied &&
                    map.terrainTiles[p1] == null && map.terrainTiles[p2] == null
                ) {
                    pairFound = p1 to p2
                    break@outer
                }
            }
        }
        assertNotNull(pairFound)
        val (p1, p2) = pairFound!!
        // Pick wave 1 + accumulate enough gold via chooseRelic / wave ticks? Reset gives >=140g
        // LUCKY_CAT (95) + KUNAI (40) = 135 <= 140 starting gold!
        val cat = engine.placeTower(TowerType.LUCKY_CAT, p1.first, p1.second)
        val kunai = engine.placeTower(TowerType.KUNAI, p2.first, p2.second)
        assertNotNull(cat)
        assertNotNull(kunai)

        val kunaiStats = engine.computeTowerStats(kunai!!)
        assertEquals(1, kunaiStats.stackedAuraSources)
        assertTrue(kunaiStats.critRate > 0.10f)
        assertTrue(kunaiStats.critDmg > 1.70f)
    }

    @Test
    fun `terrain tiles buff tower stats and mortar can hit at close range`() {
        val engine = createEngine(MapDefinitions.SUNNY_ORCHARD)
        engine.chooseRelic(engine.pendingRelicChoices.first())

        val highGroundPos = MapDefinitions.SUNNY_ORCHARD.terrainTiles.entries
            .first { it.value == TerrainTileKind.HIGH_GROUND }.key
        val placed = engine.placeTower(TowerType.KUNAI, highGroundPos.first, highGroundPos.second)
        assertNotNull(placed)
        val hgStats = engine.computeTowerStats(placed!!)
        assertEquals(TerrainTileKind.HIGH_GROUND, hgStats.terrainTile)
        assertTrue(hgStats.rangeTiles > TowerType.KUNAI.rangeTiles)
        assertTrue(hgStats.critRate >= 0.22f)

        // Mortar no longer has a dead zone, so it can cover leaks near the tower.
        assertEquals(0f, TowerType.METEOR_MORTAR.minRangeTiles, 0.01f)
        val mortar = TowerInstance(
            id = "m_test",
            type = TowerType.METEOR_MORTAR,
            gx = 5,
            gy = 2
        )
        val tooCloseMonster = Monster(
            id = 1L, kind = MonsterKind.NORMAL, wave = 1,
            progress = 1f, x = 5.5f, y = 3.0f, // distance 0.5 tiles < 1.65
            maxHp = 100.0, hp = 100.0, baseArmor = 0.0,
            speedTilesPerSec = 1f, goldReward = 5
        )
        val farMonster = Monster(
            id = 2L, kind = MonsterKind.NORMAL, wave = 1,
            progress = 5f, x = 8.0f, y = 2.5f, // distance 2.5 tiles in [1.65, 4.2]
            maxHp = 100.0, hp = 100.0, baseArmor = 0.0,
            speedTilesPerSec = 1f, goldReward = 5
        )
        engine.monsters.add(tooCloseMonster)
        engine.monsters.add(farMonster)

        val dClose = kotlin.math.hypot((tooCloseMonster.x - (mortar.gx + 0.5f)).toDouble(), (tooCloseMonster.y - (mortar.gy + 0.5f)).toDouble()).toFloat()
        val dFar = kotlin.math.hypot((farMonster.x - (mortar.gx + 0.5f)).toDouble(), (farMonster.y - (mortar.gy + 0.5f)).toDouble()).toFloat()
        assertTrue(dClose >= TowerType.METEOR_MORTAR.minRangeTiles && dClose <= TowerType.METEOR_MORTAR.rangeTiles)
        assertTrue(dFar >= TowerType.METEOR_MORTAR.minRangeTiles && dFar <= TowerType.METEOR_MORTAR.rangeTiles)
    }

    @Test
    fun `tower evolutions unlock earlier at lv4 and lv8`() {
        val tower = TowerInstance(id = "t1", type = TowerType.KUNAI, gx = 1, gy = 1, level = 3)
        assertEquals(0, tower.unlockedEvolutionCount())
        assertFalse(tower.canEvolveNow())

        tower.level = 4
        assertEquals(1, tower.unlockedEvolutionCount())
        assertTrue(tower.canEvolveNow())

        tower.level = 8
        assertEquals(2, tower.unlockedEvolutionCount())
        assertTrue(tower.canEvolveNow())
    }

    @Test
    fun `inferno difficulty delays shield monsters and shielded affix until later waves`() {
        assertEquals(6, GameEngine.shieldMonsterMinWave(DifficultyMode.STANDARD))
        assertEquals(12, GameEngine.shieldMonsterMinWave(DifficultyMode.INFERNO))
        assertEquals(12, GameEngine.typedShieldMinWave(DifficultyMode.INFERNO))
        assertEquals(14, GameEngine.trueShieldEliteMinWave(DifficultyMode.INFERNO))

        // Early INFERNO waves (1..12) must never roll MonsterAffix.SHIELDED
        for (w in 1..12) {
            repeat(80) {
                val rolled = MonsterAffix.rollForMonster(w, MonsterKind.ELITE, DifficultyMode.INFERNO)
                assertFalse("INFERNO wave $w should not roll SHIELDED affix", MonsterAffix.SHIELDED in rolled)
            }
        }
        // Standard still allows SHIELDED at wave 11+, INFERNO allows it at wave 13+
        val stdGotShield = (1..200).any {
            MonsterAffix.SHIELDED in MonsterAffix.rollForMonster(11, MonsterKind.ELITE, DifficultyMode.STANDARD)
        }
        val infGotShield = (1..200).any {
            MonsterAffix.SHIELDED in MonsterAffix.rollForMonster(13, MonsterKind.ELITE, DifficultyMode.INFERNO)
        }
        assertTrue("Expected STANDARD wave 11 to be able to roll SHIELDED affix", stdGotShield)
        assertTrue("Expected INFERNO wave 13 to be able to roll SHIELDED affix", infGotShield)
    }

    @Test
    fun `multi-boss chance activates after wave 40 and grows with wave count`() {
        val rng = Random(20261228)
        // Through wave 40: strictly 1 on boss waves and 0 on non-boss waves
        for (w in 1..40) {
            val expected = if (w % 10 == 0) 1 else 0
            repeat(30) {
                assertEquals("Unexpected boss count at wave $w", expected, GameEngine.rollWaveBossCount(w, rng))
            }
        }

        // After wave 40: average boss count rises with wave number on both boss & regular waves
        val trials = 1000
        val avg50 = (1..trials).sumOf { GameEngine.rollWaveBossCount(50, rng) }.toDouble() / trials
        val avg80 = (1..trials).sumOf { GameEngine.rollWaveBossCount(80, rng) }.toDouble() / trials
        val avg120 = (1..trials).sumOf { GameEngine.rollWaveBossCount(120, rng) }.toDouble() / trials
        assertTrue("Expected wave 50 avg > 1.0, got $avg50", avg50 > 1.0)
        assertTrue("Expected wave 80 avg ($avg80) > wave 50 avg ($avg50)", avg80 > avg50)
        assertTrue("Expected wave 120 avg ($avg120) > wave 80 avg ($avg80)", avg120 > avg80)

        val regAvg45 = (1..trials).sumOf { GameEngine.rollWaveBossCount(45, rng) }.toDouble() / trials
        val regAvg95 = (1..trials).sumOf { GameEngine.rollWaveBossCount(95, rng) }.toDouble() / trials
        assertTrue("Expected regular wave 45 to sometimes ambush with bosses, got $regAvg45", regAvg45 > 0.0)
        assertTrue("Expected regular wave 95 avg ($regAvg95) > wave 45 avg ($regAvg45)", regAvg95 > regAvg45)

        // Picked boss types are distinct up to BossType.entries.size
        val distinct4 = GameEngine.pickBossTypesForWave(80, 4, rng)
        assertEquals(4, distinct4.size)
        assertEquals(4, distinct4.toSet().size)
        assertEquals(BossType.forBossWave(80), distinct4.first())
    }

    @Test
    fun `simulated recharge catalog computes first-purchase double diamonds and vip tiers`() {
        assertEquals(6, SimulatedRechargeCatalog.PACKS.size)
        val firstPack = SimulatedRechargeCatalog.PACKS.first()
        assertEquals(600, firstPack.effectiveDiamonds(isFirstPurchase = false))
        assertEquals(1200, firstPack.effectiveDiamonds(isFirstPurchase = true))

        assertEquals(0, SimulatedRechargeCatalog.vipForYuan(0).level)
        assertEquals(1, SimulatedRechargeCatalog.vipForYuan(6).level)
        assertEquals(3, SimulatedRechargeCatalog.vipForYuan(128).level)
        assertEquals(6, SimulatedRechargeCatalog.vipForYuan(1500).level)
        assertNull(SimulatedRechargeCatalog.nextVipForYuan(1500))
    }

    @Test
    fun `gacha pool removes gold equipment and guarantees golden relics or high rarity skins on pity pull`() {
        assertEquals(40, GachaPool.PITY_LIMIT)
        assertEquals(40, CarrotOutfitGachaPool.PITY_LIMIT)
        assertEquals(0.10f, GachaPool.GOLDEN_RELIC_RATE, 0.001f)

        // Main pool mitama rolls must strictly be components (no random epic/mythic gold gear)
        repeat(100) {
            val res = GachaPool.rollOne(20, pityCount = 0, ownedSkins = emptySet(), permBuffLevels = emptyMap())
            if (res.kind == GachaItemKind.MITAMA && res.soul != null) {
                assertTrue("Main pool equipment must be a component", res.soul.set.isComponent)
            }
        }

        // 40th pull pity must produce Golden Relic or Epic/Mythic Skin
        repeat(30) {
            val pityMain = GachaPool.rollOne(20, pityCount = 39, ownedSkins = emptySet(), permBuffLevels = emptyMap())
            val mainHigh = (pityMain.kind == GachaItemKind.GOLDEN_RELIC) ||
                (pityMain.skinId?.rarity == TowerSkinRarity.EPIC || pityMain.skinId?.rarity == TowerSkinRarity.MYTHIC)
            assertTrue("Expected pity pull to guarantee golden relic or epic/mythic skin, got ${pityMain.kind}", mainHigh)

            val pityOutfit = CarrotOutfitGachaPool.rollOne(pityCount = 39, ownedIds = emptySet())
            val outfit = CarrotOutfitCatalog.findById(pityOutfit.carrotOutfitId!!)
            assertTrue(
                "Expected pity pull to guarantee EPIC/MYTHIC outfit",
                outfit.rarity == TowerSkinRarity.EPIC || outfit.rarity == TowerSkinRarity.MYTHIC
            )
        }
    }

    @Test
    fun `cosmetic salvage splits duplicates and owned cosmetics while protecting defaults`() {
        val baseProfile = PlayerProfileEntity(
            runeDust = 100,
            magatama = 500,
            activeCarrotOutfitId = "maid_1",
            unlockedCarrotOutfitsSerialized = "classic,maid_1,swim_1",
            carrotOutfitDuplicatesSerialized = "maid_1:2",
            activeSkinName = TowerSkinId.CRIMSON_LOTUS.name,
            unlockedSkinsSerialized = "${TowerSkinId.DEFAULT.name},${TowerSkinId.CRIMSON_LOTUS.name},${TowerSkinId.JADE_BAMBOO.name}",
            skinDuplicatesSerialized = "${TowerSkinId.JADE_BAMBOO.name}:1"
        )

        // Default cosmetics cannot be dismantled
        assertFalse(CosmeticSalvage.isCarrotOutfitSalvageable(baseProfile, CarrotOutfitCatalog.DEFAULT_ID))
        assertNull(CosmeticSalvage.salvageCarrotOutfit(baseProfile, CarrotOutfitCatalog.DEFAULT_ID, allowLastCopy = true))
        assertFalse(CosmeticSalvage.isTowerSkinSalvageable(baseProfile, TowerSkinId.DEFAULT))
        assertNull(CosmeticSalvage.salvageTowerSkin(baseProfile, TowerSkinId.DEFAULT, allowLastCopy = true))

        // Dismantling duplicate preserves ownership and reduces duplicate count
        val dupOutcome = CosmeticSalvage.salvageCarrotOutfit(baseProfile, "maid_1", allowLastCopy = true)!!
        assertEquals(1, dupOutcome.updatedProfile.carrotOutfitDuplicates()["maid_1"])
        assertTrue("maid_1" in dupOutcome.updatedProfile.unlockedCarrotOutfitIds())
        assertEquals("maid_1", dupOutcome.updatedProfile.activeCarrotOutfitId)
        assertFalse(dupOutcome.wasEquippedReset)

        // Dismantling last owned equipped outfit resets activeCarrotOutfitId back to "classic"
        val oneCopyEquipped = baseProfile.copy(carrotOutfitDuplicatesSerialized = "")
        val lastOutcome = CosmeticSalvage.salvageCarrotOutfit(oneCopyEquipped, "maid_1", allowLastCopy = true)!!
        assertEquals(CarrotOutfitCatalog.DEFAULT_ID, lastOutcome.updatedProfile.activeCarrotOutfitId)
        assertTrue(lastOutcome.wasEquippedReset)
        assertFalse("maid_1" in lastOutcome.updatedProfile.unlockedCarrotOutfitIds())
        val maidRarity = CarrotOutfitCatalog.findById("maid_1").rarity
        assertEquals(100 + maidRarity.salvageDust, lastOutcome.updatedProfile.runeDust)
        assertEquals(500 + maidRarity.salvageDiamonds, lastOutcome.updatedProfile.magatama)

        // Dismantling last owned equipped tower skin resets activeSkinName back to DEFAULT
        val noSkinDups = baseProfile.copy(skinDuplicatesSerialized = "")
        val skinOutcome = CosmeticSalvage.salvageTowerSkin(noSkinDups, TowerSkinId.CRIMSON_LOTUS, allowLastCopy = true)!!
        assertEquals(TowerSkinId.DEFAULT, skinOutcome.updatedProfile.activeSkin())
        assertTrue(skinOutcome.wasEquippedReset)
        assertFalse(TowerSkinId.CRIMSON_LOTUS in skinOutcome.updatedProfile.unlockedSkins())

        // Batch excess salvage preserves active + default + higher rarity cosmetics
        val batchOut = CosmeticSalvage.salvageExcessCarrotOutfits(baseProfile, TowerSkinRarity.RARE)
        assertNotNull(batchOut)
        assertEquals("maid_1", batchOut!!.updatedProfile.activeCarrotOutfitId)
        assertTrue(batchOut.updatedProfile.carrotOutfitDuplicates().isEmpty())
    }

    @Test
    fun `miracle nikki slotted mix and match dress up system assembles distinct pieces and decodes dynamically`() {
        // Catalogs contain extensive pieces across all 4 Miracle Nikki slots + Sets
        val hats = CarrotApparelCatalog.HATS
        val dresses = CarrotApparelCatalog.DRESSES
        val props = CarrotApparelCatalog.PROPS
        val auras = CarrotApparelCatalog.AURAS
        val sets = CarrotApparelCatalog.SETS

        assertTrue("Expected >= 100 hats, got ${hats.size}", hats.size >= 100)
        assertTrue("Expected >= 100 dresses, got ${dresses.size}", dresses.size >= 100)
        assertTrue("Expected >= 100 props, got ${props.size}", props.size >= 100)
        assertTrue("Expected 10 aura effects, got ${auras.size}", auras.size == 10)
        assertTrue("Expected 101 sets, got ${sets.size}", sets.size == 101)

        // Assembling a custom Miracle Nikki combination: e.g. Witch Hat + Maid Dress + Golden Carrot Prop + Sakura Aura
        val customMixId = CarrotApparelCatalog.createMixId(
            hatId = "hat_witch_1",
            dressId = "dress_maid_1",
            propId = "prop_golden_1",
            auraId = "aura_sakura"
        )
        assertEquals("mix:h=hat_witch_1:d=dress_maid_1:p=prop_golden_1:a=aura_sakura", customMixId)

        // Parse round-trip
        val parsed = CarrotApparelCatalog.parseMixId(customMixId)
        assertEquals("hat_witch_1", parsed.hatId)
        assertEquals("dress_maid_1", parsed.dressId)
        assertEquals("prop_golden_1", parsed.propId)
        assertEquals("aura_sakura", parsed.auraId)

        // Dynamic decoding via CarrotOutfitCatalog.findById
        val assembledOutfit = CarrotOutfitCatalog.findById(customMixId)
        assertEquals(customMixId, assembledOutfit.id)
        assertEquals(CarrotAuraStyle.SAKURA, assembledOutfit.auraStyle)
        assertTrue("Assembled outfit name should indicate custom mix", assembledOutfit.name.contains("混搭"))
        assertTrue("Assembled outfit should have sparkles due to rare pieces", assembledOutfit.hasSparkle)

        // Owning a set unlocks all its individual pieces
        val ownedSets = setOf("maid_1")
        assertTrue(CarrotApparelCatalog.isItemUnlocked(ownedSets, "hat_maid_1"))
        assertTrue(CarrotApparelCatalog.isItemUnlocked(ownedSets, "dress_maid_1"))
        assertTrue(CarrotApparelCatalog.isItemUnlocked(ownedSets, "prop_maid_1"))
        assertTrue(CarrotApparelCatalog.isItemUnlocked(ownedSets, "aura_sparkle"))
        assertFalse(CarrotApparelCatalog.isItemUnlocked(ownedSets, "hat_witch_1"))
    }

    @Test
    fun `grand apparel mix gacha pool drops hats dresses props auras and sets with 40 pity guarantee`() {
        val sampleRolls = 500
        val rolledCategories = mutableSetOf<ApparelCategory>()

        repeat(sampleRolls) {
            val result = CarrotOutfitGachaPool.rollOne(pityCount = 0, ownedIds = emptySet())
            val droppedId = result.carrotOutfitId!!
            val apparelItem = CarrotApparelCatalog.findItem(droppedId)
            assertNotNull("Rolled item $droppedId must exist in apparel catalog", apparelItem)
            val cat: ApparelCategory = apparelItem!!.category
            rolledCategories.add(cat)
        }

        // Over 500 rolls, all categories (HAT, DRESS, PROP, AURA, SET) should drop
        assertTrue("HAT should drop in grand mix pool", ApparelCategory.HAT in rolledCategories)
        assertTrue("DRESS should drop in grand mix pool", ApparelCategory.DRESS in rolledCategories)
        assertTrue("PROP should drop in grand mix pool", ApparelCategory.PROP in rolledCategories)
        assertTrue("AURA should drop in grand mix pool", ApparelCategory.AURA in rolledCategories)
        assertTrue("SET should drop in grand mix pool", ApparelCategory.SET in rolledCategories)

        // 40th pull pity guarantee drops an EPIC or MYTHIC piece
        repeat(20) {
            val pityRoll = CarrotOutfitGachaPool.rollOne(pityCount = 39, ownedIds = emptySet())
            val item = CarrotApparelCatalog.findItem(pityRoll.carrotOutfitId!!)!!
            assertTrue("Pity item must be EPIC or MYTHIC, got ${item.rarity}",
                item.rarity == TowerSkinRarity.EPIC || item.rarity == TowerSkinRarity.MYTHIC
            )
        }
    }

    @Test
    fun `dismantling slotted apparel piece in active mix resets only that slot to classic`() {
        val mixId = CarrotApparelCatalog.createMixId(
            hatId = "hat_witch_1",
            dressId = "dress_maid_1",
            propId = "prop_golden_1",
            auraId = "aura_sakura"
        )
        val profile = PlayerProfileEntity(
            runeDust = 0,
            magatama = 0,
            activeCarrotOutfitId = mixId,
            unlockedCarrotOutfitsSerialized = "classic,hat_witch_1,dress_maid_1,prop_golden_1,aura_sakura",
            carrotOutfitDuplicatesSerialized = ""
        )

        // Dismantling hat_witch_1 only resets the hat slot to classic_hat, keeping dress, prop, aura
        val salvageOutcome = CosmeticSalvage.salvageCarrotOutfit(profile, "hat_witch_1", allowLastCopy = true)
        assertNotNull(salvageOutcome)
        val newMix = salvageOutcome!!.updatedProfile.activeCarrotOutfitId
        val parsed = CarrotApparelCatalog.parseMixId(newMix)
        assertEquals(CarrotApparelCatalog.DEFAULT_HAT_ID, parsed.hatId)
        assertEquals("dress_maid_1", parsed.dressId)
        assertEquals("prop_golden_1", parsed.propId)
        assertEquals("aura_sakura", parsed.auraId)
        assertTrue(salvageOutcome.wasEquippedReset)
    }
}

