package com.example.game.survival

import com.example.game.ColonyInventory
import com.example.game.ColonyItem
import com.example.game.ColonyRecipe
import com.example.game.CropType
import com.example.game.FarmPlot

/**
 * Deterministic, Compose-free rules for advancing the survival world.
 * Randomness is supplied by callers so simulations remain reproducible in tests.
 */
internal object SurvivalSimulation {
    internal data class TickResult(
        val state: SurvivalState,
        val message: String? = null
    )

    internal data class FarmTickResult(
        val state: SurvivalState,
        val work: ResidentFarmWorkResult
    )


    internal data class KitchenTickResult(
        val state: SurvivalState,
        val inventory: ColonyInventory,
        val order: ResidentKitchenOrder?,
        val event: KitchenEvent,
        val completedRecipeId: String? = null
    )

    internal data class WorkshopTickResult(
        val state: SurvivalState,
        val inventory: ColonyInventory,
        val order: ResidentWorkshopOrder?,
        val previousOrder: ResidentWorkshopOrder?,
        val event: ResidentWorkshopEvent
    )

    internal enum class KitchenEvent {
        NONE, MATERIALS_COLLECTED, COOKED, MATERIALS_RETURNED
    }



    fun workWorkshop(
        state: SurvivalState,
        residentId: Int,
        inventory: ColonyInventory,
        workshopLevel: Int,
        enabled: Boolean,
        night: Boolean,
        atStockpile: Boolean,
        atBench: Boolean
    ): WorkshopTickResult {
        val previousOrder = state.workshopOrders[residentId]
        val result = ResidentWorkshopSystem.workAtPosition(
            order = previousOrder,
            inventory = inventory,
            workshopLevel = workshopLevel,
            enabled = enabled,
            night = night,
            atStockpile = atStockpile,
            atBench = atBench
        )
        val orders = if (result.order == null) {
            state.workshopOrders - residentId
        } else {
            state.workshopOrders + (residentId to result.order)
        }
        return WorkshopTickResult(
            state = state.copy(workshopOrders = orders),
            inventory = result.inventory,
            order = result.order,
            previousOrder = previousOrder,
            event = result.event
        )
    }

    fun workKitchen(
        state: SurvivalState,
        residentId: Int,
        inventory: ColonyInventory,
        recipe: ColonyRecipe,
        kitchenLevel: Int,
        enabled: Boolean,
        canWork: Boolean,
        isNight: Boolean,
        atStockpile: Boolean,
        atKitchen: Boolean
    ): KitchenTickResult {
        val order = state.kitchenOrders[residentId]
        if (!enabled) {
            if (order == null) return KitchenTickResult(state, inventory, null, KitchenEvent.NONE)
            return KitchenTickResult(
                state.copy(kitchenOrders = state.kitchenOrders - residentId),
                inventory.add(order.cargo),
                null,
                KitchenEvent.MATERIALS_RETURNED
            )
        }
        if (isNight || !canWork) return KitchenTickResult(state, inventory, order, KitchenEvent.NONE)

        if (order == null) {
            if (!atStockpile || kitchenLevel < recipe.requiredKitchenLevel || !inventory.canAfford(recipe.ingredients)) {
                return KitchenTickResult(state, inventory, null, KitchenEvent.NONE)
            }
            val reserved = inventory.consume(recipe.ingredients)
                ?: return KitchenTickResult(state, inventory, null, KitchenEvent.NONE)
            val nextOrder = ResidentKitchenOrder(recipe, recipe.ingredients)
            return KitchenTickResult(
                state.copy(kitchenOrders = state.kitchenOrders + (residentId to nextOrder)),
                reserved,
                nextOrder,
                KitchenEvent.MATERIALS_COLLECTED
            )
        }

        if (!atKitchen) return KitchenTickResult(state, inventory, order, KitchenEvent.NONE)
        val progress = (order.progress + 0.08f).coerceAtMost(1f)
        if (progress < 1f) {
            val updated = order.copy(progress = progress)
            return KitchenTickResult(
                state.copy(kitchenOrders = state.kitchenOrders + (residentId to updated)),
                inventory,
                updated,
                KitchenEvent.NONE
            )
        }
        return KitchenTickResult(
            state.copy(kitchenOrders = state.kitchenOrders - residentId),
            inventory.add(order.recipe.products),
            null,
            KitchenEvent.COOKED,
            order.recipe.id
        )
    }

    fun ensureFarmPlots(state: SurvivalState, desiredCount: Int): SurvivalState {
        val target = desiredCount.coerceAtLeast(0)
        if (state.farmPlots.size >= target) return state
        val additions = (state.farmPlots.size until target).map { index ->
            FarmPlot("field-${index + 1}")
        }
        return state.copy(farmPlots = state.farmPlots + additions)
    }

    fun workFarmPlot(
        state: SurvivalState,
        plotId: String,
        inventory: ColonyInventory,
        selectedCropType: CropType,
        day: Int,
        mutationRoll: Float
    ): FarmTickResult? {
        if (state.farmLastWorkedDay[plotId] == day) return null
        val index = state.farmPlots.indexOfFirst { it.id == plotId }
        if (index < 0) return null
        val plot = state.farmPlots[index]
        val work = ResidentFarmSystem.workAtPlot(plot, inventory, selectedCropType, mutationRoll)
            ?: return null
        val plots = state.farmPlots.toMutableList().also { it[index] = work.plot }
        return FarmTickResult(
            state.copy(
                farmPlots = plots,
                farmLastWorkedDay = state.farmLastWorkedDay + (plotId to day)
            ),
            work
        )
    }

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
