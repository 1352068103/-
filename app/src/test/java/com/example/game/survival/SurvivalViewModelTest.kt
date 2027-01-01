package com.example.game.survival

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

internal class SurvivalViewModelTest {

    @Test
    fun residentUpdatesArePublishedThroughTheSingleStateSnapshot() {
        val viewModel = SurvivalViewModel()
        val original = viewModel.state.value.residents.single { it.id == 1 }

        viewModel.updateResident(1) { it.copy(hp = 42, onDuty = false) }

        val updated = viewModel.state.value.residents.single { it.id == 1 }
        assertEquals(42, updated.hp)
        assertFalse(updated.onDuty)
        assertEquals(original.copy(hp = 42, onDuty = false), updated)
    }

    @Test
    fun addingResidentAdvancesTheAuthoritativeNextId() {
        val viewModel = SurvivalViewModel()
        val newcomer = SurvivorResident(4, "测试居民", 2)

        viewModel.addResident(newcomer)

        assertEquals(newcomer, viewModel.state.value.residents.last())
        assertEquals(5, viewModel.state.value.nextResidentId)
    }

    @Test
    fun resetResidentsRestoresInitialRosterAndStoryProgress() {
        val viewModel = SurvivalViewModel()
        viewModel.addResident(SurvivorResident(4, "测试居民", 2))
        viewModel.setCampMorale(12)

        viewModel.resetResidents()

        assertEquals(listOf(1, 2, 3), viewModel.state.value.residents.map { it.id })
        assertEquals(4, viewModel.state.value.nextResidentId)
        assertEquals(65, viewModel.state.value.campMorale)
        assertEquals(0, viewModel.state.value.storyStage)
        assertEquals(null, viewModel.state.value.activeStory)
        assertTrue(viewModel.state.value.residents.all { it.hp == 100 })
    }
}
