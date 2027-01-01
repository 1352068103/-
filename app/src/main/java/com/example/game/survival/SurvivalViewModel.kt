package com.example.game.survival

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import com.example.game.ColonyInventory
import com.example.game.CropType
import com.example.game.ColonyRecipe
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Owns the survival simulation snapshot exposed to Compose.
 * The screen is currently migrating one simulation slice at a time.
 */
internal class SurvivalViewModel(
    private val savedStateHandle: SavedStateHandle = SavedStateHandle()
) : ViewModel() {
    private fun restoredGlobalPosition(): WorldGeoPoint? {
        val latitude = savedStateHandle.get<Double>(GLOBAL_LATITUDE_KEY) ?: return null
        val longitude = savedStateHandle.get<Double>(GLOBAL_LONGITUDE_KEY) ?: return null
        return runCatching { WorldGeoPoint(latitude, longitude) }.getOrNull()
    }

    private fun restoredTravelTarget(): WorldGeoPoint? {
        val latitude = savedStateHandle.get<Double>(GLOBAL_TARGET_LATITUDE_KEY) ?: return null
        val longitude = savedStateHandle.get<Double>(GLOBAL_TARGET_LONGITUDE_KEY) ?: return null
        return runCatching { WorldGeoPoint(latitude, longitude) }.getOrNull()
    }

    private val _state = MutableStateFlow(
        SurvivalState(
            globalPlayerPosition = restoredGlobalPosition(),
            globalTravelTarget = restoredTravelTarget(),
            exploredWorldChunks = GlobalExploration.decode(
                savedStateHandle.get<String>(GLOBAL_EXPLORED_CHUNKS_KEY).orEmpty()
            )
        )
    )
    val state: StateFlow<SurvivalState> = _state.asStateFlow()

    private fun snapshotInventory(inventory: ColonyInventory): ColonyInventory =
        inventory.copy(amounts = inventory.amounts.toMap())

    private fun snapshotRecipe(recipe: ColonyRecipe): ColonyRecipe = recipe.copy(
        ingredients = recipe.ingredients.toMap(),
        products = recipe.products.toMap()
    )

    fun setGlobalPlayerPosition(point: WorldGeoPoint) {
        savedStateHandle[GLOBAL_LATITUDE_KEY] = point.latitude
        savedStateHandle[GLOBAL_LONGITUDE_KEY] = point.longitude
        val explored = GlobalExploration.reveal(_state.value.exploredWorldChunks, point)
        savedStateHandle[GLOBAL_EXPLORED_CHUNKS_KEY] = GlobalExploration.encode(explored)
        _state.value = _state.value.copy(globalPlayerPosition = point, exploredWorldChunks = explored)
    }

    fun setGlobalTravelTarget(point: WorldGeoPoint) {
        savedStateHandle[GLOBAL_TARGET_LATITUDE_KEY] = point.latitude
        savedStateHandle[GLOBAL_TARGET_LONGITUDE_KEY] = point.longitude
        _state.value = _state.value.copy(globalTravelTarget = point)
    }

    /** Advances global travel by real-world metres; reaching the target clears navigation. */
    fun advanceGlobalTravel(distanceMeters: Double): Boolean {
        require(distanceMeters >= 0.0) { "Travel distance cannot be negative" }
        val current = _state.value
        val start = current.globalPlayerPosition ?: return false
        val target = current.globalTravelTarget ?: return false
        val next = GlobalWorldGeometry.moveToward(start, target, distanceMeters)
        val arrived = next == target
        if (arrived) {
            savedStateHandle.remove<Double>(GLOBAL_TARGET_LATITUDE_KEY)
            savedStateHandle.remove<Double>(GLOBAL_TARGET_LONGITUDE_KEY)
        }
        val explored = GlobalExploration.reveal(current.exploredWorldChunks, next)
        savedStateHandle[GLOBAL_EXPLORED_CHUNKS_KEY] = GlobalExploration.encode(explored)
        _state.value = current.copy(
            globalPlayerPosition = next,
            exploredWorldChunks = explored,
            globalTravelTarget = if (arrived) null else target
        )
        return true
    }

    fun setPlayerPosition(x: Float, y: Float) {
        val current = _state.value
        val nextX = x.coerceIn(0.05f, 0.95f)
        val nextY = y.coerceIn(0.08f, 0.92f)
        _state.value = current.copy(
            playerX = nextX,
            playerY = nextY,
            exploredTiles = SurvivalWorldTerrain.revealTiles(current.exploredTiles, nextX, nextY)
        )
    }

    fun movePlayer(dx: Float, dy: Float) {
        val current = _state.value
        val nextX = (current.playerX + dx).coerceIn(0.05f, 0.95f)
        val nextY = (current.playerY + dy).coerceIn(0.08f, 0.92f)
        // Block water and dense trees; allow axis sliding so diagonal movement does not snag.
        when {
            SurvivalWorldTerrain.isWalkable(nextX, nextY, current.clearedTrees) -> setPlayerPosition(nextX, nextY)
            SurvivalWorldTerrain.isWalkable(nextX, current.playerY, current.clearedTrees) -> setPlayerPosition(nextX, current.playerY)
            SurvivalWorldTerrain.isWalkable(current.playerX, nextY, current.clearedTrees) -> setPlayerPosition(current.playerX, nextY)
        }
    }

    fun selectBuilding(buildingId: String?) {
        _state.value = _state.value.copy(selectedBuildingId = buildingId)
    }

    fun toggleSelectedDoor(): Boolean {
        val current = _state.value
        val id = current.selectedBuildingId ?: return false
        val building = DaxinganlingCityMap.buildings.firstOrNull { it.id == id } ?: return false
        val next = DoorSimulation.toggle(current.doorStates[id] ?: DoorRuntimeState())
        if (next == null) {
            _state.value = current.copy(message = "🚪 \${building.name}的门已经损坏，无法再开关。")
            return false
        }
        _state.value = current.copy(
            doorStates = current.doorStates + (id to next),
            message = if (next.isOpen) "🚪 \${building.name}的门已打开。" else "🚪 \${building.name}的门已关闭。"
        )
        return true
    }

    fun reinforceSelectedDoor(): Boolean {
        val current = _state.value
        val id = current.selectedBuildingId ?: return false
        val building = DaxinganlingCityMap.buildings.firstOrNull { it.id == id } ?: return false
        val old = current.doorStates[id] ?: DoorRuntimeState()
        val next = DoorSimulation.reinforce(old)
        if (next == null) {
            _state.value = current.copy(message = "这扇门已经损坏或完成加固。")
            return false
        }
        val updatedInventory = current.inventory.consume(
            mapOf(com.example.game.ColonyItem.WOOD to 3, com.example.game.ColonyItem.SCRAP to 2)
        )
        if (updatedInventory == null) {
            _state.value = current.copy(message = "门体加固需要 3 木材和 2 废铁。")
            return false
        }
        _state.value = current.copy(
            inventory = snapshotInventory(updatedInventory),
            doorStates = current.doorStates + (id to next),
            message = "🔨 \${building.name}的门已加固！冲撞损伤大幅降低。"
        )
        return true
    }

    /** Called by infected AI when it reaches a building entrance. */
    fun damageDoor(buildingId: String, zombieKind: Int = 0): Boolean {
        val current = _state.value
        val building = DaxinganlingCityMap.buildings.firstOrNull { it.id == buildingId } ?: return false
        val old = current.doorStates[buildingId] ?: DoorRuntimeState()
        if (old.isBroken) return false
        val next = DoorSimulation.impact(building.doorProfile, old, zombieKind)
        _state.value = current.copy(
            doorStates = current.doorStates + (buildingId to next),
            message = if (next.isBroken) "💥 \${building.name}的门被感染者撞坏了！" else "⚠️ \${building.name}的门正在遭受冲撞（\${next.damage}%）。"
        )
        return true
    }

    /** Damage the nearest harvestable node at the tapped map coordinate. */
    fun harvestResourceAt(x: Float, y: Float): Boolean {
        val current = _state.value
        val node = current.resourceNodes.minByOrNull { kotlin.math.hypot((it.x - x).toDouble(), (it.y - y).toDouble()) }
            ?: return false
        if (kotlin.math.hypot((node.x - x).toDouble(), (node.y - y).toDouble()) > 0.075) return false
        val remainingHp = node.hp - 1
        if (remainingHp > 0) {
            _state.value = current.copy(
                resourceNodes = current.resourceNodes.map { if (it.id == node.id) it.copy(hp = remainingHp) else it },
                message = if (node.kind == SurvivalResourceKind.TREE) "砍伐中……还需要 ${remainingHp} 次！" else "敲击岩石……还需要 ${remainingHp} 次！"
            )
            return true
        }
        val drops = if (node.kind == SurvivalResourceKind.TREE) {
            mapOf(com.example.game.ColonyItem.WOOD to 4)
        } else {
            mapOf(com.example.game.ColonyItem.STONE to 3)
        }
        val cleared = if (node.kind == SurvivalResourceKind.TREE) current.clearedTrees + (node.x to node.y) else current.clearedTrees
        _state.value = current.copy(
            inventory = snapshotInventory(current.inventory.add(drops)),
            resourceNodes = current.resourceNodes.filterNot { it.id == node.id },
            clearedTrees = cleared,
            message = if (node.kind == SurvivalResourceKind.TREE) "🌲 树木砍倒了！获得木材 ×4" else "⛏️ 岩石采集完成！获得石头 ×3"
        )
        return true
    }

    fun setFoggy(value: Boolean) {
        _state.value = _state.value.copy(foggy = value)
    }

    fun setZombies(zombies: List<SurvivorZombie>) {
        _state.value = _state.value.copy(zombies = zombies.toList())
    }

    fun updateZombies(transform: (List<SurvivorZombie>) -> List<SurvivorZombie>) {
        _state.value = _state.value.copy(zombies = transform(_state.value.zombies).toList())
    }

    fun updateWalls(transform: (List<SurvivorWall>) -> List<SurvivorWall>) {
        _state.value = _state.value.copy(walls = transform(_state.value.walls).toList())
    }

    fun addWall(wall: SurvivorWall) {
        _state.value = _state.value.copy(walls = _state.value.walls + wall)
    }

    fun addTurret(x: Float, y: Float) {
        val positions = _state.value.turretPositions + (x to y)
        _state.value = _state.value.copy(turretPositions = positions, turretCount = positions.size)
    }

    fun removeLoot(crate: SurvivorLoot) {
        _state.value = _state.value.copy(lootCrates = _state.value.lootCrates - crate)
    }

    fun resetWorldEntities() {
        _state.value = _state.value.copy(
            zombies = emptyList(),
            walls = emptyList(),
            turretPositions = emptyList(),
            turretCount = 0,
            lootCrates = SurvivalState().lootCrates,
            foggy = false
        )
    }

    fun setPlayerHp(value: Int) {
        _state.value = _state.value.copy(playerHp = value.coerceIn(0, 100))
    }

    fun setBaseHp(value: Int) {
        _state.value = _state.value.copy(baseHp = value.coerceIn(0, 100))
    }

    fun resetRun(inventory: ColonyInventory) {
        savedStateHandle.remove<Double>(GLOBAL_LATITUDE_KEY)
        savedStateHandle.remove<Double>(GLOBAL_LONGITUDE_KEY)
        savedStateHandle.remove<Double>(GLOBAL_TARGET_LATITUDE_KEY)
        savedStateHandle.remove<Double>(GLOBAL_TARGET_LONGITUDE_KEY)
        savedStateHandle.remove<String>(GLOBAL_EXPLORED_CHUNKS_KEY)
        _state.value = SurvivalState(
            inventory = snapshotInventory(inventory),
            message = "新家园计划重新启动！欢迎所有世界的迷路居民！"
        )
    }

    fun resetHealth() {
        _state.value = _state.value.copy(playerHp = 100, baseHp = 100)
    }

    fun setInventory(inventory: ColonyInventory) {
        _state.value = _state.value.copy(inventory = snapshotInventory(inventory))
    }

    fun updateInventory(transform: (ColonyInventory) -> ColonyInventory) {
        _state.value = _state.value.copy(inventory = snapshotInventory(transform(_state.value.inventory)))
    }

    fun addResources(items: Map<com.example.game.ColonyItem, Int>) {
        if (items.isNotEmpty()) updateInventory { it.add(items) }
    }

    fun spendResource(item: com.example.game.ColonyItem, amount: Int): Boolean {
        if (amount <= 0) return true
        val updated = _state.value.inventory.consume(mapOf(item to amount)) ?: return false
        setInventory(updated)
        return true
    }

    fun updateResidents(transform: (List<SurvivorResident>) -> List<SurvivorResident>) {
        val current = _state.value
        val transformedResidents = transform(current.residents).toList()
        val companion = current.residents.firstOrNull { it.isGptCompanion }
        val updatedResidents = if (companion != null && transformedResidents.none { it.id == companion.id }) transformedResidents + companion else transformedResidents
        val remainingIds = updatedResidents.map { it.id }.toSet()
        val removedIds = current.residents.map { it.id }.toSet() - remainingIds

        if (removedIds.isEmpty()) {
            _state.value = current.copy(residents = updatedResidents)
            return
        }

        // Return all still-reserved cargo before deleting orders owned by departing residents.
        val refunds = mutableMapOf<com.example.game.ColonyItem, Int>()
        removedIds.forEach { residentId ->
            current.kitchenOrders[residentId]?.cargo?.forEach { (item, amount) ->
                refunds[item] = (refunds[item] ?: 0) + amount
            }
            current.workshopOrders[residentId]?.cargo?.forEach { (item, amount) ->
                refunds[item] = (refunds[item] ?: 0) + amount
            }
        }

        _state.value = current.copy(
            residents = updatedResidents,
            inventory = if (refunds.isEmpty()) current.inventory else current.inventory.add(refunds),
            kitchenOrders = current.kitchenOrders.filterKeys { it !in removedIds },
            workshopOrders = current.workshopOrders.filterKeys { it !in removedIds },
            selectedResidentId = if (current.selectedResidentId in removedIds) {
                updatedResidents.firstOrNull()?.id ?: -1
            } else {
                current.selectedResidentId
            },
            construction = current.construction?.takeUnless { it.builderId in removedIds }
        )
    }

    fun removeResident(id: Int): Boolean {
        if (_state.value.residents.none { it.id == id } || _state.value.residents.any { it.id == id && it.isGptCompanion }) return false
        updateResidents { residents -> residents.filterNot { it.id == id } }
        return true
    }

    fun addResident(resident: SurvivorResident) {
        val current = _state.value
        if (current.residents.any { it.id == resident.id } || (resident.isGptCompanion && current.residents.any { it.isGptCompanion })) return
        _state.value = current.copy(
            residents = current.residents + resident,
            nextResidentId = maxOf(current.nextResidentId, resident.id + 1)
        )
    }

    fun updateResident(id: Int, transform: (SurvivorResident) -> SurvivorResident) {
        updateResidents { residents ->
            residents.map { resident -> if (resident.id == id) transform(resident) else resident }
        }
    }

    fun resetResidents() {
        val current = _state.value
        val defaults = SurvivalState()
        val refunds = mutableMapOf<com.example.game.ColonyItem, Int>()
        current.kitchenOrders.values.forEach { order ->
            order.cargo.forEach { (item, amount) ->
                refunds[item] = (refunds[item] ?: 0) + amount
            }
        }
        current.workshopOrders.values.forEach { order ->
            order.cargo.forEach { (item, amount) ->
                refunds[item] = (refunds[item] ?: 0) + amount
            }
        }

        _state.value = current.copy(
            residents = defaults.residents,
            nextResidentId = defaults.nextResidentId,
            selectedResidentId = defaults.selectedResidentId,
            rescuedStranger = defaults.rescuedStranger,
            storyStage = defaults.storyStage,
            activeStory = defaults.activeStory,
            trustScore = defaults.trustScore,
            campMorale = defaults.campMorale,
            inventory = if (refunds.isEmpty()) current.inventory else current.inventory.add(refunds),
            kitchenOrders = emptyMap(),
            workshopOrders = emptyMap(),
            construction = null
        )
    }

    fun tryStartAutomaticConstruction(
        inventory: ColonyInventory,
        residents: List<SurvivorResident>
    ): SurvivalSimulation.TickResult {
        val safeInventory = snapshotInventory(inventory)
        val safeResidents = residents.toList()
        val current = _state.value.copy(inventory = safeInventory, residents = safeResidents)
        val result = SurvivalSimulation.tryStartAutomaticConstruction(current, safeInventory, safeResidents)
        _state.value = result.state
        return result
    }

    fun resolveStoryChoice(
        event: SurvivorStoryEvent,
        choice: Int,
        inventory: ColonyInventory,
        residents: List<SurvivorResident>,
        residentCapacity: Int,
        nextResidentId: Int,
        rescuedStranger: Boolean,
        trustScore: Int,
        campMorale: Int
    ): SurvivalSimulation.TickResult {
        val current = _state.value.copy(
            inventory = snapshotInventory(inventory),
            residents = residents.toList(),
            nextResidentId = nextResidentId,
            rescuedStranger = rescuedStranger,
            trustScore = trustScore,
            campMorale = campMorale
        )
        val result = SurvivalSimulation.resolveStoryChoice(
            current, event, choice, residentCapacity
        )
        _state.value = result.state
        return result
    }

    fun advanceStory(
        day: Int,
        isNight: Boolean,
        elapsed: Int,
        storyStage: Int,
        activeStory: SurvivorStoryEvent?
    ): SurvivorStoryEvent? {
        val current = _state.value.copy(storyStage = storyStage, activeStory = activeStory)
        val result = SurvivalSimulation.advanceStory(
            current, day, isNight, elapsed, storyStage, activeStory
        )
        _state.value = result.state
        return result.state.activeStory
    }

    fun spawnZombie(
        day: Int,
        isNight: Boolean,
        roll: SurvivalSimulation.ZombieSpawnRoll,
        zombies: List<SurvivorZombie>
    ): SurvivalState {
        val current = _state.value.copy(zombies = zombies.toList())
        val next = SurvivalSimulation.spawnZombie(current, day, isNight, roll)
        _state.value = next
        return next
    }

    fun resolveNightEvent(
        day: Int,
        playerAlive: Boolean,
        eventRoll: Int,
        initialZombieRolls: List<SurvivalSimulation.ZombieSpawnRoll>,
        hordeZombieRolls: List<SurvivalSimulation.ZombieSpawnRoll>,
        supplyDropRoll: SurvivalSimulation.SupplyDropRoll?,
        zombies: List<SurvivorZombie>,
        lootCrates: List<SurvivorLoot>,
        foggy: Boolean
    ): SurvivalSimulation.TickResult {
        val current = _state.value.copy(
            zombies = zombies.toList(),
            lootCrates = lootCrates.toList(),
            foggy = foggy
        )
        val result = SurvivalSimulation.resolveNightEvent(
            current, day, playerAlive, eventRoll,
            initialZombieRolls, hordeZombieRolls, supplyDropRoll
        )
        _state.value = result.state
        return result
    }

    fun advanceClock(): SurvivalSimulation.ClockTickResult {
        val result = SurvivalSimulation.advanceClock(_state.value)
        _state.value = result.state
        return result
    }

    fun setAttackCooldown(value: Int) {
        _state.value = _state.value.copy(attackCooldown = value.coerceAtLeast(0))
    }

    fun setSelectedResidentId(value: Int) {
        _state.value = _state.value.copy(selectedResidentId = value)
    }

    fun setStoryChoice(value: Int) {
        _state.value = _state.value.copy(storyChoice = value.coerceIn(0, 1))
    }

    fun setSelectedCropType(value: CropType) {
        _state.value = _state.value.copy(selectedCropType = value)
    }

    fun setSelectedKitchenRecipe(value: Int) {
        _state.value = _state.value.copy(selectedKitchenRecipe = value.coerceAtLeast(0))
    }

    fun setFacilityLevels(
        dormLevel: Int? = null,
        farmLevel: Int? = null,
        workshopLevel: Int? = null,
        cafeteriaLevel: Int? = null
    ) {
        val current = _state.value
        _state.value = current.copy(
            dormLevel = (dormLevel ?: current.dormLevel).coerceIn(0, 3),
            farmLevel = (farmLevel ?: current.farmLevel).coerceIn(0, 3),
            workshopLevel = (workshopLevel ?: current.workshopLevel).coerceIn(0, 3),
            cafeteriaLevel = (cafeteriaLevel ?: current.cafeteriaLevel).coerceIn(0, 3)
        )
    }

    fun setMessage(value: String) {
        _state.value = _state.value.copy(message = value)
    }

    fun addKills(amount: Int = 1) {
        if (amount > 0) _state.value = _state.value.copy(kills = _state.value.kills + amount)
    }

    fun resetSearchedPlaces() {
        _state.value = _state.value.copy(searchedPlaces = emptySet())
    }

    fun markPlaceSearched(placeId: String) {
        if (placeId.isNotBlank()) _state.value = _state.value.copy(searchedPlaces = _state.value.searchedPlaces + placeId)
    }

    fun resetRunProgress() {
        _state.value = _state.value.copy(kills = 0, searchedPlaces = emptySet())
    }

    fun resetClock() {
        _state.value = _state.value.copy(
            elapsedTicks = 0,
            attackCooldown = 0,
            day = 1,
            isNight = false
        )
    }

    fun startConstruction(site: SurvivorConstruction) {
        _state.value = _state.value.copy(construction = site)
    }

    fun advanceConstruction(
        isNight: Boolean,
        residents: List<SurvivorResident>
    ): String? {
        val result = SurvivalSimulation.advanceConstruction(_state.value, isNight, residents)
        _state.value = result.state
        return result.message
    }

    fun ensureFarmPlots(desiredCount: Int): List<com.example.game.FarmPlot> {
        _state.value = SurvivalSimulation.ensureFarmPlots(_state.value, desiredCount)
        return _state.value.farmPlots
    }

    fun workFarmPlot(
        plotId: String,
        inventory: ColonyInventory,
        selectedCropType: CropType,
        day: Int,
        mutationRoll: Float
    ): ResidentFarmWorkResult? {
        val result = SurvivalSimulation.workFarmPlot(
            _state.value, plotId, snapshotInventory(inventory), selectedCropType, day, mutationRoll
        ) ?: return null
        _state.value = result.state.copy(inventory = result.work.inventory)
        return result.work
    }


    fun advanceZombieCombat(
        elapsed: Int,
        playerHp: Int,
        zombies: List<SurvivorZombie>,
        walls: List<SurvivorWall>,
        turretPositions: List<Pair<Float, Float>>,
        baseHp: Int
    ): SurvivalState {
        val current = _state.value.copy(
            playerHp = playerHp,
            zombies = zombies.toList(),
            walls = walls.toList(),
            turretPositions = turretPositions.toList(),
            baseHp = baseHp
        )
        val next = SurvivalSimulation.advanceZombieCombat(current, elapsed, playerHp)
        _state.value = next
        return next
    }


    fun cleanupDefeatedZombies(freeInventorySlots: Int): SurvivalSimulation.ZombieCleanupResult {
        val result = SurvivalSimulation.cleanupDefeatedZombies(_state.value, freeInventorySlots)
        _state.value = result.state
        return result
    }

    fun settleDawn(
        inventory: ColonyInventory,
        residents: List<SurvivorResident>,
        cafeteriaLevel: Int,
        campMorale: Int
    ): SurvivalSimulation.DawnSettlementResult {
        val result = SurvivalSimulation.settleDawn(snapshotInventory(inventory), residents.toList(), cafeteriaLevel, campMorale)
        _state.value = _state.value.copy(inventory = result.inventory, campMorale = result.campMorale)
        return result
    }

    fun setCampMorale(value: Int) {
        _state.value = _state.value.copy(campMorale = value.coerceIn(0, 100))
    }

    fun advanceResidentSupport(
        elapsed: Int,
        isNight: Boolean,
        playerHp: Int,
        nightInjury: Pair<Int, Int>?,
        loyaltyRolls: List<Int>
    ): SurvivalSimulation.ResidentSupportResult {
        val next = SurvivalSimulation.advanceResidentSupport(
            _state.value, elapsed, isNight, playerHp, nightInjury, loyaltyRolls
        )
        _state.value = next.state.copy(playerHp = next.playerHp)
        return next
    }

    fun workWorkshop(
        residentId: Int,
        inventory: ColonyInventory,
        workshopLevel: Int,
        enabled: Boolean,
        night: Boolean,
        atStockpile: Boolean,
        atBench: Boolean,
        canWork: Boolean = true
    ): SurvivalSimulation.WorkshopTickResult {
        val result = SurvivalSimulation.workWorkshop(
            _state.value, residentId, snapshotInventory(inventory), workshopLevel,
            enabled, night, atStockpile, atBench, canWork
        )
        _state.value = result.state.copy(inventory = result.inventory)
        return result
    }

    fun workKitchen(
        residentId: Int,
        inventory: ColonyInventory,
        recipe: ColonyRecipe,
        kitchenLevel: Int,
        enabled: Boolean,
        canWork: Boolean,
        isNight: Boolean,
        atStockpile: Boolean,
        atKitchen: Boolean
    ): SurvivalSimulation.KitchenTickResult {
        val safeRecipe = snapshotRecipe(recipe)
        val result = SurvivalSimulation.workKitchen(
            _state.value, residentId, snapshotInventory(inventory), safeRecipe, kitchenLevel,
            enabled, canWork, isNight, atStockpile, atKitchen
        )
        _state.value = result.state.copy(inventory = result.inventory)
        return result
    }

    fun resetKitchen() {
        _state.value = _state.value.copy(kitchenOrders = emptyMap())
    }

    fun resetWorkshop() {
        _state.value = _state.value.copy(workshopOrders = emptyMap())
    }

    fun resetFarm() {
        _state.value = _state.value.copy(farmPlots = emptyList(), farmLastWorkedDay = emptyMap())
    }

    fun resetConstruction() {
        _state.value = _state.value.copy(homes = emptyList(), construction = null)
    }
    private companion object {
        const val GLOBAL_LATITUDE_KEY = "global_player_latitude"
        const val GLOBAL_LONGITUDE_KEY = "global_player_longitude"
        const val GLOBAL_TARGET_LATITUDE_KEY = "global_travel_target_latitude"
        const val GLOBAL_TARGET_LONGITUDE_KEY = "global_travel_target_longitude"
        const val GLOBAL_EXPLORED_CHUNKS_KEY = "global_explored_chunks_v1"
    }
}
