package com.example.game

/**
 * Shared resource vocabulary for the sandbox colony.
 * Keep this model UI-free so inventory rules can be tested without Android/Compose.
 */
enum class ColonyItem {
    WOOD, STONE, SCRAP, SEED, RAW_CROP, MUTANT_CROP, WATER, FOOD, AMMO, MEDKIT,
    CLOTH, MEDICINE, BASIC_EQUIPMENT
}

data class ColonyInventory(
    val amounts: Map<ColonyItem, Int> = emptyMap()
) {
    operator fun get(item: ColonyItem): Int = amounts[item] ?: 0

    fun canAfford(cost: Map<ColonyItem, Int>): Boolean =
        cost.all { (item, amount) -> amount >= 0 && get(item) >= amount }

    /** Returns null when any requested amount is unavailable. No partial deduction occurs. */
    fun consume(cost: Map<ColonyItem, Int>): ColonyInventory? {
        if (cost.values.any { it < 0 } || !canAfford(cost)) return null
        val next = amounts.toMutableMap()
        cost.forEach { (item, amount) ->
            val remaining = get(item) - amount
            if (remaining == 0) next.remove(item) else next[item] = remaining
        }
        return copy(amounts = next)
    }

    /** Adds a batch atomically. Negative production is rejected. */
    fun add(items: Map<ColonyItem, Int>): ColonyInventory {
        require(items.values.all { it >= 0 }) { "Produced item amounts cannot be negative." }
        val next = amounts.toMutableMap()
        items.forEach { (item, amount) ->
            if (amount > 0) next[item] = get(item) + amount
        }
        return copy(amounts = next)
    }

    fun totalItems(): Int = amounts.values.sum()
}

enum class ColonyWorkType {
    BUILD, HAUL, PLANT, WATER, HARVEST, COOK, CRAFT, REPAIR
}

enum class ColonyWorkStatus {
    OPEN, CLAIMED, IN_PROGRESS, BLOCKED, COMPLETED, CANCELLED
}

data class ColonyWorkOrder(
    val id: String,
    val type: ColonyWorkType,
    val targetId: String,
    val priority: Int = 0,
    val requiredItems: Map<ColonyItem, Int> = emptyMap(),
    val producedItems: Map<ColonyItem, Int> = emptyMap(),
    val workRequired: Float = 1f,
    val progress: Float = 0f,
    val assignedResidentId: Int? = null,
    val status: ColonyWorkStatus = ColonyWorkStatus.OPEN
) {
    init {
        require(id.isNotBlank())
        require(targetId.isNotBlank())
        require(workRequired > 0f)
        require(progress >= 0f)
        require(requiredItems.values.all { it >= 0 })
        require(producedItems.values.all { it >= 0 })
    }

    fun claim(residentId: Int): ColonyWorkOrder? {
        if (status != ColonyWorkStatus.OPEN) return null
        return copy(status = ColonyWorkStatus.CLAIMED, assignedResidentId = residentId)
    }
}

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


enum class CropStage { EMPTY, GROWING, MATURE }
enum class CropVariant { NORMAL, GIANT, MUTANT }

data class FarmPlot(
    val id: String,
    val growthDays: Int = -1,
    val harvestYield: Int = 2,
    val variant: CropVariant = CropVariant.NORMAL
) {
    init {
        require(id.isNotBlank())
        require(growthDays >= -1)
        require(harvestYield > 0)
    }

    val stage: CropStage
        get() = when {
            growthDays < 0 -> CropStage.EMPTY
            growthDays >= 3 -> CropStage.MATURE
            else -> CropStage.GROWING
        }
}

data class FarmResult(val plot: FarmPlot, val inventory: ColonyInventory)

/** Resource-backed crop lifecycle. Every growth day consumes one unit of water. */
object FarmSimulation {
    fun plant(plot: FarmPlot, inventory: ColonyInventory): FarmResult? {
        if (plot.stage != CropStage.EMPTY) return null
        val nextInventory = inventory.consume(mapOf(ColonyItem.SEED to 1)) ?: return null
        return FarmResult(plot.copy(growthDays = 0), nextInventory)
    }

    /**
     * Each watering has a small mutation roll. A roll below 0.8% creates a mutant crop;
     * the next 2.5% creates a giant crop. Pass a seeded roll in tests for deterministic outcomes.
     */
    fun waterAndGrow(
        plot: FarmPlot,
        inventory: ColonyInventory,
        mutationRoll: Float = 1f
    ): FarmResult? {
        require(mutationRoll in 0f..1f)
        if (plot.stage != CropStage.GROWING) return null
        val nextInventory = inventory.consume(mapOf(ColonyItem.WATER to 1)) ?: return null
        val variant = if (plot.variant != CropVariant.NORMAL) plot.variant else when {
            mutationRoll < 0.008f -> CropVariant.MUTANT
            mutationRoll < 0.033f -> CropVariant.GIANT
            else -> CropVariant.NORMAL
        }
        return FarmResult(plot.copy(growthDays = plot.growthDays + 1, variant = variant), nextInventory)
    }

    fun harvest(plot: FarmPlot, inventory: ColonyInventory): FarmResult? {
        if (plot.stage != CropStage.MATURE) return null
        val produce = when (plot.variant) {
            CropVariant.NORMAL -> mapOf(ColonyItem.RAW_CROP to plot.harvestYield)
            CropVariant.GIANT -> mapOf(ColonyItem.RAW_CROP to plot.harvestYield * 4)
            CropVariant.MUTANT -> mapOf(ColonyItem.MUTANT_CROP to plot.harvestYield)
        }
        val nextInventory = inventory.add(produce)
        return FarmResult(plot.copy(growthDays = -1, variant = CropVariant.NORMAL), nextInventory)
    }
}


/** Resource-backed kitchen recipe. */
data class ColonyRecipe(
    val id: String,
    val ingredients: Map<ColonyItem, Int>,
    val products: Map<ColonyItem, Int>,
    val requiredKitchenLevel: Int = 1
) {
    init {
        require(id.isNotBlank())
        require(ingredients.isNotEmpty() && ingredients.values.all { it > 0 })
        require(products.isNotEmpty() && products.values.all { it > 0 })
        require(requiredKitchenLevel > 0)
    }
}

data class RecipeResult(val recipeId: String, val inventory: ColonyInventory)

object ColonyRecipes {
    val SIMPLE_MEAL = ColonyRecipe(
        id = "simple-meal",
        ingredients = mapOf(ColonyItem.RAW_CROP to 2, ColonyItem.WATER to 1),
        products = mapOf(ColonyItem.FOOD to 2),
        requiredKitchenLevel = 1
    )
}

/** Ingredients are deducted atomically; no partial cooking or free output. */
object RecipeSimulation {
    fun cook(recipe: ColonyRecipe, inventory: ColonyInventory, kitchenLevel: Int): RecipeResult? {
        if (kitchenLevel < recipe.requiredKitchenLevel) return null
        val consumed = inventory.consume(recipe.ingredients) ?: return null
        return RecipeResult(recipe.id, consumed.add(recipe.products))
    }
}
