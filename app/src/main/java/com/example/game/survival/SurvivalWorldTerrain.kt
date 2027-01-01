package com.example.game.survival

import kotlin.math.abs

/**
 * Shared deterministic collision layout for the visible settlement map.
 * Coordinates are normalized to the map canvas (0f..1f).
 */
internal object SurvivalWorldTerrain {
    enum class Biome(val displayName: String) {
        FOREST("🌲 森林"), PLAINS("🌿 草原"), DESERT("🏜️ 荒漠"),
        SNOW("❄️ 雪原"), SWAMP("🐸 沼泽")
    }

    /** Deterministic biome bands with a safe grassland hub around the settlement. */
    fun biomeAt(x: Float, y: Float): Biome {
        val dx = x - 0.5f
        val dy = y - 0.55f
        if (dx * dx + dy * dy < 0.13f * 0.13f) return Biome.PLAINS
        return when {
            x < 0.46f && y < 0.52f -> Biome.FOREST
            x >= 0.54f && y < 0.52f -> Biome.SNOW
            x < 0.46f && y >= 0.52f -> Biome.SWAMP
            else -> Biome.DESERT
        }
    }

    const val FOG_COLUMNS = 24
    const val FOG_ROWS = 16
    const val VISION_RADIUS = 3.25f

    fun tileIndex(column: Int, row: Int): Int = row * FOG_COLUMNS + column

    fun revealTiles(previous: Set<Int>, x: Float, y: Float): Set<Int> {
        val centerColumn = (x.coerceIn(0f, 0.999f) * FOG_COLUMNS).toInt()
        val centerRow = (y.coerceIn(0f, 0.999f) * FOG_ROWS).toInt()
        val revealed = previous.toMutableSet()
        for (row in (centerRow - 4).coerceAtLeast(0)..(centerRow + 4).coerceAtMost(FOG_ROWS - 1)) {
            for (column in (centerColumn - 4).coerceAtLeast(0)..(centerColumn + 4).coerceAtMost(FOG_COLUMNS - 1)) {
                val dx = column - centerColumn
                val dy = row - centerRow
                if (dx * dx + dy * dy <= 4 * 4) revealed += tileIndex(column, row)
            }
        }
        return revealed
    }

    fun isTileExplored(explored: Set<Int>, column: Int, row: Int): Boolean =
        tileIndex(column, row) in explored

    fun isTileVisible(column: Int, row: Int, x: Float, y: Float): Boolean {
        val centerX = (column + 0.5f) / FOG_COLUMNS
        val centerY = (row + 0.5f) / FOG_ROWS
        val dx = (centerX - x) * FOG_COLUMNS
        val dy = (centerY - y) * FOG_ROWS
        return dx * dx + dy * dy <= VISION_RADIUS * VISION_RADIUS
    }

    private val ponds = listOf(
        0.13f to 0.25f,
        0.86f to 0.72f,
        0.91f to 0.18f
    )

    private val trees = listOf(
        0.06f to 0.12f, 0.12f to 0.10f, 0.20f to 0.08f, 0.30f to 0.10f,
        0.73f to 0.09f, 0.82f to 0.11f, 0.94f to 0.10f, 0.97f to 0.25f,
        0.05f to 0.55f, 0.10f to 0.67f, 0.91f to 0.53f, 0.96f to 0.62f,
        0.08f to 0.88f, 0.17f to 0.91f, 0.83f to 0.90f, 0.93f to 0.86f
    )

    fun isWater(x: Float, y: Float): Boolean = ponds.any { (px, py) ->
        val dx = (x - px) / 0.105f
        val dy = (y - py) / 0.13f
        dx * dx + dy * dy < 1f
    }

    fun isTree(x: Float, y: Float, clearedTrees: Set<Pair<Float, Float>> = emptySet()): Boolean =
        trees.any { (tx, ty) ->
            (tx to ty) !in clearedTrees &&
                kotlin.math.hypot((x - tx).toDouble(), (y - ty).toDouble()) < 0.035
        }

    fun isTrail(x: Float, y: Float): Boolean {
        val mainTrail = abs(y - (0.78f - 0.48f * x + 0.13f * kotlin.math.sin(x * 8f))) < 0.025f
        val campTrail = abs(x - 0.5f) < 0.025f && y in 0.55f..0.91f
        return mainTrail || campTrail
    }

    fun isWalkable(x: Float, y: Float, clearedTrees: Set<Pair<Float, Float>> = emptySet()): Boolean =
        x in 0.05f..0.95f && y in 0.08f..0.92f && !isWater(x, y) && !isTree(x, y, clearedTrees)
}
