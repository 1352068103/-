package com.example.game.survival

import com.example.game.ColonyInventory
import com.example.game.CropType
import com.example.game.FarmPlot

/**
 * Deterministic, Compose-free rules for advancing the survival world.
 * Randomness is supplied by callers so simulations remain reproducible in tests.
 */
internal object SurvivalSimulation {
    internal data class TickResult(
        val state: SurvivalState,
        val message: String? = null
    )

    internal data class FarmTickResult(
        val state: SurvivalState,
        val work: ResidentFarmWorkResult
    )

    fun ensureFarmPlots(state: SurvivalState, desiredCount: Int): SurvivalState {
        val target = desiredCount.coerceAtLeast(0)
        if (state.farmPlots.size >= target) return state
        val additions = (state.farmPlots.size until target).map { index ->
            FarmPlot("field-${index + 1}")
        }
        return state.copy(farmPlots = state.farmPlots + additions)
    }

    fun workFarmPlot(
        state: SurvivalState,
        plotId: String,
        inventory: ColonyInventory,
        selectedCropType: CropType,
        day: Int,
        mutationRoll: Float
    ): FarmTickResult? {
        if (state.farmLastWorkedDay[plotId] == day) return null
        val index = state.farmPlots.indexOfFirst { it.id == plotId }
        if (index < 0) return null
        val plot = state.farmPlots[index]
        val work = ResidentFarmSystem.workAtPlot(plot, inventory, selectedCropType, mutationRoll)
            ?: return null
        val plots = state.farmPlots.toMutableList().also { it[index] = work.plot }
        return FarmTickResult(
            state.copy(
                farmPlots = plots,
                farmLastWorkedDay = state.farmLastWorkedDay + (plotId to day)
            ),
            work
        )
    }

    fun advanceConstruction(
        state: SurvivalState,
        isNight: Boolean,
        residents: List<SurvivorResident>
    ): TickResult {
        val site = state.construction ?: return TickResult(state)
        val builder = residents.firstOrNull { it.id == site.builderId }
            ?: return TickResult(state)
        if (isNight || !builder.onDuty || builder.hp < 40) return TickResult(state)

        val reachedSite = kotlin.math.hypot(builder.x - site.x, builder.y - site.y) < 0.035f
        val progress = (site.progress + if (reachedSite) 0.0125f else 0f).coerceAtMost(1f)
        if (progress >= 1f) {
            return TickResult(
                state.copy(
                    homes = state.homes + SurvivorHome(site.x, site.y),
                    construction = null
                ),
                "🏡 ${builder.name}盖好了一间新小屋！居民们终于有新家啦。"
            )
        }
        return TickResult(state.copy(construction = site.copy(progress = progress)))
    }
}
