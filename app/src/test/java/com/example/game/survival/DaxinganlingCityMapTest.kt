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

    @Test
    fun preOutbreakCivilianDoorsPrioritizeWeatherOverForcedEntryResistance() {
        val civilianBuildings = DaxinganlingCityMap.buildings.filter {
            it.kind != DaxinganlingCityMap.BuildingKind.SHELTER &&
                it.kind != DaxinganlingCityMap.BuildingKind.RUIN
        }
        assertTrue(civilianBuildings.isNotEmpty())
        assertTrue(civilianBuildings.all { it.doorProfile.forcedEntryResistance <= 0.18f })
        assertTrue(civilianBuildings.all { it.doorProfile.weatherProtection >= 0.60f })
    }

    @Test
    fun industrialAndGlassEntrancesHaveDifferentProfiles() {
        val hospital = DaxinganlingCityMap.buildings.first { it.id == "hospital-01" }
        val warehouse = DaxinganlingCityMap.buildings.first { it.id == "warehouse-01" }
        val shelter = DaxinganlingCityMap.buildings.first { it.id == "shelter-01" }
        assertEquals(DaxinganlingCityMap.DoorProfile.GLASS_AUTOMATIC, hospital.doorProfile)
        assertEquals(DaxinganlingCityMap.DoorProfile.INDUSTRIAL_WEATHER_GATE, warehouse.doorProfile)
        assertTrue(shelter.doorProfile.forcedEntryResistance > warehouse.doorProfile.forcedEntryResistance)
    }
}
