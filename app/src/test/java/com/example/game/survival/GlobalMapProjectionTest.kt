package com.example.game.survival

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class GlobalMapProjectionTest {
    @Test fun viewportCenterMapsToNullIsland() {
        val point = GlobalMapProjection.screenToGeo(500.0, 250.0, 1000.0, 500.0)!!
        assertEquals(0.0, point.latitude, 1e-9)
        assertEquals(0.0, point.longitude, 1e-9)
    }

    @Test fun worldEdgesMapToGeographicBounds() {
        val west = GlobalMapProjection.screenToGeo(0.0, 250.0, 1000.0, 500.0)!!
        val east = GlobalMapProjection.screenToGeo(1000.0, 250.0, 1000.0, 500.0)!!
        assertEquals(-180.0, west.longitude, 1e-9)
        assertEquals(180.0, east.longitude, 1e-9)
    }

    @Test fun letterboxAreaDoesNotProduceCoordinates() {
        assertNull(GlobalMapProjection.screenToGeo(250.0, 10.0, 500.0, 500.0))
    }

    @Test fun inverseTransformRespectsZoomAndPan() {
        val point = GlobalMapProjection.screenToGeo(1350.0, 800.0, 1000.0, 500.0, 2.0, 100.0, 50.0)!!
        assertEquals(-45.0, point.latitude, 1e-9)
        assertEquals(45.0, point.longitude, 1e-9)
    }
    @Test fun forwardAndInverseProjectionRoundTripAtMultipleZoomLevels() {
        val original = WorldGeoPoint(37.7749, -122.4194)
        listOf(1.0, 2.5, 8.0).forEach { zoom ->
            val screen = GlobalMapProjection.geoToScreen(original, 1200.0, 600.0, zoom, -120.0, 75.0)!!
            val restored = GlobalMapProjection.screenToGeo(screen.first, screen.second, 1200.0, 600.0, zoom, -120.0, 75.0)!!
            assertEquals(original.latitude, restored.latitude, 1e-9)
            assertEquals(original.longitude, restored.longitude, 1e-9)
        }
    }

    @Test fun panClampKeepsWorldEdgesReachable() {
        val clamped = GlobalMapProjection.clampPan(1000.0, 500.0, 2.0, 9000.0, -9000.0)
        assertEquals(0.0, clamped.first, 1e-9)
        assertEquals(-500.0, clamped.second, 1e-9)
    }

    @Test fun portraitViewportPanClampDoesNotInvertBounds() {
        val clamped = GlobalMapProjection.clampPan(727.0, 300.0, 1.0, 500.0, -500.0)
        assertEquals(0.0, clamped.first, 1e-9)
        assertEquals(0.0, clamped.second, 1e-9)
        val zoomed = GlobalMapProjection.clampPan(727.0, 300.0, 2.0, 500.0, -500.0)
        assertEquals(0.0, zoomed.first, 1e-9)
        assertEquals(-300.0, zoomed.second, 1e-9)
    }

    @Test fun invalidViewportOrZoomIsRejected() {
        assertNull(GlobalMapProjection.geoToScreen(WorldGeoPoint(0.0, 0.0), 0.0, 500.0))
        assertNull(GlobalMapProjection.geoToScreen(WorldGeoPoint(0.0, 0.0), 1000.0, 500.0, 0.0))
    }
}
