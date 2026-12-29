package com.example.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SimulatedRechargeEconomyTest {

    @Test
    fun `recharge packs require positive voucher prices`() {
        assertTrue(SimulatedRechargeCatalog.PACKS.isNotEmpty())
        assertTrue(SimulatedRechargeCatalog.PACKS.all { it.priceTickets > 0 })
        assertEquals(
            SimulatedRechargeCatalog.PACKS.map { it.id }.distinct().size,
            SimulatedRechargeCatalog.PACKS.size
        )
    }

    @Test
    fun `only the Inferno wave clear reward is configured as a small earnable amount`() {
        assertEquals(3, SimulatedRechargeCatalog.WAVE_CLEAR_REWARD_TICKETS)
        assertEquals(6, SimulatedRechargeCatalog.PACKS.first().priceTickets)
    }

    @Test
    fun `first purchase bonus does not reduce the voucher price`() {
        val pack = SimulatedRechargeCatalog.PACKS.first()
        assertEquals(1200, pack.effectiveDiamonds(isFirstPurchase = true))
        assertEquals(6, pack.priceTickets)
        assertEquals(600, pack.effectiveDiamonds(isFirstPurchase = false))
    }
}
