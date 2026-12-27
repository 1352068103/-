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
     * Map 1: 「阳光果园」 - 24×6 宽阔右延大格 · 北门双环回环 + 西门穿环合流
     */
    val SUNNY_ORCHARD: GameMapDef = run {
        val cols = 24
        val rows = 6
        val paths = listOf(
            // 北门：入场后先在左侧果园绕一个经典 360° 交叉大回环，再于右侧再绕一圈 U 形回环攻向萝卜
            buildPath(
                listOf(
                    2 to 0, 2 to 2, 10 to 2, 10 to 0, 5 to 0, 5 to 4, 14 to 4, 14 to 1, 19 to 1, 19 to 4, 22 to 4, 22 to 3
                )
            ),
            // 西门：沿底廊切入中腹，穿过回环阵心再迂回右翼包抄萝卜
            buildPath(
                listOf(
                    0 to 4, 3 to 4, 3 to 5, 11 to 5, 11 to 2, 16 to 2, 16 to 5, 22 to 5, 22 to 3
                )
            )
        )
        val pathSet = paths.flatten().toSet()
        val water = setOf(
            0 to 0, 23 to 0, 0 to 5, 23 to 5
        ).filterNot { it in pathSet }.toSet()

        val trees = setOf(
            1 to 1, 12 to 0, 20 to 0, 23 to 2, 14 to 5
        ).filterNot { it in pathSet || it in water }.toSet()

        val obstacles = listOf(
            Triple(4, 1, ObstacleKind.GOLDEN_CHEST),
            Triple(6, 1, ObstacleKind.GOLDEN_CHEST),
            Triple(8, 1, ObstacleKind.STONE_LANTERN),
            Triple(7, 3, ObstacleKind.GOLDEN_CHEST),
            Triple(9, 3, ObstacleKind.SHRINE_SEAL),
            Triple(12, 1, ObstacleKind.GOLDEN_CHEST),
            Triple(12, 3, ObstacleKind.GOLDEN_CHEST),
            Triple(15, 0, ObstacleKind.SHRINE_SEAL),
            Triple(17, 0, ObstacleKind.GOLDEN_CHEST),
            Triple(16, 3, ObstacleKind.GOLDEN_CHEST),
            Triple(18, 3, ObstacleKind.BAMBOO_CLUMP),
            Triple(20, 2, ObstacleKind.GOLDEN_CHEST),
            Triple(21, 1, ObstacleKind.SHRINE_SEAL),
            Triple(1, 3, ObstacleKind.MOSS_ROCK),
            Triple(4, 5, ObstacleKind.GOLDEN_CHEST),
            Triple(8, 5, ObstacleKind.GOLDEN_CHEST),
            Triple(13, 5, ObstacleKind.STONE_LANTERN),
            Triple(20, 4, ObstacleKind.GOLDEN_CHEST),
            Triple(23, 4, ObstacleKind.SHRINE_SEAL)
        )
            .distinctBy { it.first to it.second }
            .filter { (x, y, _) -> (x to y) !in pathSet && (x to y) !in water && (x to y) !in trees }

        val conveyors = buildMap<Pair<Int, Int>, ConveyorKind> {
            listOf(6 to 0, 7 to 0, 8 to 0, 9 to 0, 15 to 1, 16 to 1, 17 to 1, 18 to 1).forEach {
                if (it in pathSet) put(it, ConveyorKind.BOOST)
            }
            listOf(6 to 4, 7 to 4, 8 to 4, 9 to 4, 17 to 5, 18 to 5, 19 to 5, 20 to 5).forEach {
                if (it in pathSet) put(it, ConveyorKind.REVERSE)
            }
        }

        GameMapDef(
            id = "sakura_garden",
            name = "阳光果园",
            subtitle = "2出怪口 · 双环交叉回环+传送带",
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
     * Map 2: 「黄金沙洲」 - 24×6 宽阔右延大格 · 东西双8字回环包抄绿洲
     */
    val GOLDEN_DESERT: GameMapDef = run {
        val cols = 24
        val rows = 6
        val paths = listOf(
            // 西门：沙丘8字双回环，怪物往返绕行三次才进绿洲
            buildPath(
                listOf(
                    0 to 1, 8 to 1, 8 to 3, 3 to 3, 3 to 0, 6 to 0, 6 to 5, 10 to 5, 10 to 2, 12 to 2
                )
            ),
            // 东门：右延大沙漠8字回环折返冲向中心绿洲
            buildPath(
                listOf(
                    23 to 4, 15 to 4, 15 to 1, 21 to 1, 21 to 5, 17 to 5, 17 to 0, 14 to 0, 14 to 2, 12 to 2
                )
            )
        )
        val pathSet = paths.flatten().toSet()
        val water = setOf(
            0 to 5, 23 to 0, 11 to 1, 13 to 3
        ).filterNot { it in pathSet }.toSet()

        val trees = setOf(
            1 to 0, 9 to 0, 16 to 0, 23 to 5
        ).filterNot { it in pathSet || it in water }.toSet()

        val obstacles = listOf(
            Triple(4, 2, ObstacleKind.GOLDEN_CHEST),
            Triple(7, 2, ObstacleKind.STONE_LANTERN),
            Triple(7, 4, ObstacleKind.MOSS_ROCK),
            Triple(9, 4, ObstacleKind.GOLDEN_CHEST),
            Triple(1, 3, ObstacleKind.GOLDEN_CHEST),
            Triple(4, 4, ObstacleKind.SHRINE_SEAL),
            Triple(11, 3, ObstacleKind.GOLDEN_CHEST),
            Triple(13, 1, ObstacleKind.SHRINE_SEAL),
            Triple(16, 3, ObstacleKind.GOLDEN_CHEST),
            Triple(18, 2, ObstacleKind.GOLDEN_CHEST),
            Triple(20, 3, ObstacleKind.SHRINE_SEAL),
            Triple(19, 2, ObstacleKind.STONE_LANTERN),
            Triple(22, 2, ObstacleKind.GOLDEN_CHEST),
            Triple(12, 4, ObstacleKind.GOLDEN_CHEST),
            Triple(15, 5, ObstacleKind.BAMBOO_CLUMP),
            Triple(19, 0, ObstacleKind.GOLDEN_CHEST)
        )
            .distinctBy { it.first to it.second }
            .filter { (x, y, _) -> (x to y) !in pathSet && (x to y) !in water && (x to y) !in trees }

        val conveyors = buildMap<Pair<Int, Int>, ConveyorKind> {
            listOf(4 to 3, 5 to 3, 7 to 5, 8 to 5, 9 to 5, 18 to 1, 19 to 1, 20 to 1, 18 to 5, 19 to 5, 20 to 5).forEach {
                if (it in pathSet) put(it, ConveyorKind.BOOST)
            }
            listOf(4 to 1, 5 to 1, 15 to 2, 15 to 3, 18 to 4, 19 to 4, 20 to 4).forEach {
                if (it in pathSet) put(it, ConveyorKind.REVERSE)
            }
        }

        GameMapDef(
            id = "golden_desert",
            name = "黄金沙洲",
            subtitle = "2出怪口 · 东西8字回环+流沙带",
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
     * Map 3: 「冰晶雪谷」 - 24×6 宽阔右延大格 · 串联三回环冰谷奇袭
     */
    val FROST_VALLEY: GameMapDef = run {
        val cols = 24
        val rows = 6
        val paths = listOf(
            // 西北门：串联西谷回环与中谷回环，两度折返后再冲雪堡
            buildPath(
                listOf(
                    0 to 1, 7 to 1, 7 to 4, 2 to 4, 2 to 0, 5 to 0, 5 to 3, 13 to 3, 13 to 0, 10 to 0, 10 to 5, 17 to 5, 17 to 2, 22 to 2
                )
            ),
            // 南底门：底翼长途切入与中谷交叉汇流
            buildPath(
                listOf(
                    1 to 5, 8 to 5, 8 to 2, 15 to 2, 15 to 4, 21 to 4, 21 to 2, 22 to 2
                )
            ),
            // 东北顶门：右翼绕核回环奇袭雪堡
            buildPath(
                listOf(
                    16 to 0, 23 to 0, 23 to 4, 19 to 4, 19 to 1, 22 to 1, 22 to 2
                )
            )
        )
        val pathSet = paths.flatten().toSet()
        val water = setOf(
            0 to 5, 23 to 5, 9 to 0, 14 to 0
        ).filterNot { it in pathSet }.toSet()

        val trees = setOf(
            1 to 0, 6 to 0, 0 to 3, 18 to 0
        ).filterNot { it in pathSet || it in water }.toSet()

        val obstacles = listOf(
            Triple(3, 2, ObstacleKind.GOLDEN_CHEST),
            Triple(6, 2, ObstacleKind.SHRINE_SEAL),
            Triple(4, 3, ObstacleKind.GOLDEN_CHEST),
            Triple(11, 1, ObstacleKind.GOLDEN_CHEST),
            Triple(12, 4, ObstacleKind.GOLDEN_CHEST),
            Triple(9, 4, ObstacleKind.STONE_LANTERN),
            Triple(14, 4, ObstacleKind.MOSS_ROCK),
            Triple(16, 1, ObstacleKind.GOLDEN_CHEST),
            Triple(16, 3, ObstacleKind.SHRINE_SEAL),
            Triple(18, 1, ObstacleKind.GOLDEN_CHEST),
            Triple(18, 3, ObstacleKind.BAMBOO_CLUMP),
            Triple(20, 3, ObstacleKind.GOLDEN_CHEST),
            Triple(22, 3, ObstacleKind.SHRINE_SEAL),
            Triple(20, 5, ObstacleKind.GOLDEN_CHEST)
        )
            .distinctBy { it.first to it.second }
            .filter { (x, y, _) -> (x to y) !in pathSet && (x to y) !in water && (x to y) !in trees }

        val conveyors = buildMap<Pair<Int, Int>, ConveyorKind> {
            listOf(3 to 4, 4 to 4, 6 to 4, 11 to 0, 12 to 0, 20 to 0, 21 to 0, 22 to 0).forEach {
                if (it in pathSet) put(it, ConveyorKind.BOOST)
            }
            listOf(3 to 5, 4 to 5, 5 to 5, 6 to 5, 14 to 5, 15 to 5, 16 to 5).forEach {
                if (it in pathSet) put(it, ConveyorKind.REVERSE)
            }
        }

        GameMapDef(
            id = "frost_valley",
            name = "冰晶雪谷",
            subtitle = "3出怪口 · 串联三回环+冰滑逆风",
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
     * Map 4: 「樱花秘境」 - 24×6 宽阔右延大格 · 对称双风车大回环
     */
    val SAKURA_SANCTUARY: GameMapDef = run {
        val cols = 24
        val rows = 6
        val paths = listOf(
            // 左门：先绕左侧大回环再翻越北桥环绕中心神殿
            buildPath(
                listOf(
                    0 to 2, 9 to 2, 9 to 0, 2 to 0, 2 to 4, 6 to 4, 6 to 1, 15 to 1, 15 to 3, 12 to 3, 12 to 2
                )
            ),
            // 右门：对称绕右侧大回环再切南桥反包中心神殿
            buildPath(
                listOf(
                    23 to 3, 14 to 3, 14 to 5, 21 to 5, 21 to 1, 18 to 1, 18 to 4, 8 to 4, 8 to 2, 12 to 2
                )
            )
        )
        val pathSet = paths.flatten().toSet()
        val water = setOf(
            0 to 0, 23 to 0, 0 to 5, 23 to 5
        ).filterNot { it in pathSet }.toSet()

        val trees = setOf(
            1 to 0, 22 to 0, 1 to 5, 22 to 5
        ).filterNot { it in pathSet || it in water }.toSet()

        val obstacles = listOf(
            Triple(3, 1, ObstacleKind.GOLDEN_CHEST),
            Triple(5, 1, ObstacleKind.STONE_LANTERN),
            Triple(4, 3, ObstacleKind.SHRINE_SEAL),
            Triple(7, 3, ObstacleKind.GOLDEN_CHEST),
            Triple(10, 0, ObstacleKind.GOLDEN_CHEST),
            Triple(13, 0, ObstacleKind.SHRINE_SEAL),
            Triple(10, 3, ObstacleKind.GOLDEN_CHEST),
            Triple(11, 2, ObstacleKind.BAMBOO_CLUMP),
            Triple(16, 2, ObstacleKind.GOLDEN_CHEST),
            Triple(19, 2, ObstacleKind.GOLDEN_CHEST),
            Triple(20, 4, ObstacleKind.SHRINE_SEAL),
            Triple(16, 4, ObstacleKind.GOLDEN_CHEST),
            Triple(10, 5, ObstacleKind.STONE_LANTERN),
            Triple(12, 5, ObstacleKind.GOLDEN_CHEST),
            Triple(19, 0, ObstacleKind.GOLDEN_CHEST)
        )
            .distinctBy { it.first to it.second }
            .filter { (x, y, _) -> (x to y) !in pathSet && (x to y) !in water && (x to y) !in trees }

        val conveyors = buildMap<Pair<Int, Int>, ConveyorKind> {
            listOf(3 to 0, 4 to 0, 5 to 0, 6 to 0, 7 to 0, 16 to 5, 17 to 5, 18 to 5, 19 to 5, 20 to 5).forEach {
                if (it in pathSet) put(it, ConveyorKind.BOOST)
            }
            listOf(10 to 1, 11 to 1, 12 to 1, 13 to 1, 10 to 4, 11 to 4, 12 to 4, 13 to 4).forEach {
                if (it in pathSet) put(it, ConveyorKind.REVERSE)
            }
        }

        GameMapDef(
            id = "sakura_sanctuary",
            name = "樱花秘境",
            subtitle = "2出怪口 · 对称双风车回环+樱风带",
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
     * Map 5: 「熔岩堡垒」 - 24×6 宽阔右延大格 · 四方烈焰回环围城
     */
    val VOLCANO_FORTRESS: GameMapDef = run {
        val cols = 24
        val rows = 6
        val paths = listOf(
            // 西北门：左翼盘旋小环后东进王座
            buildPath(
                listOf(
                    4 to 0, 4 to 2, 1 to 2, 1 to 4, 7 to 4, 7 to 1, 10 to 1, 10 to 2, 12 to 2
                )
            ),
            // 东北门：右翼顶环折返压入王座
            buildPath(
                listOf(
                    23 to 1, 17 to 1, 17 to 3, 21 to 3, 21 to 0, 14 to 0, 14 to 2, 12 to 2
                )
            ),
            // 东南门：右下角大环绕后切入南桥攻向王座
            buildPath(
                listOf(
                    20 to 5, 20 to 2, 23 to 2, 23 to 4, 16 to 4, 16 to 5, 12 to 5, 12 to 2
                )
            ),
            // 西南门：左下角穿环合围王座
            buildPath(
                listOf(
                    0 to 5, 5 to 5, 5 to 1, 9 to 1, 9 to 5, 12 to 5, 12 to 2
                )
            )
        )
        val pathSet = paths.flatten().toSet()
        val water = setOf(
            0 to 0, 23 to 0, 23 to 5, 11 to 0
        ).filterNot { it in pathSet }.toSet()

        val trees = setOf(
            2 to 0, 12 to 0, 19 to 0, 14 to 5
        ).filterNot { it in pathSet || it in water }.toSet()

        val obstacles = listOf(
            Triple(3, 3, ObstacleKind.GOLDEN_CHEST),
            Triple(6, 2, ObstacleKind.SHRINE_SEAL),
            Triple(8, 2, ObstacleKind.GOLDEN_CHEST),
            Triple(8, 4, ObstacleKind.STONE_LANTERN),
            Triple(11, 3, ObstacleKind.GOLDEN_CHEST),
            Triple(13, 3, ObstacleKind.SHRINE_SEAL),
            Triple(15, 2, ObstacleKind.GOLDEN_CHEST),
            Triple(16, 2, ObstacleKind.BAMBOO_CLUMP),
            Triple(18, 2, ObstacleKind.GOLDEN_CHEST),
            Triple(22, 3, ObstacleKind.GOLDEN_CHEST),
            Triple(18, 5, ObstacleKind.SHRINE_SEAL),
            Triple(15, 3, ObstacleKind.GOLDEN_CHEST),
            Triple(1, 0, ObstacleKind.GOLDEN_CHEST),
            Triple(22, 0, ObstacleKind.STONE_LANTERN)
        )
            .distinctBy { it.first to it.second }
            .filter { (x, y, _) -> (x to y) !in pathSet && (x to y) !in water && (x to y) !in trees }

        val conveyors = buildMap<Pair<Int, Int>, ConveyorKind> {
            listOf(2 to 4, 3 to 4, 4 to 4, 15 to 0, 16 to 0, 17 to 0, 18 to 0, 19 to 0, 20 to 0, 21 to 2, 22 to 2).forEach {
                if (it in pathSet) put(it, ConveyorKind.BOOST)
            }
            listOf(6 to 1, 8 to 1, 18 to 3, 19 to 3, 12 to 3, 12 to 4, 2 to 5, 3 to 5, 4 to 5).forEach {
                if (it in pathSet) put(it, ConveyorKind.REVERSE)
            }
        }

        GameMapDef(
            id = "volcano_fortress",
            name = "熔岩堡垒",
            subtitle = "4出怪口 · 四方回环围城+熔岩带",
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
