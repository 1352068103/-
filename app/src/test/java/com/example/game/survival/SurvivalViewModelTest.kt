package com.example.game.survival

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

internal class SurvivalViewModelTest {

    @Test
    fun globalPlayerPositionRestoresFromSavedStateAndResetClearsIt() {
        val savedState = androidx.lifecycle.SavedStateHandle()
        val firstViewModel = SurvivalViewModel(savedState)
        val location = WorldGeoPoint(1.3521, 103.8198)

        firstViewModel.setGlobalPlayerPosition(location)
        val recreatedViewModel = SurvivalViewModel(savedState)

        assertEquals(location, recreatedViewModel.state.value.globalPlayerPosition)
        recreatedViewModel.resetRun(recreatedViewModel.state.value.inventory)
        val nextViewModel = SurvivalViewModel(savedState)
        assertEquals(null, nextViewModel.state.value.globalPlayerPosition)
    }

    @Test
    fun globalTravelAdvancesByRealMetersAndClearsReachedTarget() {
        val start = WorldGeoPoint(0.0, 179.9)
        val destination = WorldGeoPoint(0.0, -179.9)
        val viewModel = SurvivalViewModel()
        viewModel.setGlobalPlayerPosition(start)
        viewModel.setGlobalTravelTarget(destination)

        assertTrue(viewModel.advanceGlobalTravel(5_000.0))
        val halfway = viewModel.state.value.globalPlayerPosition!!
        assertEquals(5_000.0, GlobalWorldGeometry.distanceMeters(start, halfway), 0.2)
        assertEquals(destination, viewModel.state.value.globalTravelTarget)

        assertTrue(viewModel.advanceGlobalTravel(30_000.0))
        assertEquals(destination, viewModel.state.value.globalPlayerPosition)
        assertEquals(null, viewModel.state.value.globalTravelTarget)
    }

    @Test
    fun globalTravelRequiresAPlayerPositionAndTarget() {
        val viewModel = SurvivalViewModel()
        assertFalse(viewModel.advanceGlobalTravel(100.0))
    }

    @Test
    fun globalWorldUsesRealSurfaceDistancesAndWrapsTheDateLine() {
        val equatorWest = WorldGeoPoint(0.0, 0.0)
        val equatorEast = WorldGeoPoint(0.0, 1.0)
        assertEquals(111_195.0, GlobalWorldGeometry.distanceMeters(equatorWest, equatorEast), 150.0)

        val acrossDateLineA = WorldGeoPoint(0.0, 179.0)
        val acrossDateLineB = WorldGeoPoint(0.0, -179.0)
        assertEquals(222_390.0, GlobalWorldGeometry.distanceMeters(acrossDateLineA, acrossDateLineB), 300.0)

        val moved = GlobalWorldGeometry.moveMeters(equatorWest, eastMeters = 1_000.0, northMeters = 0.0)
        assertEquals(1_000.0, GlobalWorldGeometry.distanceMeters(equatorWest, moved), 0.1)
    }

    @Test
    fun globalWorldChunkAddressCoversPolesAndWrapsLongitude() {
        assertEquals(
            WorldChunkAddress.from(WorldGeoPoint(12.345, 179.999)).latitudeBand,
            WorldChunkAddress.from(WorldGeoPoint(12.345, -179.999)).latitudeBand
        )
        assertEquals(WorldChunkAddress.LATITUDE_BANDS - 1, WorldChunkAddress.from(WorldGeoPoint(90.0, 0.0)).latitudeBand)
        assertEquals(0, WorldChunkAddress.from(WorldGeoPoint(-90.0, 0.0)).latitudeBand)
        assertEquals(
            WorldChunkAddress.wrapped(10, 0),
            WorldChunkAddress.wrapped(10, WorldChunkAddress.LONGITUDE_BANDS)
        )
    }

