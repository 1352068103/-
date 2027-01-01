package com.example.game

import org.junit.Assert.assertEquals
import org.junit.Test

class ResidentTaskSystemTest {
    private val emptyInventory = ColonyInventory()

    @Test
    fun `critical health takes priority over every other plan`() {
        val decision = ResidentTaskScheduler.decide(
            residentId = 1,
            needs = ResidentNeeds(health = 39, hunger = 100, fatigue = 100),
            isNight = true,
            inventory = ColonyInventory(mapOf(ColonyItem.FOOD to 2)),
            workOrders = listOf(order("urgent"))
        )
        assertEquals(ResidentPlan.REST, decision.plan)
    }

    @Test
    fun `night schedules sleep before meals and work`() {
        val decision = ResidentTaskScheduler.decide(
            1, ResidentNeeds(hunger = 100), true,
            ColonyInventory(mapOf(ColonyItem.FOOD to 2)), listOf(order("work"))
        )
        assertEquals(ResidentPlan.SLEEP, decision.plan)
    }

    @Test
    fun `hunger schedules eating when food is available`() {
        val decision = ResidentTaskScheduler.decide(
            1, ResidentNeeds(hunger = 80), false,
            ColonyInventory(mapOf(ColonyItem.FOOD to 1)), listOf(order("work"))
        )
        assertEquals(ResidentPlan.EAT, decision.plan)
    }

    @Test
    fun `fatigue schedules rest before ordinary work`() {
        val decision = ResidentTaskScheduler.decide(
            1, ResidentNeeds(fatigue = 85), false, emptyInventory, listOf(order("work"))
        )
        assertEquals(ResidentPlan.REST, decision.plan)
    }

    @Test
    fun `scheduler selects highest priority affordable open order deterministically`() {
        val decision = ResidentTaskScheduler.decide(
            1, ResidentNeeds(), false,
            ColonyInventory(mapOf(ColonyItem.WOOD to 2, ColonyItem.SCRAP to 1)),
            listOf(
                order("low", priority = 1),
                order("unaffordable", priority = 99, requiredItems = mapOf(ColonyItem.WOOD to 3)),
                order("high", priority = 5),
                order("same-priority-z", priority = 5),
                order("same-priority-a", priority = 5)
            )
        )
        assertEquals(ResidentPlan.WORK, decision.plan)
        assertEquals("high", decision.workOrderId)
    }

    @Test
    fun `claimed and in progress orders can only be resumed by their owner`() {
        val owned = order("owned").copy(status = ColonyWorkStatus.CLAIMED, assignedResidentId = 7)
        val other = order("other").copy(status = ColonyWorkStatus.IN_PROGRESS, assignedResidentId = 8)
        val decision = ResidentTaskScheduler.decide(
            7, ResidentNeeds(), false, emptyInventory, listOf(other, owned)
        )
        assertEquals("owned", decision.workOrderId)
    }

    @Test
    fun `resident idles when no eligible affordable order exists`() {
        val claimedByOther = order("claimed").copy(
            status = ColonyWorkStatus.CLAIMED,
            assignedResidentId = 9
        )
        val decision = ResidentTaskScheduler.decide(
            1, ResidentNeeds(), false, emptyInventory,
            listOf(claimedByOther, order("needs-wood", requiredItems = mapOf(ColonyItem.WOOD to 1)))
        )
        assertEquals(ResidentPlan.IDLE, decision.plan)
        assertEquals(null, decision.workOrderId)
    }

    private fun order(
        id: String,
        priority: Int = 0,
        requiredItems: Map<ColonyItem, Int> = emptyMap()
    ) = ColonyWorkOrder(
        id = id,
        type = ColonyWorkType.BUILD,
        targetId = "target-$id",
        priority = priority,
        requiredItems = requiredItems
    )
}
