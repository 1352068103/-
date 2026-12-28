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
     * 特色：双道螺旋 + 中心狙击高地 & 隐藏聚能法阵
     */
    val SUNNY_ORCHARD: GameMapDef = run {
        val cols = 22
        val rows = 7
        val northRoute = buildPath(
            listOf(0 to 1, 4 to 1, 4 to 5, 10 to 5, 10 to 1, 16 to 1, 16 to 3, 21 to 3)
        )
        val southRoute = buildPath(
            listOf(0 to 5, 7 to 5, 7 to 1, 13 to 1, 13 to 5, 18 to 5, 18 to 3, 21 to 3)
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
            listOf(19 to 3, 20 to 3, 11 to 1, 12 to 1).forEach {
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
            subtitle = "双路交叉螺旋 · 3座孤岛穿插交锋",
            mechanicTag = "🏔️ 双路交叉 · 拆紫晶解锁聚能法阵",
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
     * 特色：东西夹击 · 聚宝矿脉 + 狂风加速带
     */
    val GOLDEN_DESERT: GameMapDef = run {
        val cols = 23
        val rows = 7
        val westPincer = buildPath(
            listOf(0 to 0, 8 to 0, 8 to 2, 2 to 2, 2 to 6, 9 to 6, 9 to 4, 11 to 4, 11 to 3)
        )
        val eastPincer = buildPath(
            listOf(22 to 6, 14 to 6, 14 to 4, 20 to 4, 20 to 0, 13 to 0, 13 to 2, 11 to 2, 11 to 3)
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
            listOf(4 to 2, 5 to 2, 17 to 4, 18 to 4).forEach {
                if (it in pathSet) put(it, ConveyorKind.BOOST)
            }
            listOf(5 to 6, 6 to 6, 16 to 0, 17 to 0).forEach {
                if (it in pathSet) put(it, ConveyorKind.REVERSE)
            }
        }

        val terrainTiles = mapOf(
            (5 to 1) to TerrainTileKind.GOLD_VEIN,
            (17 to 5) to TerrainTileKind.GOLD_VEIN,
            (6 to 3) to TerrainTileKind.HIGH_GROUND,
            (16 to 3) to TerrainTileKind.HIGH_GROUND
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
            subtitle = "东西双龙夹击 · 守卫中央绿洲之心",
            mechanicTag = "🪙 黄金矿脉打金 · 绿洲两侧暗藏狂怒熔台",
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
     * 特色：三路星芒 · 极寒聚能交汇阵
     */
    val FROST_VALLEY: GameMapDef = run {
        val cols = 23
        val rows = 7
        val finalGauntlet = listOf(12 to 3, 15 to 3, 15 to 1, 19 to 1, 19 to 5, 21 to 5, 21 to 3)
        val northRoute = buildPath(
            listOf(3 to 0, 3 to 2, 8 to 2, 8 to 0, 12 to 0, 12 to 3) + finalGauntlet.drop(1)
        )
        val westRoute = buildPath(
            listOf(0 to 3, 5 to 3, 5 to 4, 9 to 4, 9 to 3, 12 to 3) + finalGauntlet.drop(1)
        )
        val southRoute = buildPath(
            listOf(3 to 6, 3 to 5, 7 to 5, 7 to 6, 12 to 6, 12 to 3) + finalGauntlet.drop(1)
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
            listOf(9 to 0, 10 to 0, 9 to 6, 10 to 6).forEach {
                if (it in pathSet) put(it, ConveyorKind.BOOST)
            }
            listOf(16 to 1, 17 to 1, 19 to 3, 19 to 4).forEach {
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
            subtitle = "北西南三路星芒 · 单核节点交汇",
            mechanicTag = "🔮 交汇处双聚能法阵 · 高地重炮防线",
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
     * 特色：71格双环大螺旋 · 孤狼狙击高台 & 逆流神社带
     */
    val SAKURA_SANCTUARY: GameMapDef = run {
        val cols = 22
        val rows = 7
        val spiralRoute = buildPath(
            listOf(1 to 0, 19 to 0, 19 to 6, 2 to 6, 2 to 2, 16 to 2, 16 to 4, 7 to 4, 7 to 3, 11 to 3)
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
            listOf(9 to 0, 10 to 0, 11 to 0, 10 to 6, 11 to 6).forEach {
                if (it in pathSet) put(it, ConveyorKind.BOOST)
            }
            listOf(10 to 2, 11 to 2, 12 to 2, 9 to 4, 10 to 4).forEach {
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
            subtitle = "双环落英螺旋 · 71格超长盘旋迷阵",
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
     * 特色：四面围城 · 东西双桥狂怒熔台决战
     */
    val VOLCANO_FORTRESS: GameMapDef = run {
        val cols = 23
        val rows = 7
        val nwSiege = buildPath(listOf(0 to 0, 10 to 0, 10 to 2, 4 to 2, 4 to 3, 11 to 3))
        val swSiege = buildPath(listOf(0 to 6, 10 to 6, 10 to 4, 4 to 4, 4 to 3, 11 to 3))
        val neSiege = buildPath(listOf(22 to 0, 12 to 0, 12 to 2, 18 to 2, 18 to 3, 11 to 3))
        val seSiege = buildPath(listOf(22 to 6, 12 to 6, 12 to 4, 18 to 4, 18 to 3, 11 to 3))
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
            listOf(5 to 0, 6 to 0, 5 to 6, 6 to 6, 16 to 0, 17 to 0, 16 to 6, 17 to 6).forEach {
                if (it in pathSet) put(it, ConveyorKind.BOOST)
            }
            listOf(7 to 3, 8 to 3, 9 to 3, 13 to 3, 14 to 3, 15 to 3).forEach {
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
            subtitle = "四角围攻王座 · 东西熔岩双桥决战",
            mechanicTag = "🌋 四面围城 · 双狂怒熔台+逆流火桥",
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

    val SAKURA_GARDEN: GameMapDef = SUNNY_ORCHARD
    val BAMBOO_SPIRAL: GameMapDef = SAKURA_SANCTUARY

    val ALL_MAPS = listOf(
        SUNNY_ORCHARD,
        GOLDEN_DESERT,
        FROST_VALLEY,
        SAKURA_SANCTUARY,
        VOLCANO_FORTRESS
    )
}
