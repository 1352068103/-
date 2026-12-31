package com.example.ui

import android.graphics.BitmapFactory
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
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

private fun DrawScope.drawPaperCharacter(
    x: Float,
    y: Float,
    scale: Float,
    coat: Color,
    hair: Color,
    zombie: Boolean = false,
    facing: Float = 1f,
    walkPhase: Float = 0f,
    attackPose: Boolean = false,
    catEars: Boolean = false,
    eyeColor: Color = Color(0xFF493C3B),
    actionPose: Int = 0,
    variant: Int = 0
) {
    val s = scale
    val cx = x
    val cy = y
    // Soft ground shadow and tiny boots.
    drawOval(Color(0x550F1714), Offset(cx - 13f*s, cy + 15f*s), androidx.compose.ui.geometry.Size(26f*s, 6f*s))
    val step = if (actionPose == 6) 0f else walkPhase * 2.2f * s
    val restDrop = if (actionPose == 6) 3f*s else 0f
    drawRoundRect(Color(0xFF24262A), Offset(cx - 8f*s - step, cy + 7f*s + restDrop), androidx.compose.ui.geometry.Size(6f*s, 10f*s), androidx.compose.ui.geometry.CornerRadius(2f*s))
    drawRoundRect(Color(0xFF24262A), Offset(cx + 2f*s + step, cy + 7f*s + restDrop), androidx.compose.ui.geometry.Size(6f*s, 10f*s), androidx.compose.ui.geometry.CornerRadius(2f*s))
    // Distinct work poses and animated tool gestures.
    drawRoundRect(coat, Offset(cx - 9f*s, cy - 7f*s + restDrop), androidx.compose.ui.geometry.Size(18f*s, 17f*s), androidx.compose.ui.geometry.CornerRadius(5f*s))
    val working = actionPose in 2..5
    val swing = if (working && walkPhase >= 0f) 7f*s else if (working) -4f*s else 0f
    val armReach = if (attackPose) 8f*s else if (working) 5f*s else 0f
    drawRoundRect(hair, Offset(cx - 13f*s - (armReach + swing) * facing, cy - 6f*s + restDrop), androidx.compose.ui.geometry.Size(6f*s + armReach, 14f*s), androidx.compose.ui.geometry.CornerRadius(3f*s))
    drawRoundRect(hair, Offset(cx + 7f*s + swing, cy - 6f*s + restDrop), androidx.compose.ui.geometry.Size(6f*s + armReach, 14f*s), androidx.compose.ui.geometry.CornerRadius(3f*s))
    if (working) {
        val toolColor = Color(0xFFE5C17A)
        drawLine(toolColor, Offset(cx + 11f*s + swing, cy - 4f*s), Offset(cx + 15f*s + swing, cy + 9f*s), 2f*s)
        when (actionPose) {
            2 -> drawLine(Color(0xFF7C9F55), Offset(cx + 11f*s + swing, cy - 5f*s), Offset(cx + 18f*s + swing, cy - 9f*s), 3f*s)
            3, 5 -> drawRoundRect(Color(0xFF9A7650), Offset(cx + 12f*s + swing, cy - 8f*s), androidx.compose.ui.geometry.Size(8f*s, 5f*s), androidx.compose.ui.geometry.CornerRadius(1f*s))
            4 -> drawCircle(Color(0xFFFFD36E), 3f*s, Offset(cx + 15f*s + swing, cy - 8f*s))
        }
    }
    drawRoundRect(Color(0xFFE8DCC8), Offset(cx - 4f*s, cy - 8f*s), androidx.compose.ui.geometry.Size(8f*s, 5f*s), androidx.compose.ui.geometry.CornerRadius(2f*s))
    // Oversized head, fringe and face details.
    drawCircle(Color(0xFFE8CDBB), 9f*s, Offset(cx, cy - 15f*s))
    drawCircle(hair, 9.5f*s, Offset(cx, cy - 18f*s))
    if (catEars && !zombie) {
        val leftEar = androidx.compose.ui.graphics.Path().apply { moveTo(cx - 8f*s, cy - 22f*s); lineTo(cx - 12f*s, cy - 34f*s); lineTo(cx - 1f*s, cy - 25f*s); close() }
        val rightEar = androidx.compose.ui.graphics.Path().apply { moveTo(cx + 8f*s, cy - 22f*s); lineTo(cx + 12f*s, cy - 34f*s); lineTo(cx + 1f*s, cy - 25f*s); close() }
        drawPath(leftEar, hair); drawPath(rightEar, hair)
        drawCircle(Color(0xFFFFA0A8), 1.8f*s, Offset(cx - 8f*s, cy - 26f*s))
        drawCircle(Color(0xFFFFA0A8), 1.8f*s, Offset(cx + 8f*s, cy - 26f*s))
    }
    drawRoundRect(Color(0xFFE8CDBB), Offset(cx - 7f*s, cy - 16f*s), androidx.compose.ui.geometry.Size(14f*s, 10f*s), androidx.compose.ui.geometry.CornerRadius(5f*s))
    drawCircle(hair, 3f*s, Offset(cx - 7f*s, cy - 20f*s))
    drawCircle(hair, 3f*s, Offset(cx + 7f*s, cy - 20f*s))
    // Six stable identity accents: hair clips, headbands and ornaments.
    when (variant % 6) {
        0 -> drawRoundRect(Color(0xFFE8C56A), Offset(cx - 8f*s, cy - 25f*s), androidx.compose.ui.geometry.Size(5f*s, 2.5f*s), androidx.compose.ui.geometry.CornerRadius(1f*s))
        1 -> drawRoundRect(Color(0xFFB8D9E8), Offset(cx + 5f*s, cy - 25f*s), androidx.compose.ui.geometry.Size(4f*s, 3f*s), androidx.compose.ui.geometry.CornerRadius(1f*s))
        2 -> drawRoundRect(Color(0xFF9B7658), Offset(cx - 7f*s, cy - 25f*s), androidx.compose.ui.geometry.Size(14f*s, 3f*s), androidx.compose.ui.geometry.CornerRadius(2f*s))
        3 -> drawCircle(Color(0xFFD98B83), 2.5f*s, Offset(cx + 8f*s, cy - 23f*s))
        4 -> drawRoundRect(Color(0xFFDAE6C7), Offset(cx - 2f*s, cy - 27f*s), androidx.compose.ui.geometry.Size(5f*s, 4f*s), androidx.compose.ui.geometry.CornerRadius(2f*s))
        else -> drawRoundRect(Color(0xFF8A6C9F), Offset(cx - 9f*s, cy - 24f*s), androidx.compose.ui.geometry.Size(4f*s, 4f*s), androidx.compose.ui.geometry.CornerRadius(1f*s))
    }
    if (zombie) {
        drawCircle(Color(0xFFE9F4A4), 1.7f*s, Offset(cx - 3f*s, cy - 15f*s))
        drawCircle(Color(0xFFE9F4A4), 1.7f*s, Offset(cx + 3f*s, cy - 15f*s))
        drawRoundRect(Color(0xFF542F35), Offset(cx - 3f*s, cy - 10f*s), androidx.compose.ui.geometry.Size(6f*s, 2.5f*s), androidx.compose.ui.geometry.CornerRadius(1f*s))
    } else {
        drawCircle(eyeColor, 1.35f*s, Offset(cx - 3f*s + facing, cy - 14f*s))
        drawCircle(eyeColor, 1.35f*s, Offset(cx + 3f*s + facing, cy - 14f*s))
    }
}
 
private enum class ResidentAction { IDLE, WALK, HAUL, FARM, FARM_PLANT, FARM_WATER, FARM_HARVEST, CRAFT, COOK, BUILD, REST, INJURED }
private data class SurvivorResident(
    val id: Int, val name: String, val role: Int,
    val level: Int = 1, val hp: Int = 100, val gear: Int = 0, val skill: Int = 0,
    val onDuty: Boolean = true, val loyalty: Int = 60, val bond: Int = 0,
    val origin: String = "地球", val assignment: Int = -1,
    val x: Float = 0.5f, val y: Float = 0.55f,
    val action: ResidentAction = ResidentAction.IDLE, val facing: Float = 1f
)
private data class SurvivorConstruction(val x: Float, val y: Float, val builderId: Int, val progress: Float = 0f)
private data class SurvivorStoryEvent(val id: Int, val title: String, val text: String, val choiceA: String, val choiceB: String)
private val residentNames = listOf("林芽", "周砚", "小满", "陈默", "阿禾", "苏木", "顾川", "宁宁", "叶舟", "唐梨", "许照", "白露", "程野", "乔安", "闻溪", "陆沉", "夏禾", "沈星", "喵闹", "库梨")
private val visitorOrigins = listOf("地球·现代", "精灵森域", "矮人炉乡", "兽人旷野", "星际殖民地", "浮空魔法城", "机械纪元", "海底王国")
private data class SurvivorZombie(var x: Float, var y: Float, var hp: Float = 3f, val kind: Int = 0)
private data class SurvivorWall(val x: Float, val y: Float, val kind: Int, var hp: Int = 8)
private data class SurvivorLoot(val x: Float, val y: Float, val wood: Int, val scrap: Int, val ammo: Int, val medkits: Int = 0)
private data class SurvivorPlace(val id: String, val name: String, val x: Float, val y: Float, val tint: Color)
private data class SurvivorHome(val x: Float, val y: Float, val level: Int = 1)

