package com.example.game.survival

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DaxinganlingCityMapTest {
    @Test
    fun cityHasRegionalIdentityAndConnectedRoadNetwork() {
        assertEquals("大兴安岭·加格达奇城区", DaxinganlingCityMap.NAME)
        assertTrue(DaxinganlingCityMap.roads.size >= 8)
        assertTrue(DaxinganlingCityMap.roads.all { it.points.size >= 2 })
        assertTrue(DaxinganlingCityMap.isValid())
    }

    @Test
    fun cityIncludesCoreUrbanServicesAndForestIndustry() {
        val kinds = DaxinganlingCityMap.buildings.map { it.kind }.toSet()
        assertTrue(DaxinganlingCityMap.BuildingKind.RESIDENTIAL in kinds)
        assertTrue(DaxinganlingCityMap.BuildingKind.SHOP in kinds)
        assertTrue(DaxinganlingCityMap.BuildingKind.PUBLIC in kinds)
        assertTrue(DaxinganlingCityMap.BuildingKind.INDUSTRIAL in kinds)
        assertTrue(DaxinganlingCityMap.BuildingKind.SHELTER in kinds)
        assertTrue(DaxinganlingCityMap.wrecks.isNotEmpty())
        assertTrue(DaxinganlingCityMap.forestBelts.isNotEmpty())
    }
}
