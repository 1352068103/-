package com.example.game.survival

/**
 * Compatibility bridge between legacy 0..1 local-map coordinates and the
 * meter-based streamed world. Values are intentionally not clamped so camera
 * exploration can continue beyond the original authored 1,024m square.
 */
internal data class LocalWorldPosition(val xMeters: Double, val yMeters: Double) {
    init {
        require(xMeters.isFinite() && yMeters.isFinite()) { "World coordinates must be finite" }
    }

    fun toLegacyNormalized(): Pair<Double, Double> =
        xMeters / LEGACY_WORLD_SIZE_METERS to yMeters / LEGACY_WORLD_SIZE_METERS

    companion object {
        const val LEGACY_WORLD_SIZE_METERS = 1_024.0

        fun fromNormalized(x: Double, y: Double): LocalWorldPosition {
            require(x.isFinite() && y.isFinite()) { "Normalized coordinates must be finite" }
            return LocalWorldPosition(
                x * LEGACY_WORLD_SIZE_METERS,
                y * LEGACY_WORLD_SIZE_METERS
            )
        }
    }
}
