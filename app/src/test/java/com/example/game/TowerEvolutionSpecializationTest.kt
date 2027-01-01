package com.example.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TowerEvolutionSpecializationTest {

    @Test
    fun `every buildable tower has exactly two personal evolution branches`() {
        TowerType.BUILDABLE.forEach { tower ->
            val choices = TowerEvolution.forTower(tower)
            assertEquals("${tower.name} should have two personal branches", 2, choices.size)
            assertTrue("${tower.name} exposes a branch owned by another tower", choices.all { it.ownerType == tower })
            assertEquals(2, choices.map { it.name }.distinct().size)
        }
    }

    @Test
    fun `all personal branches have distinct names and readable tactical descriptions`() {
        val choices = TowerType.BUILDABLE.flatMap { TowerEvolution.forTower(it) }
        assertEquals(30, choices.size)
        assertEquals(30, choices.map { it.displayName }.distinct().size)
        choices.forEach {
            assertTrue("${it.name} description too short", it.shortDesc.length >= 12)
        }
    }

    @Test
    fun `evolution unlocks once every ten levels and locks the chosen branch`() {
        val tower = TowerInstance(id = "test", type = TowerType.KUNAI, gx = 0, gy = 0)
        assertFalse(tower.canEvolveNow())
        tower.level = 9
        assertFalse(tower.canEvolveNow())
        tower.level = 10
        assertTrue(tower.canEvolveNow())
        val first = TowerEvolution.forTower(TowerType.KUNAI).first()
        val other = TowerEvolution.forTower(TowerType.KUNAI).last()
        tower.evolutions = listOf(first)
        assertEquals(20, tower.nextEvolutionLevel())
        assertFalse(tower.canEvolveNow())
        tower.level = 20
        assertTrue(tower.canEvolveNow())
        assertEquals(first, tower.chosenEvolution())
        assertFalse(other == tower.chosenEvolution())
        assertEquals(2, tower.unlockedEvolutionCount())
    }

    @Test
    fun `legacy evolution enum values remain available for saved runs`() {
        assertNotNull(TowerEvolution.DOUBLE_SHOT)
        assertNotNull(TowerEvolution.CRIT_CANNON)
        assertNotNull(TowerEvolution.RAPID_OVERCLOCK)
        assertNotNull(TowerEvolution.BLAST_EXPAND)
        assertNotNull(TowerEvolution.SHATTER_ICE)
        assertNotNull(TowerEvolution.PULSE_RING)
        assertNotNull(TowerEvolution.MEGA_AURA)
        assertNotNull(TowerEvolution.GOLD_RAIN)
        assertNotNull(TowerEvolution.WAR_DRUM)
        assertFalse(TowerEvolution.forTower(TowerType.KUNAI).any { it.ownerType == null })
    }

    @Test
    fun `branches provide more than flat damage bonuses`() {
        val choices = TowerType.BUILDABLE.flatMap { TowerEvolution.forTower(it) }
        assertTrue(choices.any { it.chainBonus > 0 })
        assertTrue(choices.any { it.controlPct > 0f })
        assertTrue(choices.any { it.splashPct > 0f })
        assertTrue(choices.any { it.auraPct > 0f })
        assertTrue(choices.any { it.goldPct > 0f })
    }
}
