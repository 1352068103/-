package com.example.game

/**
 * Shared resource vocabulary for the sandbox colony.
 * Keep this model UI-free so inventory rules can be tested without Android/Compose.
 */
enum class ColonyItem {
    WOOD, STONE, SCRAP, SEED, RAW_CROP, MUTANT_CROP, WATER, FOOD, AMMO, MEDKIT,
    CLOTH, MEDICINE, BASIC_EQUIPMENT, REINFORCED_EQUIPMENT, GUARD_ARMOR, FIELD_WEAPON,
    CARROT_SEED, SWEET_POTATO_SEED, WHEAT_SEED, TOMATO_SEED, CORN_SEED,
    CABBAGE_SEED, LETTUCE_SEED, CUCUMBER_SEED, PUMPKIN_SEED, ONION_SEED,
    GARLIC_SEED, CHILI_SEED, EGGPLANT_SEED, RADISH_SEED, SPINACH_SEED,
    GREEN_BEAN_SEED, STRAWBERRY_SEED, SOYBEAN_SEED,
    POTATO, CARROT, SWEET_POTATO, WHEAT, TOMATO, CORN, CABBAGE, LETTUCE,
    CUCUMBER, PUMPKIN, ONION, GARLIC, CHILI, EGGPLANT, RADISH, SPINACH,
    GREEN_BEAN, STRAWBERRY, SOYBEAN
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

/** Each crop owns its seed, produce, growth duration and base harvest yield. */
enum class CropType(
    val displayName: String,
    val seedItem: ColonyItem,
    val produceItem: ColonyItem,
    val growthDays: Int,
    val harvestYield: Int
) {
    // Growth is measured in in-game days. Keep this order aligned with the crop atlas rows.
    POTATO("土豆", ColonyItem.SEED, ColonyItem.POTATO, 4, 3),
    CARROT("胡萝卜", ColonyItem.CARROT_SEED, ColonyItem.CARROT, 5, 3),
    SWEET_POTATO("红薯", ColonyItem.SWEET_POTATO_SEED, ColonyItem.SWEET_POTATO, 7, 3),
    WHEAT("小麦", ColonyItem.WHEAT_SEED, ColonyItem.WHEAT, 9, 5),
    TOMATO("番茄", ColonyItem.TOMATO_SEED, ColonyItem.TOMATO, 13, 4),
    CORN("玉米", ColonyItem.CORN_SEED, ColonyItem.CORN, 14, 3),
    CABBAGE("白菜", ColonyItem.CABBAGE_SEED, ColonyItem.CABBAGE, 10, 2),
    LETTUCE("生菜", ColonyItem.LETTUCE_SEED, ColonyItem.LETTUCE, 2, 3),
    CUCUMBER("黄瓜", ColonyItem.CUCUMBER_SEED, ColonyItem.CUCUMBER, 8, 4),
    PUMPKIN("南瓜", ColonyItem.PUMPKIN_SEED, ColonyItem.PUMPKIN, 20, 2),
    ONION("洋葱", ColonyItem.ONION_SEED, ColonyItem.ONION, 11, 3),
    GARLIC("大蒜", ColonyItem.GARLIC_SEED, ColonyItem.GARLIC, 15, 2),
    CHILI("辣椒", ColonyItem.CHILI_SEED, ColonyItem.CHILI, 17, 4),
    EGGPLANT("茄子", ColonyItem.EGGPLANT_SEED, ColonyItem.EGGPLANT, 16, 3),
    RADISH("萝卜", ColonyItem.RADISH_SEED, ColonyItem.RADISH, 3, 3),
    SPINACH("菠菜", ColonyItem.SPINACH_SEED, ColonyItem.SPINACH, 6, 3),
    GREEN_BEAN("豆角", ColonyItem.GREEN_BEAN_SEED, ColonyItem.GREEN_BEAN, 12, 4),
    STRAWBERRY("草莓", ColonyItem.STRAWBERRY_SEED, ColonyItem.STRAWBERRY, 18, 4),
    SOYBEAN("黄豆", ColonyItem.SOYBEAN_SEED, ColonyItem.SOYBEAN, 19, 4)
}

data class FarmPlot(
    val id: String,
    val growthDays: Int = -1,
    val harvestYield: Int = 3,
    val cropType: CropType = CropType.POTATO,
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
            growthDays >= cropType.growthDays -> CropStage.MATURE
            else -> CropStage.GROWING
        }
}

