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

    @Test fun polygonHoleIsExcludedFromCountry() {
        val outer = listOf(
            100.0 to 0.0, 110.0 to 0.0, 110.0 to 10.0, 100.0 to 10.0
        )
        val hole = listOf(
            103.0 to 3.0, 107.0 to 3.0, 107.0 to 7.0, 103.0 to 7.0
        )
        assertTrue(GlobalCountryGeometry.containsPolygon(WorldGeoPoint(1.0, 101.0), outer, listOf(hole)))
        assertFalse(GlobalCountryGeometry.containsPolygon(WorldGeoPoint(5.0, 105.0), outer, listOf(hole)))
        assertFalse(GlobalCountryGeometry.containsPolygon(WorldGeoPoint(12.0, 105.0), outer, listOf(hole)))
    }
    
    @Test fun antimeridianRingUnwrapsIntoShortContinuousShape() {
        val ring = listOf(
            179.0 to -16.0, -179.0 to -16.0, -179.0 to -18.0, 179.0 to -18.0, 179.0 to -16.0
        )
        val unwrapped = GlobalCountryGeometry.unwrapRing(ring)
        assertTrue(unwrapped.zipWithNext().all { (a, b) -> kotlin.math.abs(b.first - a.first) <= 180.0 })
        assertTrue(unwrapped.maxOf { it.first } - unwrapped.minOf { it.first } < 5.0)
    }

    @Test fun holeRingAlignsWithOuterRingAcrossAntimeridian() {
        val outer = GlobalCountryGeometry.unwrapRing(
            listOf(178.0 to -20.0, -178.0 to -20.0, -178.0 to -10.0, 178.0 to -10.0)
        )
        val hole = GlobalCountryGeometry.unwrapRing(
            listOf(-179.0 to -18.0, -178.5 to -18.0, -178.5 to -17.0, -179.0 to -17.0)
        )
        val aligned = GlobalCountryGeometry.alignRingTo(outer, hole)
        val outerCenter = (outer.minOf { it.first } + outer.maxOf { it.first }) / 2.0
        val holeCenter = (aligned.minOf { it.first } + aligned.maxOf { it.first }) / 2.0
        assertTrue(kotlin.math.abs(outerCenter - holeCenter) < 10.0)
    }
}