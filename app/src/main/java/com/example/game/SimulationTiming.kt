package com.example.game

/**
 * Separates wall-clock frame time from accelerated simulation time.
 *
 * Rendering-only effects consume [frameDelta], while gameplay systems consume
 * [simulationDelta]. This keeps speed controls from accidentally accelerating
 * purely cosmetic animation and gives the simulation one bounded time contract.
 */
internal data class SimulationFrameTime(
    val frameDelta: Float,
    val simulationDelta: Float
)

internal object SimulationTiming {
    const val MAX_FRAME_DELTA_SECONDS = 0.05f

    fun resolve(rawDeltaSeconds: Float, speedMultiplier: Int): SimulationFrameTime {
        val safeFrameDelta = if (rawDeltaSeconds.isFinite()) {
            rawDeltaSeconds.coerceIn(0f, MAX_FRAME_DELTA_SECONDS)
        } else {
            0f
        }
        val safeSpeed = speedMultiplier.coerceAtLeast(1)
        return SimulationFrameTime(
            frameDelta = safeFrameDelta,
            simulationDelta = safeFrameDelta * safeSpeed
        )
    }
}