data class FarmResult(val plot: FarmPlot, val inventory: ColonyInventory)

/** Resource-backed crop lifecycle. Every growth day consumes one unit of water. */
object FarmSimulation {
    fun plant(
        plot: FarmPlot,
        inventory: ColonyInventory,
        cropType: CropType = plot.cropType
    ): FarmResult? {
        if (plot.stage != CropStage.EMPTY) return null
        val nextInventory = inventory.consume(mapOf(cropType.seedItem to 1)) ?: return null
        return FarmResult(plot.copy(growthDays = 0, cropType = cropType, harvestYield = cropType.harvestYield), nextInventory)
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
            CropVariant.NORMAL -> mapOf(plot.cropType.produceItem to plot.harvestYield)
            CropVariant.GIANT -> mapOf(plot.cropType.produceItem to plot.harvestYield * 4)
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
        ingredients = mapOf(ColonyItem.POTATO to 2, ColonyItem.WATER to 1),
        products = mapOf(ColonyItem.FOOD to 2),
        requiredKitchenLevel = 1
    )
    val VEGETABLE_SOUP = ColonyRecipe(
        id = "vegetable-soup",
        ingredients = mapOf(ColonyItem.CARROT to 2, ColonyItem.CABBAGE to 1, ColonyItem.WATER to 2),
        products = mapOf(ColonyItem.FOOD to 4),
        requiredKitchenLevel = 1
    )
    val ROASTED_SWEET_POTATO = ColonyRecipe(
        id = "roasted-sweet-potato",
        ingredients = mapOf(ColonyItem.SWEET_POTATO to 2),
        products = mapOf(ColonyItem.FOOD to 3),
        requiredKitchenLevel = 1
    )
    val TOMATO_STEW = ColonyRecipe(
        id = "tomato-stew",
        ingredients = mapOf(ColonyItem.TOMATO to 2, ColonyItem.ONION to 1, ColonyItem.WATER to 1),
        products = mapOf(ColonyItem.FOOD to 4),
        requiredKitchenLevel = 2
    )
    val CORN_BREAD = ColonyRecipe(
        id = "corn-bread",
        ingredients = mapOf(ColonyItem.WHEAT to 2, ColonyItem.CORN to 1),
        products = mapOf(ColonyItem.FOOD to 5),
        requiredKitchenLevel = 2
    )
    val STUFFED_EGGPLANT = ColonyRecipe(
        id = "stuffed-eggplant",
        ingredients = mapOf(ColonyItem.EGGPLANT to 2, ColonyItem.GREEN_BEAN to 1),
        products = mapOf(ColonyItem.FOOD to 5),
        requiredKitchenLevel = 2
    )
    val CHILI_STIR_FRY = ColonyRecipe(
        id = "chili-stir-fry",
        ingredients = mapOf(ColonyItem.CHILI to 1, ColonyItem.CUCUMBER to 2, ColonyItem.WATER to 1),
        products = mapOf(ColonyItem.FOOD to 4),
        requiredKitchenLevel = 3
    )
    val STRAWBERRY_JAM = ColonyRecipe(
        id = "strawberry-jam",
        ingredients = mapOf(ColonyItem.STRAWBERRY to 3, ColonyItem.PUMPKIN to 1),
        products = mapOf(ColonyItem.FOOD to 6),
        requiredKitchenLevel = 3
    )
    val SOY_MILK = ColonyRecipe(
        id = "soy-milk",
        ingredients = mapOf(ColonyItem.SOYBEAN to 2, ColonyItem.WATER to 1),
        products = mapOf(ColonyItem.FOOD to 3),
        requiredKitchenLevel = 1
    )
    val ALL = listOf(SIMPLE_MEAL, VEGETABLE_SOUP, ROASTED_SWEET_POTATO, TOMATO_STEW, CORN_BREAD, STUFFED_EGGPLANT, CHILI_STIR_FRY, STRAWBERRY_JAM, SOY_MILK)
}

