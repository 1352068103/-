package com.example.game.survival

import org.junit.Assert.*
import org.junit.Test

class DoorSimulationTest {
    @Test fun doorCanBeOpenedAndClosedUntilBroken() {
        val opened = DoorSimulation.toggle(DoorRuntimeState())!!
        assertTrue(opened.isOpen)
        assertFalse(DoorSimulation.toggle(opened)!!.isOpen)
        assertNull(DoorSimulation.toggle(DoorRuntimeState(damage = 100)))
    }

    @Test fun reinforcementReducesImpactDamage() {
        val profile = DaxinganlingCityMap.DoorProfile.CIVILIAN_PANEL
        val normal = DoorSimulation.impact(profile, DoorRuntimeState())
        val reinforced = DoorSimulation.impact(profile, DoorRuntimeState(reinforced = true))
        assertTrue(normal.damage > reinforced.damage)
    }

    @Test fun openAndHeavyInfectedDoorsTakeMoreDamage() {
        val profile = DaxinganlingCityMap.DoorProfile.CIVILIAN_PANEL
        val closed = DoorSimulation.impact(profile, DoorRuntimeState())
        val open = DoorSimulation.impact(profile, DoorRuntimeState(isOpen = true))
        val heavy = DoorSimulation.impact(profile, DoorRuntimeState(), zombieKind = 2)
        assertTrue(open.damage > closed.damage)
        assertTrue(heavy.damage > closed.damage)
    }

    @Test fun industrialDoorResistsBetterThanGlassDoor() {
        val glass = DoorSimulation.impact(DaxinganlingCityMap.DoorProfile.GLASS_AUTOMATIC, DoorRuntimeState())
        val industrial = DoorSimulation.impact(DaxinganlingCityMap.DoorProfile.INDUSTRIAL_WEATHER_GATE, DoorRuntimeState())
        assertTrue(glass.damage > industrial.damage)
    }

    @Test fun brokenDoorCannotBeReopenedOrDamagedFurther() {
        val broken = DoorRuntimeState(isOpen = true, damage = 100)
        assertNull(DoorSimulation.toggle(broken))
        assertEquals(broken, DoorSimulation.impact(DaxinganlingCityMap.DoorProfile.GLASS_AUTOMATIC, broken))
    }
}
