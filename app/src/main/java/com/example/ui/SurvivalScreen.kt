package com.example.ui

import com.example.game.survival.*

import android.graphics.BitmapFactory
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.game.ColonyInventory
import com.example.game.ColonyItem
import com.example.game.FarmPlot
import com.example.game.FarmSimulation
import com.example.game.CropStage
import com.example.game.CropVariant
import com.example.game.CropType
import com.example.game.ColonyRecipes
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlin.math.hypot
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun SurvivalScreen(onExit: () -> Unit) {
    val survivalViewModel: SurvivalViewModel = viewModel()
    val survivalState by survivalViewModel.state.collectAsStateWithLifecycle()
    val assetContext = LocalContext.current
    val terrainAtlas = remember(assetContext) {
        runCatching {
            assetContext.assets.open("world/terrain/terrain_atlas.png")
                .use { BitmapFactory.decodeStream(it).asImageBitmap() }
        }.getOrNull()
    }
    val buildingSprites = remember(assetContext) {
        listOf(
            "buildings_and_turrets_006.png",
            "buildings_and_turrets_007.png",
            "buildings_and_turrets_009.png",
            "buildings_and_turrets_010.png",
            "buildings_and_turrets_011.png",
            "buildings_and_turrets_012.png",
            "buildings_and_turrets_013.png",
            "buildings_and_turrets_020.png"
        ).mapNotNull { file ->
            runCatching {
                assetContext.assets.open("world/survival_art_pack_v2/sprites/buildings_and_turrets/$file")
                    .use { BitmapFactory.decodeStream(it).asImageBitmap() }
            }.getOrNull()?.let { file to it }
        }.toMap()
    }
    val cropSpeciesAtlas = remember(assetContext) {
        runCatching {
            assetContext.assets.open("world/crops/crops_species_atlas.png").use { BitmapFactory.decodeStream(it).asImageBitmap() }
        }.getOrNull()
    }
    val residentSprites = remember(assetContext) {
        listOf("linya.png", "zhouyan.png", "xuzhao.png", "bailu.png", "kuli.png", "miaonao.png", "jupiti.png", "jupiti_portrait.png", "jupiti_idle.png", "jupiti_walk.png").mapNotNull { file ->
            runCatching {
                assetContext.assets.open("npc/residents/$file").use { BitmapFactory.decodeStream(it).asImageBitmap() }
            }.getOrNull()?.let { file to it }
        }.toMap()
    }
    val roleSprites = remember(assetContext) {
        listOf("doctor_01.png", "engineer_01.png", "guard_01.png").mapNotNull { file ->
            runCatching {
                assetContext.assets.open("npc/characters/$file").use { BitmapFactory.decodeStream(it).asImageBitmap() }
            }.getOrNull()?.let { file to it }
        }.toMap()
    }
    val zombieSprites = remember(assetContext) {
        (listOf("zombie_01.png", "zombie_02.png", "zombie_03.png", "zombie_04.png", "zombie_05.png", "zombie_06.png", "zombie_07.png") +
            listOf("exploder_idle.png", "exploder_walk1.png", "exploder_walk2.png",
                "armored_king_idle.png", "armored_king_walk1.png", "armored_king_walk2.png",
                "broodmother_idle.png", "broodmother_walk1.png", "broodmother_walk2.png")).mapNotNull { file ->
            runCatching {
                val folder = if (file.startsWith("zombie_")) "npc/characters" else "npc/zombies"
                assetContext.assets.open("$folder/$file").use { BitmapFactory.decodeStream(it).asImageBitmap() }
            }.getOrNull()?.let { file to it }
        }.toMap()
    }
    val px = survivalState.playerX
    val py = survivalState.playerY
    val hp = survivalState.playerHp
    val baseHp = survivalState.baseHp
    val colonyInventory = survivalState.inventory
    // Read-only snapshots are refreshed on every Compose recomposition.
    val wood = colonyInventory[ColonyItem.WOOD]
    val scrap = colonyInventory[ColonyItem.SCRAP]
    val ammo = colonyInventory[ColonyItem.AMMO]
    val medkits = colonyInventory[ColonyItem.MEDKIT]
    val food = colonyInventory[ColonyItem.FOOD]

    fun addResources(items: Map<ColonyItem, Int>) {
        survivalViewModel.addResources(items)
    }

    fun spendResource(item: ColonyItem, amount: Int): Boolean {
        return survivalViewModel.spendResource(item, amount)
    }

    val npcHomes = survivalState.homes
    val npcConstruction = survivalState.construction
    val day = survivalState.day
    val night = survivalState.isNight
    val foggy = survivalState.foggy
    val kills = survivalState.kills
    val message = survivalState.message
    val attackCooldown = survivalState.attackCooldown
    val zombies = survivalState.zombies
    val residents = survivalState.residents
    val nextResidentId = survivalState.nextResidentId
    val selectedResidentId = survivalState.selectedResidentId
    val storyStage = survivalState.storyStage
    val activeStory = survivalState.activeStory
    val storyChoice = survivalState.storyChoice
    val rescuedStranger = survivalState.rescuedStranger
    val trustScore = survivalState.trustScore
    val campMorale = survivalState.campMorale
    val dormLevel = survivalState.dormLevel
    val farmLevel = survivalState.farmLevel
    val selectedCropType = survivalState.selectedCropType
    val selectedKitchenRecipe = survivalState.selectedKitchenRecipe
    val farmPlots = survivalState.farmPlots
    val farmLastWorkedDay = survivalState.farmLastWorkedDay
    val kitchenOrders = survivalState.kitchenOrders
    val kitchenProgress = kitchenOrders.mapValues { it.value.progress }
    val kitchenCargo = kitchenOrders.mapValues { it.value.cargo }
    val workshopOrders = survivalState.workshopOrders
    val workshopLevel = survivalState.workshopLevel
    val cafeteriaLevel = survivalState.cafeteriaLevel
    val unlockedKitchenRecipes = ColonyRecipes.ALL.filter { it.requiredKitchenLevel <= cafeteriaLevel }.ifEmpty { listOf(ColonyRecipes.SIMPLE_MEAL) }
    val activeKitchenRecipe = unlockedKitchenRecipes[selectedKitchenRecipe.coerceIn(0, unlockedKitchenRecipes.lastIndex)]
    val residentCapacity = 10 + dormLevel * 2
    fun chooseStory(choice: Int) {
        val event = activeStory ?: return
        val result = survivalViewModel.resolveStoryChoice(
            event = event,
            choice = choice,
            inventory = survivalViewModel.state.value.inventory,
            residents = residents.toList(),
            residentCapacity = residentCapacity,
            nextResidentId = nextResidentId,
            rescuedStranger = rescuedStranger,
            trustScore = trustScore,
            campMorale = campMorale
        )
        result.message?.let { survivalViewModel.setMessage(it) }
    }
    val farmWorkers = residents.count { it.assignment == 0 && it.hp > 0 && it.onDuty }
    val workshopWorkers = residents.count { it.assignment == 1 && it.hp > 0 && it.onDuty }
    val cafeteriaWorkers = residents.count { it.assignment == 2 && it.hp > 0 && it.onDuty }
    val selectedResident = residents.firstOrNull { it.id == selectedResidentId } ?: residents.firstOrNull()
    val walls = survivalState.walls
    val turretCount = survivalState.turretCount
    var buildMode by remember { mutableIntStateOf(0) }
    var showGlobalMap by remember { mutableStateOf(false) }
    var followPlayer by remember { mutableStateOf(true) }
    var localCamera by remember { mutableStateOf<LocalWorldCamera?>(null) }
    var localCanvasSize by remember { mutableStateOf(IntSize.Zero) }
    val effectiveCamera = localCamera ?: LocalWorldCamera(px * 1024.0, py * 1024.0, minOf(localCanvasSize.width, localCanvasSize.height).coerceAtLeast(1) / 1024.0)
    val turretPositions = survivalState.turretPositions
    val elapsed = survivalState.elapsedTicks
    var playerStep by remember { mutableIntStateOf(0) }
    val searchedPlaces = survivalState.searchedPlaces
    val lootCrates = survivalState.lootCrates
    val places = remember {
        listOf(
            SurvivorPlace("market", "废弃超市", 0.18f, 0.22f, Color(0xFFFFD36E)),
            SurvivorPlace("hospital", "旧医院", 0.82f, 0.22f, Color(0xFFB9D7E8)),
            SurvivorPlace("police", "警察局", 0.18f, 0.78f, Color(0xFF9DBBFF)),
            SurvivorPlace("station", "加油站", 0.84f, 0.78f, Color(0xFFFF9D72))
        )
    }
    val bagCapacity = 60
    val bagUsed = wood + scrap + ammo + medkits
    val nearbyPlace = places.minByOrNull { hypot(it.x - px, it.y - py) }?.takeIf { hypot(it.x - px, it.y - py) < 0.17f }

    fun nextZombieSpawnRoll() = SurvivalSimulation.ZombieSpawnRoll(
        kindRoll = Random.nextInt(100),
        xRoll = Random.nextFloat(),
        edgeIsTop = Random.nextBoolean()
    )

    LaunchedEffect(Unit) {
        while (true) {
            delay(500)
            val clockTick = survivalViewModel.advanceClock()
            val tickState = clockTick.state
            val tickElapsed = tickState.elapsedTicks
            val tickDay = tickState.day
            val tickNight = tickState.isNight
            val currentResidents = tickState.residents
            val tickFarmLevel = tickState.farmLevel
            val tickWorkshopLevel = tickState.workshopLevel
            val tickCafeteriaLevel = tickState.cafeteriaLevel
            val tickSelectedCrop = tickState.selectedCropType
            val tickKitchenRecipe = ColonyRecipes.ALL
                .filter { it.requiredKitchenLevel <= tickCafeteriaLevel }
                .ifEmpty { listOf(ColonyRecipes.SIMPLE_MEAL) }
                .let { it[tickState.selectedKitchenRecipe.coerceIn(0, it.lastIndex)] }
            val tickFarmLastWorkedDay = tickState.farmLastWorkedDay
            val tickKitchenCargoIds = tickState.kitchenOrders.keys
            val tickWorkshopCargoIds = tickState.workshopOrders.keys
            if (clockTick.phaseChanged) {
                if (!tickNight) {
                    survivalViewModel.resetSearchedPlaces()
                    survivalViewModel.setFoggy(false)
                    val dawnSettlement = survivalViewModel.settleDawn(
                        inventory = survivalViewModel.state.value.inventory,
                        residents = currentResidents,
                        cafeteriaLevel = tickCafeteriaLevel,
                        campMorale = survivalViewModel.state.value.campMorale
                    )

                    val constructionStart = survivalViewModel.tryStartAutomaticConstruction(
                        inventory = survivalViewModel.state.value.inventory,
                        residents = currentResidents
                    )
                    constructionStart.message?.let { survivalViewModel.setMessage(it) }
                    if (survivalViewModel.state.value.message.isBlank() || survivalViewModel.state.value.message.startsWith("欢迎")) {
                        survivalViewModel.setMessage("☀️ 天亮了！居民们开始忙碌起来。")
                    }
                }
                if (tickNight) {
                    survivalViewModel.setMessage("🌙 第 $tickDay 天夜袭！守住安全屋！")
                    val playerAlive = survivalViewModel.state.value.playerHp > 0 && survivalViewModel.state.value.baseHp > 0
                    val initialRolls = if (playerAlive) {
                        List((3 + tickDay).coerceAtMost(12)) { nextZombieSpawnRoll() }
                    } else emptyList()
                    val eventRoll = Random.nextInt(3)
                    val hordeRolls = if (eventRoll == 0 && playerAlive) {
                        List((4 + tickDay).coerceAtMost(12)) { nextZombieSpawnRoll() }
                    } else emptyList()
                    val supplyRoll = if (eventRoll == 2) {
                        SurvivalSimulation.SupplyDropRoll(
                            xRoll = Random.nextFloat(),
                            yRoll = Random.nextFloat(),
                            hasMedkit = Random.nextBoolean()
                        )
                    } else null
                    val nightEvent = survivalViewModel.resolveNightEvent(
                        day = tickDay,
                        playerAlive = playerAlive,
                        eventRoll = eventRoll,
                        initialZombieRolls = initialRolls,
                        hordeZombieRolls = hordeRolls,
                        supplyDropRoll = supplyRoll,
                        zombies = survivalViewModel.state.value.zombies,
                        lootCrates = survivalViewModel.state.value.lootCrates,
                        foggy = survivalViewModel.state.value.foggy
                    )
                    nightEvent.message?.let { survivalViewModel.setMessage(it) }
                }
            }
            val tickConstruction = survivalViewModel.state.value.construction
            val activeFarmPlots = survivalViewModel.ensureFarmPlots(if (tickFarmLevel > 0) tickFarmLevel * 2 else tickState.farmPlots.size)
            // ResidentSystem owns deterministic work/home targeting and movement.
            val movedResidents = currentResidents.mapIndexed { index, resident ->
                ResidentSystem.moveOne(
                    index = index,
                    residents = currentResidents,
                    night = tickNight,
                    construction = tickConstruction,
                    farmPlots = activeFarmPlots,
                    farmLastWorkedDay = tickFarmLastWorkedDay,
                    day = tickDay,
                    kitchenCargoResidentIds = tickKitchenCargoIds,
                    workshopCargoResidentIds = tickWorkshopCargoIds
                )
            }
            survivalViewModel.updateResidents { movedResidents }
            // Farm work starts only after a resident reaches their assigned plot.
            // The per-plot day gate prevents the 500ms loop from consuming water repeatedly.
            movedResidents.forEachIndexed { index, resident ->
                if (tickFarmLevel > 0 && resident.assignment == 0 && resident.onDuty && resident.hp >= 40 && !tickNight && activeFarmPlots.isNotEmpty()) {
                    val workerIndex = movedResidents.take(index).count { it.assignment == 0 }
                    val plotIndex = workerIndex % activeFarmPlots.size
                    val column = plotIndex % 3
                    val row = plotIndex / 3
                    val plotX = 0.65f + column * 0.13f
                    val plotY = 0.37f + row * 0.13f
                    val plot = activeFarmPlots[plotIndex]
                    if (hypot(resident.x - plotX, resident.y - plotY) < 0.035f) {
                        val work = survivalViewModel.workFarmPlot(
                            plotId = plot.id,
                            inventory = survivalViewModel.state.value.inventory,
                            selectedCropType = tickSelectedCrop,
                            day = tickDay,
                            mutationRoll = Random.nextFloat()
                        )
                        if (work != null) {
                            survivalViewModel.setMessage(when (work.action) {
                                ResidentFarmAction.PLANT -> "🌱 ${resident.name}在${plot.id}播下了${work.plot.cropType.displayName}种子。"
                                ResidentFarmAction.WATER -> "💧 ${resident.name}给${work.plot.cropType.displayName}浇水，作物继续生长。"
                                ResidentFarmAction.HARVEST -> {
                                    val rare = when (plot.variant) {
                                        CropVariant.GIANT -> "巨型"
                                        CropVariant.MUTANT -> "变异"
                                        CropVariant.NORMAL -> ""
                                    }
                                    "🌾 ${resident.name}收获了${rare}${plot.cropType.displayName}，共入库 ${work.amountProduced} 份！"
                                }
                            })
                        }
                    }
                }
            }
            // Workshop transactions and progress are owned by SurvivalSimulation;
            // movement coordinates and distance checks stay in the screen.
            movedResidents.forEachIndexed { index, resident ->
                val workColumn = index % 5
                val workRow = index / 5
                val benchX = 0.43f + workColumn * 0.03f
                val benchY = 0.16f + workRow * 0.035f
                val stockpileX = 0.45f + workColumn * 0.025f
                val stockpileY = 0.68f + workRow * 0.025f
                val result = survivalViewModel.workWorkshop(
                    residentId = resident.id,
                    inventory = survivalViewModel.state.value.inventory,
                    workshopLevel = tickWorkshopLevel,
                    enabled = resident.assignment == 1 && tickWorkshopLevel > 0,
                    night = tickNight,
                    atStockpile = hypot(resident.x - stockpileX, resident.y - stockpileY) < 0.018f,
                    atBench = hypot(resident.x - benchX, resident.y - benchY) < 0.018f,
                    canWork = resident.onDuty && resident.hp >= 40
                )
                when (result.event) {
                    ResidentWorkshopEvent.MATERIALS_COLLECTED ->
                        survivalViewModel.setMessage("📦 ${resident.name}领取了工坊材料，准备制作${result.order?.recipe?.id}。")
                    ResidentWorkshopEvent.CRAFTED ->
                        survivalViewModel.setMessage("⚒️ ${resident.name}完成${result.previousOrder?.recipe?.id}，装备已入库！")
                    ResidentWorkshopEvent.MATERIALS_RETURNED ->
                        survivalViewModel.setMessage("⚠️ ${resident.name}的工坊订单已取消，材料已退回。")
                    ResidentWorkshopEvent.NONE -> Unit
                }
            }
            // Kitchen orders own ingredient reservation, recipe locking, cooking progress and refunds.
            movedResidents.forEachIndexed { index, resident ->
                val workColumn = index % 5
                val workRow = index / 5
                val kitchenX = 0.70f + workColumn * 0.03f
                val kitchenY = 0.44f + workRow * 0.04f
                val stockpileX = 0.45f + workColumn * 0.025f
                val stockpileY = 0.68f + workRow * 0.025f
                val result = survivalViewModel.workKitchen(
                    residentId = resident.id,
                    inventory = survivalViewModel.state.value.inventory,
                    recipe = tickKitchenRecipe,
                    kitchenLevel = tickCafeteriaLevel,
                    enabled = resident.assignment == 2 && tickCafeteriaLevel > 0,
                    canWork = resident.onDuty && resident.hp >= 40,
                    isNight = tickNight,
                    atStockpile = hypot(resident.x - stockpileX, resident.y - stockpileY) < 0.018f,
                    atKitchen = hypot(resident.x - kitchenX, resident.y - kitchenY) < 0.018f
                )
                when (result.event) {
                    SurvivalSimulation.KitchenEvent.MATERIALS_COLLECTED ->
                        survivalViewModel.setMessage("📦 ${resident.name}领取了${result.order?.recipe?.id}的食材，订单菜谱已锁定。")
                    SurvivalSimulation.KitchenEvent.COOKED ->
                        survivalViewModel.setMessage("🍲 ${resident.name}完成了${result.completedRecipeId ?: tickKitchenRecipe.id}！携带的食材已加工，熟食入库。")
                    SurvivalSimulation.KitchenEvent.MATERIALS_RETURNED,
                    SurvivalSimulation.KitchenEvent.NONE -> Unit
                }
            }
            // Construction progression is owned by the simulation/ViewModel, not the Compose screen.
            survivalViewModel.advanceConstruction(tickNight, movedResidents)?.let { survivalViewModel.setMessage(it) }
            if (survivalViewModel.state.value.playerHp > 0 && survivalViewModel.state.value.baseHp > 0 && tickNight && tickElapsed % 4 == 0 && survivalViewModel.state.value.zombies.size < 35) {
                survivalViewModel.spawnZombie(tickDay, tickNight, nextZombieSpawnRoll(), survivalViewModel.state.value.zombies)
            }
            survivalViewModel.advanceZombieCombat(
                elapsed = tickElapsed,
                playerHp = survivalViewModel.state.value.playerHp,
                zombies = survivalViewModel.state.value.zombies,
                walls = survivalViewModel.state.value.walls,
                turretPositions = survivalViewModel.state.value.turretPositions,
                baseHp = survivalViewModel.state.value.baseHp
            )
            // Night raids can injure residents; daylight allows slow recovery.
            val nightInjury = if (tickNight && tickElapsed % 12 == 0 && Random.nextInt(100) < 18 && currentResidents.isNotEmpty()) {
                Random.nextInt(currentResidents.size) to Random.nextInt(8, 19)
            } else null
            val loyaltyRolls = if (!tickNight && tickElapsed % 8 == 0) {
                currentResidents.count { it.loyalty < 100 }.let { count -> List(count) { Random.nextInt(4) } }
            } else emptyList()
            val supportResult = survivalViewModel.advanceResidentSupport(
                elapsed = tickElapsed,
                isNight = tickNight,
                playerHp = survivalViewModel.state.value.playerHp,
                nightInjury = nightInjury,
                loyaltyRolls = loyaltyRolls
            )
            supportResult.message?.let { survivalViewModel.setMessage(it) }
            // Story eligibility and chapter content are owned by the simulation.
            survivalViewModel.advanceStory(tickDay, tickNight, tickElapsed, survivalViewModel.state.value.storyStage, survivalViewModel.state.value.activeStory)
            val tickInventory = survivalViewModel.state.value.inventory
            val tickBagUsed = tickInventory[ColonyItem.WOOD] +
                tickInventory[ColonyItem.SCRAP] +
                tickInventory[ColonyItem.AMMO] +
                tickInventory[ColonyItem.MEDKIT]
            val freeSlots = (bagCapacity - tickBagUsed).coerceAtLeast(0)
            val cleanup = survivalViewModel.cleanupDefeatedZombies(freeSlots)
            // Defeated walls are removed by the authoritative cleanup result.
            val deadCount = cleanup.killed
            if (deadCount > 0) {
                // Defeated zombies were removed by cleanupDefeatedZombies.
                survivalViewModel.addKills(deadCount)
                addResources(mapOf(ColonyItem.SCRAP to cleanup.scrapDropped))
            }
            if (survivalViewModel.state.value.playerHp == 0 || survivalViewModel.state.value.baseHp == 0) survivalViewModel.setMessage(if (survivalViewModel.state.value.baseHp == 0) "🏚️ 安全屋被摧毁！你坚持了 $tickDay 天，击杀 ${survivalViewModel.state.value.kills} 只丧尸。" else "💀 你已倒下！坚持了 $tickDay 天，击杀 ${survivalViewModel.state.value.kills} 只丧尸。")
        }
    }

    fun move(dx: Float, dy: Float) {
        if (hp <= 0) return
        survivalViewModel.movePlayer(dx, dy)
        playerStep++
    }
    fun attack() {
        if (ammo <= 0 || attackCooldown > 0 || hp <= 0) { survivalViewModel.setMessage("弹药不足或正在装填！"); return }
        spendResource(ColonyItem.AMMO, 1)
        survivalViewModel.setAttackCooldown(2)
        val target = zombies.minByOrNull { hypot(it.x - px, it.y - py) }
        if (target != null && hypot(target.x - px, target.y - py) < 0.42f) {
            val targetIndex = zombies.indexOf(target)
            val damagedTarget = target.copy(hp = target.hp - 2f)
            survivalViewModel.updateZombies { current ->
                current.mapIndexed { index, zombie -> if (index == targetIndex) damagedTarget else zombie }
            }
            if (damagedTarget.hp <= 0f) {
                survivalViewModel.updateZombies { current ->
                    current.filterIndexed { index, _ -> index != targetIndex }
                }
                survivalViewModel.addKills()
                val freeSlots = (bagCapacity - wood - ammo - medkits - scrap).coerceAtLeast(0)
                if (freeSlots > 0) addResources(mapOf(ColonyItem.SCRAP to 1))
                val afterScrap = (bagCapacity - wood - ammo - medkits - scrap).coerceAtLeast(0)
                if (afterScrap > 0) addResources(mapOf(ColonyItem.WOOD to 1))
            }
            survivalViewModel.setMessage("🔫 命中！弹药 -1")
        } else survivalViewModel.setMessage("🔫 开火！附近没有目标")
    }
    fun buildWall() {
        buildMode = 1
        survivalViewModel.setMessage("点击地图选择木墙位置（3 木材）")
    }
    fun buildTurret() {
        buildMode = 2
        survivalViewModel.setMessage("点击地图选择炮塔位置（5 废铁）")
    }
    fun placeBuilding(x: Float, y: Float) {
        if (buildMode == 0) {
            val building = DaxinganlingCityMap.buildings
                .filter { it.kind != DaxinganlingCityMap.BuildingKind.SHELTER }
                .firstOrNull { x >= it.x - it.width / 2f && x <= it.x + it.width / 2f &&
                    y >= it.y - it.height / 2f && y <= it.y + it.height / 2f }
            if (building != null) {
                survivalViewModel.selectBuilding(building.id)
                val door = survivalState.doorStates[building.id] ?: DoorRuntimeState()
                val condition = if (door.isBroken) "门已损坏" else if (door.isOpen) "门已打开" else "门已关闭"
                survivalViewModel.setMessage("🚪 已选择${building.name} · ${condition} · 点击下方操作")
            } else {
                survivalViewModel.selectBuilding(null)
                if (!survivalViewModel.harvestResourceAt(x, y)) survivalViewModel.setMessage("点击建筑选择门体；点击树木砍伐，点击岩石采集。")
            }
            return
        }
        if (hypot(x - px, y - py) < 0.09f || walls.any { hypot(it.x - x, it.y - y) < 0.07f } || turretPositions.any { hypot(it.first - x, it.second - y) < 0.07f }) {
            survivalViewModel.setMessage("这里太挤了，换个位置！"); return
        }
        if (buildMode == 1) {
            if (wood < 3) { survivalViewModel.setMessage("木材不足，需要 3 木材"); return }
            spendResource(ColonyItem.WOOD, 3)
            survivalViewModel.addWall(SurvivorWall(x, y, 0))
            survivalViewModel.setMessage("🪵 木墙放置成功！丧尸会先攻击墙壁。")
        } else {
            if (scrap < 5) { survivalViewModel.setMessage("废铁不足，需要 5 废铁"); return }
            spendResource(ColonyItem.SCRAP, 5)
            survivalViewModel.addTurret(x, y)
            survivalViewModel.setMessage("🔫 自动炮塔部署成功！")
        }
    }
    fun scavenge() {
        if (night) { survivalViewModel.setMessage("夜晚太危险，白天再外出搜刮！"); return }
        val place = nearbyPlace
        if (place == null) { survivalViewModel.setMessage("先移动到地图上的地点附近，再进行搜索！"); return }
        if (place.id in searchedPlaces) { survivalViewModel.setMessage("${place.name}今天已经搜过了，明天再来！"); return }
        val room = (bagCapacity - bagUsed).coerceAtLeast(0)
        if (room == 0) { survivalViewModel.setMessage("背包已满！先消耗资源或清理背包。"); return }
        survivalViewModel.markPlaceSearched(place.id)
        val foundWood: Int
        val foundScrap: Int
        val foundAmmo: Int
        val foundMedkits: Int
        when (place.id) {
            "market" -> {
                foundWood = Random.nextInt(5, 10)
                foundScrap = Random.nextInt(0, 3)
                foundAmmo = Random.nextInt(2, 6)
                foundMedkits = if (Random.nextInt(100) < 15) 1 else 0
            }
            "hospital" -> {
                foundWood = Random.nextInt(0, 3)
                foundScrap = Random.nextInt(0, 2)
                foundAmmo = Random.nextInt(1, 4)
                foundMedkits = Random.nextInt(1, 3)
            }
            "police" -> {
                foundWood = Random.nextInt(0, 2)
                foundScrap = Random.nextInt(1, 4)
                foundAmmo = Random.nextInt(8, 16)
                foundMedkits = if (Random.nextInt(100) < 20) 1 else 0
            }
            else -> {
                foundWood = Random.nextInt(1, 4)
                foundScrap = Random.nextInt(5, 9)
                foundAmmo = Random.nextInt(4, 10)
                foundMedkits = if (Random.nextInt(100) < 10) 1 else 0
            }
        }
        var left = room
        val addWood = foundWood.coerceAtMost(left); left -= addWood
        val addScrap = foundScrap.coerceAtMost(left); left -= addScrap
        val addAmmo = foundAmmo.coerceAtMost(left); left -= addAmmo
        val addMedkits = foundMedkits.coerceAtMost(left)
        addResources(mapOf(ColonyItem.WOOD to addWood, ColonyItem.SCRAP to addScrap, ColonyItem.AMMO to addAmmo, ColonyItem.MEDKIT to addMedkits))
        survivalViewModel.setMessage("🎒 ${place.name}搜索完成：木材 +$addWood，废铁 +$addScrap，弹药 +$addAmmo，急救包 +$addMedkits")
    }
    fun collectLoot() {
        val crate = lootCrates.minByOrNull { hypot(it.x - px, it.y - py) }
        if (crate == null || hypot(crate.x - px, crate.y - py) >= 0.09f) {
            survivalViewModel.setMessage("靠近地图上的补给箱才能拾取！"); return
        }
        val room = (bagCapacity - bagUsed).coerceAtLeast(0)
        if (room == 0) { survivalViewModel.setMessage("背包已满，无法拾取补给箱！"); return }
        var left = room
        val addWood = crate.wood.coerceAtMost(left); left -= addWood
        val addScrap = crate.scrap.coerceAtMost(left); left -= addScrap
        val addAmmo = crate.ammo.coerceAtMost(left); left -= addAmmo
        val addMedkits = crate.medkits.coerceAtMost(left)
        addResources(mapOf(ColonyItem.WOOD to addWood, ColonyItem.SCRAP to addScrap, ColonyItem.AMMO to addAmmo, ColonyItem.MEDKIT to addMedkits))
        survivalViewModel.removeLoot(crate)
        survivalViewModel.setMessage("📦 拾取补给：木材 +$addWood，废铁 +$addScrap，弹药 +$addAmmo，急救包 +$addMedkits")
    }

    fun recruitResident() {
        if (hp <= 0 || baseHp <= 0) { survivalViewModel.setMessage("安全屋已失守，无法招募幸存者。"); return }
        if (residents.count { !it.isGptCompanion } >= residentCapacity) { survivalViewModel.setMessage("床位不足！先扩建居民宿舍，每级增加2个床位。"); return }
        if (scrap < 8) { survivalViewModel.setMessage("废铁不足，招募需要 8 废铁。"); return }
        spendResource(ColonyItem.SCRAP, 8)
        val role = Random.nextInt(3)
        val name = residentNames.filterNot { candidate -> residents.any { it.name == candidate } }.randomOrNull() ?: "新来者${nextResidentId}"
        val origin = visitorOrigins.random()
        val newcomer = SurvivorResident(nextResidentId, name, role, level = Random.nextInt(1, 3), hp = Random.nextInt(65, 101), origin = origin)
        survivalViewModel.addResident(newcomer)
        val roleName = when (role) { 0 -> "医生"; 1 -> "工程师"; else -> "守卫" }
        survivalViewModel.setMessage("🌀 $name 从「$origin」意外抵达！职业：$roleName，Lv.${newcomer.level}。欢迎新住民！")
    }

    fun restResident() {
        val index = residents.indexOfFirst { it.id == selectedResidentId }
        if (index < 0 || residents[index].hp >= 100) { survivalViewModel.setMessage("选中的居民状态良好，无需休养。"); return }
        if (medkits <= 0) { survivalViewModel.setMessage("急救包不足，无法安排居民休养！"); return }
        val resident = residents[index]
        spendResource(ColonyItem.MEDKIT, 1)
        survivalViewModel.updateResident(resident.id) { it.copy(hp = (it.hp + 35).coerceAtMost(100)) }
        survivalViewModel.setMessage("🩹 ${resident.name}接受治疗，恢复 35 点状态！")
    }

    fun toggleResidentDuty() {
        val index = residents.indexOfFirst { it.id == selectedResidentId }
        if (index < 0) { survivalViewModel.setMessage("请先选择一名居民。"); return }
        val resident = residents[index]
        if (resident.onDuty) {
            survivalViewModel.updateResident(resident.id) { it.copy(onDuty = false) }
            survivalViewModel.setMessage("🛏️ ${resident.name} 已安排休养，暂时停止岗位工作。")
        } else {
            if (resident.hp < 40) {
                survivalViewModel.setMessage("⚠️ ${resident.name} 伤势过重，状态低于 40，暂时不能返岗！")
                return
            }
            survivalViewModel.updateResident(resident.id) { it.copy(onDuty = true) }
            survivalViewModel.setMessage("🫡 ${resident.name} 已返回岗位，重新提供职业支援。")
        }
    }

    fun trainResident() {
        if (residents.isEmpty()) return
        if (scrap < 10) { survivalViewModel.setMessage("废铁不足，训练需要 10 废铁。"); return }
        val index = residents.indices.minByOrNull { residents[it].level }
        if (index == null) return
        val resident = residents[index]
        if (resident.level >= 5) { survivalViewModel.setMessage("居民等级已达到上限 Lv.5！"); return }
        spendResource(ColonyItem.SCRAP, 10)
        survivalViewModel.updateResident(resident.id) { it.copy(level = it.level + 1, hp = (it.hp + 10).coerceAtMost(100)) }
        survivalViewModel.setMessage("⭐ ${resident.name}训练完成！升至 Lv.${resident.level + 1}，状态恢复 10 点。")
    }

    fun equipResident() {
        val index = residents.indexOfFirst { it.id == selectedResidentId }
        if (index < 0) { survivalViewModel.setMessage("请先选择一名居民。"); return }
        val equipCost = (6 - workshopLevel).coerceAtLeast(3)
        if (scrap < equipCost) { survivalViewModel.setMessage("废铁不足，制作专属装备需要 $equipCost 废铁。"); return }
        if (residents[index].gear >= 3) { survivalViewModel.setMessage("该居民装备已达到最高级！"); return }
        val resident = residents[index]
        spendResource(ColonyItem.SCRAP, equipCost)
        survivalViewModel.updateResident(resident.id) { it.copy(gear = it.gear + 1) }
        val item = when (resident.role) { 0 -> "医疗箱"; 1 -> "维修工具"; else -> "强化武器" }
        survivalViewModel.setMessage("🧰 ${resident.name}装备升级：${item} Lv.${resident.gear + 1}！职业支援增强。")
    }

    fun trainSelectedResident() {
        val index = residents.indexOfFirst { it.id == selectedResidentId }
        if (index < 0) { survivalViewModel.setMessage("请先选择居民。"); return }
        val resident = residents[index]
        if (resident.level >= 5) { survivalViewModel.setMessage("${resident.name} 已达到 Lv.5！"); return }
        if (scrap < 10) { survivalViewModel.setMessage("训练需要 10 废铁。"); return }
        spendResource(ColonyItem.SCRAP, 10)
        survivalViewModel.updateResident(resident.id) { it.copy(level = it.level + 1, hp = (it.hp + 10).coerceAtMost(100)) }
        survivalViewModel.setMessage("⭐ ${resident.name} 升至 Lv.${resident.level + 1}！")
    }

    fun upgradeResidentSkill() {
        val index = residents.indexOfFirst { it.id == selectedResidentId }
        if (index < 0) { survivalViewModel.setMessage("请先选择居民。"); return }
        val resident = residents[index]
        if (resident.skill >= 3) { survivalViewModel.setMessage("专属技能已达到最高级！"); return }
        if (scrap < 8) { survivalViewModel.setMessage("技能训练需要 8 废铁。"); return }
        spendResource(ColonyItem.SCRAP, 8)
        survivalViewModel.updateResident(resident.id) { it.copy(skill = it.skill + 1) }
        val skillName = when (resident.role) { 0 -> "急救专精"; 1 -> "精密维修"; else -> "战术压制" }
        survivalViewModel.setMessage("✨ ${resident.name} 学会 ${skillName} Lv.${resident.skill + 1}！")
    }

    fun repairBase() {
        if (hp <= 0 || baseHp <= 0) return
        if (baseHp >= 100) { survivalViewModel.setMessage("🏚️ 安全屋状态良好，无需维修。"); return }
        if (wood < 2) { survivalViewModel.setMessage("木材不足，维修安全屋需要 2 木材！"); return }
        spendResource(ColonyItem.WOOD, 2)
        val restored = (100 - baseHp).coerceAtMost(20)
        survivalViewModel.setBaseHp(baseHp + restored)
        survivalViewModel.setMessage("🔨 消耗 2 木材，安全屋修复 $restored 点耐久！")
    }

    fun buildSettlement(building: Int) {
        when (building) {
            0 -> { if (dormLevel >= 3) { survivalViewModel.setMessage("宿舍已经升到最高等级！"); return }; val cost = 6 + dormLevel * 5; if (wood < cost) { survivalViewModel.setMessage("木材不足，宿舍升级需要 $cost 木材。"); return }; spendResource(ColonyItem.WOOD, cost); survivalViewModel.setFacilityLevels(dormLevel = dormLevel + 1); survivalViewModel.setCampMorale((survivalViewModel.state.value.campMorale + 3).coerceAtMost(100)); survivalViewModel.setMessage("🛏️ 宿舍扩建完成！居民容量提升至 $residentCapacity 人。") }
            1 -> { if (farmLevel >= 3) { survivalViewModel.setMessage("农场已经升到最高等级！"); return }; val cost = 5 + farmLevel * 4; if (wood < cost) { survivalViewModel.setMessage("木材不足，农场升级需要 $cost 木材。"); return }; spendResource(ColonyItem.WOOD, cost); survivalViewModel.setFacilityLevels(farmLevel = farmLevel + 1); survivalViewModel.setMessage("🌱 农场升级到 Lv.$farmLevel！每天清晨额外产出 ${farmLevel * 2} 木材。") }
            2 -> { if (workshopLevel >= 3) { survivalViewModel.setMessage("工坊已经升到最高等级！"); return }; val cost = 6 + workshopLevel * 5; if (scrap < cost) { survivalViewModel.setMessage("废铁不足，工坊升级需要 $cost 废铁。"); return }; spendResource(ColonyItem.SCRAP, cost); survivalViewModel.setFacilityLevels(workshopLevel = workshopLevel + 1); survivalViewModel.setMessage("⚒️ 跨界工坊升级到 Lv.$workshopLevel！工程师们有了更好的工作台。") }
            3 -> { if (cafeteriaLevel >= 3) { survivalViewModel.setMessage("食堂已经升到最高等级！"); return }; val cost = 5 + cafeteriaLevel * 4; if (wood < cost) { survivalViewModel.setMessage("木材不足，食堂升级需要 $cost 木材。"); return }; spendResource(ColonyItem.WOOD, cost); survivalViewModel.setFacilityLevels(cafeteriaLevel = cafeteriaLevel + 1); survivalViewModel.setCampMorale((survivalViewModel.state.value.campMorale + 8).coerceAtMost(100)); survivalViewModel.setMessage("🍲 食堂升级到 Lv.$cafeteriaLevel！每天清晨聚落人气额外提升 ${cafeteriaLevel * 2}。") }
        }
    }
    fun heal() {
        if (hp <= 0) return
        if (medkits <= 0) { survivalViewModel.setMessage("没有急救包！去医院或其他地点搜刮。"); return }
        if (hp >= 100) { survivalViewModel.setMessage("生命值已经满了，不需要治疗。"); return }
        spendResource(ColonyItem.MEDKIT, 1)
        val restored = (100 - hp).coerceAtMost(35)
        survivalViewModel.setPlayerHp(hp + restored)
        survivalViewModel.setMessage("🩹 使用急救包，恢复 $restored 点生命！")
    }

    Surface(Modifier.fillMaxSize(), color = Color(0xFF182A27)) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text("🏡 异世界废土生活指南", color = Color(0xFFFFE8B0), fontWeight = FontWeight.Black)
                    Text("聚落建设 · 第 $day 天 · ${if (night) "夜间防卫" else "白天探索"}", color = Color.White)
                }
                Button(onClick = onExit, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF53645B))) { Text("返回") }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("❤️ $hp", color = Color(0xFFFF8C8C))
                Text("🏚️ $baseHp", color = Color(0xFFFFD18A))
                Text("🪵 $wood", color = Color(0xFFFFD18A))
                Text("🔩 $scrap", color = Color(0xFFB9D7E8))
                Text("🔫 $ammo", color = Color.White)
                Text("☠️ $kills", color = Color(0xFFFFB3A8))
            }
            Text(message, color = Color(0xFFFFE8B0), fontWeight = FontWeight.Bold)
            Text("🎒 背包 $bagUsed/$bagCapacity · 🩹 急救包 $medkits · 🍲 食物 $food · 🏠 自建小屋 ${npcHomes.size}/6 · ${nearbyPlace?.name ?: "附近没有可搜索地点"}", color = Color(0xFFD4E0C9))
            Text("🏡 聚落人气 $campMorale/100 · 新来者口碑 $trustScore · 世界来客档案 $storyStage/4", color = Color(0xFFB9D7E8))
            Text("🧭 已探索 ${survivalState.exploredTiles.size} 格 · 全球真实地理地图正在重构", color = Color(0xFFD4E0C9))
            if (activeStory != null) {
                Column(Modifier.fillMaxWidth().background(Color(0xFF35483F), RoundedCornerShape(12.dp)).border(1.dp, Color(0xFFFFD36E), RoundedCornerShape(12.dp)).padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("📖 ${activeStory!!.title}", color = Color(0xFFFFD36E), fontWeight = FontWeight.Black)
                    Text(activeStory!!.text, color = Color.White)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = {
                            chooseStory(0)
                        }, modifier = Modifier.weight(1f)) { Text(activeStory!!.choiceA) }
                        Button(onClick = {
                            chooseStory(1)
                        }, modifier = Modifier.weight(1f)) { Text(activeStory!!.choiceB) }
                    }
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { showGlobalMap = false }, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = if (!showGlobalMap) Color(0xFF9B7545) else Color(0xFF53645B))) { Text("🏡 聚落地图") }
                Button(onClick = { showGlobalMap = true; buildMode = 0 }, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = if (showGlobalMap) Color(0xFF9B7545) else Color(0xFF53645B))) { Text("🌍 全球地球") }
            }
            if (showGlobalMap) {
                GlobalEarthMap(
                    modifier = Modifier.fillMaxWidth().height(300.dp).border(2.dp, Color(0xFF78927A), RoundedCornerShape(14.dp)),
                    playerLocation = survivalState.globalPlayerPosition,
                    exploredChunks = survivalState.exploredWorldChunks,
                    travelTarget = survivalState.globalTravelTarget,
                    onPlayerLocationSelected = survivalViewModel::setGlobalPlayerPosition,
                    onTravelTargetSelected = survivalViewModel::setGlobalTravelTarget,
                    onAdvanceTravel = survivalViewModel::advanceGlobalTravel
                )
                Text("真实地球总览 · 双指缩放 / 拖动浏览 · 当前为全球低分辨率海岸与国家轮廓层", color = Color(0xFFB9D7E8))
            } else {
            Text("📍 ${DaxinganlingCityMap.NAME} · ${DaxinganlingCityMap.SETTING} · 城区街道 / 住宅 / 商业 / 医疗 / 林业工业", color = Color(0xFFE2D9BE), fontWeight = FontWeight.Bold)
            val localChunkCache = remember { LocalChunkCache(96) }
            LaunchedEffect(px, py, followPlayer, localCanvasSize) {
                if (followPlayer && localCanvasSize.width > 0 && localCanvasSize.height > 0) {
                    val current = localCamera ?: effectiveCamera
                    localCamera = current.copy(centerX = px * 1024.0, centerY = py * 1024.0)
                }
            }
            val localTerrainChunks = remember(effectiveCamera, localCanvasSize) {
                if (localCanvasSize.width <= 0 || localCanvasSize.height <= 0) emptyList()
                else {
                    val visible = effectiveCamera.visibleChunks(localCanvasSize.width.toDouble(), localCanvasSize.height.toDouble(), preloadRadius = 1)
                    localChunkCache.retain(visible.toSet())
                    visible.map { localChunkCache.getOrGenerate(it) }
                }
            }
            // Edge topology is stable for a generated chunk, so compute it when the visible
            // chunk set changes rather than querying the city generator during every Canvas frame.
            val localTerrainEdgeMasks = remember(localTerrainChunks) {
                localTerrainChunks.associate { chunk -> chunk.address to LocalTerrainArt.transitionMasks(chunk) }
            }
            val localTerrainDecals = remember(localTerrainChunks) {
                localTerrainChunks.associate { chunk -> chunk.address to LocalTerrainArt.decals(chunk) }
            }
            val localVegetation = remember(localTerrainChunks) {
                localTerrainChunks.flatMap { LocalTerrainArt.vegetation(it) }
                    .sortedBy { it.second + it.third.offsetY }
            }
            Canvas(
                Modifier.fillMaxWidth().height(300.dp)
                    .border(2.dp, Color(0xFF78927A), RoundedCornerShape(14.dp))
                    .background(Color(0xFF526D4C), RoundedCornerShape(14.dp))
                    .onSizeChanged { measured ->
                        localCanvasSize = measured
                        if (localCamera == null && measured.width > 0 && measured.height > 0) {
                            localCamera = LocalWorldCamera(px * 1024.0, py * 1024.0, minOf(measured.width, measured.height) / 1024.0)
                        }
                    }
                    .pointerInput(effectiveCamera) {
                        detectTransformGestures { centroid, pan, zoom, rotationChange ->
                            followPlayer = false
                            val current = localCamera ?: effectiveCamera
                            val panned = current.panByPixels(pan.x.toDouble(), pan.y.toDouble())
                            val zoomed = panned.zoomAt(zoom.toDouble(), centroid.x.toDouble(), centroid.y.toDouble(), size.width.toDouble(), size.height.toDouble())
                            localCamera = zoomed.rotateAt(rotationChange.toDouble(), centroid.x.toDouble(), centroid.y.toDouble(), size.width.toDouble(), size.height.toDouble())
                        }
                    }
                    .pointerInput(buildMode, wood, scrap, effectiveCamera) {
                        detectTapGestures { tap ->
                            val world = effectiveCamera.screenToWorld(tap.x.toDouble(), tap.y.toDouble(), size.width.toDouble(), size.height.toDouble())
                            placeBuilding((world.xMeters / 1024.0).toFloat(), (world.yMeters / 1024.0).toFloat())
                        }
                    }
            ) {
                val w = size.width
                val h = size.height
                val camera = localCamera ?: LocalWorldCamera(512.0, 512.0, minOf(w, h) / 1024.0)
                val pixelsPerMeter = camera.pixelsPerMeter.toFloat()
                val cameraScaleX = pixelsPerMeter * 1024f / w
                val cameraScaleY = pixelsPerMeter * 1024f / h
                val cameraTranslateX = w / 2f - w / 2f * cameraScaleX + (512.0 - camera.centerX).toFloat() * pixelsPerMeter
                val cameraTranslateY = h / 2f - h / 2f * cameraScaleY + (512.0 - camera.centerY).toFloat() * pixelsPerMeter
                withTransform({
                    rotate(camera.rotationDegrees.toFloat(), pivot = Offset(w / 2f, h / 2f))
                    translate(left = cameraTranslateX, top = cameraTranslateY)
                    scale(cameraScaleX, cameraScaleY, pivot = Offset.Zero)
                }) {
                // The atlas is a render-only layer: tile addresses, collision and saved world
                // coordinates remain the existing 4m metric grid.
                drawRect(Color(0xFF65704F), Offset.Zero, androidx.compose.ui.geometry.Size(w, h))
                localTerrainChunks.forEach { chunk ->
                    chunk.tiles.forEachIndexed { index, tile ->
                        val cellX = index % LocalWorldGrid.CHUNK_SIZE_TILES
                        val cellY = index / LocalWorldGrid.CHUNK_SIZE_TILES
                        val tileX = chunk.address.x * LocalWorldGrid.CHUNK_SIZE_TILES + cellX
                        val tileY = chunk.address.y * LocalWorldGrid.CHUNK_SIZE_TILES + cellY
                        val fallbackColor = when (tile) {
                            LocalTileKind.GRASS -> Color(0xFF65704F)
                            LocalTileKind.DIRT -> Color(0xFF786B50)
                            LocalTileKind.ASPHALT -> Color(0xFF454B4A)
                            LocalTileKind.SIDEWALK -> Color(0xFF9B927B)
                            LocalTileKind.WATER -> Color(0xFF426F83)
                            LocalTileKind.FOREST_FLOOR -> Color(0xFF40563D)
                            LocalTileKind.BUILDING -> Color(0xFF77766B)
                            LocalTileKind.RUBBLE -> Color(0xFF5B5B55)
                        }
                        val tileWorldX = tileX * LocalWorldGrid.TILE_SIZE_METERS.toFloat()
                        val tileWorldY = tileY * LocalWorldGrid.TILE_SIZE_METERS.toFloat()
                        val tileLeft = w * tileWorldX / 1024f
                        val tileWorldCenterX = (tileX + 0.5) * LocalWorldGrid.TILE_SIZE_METERS
                        val tileWorldCenterY = (tileY + 0.5) * LocalWorldGrid.TILE_SIZE_METERS
                        val elevation = LocalWorldElevation.heightMeters(tileWorldCenterX, tileWorldCenterY).toFloat()
                        val slope = LocalWorldElevation.slopeMetersPerMeter(tileWorldCenterX, tileWorldCenterY).toFloat()
                        val tileTop = h * tileWorldY / 1024f - elevation * 0.18f
                        val tileWidth = w * LocalWorldGrid.TILE_SIZE_METERS.toFloat() / 1024f
                        val tileHeight = h * LocalWorldGrid.TILE_SIZE_METERS.toFloat() / 1024f
                        val atlasCell = LocalTerrainArt.atlasCell(tile, tileX, tileY)
                        if (terrainAtlas != null && atlasCell != null) {
                            val sourceCell = LocalTerrainArt.cellSourceRect(atlasCell, terrainAtlas.width, terrainAtlas.height)
                            drawImage(
                                image = terrainAtlas,
                                srcOffset = IntOffset(sourceCell[0], sourceCell[1]),
                                srcSize = IntSize(sourceCell[2], sourceCell[3]),
                                dstOffset = IntOffset(tileLeft.toInt(), tileTop.toInt()),
                                dstSize = IntSize(
                                    kotlin.math.ceil(tileWidth + 0.5f).toInt().coerceAtLeast(1),
                                    kotlin.math.ceil(tileHeight + 0.5f).toInt().coerceAtLeast(1)
                                )
                            )
                        } else {
                            drawRect(
                                fallbackColor,
                                Offset(tileLeft, tileTop),
                                androidx.compose.ui.geometry.Size(tileWidth + 0.5f, tileHeight + 0.5f)
                            )
                        }
                        // Draw narrow transition seams where a neighbouring logical ground kind changes.
                        // This first pass is a deterministic four-way edge overlay; it does not
                        // alter collision or world data and naturally crosses chunk boundaries.
                        val edgeMask = localTerrainEdgeMasks[chunk.address]?.get(index) ?: 0
                        val edgeThickness = minOf(tileWidth, tileHeight).coerceAtLeast(1f) * 0.075f
                        val edgeColor = Color(0xFF2D3028).copy(alpha = 0.24f)
                        if ((edgeMask and 1) != 0) {
                            drawRect(edgeColor, Offset(tileLeft, tileTop), androidx.compose.ui.geometry.Size(tileWidth, edgeThickness))
                        }
                        if ((edgeMask and 2) != 0) {
                            drawRect(edgeColor, Offset(tileLeft + tileWidth - edgeThickness, tileTop), androidx.compose.ui.geometry.Size(edgeThickness, tileHeight))
                        }
                        if ((edgeMask and 4) != 0) {
                            drawRect(edgeColor, Offset(tileLeft, tileTop + tileHeight - edgeThickness), androidx.compose.ui.geometry.Size(tileWidth, edgeThickness))
                        }
                        if ((edgeMask and 8) != 0) {
                            drawRect(edgeColor, Offset(tileLeft, tileTop), androidx.compose.ui.geometry.Size(edgeThickness, tileHeight))
                        }
                        // Diagonal transitions fill the corner gaps left by straight edge strips.
                        val cornerSize = edgeThickness * 1.35f
                        if ((edgeMask and 16) != 0) {
                            drawRect(edgeColor, Offset(tileLeft, tileTop), androidx.compose.ui.geometry.Size(cornerSize, cornerSize))
                        }
                        if ((edgeMask and 32) != 0) {
                            drawRect(edgeColor, Offset(tileLeft + tileWidth - cornerSize, tileTop), androidx.compose.ui.geometry.Size(cornerSize, cornerSize))
                        }
                        if ((edgeMask and 64) != 0) {
                            drawRect(edgeColor, Offset(tileLeft + tileWidth - cornerSize, tileTop + tileHeight - cornerSize), androidx.compose.ui.geometry.Size(cornerSize, cornerSize))
                        }
                        if ((edgeMask and 128) != 0) {
                            drawRect(edgeColor, Offset(tileLeft, tileTop + tileHeight - cornerSize), androidx.compose.ui.geometry.Size(cornerSize, cornerSize))
                        }
                        // Render-only detail: decals never affect collision, simulation, or saves.
                        localTerrainDecals[chunk.address]?.get(index)?.let { decal ->
                            val center = Offset(tileLeft + tileWidth * decal.offsetX, tileTop + tileHeight * decal.offsetY)
                            val detail = minOf(tileWidth, tileHeight) * 0.16f * decal.scale
                            val color = when (decal.kind) {
                                LocalTerrainDecalKind.LEAF -> Color(0xFFB18A4F).copy(alpha = 0.68f)
                                LocalTerrainDecalKind.NEEDLE -> Color(0xFF263E2B).copy(alpha = 0.78f)
                                LocalTerrainDecalKind.PEBBLE -> Color(0xFFB1A58A).copy(alpha = 0.72f)
                                LocalTerrainDecalKind.CRACK -> Color(0xFF242A29).copy(alpha = 0.58f)
                                LocalTerrainDecalKind.RUBBLE_CHIP -> Color(0xFFC0B7A2).copy(alpha = 0.7f)
                            }
                            rotate(decal.rotationDegrees, pivot = center) {
                                when (decal.kind) {
                                    LocalTerrainDecalKind.LEAF, LocalTerrainDecalKind.PEBBLE, LocalTerrainDecalKind.RUBBLE_CHIP -> drawOval(color, Offset(center.x - detail, center.y - detail * 0.42f), androidx.compose.ui.geometry.Size(detail * 2f, detail * 0.84f))
                                    LocalTerrainDecalKind.NEEDLE, LocalTerrainDecalKind.CRACK -> {
                                        drawLine(color, center + Offset(-detail, detail * 0.35f), center + Offset(detail, -detail * 0.35f), strokeWidth = (detail * 0.16f).coerceAtLeast(0.6f))
                                        if (decal.kind == LocalTerrainDecalKind.CRACK) drawLine(color, center, center + Offset(detail * 0.35f, detail * 0.8f), strokeWidth = (detail * 0.1f).coerceAtLeast(0.5f))
                                    }
                                }
                            }
                        }
                        // Keep a restrained elevation cue without washing out the hand-painted texture.
                        val terrainShade = (slope.coerceAtMost(1f) * 0.045f).coerceIn(0f, 0.045f)
                        if (terrainShade > 0f) {
                            drawRect(
                                Color.Black.copy(alpha = terrainShade),
                                Offset(tileLeft, tileTop),
                                androidx.compose.ui.geometry.Size(tileWidth + 0.5f, tileHeight + 0.5f)
                            )
                        }
                    }
                }
                // Render-only forest layer. Plants are not collision entities or harvestables yet.
                localVegetation.forEach { (tileX, tileY, plant) ->
                    val tileLeft = w * tileX * LocalWorldGrid.TILE_SIZE_METERS.toFloat() / 1024f
                    val tileTop = h * tileY * LocalWorldGrid.TILE_SIZE_METERS.toFloat() / 1024f
                    val tileWidth = w * LocalWorldGrid.TILE_SIZE_METERS.toFloat() / 1024f
                    val tileHeight = h * LocalWorldGrid.TILE_SIZE_METERS.toFloat() / 1024f
                    val center = Offset(tileLeft + tileWidth * plant.offsetX, tileTop + tileHeight * plant.offsetY)
                    val elevation = LocalWorldElevation.heightMeters(
                        (tileX + plant.offsetX) * LocalWorldGrid.TILE_SIZE_METERS,
                        (tileY + plant.offsetY) * LocalWorldGrid.TILE_SIZE_METERS
                    ).toFloat()
                    val ground = center.copy(y = center.y - elevation * 0.18f)
                    val radius = minOf(tileWidth, tileHeight) * 0.27f * plant.scale
                    when (plant.kind) {
                        LocalVegetationKind.PINE -> {
                            drawOval(Color(0x550E160E), Offset(ground.x - radius * 0.62f, ground.y - radius * 0.1f), androidx.compose.ui.geometry.Size(radius * 1.24f, radius * 0.5f))
                            drawLine(Color(0xFF59432D), ground, Offset(ground.x, ground.y - radius * 1.65f), strokeWidth = (radius * 0.18f).coerceAtLeast(1f))
                            rotate(plant.rotationDegrees, pivot = ground) {
                                val top = ground.y - radius * 2.0f
                                repeat(3) { layer ->
                                    val y = top + layer * radius * 0.48f
                                    val half = radius * (0.34f + layer * 0.22f)
                                    val path = Path().apply {
                                        moveTo(ground.x, y)
                                        lineTo(ground.x - half, y + radius * 0.78f)
                                        lineTo(ground.x + half, y + radius * 0.78f)
                                        close()
                                    }
                                    drawPath(path, listOf(Color(0xFF355A3A), Color(0xFF294A32), Color(0xFF426B3E))[layer])
                                }
                            }
                        }
                        LocalVegetationKind.BROADLEAF -> {
                            drawOval(Color(0x550E160E), Offset(ground.x - radius * 0.8f, ground.y - radius * 0.12f), androidx.compose.ui.geometry.Size(radius * 1.6f, radius * 0.58f))
                            drawLine(Color(0xFF65482F), ground, Offset(ground.x, ground.y - radius * 1.15f), strokeWidth = (radius * 0.24f).coerceAtLeast(1f))
                            rotate(plant.rotationDegrees, pivot = ground) {
                                drawCircle(Color(0xFF526C38), radius * 0.86f, Offset(ground.x - radius * 0.38f, ground.y - radius * 1.1f))
                                drawCircle(Color(0xFF6D8545), radius * 0.8f, Offset(ground.x + radius * 0.36f, ground.y - radius * 1.08f))
                                drawCircle(Color(0xFF849451), radius * 0.55f, Offset(ground.x, ground.y - radius * 1.48f))
                            }
                        }
                        LocalVegetationKind.DEAD_TREE -> {
                            drawOval(Color(0x440E160E), Offset(ground.x - radius * 0.48f, ground.y - radius * 0.08f), androidx.compose.ui.geometry.Size(radius * 0.96f, radius * 0.42f))
                            drawLine(Color(0xFF604936), ground, Offset(ground.x + radius * 0.08f, ground.y - radius * 1.55f), strokeWidth = (radius * 0.2f).coerceAtLeast(1f))
                            drawLine(Color(0xFF604936), Offset(ground.x, ground.y - radius * 0.72f), Offset(ground.x - radius * 0.5f, ground.y - radius * 1.08f), strokeWidth = (radius * 0.13f).coerceAtLeast(1f))
                            drawLine(Color(0xFF604936), Offset(ground.x + radius * 0.04f, ground.y - radius * 1.0f), Offset(ground.x + radius * 0.46f, ground.y - radius * 1.3f), strokeWidth = (radius * 0.13f).coerceAtLeast(1f))
                        }
                        LocalVegetationKind.BUSH -> {
                            drawOval(Color(0x440E160E), Offset(ground.x - radius * 0.8f, ground.y - radius * 0.18f), androidx.compose.ui.geometry.Size(radius * 1.6f, radius * 0.55f))
                            drawCircle(Color(0xFF304D30), radius * 0.65f, Offset(ground.x - radius * 0.35f, ground.y - radius * 0.38f))
                            drawCircle(Color(0xFF4F713C), radius * 0.62f, Offset(ground.x + radius * 0.3f, ground.y - radius * 0.42f))
                        }
                    }
                }
                DaxinganlingCityMap.districts.forEachIndexed { index, district ->
                    val tint = if (index % 2 == 0) Color(0xFF74785A) else Color(0xFF6D7657)
                    drawRoundRect(
                        tint.copy(alpha = 0.42f),
                        Offset(w * district.x, h * district.y),
                        androidx.compose.ui.geometry.Size(w * district.width, h * district.height),
                        androidx.compose.ui.geometry.CornerRadius(9f)
                    )
                }
                // Small grass scars and concrete yards keep the blocks from reading as flat color panels.
                for (i in 0 until 46) {
                    val x = w * (((i * 37) % 97) / 100f)
                    val y = h * (((i * 53 + 11) % 97) / 100f)
                    drawCircle(Color(0xFF879064).copy(alpha = 0.28f), 1.5f + (i % 3), Offset(x, y))
                }
                DaxinganlingCityMap.roads.forEach { road ->
                    val points = road.points.map { Offset(w * it.first, h * it.second) }
                    val roadPath = Path().apply {
                        moveTo(points.first().x, points.first().y)
                        points.drop(1).forEach { lineTo(it.x, it.y) }
                    }
                    val roadWidth = when (road.kind) {
                        DaxinganlingCityMap.RoadKind.ARTERIAL -> h * 0.052f
                        DaxinganlingCityMap.RoadKind.STREET -> h * 0.034f
                        DaxinganlingCityMap.RoadKind.SERVICE -> h * 0.022f
                    }
                    drawPath(roadPath, Color(0xFF9B927B), style = androidx.compose.ui.graphics.drawscope.Stroke(roadWidth + 4f))
                    drawPath(roadPath, Color(0xFF454B4A), style = androidx.compose.ui.graphics.drawscope.Stroke(roadWidth))
                    if (road.kind == DaxinganlingCityMap.RoadKind.ARTERIAL) {
                        points.zipWithNext().forEach { (a, b) ->
                            val dx = b.x - a.x
                            val dy = b.y - a.y
                            repeat(4) { dash ->
                                val t = (dash + 0.25f) / 4.5f
                                val t2 = t + 0.075f
                                drawLine(
                                    Color(0xFFB9B39B).copy(alpha = 0.72f),
                                    Offset(a.x + dx * t, a.y + dy * t),
                                    Offset(a.x + dx * t2, a.y + dy * t2),
                                    1.4f
                                )
                            }
                        }
                    }
                }
                // Building footprints: damage remains visible after ten years, but the city is not swallowed by forest.
                DaxinganlingCityMap.buildings.filter { it.kind != DaxinganlingCityMap.BuildingKind.SHELTER }.forEach { building ->
                    val bw = w * building.width
                    val bh = h * building.height
                    val left = w * building.x - bw / 2f
                    val groundTop = h * building.y - bh / 2f
                    val buildingElevation = LocalWorldElevation.heightMeters(building.x * 1024.0, building.y * 1024.0).toFloat()
                    val wallHeight = (13f + buildingElevation * 0.62f).coerceIn(13f, 25f)
                    val top = groundTop - wallHeight
                    val shell = when (building.kind) {
                        DaxinganlingCityMap.BuildingKind.RESIDENTIAL -> Color(0xFF9A8D78)
                        DaxinganlingCityMap.BuildingKind.SHOP -> Color(0xFFB18B67)
                        DaxinganlingCityMap.BuildingKind.PUBLIC -> Color(0xFF9A9D8C)
                        DaxinganlingCityMap.BuildingKind.INDUSTRIAL -> Color(0xFF777C76)
                        DaxinganlingCityMap.BuildingKind.RUIN -> Color(0xFF5B5B55)
                        DaxinganlingCityMap.BuildingKind.SHELTER -> Color(0xFF8D7658)
                    }
                    drawRoundRect(Color(0x55302720), Offset(left + 4f, groundTop + 3f), androidx.compose.ui.geometry.Size(bw + wallHeight * 0.35f, bh), androidx.compose.ui.geometry.CornerRadius(3f))
                    val rightWall = Path().apply {
                        moveTo(left + bw, top + 3f)
                        lineTo(left + bw + wallHeight * 0.35f, groundTop + 3f)
                        lineTo(left + bw + wallHeight * 0.35f, groundTop + bh)
                        lineTo(left + bw, top + bh + 3f)
                        close()
                    }
                    drawPath(rightWall, Color(0xFF414A43))
                    drawRoundRect(shell.copy(red = (shell.red * 0.78f), green = (shell.green * 0.78f), blue = (shell.blue * 0.78f)), Offset(left, top + wallHeight * 0.42f), androidx.compose.ui.geometry.Size(bw, bh), androidx.compose.ui.geometry.CornerRadius(3f))
                    drawRoundRect(shell, Offset(left, top), androidx.compose.ui.geometry.Size(bw, bh), androidx.compose.ui.geometry.CornerRadius(3f))
                    val roof = if (building.damage > 0.72f) Color(0xFF4E514D) else Color(0xFF555D5A)
                    drawRoundRect(roof, Offset(left + 2f, top + 2f), androidx.compose.ui.geometry.Size(bw - 4f, bh - 4f), androidx.compose.ui.geometry.CornerRadius(2f))
                    if (building.damage < 0.78f) {
                        drawLine(Color(0xFFB6A78B), Offset(left + 5f, top + bh * 0.35f), Offset(left + bw - 5f, top + bh * 0.35f), 1.2f)
                        drawLine(Color(0xFFB6A78B), Offset(left + 5f, top + bh * 0.68f), Offset(left + bw - 5f, top + bh * 0.68f), 1.2f)
                    } else {
                        drawLine(Color(0xFF2E3431), Offset(left + bw * 0.18f, top + bh * 0.18f), Offset(left + bw * 0.78f, top + bh * 0.78f), 2f)
                        drawLine(Color(0xFF2E3431), Offset(left + bw * 0.78f, top + bh * 0.18f), Offset(left + bw * 0.42f, top + bh * 0.63f), 1.5f)
                    }
                    drawRect(Color(0xFF2B302E), Offset(left + bw * 0.42f, top + bh - 5f), androidx.compose.ui.geometry.Size(bw * 0.16f, 5f))
                    if (building.damage > 0.82f) {
                        drawCircle(Color(0xFF77766B), 2.5f, Offset(left - 2f, top + bh + 2f))
                        drawCircle(Color(0xFF77766B), 3f, Offset(left + bw + 3f, top + bh - 1f))
                    }
                    val doorState = survivalState.doorStates[building.id] ?: DoorRuntimeState()
                    val doorColor = when {
                        doorState.isBroken -> Color(0xFFE45D4D)
                        doorState.isOpen -> Color(0xFF8ED081)
                        else -> Color(0xFFE4C77A)
                    }
                    val doorWidth = (bw * 0.18f).coerceIn(5f, 13f)
                    drawRoundRect(doorColor, Offset(w * building.x - doorWidth / 2f, top + bh - 5f),
                        androidx.compose.ui.geometry.Size(doorWidth, 5f), androidx.compose.ui.geometry.CornerRadius(1f))
                    if (survivalState.selectedBuildingId == building.id) {
                        drawRoundRect(Color(0xFFFFD36E), Offset(left - 2f, top - 2f),
                            androidx.compose.ui.geometry.Size(bw + 4f, bh + 4f),
                            androidx.compose.ui.geometry.CornerRadius(4f),
                            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2f))
                    }
                }
                // Abandoned vehicles and edge-of-town conifers give the map its northern forest-city character.
                DaxinganlingCityMap.wrecks.forEachIndexed { index, point ->
                    val x = w * point.first
                    val y = h * point.second
                    drawRoundRect(Color(0xFF252B2C), Offset(x - 8f, y - 4f), androidx.compose.ui.geometry.Size(17f, 9f), androidx.compose.ui.geometry.CornerRadius(3f))
                    drawRoundRect(if (index % 2 == 0) Color(0xFF7C6552) else Color(0xFF65716B), Offset(x - 6f, y - 3f), androidx.compose.ui.geometry.Size(13f, 6f), androidx.compose.ui.geometry.CornerRadius(2f))
                    drawLine(Color(0xFF353B3A), Offset(x - 3f, y - 3f), Offset(x + 3f, y + 3f), 1.2f)
                }
                DaxinganlingCityMap.forestBelts.forEachIndexed { index, point ->
                    val x = w * point.first
                    val y = h * point.second
                    drawCircle(Color(0x5530221B), 10f, Offset(x + 2f, y + 5f))
                    drawCircle(if (index % 2 == 0) Color(0xFF294B38) else Color(0xFF35583D), 10f, Offset(x, y))
                    drawCircle(Color(0xFF65814B), 5f, Offset(x - 3f, y - 4f))
                }
                // Forest edge clusters and scattered harvestable-looking stones frame the settlement.
                val trees = survivalState.resourceNodes.filter { it.kind == SurvivalResourceKind.TREE }
                trees.forEachIndexed { index, node ->
                    val tx = node.x; val ty = node.y
                    if (true) {
                        val x = w * tx; val y = h * ty
                        val crown = if (index % 3 == 0) Color(0xFF31583D) else Color(0xFF3C6541)
                        val treeHeight = LocalWorldElevation.heightMeters(tx * 1024.0, ty * 1024.0).toFloat()
                        val crownLift = 13f + treeHeight * 0.28f
                        drawOval(Color(0x5530221B), Offset(x - 12f, y + 8f), androidx.compose.ui.geometry.Size(25f, 12f))
                        drawRoundRect(Color(0xFF604A32), Offset(x - 3f, y - 1f - crownLift * 0.35f), androidx.compose.ui.geometry.Size(6f, crownLift * 0.75f), androidx.compose.ui.geometry.CornerRadius(2f))
                        drawCircle(crown, 17f + treeHeight * 0.12f, Offset(x, y - crownLift))
                        drawCircle(if (index % 2 == 0) Color(0xFF668B50) else Color(0xFF527B49), 10f + treeHeight * 0.06f, Offset(x - 5f, y - crownLift - 6f))
                        drawCircle(Color(0xFF9BAE62), 2.5f, Offset(x + 5f, y - crownLift - 8f))
                    }
                }
                survivalState.resourceNodes.filter { it.kind == SurvivalResourceKind.ROCK }.forEach { node ->
                    val rx = node.x; val ry = node.y
                    if (true) {
                        val x = w * rx; val y = h * ry
                        drawOval(Color(0x5530221B), Offset(x - 10f, y - 4f), androidx.compose.ui.geometry.Size(22f, 13f))
                        drawRoundRect(Color(0xFF8B9180), Offset(x - 9f, y - 9f), androidx.compose.ui.geometry.Size(18f, 13f), androidx.compose.ui.geometry.CornerRadius(5f))
                        drawRoundRect(Color(0xFFB3B49A), Offset(x - 5f, y - 8f), androidx.compose.ui.geometry.Size(7f, 4f), androidx.compose.ui.geometry.CornerRadius(2f))
                    }
                }
                // Draw transparent sprites inside their target box without distorting their native aspect ratio.
                fun sprite(file: String, cx: Float, cy: Float, width: Float, height: Float) {
                    val bitmap = buildingSprites[file] ?: return
                    val scale = minOf(width / bitmap.width, height / bitmap.height)
                    val drawW = bitmap.width * scale
                    val drawH = bitmap.height * scale
                    drawImage(
                        image = bitmap,
                        dstOffset = IntOffset((w * cx - drawW / 2f).toInt(), (h * cy - drawH / 2f).toInt()),
                        dstSize = IntSize(drawW.toInt().coerceAtLeast(1), drawH.toInt().coerceAtLeast(1))
                    )
                }
                // Main safehouse uses the full illustrated command-post sprite.
                sprite("buildings_and_turrets_006.png", 0.5f, 0.49f, w * 0.34f, h * 0.31f)
                drawRoundRect(Color(0xFF392B25), Offset(w * 0.40f, h * 0.265f), androidx.compose.ui.geometry.Size(w * 0.20f, 7f), androidx.compose.ui.geometry.CornerRadius(4f))
                drawRoundRect(if (baseHp > 50) Color(0xFF8ED081) else Color(0xFFE56B5B), Offset(w * 0.40f, h * 0.265f), androidx.compose.ui.geometry.Size(w * 0.20f * baseHp / 100f, 7f), androidx.compose.ui.geometry.CornerRadius(4f))
                fun levelMarker(cx: Float, cy: Float, level: Int, halfWidth: Float) {
                    if (level <= 0) return
                    drawCircle(Color(0xFFFFE8A0), 2.5f + level, Offset(w * cx + halfWidth, h * cy - 20f))
                    if (level > 1) drawCircle(Color(0xFF8ED081), 3f, Offset(w * cx - halfWidth, h * cy - 20f))
                }
                // No dedicated dormitory sprite exists in this pack: use a compact cabin illustration instead of a warehouse texture.
                if (dormLevel > 0) {
                    val x = w * 0.22f; val y = h * 0.22f
                    drawRoundRect(Color(0xFFB88958), Offset(x - 27f, y - 13f), androidx.compose.ui.geometry.Size(54f, 36f), androidx.compose.ui.geometry.CornerRadius(5f))
                    val roof = Path().apply { moveTo(x - 33f, y - 13f); lineTo(x, y - 37f); lineTo(x + 33f, y - 13f); close() }
                    drawPath(roof, Color(0xFF704B39))
                    drawRoundRect(Color(0xFF503B32), Offset(x - 6f, y + 2f), androidx.compose.ui.geometry.Size(12f, 21f), androidx.compose.ui.geometry.CornerRadius(3f))
                    drawRoundRect(Color(0xFFFFD98A), Offset(x - 22f, y - 4f), androidx.compose.ui.geometry.Size(10f, 10f), androidx.compose.ui.geometry.CornerRadius(2f))
                    levelMarker(0.22f, 0.22f, dormLevel, 29f)
                }
                // The barn sprite belongs to the farm; crop rows remain visible in front of it.
                if (farmLevel > 0) {
                    sprite("buildings_and_turrets_010.png", 0.78f, 0.22f, w * 0.20f, h * 0.20f)
                    repeat(3) { n -> drawLine(Color(0xFF9ACB78), Offset(w * 0.78f - 18f + n * 18f, h * 0.22f + 23f), Offset(w * 0.78f - 18f + n * 18f, h * 0.22f + 34f), 3f) }
                    levelMarker(0.78f, 0.22f, farmLevel, 30f)
                }
                // Crop atlas: each row is a crop species; columns 1/2/3 are seedling, growing, and mature.
                if (farmLevel > 0) {
                    val tileW = w * 0.105f
                    val tileH = h * 0.105f
                    farmPlots.forEachIndexed { index, plot ->
                        val column = index % 3
                        val row = index / 3
                        val cx = 0.65f + column * 0.13f
                        val cy = 0.37f + row * 0.13f
                        val left = w * cx - tileW / 2f
                        val top = h * cy - tileH / 2f
                        drawRoundRect(Color(0xFF76543A), Offset(left, top + tileH * 0.54f), androidx.compose.ui.geometry.Size(tileW, tileH * 0.42f), androidx.compose.ui.geometry.CornerRadius(5f))
                        if (plot.stage != CropStage.EMPTY) {
                            val stageScale = when (plot.stage) {
                                CropStage.EMPTY -> 0f
                                CropStage.GROWING -> if (plot.growthDays <= 1) 0.62f else 0.82f
                                CropStage.MATURE -> 1f
                            }
                            val variantScale = if (plot.variant == CropVariant.GIANT) 1.18f else 1f
                            val drawW = tileW * stageScale * variantScale
                            val drawH = tileH * stageScale * variantScale
                            val drawLeft = w * cx - drawW / 2f
                            val drawTop = h * cy - drawH / 2f
                            cropSpeciesAtlas?.let { atlas ->
                                val speciesIndex = plot.cropType.ordinal
                                // The uploaded atlas has 18 rows; the newer soybean crop uses a small vector fallback.
                                val stageColumn = when {
                                    plot.stage == CropStage.MATURE -> 3
                                    plot.growthDays <= 0 -> 1
                                    else -> 2
                                }
                                if (speciesIndex < atlas.height / 32) {
                                    drawImage(
                                        image = atlas,
                                        srcOffset = IntOffset(stageColumn * 32, speciesIndex * 32),
                                        srcSize = IntSize(32, 32),
                                        dstOffset = IntOffset(drawLeft.toInt(), drawTop.toInt()),
                                        dstSize = IntSize(drawW.toInt(), drawH.toInt())
                                    )
                                } else {
                                    val stemX = w * cx
                                    val stemTop = drawTop + drawH * 0.28f
                                    val stemBottom = drawTop + drawH * 0.88f
                                    drawLine(Color(0xFF4F8B43), Offset(stemX, stemTop), Offset(stemX, stemBottom), drawW * 0.07f)
                                    drawCircle(Color(0xFF79B85A), drawW * 0.19f, Offset(stemX - drawW * 0.19f, stemTop + drawH * 0.16f))
                                    drawCircle(Color(0xFF8BCB68), drawW * 0.18f, Offset(stemX + drawW * 0.20f, stemTop + drawH * 0.30f))
                                    drawCircle(Color(0xFF6FA94F), drawW * 0.16f, Offset(stemX - drawW * 0.14f, stemTop + drawH * 0.48f))
                                    val podColor = if (plot.stage == CropStage.MATURE) Color(0xFF9CBF54) else Color(0xFF78A94A)
                                    drawCircle(podColor, drawW * 0.10f, Offset(stemX + drawW * 0.12f, stemTop + drawH * 0.57f))
                                    drawCircle(podColor, drawW * 0.10f, Offset(stemX + drawW * 0.25f, stemTop + drawH * 0.70f))
                                }
                            }
                            if (plot.variant == CropVariant.MUTANT) {
                                drawCircle(Color(0xFFB58BFF), 4f, Offset(w * cx + tileW * 0.34f, h * cy - tileH * 0.34f))
                            }
                        }
                    }
                }
                if (workshopLevel > 0) {
                    sprite("buildings_and_turrets_011.png", 0.22f, 0.84f, w * 0.19f, h * 0.17f)
                    levelMarker(0.22f, 0.84f, workshopLevel, 28f)
                }
                // The asset pack has no kitchen/canteen sprite, so keep this facility distinct with a small cookhouse drawing.
                if (cafeteriaLevel > 0) {
                    val x = w * 0.78f; val y = h * 0.84f
                    drawRoundRect(Color(0xFFD6B47C), Offset(x - 27f, y - 12f), androidx.compose.ui.geometry.Size(54f, 31f), androidx.compose.ui.geometry.CornerRadius(4f))
                    val roof = Path().apply { moveTo(x - 32f, y - 12f); lineTo(x, y - 34f); lineTo(x + 32f, y - 12f); close() }
                    drawPath(roof, Color(0xFF985C43))
                    drawRoundRect(Color(0xFF704B39), Offset(x - 8f, y + 1f), androidx.compose.ui.geometry.Size(16f, 18f), androidx.compose.ui.geometry.CornerRadius(2f))
                    drawRoundRect(Color(0xFF9A9A8A), Offset(x + 16f, y - 35f), androidx.compose.ui.geometry.Size(8f, 22f), androidx.compose.ui.geometry.CornerRadius(2f))
                    drawCircle(Color(0xFFFFC857), 4f, Offset(x + 20f, y - 39f))
                    levelMarker(0.78f, 0.84f, cafeteriaLevel, 29f)
                }
                // Shared stockpile pickup point for kitchen ingredient runs.
                drawRoundRect(Color(0xFF795B3D), Offset(w * 0.50f - 10f, h * 0.70f - 7f), androidx.compose.ui.geometry.Size(20f, 14f), androidx.compose.ui.geometry.CornerRadius(2f))
                drawLine(Color(0xFFE8C58A), Offset(w * 0.50f - 7f, h * 0.70f - 4f), Offset(w * 0.50f + 7f, h * 0.70f + 4f), 1.5f)
                drawLine(Color(0xFFE8C58A), Offset(w * 0.50f + 7f, h * 0.70f - 4f), Offset(w * 0.50f - 7f, h * 0.70f + 4f), 1.5f)
                // Residents render at their simulated, smoothly moving positions.
                npcConstruction?.let { site ->
                    val sx = w * site.x; val sy = h * site.y
                    drawRoundRect(Color(0xFF8A7658), Offset(sx - 17f, sy - 7f), androidx.compose.ui.geometry.Size(34f, 18f), androidx.compose.ui.geometry.CornerRadius(3f))
                    drawRoundRect(Color(0xFF4B4034), Offset(sx - 13f, sy - 11f), androidx.compose.ui.geometry.Size(26f, 5f), androidx.compose.ui.geometry.CornerRadius(2f))
                    drawRoundRect(Color(0xFF26352C), Offset(sx - 17f, sy - 19f), androidx.compose.ui.geometry.Size(34f, 3f), androidx.compose.ui.geometry.CornerRadius(2f))
                    drawRoundRect(Color(0xFF8ED081), Offset(sx - 17f, sy - 19f), androidx.compose.ui.geometry.Size(34f * site.progress, 3f), androidx.compose.ui.geometry.CornerRadius(2f))
                }
                residents.forEachIndexed { index, resident ->
                    val rx = resident.x
                    val ry = resident.y
                    val bob = when (resident.action) {
                        ResidentAction.WALK, ResidentAction.HAUL -> if ((elapsed + index) % 2 == 0) -2.5f else 2.5f
                        ResidentAction.FARM, ResidentAction.FARM_PLANT, ResidentAction.FARM_WATER,
                        ResidentAction.FARM_HARVEST, ResidentAction.CRAFT, ResidentAction.COOK, ResidentAction.BUILD ->
                            if ((elapsed + index) % 4 < 2) -1.2f else 1.2f
                        ResidentAction.REST, ResidentAction.INJURED -> 0f
                        else -> if ((elapsed + index) % 2 == 0) 0f else 1f
                    }
                    val farmPose = resident.action in setOf(
                        ResidentAction.FARM_PLANT, ResidentAction.FARM_WATER, ResidentAction.FARM_HARVEST
                    )
                    val homebound = resident.action == ResidentAction.REST || resident.action == ResidentAction.INJURED
                    val actionPose = when (resident.action) {
                        ResidentAction.INJURED -> 7
                        ResidentAction.REST -> 6
                        ResidentAction.BUILD -> 5
                        ResidentAction.FARM, ResidentAction.FARM_PLANT,
                        ResidentAction.FARM_WATER, ResidentAction.FARM_HARVEST -> 2
                        ResidentAction.CRAFT -> 3
                        ResidentAction.COOK -> 4
                        ResidentAction.WALK, ResidentAction.HAUL -> 1
                        ResidentAction.IDLE -> 0
                    }
                    val coat = when (resident.id % 6) {
                        0 -> Color(0xFFE8E8DC); 1 -> Color(0xFF657D68); 2 -> Color(0xFF536C8C)
                        3 -> Color(0xFFD6A66D); 4 -> Color(0xFF9B789E); else -> Color(0xFFB87970)
                    }
                    val hair = when (resident.id % 6) {
                        0 -> Color(0xFFB8C9D8); 1 -> Color(0xFF5B493E); 2 -> Color(0xFF34303A)
                        3 -> Color(0xFF9A6245); 4 -> Color(0xFF3B3548); else -> Color(0xFFCEB77B)
                    }
                    val phase = if (actionPose in 2..5) if (elapsed % 4 < 2) -0.7f else 0.7f else if (elapsed % 2 == 0) -0.45f else 0.45f
                    if (resident.id == selectedResidentId) drawCircle(Color(0xFFFFD36E), 22f, Offset(w * rx, h * ry - 8f + bob), style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.5f))
                    // Keep featured residents paired with their own named sprite.
                    // In particular, 喵闹 must use miaonao.png and 库梨 must use kuli.png.
                    val residentFile = when (resident.name) {
                        "林芽" -> "linya.png"
                        "周砚" -> "zhouyan.png"
                        "许照" -> "xuzhao.png"
                        "白露" -> "bailu.png"
                        "库梨" -> "kuli.png"
                        "喵闹" -> "miaonao.png"
                        "橘枇缇" -> "jupiti.png"
                        else -> null
                    }
                    val roleFile = when (resident.role) { 0 -> "doctor_01.png"; 1 -> "engineer_01.png"; else -> "guard_01.png" }
                    val portrait = if (resident.name == "橘枇缇") {
                        // Select the dedicated pose asset from the resident's live simulation action.
                        // These are authored pose variants; directional frame-sheet playback is a later step.
                        val jupitiPose = when (resident.action) {
                            ResidentAction.WALK, ResidentAction.HAUL -> "jupiti_walk.png"
                            ResidentAction.REST, ResidentAction.INJURED -> "jupiti_idle.png"
                            else -> "jupiti.png"
                        }
                        residentSprites[jupitiPose] ?: residentSprites["jupiti.png"]
                    } else {
                        residentFile?.let { residentSprites[it] } ?: roleSprites[roleFile]
                    }
                    if (portrait != null) {
                        // The named resident portrait stays identity-stable while its size and
                        // foot-anchored bob react to the same simulation action state.
                        val portraitHeight = when (resident.action) {
                            ResidentAction.WALK, ResidentAction.HAUL -> if ((elapsed + index) % 2 == 0) 64 else 61
                            ResidentAction.FARM, ResidentAction.CRAFT, ResidentAction.COOK, ResidentAction.BUILD -> if ((elapsed + index) % 4 < 2) 64 else 61
                            ResidentAction.REST -> 59
                            ResidentAction.INJURED -> 57
                            else -> 62
                        }
                        val jupitiWalkPulse = resident.name == "橘枇缇" &&
                            (resident.action == ResidentAction.WALK || resident.action == ResidentAction.HAUL)
                        val animatedHeight = if (jupitiWalkPulse && (elapsed + index) % 2 == 0) portraitHeight + 3 else portraitHeight
                        val portraitWidth = (portrait.width.toFloat() / portrait.height * animatedHeight).toInt().coerceAtLeast(24)
                        drawImage(
                            image = portrait,
                            dstOffset = IntOffset((w * rx - portraitWidth / 2f).toInt(), (h * ry + bob - animatedHeight + 12f).toInt()),
                            dstSize = IntSize(portraitWidth, animatedHeight)
                        )
                        if (farmPose) {
                            val toolX = w * rx + 18f
                            val toolY = h * ry - 25f + bob
                            when (resident.action) {
                                ResidentAction.FARM_PLANT -> {
                                    drawCircle(Color(0xFF9B7048), 3.5f, Offset(toolX, toolY + 8f))
                                    drawCircle(Color(0xFF83B85B), 4f, Offset(toolX + 5f, toolY + 1f))
                                }
                                ResidentAction.FARM_WATER -> {
                                    drawLine(Color(0xFF78C9E8), Offset(toolX - 2f, toolY - 4f), Offset(toolX + 5f, toolY + 7f), 3f)
                                    drawCircle(Color(0xFF9DE4FF), 2.5f, Offset(toolX + 8f, toolY + 8f))
                                    drawCircle(Color(0xFF9DE4FF), 2f, Offset(toolX + 12f, toolY + 3f))
                                }
                                ResidentAction.FARM_HARVEST -> {
                                    drawLine(Color(0xFFD7DCE0), Offset(toolX - 2f, toolY - 4f), Offset(toolX + 8f, toolY + 7f), 3f)
                                    drawLine(Color(0xFF9AB36A), Offset(toolX + 5f, toolY + 2f), Offset(toolX + 12f, toolY - 3f), 3f)
                                }
                                else -> Unit
                            }
                        }
                        // Small role/status markers keep the sprite readable without covering its face.
                        val markerColor = when (resident.role) {
                            0 -> Color(0xFF75BCE5)
                            1 -> Color(0xFFE6B45F)
                            else -> Color(0xFFE47C72)
                        }
                        drawCircle(markerColor, 5.5f, Offset(w * rx + portraitWidth / 2f * resident.facing - 2f, h * ry - 48f + bob))
                        if (resident.hp < 40) drawCircle(Color(0xFFE56B5B), 4f, Offset(w * rx - portraitWidth / 2f * resident.facing + 2f, h * ry - 48f + bob))
                        // Activity badge: a tiny readable cue for what each survivor is doing.
                        if (!homebound && resident.hp >= 40) {
                            val bx = w * rx + portraitWidth / 2f * resident.facing - 1f
                            val by = h * ry - 37f + bob
                            drawCircle(Color(0xEE26352C), 7f, Offset(bx, by))
                            when (actionPose) {
                                2 -> {
                                    drawLine(Color(0xFF9ACB78), Offset(bx, by + 3f), Offset(bx, by - 3f), 2f)
                                    drawLine(Color(0xFF9ACB78), Offset(bx, by - 1f), Offset(bx - 3f, by - 4f), 1.7f)
                                    drawLine(Color(0xFF9ACB78), Offset(bx, by - 1f), Offset(bx + 3f, by - 4f), 1.7f)
                                }
                                3, 5 -> {
                                    drawLine(Color(0xFFE6B45F), Offset(bx - 3f, by - 3f), Offset(bx + 3f, by + 3f), 2f)
                                    drawLine(Color(0xFFE6B45F), Offset(bx + 1f, by - 4f), Offset(bx + 4f, by - 1f), 2f)
                                }
                                4 -> {
                                    drawCircle(Color(0xFFFFD36E), 2.5f, Offset(bx, by))
                                    drawCircle(Color(0xFFFFF0B5), 1f, Offset(bx, by))
                                }
                                else -> drawCircle(Color(0xFFB9D7E8), 2f, Offset(bx, by))
                            }
                        }
                    } else {
                        drawPaperCharacter(
                            x = w * rx, y = h * ry + bob, scale = 0.68f,
                            coat = when (resident.name) { "喵闹" -> Color(0xFF34313D); "橘枇缇" -> Color(0xFF283B70); else -> coat },
                            hair = when (resident.name) { "喵闹" -> Color(0xFF171820); "橘枇缇" -> Color(0xFFE5E9FF); else -> hair },
                            catEars = resident.name == "喵闹" || resident.name == "橘枇缇",
                            eyeColor = when (resident.name) { "喵闹" -> Color(0xFFE34D5B); "橘枇缇" -> Color(0xFF7899E8); else -> Color(0xFF493C3B) },
                            actionPose = actionPose, variant = resident.id, walkPhase = phase,
                            attackPose = resident.hp < 40
                        )
                    }
                    val barWidth = 24f
                    drawRoundRect(Color(0xFF26352C), Offset(w * rx - barWidth / 2f, h * ry - 34f + bob), androidx.compose.ui.geometry.Size(barWidth, 3f), androidx.compose.ui.geometry.CornerRadius(2f))
                    drawRoundRect(if (resident.hp < 40) Color(0xFFE56B5B) else Color(0xFF8ED081), Offset(w * rx - barWidth / 2f, h * ry - 34f + bob), androidx.compose.ui.geometry.Size(barWidth * resident.hp / 100f, 3f), androidx.compose.ui.geometry.CornerRadius(2f))
                    if (resident.hp < 40) drawCircle(Color(0xFFE56B5B), 3f, Offset(w * rx, h * ry - 28f + bob))
                    if (kitchenCargo.containsKey(resident.id)) {
                        val cargoX = w * rx + 11f * resident.facing
                        drawRoundRect(Color(0xFFB88B54), Offset(cargoX - 4f, h * ry - 17f + bob), androidx.compose.ui.geometry.Size(8f, 7f), androidx.compose.ui.geometry.CornerRadius(1f))
                        drawLine(Color(0xFFFFE0A0), Offset(cargoX - 3f, h * ry - 15f + bob), Offset(cargoX + 3f, h * ry - 12f + bob), 1f)
                    }
                    if (resident.action == ResidentAction.COOK) {
                        val cooking = kitchenProgress[resident.id] ?: 0f
                        val cookY = h * ry - 23f + bob
                        drawRoundRect(Color(0xAA26352C), Offset(w * rx - 13f, cookY), androidx.compose.ui.geometry.Size(26f, 3f), androidx.compose.ui.geometry.CornerRadius(2f))
                        if (cooking > 0f) drawRoundRect(Color(0xFFFFD36E), Offset(w * rx - 13f, cookY), androidx.compose.ui.geometry.Size(26f * cooking, 3f), androidx.compose.ui.geometry.CornerRadius(2f))
                    }
                }
                places.forEach { place ->
                    if (place.id == "hospital") {
                        // The hospital landmark uses the medical-tent asset, not a generic colored block.
                        sprite("buildings_and_turrets_009.png", place.x, place.y, 54f, 42f)
                    } else {
                        drawRoundRect(place.tint, Offset(w * place.x - 17f, h * place.y - 13f), androidx.compose.ui.geometry.Size(34f, 26f), androidx.compose.ui.geometry.CornerRadius(5f))
                        drawCircle(Color(0xFF26352C), 4f, Offset(w * place.x, h * place.y))
                    }
                }
                lootCrates.forEach { crate ->
                    drawRoundRect(Color(0xFFFFD36E), Offset(w * crate.x - 8f, h * crate.y - 8f), androidx.compose.ui.geometry.Size(16f, 16f), androidx.compose.ui.geometry.CornerRadius(3f))
                }
                walls.forEach { wall ->
                    sprite("buildings_and_turrets_013.png", wall.x, wall.y, 34f, 27f)
                }
                turretPositions.forEach { position ->
                    sprite("buildings_and_turrets_020.png", position.first, position.second, 42f, 42f)
                }
                zombies.forEach {
                    val bodyColor = when (it.kind) { 1 -> Color(0xFFFFB45C); 2 -> Color(0xFF777C83); else -> Color(0xFF9DBB78) }
                    val frame = (elapsed / 2) % 3
                    val spriteFile = when (it.kind) {
                        1 -> if (frame == 0) "exploder_idle.png" else "exploder_walk$frame.png"
                        2 -> if (frame == 0) "armored_king_idle.png" else "armored_king_walk$frame.png"
                        3 -> if (frame == 0) "broodmother_idle.png" else "broodmother_walk$frame.png"
                        else -> "zombie_${((it.x * 100).toInt() % 7) + 1}.png"
                    }
                    val sprite = zombieSprites[spriteFile]
                    if (sprite != null) {
                        val spriteHeight = when (it.kind) { 2 -> 48; 3 -> 54; 1 -> 42; else -> 36 }
                        val spriteWidth = (sprite.width.toFloat() / sprite.height * spriteHeight).toInt().coerceAtLeast(24)
                        drawImage(
                            image = sprite,
                            dstOffset = IntOffset((w * it.x - spriteWidth / 2f).toInt(), (h * it.y - spriteHeight + 8f).toInt()),
                            dstSize = IntSize(spriteWidth, spriteHeight)
                        )
                    } else {
                        drawPaperCharacter(
                            x = w * it.x, y = h * it.y, scale = if (it.kind == 2) 1.05f else 0.78f,
                            coat = bodyColor, hair = Color(0xFF59615A), zombie = true,
                            walkPhase = if (elapsed % 2 == 0) -0.7f else 0.7f,
                            attackPose = night && hypot(it.x - 0.5f, it.y - 0.5f) < 0.055f
                        )
                    }
                }
                // Persistent exploration fog: unseen tiles are hidden; explored tiles outside
                // the current sight radius remain visible but dimmed as remembered terrain.
                val fogTileW = w / SurvivalWorldTerrain.FOG_COLUMNS
                val fogTileH = h / SurvivalWorldTerrain.FOG_ROWS
                for (row in 0 until SurvivalWorldTerrain.FOG_ROWS) {
                    for (column in 0 until SurvivalWorldTerrain.FOG_COLUMNS) {
                        val explored = SurvivalWorldTerrain.isTileExplored(survivalState.exploredTiles, column, row)
                        val visible = explored && SurvivalWorldTerrain.isTileVisible(column, row, px, py)
                        val fogAlpha = when {
                            !explored -> 0.96f
                            !visible -> 0.42f
                            else -> 0f
                        }
                        if (fogAlpha > 0f) {
                            drawRect(
                                Color(0xFF101A18).copy(alpha = fogAlpha),
                                Offset(column * fogTileW, row * fogTileH),
                                androidx.compose.ui.geometry.Size(fogTileW + 1f, fogTileH + 1f)
                            )
                        }
                    }
                }
                if (foggy) drawRect(Color(0xFFCFD8D5).copy(alpha = 0.22f), Offset.Zero, androidx.compose.ui.geometry.Size(w, h))
                drawPaperCharacter(
                    x = w * px, y = h * py + if (playerStep % 2 == 0) 0f else -1.8f, scale = 0.92f,
                    coat = Color(0xFF343B4A), hair = Color(0xFF24232D),
                    walkPhase = if (playerStep % 2 == 0) -0.8f else 0.8f
                )
                }
            }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Button(onClick = { followPlayer = true; localCamera = (localCamera ?: effectiveCamera).copy(centerX = px * 1024.0, centerY = py * 1024.0, rotationDegrees = 0.0) }, enabled = !followPlayer || (localCamera?.rotationDegrees ?: 0.0) != 0.0, modifier = Modifier.weight(1f)) { Text(if (followPlayer && (localCamera?.rotationDegrees ?: 0.0) == 0.0) "📍 跟随玩家" else "📍 回到玩家") }
                Button(onClick = { followPlayer = false; localCamera = (localCamera ?: effectiveCamera).rotateAt(-45.0, localCanvasSize.width / 2.0, localCanvasSize.height / 2.0, localCanvasSize.width.toDouble(), localCanvasSize.height.toDouble()) }) { Text("↶") }
                Button(onClick = { followPlayer = false; localCamera = (localCamera ?: effectiveCamera).rotateAt(45.0, localCanvasSize.width / 2.0, localCanvasSize.height / 2.0, localCanvasSize.width.toDouble(), localCanvasSize.height.toDouble()) }) { Text("↷") }
                Text("旋转 ${(localCamera?.rotationDegrees ?: 0.0).toInt()}° · 双指旋转/缩放", color = Color(0xFFB9D7E8), modifier = Modifier.weight(1f))
            }
            val selectedBuilding = DaxinganlingCityMap.buildings.firstOrNull { it.id == survivalState.selectedBuildingId }
            if (selectedBuilding != null && selectedBuilding.kind != DaxinganlingCityMap.BuildingKind.SHELTER) {
                val selectedDoor = survivalState.doorStates[selectedBuilding.id] ?: DoorRuntimeState()
                Column(
                    Modifier.fillMaxWidth().background(Color(0xFF2D4038), RoundedCornerShape(10.dp))
                        .border(1.dp, Color(0xFF82977C), RoundedCornerShape(10.dp)).padding(9.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text("🚪 ${selectedBuilding.name} · ${selectedBuilding.doorProfile.name}", color = Color(0xFFFFE8B0), fontWeight = FontWeight.Bold)
                    Text(
                        when {
                            selectedDoor.isBroken -> "门体已损坏 · 无法再开关或加固"
                            selectedDoor.reinforced -> "已加固 · 损坏 ${selectedDoor.damage}/100 · 冲撞防护提升"
                            else -> "普通门 · ${if (selectedDoor.isOpen) "敞开" else "关闭"} · 损坏 ${selectedDoor.damage}/100"
                        },
                        color = if (selectedDoor.isBroken) Color(0xFFFF8C8C) else Color(0xFFD4E0C9)
                    )
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Button(
                            onClick = { survivalViewModel.toggleSelectedDoor() },
                            modifier = Modifier.weight(1f),
                            enabled = !selectedDoor.isBroken
                        ) { Text(if (selectedDoor.isOpen) "关门" else "开门") }
                        Button(
                            onClick = { survivalViewModel.reinforceSelectedDoor() },
                            modifier = Modifier.weight(1f),
                            enabled = !selectedDoor.isBroken && !selectedDoor.reinforced && wood >= 3 && scrap >= 2
                        ) { Text("加固 · 3木2铁") }
                    }
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                Button(onClick = { move(0f, -0.06f) }) { Text("↑") }
                Button(onClick = { move(-0.06f, 0f) }) { Text("←") }
                Button(onClick = { move(0.06f, 0f) }) { Text("→") }
                Button(onClick = { move(0f, 0.06f) }) { Text("↓") }
                Button(onClick = ::attack, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFB94E3D))) { Text("攻击") }
                Button(onClick = ::heal, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF477F68))) { Text("急救") }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Button(onClick = ::scavenge, modifier = Modifier.weight(1f)) { Text("🔎 搜索地点") }
                Button(onClick = ::buildWall, modifier = Modifier.weight(1f)) { Text("🪵 建木墙") }
                Button(onClick = ::buildTurret, modifier = Modifier.weight(1f)) { Text("🔫 建炮塔") }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Button(onClick = ::recruitResident, modifier = Modifier.weight(1f), enabled = residents.count { !it.isGptCompanion } < residentCapacity && scrap >= 8 && hp > 0 && baseHp > 0) { Text("🤝 招募 · 8废铁") }
                Button(onClick = ::collectLoot, modifier = Modifier.weight(1f)) { Text("📦 拾取补给") }
                Button(onClick = ::repairBase, modifier = Modifier.weight(1f), enabled = hp > 0 && baseHp > 0 && baseHp < 100 && wood >= 2) { Text("🔨 维修安全屋") }
            }
            Text("安全屋耐久 $baseHp/100 · 维修消耗 2 木材，最多恢复 20 点", color = Color(0xFFFFD18A))
            Text("居民 ${residents.count { !it.isGptCompanion }}/$residentCapacity · GPT伙伴 ${residents.count { it.isGptCompanion }} · 医生 ${residents.count { it.role == 0 }} · 工程师 ${residents.count { it.role == 1 }} · 守卫 ${residents.count { it.role == 2 }}", color = Color(0xFFB9D7E8))
            Text("🏗️ 聚落设施 · 木材 $wood / 废铁 $scrap · 种子 ${colonyInventory[ColonyItem.SEED]} / 水 ${colonyInventory[ColonyItem.WATER]} / 普通作物 ${colonyInventory[ColonyItem.RAW_CROP]} · 变异作物 ${colonyInventory[ColonyItem.MUTANT_CROP]} / 熟食 ${colonyInventory[ColonyItem.FOOD]}", color = Color(0xFFFFE8B0), fontWeight = FontWeight.Bold)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                Button(onClick = { buildSettlement(0) }, modifier = Modifier.weight(1f), enabled = dormLevel < 3) { Text("🛏️ 宿舍 Lv.$dormLevel") }
                Button(onClick = { buildSettlement(1) }, modifier = Modifier.weight(1f), enabled = farmLevel < 3) { Text("🌱 农场 Lv.$farmLevel") }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                Button(onClick = { buildSettlement(2) }, modifier = Modifier.weight(1f), enabled = workshopLevel < 3) { Text("⚒️ 工坊 Lv.$workshopLevel") }
                Button(onClick = { buildSettlement(3) }, modifier = Modifier.weight(1f), enabled = cafeteriaLevel < 3) { Text("🍲 食堂 Lv.$cafeteriaLevel") }
            }
            Text("宿舍增加人口上限 · 农场种植作物 · 工坊制作装备 · 食堂供餐 · 居民白天工作施工、夜晚回家", color = Color(0xFFD4E0C9))
            if (farmLevel > 0) {
                val availableCrops = CropType.values().filter { colonyInventory[it.seedItem] > 0 }
                val selectedAvailable = availableCrops.any { it == selectedCropType }
                Text("🌾 播种选择：${selectedCropType.displayName} · 种子 ${colonyInventory[selectedCropType.seedItem]}" + if (!selectedAvailable) "（缺种子，将自动使用有库存的作物）" else "", color = Color(0xFFFFD18A), fontWeight = FontWeight.Bold)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Button(onClick = {
                        val options = availableCrops.ifEmpty { CropType.values().toList() }
                        val current = options.indexOf(selectedCropType)
                        survivalViewModel.setSelectedCropType(options[(current + 1).mod(options.size)])
                    }, modifier = Modifier.weight(1f), enabled = availableCrops.isNotEmpty()) { Text("🌱 切换作物") }
                    Text("可种 ${availableCrops.size}/${CropType.values().size} 种", color = Color(0xFFB9D7E8), modifier = Modifier.weight(1f))
                }
            }
            if (farmPlots.isNotEmpty()) Text("🌱 农田：" + farmPlots.joinToString(" · ") { plot ->
                val variantLabel = when (plot.variant) {
                    com.example.game.CropVariant.GIANT -> "🌟巨型"
                    com.example.game.CropVariant.MUTANT -> "🧬变异"
                    com.example.game.CropVariant.NORMAL -> "普通"
                }
                "${plot.id} $variantLabel：${when (plot.stage) { CropStage.EMPTY -> "空地"; CropStage.GROWING -> "生长 ${plot.growthDays}/${plot.cropType.growthDays}"; CropStage.MATURE -> "成熟待收" }}"
            }, color = Color(0xFFB9D7E8))
            if (workshopLevel > 0) {
                val workshopStatus = residents.filter { it.assignment == 1 && it.onDuty && it.hp >= 40 }.joinToString(" · ") { worker ->
                    val order = workshopOrders[worker.id]
                    val progress = order?.progress ?: 0f
                    when {
                        order != null && worker.action == ResidentAction.HAUL -> "${worker.name} 搬运材料"
                        order != null -> "${worker.name} 制作 ${(progress * 100).toInt()}%"
                        else -> "${worker.name} 等待材料/领取订单"
                    }
                }
                Text("⚒️ 工坊：$workshopStatus", color = Color(0xFFFFD18A))
                Text("📦 装备库存：基础 ${colonyInventory[ColonyItem.BASIC_EQUIPMENT]} · 强化 ${colonyInventory[ColonyItem.REINFORCED_EQUIPMENT]} · 护甲 ${colonyInventory[ColonyItem.GUARD_ARMOR]} · 武器 ${colonyInventory[ColonyItem.FIELD_WEAPON]}", color = Color(0xFFB9D7E8))
            }
            if (cafeteriaLevel > 0) {
                Text("🍳 当前菜谱：${activeKitchenRecipe.id} · 厨房等级 ${activeKitchenRecipe.requiredKitchenLevel} · 产出熟食 ${activeKitchenRecipe.products[ColonyItem.FOOD] ?: 0}", color = Color(0xFFFFD18A), fontWeight = FontWeight.Bold)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Button(onClick = { survivalViewModel.setSelectedKitchenRecipe((selectedKitchenRecipe + 1) % unlockedKitchenRecipes.size) }, modifier = Modifier.weight(1f)) { Text("📖 切换菜谱") }
                    Text("已解锁菜谱 ${selectedKitchenRecipe + 1}/${unlockedKitchenRecipes.size}", color = Color(0xFFB9D7E8), modifier = Modifier.weight(1f))
                }
            }
            if (cafeteriaLevel > 0 && cafeteriaWorkers > 0) {
                val kitchenStatus = residents.filter { it.assignment == 2 && it.onDuty && it.hp >= 40 }.joinToString(" · ") { worker ->
                    val progress = kitchenProgress[worker.id] ?: 0f
                    when {
                        kitchenCargo.containsKey(worker.id) && worker.action == ResidentAction.HAUL -> "${worker.name} 搬运食材"
                        kitchenCargo.containsKey(worker.id) && worker.action == ResidentAction.COOK -> "${worker.name} 烹饪 ${(progress * 100).toInt()}%"
                        !kitchenCargo.containsKey(worker.id) && !colonyInventory.canAfford(activeKitchenRecipe.ingredients) -> "${worker.name} 等待食材"
                        else -> "${worker.name} 前往储料点"
                    }
                }
                Text("🍲 厨房进度：$kitchenStatus", color = Color(0xFFFFD18A))
            }
            Text(if (npcConstruction != null) "🏗️ 施工中：${(npcConstruction!!.progress * 100).toInt()}% · 建造者 ${residents.firstOrNull { it.id == npcConstruction!!.builderId }?.name ?: "居民"}" else "🏡 已建小屋 ${npcHomes.size}/6 · ${if (npcHomes.size < 6) "材料充足时自动开工" else "聚落小屋已满"}", color = Color(0xFFFFD18A))
            Text("专属装备强化职业支援：医疗箱提升治疗、维修工具强化基地、武器提升守卫火力。", color = Color(0xFFD4E0C9))
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                residents.forEach { resident ->
                    Button(onClick = { survivalViewModel.setSelectedResidentId(resident.id) }, colors = ButtonDefaults.buttonColors(containerColor = if (resident.id == selectedResidentId) Color(0xFF9B7545) else Color(0xFF53645B))) {
                        Text("${if (resident.isGptCompanion) "💠 GPT" else if (resident.onDuty) "🟢" else "🛏️"} ${resident.name} · Lv.${resident.level}")
                    }
                }
            }
            if (selectedResident != null) {
                val roleName = when (selectedResident.role) { 0 -> "医生"; 1 -> "工程师"; else -> "守卫" }
                val skillName = when (selectedResident.role) { 0 -> "急救专精"; 1 -> "精密维修"; else -> "战术压制" }
                val activity = when (selectedResident.action) {
                    ResidentAction.INJURED -> "受伤休养中"
                    ResidentAction.REST -> if (night) "回家休息" else "安排休养"
                    ResidentAction.WALK -> "前往工作地点"
                    ResidentAction.HAUL -> "搬运烹饪食材"
                    ResidentAction.BUILD -> "建造小屋"
                    ResidentAction.FARM -> "种田"
                    ResidentAction.FARM_PLANT -> "播种中"
                    ResidentAction.FARM_WATER -> "浇水中"
                    ResidentAction.FARM_HARVEST -> "收获中"
                    ResidentAction.CRAFT -> "制作装备"
                    ResidentAction.COOK -> "食堂做饭"
                    ResidentAction.IDLE -> "自由活动"
                }
                if (selectedResident.isGptCompanion) Text("💠 橘枇缇｜GPT 特殊伙伴｜跨世界知识顾问。她不占用床位，也不参与普通岗位分配。", color = Color(0xFFFFE8B0), fontWeight = FontWeight.Bold) else
                Text("📋 ${selectedResident.name}｜${selectedResident.origin}｜${roleName}｜Lv.${selectedResident.level}｜状态 ${selectedResident.hp}/100｜好感 ${selectedResident.loyalty}｜装备 Lv.${selectedResident.gear}｜${skillName} Lv.${selectedResident.skill}｜${activity}", color = Color(0xFFFFE8B0), fontWeight = FontWeight.Bold)
                val skillEffect = when (selectedResident.role) {
                    0 -> "每级技能：治疗脉冲额外恢复 1 点生命"
                    1 -> "技能达到 Lv.2：安全屋维修间隔缩短"
                    else -> "每级技能：扩大守卫巡逻范围并提高伤害"
                }
                Text(skillEffect, color = Color(0xFFB9D7E8))
                Text("🏡 工作分配：${when (selectedResident.assignment) { 0 -> "农场"; 1 -> "工坊"; 2 -> "食堂"; else -> "自由活动" }}", color = Color(0xFFD4E0C9), fontWeight = FontWeight.Bold)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    listOf("🌱 农场" to 0, "⚒️ 工坊" to 1, "🍲 食堂" to 2, "🏡 休息" to -1).forEach { (label, job) ->
                        Button(onClick = { survivalViewModel.updateResident(selectedResident.id) { it.copy(assignment = job) }; survivalViewModel.setMessage("工作安排已更新。") }, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = if (selectedResident.assignment == job) Color(0xFF9B7545) else Color(0xFF53645B))) { Text(label) }
                    }
                }
                Text("在岗加成：农场 ${farmWorkers} 人 · 工坊 ${workshopWorkers} 人 · 食堂 ${cafeteriaWorkers} 人", color = Color(0xFFB9D7E8))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Button(onClick = ::toggleResidentDuty, modifier = Modifier.weight(1f), enabled = selectedResident.onDuty || selectedResident.hp >= 40) { Text(if (selectedResident.onDuty) "🛏️ 安排休养" else "🫡 返回岗位") }
                    Button(onClick = ::restResident, modifier = Modifier.weight(1f), enabled = medkits > 0 && selectedResident.hp < 100) { Text("🩹 急救治疗") }
                    Button(onClick = ::trainSelectedResident, modifier = Modifier.weight(1f), enabled = scrap >= 10 && selectedResident.level < 5) { Text("⭐ 训练") }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Button(onClick = ::equipResident, modifier = Modifier.weight(1f), enabled = scrap >= 6 && selectedResident.gear < 3) { Text("🧰 装备 · 6") }
                    Button(onClick = ::upgradeResidentSkill, modifier = Modifier.weight(1f), enabled = scrap >= 8 && selectedResident.skill < 3) { Text("✨ 技能 · 8") }
                }
            }
            Text(residents.joinToString("  ·  ") { "${it.name} Lv.${it.level} ${if (it.onDuty) "在岗" else "休养"} ${if (it.hp < 40) "重伤" else if (it.hp < 75) "受伤" else "健康"}" }, color = Color(0xFFE7D9C2))
            Text("已建造：木墙 ${walls.size} · 炮塔 ${turretCount}。地点：超市 / 医院 / 警局 / 加油站。", color = Color(0xFFD4E0C9))
            if (hp <= 0 || baseHp <= 0) Button(onClick = { survivalViewModel.resetRun(ColonyInventory(mapOf(ColonyItem.WOOD to 12, ColonyItem.SCRAP to 6, ColonyItem.AMMO to 30, ColonyItem.MEDKIT to 1, ColonyItem.FOOD to 8, ColonyItem.SEED to 2, ColonyItem.CARROT_SEED to 2, ColonyItem.SWEET_POTATO_SEED to 2, ColonyItem.WHEAT_SEED to 2, ColonyItem.TOMATO_SEED to 2, ColonyItem.CORN_SEED to 2, ColonyItem.CABBAGE_SEED to 2, ColonyItem.LETTUCE_SEED to 2, ColonyItem.CUCUMBER_SEED to 2, ColonyItem.PUMPKIN_SEED to 2, ColonyItem.ONION_SEED to 2, ColonyItem.GARLIC_SEED to 2, ColonyItem.CHILI_SEED to 2, ColonyItem.EGGPLANT_SEED to 2, ColonyItem.RADISH_SEED to 2, ColonyItem.SPINACH_SEED to 2, ColonyItem.GREEN_BEAN_SEED to 2, ColonyItem.STRAWBERRY_SEED to 2, ColonyItem.SOYBEAN_SEED to 2, ColonyItem.WATER to 80))); buildMode = 0 }, modifier = Modifier.fillMaxWidth()) { Text("重新开始") }
        }
    }
}

