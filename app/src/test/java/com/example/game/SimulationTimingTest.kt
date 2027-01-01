package com.example.game

import org.junit.Assert.assertEquals
import org.junit.Test

class SimulationTimingTest {

    @Test
    fun `normal frame keeps wall and simulation time equal at normal speed`() {
        val time = SimulationTiming.resolve(0.016f, speedMultiplier = 1)

        assertEquals(0.016f, time.frameDelta, 0.000001f)
        assertEquals(0.016f, time.simulationDelta, 0.000001f)
    }

    @Test
    fun `speed multiplier accelerates simulation but not frame time`() {
        val time = SimulationTiming.resolve(0.02f, speedMultiplier = 3)

        assertEquals(0.02f, time.frameDelta, 0.000001f)
        assertEquals(0.06f, time.simulationDelta, 0.000001f)
    }

    @Test
    fun `long frames are capped before speed is applied`() {
        val time = SimulationTiming.resolve(0.5f, speedMultiplier = 2)

        assertEquals(SimulationTiming.MAX_FRAME_DELTA_SECONDS, time.frameDelta, 0.000001f)
        assertEquals(0.1f, time.simulationDelta, 0.000001f)
    }

    @Test
    fun `negative delta and invalid speed cannot reverse simulation time`() {
        val time = SimulationTiming.resolve(-1f, speedMultiplier = 0)

        assertEquals(0f, time.frameDelta, 0.000001f)
        assertEquals(0f, time.simulationDelta, 0.000001f)
    }

    @Test
    fun `non finite frame deltas are treated as zero`() {
        listOf(Float.NaN, Float.POSITIVE_INFINITY, Float.NEGATIVE_INFINITY).forEach { invalid ->
            val time = SimulationTiming.resolve(invalid, speedMultiplier = 3)
            assertEquals(0f, time.frameDelta, 0.000001f)
            assertEquals(0f, time.simulationDelta, 0.000001f)
        }
    }
}
