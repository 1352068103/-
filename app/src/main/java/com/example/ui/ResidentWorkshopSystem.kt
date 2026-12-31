package com.example.ui

import com.example.game.ColonyEquipmentRecipe
import com.example.game.ColonyEquipmentRecipes
import com.example.game.ColonyInventory
import com.example.game.ColonyItem
import com.example.game.EquipmentCraftSimulation

internal data class ResidentWorkshopOrder(
    val recipe: ColonyEquipmentRecipe,
    val cargo: Map<ColonyItem, Int>,
    val progress: Float = 0f
)

internal enum class ResidentWorkshopEvent {
    NONE, MATERIALS_COLLECTED, CRAFTED, MATERIALS_RETURNED
}

internal data class ResidentWorkshopWorkResult(
    val inventory: ColonyInventory,
    val order: ResidentWorkshopOrder?,
    val event: ResidentWorkshopEvent
)

/**
 * Owns workshop resource transactions and crafting progress for one resident.
 * Movement and UI feedback remain in SurvivalScreen.
 */
internal object ResidentWorkshopSystem {
    fun workAtPosition(
        order: ResidentWorkshopOrder?,
        inventory: ColonyInventory,
        workshopLevel: Int,
        enabled: Boolean,
        night: Boolean,
        atStockpile: Boolean,
        atBench: Boolean
    ): ResidentWorkshopWorkResult {
        if (!enabled) {
            if (order == null) return ResidentWorkshopWorkResult(inventory, null, ResidentWorkshopEvent.NONE)
            return ResidentWorkshopWorkResult(
                inventory.add(order.cargo),
                null,
                ResidentWorkshopEvent.MATERIALS_RETURNED
            )
        }

        // Night pauses the order without losing reserved materials or progress.
        if (night) return ResidentWorkshopWorkResult(inventory, order, ResidentWorkshopEvent.NONE)

        if (order == null) {
            if (!atStockpile) return ResidentWorkshopWorkResult(inventory, null, ResidentWorkshopEvent.NONE)
            val recipe = ColonyEquipmentRecipes.ALL.firstOrNull {
                it.requiredWorkshopLevel <= workshopLevel && inventory.canAfford(it.ingredients)
            } ?: return ResidentWorkshopWorkResult(inventory, null, ResidentWorkshopEvent.NONE)
            val reserved = inventory.consume(recipe.ingredients)
                ?: return ResidentWorkshopWorkResult(inventory, null, ResidentWorkshopEvent.NONE)
            return ResidentWorkshopWorkResult(
                reserved,
                ResidentWorkshopOrder(recipe, recipe.ingredients),
                ResidentWorkshopEvent.MATERIALS_COLLECTED
            )
        }

        if (!atBench) return ResidentWorkshopWorkResult(inventory, order, ResidentWorkshopEvent.NONE)

        val progress = (order.progress + 0.08f / order.recipe.workRequired.coerceAtLeast(1f)).coerceAtMost(1f)
        if (progress < 1f - 0.0001f) {
            return ResidentWorkshopWorkResult(inventory, order.copy(progress = progress), ResidentWorkshopEvent.NONE)
        }

        val crafted = EquipmentCraftSimulation.craft(
            order.recipe,
            ColonyInventory(order.cargo),
            workshopLevel
        )
        return if (crafted != null) {
            ResidentWorkshopWorkResult(
                inventory.add(mapOf(crafted.craftedItem to crafted.quantity)),
                null,
                ResidentWorkshopEvent.CRAFTED
            )
        } else {
            ResidentWorkshopWorkResult(
                inventory.add(order.cargo),
                null,
                ResidentWorkshopEvent.MATERIALS_RETURNED
            )
        }
    }
}
