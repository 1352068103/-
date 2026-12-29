package com.example.game

object MapDefinitions {

    private fun buildPath(waypoints: List<Pair<Int, Int>>): List<Pair<Int, Int>> {
        val result = mutableListOf<Pair<Int, Int>>()
        for (i in 0 until waypoints.lastIndex) {
            val (x1, y1) = waypoints[i]
            val (x2, y2) = waypoints[i + 1]
            val dx = x2.compareTo(x1)
            val dy = y2.compareTo(y1)
            var cx = x1
            var cy = y1
            if (result.isEmpty()) result.add(cx to cy)
            while (cx != x2 || cy != y2) {
                if (cx != x2) cx += dx else cy += dy
                result.add(cx to cy)
            }
        }
        return result
    }

    /**
     * Map 1: 「阳光果园」 (22x7)
     * 特色：上下双路错层编织，右侧共享短终点段，中央保留建塔区
     */
    val SUNNY_ORCHARD: GameMapDef = run {
        val cols = 22
        val rows = 7
        val northRoute = buildPath(
            listOf(0 to 1, 5 to 1, 5 to 0, 11 to 0, 11 to 2, 17 to 2, 17 to 3, 21 to 3)
        )
        val southRoute = buildPath(
            listOf(0 to 5, 4 to 5, 4 to 6, 10 to 6, 10 to 4, 16 to 4, 16 to 3, 17 to 3, 21 to 3)
        )
        val paths = listOf(northRoute, southRoute)
        val pathSet = paths.flatten().toSet()

        val water = setOf(
            0 to 3, 1 to 3, 20 to 0, 21 to 0, 20 to 6, 21 to 6
        ).filterNot { it in pathSet }.toSet()

        val trees = setOf(
            0 to 0, 2 to 0, 19 to 1, 19 to 5, 21 to 1, 21 to 5
        ).filterNot { it in pathSet || it in water }.toSet()

        val obstacles = listOf(
            Triple(5, 3, ObstacleKind.GOLDEN_CHEST),
            Triple(6, 3, ObstacleKind.SHRINE_SEAL),
            Triple(8, 3, ObstacleKind.GOLDEN_CHEST),
            Triple(9, 3, ObstacleKind.STONE_LANTERN),
            Triple(11, 3, ObstacleKind.GOLDEN_CHEST),
            Triple(12, 3, ObstacleKind.SHRINE_SEAL),
            Triple(14, 3, ObstacleKind.GOLDEN_CHEST),
            Triple(15, 3, ObstacleKind.BAMBOO_CLUMP),
            Triple(5, 0, ObstacleKind.GOLDEN_CHEST),
            Triple(8, 0, ObstacleKind.GOLDEN_CHEST),
            Triple(11, 0, ObstacleKind.MOSS_ROCK),
            Triple(15, 0, ObstacleKind.GOLDEN_CHEST),
            Triple(5, 6, ObstacleKind.GOLDEN_CHEST),
            Triple(9, 6, ObstacleKind.GOLDEN_CHEST),
            Triple(12, 6, ObstacleKind.STONE_LANTERN),
            Triple(15, 6, ObstacleKind.GOLDEN_CHEST),
            Triple(2, 3, ObstacleKind.SHRINE_SEAL),
            Triple(17, 1, ObstacleKind.GOLDEN_CHEST)
        )
            .distinctBy { it.first to it.second }
            .filter { (x, y, _) -> (x to y) !in pathSet && (x to y) !in water && (x to y) !in trees }

        val obstacleSet = obstacles.map { it.first to it.second }.toSet()

        val conveyors = buildMap {
            listOf(1 to 1, 2 to 1, 1 to 5, 2 to 5).forEach {
                if (it in pathSet) put(it, ConveyorKind.BOOST)
            }
            listOf(14 to 2, 15 to 2, 13 to 4, 14 to 4).forEach {
                if (it in pathSet) put(it, ConveyorKind.REVERSE)
            }
        }

        val terrainTiles = mapOf(
            (5 to 2) to TerrainTileKind.HIGH_GROUND,
            (11 to 4) to TerrainTileKind.MANA_NEXUS,
            (14 to 2) to TerrainTileKind.GOLD_VEIN,
            (8 to 4) to TerrainTileKind.HIGH_GROUND
        ).filterKeys { it !in pathSet && it !in water && it !in trees && it !in obstacleSet }

        val hiddenTerrainTiles = mapOf(
            (6 to 3) to TerrainTileKind.MANA_NEXUS,
            (12 to 3) to TerrainTileKind.VOLCANO_FORGE,
            (2 to 3) to TerrainTileKind.GOLD_VEIN,
            (9 to 3) to TerrainTileKind.HIGH_GROUND
        ).filterKeys { it in obstacleSet }

        GameMapDef(
            id = "sakura_garden",
            name = "阳光果园",
            subtitle = "双路错层编织 · 右侧汇流守萝卜",
            mechanicTag = "🏔️ 双路错层夹击 · 中段留出建塔火力区",
            cols = cols,
            rows = rows,
            paths = paths,
            waterTiles = water,
            decorTrees = trees,
            obstacles = obstacles,
            theme = MapTheme.ORCHARD,
            conveyorTiles = conveyors,
            terrainTiles = terrainTiles,
            hiddenTerrainTiles = hiddenTerrainTiles
        )
    }

