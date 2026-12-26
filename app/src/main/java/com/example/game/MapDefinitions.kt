package com.example.game

object MapDefinitions {

    /**
     * Generates a serpentine path connecting waypoints orthogonally.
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
     * Map 1: 「阳光果园」 - 26 x 16 huge map with a ~127-tile ultra-long winding labyrinth path!
     */
    val SAKURA_GARDEN: GameMapDef = run {
        val cols = 26
        val rows = 16
        val path = buildPath(
            listOf(
                0 to 1,
                23 to 1,
                23 to 4,
                2 to 4,
                2 to 7,
                23 to 7,
                23 to 10,
                2 to 10,
                2 to 13,
                24 to 13
            )
        )
        val pathSet = path.toSet()
        val water = setOf(
            0 to 14, 1 to 14, 0 to 15, 1 to 15, 2 to 15,
            24 to 0, 25 to 0, 25 to 1, 25 to 2,
            11 to 15, 12 to 15, 13 to 15, 14 to 15
        ).filterNot { it in pathSet }.toSet()

        val trees = setOf(
            0 to 0, 6 to 0, 12 to 0, 18 to 0,
            25 to 5, 25 to 11, 25 to 15,
            0 to 5, 0 to 9, 6 to 15, 18 to 15,
            10 to 2, 16 to 5, 9 to 8, 17 to 11
        ).filterNot { it in pathSet || it in water }.toSet()

        val obstacles = listOf(
            Triple(4, 2, ObstacleKind.MOSS_ROCK),
            Triple(8, 2, ObstacleKind.BAMBOO_CLUMP),
            Triple(14, 2, ObstacleKind.GOLDEN_CHEST),
            Triple(19, 2, ObstacleKind.STONE_LANTERN),
            Triple(21, 3, ObstacleKind.MOSS_ROCK),

            Triple(5, 5, ObstacleKind.STONE_LANTERN),
            Triple(10, 5, ObstacleKind.SHRINE_SEAL),
            Triple(13, 5, ObstacleKind.MOSS_ROCK),
            Triple(19, 5, ObstacleKind.BAMBOO_CLUMP),
            Triple(4, 6, ObstacleKind.BAMBOO_CLUMP),
            Triple(11, 6, ObstacleKind.GOLDEN_CHEST),

            Triple(5, 8, ObstacleKind.MOSS_ROCK),
            Triple(13, 8, ObstacleKind.STONE_LANTERN),
            Triple(18, 8, ObstacleKind.SHRINE_SEAL),
            Triple(21, 9, ObstacleKind.BAMBOO_CLUMP),
            Triple(7, 9, ObstacleKind.GOLDEN_CHEST),

            Triple(5, 11, ObstacleKind.STONE_LANTERN),
            Triple(11, 11, ObstacleKind.MOSS_ROCK),
            Triple(14, 11, ObstacleKind.GOLDEN_CHEST),
            Triple(20, 11, ObstacleKind.BAMBOO_CLUMP),
            Triple(9, 12, ObstacleKind.SHRINE_SEAL),
            Triple(16, 12, ObstacleKind.MOSS_ROCK),

            Triple(8, 14, ObstacleKind.BAMBOO_CLUMP),
            Triple(16, 14, ObstacleKind.STONE_LANTERN),
            Triple(22, 14, ObstacleKind.GOLDEN_CHEST)
        ).filter { (x, y, _) -> (x to y) !in pathSet && (x to y) !in water && (x to y) !in trees }

        GameMapDef(
            id = "sakura_garden",
            name = "阳光果园",
            subtitle = "26×16 超大草坪 · ${path.size}格盘旋长路",
            cols = cols,
            rows = rows,
            path = path,
            waterTiles = water,
            decorTrees = trees,
            obstacles = obstacles
        )
    }

    /**
     * Map 2: 「翡翠迷谷」 - 28 x 16 vertical-weaving spiral canyon with ~136 path tiles!
     */
    val BAMBOO_SPIRAL: GameMapDef = run {
        val cols = 28
        val rows = 16
        val path = buildPath(
            listOf(
                1 to 0,
                1 to 14,
                5 to 14,
                5 to 2,
                9 to 2,
                9 to 14,
                13 to 14,
                13 to 2,
                17 to 2,
                17 to 14,
                21 to 14,
                21 to 2,
                25 to 2,
                25 to 14,
                27 to 14
            )
        )
        val pathSet = path.toSet()
        val water = setOf(
            0 to 0, 26 to 0, 27 to 0, 27 to 1,
            3 to 15, 7 to 15, 11 to 15, 15 to 15, 19 to 15, 23 to 15
        ).filterNot { it in pathSet }.toSet()

        val trees = setOf(
            3 to 0, 7 to 0, 11 to 0, 15 to 0, 19 to 0, 23 to 0,
            0 to 7, 27 to 7, 0 to 12, 27 to 10
        ).filterNot { it in pathSet || it in water }.toSet()

        val obstacles = listOf(
            Triple(3, 4, ObstacleKind.BAMBOO_CLUMP),
            Triple(3, 8, ObstacleKind.GOLDEN_CHEST),
            Triple(3, 12, ObstacleKind.MOSS_ROCK),

            Triple(7, 4, ObstacleKind.STONE_LANTERN),
            Triple(7, 8, ObstacleKind.SHRINE_SEAL),
            Triple(7, 11, ObstacleKind.BAMBOO_CLUMP),

            Triple(11, 5, ObstacleKind.MOSS_ROCK),
            Triple(11, 9, ObstacleKind.GOLDEN_CHEST),
            Triple(11, 12, ObstacleKind.STONE_LANTERN),

            Triple(15, 4, ObstacleKind.BAMBOO_CLUMP),
            Triple(15, 7, ObstacleKind.SHRINE_SEAL),
            Triple(15, 11, ObstacleKind.MOSS_ROCK),

            Triple(19, 5, ObstacleKind.GOLDEN_CHEST),
            Triple(19, 8, ObstacleKind.STONE_LANTERN),
            Triple(19, 12, ObstacleKind.BAMBOO_CLUMP),

            Triple(23, 4, ObstacleKind.MOSS_ROCK),
            Triple(23, 8, ObstacleKind.SHRINE_SEAL),
            Triple(23, 11, ObstacleKind.GOLDEN_CHEST)
        ).filter { (x, y, _) -> (x to y) !in pathSet && (x to y) !in water && (x to y) !in trees }

        GameMapDef(
            id = "bamboo_spiral",
            name = "翡翠迷谷",
            subtitle = "28×16 超长回廊 · ${path.size}格曲折通道",
            cols = cols,
            rows = rows,
            path = path,
            waterTiles = water,
            decorTrees = trees,
            obstacles = obstacles
        )
    }

    val ALL_MAPS = listOf(SAKURA_GARDEN, BAMBOO_SPIRAL)
}
