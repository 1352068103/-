package com.example.game

object MapDefinitions {

    /**
     * Generates a strictly orthogonal path connecting consecutive waypoints.
     */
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
                cx += dx
                cy += dy
                result.add(cx to cy)
            }
        }
        return result
    }

    /**
     * Helper to construct a Y-shaped dual-entry map: two arms merge immediately into
     * one shared trunk with multiple perpendicular crossing loops leading to the core.
     */
    private fun buildYPaths(
        arm1: List<Pair<Int, Int>>,
        arm2: List<Pair<Int, Int>>,
        trunk: List<Pair<Int, Int>>
    ): List<List<Pair<Int, Int>>> {
        return listOf(
            buildPath(arm1 + trunk.drop(1)),
            buildPath(arm2 + trunk.drop(1))
        )
    }

    /**
     * Map 1: 「阳光果园」 - Y形双口合流 · 单主干3大交叉回环
     */
    val SUNNY_ORCHARD: GameMapDef = run {
        val cols = 24
        val rows = 6
        val trunk = listOf(
            2 to 2, 7 to 2, 7 to 0, 4 to 0, 4 to 4,
            13 to 4, 13 to 1, 10 to 1, 10 to 5,
            19 to 5, 19 to 0, 16 to 0, 16 to 3, 22 to 3
        )
        val paths = buildYPaths(
            arm1 = listOf(0 to 0, 2 to 0, 2 to 2),
            arm2 = listOf(0 to 5, 2 to 5, 2 to 2),
            trunk = trunk
        )
        val pathSet = paths.flatten().toSet()
        val water = setOf(
            0 to 2, 0 to 3, 23 to 0, 23 to 5
        ).filterNot { it in pathSet }.toSet()

        val trees = setOf(
            1 to 1, 1 to 4, 14 to 0, 21 to 0, 23 to 2
        ).filterNot { it in pathSet || it in water }.toSet()

        val obstacles = listOf(
            Triple(5, 1, ObstacleKind.GOLDEN_CHEST),
            Triple(6, 1, ObstacleKind.STONE_LANTERN),
            Triple(5, 3, ObstacleKind.GOLDEN_CHEST),
            Triple(8, 2, ObstacleKind.SHRINE_SEAL),
            Triple(11, 2, ObstacleKind.GOLDEN_CHEST),
            Triple(12, 3, ObstacleKind.GOLDEN_CHEST),
            Triple(14, 2, ObstacleKind.BAMBOO_CLUMP),
            Triple(17, 1, ObstacleKind.GOLDEN_CHEST),
            Triple(18, 2, ObstacleKind.SHRINE_SEAL),
            Triple(17, 4, ObstacleKind.GOLDEN_CHEST),
            Triple(18, 4, ObstacleKind.GOLDEN_CHEST),
            Triple(20, 1, ObstacleKind.GOLDEN_CHEST),
            Triple(21, 2, ObstacleKind.STONE_LANTERN),
            Triple(20, 4, ObstacleKind.SHRINE_SEAL),
            Triple(6, 5, ObstacleKind.GOLDEN_CHEST),
            Triple(8, 5, ObstacleKind.MOSS_ROCK),
            Triple(15, 3, ObstacleKind.GOLDEN_CHEST),
            Triple(3, 3, ObstacleKind.GOLDEN_CHEST)
        )
            .distinctBy { it.first to it.second }
            .filter { (x, y, _) -> (x to y) !in pathSet && (x to y) !in water && (x to y) !in trees }

        val conveyors = buildMap<Pair<Int, Int>, ConveyorKind> {
            listOf(5 to 0, 6 to 0, 11 to 1, 12 to 1, 17 to 0, 18 to 0).forEach {
                if (it in pathSet) put(it, ConveyorKind.BOOST)
            }
            listOf(6 to 4, 7 to 4, 8 to 4, 12 to 5, 13 to 5, 14 to 5, 17 to 3, 18 to 3).forEach {
                if (it in pathSet) put(it, ConveyorKind.REVERSE)
            }
        }

        GameMapDef(
            id = "sakura_garden",
            name = "阳光果园",
            subtitle = "Y形双口合流 · 单路3回环+传送带",
            cols = cols,
            rows = rows,
            paths = paths,
            waterTiles = water,
            decorTrees = trees,
            obstacles = obstacles,
            theme = MapTheme.ORCHARD,
            conveyorTiles = conveyors
        )
    }

    /**
     * Map 2: 「黄金沙洲」 - Y形双口合流 · 单主干3大沙漠回环
     */
    val GOLDEN_DESERT: GameMapDef = run {
        val cols = 24
        val rows = 6
        val trunk = listOf(
            3 to 3, 8 to 3, 8 to 0, 5 to 0, 5 to 5,
            14 to 5, 14 to 0, 11 to 0, 11 to 3,
            20 to 3, 20 to 1, 17 to 1, 17 to 5, 22 to 5, 22 to 2
        )
        val paths = buildYPaths(
            arm1 = listOf(0 to 1, 3 to 1, 3 to 3),
            arm2 = listOf(0 to 5, 3 to 5, 3 to 3),
            trunk = trunk
        )
        val pathSet = paths.flatten().toSet()
        val water = setOf(
            0 to 0, 0 to 3, 23 to 0, 23 to 5
        ).filterNot { it in pathSet }.toSet()

        val trees = setOf(
            1 to 2, 1 to 4, 9 to 0, 16 to 0, 23 to 2
        ).filterNot { it in pathSet || it in water }.toSet()

        val obstacles = listOf(
            Triple(6, 1, ObstacleKind.GOLDEN_CHEST),
            Triple(7, 2, ObstacleKind.STONE_LANTERN),
            Triple(6, 4, ObstacleKind.GOLDEN_CHEST),
            Triple(9, 2, ObstacleKind.SHRINE_SEAL),
            Triple(12, 1, ObstacleKind.GOLDEN_CHEST),
            Triple(13, 2, ObstacleKind.GOLDEN_CHEST),
            Triple(12, 4, ObstacleKind.MOSS_ROCK),
            Triple(15, 2, ObstacleKind.GOLDEN_CHEST),
            Triple(18, 2, ObstacleKind.SHRINE_SEAL),
            Triple(19, 2, ObstacleKind.GOLDEN_CHEST),
            Triple(18, 4, ObstacleKind.GOLDEN_CHEST),
            Triple(21, 3, ObstacleKind.BAMBOO_CLUMP),
            Triple(21, 4, ObstacleKind.GOLDEN_CHEST),
            Triple(16, 4, ObstacleKind.GOLDEN_CHEST),
            Triple(9, 4, ObstacleKind.SHRINE_SEAL),
            Triple(4, 2, ObstacleKind.GOLDEN_CHEST)
        )
            .distinctBy { it.first to it.second }
            .filter { (x, y, _) -> (x to y) !in pathSet && (x to y) !in water && (x to y) !in trees }

        val conveyors = buildMap<Pair<Int, Int>, ConveyorKind> {
            listOf(6 to 0, 7 to 0, 12 to 0, 13 to 0, 18 to 1, 19 to 1).forEach {
                if (it in pathSet) put(it, ConveyorKind.BOOST)
            }
            listOf(7 to 5, 8 to 5, 9 to 5, 10 to 5, 12 to 3, 13 to 3, 18 to 5, 19 to 5).forEach {
                if (it in pathSet) put(it, ConveyorKind.REVERSE)
            }
        }

        GameMapDef(
            id = "golden_desert",
            name = "黄金沙洲",
            subtitle = "Y形双口合流 · 单路3回环+流沙带",
            cols = cols,
            rows = rows,
            paths = paths,
            waterTiles = water,
            decorTrees = trees,
            obstacles = obstacles,
            theme = MapTheme.DESERT,
            conveyorTiles = conveyors
        )
    }

    /**
     * Map 3: 「冰晶雪谷」 - Y形双口合流 · 单主干4重冰环折返
     */
    val FROST_VALLEY: GameMapDef = run {
        val cols = 24
        val rows = 6
        val trunk = listOf(
            1 to 2, 6 to 2, 6 to 0, 3 to 0, 3 to 5,
            11 to 5, 11 to 0, 8 to 0, 8 to 3,
            16 to 3, 16 to 0, 13 to 0, 13 to 5,
            21 to 5, 21 to 1, 18 to 1, 18 to 3, 23 to 3
        )
        val paths = buildYPaths(
            arm1 = listOf(0 to 0, 1 to 0, 1 to 2),
            arm2 = listOf(0 to 4, 1 to 4, 1 to 2),
            trunk = trunk
        )
        val pathSet = paths.flatten().toSet()
        val water = setOf(
            0 to 2, 0 to 5, 23 to 0, 23 to 5
        ).filterNot { it in pathSet }.toSet()

        val trees = setOf(
            2 to 1, 7 to 0, 12 to 0, 17 to 0, 22 to 0
        ).filterNot { it in pathSet || it in water }.toSet()

        val obstacles = listOf(
            Triple(4, 1, ObstacleKind.GOLDEN_CHEST),
            Triple(5, 1, ObstacleKind.SHRINE_SEAL),
            Triple(4, 3, ObstacleKind.GOLDEN_CHEST),
            Triple(5, 4, ObstacleKind.STONE_LANTERN),
            Triple(9, 1, ObstacleKind.GOLDEN_CHEST),
            Triple(10, 2, ObstacleKind.GOLDEN_CHEST),
            Triple(9, 4, ObstacleKind.MOSS_ROCK),
            Triple(14, 1, ObstacleKind.GOLDEN_CHEST),
            Triple(15, 2, ObstacleKind.SHRINE_SEAL),
            Triple(14, 4, ObstacleKind.GOLDEN_CHEST),
            Triple(15, 4, ObstacleKind.BAMBOO_CLUMP),
            Triple(19, 2, ObstacleKind.GOLDEN_CHEST),
            Triple(20, 2, ObstacleKind.SHRINE_SEAL),
            Triple(19, 4, ObstacleKind.GOLDEN_CHEST),
            Triple(20, 4, ObstacleKind.GOLDEN_CHEST),
            Triple(7, 4, ObstacleKind.GOLDEN_CHEST)
        )
            .distinctBy { it.first to it.second }
            .filter { (x, y, _) -> (x to y) !in pathSet && (x to y) !in water && (x to y) !in trees }

        val conveyors = buildMap<Pair<Int, Int>, ConveyorKind> {
            listOf(4 to 0, 5 to 0, 9 to 0, 10 to 0, 14 to 0, 15 to 0, 19 to 1, 20 to 1).forEach {
                if (it in pathSet) put(it, ConveyorKind.BOOST)
            }
            listOf(5 to 5, 6 to 5, 7 to 5, 15 to 5, 16 to 5, 17 to 5, 19 to 3, 20 to 3).forEach {
                if (it in pathSet) put(it, ConveyorKind.REVERSE)
            }
        }

        GameMapDef(
            id = "frost_valley",
            name = "冰晶雪谷",
            subtitle = "Y形双口合流 · 单路4回环+冰滑带",
            cols = cols,
            rows = rows,
            paths = paths,
            waterTiles = water,
            decorTrees = trees,
            obstacles = obstacles,
            theme = MapTheme.SNOW,
            conveyorTiles = conveyors
        )
    }

    /**
     * Map 4: 「樱花秘境」 - Y形双口合流 · 单主干3大风车樱环
     */
    val SAKURA_SANCTUARY: GameMapDef = run {
        val cols = 24
        val rows = 6
        val trunk = listOf(
            2 to 3, 9 to 3, 9 to 0, 5 to 0, 5 to 5,
            13 to 5, 13 to 1, 11 to 1, 11 to 4,
            18 to 4, 18 to 0, 15 to 0, 15 to 2, 22 to 2
        )
        val paths = buildYPaths(
            arm1 = listOf(0 to 0, 2 to 0, 2 to 3),
            arm2 = listOf(0 to 5, 2 to 5, 2 to 3),
            trunk = trunk
        )
        val pathSet = paths.flatten().toSet()
        val water = setOf(
            0 to 2, 0 to 3, 23 to 0, 23 to 5
        ).filterNot { it in pathSet }.toSet()

        val trees = setOf(
            1 to 1, 1 to 4, 10 to 0, 19 to 0, 23 to 4
        ).filterNot { it in pathSet || it in water }.toSet()

        val obstacles = listOf(
            Triple(6, 1, ObstacleKind.GOLDEN_CHEST),
            Triple(7, 2, ObstacleKind.STONE_LANTERN),
            Triple(8, 1, ObstacleKind.GOLDEN_CHEST),
            Triple(6, 4, ObstacleKind.SHRINE_SEAL),
            Triple(8, 4, ObstacleKind.GOLDEN_CHEST),
            Triple(12, 2, ObstacleKind.GOLDEN_CHEST),
            Triple(12, 3, ObstacleKind.GOLDEN_CHEST),
            Triple(14, 2, ObstacleKind.BAMBOO_CLUMP),
            Triple(16, 1, ObstacleKind.GOLDEN_CHEST),
            Triple(17, 1, ObstacleKind.SHRINE_SEAL),
            Triple(16, 3, ObstacleKind.GOLDEN_CHEST),
            Triple(17, 3, ObstacleKind.GOLDEN_CHEST),
            Triple(20, 1, ObstacleKind.GOLDEN_CHEST),
            Triple(20, 3, ObstacleKind.SHRINE_SEAL),
            Triple(21, 4, ObstacleKind.GOLDEN_CHEST),
            Triple(3, 1, ObstacleKind.MOSS_ROCK)
        )
            .distinctBy { it.first to it.second }
            .filter { (x, y, _) -> (x to y) !in pathSet && (x to y) !in water && (x to y) !in trees }

        val conveyors = buildMap<Pair<Int, Int>, ConveyorKind> {
            listOf(6 to 0, 7 to 0, 8 to 0, 16 to 0, 17 to 0).forEach {
                if (it in pathSet) put(it, ConveyorKind.BOOST)
            }
            listOf(7 to 5, 8 to 5, 9 to 5, 14 to 4, 15 to 4, 16 to 4, 19 to 2, 20 to 2).forEach {
                if (it in pathSet) put(it, ConveyorKind.REVERSE)
            }
        }

        GameMapDef(
            id = "sakura_sanctuary",
            name = "樱花秘境",
            subtitle = "Y形双口合流 · 单路3风车回环",
            cols = cols,
            rows = rows,
            paths = paths,
            waterTiles = water,
            decorTrees = trees,
            obstacles = obstacles,
            theme = MapTheme.SAKURA,
            conveyorTiles = conveyors
        )
    }

    /**
     * Map 5: 「熔岩堡垒」 - Y形双口合流 · 单主干4重烈焰回环
     */
    val VOLCANO_FORTRESS: GameMapDef = run {
        val cols = 24
        val rows = 6
        val trunk = listOf(
            2 to 2, 7 to 2, 7 to 0, 4 to 0, 4 to 5,
            10 to 5, 10 to 1, 8 to 1, 8 to 3,
            15 to 3, 15 to 0, 12 to 0, 12 to 5,
            20 to 5, 20 to 0, 17 to 0, 17 to 3, 22 to 3
        )
        val paths = buildYPaths(
            arm1 = listOf(0 to 1, 2 to 1, 2 to 2),
            arm2 = listOf(0 to 4, 2 to 4, 2 to 2),
            trunk = trunk
        )
        val pathSet = paths.flatten().toSet()
        val water = setOf(
            0 to 0, 0 to 5, 23 to 0, 23 to 5
        ).filterNot { it in pathSet }.toSet()

        val trees = setOf(
            1 to 0, 11 to 0, 16 to 0, 21 to 0, 23 to 1
        ).filterNot { it in pathSet || it in water }.toSet()

        val obstacles = listOf(
            Triple(5, 1, ObstacleKind.GOLDEN_CHEST),
            Triple(6, 1, ObstacleKind.SHRINE_SEAL),
            Triple(5, 3, ObstacleKind.GOLDEN_CHEST),
            Triple(6, 4, ObstacleKind.STONE_LANTERN),
            Triple(9, 2, ObstacleKind.GOLDEN_CHEST),
            Triple(9, 4, ObstacleKind.GOLDEN_CHEST),
            Triple(13, 1, ObstacleKind.SHRINE_SEAL),
            Triple(14, 2, ObstacleKind.GOLDEN_CHEST),
            Triple(13, 4, ObstacleKind.GOLDEN_CHEST),
            Triple(14, 4, ObstacleKind.BAMBOO_CLUMP),
            Triple(18, 1, ObstacleKind.GOLDEN_CHEST),
            Triple(19, 2, ObstacleKind.SHRINE_SEAL),
            Triple(18, 4, ObstacleKind.GOLDEN_CHEST),
            Triple(19, 4, ObstacleKind.GOLDEN_CHEST),
            Triple(21, 2, ObstacleKind.GOLDEN_CHEST),
            Triple(3, 3, ObstacleKind.MOSS_ROCK)
        )
            .distinctBy { it.first to it.second }
            .filter { (x, y, _) -> (x to y) !in pathSet && (x to y) !in water && (x to y) !in trees }

        val conveyors = buildMap<Pair<Int, Int>, ConveyorKind> {
            listOf(5 to 0, 6 to 0, 13 to 0, 14 to 0, 18 to 0, 19 to 0).forEach {
                if (it in pathSet) put(it, ConveyorKind.BOOST)
            }
            listOf(5 to 5, 6 to 5, 7 to 5, 13 to 5, 14 to 5, 15 to 5, 18 to 3, 19 to 3).forEach {
                if (it in pathSet) put(it, ConveyorKind.REVERSE)
            }
        }

        GameMapDef(
            id = "volcano_fortress",
            name = "熔岩堡垒",
            subtitle = "Y形双口合流 · 单路4烈焰回环",
            cols = cols,
            rows = rows,
            paths = paths,
            waterTiles = water,
            decorTrees = trees,
            obstacles = obstacles,
            theme = MapTheme.VOLCANO,
            conveyorTiles = conveyors
        )
    }

    /** Backwards-compatible aliases */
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
