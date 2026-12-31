package com.example.game.survival

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Owns the survival simulation snapshot exposed to Compose.
 * The screen is currently migrating one simulation slice at a time.
 */
internal class SurvivalViewModel : ViewModel() {
    private val _state = MutableStateFlow(SurvivalState())
    val state: StateFlow<SurvivalState> = _state.asStateFlow()

    fun startConstruction(site: SurvivorConstruction) {
        _state.value = _state.value.copy(construction = site)
    }

    fun advanceConstruction(
        isNight: Boolean,
        residents: List<SurvivorResident>
    ): String? {
        val result = SurvivalSimulation.advanceConstruction(_state.value, isNight, residents)
        _state.value = result.state
        return result.message
    }

    fun resetConstruction() {
        _state.value = _state.value.copy(homes = emptyList(), construction = null)
    }
}