/** Ingredients are deducted atomically; no partial cooking or free output. */
object RecipeSimulation {
    fun cook(recipe: ColonyRecipe, inventory: ColonyInventory, kitchenLevel: Int): RecipeResult? {
        if (kitchenLevel < recipe.requiredKitchenLevel) return null
        val consumed = inventory.consume(recipe.ingredients) ?: return null
        return RecipeResult(recipe.id, consumed.add(recipe.products))
    }
}


/** A workshop recipe converts real shared-stock materials into a named equipment item. */
data class ColonyEquipmentRecipe(
    val id: String,
    val ingredients: Map<ColonyItem, Int>,
    val product: ColonyItem,
    val quantity: Int = 1,
    val requiredWorkshopLevel: Int = 1,
    val workRequired: Float = 4f
) {
    init {
        require(id.isNotBlank())
        require(ingredients.isNotEmpty() && ingredients.values.all { it > 0 })
        require(product in setOf(ColonyItem.BASIC_EQUIPMENT, ColonyItem.REINFORCED_EQUIPMENT, ColonyItem.GUARD_ARMOR, ColonyItem.FIELD_WEAPON))
        require(quantity > 0)
        require(requiredWorkshopLevel > 0)
        require(workRequired > 0f)
    }
}

object ColonyEquipmentRecipes {
    val BASIC_GEAR = ColonyEquipmentRecipe("basic-gear", mapOf(ColonyItem.SCRAP to 4, ColonyItem.CLOTH to 1), ColonyItem.BASIC_EQUIPMENT, requiredWorkshopLevel = 1, workRequired = 4f)
    val REINFORCED_GEAR = ColonyEquipmentRecipe("reinforced-gear", mapOf(ColonyItem.SCRAP to 7, ColonyItem.CLOTH to 2), ColonyItem.REINFORCED_EQUIPMENT, requiredWorkshopLevel = 2, workRequired = 7f)
    val GUARD_ARMOR = ColonyEquipmentRecipe("guard-armor", mapOf(ColonyItem.SCRAP to 5, ColonyItem.CLOTH to 3), ColonyItem.GUARD_ARMOR, requiredWorkshopLevel = 2, workRequired = 6f)
    val FIELD_WEAPON = ColonyEquipmentRecipe("field-weapon", mapOf(ColonyItem.SCRAP to 6, ColonyItem.WOOD to 2), ColonyItem.FIELD_WEAPON, requiredWorkshopLevel = 3, workRequired = 8f)
    val ALL = listOf(BASIC_GEAR, REINFORCED_GEAR, GUARD_ARMOR, FIELD_WEAPON)
}

data class EquipmentCraftResult(
    val recipeId: String,
    val inventory: ColonyInventory,
    val craftedItem: ColonyItem,
    val quantity: Int
)

/** Atomic workshop crafting. Time/progress is handled by the resident work loop. */
object EquipmentCraftSimulation {
    fun craft(recipe: ColonyEquipmentRecipe, inventory: ColonyInventory, workshopLevel: Int): EquipmentCraftResult? {
        if (workshopLevel < recipe.requiredWorkshopLevel) return null
        val consumed = inventory.consume(recipe.ingredients) ?: return null
        return EquipmentCraftResult(recipe.id, consumed.add(mapOf(recipe.product to recipe.quantity)), recipe.product, recipe.quantity)
    }
}
