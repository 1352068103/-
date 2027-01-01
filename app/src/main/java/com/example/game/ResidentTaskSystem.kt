package com.example.game

/** Resident survival needs, kept independent from UI and world rendering. */
data class ResidentNeeds(
    val health: Int = 100,
    val hunger: Int = 0,
    val fatigue: Int = 0
) {
    init {
        require(health in 0..100)
        require(hunger in 0..100)
        require(fatigue in 0..100)
    }
}

enum class ResidentPlan {
    SLEEP, REST, EAT, WORK, IDLE
}

data class ResidentDecision(
    val plan: ResidentPlan,
    val workOrderId: String? = null
)

/**
 * Deterministic first-pass scheduler policy.
 * Survival needs win over ordinary work; claimed work can only be resumed by its owner.
 */
object ResidentTaskScheduler {
    fun decide(
        residentId: Int,
        needs: ResidentNeeds,
        isNight: Boolean,
        inventory: ColonyInventory,
        workOrders: List<ColonyWorkOrder>
    ): ResidentDecision {
        if (needs.health < 40) return ResidentDecision(ResidentPlan.REST)
        if (isNight) return ResidentDecision(ResidentPlan.SLEEP)
        if (needs.hunger >= 80 && inventory[ColonyItem.FOOD] > 0) {
            return ResidentDecision(ResidentPlan.EAT)
        }
        if (needs.fatigue >= 85) return ResidentDecision(ResidentPlan.REST)

        val nextOrder = workOrders.asSequence()
            .filter { order ->
                order.status == ColonyWorkStatus.OPEN ||
                    ((order.status == ColonyWorkStatus.CLAIMED ||
                        order.status == ColonyWorkStatus.IN_PROGRESS) &&
                        order.assignedResidentId == residentId)
            }
            .filter { inventory.canAfford(it.requiredItems) }
            .sortedWith(compareByDescending<ColonyWorkOrder> { it.priority }.thenBy { it.id })
            .firstOrNull()

        return if (nextOrder != null) {
            ResidentDecision(ResidentPlan.WORK, nextOrder.id)
        } else {
            ResidentDecision(ResidentPlan.IDLE)
        }
    }
}