    @Test
    fun worldTerrainBlocksWaterAndTreeTrunksButAllowsGrassAndTrails() {
        assertFalse(SurvivalWorldTerrain.isWalkable(0.13f, 0.25f))
        assertFalse(SurvivalWorldTerrain.isWalkable(0.06f, 0.12f))
        assertTrue(SurvivalWorldTerrain.isWalkable(0.50f, 0.55f))
        assertTrue(SurvivalWorldTerrain.isWalkable(0.50f, 0.46f))
    }

    @Test
    fun playerMovementCannotEnterWaterAndSlidesAlongBlockedTerrain() {
        val viewModel = SurvivalViewModel()
        viewModel.setPlayerPosition(0.10f, 0.25f)

        viewModel.movePlayer(0.04f, 0f)

        assertEquals(0.10f, viewModel.state.value.playerX, 0.0001f)
        assertEquals(0.25f, viewModel.state.value.playerY, 0.0001f)

        viewModel.setPlayerPosition(0.50f, 0.55f)
        viewModel.movePlayer(0.02f, 0f)

        assertEquals(0.52f, viewModel.state.value.playerX, 0.0001f)
        assertEquals(0.55f, viewModel.state.value.playerY, 0.0001f)
    }

    @Test
    fun tappingTreeAndRockHarvestsResourcesAfterRequiredHits() {
        val viewModel = SurvivalViewModel()
        val initialWood = viewModel.state.value.inventory[com.example.game.ColonyItem.WOOD]
        val initialStone = viewModel.state.value.inventory[com.example.game.ColonyItem.STONE]

        assertTrue(viewModel.harvestResourceAt(0.06f, 0.12f))
        assertTrue(viewModel.harvestResourceAt(0.06f, 0.12f))
        assertTrue(viewModel.harvestResourceAt(0.06f, 0.12f))

        assertEquals(initialWood + 4, viewModel.state.value.inventory[com.example.game.ColonyItem.WOOD])
        assertFalse(viewModel.state.value.resourceNodes.any { it.id == "tree_0" })
        assertTrue(SurvivalWorldTerrain.isWalkable(0.06f, 0.12f, viewModel.state.value.clearedTrees))

        assertTrue(viewModel.harvestResourceAt(0.28f, 0.73f))
        assertTrue(viewModel.harvestResourceAt(0.28f, 0.73f))
        assertEquals(initialStone + 3, viewModel.state.value.inventory[com.example.game.ColonyItem.STONE])
        assertFalse(viewModel.state.value.resourceNodes.any { it.id == "rock_0" })
    }

    @Test
    fun tappingFarFromResourceDoesNotChangeInventory() {
        val viewModel = SurvivalViewModel()
        val before = viewModel.state.value.inventory

        assertFalse(viewModel.harvestResourceAt(0.50f, 0.50f))

        assertEquals(before, viewModel.state.value.inventory)
    }

    @Test
    fun explorationFogRevealsAroundPlayerAndKeepsPreviouslyExploredTiles() {
        val viewModel = SurvivalViewModel()
        val initial = viewModel.state.value.exploredTiles
        assertTrue(initial.isNotEmpty())
        assertTrue(SurvivalWorldTerrain.isTileExplored(initial, 12, 8))

        viewModel.setPlayerPosition(0.90f, 0.80f)
        val afterMove = viewModel.state.value.exploredTiles

        assertTrue(afterMove.size > initial.size)
        assertTrue(SurvivalWorldTerrain.isTileExplored(afterMove, 21, 12))
        assertTrue(initial.all { it in afterMove })
        assertTrue(SurvivalWorldTerrain.isTileVisible(21, 12, 0.90f, 0.80f))
        assertFalse(SurvivalWorldTerrain.isTileVisible(2, 2, 0.90f, 0.80f))
    }