    /**
     * Map 2: 「黄金沙洲」 (23x7)
     * 特色：东西双翼错位绕行，中央短汇流
     */
    val GOLDEN_DESERT: GameMapDef = run {
        val cols = 23
        val rows = 7
        val westPincer = buildPath(
            listOf(0 to 1, 5 to 1, 5 to 3, 9 to 3, 9 to 1, 13 to 1, 13 to 3, 11 to 3)
        )
        val eastPincer = buildPath(
            listOf(22 to 5, 17 to 5, 17 to 3, 14 to 3, 14 to 5, 10 to 5, 10 to 3, 11 to 3)
        )
        val paths = listOf(westPincer, eastPincer)
        val pathSet = paths.flatten().toSet()

        val water = setOf(
            10 to 3, 12 to 3, 0 to 6, 22 to 0
        ).filterNot { it in pathSet }.toSet()

        val trees = setOf(
            0 to 3, 0 to 5, 22 to 1, 22 to 3, 11 to 0, 11 to 6
        ).filterNot { it in pathSet || it in water }.toSet()

        val obstacles = listOf(
            Triple(4, 1, ObstacleKind.GOLDEN_CHEST),
            Triple(6, 1, ObstacleKind.STONE_LANTERN),
            Triple(4, 4, ObstacleKind.GOLDEN_CHEST),
            Triple(6, 4, ObstacleKind.SHRINE_SEAL),
            Triple(5, 3, ObstacleKind.GOLDEN_CHEST),
            Triple(7, 3, ObstacleKind.BAMBOO_CLUMP),
            Triple(3, 5, ObstacleKind.GOLDEN_CHEST),
            Triple(10, 1, ObstacleKind.SHRINE_SEAL),
            Triple(12, 5, ObstacleKind.SHRINE_SEAL),
            Triple(16, 2, ObstacleKind.SHRINE_SEAL),
            Triple(18, 2, ObstacleKind.GOLDEN_CHEST),
            Triple(15, 3, ObstacleKind.BAMBOO_CLUMP),
            Triple(17, 3, ObstacleKind.GOLDEN_CHEST),
            Triple(16, 5, ObstacleKind.STONE_LANTERN),
            Triple(18, 5, ObstacleKind.GOLDEN_CHEST),
            Triple(19, 1, ObstacleKind.GOLDEN_CHEST),
            Triple(10, 5, ObstacleKind.MOSS_ROCK),
            Triple(12, 1, ObstacleKind.MOSS_ROCK)
        )
            .distinctBy { it.first to it.second }
            .filter { (x, y, _) -> (x to y) !in pathSet && (x to y) !in water && (x to y) !in trees }

        val obstacleSet = obstacles.map { it.first to it.second }.toSet()

        val conveyors = buildMap {
            listOf(2 to 1, 3 to 1, 19 to 5, 18 to 5).forEach {
                if (it in pathSet) put(it, ConveyorKind.BOOST)
            }
            listOf(7 to 3, 8 to 3, 15 to 3, 16 to 3).forEach {
                if (it in pathSet) put(it, ConveyorKind.REVERSE)
            }
        }

        // Keep these four strategic tiles in the open pockets beside both routes.
        // The previous coordinates landed on route tiles and were filtered out,
        // leaving this map without any visible terrain bonuses.
        val terrainTiles = mapOf(
            (6 to 2) to TerrainTileKind.GOLD_VEIN,
            (7 to 2) to TerrainTileKind.HIGH_GROUND,
            (15 to 2) to TerrainTileKind.HIGH_GROUND,
            (16 to 2) to TerrainTileKind.GOLD_VEIN
        ).filterKeys { it !in pathSet && it !in water && it !in trees && it !in obstacleSet }

        val hiddenTerrainTiles = mapOf(
            (10 to 1) to TerrainTileKind.VOLCANO_FORGE,
            (12 to 5) to TerrainTileKind.VOLCANO_FORGE,
            (6 to 4) to TerrainTileKind.MANA_NEXUS,
            (16 to 2) to TerrainTileKind.MANA_NEXUS
        ).filterKeys { it in obstacleSet }

        GameMapDef(
            id = "golden_desert",
            name = "黄金沙洲",
            subtitle = "双翼回环夹击 · 中央矿脉争夺战",
            mechanicTag = "🪙 双侧错位绕行 · 金矿高地控制中段",
            cols = cols,
            rows = rows,
            paths = paths,
            waterTiles = water,
            decorTrees = trees,
            obstacles = obstacles,
            theme = MapTheme.DESERT,
            conveyorTiles = conveyors,
            terrainTiles = terrainTiles,
            hiddenTerrainTiles = hiddenTerrainTiles
        )
    }

