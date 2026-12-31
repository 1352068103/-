package com.example.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ColonySimulationTest {
    @Test
    fun consumeIsAtomicWhenMaterialsAreInsufficient() {
        val inventory = ColonyInventory(mapOf(ColonyItem.WOOD to 5, ColonyItem.SCRAP to 1))
        assertNull(inventory.consume(mapOf(ColonyItem.WOOD to 3, ColonyItem.SCRAP to 2)))
        assertEquals(5, inventory[ColonyItem.WOOD])
        assertEquals(1, inventory[ColonyItem.SCRAP])
    }

    @Test
    fun consumeDeductsAllMaterialsAndKeepsInventoryImmutable() {
        val inventory = ColonyInventory(mapOf(ColonyItem.WOOD to 5, ColonyItem.FOOD to 2))
        val result = inventory.consume(mapOf(ColonyItem.WOOD to 3, ColonyItem.FOOD to 1))
        assertEquals(2, result?.get(ColonyItem.WOOD))
        assertEquals(1, result?.get(ColonyItem.FOOD))
        assertEquals(5, inventory[ColonyItem.WOOD])
    }

    @Test
    fun addRejectsNegativeProduction() {
        val inventory = ColonyInventory()
        assertTrue(runCatching { inventory.add(mapOf(ColonyItem.FOOD to -1)) }.isFailure)
    }

    @Test
    fun schedulerPrioritizesInjuryNightFoodAndFatigueBeforeWork() {
        val order = ColonyWorkOrder("build-1", ColonyWorkType.BUILD, "home-1")
        val stock = ColonyInventory(mapOf(ColonyItem.FOOD to 2))
        assertEquals(ResidentPlan.REST, ResidentTaskScheduler.decide(1, ResidentNeeds(health = 20), false, stock, listOf(order)).plan)
        assertEquals(ResidentPlan.SLEEP, ResidentTaskScheduler.decide(1, ResidentNeeds(), true, stock, listOf(order)).plan)
        assertEquals(ResidentPlan.EAT, ResidentTaskScheduler.decide(1, ResidentNeeds(hunger = 90), false, stock, listOf(order)).plan)
        assertEquals(ResidentPlan.REST, ResidentTaskScheduler.decide(1, ResidentNeeds(fatigue = 90), false, stock, listOf(order)).plan)
    }

    @Test
    fun schedulerChoosesHighestPriorityAffordableOrder() {
        val orders = listOf(
            ColonyWorkOrder("low", ColonyWorkType.HAUL, "store", priority = 1),
            ColonyWorkOrder("missing", ColonyWorkType.CRAFT, "bench", priority = 99,
                requiredItems = mapOf(ColonyItem.SCRAP to 4)),
            ColonyWorkOrder("high", ColonyWorkType.BUILD, "home", priority = 8)
        )
        val decision = ResidentTaskScheduler.decide(
            7, ResidentNeeds(), false, ColonyInventory(), orders
        )
        assertEquals(ResidentPlan.WORK, decision.plan)
        assertEquals("high", decision.workOrderId)
    }

    @Test
    fun claimedOrderCanOnlyBeResumedByItsOwner() {
        val claimed = ColonyWorkOrder("farm-1", ColonyWorkType.PLANT, "plot-1")
            .claim(3)!!
        val inventory = ColonyInventory()
        assertEquals(
            "farm-1",
            ResidentTaskScheduler.decide(3, ResidentNeeds(), false, inventory, listOf(claimed)).workOrderId
        )
        assertFalse(
            ResidentTaskScheduler.decide(4, ResidentNeeds(), false, inventory, listOf(claimed)).plan == ResidentPlan.WORK
        )
        assertNull(claimed.claim(4))
    }
}