    @Test
    fun explorationFogDoesNotRevealTheWholeWorldAtStart() {
        val state = SurvivalViewModel().state.value
        val totalTiles = SurvivalWorldTerrain.FOG_COLUMNS * SurvivalWorldTerrain.FOG_ROWS

        assertTrue(state.exploredTiles.size < totalTiles / 2)
        assertFalse(SurvivalWorldTerrain.isTileExplored(state.exploredTiles, 0, 0))
    }

    @Test
    fun residentUpdatesArePublishedThroughTheSingleStateSnapshot() {
        val viewModel = SurvivalViewModel()
        val original = viewModel.state.value.residents.single { it.id == 1 }

        viewModel.updateResident(1) { it.copy(hp = 42, onDuty = false) }

        val updated = viewModel.state.value.residents.single { it.id == 1 }
        assertEquals(42, updated.hp)
        assertFalse(updated.onDuty)
        assertEquals(original.copy(hp = 42, onDuty = false), updated)
    }

    @Test
    fun addingResidentAdvancesTheAuthoritativeNextId() {
        val viewModel = SurvivalViewModel()
        val newcomer = SurvivorResident(5, "测试居民", 2)

        viewModel.addResident(newcomer)

        assertEquals(newcomer, viewModel.state.value.residents.last())
        assertEquals(6, viewModel.state.value.nextResidentId)
    }

    @Test
    fun inventoryMutationsArePublishedThroughTheSingleStateSnapshot() {
        val viewModel = SurvivalViewModel()
        val initialWood = viewModel.state.value.inventory[com.example.game.ColonyItem.WOOD]

        viewModel.addResources(mapOf(com.example.game.ColonyItem.WOOD to 5))
        assertEquals(initialWood + 5, viewModel.state.value.inventory[com.example.game.ColonyItem.WOOD])

        assertTrue(viewModel.spendResource(com.example.game.ColonyItem.WOOD, 3))
        assertEquals(initialWood + 2, viewModel.state.value.inventory[com.example.game.ColonyItem.WOOD])
        assertFalse(viewModel.spendResource(com.example.game.ColonyItem.WOOD, 999))
        assertEquals(initialWood + 2, viewModel.state.value.inventory[com.example.game.ColonyItem.WOOD])
    }

    @Test
    fun replacingInventoryUpdatesTheAuthoritativeSnapshot() {
        val viewModel = SurvivalViewModel()
        val replacement = com.example.game.ColonyInventory(
            mapOf(com.example.game.ColonyItem.WOOD to 40)
        )

        viewModel.setInventory(replacement)

        assertEquals(replacement, viewModel.state.value.inventory)
    }

    @Test
    fun worldEntitiesArePublishedAndResetTogether() {
        val viewModel = SurvivalViewModel()
        val zombie = SurvivorZombie(0.3f, 0.4f, 5f)
        val wall = SurvivorWall(0.2f, 0.3f, 0)
        val crate = viewModel.state.value.lootCrates.first()

        viewModel.setZombies(listOf(zombie))
        viewModel.addWall(wall)
        viewModel.addTurret(0.7f, 0.8f)
        viewModel.removeLoot(crate)
        viewModel.setFoggy(true)

        assertEquals(listOf(zombie), viewModel.state.value.zombies)
        assertEquals(listOf(wall), viewModel.state.value.walls)
        assertEquals(listOf(0.7f to 0.8f), viewModel.state.value.turretPositions)
        assertEquals(1, viewModel.state.value.turretCount)
        assertFalse(crate in viewModel.state.value.lootCrates)
        assertTrue(viewModel.state.value.foggy)

        viewModel.resetWorldEntities()

        assertTrue(viewModel.state.value.zombies.isEmpty())
        assertTrue(viewModel.state.value.walls.isEmpty())
        assertTrue(viewModel.state.value.turretPositions.isEmpty())
        assertEquals(0, viewModel.state.value.turretCount)
        assertEquals(4, viewModel.state.value.lootCrates.size)
        assertFalse(viewModel.state.value.foggy)
    }

