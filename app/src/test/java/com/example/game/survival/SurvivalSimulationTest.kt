package com.example.game.survival

import com.example.game.ColonyInventory
import com.example.game.ColonyEquipmentRecipes
import com.example.game.ColonyRecipes
import com.example.game.ColonyItem
import com.example.game.CropStage
import com.example.game.CropType
import com.example.game.FarmPlot
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SurvivalSimulationTest {
    @Test
    fun clockAdvancesElapsedTicksAndCountsDownAttackCooldown() {
        val state = SurvivalState(elapsedTicks = 5, attackCooldown = 2)
        val result = SurvivalSimulation.advanceClock(state)
        assertEquals(6, result.state.elapsedTicks)
        assertEquals(1, result.state.attackCooldown)
        assertEquals(1, result.state.day)
        assertEquals(false, result.state.isNight)
        assertEquals(false, result.phaseChanged)
    }

    @Test
    fun clockEntersNightEveryTwentyFourTicksWithoutAdvancingDay() {
        val state = SurvivalState(elapsedTicks = 23, day = 3, isNight = false)
        val result = SurvivalSimulation.advanceClock(state)
        assertEquals(24, result.state.elapsedTicks)
        assertEquals(3, result.state.day)
        assertEquals(true, result.state.isNight)
        assertEquals(true, result.phaseChanged)
        assertEquals(true, result.enteredNight)
        assertEquals(false, result.enteredDawn)
    }

    @Test
    fun clockAdvancesDayWhenNightEnds() {
        val state = SurvivalState(elapsedTicks = 47, day = 3, isNight = true)
        val result = SurvivalSimulation.advanceClock(state)
        assertEquals(48, result.state.elapsedTicks)
        assertEquals(4, result.state.day)
        assertEquals(false, result.state.isNight)
        assertEquals(true, result.enteredDawn)
        assertEquals(false, result.enteredNight)
    }

    @Test
    fun automaticConstructionReservesEightWoodAndUsesNextStableHomeSpot() {
        val state = SurvivalState(
            inventory = ColonyInventory(mapOf(ColonyItem.WOOD to 10)),
            residents = listOf(SurvivorResident(7, "建筑师", 0))
        )
        val result = SurvivalSimulation.tryStartAutomaticConstruction(
            state, state.inventory, state.residents
        )
        assertEquals(2, result.state.inventory[ColonyItem.WOOD])
        assertEquals(SurvivorConstruction(0.12f, 0.42f, 7), result.state.construction)
        assertEquals("🏗️ 建筑师开始规划新小屋！已预留 8 木材，施工中……", result.message)
    }

    @Test
    fun automaticConstructionRequiresMaterialsAndAnAvailableHomeSlot() {
        val noWood = SurvivalState(
            inventory = ColonyInventory(),
            residents = listOf(SurvivorResident(1, "居民", 0))
        )
        assertNull(SurvivalSimulation.tryStartAutomaticConstruction(
            noWood, noWood.inventory, noWood.residents
        ).state.construction)

        val full = SurvivalState(
            homes = List(6) { SurvivorHome(0.1f * it, 0.2f) },
            inventory = ColonyInventory(mapOf(ColonyItem.WOOD to 20)),
            residents = listOf(SurvivorResident(1, "居民", 0))
        )
        val result = SurvivalSimulation.tryStartAutomaticConstruction(
            full, full.inventory, full.residents
        )
        assertNull(result.state.construction)
        assertEquals(20, result.state.inventory[ColonyItem.WOOD])
    }

    @Test
    fun acceptingFirstStoryVisitorAddsResidentAndRaisesTrustAndMorale() {
        val event = SurvivorStoryEvent(1, "title", "text", "A", "B")
        val result = SurvivalSimulation.resolveStoryChoice(
            SurvivalState(), event, choice = 0, residentCapacity = 8
        ).state
        assertEquals(4, result.residents.size)
        assertEquals("季遥", result.residents.last().name)
        assertEquals(5, result.nextResidentId)
        assertEquals(true, result.rescuedStranger)
        assertEquals(1, result.trustScore)
        assertEquals(70, result.campMorale)
        assertEquals(1, result.storyStage)
        assertNull(result.activeStory)
    }

    @Test
    fun firstStoryAlternativeDoesNotExceedResidentCapacity() {
        val state = SurvivalState(
            residents = List(8) { index -> SurvivorResident(index + 1, "居民$index", 0) },
            nextResidentId = 9
        )
        val result = SurvivalSimulation.resolveStoryChoice(
            state, SurvivorStoryEvent(1, "title", "text", "A", "B"),
            choice = 0, residentCapacity = 8
        ).state
        assertEquals(8, result.residents.size)
        assertEquals(false, result.rescuedStranger)
    }

    @Test
    fun storyChoiceWithoutEngineerAwardsFallbackScrapOnly() {
        val state = SurvivalState(
            residents = listOf(SurvivorResident(1, "林芽", 0)),
            inventory = ColonyInventory()
        )
        val result = SurvivalSimulation.resolveStoryChoice(
            state, SurvivorStoryEvent(3, "title", "text", "A", "B"),
            choice = 0, residentCapacity = 8
        ).state
        assertEquals(1, result.inventory[ColonyItem.SCRAP])
        assertEquals(0, result.trustScore)
        assertEquals("🧰 没有工程师同行，大家靠蛮力拖回几块还能用的零件。", result.message)
    }

    @Test
    fun storyChoiceBUpdatesResourcesAndPreservesOriginalNetTrust() {
        val state = SurvivalState(
            residents = listOf(SurvivorResident(1, "居民", 0, loyalty = 1)),
            inventory = ColonyInventory(),
            trustScore = 7
        )
        val result = SurvivalSimulation.resolveStoryChoice(
            state, SurvivorStoryEvent(4, "title", "text", "A", "B"),
            choice = 1, residentCapacity = 8
        ).state
        assertEquals(7, result.trustScore)
        assertEquals(2, result.inventory[ColonyItem.SCRAP])
        assertEquals(2, result.inventory[ColonyItem.WOOD])
        assertEquals(1, result.residents.single().loyalty)
        assertEquals(4, result.storyStage)
    }

    @Test
    fun storyUnlocksFirstChapterOnlyAtEligibleDawnTick() {
        val early = SurvivalSimulation.advanceStory(
            SurvivalState(), day = 1, isNight = false, elapsed = 2,
            storyStage = 0, activeStory = null
        )
        assertNull(early.state.activeStory)

        val event = SurvivalSimulation.advanceStory(
            SurvivalState(), day = 2, isNight = false, elapsed = 26,
            storyStage = 0, activeStory = null
        ).state.activeStory
        assertEquals(1, event?.id)
        assertEquals("今天又有新人掉下来了", event?.title)
        assertEquals("先检查伤势，邀请加入", event?.choiceA)
    }

    @Test
    fun storyDoesNotUnlockAtNightOrWhileAnotherConversationIsPending() {
        val pending = SurvivorStoryEvent(1, "pending", "text", "A", "B")
        val duringNight = SurvivalSimulation.advanceStory(
            SurvivalState(), day = 3, isNight = true, elapsed = 26,
            storyStage = 1, activeStory = null
        )
        val whilePending = SurvivalSimulation.advanceStory(
            SurvivalState(), day = 3, isNight = false, elapsed = 26,
            storyStage = 1, activeStory = pending
        )
        assertNull(duringNight.state.activeStory)
        assertEquals(pending, whilePending.state.activeStory)
    }

    @Test
    fun storyChaptersUnlockInOrderAndStopAfterFourthChapter() {
        val second = SurvivalSimulation.advanceStory(
            SurvivalState(), day = 3, isNight = false, elapsed = 50,
            storyStage = 1, activeStory = null
        ).state.activeStory
        val third = SurvivalSimulation.advanceStory(
            SurvivalState(), day = 4, isNight = false, elapsed = 74,
            storyStage = 2, activeStory = null
        ).state.activeStory
        val fourth = SurvivalSimulation.advanceStory(
            SurvivalState(), day = 5, isNight = false, elapsed = 98,
            storyStage = 3, activeStory = null
        ).state.activeStory
        val complete = SurvivalSimulation.advanceStory(
            SurvivalState(), day = 8, isNight = false, elapsed = 122,
            storyStage = 4, activeStory = null
        ).state.activeStory
        assertEquals(2, second?.id)
        assertEquals(3, third?.id)
        assertEquals(4, fourth?.id)
        assertNull(complete)
    }

    @Test
    fun timedZombieSpawnPreservesNightAndDayKindThresholdsAndPositionBounds() {
        val night = SurvivalSimulation.spawnZombie(
            SurvivalState(),
            day = 3,
            isNight = true,
            roll = SurvivalSimulation.ZombieSpawnRoll(30, -1f, false)
        )
        assertEquals(1, night.zombies.single().kind)
        assertEquals(2.4f, night.zombies.single().hp, 0.0001f)
        assertEquals(0.04f, night.zombies.single().x, 0.0001f)
        assertEquals(0.97f, night.zombies.single().y, 0.0001f)

        val day = SurvivalSimulation.spawnZombie(
            SurvivalState(),
            day = 1,
            isNight = false,
            roll = SurvivalSimulation.ZombieSpawnRoll(30, 0.5f, true)
        )
        assertEquals(0, day.zombies.single().kind)
        assertEquals(3f, day.zombies.single().hp, 0.0001f)
        assertEquals(0.03f, day.zombies.single().y, 0.0001f)
    }

    @Test
    fun nightHordeSpawnsExpectedEnemiesAndPreservesOriginalKindsAndHealth() {
        val initial = listOf(
            SurvivalSimulation.ZombieSpawnRoll(2, 0.2f, true),
            SurvivalSimulation.ZombieSpawnRoll(8, 0.4f, false)
        )
        val horde = listOf(
            SurvivalSimulation.ZombieSpawnRoll(3, 0.6f, true),
            SurvivalSimulation.ZombieSpawnRoll(50, 0.8f, false)
        )
        val result = SurvivalSimulation.resolveNightEvent(
            state = SurvivalState(zombies = listOf(SurvivorZombie(0.1f, 0.1f))),
            day = 6,
            playerAlive = true,
            eventRoll = 0,
            initialZombieRolls = initial,
            hordeZombieRolls = horde,
            supplyDropRoll = null
        )
        assertEquals(5, result.state.zombies.size)
        assertEquals(3, result.state.zombies[1].kind)
        assertEquals(14f, result.state.zombies[1].hp, 0.0001f)
        assertEquals(2, result.state.zombies[2].kind)
        assertEquals(8f, result.state.zombies[2].hp, 0.0001f)
        assertEquals("🚨 尸潮来袭！大量丧尸正在逼近！", result.message)
        assertEquals(false, result.state.foggy)
    }

    @Test
    fun nightFogClearsPreviousFogAndDoesNotSpawnExtraEnemies() {
        val result = SurvivalSimulation.resolveNightEvent(
            state = SurvivalState(foggy = true),
            day = 3,
            playerAlive = true,
            eventRoll = 1,
            initialZombieRolls = listOf(SurvivalSimulation.ZombieSpawnRoll(19, 0.5f, true)),
            hordeZombieRolls = emptyList(),
            supplyDropRoll = null
        )
        assertEquals(1, result.state.zombies.size)
        assertEquals(2, result.state.zombies.single().kind)
        assertEquals(true, result.state.foggy)
        assertEquals("🌫️ 浓雾笼罩营地！视线变得模糊，注意四周！", result.message)
    }

    @Test
    fun nightSupplyDropUsesClampedCoordinatesAndOptionalMedkit() {
        val result = SurvivalSimulation.resolveNightEvent(
            state = SurvivalState(),
            day = 1,
            playerAlive = false,
            eventRoll = 2,
            initialZombieRolls = emptyList(),
            hordeZombieRolls = emptyList(),
            supplyDropRoll = SurvivalSimulation.SupplyDropRoll(-1f, 2f, true)
        )
        val crate = result.state.lootCrates.last()
        assertEquals(0.08f, crate.x, 0.0001f)
        assertEquals(0.88f, crate.y, 0.0001f)
        assertEquals(2, crate.wood)
        assertEquals(3, crate.scrap)
        assertEquals(5, crate.ammo)
        assertEquals(1, crate.medkits)
        assertEquals(0, result.state.zombies.size)
    }

    @Test
    fun workshopOrderIsStoredInSimulationStateAfterMaterialPickup() {
        val inventory = ColonyInventory(mapOf(ColonyItem.SCRAP to 4, ColonyItem.CLOTH to 1))
        val result = SurvivalSimulation.workWorkshop(
            SurvivalState(), 9, inventory, 1, true, false, true, false
        )
        assertEquals(0, result.inventory[ColonyItem.SCRAP])
        assertEquals(0, result.inventory[ColonyItem.CLOTH])
        assertEquals(ResidentWorkshopEvent.MATERIALS_COLLECTED, result.event)
        assertEquals(ColonyEquipmentRecipes.BASIC_GEAR, result.state.workshopOrders[9]?.recipe)
    }

    @Test
    fun workshopNightPausePreservesOrderAndInventory() {
        val order = ResidentWorkshopOrder(
            ColonyEquipmentRecipes.BASIC_GEAR,
            ColonyEquipmentRecipes.BASIC_GEAR.ingredients,
            0.4f
        )
        val state = SurvivalState(workshopOrders = mapOf(9 to order))
        val inventory = ColonyInventory(mapOf(ColonyItem.WOOD to 2))
        val result = SurvivalSimulation.workWorkshop(state, 9, inventory, 1, true, true, false, true)
        assertEquals(order, result.state.workshopOrders[9])
        assertEquals(inventory, result.inventory)
        assertEquals(ResidentWorkshopEvent.NONE, result.event)
    }

    @Test
    fun workshopOrderPausesForInjuredOrOffDutyResidentWithoutRefundingCargo() {
        val order = ResidentWorkshopOrder(
            ColonyEquipmentRecipes.BASIC_GEAR,
            ColonyEquipmentRecipes.BASIC_GEAR.ingredients,
            0.4f
        )
        val state = SurvivalState(workshopOrders = mapOf(9 to order))
        val inventory = ColonyInventory(mapOf(ColonyItem.WOOD to 2))

        val injured = SurvivalSimulation.workWorkshop(
            state, 9, inventory, 1, true, false, false, true, canWork = false
        )
        val offDuty = SurvivalSimulation.workWorkshop(
            state, 9, inventory, 1, true, false, false, true, canWork = false
        )

        assertEquals(order, injured.order)
        assertEquals(order, injured.state.workshopOrders[9])
        assertEquals(inventory, injured.inventory)
        assertEquals(ResidentWorkshopEvent.NONE, injured.event)
        assertEquals(order, offDuty.order)
        assertEquals(inventory, offDuty.inventory)
        assertEquals(0.4f, offDuty.order?.progress ?: -1f, 0.0001f)
    }

    @Test
    fun workshopCompletionStoresEquipmentAndRemovesOrder() {
        val order = ResidentWorkshopOrder(
            ColonyEquipmentRecipes.BASIC_GEAR,
            ColonyEquipmentRecipes.BASIC_GEAR.ingredients,
            0.98f
        )
        val state = SurvivalState(workshopOrders = mapOf(9 to order))
        val result = SurvivalSimulation.workWorkshop(state, 9, ColonyInventory(), 1, true, false, false, true)
        assertTrue(result.state.workshopOrders.isEmpty())
        assertEquals(1, result.inventory[ColonyItem.BASIC_EQUIPMENT])
        assertEquals(ResidentWorkshopEvent.CRAFTED, result.event)
        assertEquals(order, result.previousOrder)
    }

    @Test
    fun workshopReassignmentRefundsCargoAndRemovesOrder() {
        val order = ResidentWorkshopOrder(
            ColonyEquipmentRecipes.BASIC_GEAR,
            ColonyEquipmentRecipes.BASIC_GEAR.ingredients,
            0.6f
        )
        val state = SurvivalState(workshopOrders = mapOf(9 to order))
        val result = SurvivalSimulation.workWorkshop(state, 9, ColonyInventory(), 1, false, false, false, false)
        assertTrue(result.state.workshopOrders.isEmpty())
        assertEquals(4, result.inventory[ColonyItem.SCRAP])
        assertEquals(1, result.inventory[ColonyItem.CLOTH])
        assertEquals(ResidentWorkshopEvent.MATERIALS_RETURNED, result.event)
    }

    @Test
    fun zombieCombatKeepsOriginalWallAndTurretDamageRules() {
        val state = SurvivalState(
            zombies = listOf(SurvivorZombie(0.2f, 0.5f, hp = 3f, kind = 1)),
            walls = listOf(SurvivorWall(0.2f, 0.5f, kind = 0, hp = 8)),
            turretPositions = listOf(0.2f to 0.5f)
        )
        val result = SurvivalSimulation.advanceZombieCombat(state, elapsed = 6, playerHp = 100)
        assertEquals(7, result.walls.single().hp)
        assertEquals(2.72f, result.zombies.single().hp, 0.0001f)
        assertEquals(100, result.baseHp)
    }

    @Test
    fun zombieCombatDoesNotMutateInputEntities() {
        val originalZombie = SurvivorZombie(0.2f, 0.5f, hp = 3f, kind = 1)
        val originalWall = SurvivorWall(0.2f, 0.5f, kind = 0, hp = 8)
        val state = SurvivalState(
            zombies = listOf(originalZombie),
            walls = listOf(originalWall),
            turretPositions = listOf(0.2f to 0.5f)
        )

        val result = SurvivalSimulation.advanceZombieCombat(state, elapsed = 6, playerHp = 100)

        assertEquals(originalZombie, state.zombies.single())
        assertEquals(originalWall, state.walls.single())
        assertEquals(2.72f, result.state.zombies.single().hp, 0.0001f)
        assertEquals(7, result.state.walls.single().hp)
        assertTrue(state.zombies !== result.state.zombies)
        assertTrue(state.walls !== result.state.walls)
    }

    @Test
    fun residentGuardDoesNotMutateInputZombie() {
        val originalZombie = SurvivorZombie(0.5f, 0.5f, hp = 3f)
        val state = SurvivalState(
            zombies = listOf(originalZombie),
            residents = listOf(SurvivorResident(1, "守卫", 2, hp = 100, onDuty = true))
        )

        val result = SurvivalSimulation.advanceResidentSupport(
            state, elapsed = 2, isNight = false, playerHp = 100,
            nightInjury = null, loyaltyRolls = emptyList()
        )

        assertEquals(originalZombie, state.zombies.single())
        assertEquals(2.78f, result.state.zombies.single().hp, 0.0001f)
    }

    @Test
    fun zombieCombatPreservesMovementSpeedAndBaseDamageCadence() {
        val state = SurvivalState(
            zombies = listOf(
                SurvivorZombie(0.2f, 0.5f, kind = 1),
                SurvivorZombie(0.46f, 0.5f, kind = 3)
            )
        )
        val result = SurvivalSimulation.advanceZombieCombat(state, elapsed = 2, playerHp = 100)
        assertEquals(0.22f, result.zombies[0].x, 0.0001f)
        assertEquals(93, result.baseHp)
    }


    @Test
    fun zombieCleanupRemovesDefeatedEnemiesAndBrokenWallsAndCapsScrapDrop() {
        val state = SurvivalState(
            zombies = listOf(
                SurvivorZombie(0.2f, 0.2f, hp = 0f),
                SurvivorZombie(0.3f, 0.3f, hp = -1f),
                SurvivorZombie(0.4f, 0.4f, hp = 2f)
            ),
            walls = listOf(
                SurvivorWall(0.2f, 0.2f, kind = 0, hp = 0),
                SurvivorWall(0.3f, 0.3f, kind = 0, hp = 2)
            )
        )
        val result = SurvivalSimulation.cleanupDefeatedZombies(state, freeInventorySlots = 1)
        assertEquals(2, result.killed)
        assertEquals(1, result.scrapDropped)
        assertEquals(1, result.state.zombies.size)
        assertEquals(1, result.state.walls.size)
    }

    @Test
    fun zombieCleanupDoesNotDropScrapWhenInventoryIsFull() {
        val state = SurvivalState(zombies = listOf(SurvivorZombie(0.2f, 0.2f, hp = 0f)))
        val result = SurvivalSimulation.cleanupDefeatedZombies(state, freeInventorySlots = 0)
        assertEquals(1, result.killed)
        assertEquals(0, result.scrapDropped)
        assertTrue(result.state.zombies.isEmpty())
    }

    @Test
    fun residentSupportRecoversInjuredResidentsAndRaisesMoraleDuringDay() {
        val state = SurvivalState(
            isNight = false,
            campMorale = 65,
            residents = listOf(SurvivorResident(1, "林芽", 0, hp = 30, loyalty = 50, onDuty = true))
        )
        val result = SurvivalSimulation.advanceResidentSupport(state, 8, false, 100, null, listOf(3))
        assertEquals(33, result.state.residents.single().hp)
        assertEquals(50, result.state.residents.single().loyalty)
        assertEquals(64, result.state.campMorale)
    }

    @Test
    fun residentSupportAppliesNightInjuryAndPreservesMessage() {
        val state = SurvivalState(
            isNight = true,
            residents = listOf(SurvivorResident(1, "林芽", 0, hp = 50))
        )
        val result = SurvivalSimulation.advanceResidentSupport(state, 12, true, 100, 0 to 12, emptyList())
        assertEquals(38, result.state.residents.single().hp)
        assertEquals("🩸 夜袭波及了 林芽！需要安排休养。", result.message)
    }

    @Test
    fun residentRolesKeepDoctorHealingEngineerRepairAndGuardDamage() {
        val residents = listOf(
            SurvivorResident(1, "医生", 0, level = 2),
            SurvivorResident(2, "工程师", 1, level = 2),
            SurvivorResident(3, "守卫", 2, level = 2)
        )
        val state = SurvivalState(
            baseHp = 90,
            residents = residents,
            zombies = listOf(SurvivorZombie(0.55f, 0.5f, hp = 10f))
        )
        val result = SurvivalSimulation.advanceResidentSupport(state, 6, false, 90, null, emptyList())
        assertEquals(92, result.playerHp)
        assertEquals(90, result.state.baseHp)
        assertEquals(9.56f, result.state.zombies.single().hp, 0.0001f)
    }

    @Test
    fun engineerRepairsBaseOnOriginalEightTickCadence() {
        val state = SurvivalState(
            baseHp = 90,
            residents = listOf(SurvivorResident(2, "工程师", 1, level = 2))
        )
        val result = SurvivalSimulation.advanceResidentSupport(state, 8, false, 100, null, emptyList())
        assertEquals(92, result.state.baseHp)
    }

    @Test
    fun dawnSettlementConsumesMealsAndAppliesKitchenMoraleBonus() {
        val residents = listOf(
            SurvivorResident(1, "居民甲", 0),
            SurvivorResident(2, "居民乙", 1),
            SurvivorResident(3, "厨师", 2, assignment = 2)
        )
        val inventory = ColonyInventory(mapOf(ColonyItem.FOOD to 2))
        val result = SurvivalSimulation.settleDawn(inventory, residents, cafeteriaLevel = 1, campMorale = 65)
        assertEquals(0, result.inventory[ColonyItem.FOOD])
        assertEquals(70, result.campMorale)
    }

    @Test
    fun dawnSettlementPenalizesHungryResidentsAndDoesNotChangeEmptyCamp() {
        val residents = listOf(SurvivorResident(1, "居民甲", 0))
        val result = SurvivalSimulation.settleDawn(ColonyInventory(), residents, 0, 65)
        assertEquals(62, result.campMorale)
        val empty = SurvivalSimulation.settleDawn(ColonyInventory(), emptyList(), 0, 65)
        assertEquals(65, empty.campMorale)
    }

    @Test
    fun constructionDoesNotProgressAtNight() {
        val state = SurvivalState(construction = SurvivorConstruction(0.4f, 0.4f, 1, 0.25f))
        val resident = SurvivorResident(1, "林芽", 0, x = 0.4f, y = 0.4f)
        val result = SurvivalSimulation.advanceConstruction(state, true, listOf(resident))
        assertEquals(0.25f, result.state.construction?.progress ?: -1f, 0.0001f)
        assertNull(result.message)
    }

    @Test
    fun injuredOrOffDutyBuilderPausesConstruction() {
        val state = SurvivalState(construction = SurvivorConstruction(0.4f, 0.4f, 1, 0.25f))
        val injured = SurvivorResident(1, "林芽", 0, hp = 39, x = 0.4f, y = 0.4f)
        val offDuty = injured.copy(hp = 100, onDuty = false)
        assertEquals(0.25f, SurvivalSimulation.advanceConstruction(state, false, listOf(injured)).state.construction?.progress)
        assertEquals(0.25f, SurvivalSimulation.advanceConstruction(state, false, listOf(offDuty)).state.construction?.progress)
    }

    @Test
    fun reachedBuilderAdvancesByOriginalTickAmount() {
        val state = SurvivalState(construction = SurvivorConstruction(0.4f, 0.4f, 1, 0.25f))
        val resident = SurvivorResident(1, "林芽", 0, x = 0.42f, y = 0.4f)
        val result = SurvivalSimulation.advanceConstruction(state, false, listOf(resident))
        assertEquals(0.2625f, result.state.construction?.progress ?: -1f, 0.0001f)
        assertTrue(result.state.homes.isEmpty())
    }

    @Test
    fun completedConstructionCreatesHomeAndClearsSite() {
        val state = SurvivalState(construction = SurvivorConstruction(0.4f, 0.4f, 1, 0.995f))
        val resident = SurvivorResident(1, "林芽", 0, x = 0.4f, y = 0.4f)
        val result = SurvivalSimulation.advanceConstruction(state, false, listOf(resident))
        assertNull(result.state.construction)
        assertEquals(listOf(SurvivorHome(0.4f, 0.4f)), result.state.homes)
        assertEquals("🏡 林芽盖好了一间新小屋！居民们终于有新家啦。", result.message)
    }

    @Test
    fun farmPlotExpansionKeepsExistingPlotsAndAddsStableIds() {
        val state = SurvivalSimulation.ensureFarmPlots(SurvivalState(), 2)
        val expanded = SurvivalSimulation.ensureFarmPlots(state, 4)
        assertEquals(listOf("field-1", "field-2", "field-3", "field-4"), expanded.farmPlots.map { it.id })
        assertEquals(state.farmPlots.take(2), expanded.farmPlots.take(2))
    }

    @Test
    fun farmWorkConsumesSeedAndLocksPlotForThatDay() {
        val state = SurvivalSimulation.ensureFarmPlots(SurvivalState(), 1)
        val inventory = ColonyInventory(mapOf(ColonyItem.SEED to 1, ColonyItem.WATER to 2))
        val result = SurvivalSimulation.workFarmPlot(state, "field-1", inventory, CropType.POTATO, 3, 0.9f)
        assertEquals(CropStage.GROWING, result?.state?.farmPlots?.single()?.stage)
        assertEquals(0, result?.work?.inventory?.get(ColonyItem.SEED))
        assertEquals(3, result?.state?.farmLastWorkedDay?.get("field-1"))
        assertNull(SurvivalSimulation.workFarmPlot(result!!.state, "field-1", result.work.inventory, CropType.POTATO, 3, 0.9f))
    }

    @Test
    fun farmWorkCanBeRetriedWhenMaterialsAreMissing() {
        val state = SurvivalSimulation.ensureFarmPlots(SurvivalState(), 1)
        val inventory = ColonyInventory()
        val result = SurvivalSimulation.workFarmPlot(state, "field-1", inventory, CropType.POTATO, 1, 0.2f)
        assertNull(result)
        assertTrue(state.farmLastWorkedDay.isEmpty())
    }

    @Test
    fun matureFarmPlotHarvestsIntoInventoryAndResetsPlot() {
        val mature = FarmPlot("field-1", growthDays = CropType.POTATO.growthDays, cropType = CropType.POTATO, harvestYield = 2)
        val state = SurvivalState(farmPlots = listOf(mature))
        val result = SurvivalSimulation.workFarmPlot(state, "field-1", ColonyInventory(), CropType.POTATO, 4, 0f)
        assertEquals(CropStage.EMPTY, result?.state?.farmPlots?.single()?.stage)
        assertEquals(2, result?.work?.inventory?.get(ColonyItem.POTATO))
    }

    @Test
    fun kitchenReservesIngredientsAndLocksSelectedRecipe() {
        val state = SurvivalState()
        val inventory = ColonyInventory(mapOf(ColonyItem.SOYBEAN to 2, ColonyItem.WATER to 1))
        val result = SurvivalSimulation.workKitchen(
            state, 7, inventory, com.example.game.ColonyRecipes.SOY_MILK,
            kitchenLevel = 1, enabled = true, canWork = true, isNight = false,
            atStockpile = true, atKitchen = false
        )
        assertEquals(0, result.inventory[ColonyItem.SOYBEAN])
        assertEquals(0, result.inventory[ColonyItem.WATER])
        assertEquals(com.example.game.ColonyRecipes.SOY_MILK, result.state.kitchenOrders[7]?.recipe)
        assertEquals(SurvivalSimulation.KitchenEvent.MATERIALS_COLLECTED, result.event)
    }

    @Test
    fun kitchenProgressKeepsOriginalEightPercentPerTick() {
        val order = ResidentKitchenOrder(com.example.game.ColonyRecipes.SOY_MILK, com.example.game.ColonyRecipes.SOY_MILK.ingredients)
        val state = SurvivalState(kitchenOrders = mapOf(7 to order))
        val result = SurvivalSimulation.workKitchen(
            state, 7, ColonyInventory(), com.example.game.ColonyRecipes.SIMPLE_MEAL,
            1, true, true, false, false, true
        )
        assertEquals(0.08f, result.order?.progress ?: -1f, 0.0001f)
        assertEquals(com.example.game.ColonyRecipes.SOY_MILK, result.order?.recipe)
    }

    @Test
    fun kitchenOrderPausesAtNightAndForInjuredOrOffDutyResident() {
        val order = ResidentKitchenOrder(com.example.game.ColonyRecipes.SOY_MILK, com.example.game.ColonyRecipes.SOY_MILK.ingredients, 0.4f)
        val state = SurvivalState(kitchenOrders = mapOf(7 to order))
        val atNight = SurvivalSimulation.workKitchen(state, 7, ColonyInventory(), order.recipe, 1, true, true, true, false, true)
        val injured = SurvivalSimulation.workKitchen(state, 7, ColonyInventory(), order.recipe, 1, true, false, false, false, true)
        assertEquals(order, atNight.order)
        assertEquals(order, injured.order)
        assertEquals(0.4f, atNight.order?.progress ?: -1f, 0.0001f)
        assertEquals(0.4f, injured.order?.progress ?: -1f, 0.0001f)
    }

    @Test
    fun kitchenCompletionReturnsTheLockedRecipeIdForOriginalMessage() {
        val recipe = ColonyRecipes.SOY_MILK
        val order = ResidentKitchenOrder(recipe, recipe.ingredients, 0.96f)
        val state = SurvivalState(kitchenOrders = mapOf(7 to order))
        val result = SurvivalSimulation.workKitchen(
            state, 7, ColonyInventory(), ColonyRecipes.SIMPLE_MEAL,
            1, true, true, false, false, true
        )
        assertEquals(recipe.id, result.completedRecipeId)
    }

    @Test
    fun kitchenCompletionProducesLockedRecipeAndClearsOrder() {
        val recipe = com.example.game.ColonyRecipes.SOY_MILK
        val order = ResidentKitchenOrder(recipe, recipe.ingredients, 0.96f)
        val state = SurvivalState(kitchenOrders = mapOf(7 to order))
        val result = SurvivalSimulation.workKitchen(state, 7, ColonyInventory(), com.example.game.ColonyRecipes.SIMPLE_MEAL, 1, true, true, false, false, true)
        assertNull(result.order)
        assertTrue(result.state.kitchenOrders.isEmpty())
        assertEquals(3, result.inventory[ColonyItem.FOOD])
        assertEquals(SurvivalSimulation.KitchenEvent.COOKED, result.event)
    }

    @Test
    fun kitchenReassignmentRefundsReservedIngredients() {
        val recipe = com.example.game.ColonyRecipes.SOY_MILK
        val order = ResidentKitchenOrder(recipe, recipe.ingredients, 0.3f)
        val state = SurvivalState(kitchenOrders = mapOf(7 to order))
        val result = SurvivalSimulation.workKitchen(state, 7, ColonyInventory(), recipe, 1, false, true, false, false, false)
        assertEquals(2, result.inventory[ColonyItem.SOYBEAN])
        assertEquals(1, result.inventory[ColonyItem.WATER])
        assertTrue(result.state.kitchenOrders.isEmpty())
        assertEquals(SurvivalSimulation.KitchenEvent.MATERIALS_RETURNED, result.event)
    }

    @Test
    fun closedKitchenRefundsReservedIngredients() {
        val recipe = com.example.game.ColonyRecipes.SOY_MILK
        val order = ResidentKitchenOrder(recipe, recipe.ingredients)
        val state = SurvivalState(kitchenOrders = mapOf(7 to order))
        val result = SurvivalSimulation.workKitchen(state, 7, ColonyInventory(), recipe, 0, false, true, false, false, false)
        assertEquals(recipe.ingredients[ColonyItem.SOYBEAN], result.inventory[ColonyItem.SOYBEAN])
        assertTrue(result.state.kitchenOrders.isEmpty())
    }

    @Test
    fun kitchenCannotReserveWhenIngredientsAreMissing() {
        val result = SurvivalSimulation.workKitchen(
            SurvivalState(), 7, ColonyInventory(), com.example.game.ColonyRecipes.SOY_MILK,
            1, true, true, false, true, false
        )
        assertNull(result.order)
        assertTrue(result.state.kitchenOrders.isEmpty())
        assertEquals(SurvivalSimulation.KitchenEvent.NONE, result.event)
    }


    @Test
    fun workshopProgressUsesTheLockedRecipesWorkRequirement() {
        val recipe = ColonyEquipmentRecipes.REINFORCED_GEAR
        val order = ResidentWorkshopOrder(recipe, recipe.ingredients, 0.2f)
        val state = SurvivalState(workshopOrders = mapOf(12 to order))
        val result = SurvivalSimulation.workWorkshop(
            state, 12, ColonyInventory(), 2, true, false, false, true
        )
        assertEquals(0.2f + 0.08f / recipe.workRequired, result.order?.progress ?: -1f, 0.0001f)
        assertEquals(order, result.previousOrder)
        assertEquals(ResidentWorkshopEvent.NONE, result.event)
    }

    @Test
    fun workshopDoesNotReserveRecipesAboveWorkshopLevel() {
        val inventory = ColonyInventory(mapOf(ColonyItem.SCRAP to 4, ColonyItem.CLOTH to 1))
        val result = SurvivalSimulation.workWorkshop(
            SurvivalState(), 13, inventory, 0, true, false, true, false
        )
        assertEquals(inventory, result.inventory)
        assertNull(result.order)
        assertEquals(ResidentWorkshopEvent.NONE, result.event)
    }

    @Test
    fun workshopRefundsInvalidReservedCargoWhenCraftingFails() {
        val recipe = ColonyEquipmentRecipes.BASIC_GEAR
        val order = ResidentWorkshopOrder(recipe, mapOf(ColonyItem.SCRAP to 1), 0.99f)
        val state = SurvivalState(workshopOrders = mapOf(14 to order))
        val inventory = ColonyInventory(mapOf(ColonyItem.WOOD to 2))
        val result = SurvivalSimulation.workWorkshop(
            state, 14, inventory, 1, true, false, false, true
        )
        assertNull(result.order)
        assertTrue(result.state.workshopOrders.isEmpty())
        assertEquals(1, result.inventory[ColonyItem.SCRAP])
        assertEquals(2, result.inventory[ColonyItem.WOOD])
        assertEquals(ResidentWorkshopEvent.MATERIALS_RETURNED, result.event)
    }

}
