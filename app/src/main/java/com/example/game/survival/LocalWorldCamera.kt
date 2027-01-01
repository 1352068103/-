package com.example.game.survival

import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/** 2.5D camera: simulation stays on the metric XY plane; rotation is presentation-only. */
internal data class LocalWorldCamera(
    val centerX: Double = 512.0,
    val centerY: Double = 512.0,
    val pixelsPerMeter: Double = 0.75,
    val rotationDegrees: Double = 0.0
) {
    init {
        require(centerX.isFinite() && centerY.isFinite()) { "Camera coordinates must be finite" }
        require(pixelsPerMeter.isFinite() && pixelsPerMeter > 0.0) { "Camera zoom must be positive" }
        require(rotationDegrees.isFinite()) { "Camera rotation must be finite" }
    }

    private fun screenDeltaToWorld(dx: Double, dy: Double): Pair<Double, Double> {
        val radians = Math.toRadians(rotationDegrees)
        val c = cos(radians)
        val s = sin(radians)
        return ((c * dx + s * dy) / pixelsPerMeter) to ((-s * dx + c * dy) / pixelsPerMeter)
    }

    fun screenToWorld(screenX: Double, screenY: Double, viewportWidth: Double, viewportHeight: Double): LocalWorldPosition {
        require(screenX.isFinite() && screenY.isFinite())
        require(viewportWidth.isFinite() && viewportHeight.isFinite() && viewportWidth > 0.0 && viewportHeight > 0.0)
        val (dx, dy) = screenDeltaToWorld(screenX - viewportWidth / 2.0, screenY - viewportHeight / 2.0)
        return LocalWorldPosition(centerX + dx, centerY + dy)
    }

    fun worldToScreen(position: LocalWorldPosition, viewportWidth: Double, viewportHeight: Double): Pair<Double, Double> {
        require(viewportWidth.isFinite() && viewportHeight.isFinite() && viewportWidth > 0.0 && viewportHeight > 0.0)
        val dx = (position.xMeters - centerX) * pixelsPerMeter
        val dy = (position.yMeters - centerY) * pixelsPerMeter
        val radians = Math.toRadians(rotationDegrees)
        val c = cos(radians)
        val s = sin(radians)
        return (viewportWidth / 2.0 + c * dx - s * dy) to (viewportHeight / 2.0 + s * dx + c * dy)
    }

    fun panByPixels(deltaX: Double, deltaY: Double): LocalWorldCamera {
        require(deltaX.isFinite() && deltaY.isFinite()) { "Pan delta must be finite" }
        val (worldX, worldY) = screenDeltaToWorld(deltaX, deltaY)
        return copy(centerX = centerX - worldX, centerY = centerY - worldY)
    }

    fun zoomAt(factor: Double, focalX: Double, focalY: Double, viewportWidth: Double, viewportHeight: Double): LocalWorldCamera {
        require(factor.isFinite() && factor > 0.0)
        val anchor = screenToWorld(focalX, focalY, viewportWidth, viewportHeight)
        val provisional = copy(pixelsPerMeter = (pixelsPerMeter * factor).coerceIn(0.08, 8.0))
        val offset = provisional.screenToWorld(focalX, focalY, viewportWidth, viewportHeight)
        return provisional.copy(
            centerX = provisional.centerX + anchor.xMeters - offset.xMeters,
            centerY = provisional.centerY + anchor.yMeters - offset.yMeters
        )
    }

    fun rotateAt(deltaDegrees: Double, focalX: Double, focalY: Double, viewportWidth: Double, viewportHeight: Double): LocalWorldCamera {
        require(deltaDegrees.isFinite())
        val anchor = screenToWorld(focalX, focalY, viewportWidth, viewportHeight)
        val normalized = ((rotationDegrees + deltaDegrees + 180.0) % 360.0 + 360.0) % 360.0 - 180.0
        val provisional = copy(rotationDegrees = normalized)
        val offset = provisional.screenToWorld(focalX, focalY, viewportWidth, viewportHeight)
        return provisional.copy(
            centerX = provisional.centerX + anchor.xMeters - offset.xMeters,
            centerY = provisional.centerY + anchor.yMeters - offset.yMeters
        )
    }

    fun visibleChunks(viewportWidthPx: Double, viewportHeightPx: Double, preloadRadius: Int = 1): List<LocalChunkAddress> {
        require(viewportWidthPx.isFinite() && viewportWidthPx > 0.0)
        require(viewportHeightPx.isFinite() && viewportHeightPx > 0.0)
        require(preloadRadius >= 0)
        val radians = Math.toRadians(rotationDegrees)
        val c = abs(cos(radians))
        val s = abs(sin(radians))
        val halfWidthMeters = (c * viewportWidthPx + s * viewportHeightPx) / pixelsPerMeter / 2.0
        val halfHeightMeters = (s * viewportWidthPx + c * viewportHeightPx) / pixelsPerMeter / 2.0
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