    @Test
    fun playerPositionIsPublishedAndMovementRespectsWorldBounds() {
        val viewModel = SurvivalViewModel()

        viewModel.movePlayer(0.06f, -0.06f)
        assertEquals(0.56f, viewModel.state.value.playerX, 0.0001f)
        assertEquals(0.49f, viewModel.state.value.playerY, 0.0001f)

        viewModel.setPlayerPosition(2f, -1f)
        assertEquals(0.95f, viewModel.state.value.playerX, 0.0001f)
        assertEquals(0.08f, viewModel.state.value.playerY, 0.0001f)

        // Move along the eastern boundary from a clear tile. The old test
        // started beside a tree, so the collision system correctly blocked it.
        viewModel.setPlayerPosition(0.95f, 0.50f)
        viewModel.movePlayer(0.06f, 0.06f)
        assertEquals(0.95f, viewModel.state.value.playerX, 0.0001f)
        assertEquals(0.56f, viewModel.state.value.playerY, 0.0001f)
    }

    @Test
    fun playerAndBaseHealthArePublishedThroughTheSingleStateSnapshot() {
        val viewModel = SurvivalViewModel()

        viewModel.setPlayerHp(47)
        viewModel.setBaseHp(28)

        assertEquals(47, viewModel.state.value.playerHp)
        assertEquals(28, viewModel.state.value.baseHp)

        viewModel.setPlayerHp(140)
        viewModel.setBaseHp(-10)
        assertEquals(100, viewModel.state.value.playerHp)
        assertEquals(0, viewModel.state.value.baseHp)

        viewModel.resetHealth()
        assertEquals(100, viewModel.state.value.playerHp)
        assertEquals(100, viewModel.state.value.baseHp)
    }

    @Test
    fun residentSupportPublishesPlayerHealingAndBaseRepairs() {
        val viewModel = SurvivalViewModel()
        viewModel.setPlayerHp(50)
        viewModel.setBaseHp(50)

        val result = viewModel.advanceResidentSupport(
            elapsed = 24,
            isNight = false,
            playerHp = 50,
            nightInjury = null,
            loyaltyRolls = emptyList()
        )

        assertTrue(result.playerHp > 50)
        assertTrue(result.state.baseHp > 50)
        assertEquals(result.playerHp, viewModel.state.value.playerHp)
        assertEquals(result.state.baseHp, viewModel.state.value.baseHp)
    }

    @Test
    fun clockAndKillUpdatesArePublishedThroughTheSingleStateSnapshot() {
        val viewModel = SurvivalViewModel()

        viewModel.setMessage("测试提示")
        assertEquals("测试提示", viewModel.state.value.message)
        viewModel.addKills(3)
        viewModel.setAttackCooldown(2)
        viewModel.markPlaceSearched("market")
        val firstTick = viewModel.advanceClock()

        assertEquals(3, viewModel.state.value.kills)
        assertEquals(1, firstTick.state.attackCooldown)
        assertEquals(firstTick.state.elapsedTicks, viewModel.state.value.elapsedTicks)
        assertEquals(firstTick.state.day, viewModel.state.value.day)
        assertEquals(firstTick.state.isNight, viewModel.state.value.isNight)
        assertEquals(setOf("market"), viewModel.state.value.searchedPlaces)

        viewModel.resetRunProgress()
        viewModel.resetSearchedPlaces()
        assertEquals(0, viewModel.state.value.kills)
        assertTrue(viewModel.state.value.searchedPlaces.isEmpty())
    }

