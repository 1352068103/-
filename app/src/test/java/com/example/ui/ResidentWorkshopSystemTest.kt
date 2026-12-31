package com.example.ui

import com.example.game.survival.*
import com.example.game.ColonyEquipmentRecipes
import com.example.game.ColonyInventory
import com.example.game.ColonyItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class ResidentWorkshopSystemTest {
    @Test
    fun `resident reserves exact recipe materials at stockpile`() {
        val inventory = ColonyInventory(mapOf(ColonyItem.SCRAP to 8, ColonyItem.CLOTH to 2))
        val result = ResidentWorkshopSystem.workAtPosition(
            order = null,
            inventory = inventory,
            workshopLevel = 1,
            enabled = true,
            night = false,
            atStockpile = true,
            atBench = false
        )

        assertEquals(4, result.inventory[ColonyItem.SCRAP])
        assertEquals(1, result.inventory[ColonyItem.CLOTH])
        assertEquals(ResidentWorkshopEvent.MATERIALS_COLLECTED, result.event)
        assertNotNull(result.order)
        assertEquals(mapOf(ColonyItem.SCRAP to 4, ColonyItem.CLOTH to 1), result.order!!.cargo)
    }

    @Test
    fun `night pauses carried order without losing cargo or progress`() {
        val recipe = ColonyEquipmentRecipes.BASIC_GEAR
        val order = ResidentWorkshopOrder(recipe, recipe.ingredients, 0.4f)
        val inventory = ColonyInventory(mapOf(ColonyItem.WOOD to 3))

        val result = ResidentWorkshopSystem.workAtPosition(
            order, inventory, 1, true, true, false, true
        )

        assertEquals(inventory, result.inventory)
        assertEquals(order, result.order)
        assertEquals(ResidentWorkshopEvent.NONE, result.event)
    }

    @Test
    fun `resident completes crafting and stores finished equipment`() {
        val recipe = ColonyEquipmentRecipes.BASIC_GEAR
        var inventory = ColonyInventory(mapOf(ColonyItem.WOOD to 2))
        var order: ResidentWorkshopOrder? = ResidentWorkshopOrder(recipe, recipe.ingredients)

        repeat(50) {
            val result = ResidentWorkshopSystem.workAtPosition(
                order, inventory, 1, true, false, false, true
            )
            inventory = result.inventory
            order = result.order
        }

        assertNull(order)
        assertEquals(1, inventory[ColonyItem.BASIC_EQUIPMENT])
        assertEquals(2, inventory[ColonyItem.WOOD])
        assertEquals(0, inventory[ColonyItem.SCRAP])
        assertEquals(0, inventory[ColonyItem.CLOTH])
    }

    @Test
    fun `reassignment returns reserved materials exactly once`() {
        val recipe = ColonyEquipmentRecipes.BASIC_GEAR
        val order = ResidentWorkshopOrder(recipe, recipe.ingredients, 0.6f)
        val inventory = ColonyInventory(mapOf(ColonyItem.WOOD to 1))

        val result = ResidentWorkshopSystem.workAtPosition(
            order, inventory, 1, false, false, false, false
        )

        assertNull(result.order)
        assertEquals(4, result.inventory[ColonyItem.SCRAP])
        assertEquals(1, result.inventory[ColonyItem.CLOTH])
        assertEquals(1, result.inventory[ColonyItem.WOOD])
        assertEquals(ResidentWorkshopEvent.MATERIALS_RETURNED, result.event)
    }

    @Test
    fun `invalid reserved cargo is refunded when crafting cannot complete`() {
        val recipe = ColonyEquipmentRecipes.BASIC_GEAR
        val wrongCargo = mapOf(ColonyItem.SCRAP to 1)
        val order = ResidentWorkshopOrder(recipe, wrongCargo, 0.99f)
        val inventory = ColonyInventory(mapOf(ColonyItem.WOOD to 2))

        val result = ResidentWorkshopSystem.workAtPosition(
            order, inventory, 1, true, false, false, true
        )

        assertNull(result.order)
        assertEquals(1, result.inventory[ColonyItem.SCRAP])
        assertEquals(2, result.inventory[ColonyItem.WOOD])
        assertEquals(ResidentWorkshopEvent.MATERIALS_RETURNED, result.event)
    }
}
