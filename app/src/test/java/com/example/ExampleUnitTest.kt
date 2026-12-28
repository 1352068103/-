package com.example

import com.example.game.BalanceFormulas
import com.example.game.DifficultyMode
import com.example.game.GameEngine
import com.example.game.GameStatus
import com.example.game.MapDefinitions
import com.example.game.MitamaSet
import com.example.game.Monster
import com.example.game.MonsterKind
import com.example.game.RelicCatalog
import com.example.game.RelicRarity
import com.example.game.TerrainTileKind
import com.example.game.TowerInstance
import com.example.game.TowerType
import com.example.game.survival.CreatureKind
import com.example.game.survival.DayPhase
import com.example.game.survival.HousePieceType
import com.example.game.survival.HouseTile
import com.example.game.survival.RoguelikeBoonCatalog
import com.example.game.survival.SurvivalArsenalCatalog
import com.example.game.survival.SurvivalBiome
import com.example.game.survival.SurvivalCreature
import com.example.game.survival.SurvivalEngine
import com.example.game.survival.SurvivalItemType
import com.example.game.survival.SurvivalRecipeCatalog
import com.example.game.survival.SurvivalWorldGenerator
import com.example.game.survival.TerrariaHousingSolver
import com.example.game.survival.TerrariaNpcKind
import com.example.game.survival.WorldObject
import com.example.game.survival.WorldObjectKind
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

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
    fun `relic catalog has 21 relics and wave 1 excludes cursed pacts`() {
        assertEquals(21, RelicCatalog.ALL.size)
        assertEquals(3, RelicCatalog.ALL.count { it.rarity == RelicRarity.CURSED })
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
    fun `terrain tiles buff tower stats and mortar has close-range blind spot`() {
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

        // Mortar has 1.65 tile blind spot
        assertEquals(1.65f, TowerType.METEOR_MORTAR.minRangeTiles, 0.01f)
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
        assertTrue(dClose < TowerType.METEOR_MORTAR.minRangeTiles)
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
    fun `survival engine snapshot updates with movement vitals and crafting`() {
        val engine = SurvivalEngine()
        val s0 = engine.snapshot()
        assertEquals(1, s0.daysSurvived)
        assertTrue(s0.worldObjects.any { it.kind == WorldObjectKind.CAMPFIRE })

        engine.setMoveInput(1f, 0f)
        repeat(10) { engine.update(0.05f) }
        val s1 = engine.snapshot()
        assertTrue(s1.frameVersion > s0.frameVersion)
        assertTrue(s1.playerX > s0.playerX)
        assertTrue(s1.hunger < s0.hunger)

        // Starter inventory has 2 Twigs & 2 Grass -> craft Torch
        val torchRecipe = SurvivalRecipeCatalog.ALL_RECIPES.first { it.id == "craft_torch" }
        assertTrue(engine.craft(torchRecipe))
        val s2 = engine.snapshot()
        assertEquals(SurvivalItemType.TORCH, s2.equippedLight)
        assertTrue(s2.torchFuelSec > 0f)

        // Cook starter carrot near starter campfire
        val fire = s2.worldObjects.first { it.kind == WorldObjectKind.CAMPFIRE }
        val distToFire = kotlin.math.hypot((fire.x - s2.playerX).toDouble(), (fire.y - s2.playerY).toDouble())
        if (distToFire < 2.6) {
            val cookCarrot = SurvivalRecipeCatalog.ALL_RECIPES.first { it.id == "cook_carrot" }
            assertTrue(engine.craft(cookCarrot))
            assertTrue(engine.snapshot().inventory.any { it.item == SurvivalItemType.ROASTED_CARROT })
        }
    }

    @Test
    fun `survival tooth traps ember burn bramble stun tesla chain and deerclops all trigger`() {
        val engine = SurvivalEngine()
        // Activate ember_soul, bramble_thorns, tesla_coil, iron_stomach
        engine.chooseBoon(RoguelikeBoonCatalog.ALL_BOONS.first { it.id == "ember_soul" })
        engine.chooseBoon(RoguelikeBoonCatalog.ALL_BOONS.first { it.id == "bramble_thorns" })
        engine.chooseBoon(RoguelikeBoonCatalog.ALL_BOONS.first { it.id == "tesla_coil" })
        engine.chooseBoon(RoguelikeBoonCatalog.ALL_BOONS.first { it.id == "iron_stomach" })
        assertEquals(140f, engine.maxHunger, 0.01f)

        // 1. Tooth trap triggers against nearby hound
        engine.worldObjects.add(WorldObject(id = 9001L, kind = WorldObjectKind.TOOTH_TRAP, x = 10f, y = 10f))
        val trappedHound = SurvivalCreature(id = 9002L, kind = CreatureKind.HOUND, x = 10.2f, y = 10.1f, hp = 200f)
        engine.creatures.add(trappedHound)
        engine.update(0.05f)
        assertTrue(trappedHound.hp < 200f)
        assertTrue(trappedHound.stunTimer > 0f)

        // 2. Ember soul ignites melee target
        val meleeHound = SurvivalCreature(
            id = 9003L,
            kind = CreatureKind.HOUND,
            x = engine.playerX + 0.5f,
            y = engine.playerY,
            hp = 120f
        )
        engine.creatures.add(meleeHound)
        engine.attackEnemies()
        assertTrue(meleeHound.burnTimer > 0f)
        // Melee hound bites back -> Bramble thorns reflects + stuns
        meleeHound.x = engine.playerX + 0.3f
        meleeHound.attackTimer = 0f
        engine.update(0.05f)
        assertTrue(meleeHound.stunTimer > 0f)

        // 3. Tesla turret fires chain lightning
        engine.worldObjects.add(WorldObject(id = 9004L, kind = WorldObjectKind.SURVIVAL_TURRET, x = 22f, y = 15f))
        val h1 = SurvivalCreature(id = 9005L, kind = CreatureKind.HOUND, x = 23f, y = 15f, hp = 100f)
        val h2 = SurvivalCreature(id = 9006L, kind = CreatureKind.HOUND, x = 24f, y = 15f, hp = 100f)
        engine.creatures.add(h1)
        engine.creatures.add(h2)
        engine.update(0.05f)
        assertTrue(h1.hp < 100f)
        assertTrue(h2.hp < 100f)
        assertTrue(engine.lightningBeams.isNotEmpty())

        // 4. Remove synthetic test hounds & advance into Day 3 night -> Deerclops spawns
        engine.creatures.removeAll { it.id in 9000L..9010L }
        engine.houndWaveTimer = 999f
        val starterFire = engine.worldObjects.firstOrNull { it.kind == WorldObjectKind.CAMPFIRE }
        assertNotNull(starterFire)
        repeat(2) {
            var guard = 0
            while (engine.pendingBoonChoices.isEmpty() && guard < 1000) {
                starterFire?.fuelTimeSec = 120f
                engine.houndWaveTimer = 999f
                if (engine.hunger < 50f) {
                    engine.useItemFromInventory(SurvivalItemType.RAW_CARROT)
                }
                engine.update(0.1f)
                guard++
            }
            assertFalse("Player died before daybreak: ${engine.gameOverReason}", engine.isGameOver)
            assertTrue("Did not reach daybreak within 100s", engine.pendingBoonChoices.isNotEmpty())
            engine.chooseBoon(engine.pendingBoonChoices.first())
        }
        assertEquals(3, engine.daysSurvived)
        var nightGuard = 0
        while (engine.currentPhase != DayPhase.NIGHT && nightGuard < 700) {
            starterFire?.fuelTimeSec = 120f
            engine.houndWaveTimer = 999f
            engine.update(0.1f)
            nightGuard++
        }
        assertFalse("Player died before Day 3 night: ${engine.gameOverReason}", engine.isGameOver)
        engine.update(0.1f)
        assertTrue(engine.creatures.any { it.kind == CreatureKind.DEERCLOPS_BOSS })
    }

    @Test
    fun `terraria quick cottage and housing validation spawns npcs and blocks hounds`() {
        val engine = SurvivalEngine()
        assertTrue(engine.buildQuickCottage())
        val snap = engine.snapshot()
        assertEquals(1, snap.validHouses.size)
        assertTrue(snap.isIndoors)
        assertEquals(1, snap.npcs.size)
        assertEquals(TerrariaNpcKind.GUIDE, snap.npcs.first().kind)
        assertTrue(engine.checkHousing().startsWith("✅"))

        // Hound outside wall is blocked by perimeter walls & attacks wall instead of walking through
        val house = snap.validHouses.first()
        val sampleInterior = house.interiorTiles.first()
        val outsideWallY = house.interiorTiles.minOf { it.second } - 1
        val hound = SurvivalCreature(
            id = 9100L,
            kind = CreatureKind.HOUND,
            x = sampleInterior.first + 0.5f,
            y = outsideWallY - 0.1f
        )
        engine.creatures.add(hound)
        val wallBefore = engine.houseWalls[sampleInterior.first to outsideWallY]?.hp ?: 0f
        repeat(15) { engine.update(0.1f) }
        val wallAfter = engine.houseWalls[sampleInterior.first to outsideWallY]?.hp ?: 0f
        assertTrue("Hound should be blocked by wall or attacking it", hound.y < sampleInterior.second || wallAfter < wallBefore)

        // Manual placement test: missing torch/furniture diagnostic works
        engine.resetGame()
        engine.toggleBuildMode(true)
        val bx = engine.playerX.toInt() - 6
        val by = engine.playerY.toInt() - 6
        // Build 4x4 room manually on dry forest land
        engine.selectHousePiece(HousePieceType.WOOD_WALL)
        for (x in bx..(bx + 3)) {
            for (y in by..(by + 3)) {
                if (x == bx || x == bx + 3 || y == by || y == by + 3) {
                    if (x == bx + 1 && y == by + 3) continue
                    engine.interactHouseTile(x, y)
                }
            }
        }
        engine.selectHousePiece(HousePieceType.WOOD_DOOR)
        engine.interactHouseTile(bx + 1, by + 3)
        val incompleteCheck = engine.checkHousing()
        assertTrue(incompleteCheck.startsWith("❌"))
    }

    @Test
    fun `survival 96x64 continent has all 9 real-world biomes 5 boss altars fog bridges and obsidian housing`() {
        val map = SurvivalWorldGenerator.generate(96, 64, seed = 2026)
        assertEquals(96, map.width)
        assertEquals(64, map.height)
        val uniqueBiomes = map.biomes.toSet()
        for (expected in SurvivalBiome.entries) {
            assertTrue("Missing biome $expected in continent", expected in uniqueBiomes)
        }
        assertEquals(5, map.landmarks.size)

        // Fog of war increases exploredPercent as player explores
        assertEquals(0, map.exploredPercent())
        map.revealAround(48f, 32f, 10)
        val pct1 = map.exploredPercent()
        assertTrue("Expected explored > 0 after reveal", pct1 > 0)
        map.revealAround(20f, 18f, 12)
        assertTrue("Expected explored to grow", map.exploredPercent() > pct1)

        // SurvivalEngine spawns all 5 bosses and their altars
        val engine = SurvivalEngine()
        val bossAltars = engine.worldObjects.filter { it.kind == WorldObjectKind.BOSS_ALTAR }
        assertEquals(5, bossAltars.size)
        val expectedBosses = setOf(
            CreatureKind.TREEGUARD_BOSS,
            CreatureKind.DEERCLOPS_BOSS,
            CreatureKind.SAND_TITAN_BOSS,
            CreatureKind.SWAMP_HYDRA_BOSS,
            CreatureKind.MAGMA_LORD_BOSS
        )
        val spawnedBosses = engine.creatures.filter { it.kind.isBoss }.map { it.kind }.toSet()
        assertEquals(expectedBosses, spawnedBosses)

        // WOOD_FLOOR bridge unlocks movement over OCEAN
        val oceanTile = (0 until map.width).flatMap { gx ->
            (0 until map.height).map { gy -> gx to gy }
        }.first { (gx, gy) -> map.biomeAt(gx, gy) == SurvivalBiome.OCEAN }
        engine.houseWalls[oceanTile] = HouseTile(oceanTile.first, oceanTile.second, HousePieceType.WOOD_FLOOR)
        assertTrue(engine.houseWalls[oceanTile]?.piece?.isBridge == true)

        // OBSIDIAN_WALL counts as valid Terraria house perimeter barrier
        val walls = mutableMapOf<Pair<Int, Int>, HouseTile>()
        val backwalls = mutableSetOf<Pair<Int, Int>>()
        for (x in 10..14) {
            for (y in 10..13) {
                if (x == 10 || x == 14 || y == 10 || y == 13) {
                    val piece = if (x == 12 && y == 13) HousePieceType.WOOD_DOOR else HousePieceType.OBSIDIAN_WALL
                    walls[x to y] = HouseTile(x, y, piece)
                } else {
                    backwalls.add(x to y)
                }
            }
        }
        walls[11 to 11] = HouseTile(11, 11, HousePieceType.WALL_TORCH)
        walls[12 to 11] = HouseTile(12, 11, HousePieceType.FURNITURE_SET)
        val result = TerrariaHousingSolver.recompute(96, 64, walls, backwalls, emptyList())
        assertTrue("Expected obsidian house to be valid", result.houses.isNotEmpty())
    }

    @Test
    fun `survival mode supports all 14 main-mode weapons tower deployment and mitama equipment`() {
        val engine = SurvivalEngine()
        // Place a hostile hound at 5 tiles away (beyond melee reach, inside TD weapon range)
        val hound = SurvivalCreature(
            id = 99999L,
            kind = CreatureKind.HOUND,
            x = engine.playerX + 5.0f,
            y = engine.playerY,
            hp = 400f
        )
        engine.creatures.add(hound)

        // Equip main-mode Rocket Launcher (METEOR_MORTAR) and verify ranged projectile launches
        engine.equipTowerWeapon(TowerType.METEOR_MORTAR)
        val attackMsg = engine.attackEnemies()
        assertTrue("Expected rocket launcher hit message, got: $attackMsg", attackMsg.contains("火箭炮"))
        assertTrue("Expected rocket projectile spawned", engine.turretProjectiles.any { it.isRocket })

        // Switch to Lightning Pillar (LIGHTNING_PILLAR) after cooldown finishes and verify chain beam spawns
        repeat(10) { engine.update(0.1f) }
        engine.equipTowerWeapon(TowerType.LIGHTNING_PILLAR)
        val beamMsg = engine.attackEnemies()
        assertTrue("Expected lightning hit message, got: $beamMsg", beamMsg.contains("闪电球"))
        assertTrue("Expected lightning beam spawned", engine.lightningBeams.isNotEmpty())

        // Equip a real main-mode MitamaSoul (Sunfire Aura + Infinity Edge) and verify stats apply
        val infinityEdge = SurvivalArsenalCatalog.createForgedSoul(MitamaSet.INFINITY_EDGE, 10L)
        val sunfire = SurvivalArsenalCatalog.createForgedSoul(MitamaSet.SUNFIRE_AURA, 11L)
        assertTrue(engine.equipMitamaSoul(infinityEdge))
        assertTrue(engine.equipMitamaSoul(sunfire))
        val snap = engine.snapshot()
        assertEquals(2, snap.equippedMitama.size)
        assertTrue("Expected ATK% bonus from equipped Mitama", snap.gearStats.atkPct > 0f)
        assertTrue("Expected defense bonus from Sunfire Aura", snap.gearStats.defenseBonus > 0f)

        // Deploy a classic KUNAI (瓶子炮) tower using starter logs & flint
        assertTrue("Starter kit should allow deploying 瓶子炮", engine.deployClassicTower(TowerType.KUNAI))
        assertEquals(1, engine.deployedTowers.size)
        assertEquals(TowerType.KUNAI, engine.deployedTowers.first().type)

        // Verify all 14 buildable TowerTypes have deploy costs, damage, and range configured
        assertEquals(14, TowerType.BUILDABLE.size)
        TowerType.BUILDABLE.forEach { t ->
            assertTrue("Missing deploy cost for $t", SurvivalArsenalCatalog.deployCostFor(t).isNotEmpty())
            assertTrue("Invalid damage for $t", SurvivalArsenalCatalog.handheldDamageFor(t) > 0f)
            assertTrue("Invalid range for $t", SurvivalArsenalCatalog.handheldRangeFor(t) >= 4f)
        }
    }
}