    @Test
    fun facilityAndSelectionUpdatesArePublishedAndClamped() {
        val viewModel = SurvivalViewModel()
        viewModel.setFacilityLevels(dormLevel = 2, farmLevel = 1, workshopLevel = 3, cafeteriaLevel = 9)
        viewModel.setSelectedResidentId(2)
        viewModel.setStoryChoice(1)
        viewModel.setSelectedCropType(com.example.game.CropType.SOYBEAN)
        viewModel.setSelectedKitchenRecipe(4)
        assertEquals(2, viewModel.state.value.dormLevel)
        assertEquals(1, viewModel.state.value.farmLevel)
        assertEquals(3, viewModel.state.value.workshopLevel)
        assertEquals(3, viewModel.state.value.cafeteriaLevel)
        assertEquals(2, viewModel.state.value.selectedResidentId)
        assertEquals(1, viewModel.state.value.storyChoice)
        assertEquals(com.example.game.CropType.SOYBEAN, viewModel.state.value.selectedCropType)
        assertEquals(4, viewModel.state.value.selectedKitchenRecipe)
    }

    @Test
    fun resetRunRestoresEverySimulationFieldInOneSnapshot() {
        val viewModel = SurvivalViewModel()
        val inventory = com.example.game.ColonyInventory(
            mapOf(com.example.game.ColonyItem.WOOD to 12)
        )

        viewModel.setPlayerPosition(0.8f, 0.9f)
        viewModel.setPlayerHp(21)
        viewModel.setBaseHp(34)
        viewModel.setFoggy(true)
        viewModel.setZombies(listOf(SurvivorZombie(0.3f, 0.4f)))
        viewModel.addWall(SurvivorWall(0.2f, 0.3f, 0))
        viewModel.addTurret(0.7f, 0.8f)
        viewModel.removeLoot(viewModel.state.value.lootCrates.first())
        viewModel.addResident(SurvivorResident(4, "测试居民", 2))
        viewModel.setSelectedResidentId(4)
        viewModel.setStoryChoice(1)
        viewModel.setSelectedCropType(com.example.game.CropType.SOYBEAN)
        viewModel.setSelectedKitchenRecipe(3)
        viewModel.setFacilityLevels(dormLevel = 2, farmLevel = 2, workshopLevel = 1, cafeteriaLevel = 3)
        viewModel.setCampMorale(10)
        viewModel.setMessage("旧档案")
        viewModel.addKills(9)
        viewModel.markPlaceSearched("market")
        viewModel.advanceClock()
        viewModel.startConstruction(SurvivorConstruction(0.4f, 0.5f, 1))
        viewModel.ensureFarmPlots(2)

        viewModel.resetRun(inventory)

        assertEquals(
            SurvivalState(
                inventory = inventory,
                message = "新家园计划重新启动！欢迎所有世界的迷路居民！"
            ),
            viewModel.state.value
        )
    }

    @Test
    fun resetResidentsRestoresInitialRosterAndStoryProgress() {
        val viewModel = SurvivalViewModel()
        viewModel.addResident(SurvivorResident(4, "测试居民", 2))
        viewModel.setCampMorale(12)

        viewModel.resetResidents()

        assertEquals(listOf(1, 2, 3, 4), viewModel.state.value.residents.map { it.id })
        assertEquals(5, viewModel.state.value.nextResidentId)
        assertEquals(1, viewModel.state.value.selectedResidentId)
        assertEquals(65, viewModel.state.value.campMorale)
        assertEquals(0, viewModel.state.value.storyStage)
        assertEquals(null, viewModel.state.value.activeStory)
        assertTrue(viewModel.state.value.residents.all { it.hp == 100 })
    }

    @Test
    fun addingResidentWithDuplicateIdDoesNotCreateDuplicateResident() {
        val viewModel = SurvivalViewModel()
        val before = viewModel.state.value

        viewModel.addResident(SurvivorResident(1, "重复 ID", 2))

        assertEquals(before.residents, viewModel.state.value.residents)
        assertEquals(before.nextResidentId, viewModel.state.value.nextResidentId)
    }

