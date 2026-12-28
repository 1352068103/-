package com.example.game.survival

import kotlin.math.hypot

data class HousingRecomputeResult(
    val houses: List<TerrariaHouse>,
    val allEnclosedRegions: List<TerrariaHouse>
)

object TerrariaHousingSolver {

    private val dirs = arrayOf(1 to 0, -1 to 0, 0 to 1, 0 to -1)

    fun isPerimeterBarrier(piece: HousePieceType?): Boolean =
        piece == HousePieceType.WOOD_WALL ||
            piece == HousePieceType.STONE_WALL ||
            piece == HousePieceType.BRICK_WALL ||
            piece == HousePieceType.OBSIDIAN_WALL ||
            piece == HousePieceType.GLASS_WINDOW ||
            piece == HousePieceType.WOOD_DOOR

    fun recompute(
        mapWidth: Int,
        mapHeight: Int,
        houseTiles: Map<Pair<Int, Int>, HouseTile>,
        backwalls: Set<Pair<Int, Int>>,
        worldObjects: List<WorldObject>
    ): HousingRecomputeResult {
        val outside = Array(mapWidth) { BooleanArray(mapHeight) }
        val queue = ArrayDeque<Pair<Int, Int>>()

        fun tryEnqueueOutside(x: Int, y: Int) {
            if (x !in 0 until mapWidth || y !in 0 until mapHeight) return
            if (outside[x][y]) return
            if (isPerimeterBarrier(houseTiles[x to y]?.piece)) return
            outside[x][y] = true
            queue.addLast(x to y)
        }

        for (x in 0 until mapWidth) {
            tryEnqueueOutside(x, 0)
            tryEnqueueOutside(x, mapHeight - 1)
        }
        for (y in 0 until mapHeight) {
            tryEnqueueOutside(0, y)
            tryEnqueueOutside(mapWidth - 1, y)
        }

        while (queue.isNotEmpty()) {
            val (cx, cy) = queue.removeFirst()
            for ((dx, dy) in dirs) {
                tryEnqueueOutside(cx + dx, cy + dy)
            }
        }

        val visited = Array(mapWidth) { BooleanArray(mapHeight) }
        val allRegions = mutableListOf<TerrariaHouse>()
        var regionId = 1

        for (x in 1 until mapWidth - 1) {
            for (y in 1 until mapHeight - 1) {
                if (outside[x][y] || visited[x][y]) continue
                if (isPerimeterBarrier(houseTiles[x to y]?.piece)) continue

                val component = linkedSetOf<Pair<Int, Int>>()
                val compQueue = ArrayDeque<Pair<Int, Int>>()
                visited[x][y] = true
                compQueue.addLast(x to y)

                while (compQueue.isNotEmpty()) {
                    val (cx, cy) = compQueue.removeFirst()
                    component.add(cx to cy)
                    for ((dx, dy) in dirs) {
                        val nx = cx + dx
                        val ny = cy + dy
                        if (nx in 0 until mapWidth && ny in 0 until mapHeight &&
                            !outside[nx][ny] && !visited[nx][ny] &&
                            !isPerimeterBarrier(houseTiles[nx to ny]?.piece)
                        ) {
                            visited[nx][ny] = true
                            compQueue.addLast(nx to ny)
                        }
                    }
                }

                if (component.size < 4 || component.size > 90) {
                    val cx = component.map { it.first + 0.5f }.average().toFloat()
                    val cy = component.map { it.second + 0.5f }.average().toFloat()
                    val reason = if (component.size < 4) "❌ 空间太小(需至少4格室内空间)" else "❌ 房间过大(超过90格)"
                    allRegions.add(TerrariaHouse(regionId++, component, cx, cy, false, reason))
                    continue
                }

                // Collect bounding perimeter wall tiles around the interior
                val perimeterCoords = linkedSetOf<Pair<Int, Int>>()
                for ((ix, iy) in component) {
                    for (dx in -1..1) {
                        for (dy in -1..1) {
                            if (dx == 0 && dy == 0) continue
                            val px = ix + dx
                            val py = iy + dy
                            if ((px to py) !in component) {
                                perimeterCoords.add(px to py)
                            }
                        }
                    }
                }

                val hasDoor = perimeterCoords.any { houseTiles[it]?.piece == HousePieceType.WOOD_DOOR } ||
                    component.any { houseTiles[it]?.piece == HousePieceType.WOOD_DOOR }

                val backwallCount = component.count { it in backwalls }
                val hasEnoughBackwalls = backwallCount >= component.size

                val hasTorch = component.any { houseTiles[it]?.piece == HousePieceType.WALL_TORCH } ||
                    perimeterCoords.any { houseTiles[it]?.piece == HousePieceType.WALL_TORCH } ||
                    worldObjects.any { obj ->
                        obj.kind == WorldObjectKind.CAMPFIRE && obj.fuelTimeSec > 0f &&
                            component.any { (ix, iy) -> hypot(obj.x - (ix + 0.5f), obj.y - (iy + 0.5f)) < 1.6f }
                    }

                val hasFurniture = component.any {
                    val p = houseTiles[it]?.piece
                    p == HousePieceType.FURNITURE_SET || p == HousePieceType.WORKBENCH
                }

                val missing = mutableListOf<String>()
                if (!hasEnoughBackwalls) missing.add("木质背景墙(还差${component.size - backwallCount}格)")
                if (!hasDoor) missing.add("木门")
                if (!hasTorch) missing.add("光源(壁挂火把)")
                if (!hasFurniture) missing.add("桌椅或工作台")

                val centerX = component.map { it.first + 0.5f }.average().toFloat()
                val centerY = component.map { it.second + 0.5f }.average().toFloat()
                val valid = missing.isEmpty()
                val status = if (valid) {
                    "✅ 这是一间合格的泰拉安全屋！(面积${component.size}格)"
                } else {
                    "❌ 房屋不合格：缺少 ${missing.joinToString("、")}"
                }

                allRegions.add(
                    TerrariaHouse(
                        id = regionId++,
                        interiorTiles = component,
                        centerX = centerX,
                        centerY = centerY,
                        isValid = valid,
                        statusText = status
                    )
                )
            }
        }

        val npcPool = TerrariaNpcKind.entries
        var npcIndex = 0
        val validAssigned = mutableListOf<TerrariaHouse>()
        val finalAll = allRegions.map { region ->
            if (region.isValid) {
                val npc = npcPool[npcIndex % npcPool.size]
                npcIndex++
                val upgraded = region.copy(residentNpc = npc)
                validAssigned.add(upgraded)
                upgraded
            } else {
                region
            }
        }

        return HousingRecomputeResult(houses = validAssigned, allEnclosedRegions = finalAll)
    }
}