    /**
     * Map 3: 「冰晶雪谷」 (23x7)
     * 特色：北、中、南三路独立推进，最右侧汇入终点
     */
    val FROST_VALLEY: GameMapDef = run {
        val cols = 23
        val rows = 7
        val northRoute = buildPath(
            listOf(3 to 0, 3 to 1, 8 to 1, 8 to 0, 14 to 0, 14 to 2, 19 to 2, 19 to 3, 21 to 3)
        )
        val westRoute = buildPath(
            listOf(0 to 3, 5 to 3, 5 to 5, 11 to 5, 11 to 3, 16 to 3, 16 to 4, 21 to 4, 21 to 3)
        )
        val southRoute = buildPath(
            listOf(2 to 6, 2 to 4, 4 to 4, 4 to 6, 12 to 6, 12 to 5, 17 to 5, 22 to 5, 22 to 3, 21 to 3)
        )
        val paths = listOf(northRoute, westRoute, southRoute)
        val pathSet = paths.flatten().toSet()

        val water = setOf(
            0 to 0, 0 to 6, 17 to 3, 22 to 0, 22 to 6
        ).filterNot { it in pathSet }.toSet()

        val trees = setOf(
            1 to 0, 1 to 6, 13 to 0, 14 to 6, 22 to 1, 22 to 5
        ).filterNot { it in pathSet || it in water }.toSet()

        val obstacles = listOf(
            Triple(5, 1, ObstacleKind.GOLDEN_CHEST),
            Triple(6, 1, ObstacleKind.SHRINE_SEAL),
            Triple(10, 1, ObstacleKind.GOLDEN_CHEST),
            Triple(11, 2, ObstacleKind.STONE_LANTERN),
            Triple(2, 2, ObstacleKind.GOLDEN_CHEST),
            Triple(2, 4, ObstacleKind.MOSS_ROCK),
            Triple(7, 3, ObstacleKind.GOLDEN_CHEST),
            Triple(10, 4, ObstacleKind.SHRINE_SEAL),
            Triple(11, 4, ObstacleKind.GOLDEN_CHEST),
            Triple(5, 6, ObstacleKind.GOLDEN_CHEST),
            Triple(9, 5, ObstacleKind.BAMBOO_CLUMP),
            Triple(14, 1, ObstacleKind.GOLDEN_CHEST),
            Triple(17, 2, ObstacleKind.SHRINE_SEAL),
            Triple(17, 4, ObstacleKind.GOLDEN_CHEST),
            Triple(16, 5, ObstacleKind.GOLDEN_CHEST),
            Triple(20, 2, ObstacleKind.STONE_LANTERN),
            Triple(20, 4, ObstacleKind.GOLDEN_CHEST)
        )
            .distinctBy { it.first to it.second }
            .filter { (x, y, _) -> (x to y) !in pathSet && (x to y) !in water && (x to y) !in trees }

        val obstacleSet = obstacles.map { it.first to it.second }.toSet()

        val conveyors = buildMap {
            listOf(5 to 1, 6 to 1, 6 to 6, 7 to 6).forEach {
                if (it in pathSet) put(it, ConveyorKind.BOOST)
            }
            listOf(15 to 3, 16 to 3, 18 to 3, 19 to 3).forEach {
                if (it in pathSet) put(it, ConveyorKind.REVERSE)
            }
        }

        val terrainTiles = mapOf(
            (13 to 2) to TerrainTileKind.MANA_NEXUS,
            (13 to 4) to TerrainTileKind.MANA_NEXUS,
            (14 to 4) to TerrainTileKind.HIGH_GROUND,
            (18 to 3) to TerrainTileKind.HIGH_GROUND
        ).filterKeys { it !in pathSet && it !in water && it !in trees && it !in obstacleSet }

        val hiddenTerrainTiles = mapOf(
            (6 to 1) to TerrainTileKind.HIGH_GROUND,
            (10 to 4) to TerrainTileKind.VOLCANO_FORGE,
            (17 to 2) to TerrainTileKind.GOLD_VEIN,
            (11 to 2) to TerrainTileKind.MANA_NEXUS
        ).filterKeys { it in obstacleSet }

        GameMapDef(
            id = "frost_valley",
            name = "冰晶雪谷",
            subtitle = "三路分层推进 · 末段汇入冰晶关口",
            mechanicTag = "🔮 三路各自成线 · 共享末段形成终极火力区",
            cols = cols,
            rows = rows,
            paths = paths,
            waterTiles = water,
            decorTrees = trees,
            obstacles = obstacles,
            theme = MapTheme.SNOW,
            conveyorTiles = conveyors,
            terrainTiles = terrainTiles,
            hiddenTerrainTiles = hiddenTerrainTiles
        )
    }