    @Test
    fun resetResidentsRefundsReservedCargoAndClearsOrdersAndConstruction() {
        val viewModel = SurvivalViewModel()
        val kitchenRecipe = com.example.game.ColonyRecipes.ALL.first()
        val workshopRecipe = com.example.game.ColonyEquipmentRecipes.ALL.first()
        val initialItems = (kitchenRecipe.ingredients.entries + workshopRecipe.ingredients.entries)
            .groupBy { it.key }
            .mapValues { (_, entries) -> entries.sumOf { it.value } }
        val initialInventory = com.example.game.ColonyInventory(initialItems)
        viewModel.setInventory(initialInventory)

        viewModel.workWorkshop(
            residentId = 1,
            inventory = viewModel.state.value.inventory,
            workshopLevel = workshopRecipe.requiredWorkshopLevel,
            enabled = true,
            night = false,
            atStockpile = true,
            atBench = false
        )
        viewModel.workKitchen(
            residentId = 1,
            inventory = viewModel.state.value.inventory,
            recipe = kitchenRecipe,
            kitchenLevel = kitchenRecipe.requiredKitchenLevel,
            enabled = true,
            canWork = true,
            isNight = false,
            atStockpile = true,
            atKitchen = false
        )
        viewModel.startConstruction(SurvivorConstruction(0.5f, 0.5f, 1))

        val reservedState = viewModel.state.value
        assertTrue(reservedState.kitchenOrders.containsKey(1))
        assertTrue(reservedState.workshopOrders.containsKey(1))
        assertTrue(reservedState.inventory != initialInventory)

        viewModel.resetResidents()

        val reset = viewModel.state.value
        assertEquals(initialInventory, reset.inventory)
        assertTrue(reset.kitchenOrders.isEmpty())
        assertTrue(reset.workshopOrders.isEmpty())
        assertEquals(null, reset.construction)
        assertEquals(listOf(1, 2, 3, 4), reset.residents.map { it.id })
        assertTrue(reset.residents.any { it.id == 4 && it.isGptCompanion })
        assertEquals(5, reset.nextResidentId)
        assertEquals(1, reset.selectedResidentId)
    }

    @Test
    fun farmWorkPublishesSeedConsumptionToAuthoritativeInventory() {
        val viewModel = SurvivalViewModel()
        val seed = com.example.game.CropType.POTATO.seedItem
        viewModel.setInventory(com.example.game.ColonyInventory(mapOf(seed to 2)))
        viewModel.ensureFarmPlots(1)

        val work = viewModel.workFarmPlot(
            plotId = "field-1",
            inventory = viewModel.state.value.inventory,
            selectedCropType = com.example.game.CropType.POTATO,
            day = 1,
            mutationRoll = 0.5f
        )

        assertTrue(work != null)
        assertEquals(1, viewModel.state.value.inventory[seed])
        assertEquals(work?.inventory, viewModel.state.value.inventory)
    }

    @Test
    fun workshopWorkPublishesReservedMaterialsAndCraftedInventory() {
        val viewModel = SurvivalViewModel()
        val recipe = com.example.game.ColonyEquipmentRecipes.ALL.first()
        val inventory = com.example.game.ColonyInventory(recipe.ingredients)
        viewModel.setInventory(inventory)

        val result = viewModel.workWorkshop(
            residentId = 1,
            inventory = inventory,
            workshopLevel = recipe.requiredWorkshopLevel,
            enabled = true,
            night = false,
            atStockpile = true,
            atBench = false
        )

        assertEquals(result.inventory, viewModel.state.value.inventory)
        assertTrue(viewModel.state.value.inventory != inventory)
    }

    @Test
    fun kitchenWorkPublishesReservedIngredientsToAuthoritativeInventory() {
        val viewModel = SurvivalViewModel()
        val recipe = com.example.game.ColonyRecipes.ALL.first()
        val inventory = com.example.game.ColonyInventory(recipe.ingredients)
        viewModel.setInventory(inventory)

        val result = viewModel.workKitchen(
            residentId = 1,
            inventory = inventory,
            recipe = recipe,
            kitchenLevel = recipe.requiredKitchenLevel,
            enabled = true,
            canWork = true,
            isNight = false,
            atStockpile = true,
            atKitchen = false
        )

        assertEquals(result.inventory, viewModel.state.value.inventory)
        assertTrue(viewModel.state.value.inventory != inventory)
    }

