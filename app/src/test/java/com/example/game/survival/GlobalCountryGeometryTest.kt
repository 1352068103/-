package com.example.game.survival

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GlobalCountryGeometryTest {
    private val singapore = listOf(
        103.6 to 1.1, 104.1 to 1.1, 104.1 to 1.5, 103.6 to 1.5
    )

    @Test fun pointInsideCountryRingIsRecognized() {
        assertTrue(GlobalCountryGeometry.contains(WorldGeoPoint(1.3, 103.85), singapore))
    }

    @Test fun pointOutsideCountryRingIsRejected() {
        assertFalse(GlobalCountryGeometry.contains(WorldGeoPoint(2.0, 103.85), singapore))
    }

    @Test fun antimeridianIslandRingIsRecognizedFromEitherSide() {
        val fijiLikeRing = listOf(
            179.0 to -16.0, -179.0 to -16.0, -179.0 to -18.0, 179.0 to -18.0
        )
        assertTrue(GlobalCountryGeometry.contains(WorldGeoPoint(-17.0, 179.5), fijiLikeRing))
        assertTrue(GlobalCountryGeometry.contains(WorldGeoPoint(-17.0, -179.5), fijiLikeRing))
    }

    @Test fun pointOnCountryBoundaryIsIncluded() {
        assertTrue(GlobalCountryGeometry.contains(WorldGeoPoint(1.3, 103.6), singapore))
    }

    @Test fun invalidRingCannotContainPoint() {
        assertFalse(GlobalCountryGeometry.contains(WorldGeoPoint(0.0, 0.0), listOf(0.0 to 0.0, 1.0 to 1.0)))
    }
}
