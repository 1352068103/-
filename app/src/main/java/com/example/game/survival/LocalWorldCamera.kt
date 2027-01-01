package com.example.game.survival

import kotlin.math.ceil
import kotlin.math.floor

/** Camera is expressed in world metres; pixelsPerMeter controls the rendered zoom. */
internal data class LocalWorldCamera(
    val centerX: Double = 512.0,
    val centerY: Double = 512.0,
    val pixelsPerMeter: Double = 0.75
) {
    init {
        require(centerX.isFinite() && centerY.isFinite()) { "Camera coordinates must be finite" }
        require(pixelsPerMeter.isFinite() && pixelsPerMeter > 0.0) { "Camera zoom must be positive" }
    }

    fun panByPixels(deltaX: Double, deltaY: Double): LocalWorldCamera {
        require(deltaX.isFinite() && deltaY.isFinite()) { "Pan delta must be finite" }
        return copy(
            centerX = centerX - deltaX / pixelsPerMeter,
            centerY = centerY - deltaY / pixelsPerMeter
        )
    }

    /** Zoom around a screen-space focal point while keeping its world position stationary. */
    fun zoomAt(
        factor: Double,
        focalX: Double,
        focalY: Double,
        viewportWidth: Double,
        viewportHeight: Double
    ): LocalWorldCamera {
        require(factor.isFinite() && factor > 0.0)
        require(focalX.isFinite() && focalY.isFinite())
        require(viewportWidth.isFinite() && viewportHeight.isFinite())
        val nextZoom = (pixelsPerMeter * factor).coerceIn(0.08, 8.0)
        val worldX = centerX + (focalX - viewportWidth / 2.0) / pixelsPerMeter
        val worldY = centerY + (focalY - viewportHeight / 2.0) / pixelsPerMeter
        return copy(
            centerX = worldX - (focalX - viewportWidth / 2.0) / nextZoom,
            centerY = worldY - (focalY - viewportHeight / 2.0) / nextZoom,
            pixelsPerMeter = nextZoom
        )
    }

    fun visibleChunks(
        viewportWidthPx: Double,
        viewportHeightPx: Double,
        preloadRadius: Int = 1
    ): List<LocalChunkAddress> {
        require(viewportWidthPx.isFinite() && viewportWidthPx > 0.0)
        require(viewportHeightPx.isFinite() && viewportHeightPx > 0.0)
        require(preloadRadius >= 0)
        val halfWidthMeters = viewportWidthPx / pixelsPerMeter / 2.0
        val halfHeightMeters = viewportHeightPx / pixelsPerMeter / 2.0
        val minTile = LocalWorldGrid.tileAtMeters(centerX - halfWidthMeters, centerY - halfHeightMeters)
        val maxTile = LocalWorldGrid.tileAtMeters(centerX + halfWidthMeters, centerY + halfHeightMeters)
        val minChunk = LocalWorldGrid.chunkOf(minTile)
        val maxChunk = LocalWorldGrid.chunkOf(maxTile)
        val left = minChunk.x - preloadRadius
        val top = minChunk.y - preloadRadius
        val right = maxChunk.x + preloadRadius
        val bottom = maxChunk.y + preloadRadius
        val result = ArrayList<LocalChunkAddress>((right - left + 1) * (bottom - top + 1))
        for (y in top..bottom) for (x in left..right) result += LocalChunkAddress(x, y)
        return result
    }
}