    @Test
    fun removingResidentRefundsReservedKitchenAndWorkshopCargoAndClearsAssignments() {
        val viewModel = SurvivalViewModel()
        val kitchenRecipe = com.example.game.ColonyRecipes.ALL.first()
        val workshopRecipe = com.example.game.ColonyEquipmentRecipes.ALL.first()
        val initialItems = (kitchenRecipe.ingredients.entries + workshopRecipe.ingredients.entries)
            .groupBy { it.key }
            .mapValues { (_, entries) -> entries.sumOf { it.value } }
        val initialInventory = com.example.game.ColonyInventory(initialItems)
        viewModel.setInventory(initialInventory)
        viewModel.setSelectedResidentId(1)
        viewModel.startConstruction(SurvivorConstruction(0.4f, 0.5f, builderId = 1))

        viewModel.workWorkshop(
            residentId = 1,
            inventory = viewModel.state.value.inventory,
            workshopLevel = workshopRecipe.requiredWorkshopLevel,
            enabled = true,
            night = false,
            atStockpile = true,
            atBench = false
        )
        viewModel.workKitchen(
            residentId = 1,
            inventory = viewModel.state.value.inventory,
            recipe = kitchenRecipe,
            kitchenLevel = kitchenRecipe.requiredKitchenLevel,
            enabled = true,
            canWork = true,
            isNight = false,
            atStockpile = true,
            atKitchen = false
        )
        assertTrue(viewModel.state.value.kitchenOrders.containsKey(1))
        assertTrue(viewModel.state.value.workshopOrders.containsKey(1))
        assertTrue(viewModel.state.value.inventory != initialInventory)

        // Also cover callers that remove residents through the general list-update API.
        viewModel.updateResidents { residents -> residents.filterNot { it.id == 1 } }

        val state = viewModel.state.value
        assertEquals(listOf(2, 3, 4), state.residents.map { it.id })
        assertEquals(initialInventory, state.inventory)
        assertFalse(state.kitchenOrders.containsKey(1))
        assertFalse(state.workshopOrders.containsKey(1))
        assertEquals(2, state.selectedResidentId)
        assertEquals(null, state.construction)
    }

    @Test
    fun removeResidentReturnsFalseForUnknownIdAndRemovesExistingResident() {
        val viewModel = SurvivalViewModel()

        assertFalse(viewModel.removeResident(999))
        assertTrue(viewModel.removeResident(2))

        assertEquals(listOf(1, 3, 4), viewModel.state.value.residents.map { it.id })
        assertEquals(1, viewModel.state.value.selectedResidentId)
        assertFalse(viewModel.removeResident(2))
    }

    @Test
    fun removingAllOrdinaryResidentsKeepsGptCompanionSelected() {
        val viewModel = SurvivalViewModel()
        viewModel.updateResidents { emptyList() }

        assertEquals(listOf(4), viewModel.state.value.residents.map { it.id })
        assertEquals(4, viewModel.state.value.selectedResidentId)
        assertTrue(viewModel.state.value.residents.single().isGptCompanion)
    }

