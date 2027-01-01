package com.example.game.survival

internal data class DoorRuntimeState(
    val isOpen: Boolean = false,
    val damage: Int = 0,
    val reinforced: Boolean = false
) {
    val isBroken: Boolean get() = damage >= 100
}

/** Shared by player interaction and future infected AI. */
internal object DoorSimulation {
    fun toggle(state: DoorRuntimeState): DoorRuntimeState? =
        if (state.isBroken) null else state.copy(isOpen = !state.isOpen)

    fun reinforce(state: DoorRuntimeState): DoorRuntimeState? =
        if (state.isBroken || state.reinforced) null else state.copy(reinforced = true)

    fun impact(
        profile: DaxinganlingCityMap.DoorProfile,
        state: DoorRuntimeState,
        zombieKind: Int = 0
    ): DoorRuntimeState {
        if (state.isBroken) return state
        val kindMultiplier = when (zombieKind) {
            2 -> 1.65f
            3 -> 1.25f
            else -> 1f
        }
        val openingPenalty = if (state.isOpen) 2.2f else 1f
        val reinforcementFactor = if (state.reinforced) 0.35f else 1f
        val resistanceFactor = 1f - profile.forcedEntryResistance.coerceIn(0f, 1f)
        val amount = ((8f + 24f * resistanceFactor) * kindMultiplier *
            openingPenalty * reinforcementFactor).toInt().coerceAtLeast(1)
        return state.copy(damage = (state.damage + amount).coerceAtMost(100))
    }
}
