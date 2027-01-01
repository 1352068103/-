package com.example.game.survival

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LocalWorldCameraTest {
    @Test fun pixelPanMovesCameraInWorldMeters() {
        val camera = LocalWorldCamera(100.0, 200.0, 2.0).panByPixels(20.0, -10.0)
        assertEquals(90.0, camera.centerX, 0.0001)
        assertEquals(205.0, camera.centerY, 0.0001)
    }

    @Test fun zoomAtKeepsFocalWorldCoordinateFixed() {
        val camera = LocalWorldCamera(100.0, 200.0, 1.0, 37.0)
        val before = camera.screenToWorld(75.0, 25.0, 100.0, 100.0)
        val after = camera.zoomAt(2.0, 75.0, 25.0, 100.0, 100.0).screenToWorld(75.0, 25.0, 100.0, 100.0)
        assertEquals(before.xMeters, after.xMeters, 0.0001)
        assertEquals(before.yMeters, after.yMeters, 0.0001)
    }

    @Test fun rotationAtKeepsFocalWorldCoordinateFixed() {
        val camera = LocalWorldCamera(100.0, 200.0, 1.0)
        val before = camera.screenToWorld(75.0, 25.0, 100.0, 100.0)
        val rotated = camera.rotateAt(90.0, 75.0, 25.0, 100.0, 100.0)
        val after = rotated.screenToWorld(75.0, 25.0, 100.0, 100.0)
        assertEquals(before.xMeters, after.xMeters, 0.0001)
        assertEquals(before.yMeters, after.yMeters, 0.0001)
        assertEquals(90.0, rotated.rotationDegrees, 0.0001)
    }

    @Test fun screenAndWorldCoordinatesRoundTripAtAnyRotation() {
        val camera = LocalWorldCamera(512.0, -128.0, 1.7, -42.0)
        val world = LocalWorldPosition(630.0, 24.0)
        val screen = camera.worldToScreen(world, 720.0, 480.0)
        val restored = camera.screenToWorld(screen.first, screen.second, 720.0, 480.0)
        assertEquals(world.xMeters, restored.xMeters, 0.0001)
        assertEquals(world.yMeters, restored.yMeters, 0.0001)
    }

    @Test fun rotatedViewportLoadsItsExpandedChunkBounds() {
        val camera = LocalWorldCamera(2_000.0, -500.0, 1.0)
        assertTrue(camera.copy(rotationDegrees = 45.0).visibleChunks(320.0, 240.0, 0).size >= camera.visibleChunks(320.0, 240.0, 0).size)
    }

    @Test fun viewportChunkSetFollowsCameraBeyondAuthoredCity() {
        val chunks = LocalWorldCamera(2_000.0, -500.0, 1.0).visibleChunks(320.0, 240.0, 0)
        assertTrue(chunks.isNotEmpty())
        assertTrue(chunks.all { it.x >= 28 && it.y <= -3 })
    }

    @Test fun zoomIsClampedToSupportedRange() {
        assertEquals(8.0, LocalWorldCamera().zoomAt(1000.0, 0.0, 0.0, 100.0, 100.0).pixelsPerMeter, 0.0)
        assertEquals(0.08, LocalWorldCamera().zoomAt(0.001, 0.0, 0.0, 100.0, 100.0).pixelsPerMeter, 0.0)
    }
    @Test fun panUsesRotatedScreenAxes() {
        val camera = LocalWorldCamera(100.0, 200.0, 2.0, 90.0).panByPixels(20.0, 0.0)
        assertEquals(100.0, camera.centerX, 0.0001)
        assertEquals(210.0, camera.centerY, 0.0001)
    }

    @Test fun rotateAtNormalizesAnglesAcrossFullTurns() {
        val camera = LocalWorldCamera(rotationDegrees = 170.0).rotateAt(30.0, 50.0, 50.0, 100.0, 100.0)
        assertEquals(-160.0, camera.rotationDegrees, 0.0001)
    }
}
