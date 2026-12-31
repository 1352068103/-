package com.example.game.survival

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class SurvivalSimulationTest {
    @Test
    fun constructionDoesNotProgressAtNight() {
        val state = SurvivalState(construction = SurvivorConstruction(0.4f, 0.4f, 1, 0.25f))
        val resident = SurvivorResident(1, "林芽", 0, x = 0.4f, y = 0.4f)
        val result = SurvivalSimulation.advanceConstruction(state, true, listOf(resident))
        assertSame(state, result.state)
        assertEquals(0.25f, result.state.construction?.progress ?: -1f, 0.0001f)
        assertNull(result.message)
    }

    @Test
    fun injuredOrOffDutyBuilderPausesConstruction() {
        val state = SurvivalState(construction = SurvivorConstruction(0.4f, 0.4f, 1, 0.25f))
        val injured = SurvivorResident(1, "林芽", 0, hp = 39, x = 0.4f, y = 0.4f)
        val offDuty = injured.copy(hp = 100, onDuty = false)
        assertEquals(0.25f, SurvivalSimulation.advanceConstruction(state, false, listOf(injured)).state.construction?.progress)
        assertEquals(0.25f, SurvivalSimulation.advanceConstruction(state, false, listOf(offDuty)).state.construction?.progress)
    }

    @Test
    fun reachedBuilderAdvancesByOriginalTickAmount() {
        val state = SurvivalState(construction = SurvivorConstruction(0.4f, 0.4f, 1, 0.25f))
        val resident = SurvivorResident(1, "林芽", 0, x = 0.42f, y = 0.4f)
        val result = SurvivalSimulation.advanceConstruction(state, false, listOf(resident))
        assertEquals(0.2625f, result.state.construction?.progress ?: -1f, 0.0001f)
        assertTrue(result.state.homes.isEmpty())
    }

    @Test
    fun completedConstructionCreatesHomeAndClearsSite() {
        val state = SurvivalState(construction = SurvivorConstruction(0.4f, 0.4f, 1, 0.995f))
        val resident = SurvivorResident(1, "林芽", 0, x = 0.4f, y = 0.4f)
        val result = SurvivalSimulation.advanceConstruction(state, false, listOf(resident))
        assertNull(result.state.construction)
        assertEquals(listOf(SurvivorHome(0.4f, 0.4f)), result.state.homes)
        assertEquals("🏡 林芽盖好了一间新小屋！居民们终于有新家啦。", result.message)
    }
}
