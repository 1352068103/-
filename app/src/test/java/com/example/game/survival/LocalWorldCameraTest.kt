package com.example.game.survival

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LocalWorldCameraTest {
    @Test
    fun pixelPanMovesCameraInWorldMeters() {
        val camera = LocalWorldCamera(centerX = 100.0, centerY = 200.0, pixelsPerMeter = 2.0)
            .panByPixels(20.0, -10.0)
        assertEquals(90.0, camera.centerX, 0.0001)
        assertEquals(205.0, camera.centerY, 0.0001)
    }

    @Test
    fun zoomAtKeepsFocalWorldCoordinateFixed() {
        val camera = LocalWorldCamera(100.0, 200.0, 1.0)
        val zoomed = camera.zoomAt(2.0, 75.0, 25.0, 100.0, 100.0)
        val beforeX = camera.centerX + (75.0 - 50.0) / camera.pixelsPerMeter
        val beforeY = camera.centerY + (25.0 - 50.0) / camera.pixelsPerMeter
        val afterX = zoomed.centerX + (75.0 - 50.0) / zoomed.pixelsPerMeter
        val afterY = zoomed.centerY + (25.0 - 50.0) / zoomed.pixelsPerMeter
        assertEquals(beforeX, afterX, 0.0001)
        assertEquals(beforeY, afterY, 0.0001)
    }

    @Test
    fun viewportChunkSetFollowsCameraBeyondAuthoredCity() {
        val camera = LocalWorldCamera(centerX = 2_000.0, centerY = -500.0, pixelsPerMeter = 1.0)
        val chunks = camera.visibleChunks(320.0, 240.0, preloadRadius = 0)
        assertTrue(chunks.isNotEmpty())
        assertTrue(chunks.all { it.x >= 28 && it.y <= -3 })
    }

    @Test
    fun zoomIsClampedToSupportedRange() {
        assertEquals(8.0, LocalWorldCamera().zoomAt(1000.0, 0.0, 0.0, 100.0, 100.0).pixelsPerMeter, 0.0)
        assertEquals(0.08, LocalWorldCamera().zoomAt(0.001, 0.0, 0.0, 100.0, 100.0).pixelsPerMeter, 0.0)
    }
}
