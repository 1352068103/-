package com.example.game.survival

/**
 * Deterministic, Compose-free rules for advancing the survival world.
 * Randomness is not needed for construction, so this slice stays reproducible.
 */
internal object SurvivalSimulation {
    internal data class TickResult(
        val state: SurvivalState,
        val message: String? = null
    )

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
