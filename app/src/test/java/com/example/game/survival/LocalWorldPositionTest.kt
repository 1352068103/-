package com.example.game.survival

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class LocalWorldPositionTest {
    @Test
    fun convertsLegacyPlayerCoordinatesToWorldMeters() {
        val world = LocalWorldPosition.fromNormalized(0.5, 0.55)
        assertEquals(512.0, world.xMeters, 0.0)
        assertEquals(563.2, world.yMeters, 0.000001)
    }

    @Test
    fun roundTripsLegacyCoordinatesWithoutClamping() {
        val original = LocalWorldPosition.fromNormalized(1.25, -0.2)
        val restored = original.toLegacyNormalized()
        assertEquals(1.25, restored.first, 0.000001)
        assertEquals(-0.2, restored.second, 0.000001)
    }

    @Test
    fun rejectsNonFiniteCoordinates() {
        assertThrows(IllegalArgumentException::class.java) {
            LocalWorldPosition(Double.NaN, 0.0)
        }
        assertThrows(IllegalArgumentException::class.java) {
            LocalWorldPosition.fromNormalized(0.0, Double.POSITIVE_INFINITY)
        }
    }
}
