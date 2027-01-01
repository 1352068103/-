package com.example.game.survival

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LocalWorldElevationTest {
    @Test fun heightIsDeterministicAndFiniteAcrossNegativeCoordinates() {
        val first = LocalWorldElevation.heightMeters(-128.0, -64.0)
        assertTrue(first.isFinite())
        assertEquals(first, LocalWorldElevation.heightMeters(-128.0, -64.0), 0.0)
    }

    @Test fun heightFieldIsContinuousAcrossChunkBoundary() {
        val boundary = LocalWorldGrid.CHUNK_SIZE_METERS
        val left = LocalWorldElevation.heightMeters(boundary - 0.001, 96.0)
        val right = LocalWorldElevation.heightMeters(boundary + 0.001, 96.0)
        assertTrue(kotlin.math.abs(left - right) < 0.01)
    }

    @Test fun heightAndSlopeStayWithinSupportedRange() {
        for (x in -512..1536 step 64) for (y in -512..1536 step 64) {
            val height = LocalWorldElevation.heightMeters(x.toDouble(), y.toDouble())
            val slope = LocalWorldElevation.slopeMetersPerMeter(x.toDouble(), y.toDouble())
            assertTrue(height in 0.0..LocalWorldElevation.MAX_HEIGHT_METERS)
            assertTrue(slope.isFinite() && slope >= 0.0)
        }
    }
}
