package com.example.game.survival

import kotlin.math.abs

/**
 * Shared deterministic collision layout for the visible settlement map.
 * Coordinates are normalized to the map canvas (0f..1f).
 */
internal object SurvivalWorldTerrain {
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
