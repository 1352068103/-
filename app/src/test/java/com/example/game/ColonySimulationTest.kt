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

    @Test
    fun plantingConsumesASeedAndRejectsEmptySeedStock() {
        val plot = FarmPlot("field-1")
        val inventory = ColonyInventory(mapOf(ColonyItem.SEED to 1))
        val planted = FarmSimulation.plant(plot, inventory)
        assertEquals(CropStage.GROWING, planted?.plot?.stage)
        assertEquals(0, planted?.inventory?.get(ColonyItem.SEED) ?: -1)
        assertNull(FarmSimulation.plant(plot, ColonyInventory()))
    }

    @Test
    fun cropNeedsWaterForEachGrowthDay() {
        val plot = FarmPlot("field-1", growthDays = 0)
        val dry = FarmSimulation.waterAndGrow(plot, ColonyInventory())
        assertNull(dry)
        val watered = FarmSimulation.waterAndGrow(
            plot, ColonyInventory(mapOf(ColonyItem.WATER to 1))
        )
        assertEquals(1, watered?.plot?.growthDays)
        assertEquals(0, watered?.inventory?.get(ColonyItem.WATER) ?: -1)
    }

    @Test
    fun simpleMealConsumesRealIngredientsAndProducesFoodAtomically() {
        val stock = ColonyInventory(
            mapOf(ColonyItem.POTATO to 2, ColonyItem.WATER to 1, ColonyItem.FOOD to 3)
        )
        val cooked = RecipeSimulation.cook(ColonyRecipes.SIMPLE_MEAL, stock, kitchenLevel = 1)
        assertEquals(0, cooked?.inventory?.get(ColonyItem.POTATO))
        assertEquals(0, cooked?.inventory?.get(ColonyItem.WATER))
        assertEquals(5, cooked?.inventory?.get(ColonyItem.FOOD))
        assertEquals(2, stock[ColonyItem.POTATO])
    }

    @Test
    fun cookingFailsWithoutIngredientsOrKitchenLevel() {
        assertNull(
            RecipeSimulation.cook(
                ColonyRecipes.SIMPLE_MEAL,
                ColonyInventory(mapOf(ColonyItem.POTATO to 2)),
                kitchenLevel = 1
            )
        )
        assertNull(
            RecipeSimulation.cook(
                ColonyRecipes.SIMPLE_MEAL,
                ColonyInventory(mapOf(ColonyItem.POTATO to 2, ColonyItem.WATER to 1)),
                kitchenLevel = 0
            )
        )
    }

    @Test
    fun rareGrowthRollsCreateGiantAndMutantCrops() {
        val plot = FarmPlot("field-rare", growthDays = 0)
        val water = ColonyInventory(mapOf(ColonyItem.WATER to 1))
        assertEquals(CropVariant.GIANT, FarmSimulation.waterAndGrow(plot, water, 0.02f)?.plot?.variant)
        assertEquals(CropVariant.MUTANT, FarmSimulation.waterAndGrow(plot, water, 0.004f)?.plot?.variant)
        assertEquals(CropVariant.NORMAL, FarmSimulation.waterAndGrow(plot, water, 0.5f)?.plot?.variant)
    }

    @Test
    fun giantCropHarvestProducesFourTimesAndResetsVariant() {
        val plot = FarmPlot("giant", growthDays = 4, harvestYield = 2, variant = CropVariant.GIANT)
        val harvested = FarmSimulation.harvest(plot, ColonyInventory())
        assertEquals(8, harvested?.inventory?.get(ColonyItem.POTATO))
        assertEquals(CropVariant.NORMAL, harvested?.plot?.variant)
        assertEquals(CropStage.EMPTY, harvested?.plot?.stage)
    }

    @Test
    fun mutantCropHarvestAddsSpecialProduceWithoutNormalCrop() {
        val plot = FarmPlot("mutant", growthDays = 4, harvestYield = 2, variant = CropVariant.MUTANT)
        val harvested = FarmSimulation.harvest(plot, ColonyInventory())
        assertEquals(2, harvested?.inventory?.get(ColonyItem.MUTANT_CROP))
        assertEquals(0, harvested?.inventory?.get(ColonyItem.POTATO))
    }

    @Test
    fun cropCatalogContainsEighteenDistinctCommonCrops() {
        assertEquals(19, CropType.values().size)
        assertEquals("土豆", CropType.POTATO.displayName)
        assertEquals("胡萝卜", CropType.CARROT.displayName)
        assertEquals("红薯", CropType.SWEET_POTATO.displayName)
        assertEquals("小麦", CropType.WHEAT.displayName)
        assertEquals("黄豆", CropType.SOYBEAN.displayName)
        assertEquals(ColonyItem.SOYBEAN_SEED, CropType.SOYBEAN.seedItem)
        assertEquals(ColonyItem.SOYBEAN, CropType.SOYBEAN.produceItem)
    }

    @Test
    fun eachCropConsumesItsOwnSeedAndHarvestsItsOwnProduce() {
        val plot = FarmPlot("carrot-field")
        val stock = ColonyInventory(mapOf(ColonyItem.CARROT_SEED to 1, ColonyItem.WATER to CropType.CARROT.growthDays))
        val planted = FarmSimulation.plant(plot, stock, CropType.CARROT)!!
        assertEquals(0, planted.inventory[ColonyItem.CARROT_SEED])
        var growing = planted.plot
        var inventory = planted.inventory
        repeat(CropType.CARROT.growthDays) {
            val result = FarmSimulation.waterAndGrow(growing, inventory, 1f)!!
            growing = result.plot
            inventory = result.inventory
        }
        val harvested = FarmSimulation.harvest(growing, inventory)!!
        assertEquals(CropStage.EMPTY, harvested.plot.stage)
        assertEquals(CropType.CARROT.harvestYield, harvested.inventory[ColonyItem.CARROT])
        assertEquals(0, harvested.inventory[ColonyItem.POTATO])
    }

    @Test
    fun everyCropHasItsOwnDistinctGrowthTimeAndProduceType() {
        val growthTimes = CropType.values().map { it.growthDays }
        assertEquals(CropType.values().size, growthTimes.toSet().size)
        assertTrue(growthTimes.all { it > 0 })
        assertTrue(CropType.PUMPKIN.growthDays > CropType.LETTUCE.growthDays)
        assertEquals(ColonyItem.WHEAT, CropType.WHEAT.produceItem)
        assertEquals(ColonyItem.STRAWBERRY, CropType.STRAWBERRY.produceItem)
    }


    @Test
    fun everyCropUsesItsOwnSeedAndProducesItsOwnHarvest() {
        CropType.values().forEach { crop ->
            val stock = ColonyInventory(mapOf(crop.seedItem to 1, ColonyItem.WATER to crop.growthDays))
            val planted = FarmSimulation.plant(FarmPlot("field-${crop.name}"), stock, crop)
            assertTrue("Should plant ${crop.displayName}", planted != null)
            assertEquals(0, planted!!.inventory[crop.seedItem])
            var plot = planted.plot
            var inventory = planted.inventory
            repeat(crop.growthDays) {
                val watered = FarmSimulation.waterAndGrow(plot, inventory, 1f)
                assertTrue("Should grow ${crop.displayName}", watered != null)
                plot = watered!!.plot
                inventory = watered.inventory
            }
            val harvested = FarmSimulation.harvest(plot, inventory)
            assertTrue("Should harvest ${crop.displayName}", harvested != null)
            assertEquals(crop.harvestYield, harvested!!.inventory[crop.produceItem])
        }
    }

    @Test
    fun recipeBookContainsEightRecipesWithProgressiveKitchenLevels() {
        assertEquals(9, ColonyRecipes.ALL.size)
        assertEquals(1, ColonyRecipes.SIMPLE_MEAL.requiredKitchenLevel)
        assertEquals(3, ColonyRecipes.STRAWBERRY_JAM.requiredKitchenLevel)
        assertEquals(mapOf(ColonyItem.SOYBEAN to 2, ColonyItem.WATER to 1), ColonyRecipes.SOY_MILK.ingredients)
        assertTrue(ColonyRecipes.ALL.all { it.ingredients.isNotEmpty() && it.products[ColonyItem.FOOD]!! > 0 })
    }

    @Test
    fun recipesConsumeExactIngredientsAndRespectKitchenLevel() {
        val recipe = ColonyRecipes.VEGETABLE_SOUP
        val poorStock = ColonyInventory(mapOf(ColonyItem.CARROT to 2, ColonyItem.WATER to 2))
        assertEquals(null, RecipeSimulation.cook(recipe, poorStock, 1))
        val stock = ColonyInventory(mapOf(ColonyItem.CARROT to 2, ColonyItem.CABBAGE to 1, ColonyItem.WATER to 2))
        assertEquals(null, RecipeSimulation.cook(recipe, stock, 0))
        val cooked = RecipeSimulation.cook(recipe, stock, 1)!!
        assertEquals(4, cooked.inventory[ColonyItem.FOOD])
        assertEquals(0, cooked.inventory[ColonyItem.CARROT])
        assertEquals(0, cooked.inventory[ColonyItem.CABBAGE])
        assertEquals(0, cooked.inventory[ColonyItem.WATER])
    }

    @Test
    fun matureCropHarvestAddsProduceAndResetsPlot() {
        val plot = FarmPlot("field-1", growthDays = 4, harvestYield = 2)
        val harvested = FarmSimulation.harvest(plot, ColonyInventory())
        assertEquals(CropStage.EMPTY, harvested?.plot?.stage)
        assertEquals(2, harvested?.inventory?.get(ColonyItem.POTATO) ?: -1)
        assertNull(FarmSimulation.harvest(FarmPlot("young", growthDays = 1), ColonyInventory()))
    }
    @Test
    fun workshopRecipeBookHasDistinctEquipmentAndProgressiveUnlocks() {
        assertEquals(4, ColonyEquipmentRecipes.ALL.size)
        assertEquals(1, ColonyEquipmentRecipes.BASIC_GEAR.requiredWorkshopLevel)
        assertEquals(3, ColonyEquipmentRecipes.FIELD_WEAPON.requiredWorkshopLevel)
        assertTrue(ColonyEquipmentRecipes.ALL.all { it.ingredients.isNotEmpty() && it.workRequired > 0f })
        assertEquals(4, ColonyEquipmentRecipes.ALL.map { it.product }.toSet().size)
    }

    @Test
    fun craftingConsumesExactMaterialsAndAddsNamedEquipment() {
        val stock = ColonyInventory(mapOf(ColonyItem.SCRAP to 5, ColonyItem.CLOTH to 2, ColonyItem.BASIC_EQUIPMENT to 3))
        val crafted = EquipmentCraftSimulation.craft(ColonyEquipmentRecipes.BASIC_GEAR, stock, workshopLevel = 1)
        assertEquals(1, crafted?.inventory?.get(ColonyItem.SCRAP))
        assertEquals(1, crafted?.inventory?.get(ColonyItem.CLOTH))
        assertEquals(4, crafted?.inventory?.get(ColonyItem.BASIC_EQUIPMENT))
        assertEquals(5, stock[ColonyItem.SCRAP])
    }

    @Test
    fun craftingFailsWithoutMaterialsOrWorkshopLevelWithoutChangingStock() {
        val stock = ColonyInventory(mapOf(ColonyItem.SCRAP to 7, ColonyItem.CLOTH to 1))
        assertNull(EquipmentCraftSimulation.craft(ColonyEquipmentRecipes.REINFORCED_GEAR, stock, 1))
        assertNull(EquipmentCraftSimulation.craft(ColonyEquipmentRecipes.REINFORCED_GEAR, stock, 2))
        assertEquals(7, stock[ColonyItem.SCRAP])
        assertEquals(1, stock[ColonyItem.CLOTH])
    }
}