    /**
     * Map 4: 「樱花秘境」 (22x7)
     * 特色：单线长折返，交替经过上层与下层火力走廊
     */
    val SAKURA_SANCTUARY: GameMapDef = run {
        val cols = 22
        val rows = 7
        val spiralRoute = buildPath(
            listOf(0 to 3, 4 to 3, 4 to 0, 10 to 0, 10 to 2, 6 to 2, 6 to 5, 12 to 5, 12 to 3, 17 to 3, 17 to 6, 21 to 6)
        )
        val paths = listOf(spiralRoute)
        val pathSet = paths.flatten().toSet()

        val water = setOf(
            0 to 3, 0 to 4, 21 to 2, 21 to 3, 13 to 3, 14 to 3
        ).filterNot { it in pathSet }.toSet()

        val trees = setOf(
            0 to 0, 0 to 6, 21 to 0, 21 to 6, 1 to 5, 20 to 1
        ).filterNot { it in pathSet || it in water }.toSet()

        val obstacles = listOf(
            Triple(5, 1, ObstacleKind.GOLDEN_CHEST),
            Triple(8, 1, ObstacleKind.STONE_LANTERN),
            Triple(11, 1, ObstacleKind.SHRINE_SEAL),
            Triple(14, 1, ObstacleKind.GOLDEN_CHEST),
            Triple(17, 1, ObstacleKind.GOLDEN_CHEST),
            Triple(18, 3, ObstacleKind.BAMBOO_CLUMP),
            Triple(18, 4, ObstacleKind.GOLDEN_CHEST),
            Triple(5, 5, ObstacleKind.GOLDEN_CHEST),
            Triple(8, 5, ObstacleKind.SHRINE_SEAL),
            Triple(11, 5, ObstacleKind.GOLDEN_CHEST),
            Triple(14, 5, ObstacleKind.STONE_LANTERN),
            Triple(17, 5, ObstacleKind.GOLDEN_CHEST),
            Triple(4, 3, ObstacleKind.SHRINE_SEAL),
            Triple(5, 3, ObstacleKind.GOLDEN_CHEST),
            Triple(9, 3, ObstacleKind.MOSS_ROCK),
            Triple(12, 3, ObstacleKind.GOLDEN_CHEST),
            Triple(15, 3, ObstacleKind.GOLDEN_CHEST),
            Triple(1, 2, ObstacleKind.GOLDEN_CHEST)
        )
            .distinctBy { it.first to it.second }
            .filter { (x, y, _) -> (x to y) !in pathSet && (x to y) !in water && (x to y) !in trees }

        val obstacleSet = obstacles.map { it.first to it.second }.toSet()

        val conveyors = buildMap {
            listOf(7 to 0, 8 to 0, 9 to 0, 8 to 5, 9 to 5, 10 to 5).forEach {
                if (it in pathSet) put(it, ConveyorKind.BOOST)
            }
            listOf(8 to 2, 7 to 2, 14 to 3, 15 to 3).forEach {
                if (it in pathSet) put(it, ConveyorKind.REVERSE)
            }
        }

        val terrainTiles = mapOf(
            (3 to 1) to TerrainTileKind.HIGH_GROUND,
            (3 to 5) to TerrainTileKind.MANA_NEXUS,
            (10 to 3) to TerrainTileKind.VOLCANO_FORGE,
            (6 to 3) to TerrainTileKind.HIGH_GROUND
        ).filterKeys { it !in pathSet && it !in water && it !in trees && it !in obstacleSet }

        val hiddenTerrainTiles = mapOf(
            (11 to 1) to TerrainTileKind.HIGH_GROUND,
            (8 to 5) to TerrainTileKind.VOLCANO_FORGE,
            (4 to 3) to TerrainTileKind.GOLD_VEIN,
            (8 to 1) to TerrainTileKind.MANA_NEXUS
        ).filterKeys { it in obstacleSet }

        GameMapDef(
            id = "sakura_sanctuary",
            name = "樱花秘境",
            subtitle = "单线折返长廊 · 上下双层火力走廊",
            mechanicTag = "🌸 71格长螺旋 · 孤狼狙击高地与逆流减速阵",
            cols = cols,
            rows = rows,
            paths = paths,
            waterTiles = water,
            decorTrees = trees,
            obstacles = obstacles,
            theme = MapTheme.SAKURA,
            conveyorTiles = conveyors,
            terrainTiles = terrainTiles,
            hiddenTerrainTiles = hiddenTerrainTiles
        )
    }

