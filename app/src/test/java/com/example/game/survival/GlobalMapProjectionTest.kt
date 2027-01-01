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
        assertNull(GlobalMapProjection.screenToGeo(500.0, 10.0, 1000.0, 500.0))
    }

    @Test fun inverseTransformRespectsZoomAndPan() {
        val point = GlobalMapProjection.screenToGeo(1350.0, 550.0, 1000.0, 500.0, 2.0, 100.0, 50.0)!!
        assertEquals(0.0, point.latitude, 1e-9)
        assertEquals(-45.0, point.longitude, 1e-9)
    }
}
