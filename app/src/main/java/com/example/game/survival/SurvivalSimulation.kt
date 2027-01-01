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



    internal data class ZombieSpawnRoll(
        val kindRoll: Int,
        val xRoll: Float,
        val edgeIsTop: Boolean
    )

    internal data class SupplyDropRoll(
        val xRoll: Float,
        val yRoll: Float,
        val hasMedkit: Boolean
    )

    /** Starts the next automatic resident home when the original dawn conditions are met. */
    internal fun tryStartAutomaticConstruction(
        state: SurvivalState,
        inventory: ColonyInventory,
        residents: List<SurvivorResident>
    ): TickResult {
        if (state.construction != null || state.homes.size >= 6) return TickResult(state.copy(inventory = inventory))
        val builder = residents.firstOrNull { it.onDuty && it.hp > 0 }
            ?: return TickResult(state.copy(inventory = inventory))
        val updatedInventory = inventory.consume(mapOf(ColonyItem.WOOD to 8))
            ?: return TickResult(state.copy(inventory = inventory))
        val spots = listOf(
            0.12f to 0.42f, 0.88f to 0.42f, 0.12f to 0.60f,
            0.88f to 0.60f, 0.30f to 0.12f, 0.70f to 0.12f
        )
        val (x, y) = spots[state.homes.size]
        return TickResult(
            state.copy(
                inventory = updatedInventory,
                construction = SurvivorConstruction(x, y, builder.id)
            ),
            "🏗️ ${builder.name}开始规划新小屋！已预留 8 木材，施工中……"
        )
    }

    /** Applies a selected story outcome without UI or Compose dependencies. */
    internal fun resolveStoryChoice(
        state: SurvivalState,
        event: SurvivorStoryEvent,
        choice: Int,
        residentCapacity: Int
    ): TickResult {
        val residents = state.residents.toMutableList()
        var inventory = state.inventory
        var morale = state.campMorale
        var trust = state.trustScore
        var rescued = state.rescuedStranger
        var nextId = state.nextResidentId
        val message = if (choice == 0) {
            when (event.id) {
                1 -> {
                    trust += 1
                    morale = (morale + 5).coerceAtMost(100)
                    if (!rescued && residents.size < residentCapacity) {
                        residents.add(
                            SurvivorResident(
                                nextId, "季遥", 0, hp = 82, loyalty = 75,
                                origin = "地球·现代"
                            )
                        )
                        nextId += 1
                        rescued = true
                    }
                    "🩺 检查确认季遥没有受伤。季遥加入聚落，来客档案新增一页！"
                }
                2 -> {
                    for (i in residents.indices) {
                        residents[i] = residents[i].copy(
                            loyalty = (residents[i].loyalty + 8).coerceAtMost(100)
                        )
                    }
                    morale = (morale + 8).coerceAtMost(100)
                    "🥫 大家勇敢试吃跨世界营养餐！味道难以描述，但聚落气氛热闹了不少。"
                }
                3 -> {
                    val engineerIndex = residents.indexOfFirst { it.role == 1 }
                    if (engineerIndex >= 0) {
                        inventory = inventory.add(mapOf(ColonyItem.SCRAP to 4))
                        trust += 2
                        residents[engineerIndex] = residents[engineerIndex].copy(
                            bond = (residents[engineerIndex].bond + 2).coerceAtMost(100)
                        )
                        "🛠️ 工程师成功接回飞船驾驶员，还带回4废铁！"
                    } else {
                        inventory = inventory.add(mapOf(ColonyItem.SCRAP to 1))
                        "🧰 没有工程师同行，大家靠蛮力拖回几块还能用的零件。"
                    }
                }
                4 -> {
                    inventory = inventory.add(mapOf(ColonyItem.WOOD to 3))
                    trust += 2
                    morale = (morale + 5).coerceAtMost(100)
                    "📌 来客档案墙建成！大家贴上故乡的照片和留言，聚落气氛更热闹了。"
                }
                else -> state.message
            }
        } else {
            when (event.id) {
                1 -> {
                    inventory = inventory.add(mapOf(ColonyItem.WOOD to 2))
                    morale = (morale + 2).coerceAtMost(100)
                    "🥫 你先提供食物。陌生人留下了名字，却暂时没有加入。"
                }
                2 -> {
                    trust += 1
                    for (i in residents.indices) {
                        residents[i] = residents[i].copy(
                            loyalty = (residents[i].loyalty - 2).coerceAtLeast(0)
                        )
                    }
                    "🔍 私下调查找到脚印，但居民察觉到彼此不被信任。"
                }
                3 -> {
                    inventory = inventory.add(mapOf(ColonyItem.SCRAP to 2))
                    morale = (morale - 3).coerceAtLeast(0)
                    "🛡️ 你选择守住营地，暂时没有人员损失。"
                }
                4 -> {
                    // The original choice applies -1 and then +1 trust, for a net zero change.
                    inventory = inventory.add(mapOf(ColonyItem.SCRAP to 2, ColonyItem.WOOD to 2))
                    "🛏️ 先扩建临时宿舍，腾出位置迎接下一位迷路的朋友！"
                }
                else -> state.message
            }
        }
        return TickResult(
            state.copy(
                inventory = inventory,
                residents = residents,
                nextResidentId = nextId,
                rescuedStranger = rescued,
                trustScore = trust,
                campMorale = morale,
                storyStage = event.id,
                activeStory = null,
                message = message
            ),
            message
        )
    }

    /** Unlocks at most one story chapter at the original dawn tick. */
    internal fun advanceStory(
        state: SurvivalState,
        day: Int,
        isNight: Boolean,
        elapsed: Int,
        storyStage: Int,
        activeStory: SurvivorStoryEvent?
    ): TickResult {
        if (activeStory != null || isNight || elapsed % 24 != 2) {
            return TickResult(state.copy(storyStage = storyStage, activeStory = activeStory))
        }
        val event = when {
            day >= 2 && storyStage == 0 -> SurvivorStoryEvent(
                1, "今天又有新人掉下来了",
                "清晨，屋顶传来一声巨响。一个抱着旧相机的年轻人连人带行李掉进了晾衣区。他自称季遥，来自地球，上一秒还在便利店挑饭团。周砚抬头看了看破洞：‘看来得把屋顶也列进维修计划。’",
                "先检查伤势，邀请加入", "给他水和食物，慢慢聊"
            )
            day >= 3 && storyStage == 1 -> SurvivorStoryEvent(
                2, "仓库里的异世界零食",
                "仓库少了一箱补给。追查后发现，是新来的星际工程师把罐头、魔法莓果和矮人麦酒混在一起，试图制作‘跨世界营养餐’。厨房现在闻起来像一场小型传送事故。",
                "让大家一起试吃", "没收实验材料，先整理仓库"
            )
            day >= 4 && storyStage == 2 -> SurvivorStoryEvent(
                3, "来自天上的快递",
                "一只冒着烟的迷你飞船迫降在北边桥下。驾驶员在公共频道里大喊：‘请问这里有人会修星际导航吗？我好像把回家的路撞没了！’陈默已经拿起工具箱，周砚则兴奋得两眼发光。",
                "派工程师去接人", "先让守卫确认安全"
            )
            day >= 5 && storyStage == 3 -> SurvivorStoryEvent(
                4, "世界来客登记处",
                "季遥整理了大家的经历：有人睡醒就到了这里，有人传送失败，有人从飞船残骸里爬出来。所有人的来历都不同，唯一相同的是他们都把这里当成了意外的终点。季遥提议建一面‘来客留言墙’，说不定能找到回家的线索。",
                "建立来客档案墙", "先扩建宿舍，接纳更多人"
            )
            else -> null
        }
        return TickResult(state.copy(activeStory = event), if (event != null) "📖 新剧情已解锁" else null)
    }

    private fun createZombie(day: Int, isNight: Boolean, roll: ZombieSpawnRoll): SurvivorZombie {
        val kind = when {
            day >= 6 && roll.kindRoll < 7 -> 3
            day >= 3 && roll.kindRoll < 20 -> 2
            isNight && roll.kindRoll < 42 -> 1
            roll.kindRoll < 22 -> 1
            else -> 0
        }
        val hp = when (kind) { 1 -> 2.4f; 2 -> 8f; 3 -> 14f; else -> 3f }
        return SurvivorZombie(
            roll.xRoll.coerceIn(0.04f, 0.96f),
            if (roll.edgeIsTop) 0.03f else 0.97f,
            hp,
            kind
        )
    }

    /** Adds one ordinary timed spawn using caller-provided randomness. */
    internal fun spawnZombie(
        state: SurvivalState,
        day: Int,
        isNight: Boolean,
        roll: ZombieSpawnRoll
    ): SurvivalState = state.copy(zombies = state.zombies + createZombie(day, isNight, roll))

    /** Resolves the original night raid and its random encounter from explicit rolls. */
    internal fun resolveNightEvent(
        state: SurvivalState,
        day: Int,
        playerAlive: Boolean,
        eventRoll: Int,
        initialZombieRolls: List<ZombieSpawnRoll>,
        hordeZombieRolls: List<ZombieSpawnRoll>,
        supplyDropRoll: SupplyDropRoll?
    ): TickResult {
        val zombies = state.zombies.toMutableList()
        val lootCrates = state.lootCrates.toMutableList()
        var foggy = false

        fun appendZombies(rolls: List<ZombieSpawnRoll>) {
            rolls.forEach { roll ->
                zombies.add(createZombie(day, true, roll))
            }
        }

        if (playerAlive) appendZombies(initialZombieRolls)
        val message = when (eventRoll.coerceIn(0, 2)) {
            0 -> {
                if (playerAlive) appendZombies(hordeZombieRolls)
                "🚨 尸潮来袭！大量丧尸正在逼近！"
            }
            1 -> {
                foggy = true
                "🌫️ 浓雾笼罩营地！视线变得模糊，注意四周！"
            }
            else -> {
                supplyDropRoll?.let { roll ->
                    lootCrates.add(
                        SurvivorLoot(
                            roll.xRoll.coerceIn(0.08f, 0.92f),
                            roll.yRoll.coerceIn(0.12f, 0.88f),
                            2, 3, 5, if (roll.hasMedkit) 1 else 0
                        )
                    )
                }
                "🚚 夜间发现补给车残骸！地图上出现了新的补给箱。"
            }
        }
        return TickResult(
            state.copy(zombies = zombies, lootCrates = lootCrates, foggy = foggy),
            message
        )
    }

    internal data class ClockTickResult(
        val state: SurvivalState,
        val phaseChanged: Boolean,
        val enteredNight: Boolean,
        val enteredDawn: Boolean
    )

    /** Advances the 500ms survival clock and resolves deterministic day/night boundaries. */
    internal fun advanceClock(state: SurvivalState): ClockTickResult {
        val elapsed = state.elapsedTicks + 1
        val phaseChanged = elapsed % 24 == 0
        val enteredNight = phaseChanged && !state.isNight
        val enteredDawn = phaseChanged && state.isNight
        val next = state.copy(
            elapsedTicks = elapsed,
            attackCooldown = (state.attackCooldown - 1).coerceAtLeast(0),
            isNight = if (phaseChanged) !state.isNight else state.isNight,
            day = state.day + if (enteredDawn) 1 else 0
        )
        return ClockTickResult(next, phaseChanged, enteredNight, enteredDawn)
    }

    /** Advances enemy movement and defensive combat without depending on Compose types. */
    internal fun advanceZombieCombat(
        state: SurvivalState,
        elapsed: Int,
        playerHp: Int
    ): SurvivalState {
        val zombies = state.zombies.toMutableList()
        val walls = state.walls.toMutableList()
        var baseHp = state.baseHp

        for (zombieIndex in zombies.indices) {
            if (playerHp <= 0 || baseHp <= 0) continue
            var zombie = zombies[zombieIndex]
            val dx = 0.5f - zombie.x
            val dy = 0.5f - zombie.y
            val distance = kotlin.math.hypot(dx, dy).coerceAtLeast(0.001f)
            val wallIndex = walls.indexOfFirst {
                kotlin.math.hypot(it.x - zombie.x, it.y - zombie.y) < 0.055f
            }
            if (wallIndex >= 0) {
                if (elapsed % 2 == 0) {
                    val wall = walls[wallIndex]
                    walls[wallIndex] = wall.copy(hp = wall.hp - if (zombie.kind >= 2) 3 else 1)
                }
            } else if (distance > 0.045f) {
                val speed = when (zombie.kind) {
                    1 -> 0.020f
                    2 -> 0.007f
                    3 -> 0.005f
                    else -> 0.012f
                }
                zombie = zombie.copy(
                    x = zombie.x + dx / distance * speed,
                    y = zombie.y + dy / distance * speed
                )
            } else if (elapsed % 2 == 0) {
                baseHp = (baseHp - when (zombie.kind) {
                    2 -> 5
                    3 -> 7
                    1 -> 3
                    else -> 2
                }).coerceAtLeast(0)
            }
            if (elapsed % 3 == 0) {
                val coveringTurrets = state.turretPositions.count { position ->
                    kotlin.math.hypot(position.first - zombie.x, position.second - zombie.y) < 0.34f
                }
                if (coveringTurrets > 0) zombie = zombie.copy(hp = zombie.hp - coveringTurrets * 0.28f)
            }
            zombies[zombieIndex] = zombie
        }
        return state.copy(baseHp = baseHp, zombies = zombies, walls = walls)
    }


    internal data class ZombieCleanupResult(
        val state: SurvivalState,
        val killed: Int,
        val scrapDropped: Int
    )

    /** Removes defeated zombies and broken walls, preserving the original capped scrap drop. */
    internal fun cleanupDefeatedZombies(
        state: SurvivalState,
        freeInventorySlots: Int
    ): ZombieCleanupResult {
        val killed = state.zombies.count { it.hp <= 0f }
        return ZombieCleanupResult(
            state = state.copy(
                zombies = state.zombies.filter { it.hp > 0f },
                walls = state.walls.filter { it.hp > 0 }
            ),
            killed = killed,
            scrapDropped = killed.coerceAtMost(freeInventorySlots.coerceAtLeast(0))
        )
    }

    internal data class DawnSettlementResult(
        val inventory: ColonyInventory,
        val campMorale: Int
    )

    /** Applies the original dawn meal consumption and morale settlement rules. */
    internal fun settleDawn(
        inventory: ColonyInventory,
        residents: List<SurvivorResident>,
        cafeteriaLevel: Int,
        campMorale: Int
    ): DawnSettlementResult {
        var nextInventory = inventory
        var morale = campMorale
        val kitchenHands = residents.count { it.assignment == 2 && it.hp > 0 && it.onDuty }
        if (inventory[ColonyItem.FOOD] > 0 && residents.isNotEmpty()) {
            val meals = residents.size.coerceAtMost(inventory[ColonyItem.FOOD])
            nextInventory = inventory.consume(mapOf(ColonyItem.FOOD to meals)) ?: inventory
            morale = (morale + meals / 2 + 1).coerceAtMost(100)
        } else if (residents.isNotEmpty()) {
            morale = (morale - 3).coerceAtLeast(0)
        }
        if (cafeteriaLevel > 0 || kitchenHands > 0) {
            morale = (morale + cafeteriaLevel * 2 + kitchenHands).coerceAtMost(100)
        }
        return DawnSettlementResult(nextInventory, morale)
    }

    internal data class ResidentSupportResult(
        val state: SurvivalState,
        val playerHp: Int,
        val message: String? = null
    )

    /** Applies resident recovery, morale, and role support using caller-provided random rolls. */
    internal fun advanceResidentSupport(
        state: SurvivalState,
        elapsed: Int,
        isNight: Boolean,
        playerHp: Int,
        nightInjury: Pair<Int, Int>?,
        loyaltyRolls: List<Int>
    ): ResidentSupportResult {
        val residents = state.residents.toMutableList()
        var currentPlayerHp = playerHp
        var baseHp = state.baseHp
        var morale = state.campMorale
        var message: String? = null

        if (nightInjury != null && residents.isNotEmpty()) {
            val (victimIndex, damage) = nightInjury
            val victim = residents[victimIndex.coerceIn(residents.indices)]
            residents[victimIndex.coerceIn(residents.indices)] = victim.copy(
                hp = (victim.hp - damage).coerceAtLeast(1)
            )
            message = "🩸 夜袭波及了 ${victim.name}！需要安排休养。"
        }

        if (!isNight && elapsed % 8 == 0) {
            var loyaltyRollIndex = 0
            residents.indices.forEach { index ->
                var resident = residents[index]
                if (resident.hp < 100) {
                    val recovery = if (resident.hp < 40 || !resident.onDuty) 3 else 1
                    resident = resident.copy(hp = (resident.hp + recovery).coerceAtMost(100))
                }
                if (resident.loyalty < 100) {
                    val roll = loyaltyRolls.getOrElse(loyaltyRollIndex) { 3 }
                    loyaltyRollIndex++
                    if (roll == 0) resident = resident.copy(loyalty = (resident.loyalty + 1).coerceAtMost(100))
                }
                residents[index] = resident
            }
            morale = (morale + if (residents.any { it.hp < 40 }) -1 else 1).coerceIn(0, 100)
        }

        val doctors = residents.filter { it.role == 0 && it.hp > 0 && it.onDuty }
        val engineers = residents.filter { it.role == 1 && it.hp > 0 && it.onDuty }
        val guards = residents.filter { it.role == 2 && it.hp > 0 && it.onDuty }
        val doctorPower = doctors.fold(0f) { total, resident -> total + (resident.level + resident.gear) * resident.hp / 100f }
        val engineerPower = engineers.fold(0f) { total, resident -> total + (resident.level + resident.gear) * resident.hp / 100f }
        val guardPower = guards.fold(0f) { total, resident -> total + (resident.level + resident.gear) * resident.hp / 100f }
        val doctorSkill = doctors.fold(0f) { total, resident -> total + resident.skill * resident.hp / 100f }
        val engineerSkill = engineers.fold(0f) { total, resident -> total + resident.skill * resident.hp / 100f }
        val guardSkill = guards.fold(0f) { total, resident -> total + resident.skill * resident.hp / 100f }

        if (currentPlayerHp > 0 && elapsed % 6 == 0 && currentPlayerHp < 100 && doctorPower > 0) {
            val healing = (doctorPower + doctorSkill).toInt().coerceAtMost(7)
            currentPlayerHp = (currentPlayerHp + healing.coerceAtLeast(1)).coerceAtMost(100)
        }
        if (baseHp > 0 && elapsed % (if (engineerSkill >= 2f) 6 else 8) == 0 && baseHp < 100 && engineerPower > 0) {
            val repair = (engineerPower + engineerSkill).toInt().coerceAtMost(7)
            baseHp = (baseHp + repair.coerceAtLeast(1)).coerceAtMost(100)
        }
        val zombies = state.zombies.toMutableList()
        if (baseHp > 0 && elapsed % 2 == 0 && guardPower > 0) {
            val guardTargetIndex = zombies.indices.minByOrNull { index ->
                kotlin.math.hypot(zombies[index].x - 0.5f, zombies[index].y - 0.5f)
            }
            val patrolRange = 0.38f + guardSkill * 0.025f
            if (guardTargetIndex != null) {
                val guardTarget = zombies[guardTargetIndex]
                if (kotlin.math.hypot(guardTarget.x - 0.5f, guardTarget.y - 0.5f) < patrolRange) {
                    zombies[guardTargetIndex] = guardTarget.copy(
                        hp = guardTarget.hp - guardPower * 0.22f - guardSkill * 0.08f
                    )
                }
            }
        }

        return ResidentSupportResult(
            state = state.copy(residents = residents, baseHp = baseHp, zombies = zombies, campMorale = morale),
            playerHp = currentPlayerHp,
            message = message
        )
    }

    fun workWorkshop(
        state: SurvivalState,
        residentId: Int,
        inventory: ColonyInventory,
        workshopLevel: Int,
        enabled: Boolean,
        night: Boolean,
        atStockpile: Boolean,
        atBench: Boolean,
        canWork: Boolean = true
    ): WorkshopTickResult {
        val previousOrder = state.workshopOrders[residentId]

        if (!enabled) {
            if (previousOrder == null) {
                return WorkshopTickResult(
                    state, inventory, null, null, ResidentWorkshopEvent.NONE
                )
            }
            return WorkshopTickResult(
                state = state.copy(workshopOrders = state.workshopOrders - residentId),
                inventory = inventory.add(previousOrder.cargo),
                order = null,
                previousOrder = previousOrder,
                event = ResidentWorkshopEvent.MATERIALS_RETURNED
            )
        }

        // Night, injury and time off pause the order without losing reserved materials or progress.
        if (night || !canWork) {
            return WorkshopTickResult(
                state, inventory, previousOrder, previousOrder, ResidentWorkshopEvent.NONE
            )
        }

        if (previousOrder == null) {
            if (!atStockpile) {
                return WorkshopTickResult(
                    state, inventory, null, null, ResidentWorkshopEvent.NONE
                )
            }
            val recipe = com.example.game.ColonyEquipmentRecipes.ALL.firstOrNull {
                it.requiredWorkshopLevel <= workshopLevel && inventory.canAfford(it.ingredients)
            } ?: return WorkshopTickResult(
                state, inventory, null, null, ResidentWorkshopEvent.NONE
            )
            val reserved = inventory.consume(recipe.ingredients)
                ?: return WorkshopTickResult(
                    state, inventory, null, null, ResidentWorkshopEvent.NONE
                )
            val nextOrder = ResidentWorkshopOrder(recipe, recipe.ingredients)
            return WorkshopTickResult(
                state = state.copy(workshopOrders = state.workshopOrders + (residentId to nextOrder)),
                inventory = reserved,
                order = nextOrder,
                previousOrder = null,
                event = ResidentWorkshopEvent.MATERIALS_COLLECTED
            )
        }

        if (!atBench) {
            return WorkshopTickResult(
                state, inventory, previousOrder, previousOrder, ResidentWorkshopEvent.NONE
            )
        }

        val progress = (previousOrder.progress +
            0.08f / previousOrder.recipe.workRequired.coerceAtLeast(1f)).coerceAtMost(1f)
        if (progress < 1f - 0.0001f) {
            val updatedOrder = previousOrder.copy(progress = progress)
            return WorkshopTickResult(
                state = state.copy(workshopOrders = state.workshopOrders + (residentId to updatedOrder)),
                inventory = inventory,
                order = updatedOrder,
                previousOrder = previousOrder,
                event = ResidentWorkshopEvent.NONE
            )
        }

        val crafted = com.example.game.EquipmentCraftSimulation.craft(
            previousOrder.recipe,
            ColonyInventory(previousOrder.cargo),
            workshopLevel
        )
        return if (crafted != null) {
            WorkshopTickResult(
                state = state.copy(workshopOrders = state.workshopOrders - residentId),
                inventory = inventory.add(mapOf(crafted.craftedItem to crafted.quantity)),
                order = null,
                previousOrder = previousOrder,
                event = ResidentWorkshopEvent.CRAFTED
            )
        } else {
            WorkshopTickResult(
                state = state.copy(workshopOrders = state.workshopOrders - residentId),
                inventory = inventory.add(previousOrder.cargo),
                order = null,
                previousOrder = previousOrder,
                event = ResidentWorkshopEvent.MATERIALS_RETURNED
            )
        }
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