    /**
     * Map 5: 「熔岩堡垒」 (23x7)
     * 特色：四角等长进攻路线，中央双侧汇流
     */
    val VOLCANO_FORTRESS: GameMapDef = run {
        val cols = 23
        val rows = 7
        val nwSiege = buildPath(listOf(0 to 0, 5 to 0, 5 to 2, 9 to 2, 9 to 3, 11 to 3))
        val swSiege = buildPath(listOf(0 to 6, 5 to 6, 5 to 4, 9 to 4, 9 to 3, 11 to 3))
        val neSiege = buildPath(listOf(22 to 0, 17 to 0, 17 to 2, 13 to 2, 13 to 3, 11 to 3))
        val seSiege = buildPath(listOf(22 to 6, 17 to 6, 17 to 4, 13 to 4, 13 to 3, 11 to 3))
        val paths = listOf(nwSiege, swSiege, neSiege, seSiege)
        val pathSet = paths.flatten().toSet()

        val water = setOf(
            11 to 0, 11 to 6, 0 to 3, 22 to 3
        ).filterNot { it in pathSet }.toSet()

        val trees = setOf(
            11 to 2, 11 to 4, 0 to 1, 0 to 5, 22 to 1, 22 to 5
        ).filterNot { it in pathSet || it in water }.toSet()

        val obstacles = listOf(
            Triple(3, 1, ObstacleKind.GOLDEN_CHEST),
            Triple(6, 1, ObstacleKind.SHRINE_SEAL),
            Triple(8, 1, ObstacleKind.GOLDEN_CHEST),
            Triple(3, 5, ObstacleKind.GOLDEN_CHEST),
            Triple(6, 5, ObstacleKind.STONE_LANTERN),
            Triple(8, 5, ObstacleKind.GOLDEN_CHEST),
            Triple(14, 1, ObstacleKind.GOLDEN_CHEST),
            Triple(16, 1, ObstacleKind.SHRINE_SEAL),
            Triple(19, 1, ObstacleKind.GOLDEN_CHEST),
            Triple(14, 5, ObstacleKind.GOLDEN_CHEST),
            Triple(16, 5, ObstacleKind.BAMBOO_CLUMP),
            Triple(19, 5, ObstacleKind.GOLDEN_CHEST),
            Triple(2, 3, ObstacleKind.SHRINE_SEAL),
            Triple(20, 3, ObstacleKind.SHRINE_SEAL),
            Triple(11, 1, ObstacleKind.GOLDEN_CHEST),
            Triple(11, 5, ObstacleKind.GOLDEN_CHEST)
        )
            .distinctBy { it.first to it.second }
            .filter { (x, y, _) -> (x to y) !in pathSet && (x to y) !in water && (x to y) !in trees }

        val obstacleSet = obstacles.map { it.first to it.second }.toSet()

        val conveyors = buildMap {
            listOf(2 to 0, 3 to 0, 19 to 6, 18 to 6, 2 to 6, 3 to 6, 19 to 0, 18 to 0).forEach {
                if (it in pathSet) put(it, ConveyorKind.BOOST)
            }
            listOf(7 to 2, 8 to 2, 14 to 2, 15 to 2, 7 to 4, 8 to 4, 14 to 4, 15 to 4).forEach {
                if (it in pathSet) put(it, ConveyorKind.REVERSE)
            }
        }

        val terrainTiles = mapOf(
            (7 to 1) to TerrainTileKind.VOLCANO_FORGE,
            (15 to 1) to TerrainTileKind.VOLCANO_FORGE,
            (7 to 5) to TerrainTileKind.MANA_NEXUS,
            (15 to 5) to TerrainTileKind.MANA_NEXUS
        ).filterKeys { it !in pathSet && it !in water && it !in trees && it !in obstacleSet }

        val hiddenTerrainTiles = mapOf(
            (6 to 1) to TerrainTileKind.HIGH_GROUND,
            (16 to 1) to TerrainTileKind.HIGH_GROUND,
            (2 to 3) to TerrainTileKind.GOLD_VEIN,
            (20 to 3) to TerrainTileKind.GOLD_VEIN
        ).filterKeys { it in obstacleSet }

        GameMapDef(
            id = "volcano_fortress",
            name = "熔岩堡垒",
            subtitle = "四角分进合击 · 中央熔核决战",
            mechanicTag = "🌋 四路分层推进 · 中央熔核汇流",
            cols = cols,
            rows = rows,
            paths = paths,
            waterTiles = water,
            decorTrees = trees,
            obstacles = obstacles,
            theme = MapTheme.VOLCANO,
            conveyorTiles = conveyors,
            terrainTiles = terrainTiles,
            hiddenTerrainTiles = hiddenTerrainTiles
        )
    }

    
    /**
     * 灾厄远征：超长蛇形战线，四段横向长廊交替推进。
     * 24x9 的可视区域内铺设 70+ 格路线，保留上下多层建塔走廊。
     */
    val CATACLYSM_MARCH: GameMapDef = run {
        val cols = 24
        val rows = 9
        val route = buildPath(
            listOf(
                0 to 1, 22 to 1,
                22 to 3, 1 to 3,
                1 to 5, 22 to 5,
                22 to 7, 23 to 7
            )
        )
        val pathSet = route.toSet()
        val water = setOf(5 to 0, 6 to 0, 17 to 8, 18 to 8, 11 to 4)
            .filterNot { it in pathSet }.toSet()
        val trees = setOf(2 to 0, 10 to 0, 19 to 0, 4 to 8, 13 to 8, 21 to 8)
            .filterNot { it in pathSet || it in water }.toSet()
        val obstacles = listOf(
            Triple(4, 2, ObstacleKind.GOLDEN_CHEST),
            Triple(9, 2, ObstacleKind.SHRINE_SEAL),
            Triple(16, 2, ObstacleKind.STONE_LANTERN),
            Triple(20, 2, ObstacleKind.GOLDEN_CHEST),
            Triple(3, 4, ObstacleKind.BAMBOO_CLUMP),
            Triple(8, 4, ObstacleKind.GOLDEN_CHEST),
            Triple(14, 4, ObstacleKind.SHRINE_SEAL),
            Triple(19, 4, ObstacleKind.GOLDEN_CHEST),
            Triple(5, 6, ObstacleKind.STONE_LANTERN),
            Triple(11, 6, ObstacleKind.GOLDEN_CHEST),
            Triple(17, 6, ObstacleKind.BOSS_BLOCK)
        ).filter { (x, y, _) -> (x to y) !in pathSet && (x to y) !in water && (x to y) !in trees }
        val obstaclesSet = obstacles.map { it.first to it.second }.toSet()
        val terrain = mapOf(
            (2 to 2) to TerrainTileKind.HIGH_GROUND,
            (7 to 2) to TerrainTileKind.MANA_NEXUS,
            (13 to 2) to TerrainTileKind.GOLD_VEIN,
            (18 to 2) to TerrainTileKind.VOLCANO_FORGE,
            (4 to 6) to TerrainTileKind.MANA_NEXUS,
            (10 to 6) to TerrainTileKind.HIGH_GROUND,
            (15 to 6) to TerrainTileKind.GOLD_VEIN,
            (20 to 6) to TerrainTileKind.VOLCANO_FORGE
        ).filterKeys { it !in pathSet && it !in water && it !in trees && it !in obstaclesSet }
        GameMapDef(
            id = "cataclysm_march",
            name = "灾厄长征",
            subtitle = "七十余格蛇形战线 · 怪潮沿线围攻",
            mechanicTag = "☠️ 长线消耗战 · 敌军会停下攻击并摧毁防御塔",
            cols = cols,
            rows = rows,
            paths = listOf(route),
            waterTiles = water,
            decorTrees = trees,
            obstacles = obstacles,
            theme = MapTheme.VOLCANO,
            terrainTiles = terrain,
            hiddenTerrainTiles = mapOf(
                (4 to 2) to TerrainTileKind.GOLD_VEIN,
                (9 to 2) to TerrainTileKind.HIGH_GROUND,
                (14 to 4) to TerrainTileKind.MANA_NEXUS,
                (19 to 4) to TerrainTileKind.VOLCANO_FORGE
            )
        )
    }

    val SAKURA_GARDEN: GameMapDef = SUNNY_ORCHARD
    val BAMBOO_SPIRAL: GameMapDef = SAKURA_SANCTUARY

    val ALL_MAPS = listOf(
        SUNNY_ORCHARD,
        GOLDEN_DESERT,
        FROST_VALLEY,
        SAKURA_SANCTUARY,
        VOLCANO_FORTRESS,
        CATACLYSM_MARCH
    )
}