    @Test
    fun kitchenOrdersDoNotRetainCallerOwnedRecipeMaps() {
        val viewModel = SurvivalViewModel()
        val ingredients = mutableMapOf(
            com.example.game.ColonyItem.POTATO to 2,
            com.example.game.ColonyItem.WATER to 1
        )
        val products = mutableMapOf(com.example.game.ColonyItem.FOOD to 2)
        val recipe = com.example.game.ColonyRecipe(
            id = "mutable-test-recipe",
            ingredients = ingredients,
            products = products
        )
        viewModel.setInventory(
            com.example.game.ColonyInventory(
                mapOf(
                    com.example.game.ColonyItem.POTATO to 2,
                    com.example.game.ColonyItem.WATER to 1
                )
            )
        )

        viewModel.workKitchen(
            residentId = 1,
            inventory = viewModel.state.value.inventory,
            recipe = recipe,
            kitchenLevel = 1,
            enabled = true,
            canWork = true,
            isNight = false,
            atStockpile = true,
            atKitchen = false
        )

        val reservedOrder = viewModel.state.value.kitchenOrders.getValue(1)
        ingredients[com.example.game.ColonyItem.WATER] = 99
        products[com.example.game.ColonyItem.FOOD] = 99

        assertEquals(
            mapOf(
                com.example.game.ColonyItem.POTATO to 2,
                com.example.game.ColonyItem.WATER to 1
            ),
            reservedOrder.cargo
        )
        assertEquals(2, reservedOrder.recipe.products[com.example.game.ColonyItem.FOOD])

        repeat(13) {
            viewModel.workKitchen(
                residentId = 1,
                inventory = viewModel.state.value.inventory,
                recipe = recipe,
                kitchenLevel = 1,
                enabled = true,
                canWork = true,
                isNight = false,
                atStockpile = false,
                atKitchen = true
            )
        }

        assertEquals(0, viewModel.state.value.inventory[com.example.game.ColonyItem.POTATO])
        assertEquals(0, viewModel.state.value.inventory[com.example.game.ColonyItem.WATER])
        assertEquals(2, viewModel.state.value.inventory[com.example.game.ColonyItem.FOOD])
        assertFalse(viewModel.state.value.kitchenOrders.containsKey(1))
    }

    @Test
    fun inventoryDoesNotRetainCallerOwnedMutableAmounts() {
        val viewModel = SurvivalViewModel()
        val amounts = mutableMapOf(com.example.game.ColonyItem.WOOD to 7)

        viewModel.setInventory(com.example.game.ColonyInventory(amounts))
        amounts[com.example.game.ColonyItem.WOOD] = 99

        assertEquals(7, viewModel.state.value.inventory[com.example.game.ColonyItem.WOOD])

        val updatedAmounts = mutableMapOf(com.example.game.ColonyItem.SCRAP to 4)
        viewModel.updateInventory { com.example.game.ColonyInventory(updatedAmounts) }
        updatedAmounts[com.example.game.ColonyItem.SCRAP] = 88

        assertEquals(4, viewModel.state.value.inventory[com.example.game.ColonyItem.SCRAP])
    }

    @Test
    fun residentUpdatesDoNotRetainCallerOwnedMutableList() {
        val viewModel = SurvivalViewModel()
        val externalResidents = mutableListOf(SurvivorResident(9, "临时居民", 1))

        viewModel.updateResidents { externalResidents }
        externalResidents.clear()

        assertEquals(listOf(9, 4), viewModel.state.value.residents.map { it.id })
    }


    @Test fun gptCompanionIsProtectedAndNotInRecruitmentPool() {
        val vm = SurvivalViewModel()
        val companion = vm.state.value.residents.single { it.isGptCompanion }
        assertEquals("橘枇缇", companion.name)
        assertEquals("GPT · 跨世界伙伴", companion.origin)
        assertFalse(vm.removeResident(companion.id))
        vm.updateResidents { it.filterNot { resident -> resident.isGptCompanion } }
        assertTrue(vm.state.value.residents.any { it.isGptCompanion })
        assertFalse(residentNames.contains("橘枇缇"))
    }

    @Test fun gptCompanionDoesNotReceiveOrdinaryWorkAssignments() {
        val state = SurvivalViewModel().state.value
        val index = state.residents.indexOfFirst { it.isGptCompanion }
        val moved = ResidentSystem.moveOne(index, state.residents, false, null, emptyList(), emptyMap(), 1, emptySet(), emptySet())
        assertEquals(state.residents[index].x, moved.x)
        assertEquals(state.residents[index].y, moved.y)
        assertEquals(ResidentAction.IDLE, moved.action)
    }
}