@Composable
fun SurvivalScreen(onExit: () -> Unit) {
    val assetContext = LocalContext.current
    val buildingSprites = remember(assetContext) {
        listOf(
            "buildings_and_turrets_006.png",
            "buildings_and_turrets_007.png",
            "buildings_and_turrets_009.png",
            "buildings_and_turrets_010.png",
            "buildings_and_turrets_011.png",
            "buildings_and_turrets_012.png"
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
        listOf("linya.png", "zhouyan.png", "xuzhao.png", "bailu.png", "kuli.png", "miaonao.png").mapNotNull { file ->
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
    var px by remember { mutableFloatStateOf(0.5f) }
    var py by remember { mutableFloatStateOf(0.55f) }
    var hp by remember { mutableIntStateOf(100) }
    var baseHp by remember { mutableIntStateOf(100) }
    var colonyInventory by remember {
        mutableStateOf(
            ColonyInventory(
                mapOf(
                    ColonyItem.WOOD to 12,
                    ColonyItem.SCRAP to 6,
                    ColonyItem.AMMO to 30,
                    ColonyItem.MEDKIT to 1,
                    ColonyItem.FOOD to 8,
                    ColonyItem.SEED to 3,
                    ColonyItem.SOYBEAN_SEED to 2,
                    ColonyItem.WATER to 12
                )
            )
        )
    }
    // Read-only snapshots are refreshed on every Compose recomposition.
    val wood = colonyInventory[ColonyItem.WOOD]
    val scrap = colonyInventory[ColonyItem.SCRAP]
    val ammo = colonyInventory[ColonyItem.AMMO]
    val medkits = colonyInventory[ColonyItem.MEDKIT]
    val food = colonyInventory[ColonyItem.FOOD]

    fun addResources(items: Map<ColonyItem, Int>) {
        if (items.isNotEmpty()) colonyInventory = colonyInventory.add(items)
    }

    fun spendResource(item: ColonyItem, amount: Int): Boolean {
        val updated = colonyInventory.consume(mapOf(item to amount)) ?: return false
        colonyInventory = updated
        return true
    }
    val npcHomes = remember { mutableStateListOf<SurvivorHome>() }
    var npcConstruction by remember { mutableStateOf<SurvivorConstruction?>(null) }
    var day by remember { mutableIntStateOf(1) }
    var night by remember { mutableStateOf(false) }
    var foggy by remember { mutableStateOf(false) }
    var kills by remember { mutableIntStateOf(0) }
    var message by remember { mutableStateOf("欢迎来到新家园计划！先捡些材料，把这片废墟收拾成能住人的地方吧！") }
    var attackCooldown by remember { mutableIntStateOf(0) }
    val zombies = remember { mutableStateListOf<SurvivorZombie>() }
    val residents = remember { mutableStateListOf(SurvivorResident(1, "林芽", 0, origin = "本地·废土居民"), SurvivorResident(2, "周砚", 1, origin = "地球·现代"), SurvivorResident(3, "陈默", 2, origin = "地球·现代")) }
    var nextResidentId by remember { mutableIntStateOf(4) }
    var selectedResidentId by remember { mutableIntStateOf(1) }
    var storyStage by remember { mutableIntStateOf(0) }
    var activeStory by remember { mutableStateOf<SurvivorStoryEvent?>(null) }
    var storyChoice by remember { mutableIntStateOf(0) }
    var rescuedStranger by remember { mutableStateOf(false) }
    var trustScore by remember { mutableIntStateOf(0) }
    var campMorale by remember { mutableIntStateOf(65) }
    var dormLevel by remember { mutableIntStateOf(0) }
    var farmLevel by remember { mutableIntStateOf(0) }
    var selectedCropType by remember { mutableStateOf(CropType.POTATO) }
    var selectedKitchenRecipe by remember { mutableIntStateOf(0) }
    val farmPlots = remember { mutableStateListOf<FarmPlot>() }
    val farmLastWorkedDay = remember { mutableStateMapOf<String, Int>() }
    val kitchenProgress = remember { mutableStateMapOf<Int, Float>() }
    val kitchenCargo = remember { mutableStateMapOf<Int, Map<ColonyItem, Int>>() }
    val kitchenRecipeByResident = remember { mutableStateMapOf<Int, com.example.game.ColonyRecipe>() }
    val workshopCargo = remember { mutableStateMapOf<Int, Map<ColonyItem, Int>>() }
    val workshopProgress = remember { mutableStateMapOf<Int, Float>() }
    val workshopRecipeByResident = remember { mutableStateMapOf<Int, com.example.game.ColonyEquipmentRecipe>() }
    var workshopLevel by remember { mutableIntStateOf(0) }
    var cafeteriaLevel by remember { mutableIntStateOf(0) }
    val unlockedKitchenRecipes = ColonyRecipes.ALL.filter { it.requiredKitchenLevel <= cafeteriaLevel }.ifEmpty { listOf(ColonyRecipes.SIMPLE_MEAL) }
    val activeKitchenRecipe = unlockedKitchenRecipes[selectedKitchenRecipe.coerceIn(0, unlockedKitchenRecipes.lastIndex)]
    val residentCapacity = 10 + dormLevel * 2
    val farmWorkers = residents.count { it.assignment == 0 && it.hp > 0 && it.onDuty }
    val workshopWorkers = residents.count { it.assignment == 1 && it.hp > 0 && it.onDuty }
    val cafeteriaWorkers = residents.count { it.assignment == 2 && it.hp > 0 && it.onDuty }
    val selectedResident = residents.firstOrNull { it.id == selectedResidentId } ?: residents.firstOrNull()
    val walls = remember { mutableStateListOf<SurvivorWall>() }
    var turretCount by remember { mutableIntStateOf(0) }
    var buildMode by remember { mutableIntStateOf(0) }
    val turretPositions = remember { mutableStateListOf<Offset>() }
    var elapsed by remember { mutableIntStateOf(0) }
    var playerStep by remember { mutableIntStateOf(0) }
    val searchedPlaces = remember { mutableStateListOf<String>() }
    val lootCrates = remember {
        mutableStateListOf(
            SurvivorLoot(0.16f, 0.22f, 5, 1, 4, 1),
            SurvivorLoot(0.82f, 0.22f, 1, 5, 6, 2),
            SurvivorLoot(0.17f, 0.78f, 2, 2, 10, 1),
            SurvivorLoot(0.84f, 0.78f, 4, 3, 2, 0)
        )
    }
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

    fun spawnZombie() {
        val roll = Random.nextInt(100)
        val kind = when {
            day >= 6 && roll < 7 -> 3
            day >= 3 && roll < 20 -> 2
            night && roll < 42 -> 1
            roll < 22 -> 1
            else -> 0
        }
        val hp = when (kind) { 1 -> 2.4f; 2 -> 8f; 3 -> 14f; else -> 3f }
        zombies.add(SurvivorZombie(Random.nextFloat().coerceIn(0.04f, 0.96f), if (Random.nextBoolean()) 0.03f else 0.97f, hp, kind))
    }

    LaunchedEffect(Unit) {
        while (true) {
            delay(500)
            elapsed++
            if (attackCooldown > 0) attackCooldown--
            if (elapsed % 24 == 0) {
                night = !night
                if (!night) {
                    day++
                    searchedPlaces.clear()
                    foggy = false
                    val kitchenHands = residents.count { it.assignment == 2 && it.hp > 0 && it.onDuty }

                    if (colonyInventory[ColonyItem.FOOD] > 0 && residents.isNotEmpty()) {
                        val meals = residents.size.coerceAtMost(colonyInventory[ColonyItem.FOOD])
                        spendResource(ColonyItem.FOOD, meals)
                        campMorale = (campMorale + meals / 2 + 1).coerceAtMost(100)
                    } else if (residents.isNotEmpty()) campMorale = (campMorale - 3).coerceAtLeast(0)

                    if (npcConstruction == null && residents.any { it.onDuty && it.hp > 0 } &&
                        npcHomes.size < 6 && colonyInventory[ColonyItem.WOOD] >= 8
                    ) {
                        val builder = residents.firstOrNull { it.onDuty && it.hp > 0 }
                        if (builder != null && spendResource(ColonyItem.WOOD, 8)) {
                            val spots = listOf(
                                0.12f to 0.42f, 0.88f to 0.42f, 0.12f to 0.60f,
                                0.88f to 0.60f, 0.30f to 0.12f, 0.70f to 0.12f
                            )
                            val (hx, hy) = spots[npcHomes.size]
                            npcConstruction = SurvivorConstruction(hx, hy, builder.id)
                            message = "🏗️ ${builder.name}开始规划新小屋！已预留 8 木材，施工中……"
                        }
                    }
                    if (cafeteriaLevel > 0 || kitchenHands > 0) {
                        campMorale = (campMorale + cafeteriaLevel * 2 + kitchenHands).coerceAtMost(100)
                    }
                    if (message.isBlank() || message.startsWith("欢迎")) {
                        message = "☀️ 天亮了！居民们开始忙碌起来。"
                    }
                }
                if (night) message = "🌙 第 $day 天夜袭！守住安全屋！"
                if (night) {
                    if (hp > 0 && baseHp > 0) repeat((3 + day).coerceAtMost(12)) { spawnZombie() }
                    foggy = false
                    when (Random.nextInt(3)) {
                        0 -> { if (hp > 0 && baseHp > 0) repeat((4 + day).coerceAtMost(12)) { spawnZombie() }; message = "🚨 尸潮来袭！大量丧尸正在逼近！" }
                        1 -> { foggy = true; message = "🌫️ 浓雾笼罩营地！视线变得模糊，注意四周！" }
                        else -> {
                            val x = Random.nextFloat().coerceIn(0.08f, 0.92f)
                            val y = Random.nextFloat().coerceIn(0.12f, 0.88f)
                            lootCrates.add(SurvivorLoot(x, y, 2, 3, 5, if (Random.nextBoolean()) 1 else 0))
                            message = "🚚 夜间发现补给车残骸！地图上出现了新的补给箱。"
                        }
                    }
                }
            }
            if (farmLevel > 0) {
                val desiredPlots = farmLevel * 2
                while (farmPlots.size < desiredPlots) farmPlots.add(FarmPlot("field-${farmPlots.size + 1}"))
            }
            // Residents smoothly walk between work, construction and home.
            residents.indices.forEach { index ->
                val resident = residents[index]
                val homeAngle = (index * (2.0 * Math.PI / 16.0) - Math.PI / 2.0).toFloat()
                val homeX = (0.5f + cos(homeAngle) * 0.235f).coerceIn(0.12f, 0.88f)
                val homeY = (0.5f + sin(homeAngle) * 0.245f).coerceIn(0.12f, 0.88f)
                val site = npcConstruction
                // Give every worker a small station slot instead of stacking the whole team
                // on one pixel. Five columns and four rows cover the 16-resident capacity.
                val workColumn = index % 5
                val workRow = index / 5
                val farmWorkerIndex = residents.take(index).count { it.assignment == 0 }
                val farmPlotIndex = if (farmPlots.isNotEmpty()) farmWorkerIndex % farmPlots.size else 0
                val farmColumn = farmPlotIndex % 3
                val farmRow = farmPlotIndex / 3
                val farmSpot = (0.65f + farmColumn * 0.13f) to (0.37f + farmRow * 0.13f)
                val workshopSpot = (0.43f + workColumn * 0.03f) to (0.16f + workRow * 0.035f)
                val kitchenSpot = (0.70f + workColumn * 0.03f) to (0.44f + workRow * 0.04f)
                val stockpileSpot = (0.45f + workColumn * 0.025f) to (0.68f + workRow * 0.025f)
                val carryingIngredients = kitchenCargo.containsKey(resident.id)
                val carryingWorkshopMaterials = workshopCargo.containsKey(resident.id)
                val injured = resident.hp in 1..39
                val target = when {
                    night || !resident.onDuty || injured || resident.hp <= 0 -> homeX to homeY
                    site?.builderId == resident.id -> site.x to site.y
                    resident.assignment == 0 -> farmSpot
                    resident.assignment == 1 -> if (carryingWorkshopMaterials) workshopSpot else stockpileSpot
                    resident.assignment == 2 -> if (carryingIngredients) kitchenSpot else stockpileSpot
                    else -> homeX to homeY
                }
                val dx = target.first - resident.x
                val dy = target.second - resident.y
                val moving = hypot(dx, dy) > 0.018f
                val action = when {
                    resident.hp <= 0 || injured -> ResidentAction.INJURED
                    night || !resident.onDuty -> ResidentAction.REST
                    moving -> if ((resident.assignment == 2 && carryingIngredients) || (resident.assignment == 1 && carryingWorkshopMaterials)) ResidentAction.HAUL else ResidentAction.WALK
                    site?.builderId == resident.id -> ResidentAction.BUILD
                    resident.assignment == 0 -> {
                        val farmWorkerIndex = residents.take(index).count { it.assignment == 0 }
                        val plotIndex = if (farmPlots.isNotEmpty()) farmWorkerIndex % farmPlots.size else -1
                        val plot = farmPlots.getOrNull(plotIndex)
                        when {
                            plot == null -> ResidentAction.FARM
                            farmLastWorkedDay[plot.id] == day -> ResidentAction.FARM
                            plot.stage == CropStage.MATURE -> ResidentAction.FARM_HARVEST
                            plot.stage == CropStage.EMPTY -> ResidentAction.FARM_PLANT
                            else -> ResidentAction.FARM_WATER
                        }
                    }
                    resident.assignment == 1 -> ResidentAction.CRAFT
                    resident.assignment == 2 -> ResidentAction.COOK
                    else -> ResidentAction.IDLE
                }
                val facing = when {
                    dx > 0.002f -> 1f
                    dx < -0.002f -> -1f
                    else -> resident.facing
                }
                residents[index] = resident.copy(
                    x = resident.x + dx * 0.16f,
                    y = resident.y + dy * 0.16f,
                    action = action,
                    facing = facing
                )
            }
            // Farm work starts only after a resident reaches their assigned plot.
            // The per-plot day gate prevents the 500ms loop from consuming water repeatedly.
            residents.forEachIndexed { index, resident ->
                if (farmLevel > 0 && resident.assignment == 0 && resident.onDuty && resident.hp >= 40 && !night && farmPlots.isNotEmpty()) {
                    val workerIndex = residents.take(index).count { it.assignment == 0 }
                    val plotIndex = workerIndex % farmPlots.size
                    val column = plotIndex % 3
                    val row = plotIndex / 3
                    val plotX = 0.65f + column * 0.13f
                    val plotY = 0.37f + row * 0.13f
                    val plot = farmPlots[plotIndex]
                    if (hypot(resident.x - plotX, resident.y - plotY) < 0.035f && farmLastWorkedDay[plot.id] != day) {
                        if (plot.stage == CropStage.MATURE) {
                            val result = FarmSimulation.harvest(plot, colonyInventory)
                            if (result != null) {
                                farmPlots[plotIndex] = result.plot
                                colonyInventory = result.inventory
                                farmLastWorkedDay[plot.id] = day
                                val amount = if (plot.variant == CropVariant.GIANT) plot.harvestYield * 4 else plot.harvestYield
                                val rare = when (plot.variant) {
                                    CropVariant.GIANT -> "巨型"
                                    CropVariant.MUTANT -> "变异"
                                    CropVariant.NORMAL -> ""
                                }
                                message = "🌾 ${resident.name}收获了${rare}${plot.cropType.displayName}，共入库 $amount 份！"
                            }
                        } else {
                            var updatedPlot = plot
                            var didWork = false
                            if (updatedPlot.stage == CropStage.EMPTY) {
                                val nextCrop = if (colonyInventory[selectedCropType.seedItem] > 0) selectedCropType
                                    else CropType.values().firstOrNull { colonyInventory[it.seedItem] > 0 }
                                val planted = nextCrop?.let { FarmSimulation.plant(updatedPlot, colonyInventory, it) }
                                if (planted != null) {
                                    updatedPlot = planted.plot
                                    colonyInventory = planted.inventory
                                    didWork = true
                                    message = "🌱 ${resident.name}在${plot.id}播下了${updatedPlot.cropType.displayName}种子。"
                                }
                            }
                            if (updatedPlot.stage == CropStage.GROWING) {
                                val grown = FarmSimulation.waterAndGrow(updatedPlot, colonyInventory, Random.nextFloat())
                                if (grown != null) {
                                    updatedPlot = grown.plot
                                    colonyInventory = grown.inventory
                                    didWork = true
                                    message = "💧 ${resident.name}给${updatedPlot.cropType.displayName}浇水，作物继续生长。"
                                }
                            }
                            farmPlots[plotIndex] = updatedPlot
                            if (didWork) farmLastWorkedDay[plot.id] = day
                        }
                    }
                }
            }
            // Workshop workers reserve real recipe materials, carry them to the bench,
            // and only add equipment to shared stock after completing the work.
            residents.forEachIndexed { index, resident ->
                if (resident.assignment != 1 || workshopLevel <= 0 || !resident.onDuty || resident.hp < 40) {
                    workshopCargo.remove(resident.id)?.let { cargo -> colonyInventory = colonyInventory.add(cargo) }
                    workshopRecipeByResident.remove(resident.id)
                    workshopProgress.remove(resident.id)
                } else if (!night) {
                    val workColumn = index % 5
                    val workRow = index / 5
                    val benchX = 0.43f + workColumn * 0.03f
                    val benchY = 0.16f + workRow * 0.035f
                    val stockpileX = 0.45f + workColumn * 0.025f
                    val stockpileY = 0.68f + workRow * 0.025f
                    val cargo = workshopCargo[resident.id]
                    if (cargo == null) {
                        val recipe = com.example.game.ColonyEquipmentRecipes.ALL.firstOrNull {
                            it.requiredWorkshopLevel <= workshopLevel && colonyInventory.canAfford(it.ingredients)
                        }
                        val atStockpile = hypot(resident.x - stockpileX, resident.y - stockpileY) < 0.018f
                        if (atStockpile && recipe != null) {
                            val reserved = colonyInventory.consume(recipe.ingredients)
                            if (reserved != null) {
                                colonyInventory = reserved
                                workshopCargo[resident.id] = recipe.ingredients
                                workshopRecipeByResident[resident.id] = recipe
                                message = "📦 ${resident.name}领取了工坊材料，准备制作${recipe.id}。"
                            }
                        }
                    } else {
                        val atBench = hypot(resident.x - benchX, resident.y - benchY) < 0.018f
                        if (atBench) {
                            val recipe = workshopRecipeByResident[resident.id]
                            if (recipe != null) {
                                val progress = ((workshopProgress[resident.id] ?: 0f) + (0.08f / recipe.workRequired.coerceAtLeast(1f))).coerceAtMost(1f)
                                workshopProgress[resident.id] = progress
                                if (progress >= 1f) {
                                    val result = com.example.game.EquipmentCraftSimulation.craft(
                                        recipe,
                                        ColonyInventory(workshopCargo[resident.id] ?: emptyMap()),
                                        workshopLevel
                                    )
                                    if (result != null) {
                                        colonyInventory = colonyInventory.add(mapOf(result.craftedItem to result.quantity))
                                        message = "⚒️ ${resident.name}完成${recipe.id}，装备已入库！"
                                    } else {
                                        colonyInventory = colonyInventory.add(workshopCargo[resident.id] ?: emptyMap())
                                        message = "⚠️ ${resident.name}的工坊订单无法完成，材料已退回。"
                                    }
                                    workshopCargo.remove(resident.id)
                                    workshopRecipeByResident.remove(resident.id)
                                    workshopProgress[resident.id] = 0f
                                }
                            }
                        }
                    }
                }
            }
            // Kitchen workers collect real ingredients from the shared stockpile,
            // carry them to the kitchen, then cook. Unused cargo is returned on reassignment.
            residents.forEachIndexed { index, resident ->
                if (resident.assignment != 2 || cafeteriaLevel <= 0) {
                    kitchenCargo.remove(resident.id)?.let { cargo -> colonyInventory = colonyInventory.add(cargo) }
                    kitchenRecipeByResident.remove(resident.id)
                    kitchenProgress.remove(resident.id)
                } else if (!night && resident.onDuty && resident.hp >= 40) {
                    val workColumn = index % 5
                    val workRow = index / 5
                    val kitchenX = 0.70f + workColumn * 0.03f
                    val kitchenY = 0.44f + workRow * 0.04f
                    val stockpileX = 0.45f + workColumn * 0.025f
                    val stockpileY = 0.68f + workRow * 0.025f
                    val cargo = kitchenCargo[resident.id]
                    if (cargo == null) {
                        val atStockpile = hypot(resident.x - stockpileX, resident.y - stockpileY) < 0.018f
                        if (atStockpile && colonyInventory.canAfford(activeKitchenRecipe.ingredients)) {
                            val reserved = colonyInventory.consume(activeKitchenRecipe.ingredients)
                            if (reserved != null) {
                                colonyInventory = reserved
                                kitchenCargo[resident.id] = activeKitchenRecipe.ingredients
                                kitchenRecipeByResident[resident.id] = activeKitchenRecipe
                                message = "📦 ${resident.name}领取了${activeKitchenRecipe.id}的食材，订单菜谱已锁定。"
                            }
                        }
                    } else {
                        val atKitchen = hypot(resident.x - kitchenX, resident.y - kitchenY) < 0.018f
                        if (atKitchen) {
                            val progress = ((kitchenProgress[resident.id] ?: 0f) + 0.08f).coerceAtMost(1f)
                            kitchenProgress[resident.id] = progress
                            if (progress >= 1f) {
                                val lockedRecipe = kitchenRecipeByResident[resident.id] ?: activeKitchenRecipe
                                colonyInventory = colonyInventory.add(lockedRecipe.products)
                                kitchenCargo.remove(resident.id)
                                kitchenRecipeByResident.remove(resident.id)
                                kitchenProgress[resident.id] = 0f
                                message = "🍲 ${resident.name}完成了${lockedRecipe.id}！携带的食材已加工，熟食入库。"
                            }
                        }
                    }
                }
            }
            // Work progresses in daylight; resting or injured builders pause construction.
            npcConstruction?.let { site ->
                val builderIndex = residents.indexOfFirst { it.id == site.builderId }
                if (!night && builderIndex >= 0 && residents[builderIndex].onDuty && residents[builderIndex].hp >= 40) {
                    val builder = residents[builderIndex]
                    val reachedSite = hypot(builder.x - site.x, builder.y - site.y) < 0.035f
                    val progress = (site.progress + if (reachedSite) 0.0125f else 0f).coerceAtMost(1f)
                    if (progress >= 1f) {
                        npcHomes.add(SurvivorHome(site.x, site.y))
                        message = "🏡 ${residents[builderIndex].name}盖好了一间新小屋！居民们终于有新家啦。"
                        npcConstruction = null
                    } else npcConstruction = site.copy(progress = progress)
                }
            }
            if (hp > 0 && baseHp > 0 && night && elapsed % 4 == 0 && zombies.size < 35) spawnZombie()
            zombies.forEach { z ->
                if (hp <= 0 || baseHp <= 0) return@forEach
                val dx = 0.5f - z.x
                val dy = 0.5f - z.y
                val d = hypot(dx, dy).coerceAtLeast(0.001f)
                val wall = walls.firstOrNull { hypot(it.x - z.x, it.y - z.y) < 0.055f }
                if (wall != null) {
                    if (elapsed % 2 == 0) wall.hp -= if (z.kind >= 2) 3 else 1
                } else if (d > 0.045f) {
                    val speed = when (z.kind) { 1 -> 0.020f; 2 -> 0.007f; 3 -> 0.005f; else -> 0.012f }
                    z.x += dx / d * speed
                    z.y += dy / d * speed
                } else if (elapsed % 2 == 0) {
                    baseHp = (baseHp - when (z.kind) { 2 -> 5; 3 -> 7; 1 -> 3; else -> 2 }).coerceAtLeast(0)
                }
                if (elapsed % 3 == 0) {
                    val coveringTurrets = turretPositions.count { p -> hypot(p.x / 10000f - z.x, p.y / 10000f - z.y) < 0.34f }
                    if (coveringTurrets > 0) z.hp -= coveringTurrets * 0.28f
                }
            }
            // Night raids can injure residents; daylight allows slow recovery.
            if (night && elapsed % 12 == 0 && Random.nextInt(100) < 18 && residents.isNotEmpty()) {
                val victimIndex = Random.nextInt(residents.size)
                val victim = residents[victimIndex]
                residents[victimIndex] = victim.copy(hp = (victim.hp - Random.nextInt(8, 19)).coerceAtLeast(1))
                message = "🩸 夜袭波及了 ${victim.name}！需要安排休养。"
            }
            if (!night && elapsed % 8 == 0) {
                residents.indices.forEach { index ->
                    val resident = residents[index]
                    if (resident.hp < 100) {
                        val recovery = if (resident.hp < 40 || !resident.onDuty) 3 else 1
                        residents[index] = resident.copy(hp = (resident.hp + recovery).coerceAtMost(100))
                    }
                    if (resident.loyalty < 100 && Random.nextInt(4) == 0) residents[index] = residents[index].copy(loyalty = (residents[index].loyalty + 1).coerceAtMost(100))
                }
                campMorale = (campMorale + if (residents.any { it.hp < 40 }) -1 else 1).coerceIn(0, 100)
            }
            // Story chapters unlock over several days; only one conversation can be pending.
            if (activeStory == null && !night && elapsed % 24 == 2) {
                val event = when {
                    day >= 2 && storyStage == 0 -> SurvivorStoryEvent(1, "今天又有新人掉下来了", "清晨，屋顶传来一声巨响。一个抱着旧相机的年轻人连人带行李掉进了晾衣区。他自称季遥，来自地球，上一秒还在便利店挑饭团。周砚抬头看了看破洞：‘看来得把屋顶也列进维修计划。’", "先检查伤势，邀请加入", "给他水和食物，慢慢聊")
                    day >= 3 && storyStage == 1 -> SurvivorStoryEvent(2, "仓库里的异世界零食", "仓库少了一箱补给。追查后发现，是新来的星际工程师把罐头、魔法莓果和矮人麦酒混在一起，试图制作‘跨世界营养餐’。厨房现在闻起来像一场小型传送事故。", "让大家一起试吃", "没收实验材料，先整理仓库")
                    day >= 4 && storyStage == 2 -> SurvivorStoryEvent(3, "来自天上的快递", "一只冒着烟的迷你飞船迫降在北边桥下。驾驶员在公共频道里大喊：‘请问这里有人会修星际导航吗？我好像把回家的路撞没了！’陈默已经拿起工具箱，周砚则兴奋得两眼发光。", "派工程师去接人", "先让守卫确认安全")
                    day >= 5 && storyStage == 3 -> SurvivorStoryEvent(4, "世界来客登记处", "季遥整理了大家的经历：有人睡醒就到了这里，有人传送失败，有人从飞船残骸里爬出来。所有人的来历都不同，唯一相同的是他们都把这里当成了意外的终点。季遥提议建一面‘来客留言墙’，说不定能找到回家的线索。", "建立来客档案墙", "先扩建宿舍，接纳更多人")
                    else -> null
                }
                if (event != null) activeStory = event
            }
            // Role skills now change behavior, while level and gear provide the shared base strength.
            val doctors = residents.filter { it.role == 0 && it.hp > 0 && it.onDuty }
            val engineers = residents.filter { it.role == 1 && it.hp > 0 && it.onDuty }
            val guards = residents.filter { it.role == 2 && it.hp > 0 && it.onDuty }
            val doctorPower = doctors.fold(0f) { total, resident -> total + (resident.level + resident.gear) * resident.hp / 100f }
            val engineerPower = engineers.fold(0f) { total, resident -> total + (resident.level + resident.gear) * resident.hp / 100f }
            val guardPower = guards.fold(0f) { total, resident -> total + (resident.level + resident.gear) * resident.hp / 100f }
            val doctorSkill = doctors.fold(0f) { total, resident -> total + resident.skill * resident.hp / 100f }
            val engineerSkill = engineers.fold(0f) { total, resident -> total + resident.skill * resident.hp / 100f }
            val guardSkill = guards.fold(0f) { total, resident -> total + resident.skill * resident.hp / 100f }
            // Doctor: each skill rank adds a point to each treatment pulse.
            if (hp > 0 && elapsed % 6 == 0 && hp < 100 && doctorPower > 0) {
                val healing = (doctorPower + doctorSkill).toInt().coerceAtMost(7)
                hp = (hp + healing.coerceAtLeast(1)).coerceAtMost(100)
            }
            // Engineer: skill ranks add repair points and repair pulses happen more often.
            if (baseHp > 0 && elapsed % (if (engineerSkill >= 2f) 6 else 8) == 0 && baseHp < 100 && engineerPower > 0) {
                val repair = (engineerPower + engineerSkill).toInt().coerceAtMost(7)
                baseHp = (baseHp + repair.coerceAtLeast(1)).coerceAtMost(100)
            }
            // Guard: skill ranks extend patrol range and increase damage.
            if (baseHp > 0 && elapsed % 2 == 0 && guardPower > 0) {
                val guardTarget = zombies.minByOrNull { hypot(it.x - 0.5f, it.y - 0.5f) }
                val patrolRange = 0.38f + guardSkill * 0.025f
                if (guardTarget != null && hypot(guardTarget.x - 0.5f, guardTarget.y - 0.5f) < patrolRange) {
                    guardTarget.hp -= guardPower * 0.22f + guardSkill * 0.08f
                }
            }
            walls.removeAll { it.hp <= 0 }
            val dead = zombies.filter { it.hp <= 0f }
            if (dead.isNotEmpty()) {
                zombies.removeAll(dead.toSet())
                kills += dead.size
                val freeSlots = (bagCapacity - wood - ammo - medkits - scrap).coerceAtLeast(0)
                addResources(mapOf(ColonyItem.SCRAP to dead.size.coerceAtMost(freeSlots)))
            }
            if (hp == 0 || baseHp == 0) message = if (baseHp == 0) "🏚️ 安全屋被摧毁！你坚持了 $day 天，击杀 $kills 只丧尸。" else "💀 你已倒下！坚持了 $day 天，击杀 $kills 只丧尸。"
        }
    }

    fun move(dx: Float, dy: Float) {
        if (hp <= 0) return
        px = (px + dx).coerceIn(0.05f, 0.95f)
        py = (py + dy).coerceIn(0.08f, 0.92f)
        playerStep++
    }
    fun attack() {
        if (ammo <= 0 || attackCooldown > 0 || hp <= 0) { message = "弹药不足或正在装填！"; return }
        spendResource(ColonyItem.AMMO, 1)
        attackCooldown = 2
        val target = zombies.minByOrNull { hypot(it.x - px, it.y - py) }
        if (target != null && hypot(target.x - px, target.y - py) < 0.42f) {
            target.hp -= 2f
            if (target.hp <= 0f) {
                zombies.remove(target)
                kills++
                val freeSlots = (bagCapacity - wood - ammo - medkits - scrap).coerceAtLeast(0)
                if (freeSlots > 0) addResources(mapOf(ColonyItem.SCRAP to 1))
                val afterScrap = (bagCapacity - wood - ammo - medkits - scrap).coerceAtLeast(0)
                if (afterScrap > 0) addResources(mapOf(ColonyItem.WOOD to 1))
            }
            message = "🔫 命中！弹药 -1"
        } else message = "🔫 开火！附近没有目标"
    }
    fun buildWall() {
        buildMode = 1
        message = "点击地图选择木墙位置（3 木材）"
    }
    fun buildTurret() {
        buildMode = 2
        message = "点击地图选择炮塔位置（5 废铁）"
    }
    fun placeBuilding(x: Float, y: Float) {
        if (buildMode == 0) { message = "先选择木墙或炮塔，再点击地图放置"; return }
        if (hypot(x - px, y - py) < 0.09f || walls.any { hypot(it.x - x, it.y - y) < 0.07f } || turretPositions.any { hypot(it.x / 10000f - x, it.y / 10000f - y) < 0.07f }) {
            message = "这里太挤了，换个位置！"; return
        }
        if (buildMode == 1) {
            if (wood < 3) { message = "木材不足，需要 3 木材"; return }
            spendResource(ColonyItem.WOOD, 3)
            walls.add(SurvivorWall(x, y, 0))
            message = "🪵 木墙放置成功！丧尸会先攻击墙壁。"
        } else {
            if (scrap < 5) { message = "废铁不足，需要 5 废铁"; return }
            spendResource(ColonyItem.SCRAP, 5)
            turretCount++
            turretPositions.add(Offset(x * 10000f, y * 10000f))
            message = "🔫 自动炮塔部署成功！"
        }
    }
    fun scavenge() {
        if (night) { message = "夜晚太危险，白天再外出搜刮！"; return }
        val place = nearbyPlace
        if (place == null) { message = "先移动到地图上的地点附近，再进行搜索！"; return }
        if (place.id in searchedPlaces) { message = "${place.name}今天已经搜过了，明天再来！"; return }
        val room = (bagCapacity - bagUsed).coerceAtLeast(0)
        if (room == 0) { message = "背包已满！先消耗资源或清理背包。"; return }
        searchedPlaces.add(place.id)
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
        message = "🎒 ${place.name}搜索完成：木材 +$addWood，废铁 +$addScrap，弹药 +$addAmmo，急救包 +$addMedkits"
    }
    fun collectLoot() {
        val crate = lootCrates.minByOrNull { hypot(it.x - px, it.y - py) }
        if (crate == null || hypot(crate.x - px, crate.y - py) >= 0.09f) {
            message = "靠近地图上的补给箱才能拾取！"; return
        }
        val room = (bagCapacity - bagUsed).coerceAtLeast(0)
        if (room == 0) { message = "背包已满，无法拾取补给箱！"; return }
        var left = room
        val addWood = crate.wood.coerceAtMost(left); left -= addWood
        val addScrap = crate.scrap.coerceAtMost(left); left -= addScrap
        val addAmmo = crate.ammo.coerceAtMost(left); left -= addAmmo
        val addMedkits = crate.medkits.coerceAtMost(left)
        addResources(mapOf(ColonyItem.WOOD to addWood, ColonyItem.SCRAP to addScrap, ColonyItem.AMMO to addAmmo, ColonyItem.MEDKIT to addMedkits))
        lootCrates.remove(crate)
        message = "📦 拾取补给：木材 +$addWood，废铁 +$addScrap，弹药 +$addAmmo，急救包 +$addMedkits"
    }

    fun recruitResident() {
        if (hp <= 0 || baseHp <= 0) { message = "安全屋已失守，无法招募幸存者。"; return }
        if (residents.size >= residentCapacity) { message = "床位不足！先扩建居民宿舍，每级增加2个床位。"; return }
        if (scrap < 8) { message = "废铁不足，招募需要 8 废铁。"; return }
        spendResource(ColonyItem.SCRAP, 8)
        val role = Random.nextInt(3)
        val name = residentNames.filterNot { candidate -> residents.any { it.name == candidate } }.randomOrNull() ?: "新来者${nextResidentId}"
        val origin = visitorOrigins.random()
        residents.add(SurvivorResident(nextResidentId++, name, role, level = Random.nextInt(1, 3), hp = Random.nextInt(65, 101), origin = origin))
        val roleName = when (role) { 0 -> "医生"; 1 -> "工程师"; else -> "守卫" }
        val newcomer = residents.last()
        message = "🌀 $name 从「$origin」意外抵达！职业：$roleName，Lv.${newcomer.level}。欢迎新住民！"
    }

    fun restResident() {
        val index = residents.indexOfFirst { it.id == selectedResidentId }
        if (index < 0 || residents[index].hp >= 100) { message = "选中的居民状态良好，无需休养。"; return }
        if (medkits <= 0) { message = "急救包不足，无法安排居民休养！"; return }
        val resident = residents[index]
        spendResource(ColonyItem.MEDKIT, 1)
        residents[index] = resident.copy(hp = (resident.hp + 35).coerceAtMost(100))
        message = "🩹 ${resident.name}接受治疗，恢复 35 点状态！"
    }

    fun toggleResidentDuty() {
        val index = residents.indexOfFirst { it.id == selectedResidentId }
        if (index < 0) { message = "请先选择一名居民。"; return }
        val resident = residents[index]
        if (resident.onDuty) {
            residents[index] = resident.copy(onDuty = false)
            message = "🛏️ ${resident.name} 已安排休养，暂时停止岗位工作。"
        } else {
            if (resident.hp < 40) {
                message = "⚠️ ${resident.name} 伤势过重，状态低于 40，暂时不能返岗！"
                return
            }
            residents[index] = resident.copy(onDuty = true)
            message = "🫡 ${resident.name} 已返回岗位，重新提供职业支援。"
        }
    }

    fun trainResident() {
        if (residents.isEmpty()) return
        if (scrap < 10) { message = "废铁不足，训练需要 10 废铁。"; return }
        val index = residents.indices.minByOrNull { residents[it].level }
        if (index == null) return
        val resident = residents[index]
        if (resident.level >= 5) { message = "居民等级已达到上限 Lv.5！"; return }
        spendResource(ColonyItem.SCRAP, 10)
        residents[index] = resident.copy(level = resident.level + 1, hp = (resident.hp + 10).coerceAtMost(100))
        message = "⭐ ${resident.name}训练完成！升至 Lv.${resident.level + 1}，状态恢复 10 点。"
    }

    fun equipResident() {
        val index = residents.indexOfFirst { it.id == selectedResidentId }
        if (index < 0) { message = "请先选择一名居民。"; return }
        val equipCost = (6 - workshopLevel).coerceAtLeast(3)
        if (scrap < equipCost) { message = "废铁不足，制作专属装备需要 $equipCost 废铁。"; return }
        if (residents[index].gear >= 3) { message = "该居民装备已达到最高级！"; return }
        val resident = residents[index]
        spendResource(ColonyItem.SCRAP, equipCost)
        residents[index] = resident.copy(gear = resident.gear + 1)
        val item = when (resident.role) { 0 -> "医疗箱"; 1 -> "维修工具"; else -> "强化武器" }
        message = "🧰 ${resident.name}装备升级：${item} Lv.${resident.gear + 1}！职业支援增强。"
    }

    fun trainSelectedResident() {
        val index = residents.indexOfFirst { it.id == selectedResidentId }
        if (index < 0) { message = "请先选择居民。"; return }
        val resident = residents[index]
        if (resident.level >= 5) { message = "${resident.name} 已达到 Lv.5！"; return }
        if (scrap < 10) { message = "训练需要 10 废铁。"; return }
        spendResource(ColonyItem.SCRAP, 10)
        residents[index] = resident.copy(level = resident.level + 1, hp = (resident.hp + 10).coerceAtMost(100))
        message = "⭐ ${resident.name} 升至 Lv.${resident.level + 1}！"
    }

    fun upgradeResidentSkill() {
        val index = residents.indexOfFirst { it.id == selectedResidentId }
        if (index < 0) { message = "请先选择居民。"; return }
        val resident = residents[index]
        if (resident.skill >= 3) { message = "专属技能已达到最高级！"; return }
        if (scrap < 8) { message = "技能训练需要 8 废铁。"; return }
        spendResource(ColonyItem.SCRAP, 8)
        residents[index] = resident.copy(skill = resident.skill + 1)
        val skillName = when (resident.role) { 0 -> "急救专精"; 1 -> "精密维修"; else -> "战术压制" }
        message = "✨ ${resident.name} 学会 ${skillName} Lv.${resident.skill + 1}！"
    }

    fun repairBase() {
        if (hp <= 0 || baseHp <= 0) return
        if (baseHp >= 100) { message = "🏚️ 安全屋状态良好，无需维修。"; return }
        if (wood < 2) { message = "木材不足，维修安全屋需要 2 木材！"; return }
        spendResource(ColonyItem.WOOD, 2)
        val restored = (100 - baseHp).coerceAtMost(20)
        baseHp += restored
        message = "🔨 消耗 2 木材，安全屋修复 $restored 点耐久！"
    }

    fun buildSettlement(building: Int) {
        when (building) {
            0 -> { if (dormLevel >= 3) { message = "宿舍已经升到最高等级！"; return }; val cost = 6 + dormLevel * 5; if (wood < cost) { message = "木材不足，宿舍升级需要 $cost 木材。"; return }; spendResource(ColonyItem.WOOD, cost); dormLevel++; campMorale = (campMorale + 3).coerceAtMost(100); message = "🛏️ 宿舍扩建完成！居民容量提升至 $residentCapacity 人。" }
            1 -> { if (farmLevel >= 3) { message = "农场已经升到最高等级！"; return }; val cost = 5 + farmLevel * 4; if (wood < cost) { message = "木材不足，农场升级需要 $cost 木材。"; return }; spendResource(ColonyItem.WOOD, cost); farmLevel++; message = "🌱 农场升级到 Lv.$farmLevel！每天清晨额外产出 ${farmLevel * 2} 木材。" }
            2 -> { if (workshopLevel >= 3) { message = "工坊已经升到最高等级！"; return }; val cost = 6 + workshopLevel * 5; if (scrap < cost) { message = "废铁不足，工坊升级需要 $cost 废铁。"; return }; spendResource(ColonyItem.SCRAP, cost); workshopLevel++; message = "⚒️ 跨界工坊升级到 Lv.$workshopLevel！工程师们有了更好的工作台。" }
            3 -> { if (cafeteriaLevel >= 3) { message = "食堂已经升到最高等级！"; return }; val cost = 5 + cafeteriaLevel * 4; if (wood < cost) { message = "木材不足，食堂升级需要 $cost 木材。"; return }; spendResource(ColonyItem.WOOD, cost); cafeteriaLevel++; campMorale = (campMorale + 8).coerceAtMost(100); message = "🍲 食堂升级到 Lv.$cafeteriaLevel！每天清晨聚落人气额外提升 ${cafeteriaLevel * 2}。" }
        }
    }
    fun heal() {
        if (hp <= 0) return
        if (medkits <= 0) { message = "没有急救包！去医院或其他地点搜刮。"; return }
        if (hp >= 100) { message = "生命值已经满了，不需要治疗。"; return }
        spendResource(ColonyItem.MEDKIT, 1)
        val restored = (100 - hp).coerceAtMost(35)
        hp += restored
        message = "🩹 使用急救包，恢复 $restored 点生命！"
    }

    Surface(Modifier.fillMaxSize(), color = Color(0xFF182A27)) {
        Column(Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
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
            if (activeStory != null) {
                Column(Modifier.fillMaxWidth().background(Color(0xFF35483F), RoundedCornerShape(12.dp)).border(1.dp, Color(0xFFFFD36E), RoundedCornerShape(12.dp)).padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("📖 ${activeStory!!.title}", color = Color(0xFFFFD36E), fontWeight = FontWeight.Black)
                    Text(activeStory!!.text, color = Color.White)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = {
                            val event = activeStory ?: return@Button
                            when (event.id) {
                                1 -> { trustScore += 1; campMorale = (campMorale + 5).coerceAtMost(100); if (!rescuedStranger && residents.size < residentCapacity) { residents.add(SurvivorResident(nextResidentId++, "季遥", 0, hp = 82, loyalty = 75, origin = "地球·现代")); rescuedStranger = true }; message = "🩺 检查确认季遥没有受伤。季遥加入聚落，来客档案新增一页！" }
                                2 -> { residents.indices.forEach { i -> residents[i] = residents[i].copy(loyalty = (residents[i].loyalty + 8).coerceAtMost(100)) }; campMorale = (campMorale + 8).coerceAtMost(100); message = "🥫 大家勇敢试吃跨世界营养餐！味道难以描述，但聚落气氛热闹了不少。" }
                                3 -> { if (residents.any { it.role == 1 }) { addResources(mapOf(ColonyItem.SCRAP to 4)); trustScore += 2; residents.indices.firstOrNull { residents[it].role == 1 }?.let { i -> residents[i] = residents[i].copy(bond = (residents[i].bond + 2).coerceAtMost(100)) }; message = "🛠️ 工程师成功接回飞船驾驶员，还带回4废铁！" } else { addResources(mapOf(ColonyItem.SCRAP to 1)); message = "🧰 没有工程师同行，大家靠蛮力拖回几块还能用的零件。" } }
                                4 -> { addResources(mapOf(ColonyItem.WOOD to 3)); trustScore += 2; campMorale = (campMorale + 5).coerceAtMost(100); message = "📌 来客档案墙建成！大家贴上故乡的照片和留言，聚落气氛更热闹了。" }
                            }
                            storyStage = event.id
                            activeStory = null
                        }, modifier = Modifier.weight(1f)) { Text(activeStory!!.choiceA) }
                        Button(onClick = {
                            val event = activeStory ?: return@Button
                            when (event.id) {
                                1 -> { addResources(mapOf(ColonyItem.WOOD to 2)); campMorale = (campMorale + 2).coerceAtMost(100); message = "🥫 你先提供食物。陌生人留下了名字，却暂时没有加入。" }
                                2 -> { trustScore += 1; residents.indices.forEach { i -> residents[i] = residents[i].copy(loyalty = (residents[i].loyalty - 2).coerceAtLeast(0)) }; message = "🔍 私下调查找到脚印，但居民察觉到彼此不被信任。" }
                                3 -> { addResources(mapOf(ColonyItem.SCRAP to 2)); campMorale = (campMorale - 3).coerceAtLeast(0); message = "🛡️ 你选择守住营地，暂时没有人员损失。" }
                                4 -> { trustScore -= 1; addResources(mapOf(ColonyItem.SCRAP to 2)); trustScore += 1; addResources(mapOf(ColonyItem.WOOD to 2)); message = "🛏️ 先扩建临时宿舍，腾出位置迎接下一位迷路的朋友！" }
                            }
                            storyStage = event.id
                            activeStory = null
                        }, modifier = Modifier.weight(1f)) { Text(activeStory!!.choiceB) }
                    }
                }
            }
            Canvas(Modifier.weight(1f).fillMaxWidth().border(2.dp, Color(0xFF78927A), RoundedCornerShape(14.dp)).background(Color(0xFF526D4C), RoundedCornerShape(14.dp)).pointerInput(buildMode, wood, scrap) { detectTapGestures { tap -> placeBuilding(tap.x / size.width, tap.y / size.height) } }) {
                val w = size.width
                val h = size.height
                for (i in 0..12) drawLine(Color(0x22502F25), Offset(w * i / 12f, 0f), Offset(w * i / 12f, h), 1f)
                for (i in 0..10) drawLine(Color(0x22502F25), Offset(0f, h * i / 10f), Offset(w, h * i / 10f), 1f)
                fun sprite(file: String, cx: Float, cy: Float, width: Float, height: Float) {
                    val bitmap = buildingSprites[file] ?: return
                    drawImage(
                        image = bitmap,
                        dstOffset = IntOffset((w * cx - width / 2f).toInt(), (h * cy - height / 2f).toInt()),
                        dstSize = IntSize(width.toInt(), height.toInt())
                    )
                }
                // Main safehouse uses the full illustrated command-post sprite.
                sprite("buildings_and_turrets_006.png", 0.5f, 0.49f, w * 0.34f, h * 0.31f)
                drawRoundRect(Color(0xFF392B25), Offset(w * 0.40f, h * 0.265f), androidx.compose.ui.geometry.Size(w * 0.20f, 7f), androidx.compose.ui.geometry.CornerRadius(4f))
                drawRoundRect(if (baseHp > 50) Color(0xFF8ED081) else Color(0xFFE56B5B), Offset(w * 0.40f, h * 0.265f), androidx.compose.ui.geometry.Size(w * 0.20f * baseHp / 100f, 7f), androidx.compose.ui.geometry.CornerRadius(4f))
                // Built facilities use individual transparent sprites, not stretched sprite sheets.
                fun hut(cx: Float, cy: Float, level: Int, file: String, width: Float = w * 0.19f, height: Float = h * 0.17f) {
                    if (level <= 0) return
                    sprite(file, cx, cy, width, height)
                    drawCircle(Color(0xFFFFE8A0), 2.5f + level, Offset(w * cx + width * 0.30f, h * cy - height * 0.34f))
                    if (level > 1) drawCircle(Color(0xFF8ED081), 3f, Offset(w * cx - width * 0.30f, h * cy - height * 0.34f))
                }
                hut(0.22f, 0.22f, dormLevel, "buildings_and_turrets_010.png")
                // Farm keeps its crop rows, paired with the lookout sprite as a visible field outpost.
                if (farmLevel > 0) {
                    sprite("buildings_and_turrets_007.png", 0.78f, 0.22f, w * 0.16f, h * 0.22f)
                    repeat(3) { n -> drawLine(Color(0xFF9ACB78), Offset(w * 0.78f - 18f + n * 18f, h * 0.22f + 23f), Offset(w * 0.78f - 18f + n * 18f, h * 0.22f + 34f), 3f) }
                    drawCircle(Color(0xFFFFE8A0), 2.5f + farmLevel, Offset(w * 0.78f + 22f, h * 0.22f - 28f))
                }
                // Crop atlas: rows are normal/giant/mutant, columns are seedling/growing/mature.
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
                hut(0.22f, 0.84f, workshopLevel, "buildings_and_turrets_011.png")
                hut(0.78f, 0.84f, cafeteriaLevel, "buildings_and_turrets_010.png", w * 0.17f, h * 0.15f)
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
                        else -> null
                    }
                    val roleFile = when (resident.role) { 0 -> "doctor_01.png"; 1 -> "engineer_01.png"; else -> "guard_01.png" }
                    val portrait = residentFile?.let { residentSprites[it] } ?: roleSprites[roleFile]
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
                        val portraitWidth = (portrait.width.toFloat() / portrait.height * portraitHeight).toInt().coerceAtLeast(24)
                        drawImage(
                            image = portrait,
                            dstOffset = IntOffset((w * rx - portraitWidth / 2f).toInt(), (h * ry + bob - portraitHeight + 12f).toInt()),
                            dstSize = IntSize(portraitWidth, portraitHeight)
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
                            coat = if (resident.name == "喵闹") Color(0xFF34313D) else coat,
                            hair = if (resident.name == "喵闹") Color(0xFF171820) else hair,
                            catEars = resident.name == "喵闹", eyeColor = if (resident.name == "喵闹") Color(0xFFE34D5B) else Color(0xFF493C3B),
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
                    drawRoundRect(place.tint, Offset(w * place.x - 17f, h * place.y - 13f), androidx.compose.ui.geometry.Size(34f, 26f), androidx.compose.ui.geometry.CornerRadius(5f))
                    drawCircle(Color(0xFF26352C), 4f, Offset(w * place.x, h * place.y))
                }
                lootCrates.forEach { crate ->
                    drawRoundRect(Color(0xFFFFD36E), Offset(w * crate.x - 8f, h * crate.y - 8f), androidx.compose.ui.geometry.Size(16f, 16f), androidx.compose.ui.geometry.CornerRadius(3f))
                }
                walls.forEach { drawRoundRect(Color(0xFFB88B54), Offset(w * it.x, h * it.y), androidx.compose.ui.geometry.Size(20f, 15f), androidx.compose.ui.geometry.CornerRadius(4f)) }
                turretPositions.forEach { p -> drawCircle(Color(0xFFB9D7E8), 12f, Offset(w * (p.x / 10000f), h * (p.y / 10000f))); drawCircle(Color(0xFF38566A), 5f, Offset(w * (p.x / 10000f), h * (p.y / 10000f))) }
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
                if (foggy) drawRect(Color(0xFFCFD8D5).copy(alpha = 0.38f), Offset.Zero, androidx.compose.ui.geometry.Size(w, h))
                drawPaperCharacter(
                    x = w * px, y = h * py + if (playerStep % 2 == 0) 0f else -1.8f, scale = 0.92f,
                    coat = Color(0xFF343B4A), hair = Color(0xFF24232D),
                    walkPhase = if (playerStep % 2 == 0) -0.8f else 0.8f
                )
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
                Button(onClick = ::recruitResident, modifier = Modifier.weight(1f), enabled = residents.size < residentCapacity && scrap >= 8 && hp > 0 && baseHp > 0) { Text("🤝 招募 · 8废铁") }
                Button(onClick = ::collectLoot, modifier = Modifier.weight(1f)) { Text("📦 拾取补给") }
                Button(onClick = ::repairBase, modifier = Modifier.weight(1f), enabled = hp > 0 && baseHp > 0 && baseHp < 100 && wood >= 2) { Text("🔨 维修安全屋") }
            }
            Text("安全屋耐久 $baseHp/100 · 维修消耗 2 木材，最多恢复 20 点", color = Color(0xFFFFD18A))
            Text("居民 ${residents.size}/$residentCapacity · 医生 ${residents.count { it.role == 0 }} · 工程师 ${residents.count { it.role == 1 }} · 守卫 ${residents.count { it.role == 2 }}", color = Color(0xFFB9D7E8))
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
                        selectedCropType = options[(current + 1).mod(options.size)]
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
                    val progress = workshopProgress[worker.id] ?: 0f
                    when {
                        workshopCargo.containsKey(worker.id) && worker.action == ResidentAction.HAUL -> "${worker.name} 搬运材料"
                        workshopCargo.containsKey(worker.id) -> "${worker.name} 制作 ${(progress * 100).toInt()}%"
                        else -> "${worker.name} 等待材料/领取订单"
                    }
                }
                Text("⚒️ 工坊：$workshopStatus", color = Color(0xFFFFD18A))
                Text("📦 装备库存：基础 ${colonyInventory[ColonyItem.BASIC_EQUIPMENT]} · 强化 ${colonyInventory[ColonyItem.REINFORCED_EQUIPMENT]} · 护甲 ${colonyInventory[ColonyItem.GUARD_ARMOR]} · 武器 ${colonyInventory[ColonyItem.FIELD_WEAPON]}", color = Color(0xFFB9D7E8))
            }
            if (cafeteriaLevel > 0) {
                Text("🍳 当前菜谱：${activeKitchenRecipe.id} · 厨房等级 ${activeKitchenRecipe.requiredKitchenLevel} · 产出熟食 ${activeKitchenRecipe.products[ColonyItem.FOOD] ?: 0}", color = Color(0xFFFFD18A), fontWeight = FontWeight.Bold)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Button(onClick = { selectedKitchenRecipe = (selectedKitchenRecipe + 1) % unlockedKitchenRecipes.size }, modifier = Modifier.weight(1f)) { Text("📖 切换菜谱") }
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
                    Button(onClick = { selectedResidentId = resident.id }, colors = ButtonDefaults.buttonColors(containerColor = if (resident.id == selectedResidentId) Color(0xFF9B7545) else Color(0xFF53645B))) {
                        Text("${if (resident.onDuty) "🟢" else "🛏️"} ${resident.name} · Lv.${resident.level}")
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
                        Button(onClick = { val index = residents.indexOfFirst { it.id == selectedResident.id }; if (index >= 0) residents[index] = residents[index].copy(assignment = job); message = "工作安排已更新。" }, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = if (selectedResident.assignment == job) Color(0xFF9B7545) else Color(0xFF53645B))) { Text(label) }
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
            if (hp <= 0 || baseHp <= 0) Button(onClick = { hp = 100; baseHp = 100; colonyInventory = ColonyInventory(mapOf(ColonyItem.WOOD to 12, ColonyItem.SCRAP to 6, ColonyItem.AMMO to 30, ColonyItem.MEDKIT to 1, ColonyItem.FOOD to 8, ColonyItem.SEED to 2, ColonyItem.CARROT_SEED to 2, ColonyItem.SWEET_POTATO_SEED to 2, ColonyItem.WHEAT_SEED to 2, ColonyItem.TOMATO_SEED to 2, ColonyItem.CORN_SEED to 2, ColonyItem.CABBAGE_SEED to 2, ColonyItem.LETTUCE_SEED to 2, ColonyItem.CUCUMBER_SEED to 2, ColonyItem.PUMPKIN_SEED to 2, ColonyItem.ONION_SEED to 2, ColonyItem.GARLIC_SEED to 2, ColonyItem.CHILI_SEED to 2, ColonyItem.EGGPLANT_SEED to 2, ColonyItem.RADISH_SEED to 2, ColonyItem.SPINACH_SEED to 2, ColonyItem.GREEN_BEAN_SEED to 2, ColonyItem.STRAWBERRY_SEED to 2, ColonyItem.SOYBEAN_SEED to 2, ColonyItem.WATER to 80)); farmPlots.clear(); farmLastWorkedDay.clear(); kitchenProgress.clear(); kitchenCargo.clear(); kitchenRecipeByResident.clear(); npcHomes.clear(); npcConstruction = null; day = 1; kills = 0; night = false; foggy = false; zombies.clear(); walls.clear(); turretPositions.clear(); turretCount = 0; residents.clear(); residents.addAll(listOf(SurvivorResident(1, "林芽", 0, origin = "本地·废土居民"), SurvivorResident(2, "周砚", 1, origin = "地球·现代"), SurvivorResident(3, "陈默", 2, origin = "地球·现代"))); nextResidentId = 4; selectedResidentId = 1; storyStage = 0; activeStory = null; storyChoice = 0; rescuedStranger = false; trustScore = 0; campMorale = 65; dormLevel = 0; farmLevel = 0; selectedCropType = CropType.POTATO; selectedKitchenRecipe = 0; workshopLevel = 0; cafeteriaLevel = 0; elapsed = 0; searchedPlaces.clear(); lootCrates.clear(); lootCrates.addAll(listOf(SurvivorLoot(0.16f, 0.22f, 5, 1, 4, 1), SurvivorLoot(0.82f, 0.22f, 1, 5, 6, 2), SurvivorLoot(0.17f, 0.78f, 2, 2, 10, 1), SurvivorLoot(0.84f, 0.78f, 4, 3, 2, 0))); px = 0.5f; py = 0.55f; buildMode = 0; message = "新家园计划重新启动！欢迎所有世界的迷路居民！" }, modifier = Modifier.fillMaxWidth()) { Text("重新开始") }
        }
    }
}
