package com.example.game.survival

import com.example.game.ColonyInventory
import com.example.game.ColonyItem
import com.example.game.ColonyRecipe
import com.example.game.CropType
import com.example.game.FarmPlot

/** Resident activity is simulation state; drawing code translates it into poses. */
internal enum class ResidentAction { IDLE, WALK, HAUL, FARM, FARM_PLANT, FARM_WATER, FARM_HARVEST, CRAFT, COOK, BUILD, REST, INJURED }

internal data class SurvivorResident(
    val id: Int, val name: String, val role: Int,
    val level: Int = 1, val hp: Int = 100, val gear: Int = 0, val skill: Int = 0,
    val onDuty: Boolean = true, val loyalty: Int = 60, val bond: Int = 0,
    val origin: String = "地球", val assignment: Int = -1,
    val x: Float = 0.5f, val y: Float = 0.55f,
    val action: ResidentAction = ResidentAction.IDLE, val facing: Float = 1f,
    val isGptCompanion: Boolean = false
)

internal data class SurvivorConstruction(val x: Float, val y: Float, val builderId: Int, val progress: Float = 0f)
internal data class SurvivorStoryEvent(val id: Int, val title: String, val text: String, val choiceA: String, val choiceB: String)
internal data class SurvivorZombie(val x: Float, val y: Float, val hp: Float = 3f, val kind: Int = 0)
internal data class SurvivorWall(val x: Float, val y: Float, val kind: Int, val hp: Int = 8)
internal data class SurvivorLoot(val x: Float, val y: Float, val wood: Int, val scrap: Int, val ammo: Int, val medkits: Int = 0)
internal data class SurvivorHome(val x: Float, val y: Float, val level: Int = 1)
internal enum class SurvivalResourceKind { TREE, ROCK }
internal data class SurvivalResourceNode(val id: String, val kind: SurvivalResourceKind, val x: Float, val y: Float, val hp: Int)

private val startingResourceNodes = listOf(
    0.06f to 0.12f, 0.12f to 0.10f, 0.20f to 0.08f, 0.30f to 0.10f,
    0.73f to 0.09f, 0.82f to 0.11f, 0.94f to 0.10f, 0.97f to 0.25f,
    0.05f to 0.55f, 0.10f to 0.67f, 0.91f to 0.53f, 0.96f to 0.62f,
    0.08f to 0.88f, 0.17f to 0.91f, 0.83f to 0.90f, 0.93f to 0.86f
).mapIndexed { index, (x, y) -> SurvivalResourceNode("tree_$index", SurvivalResourceKind.TREE, x, y, 3) } +
    listOf(0.28f to 0.73f, 0.70f to 0.69f, 0.34f to 0.30f, 0.89f to 0.39f)
        .mapIndexed { index, (x, y) -> SurvivalResourceNode("rock_$index", SurvivalResourceKind.ROCK, x, y, 2) }
internal enum class ResidentWorkshopEvent { NONE, MATERIALS_COLLECTED, CRAFTED, MATERIALS_RETURNED }

internal data class ResidentWorkshopOrder(
    val recipe: com.example.game.ColonyEquipmentRecipe,
    val cargo: Map<ColonyItem, Int>,
    val progress: Float = 0f
)

internal data class ResidentKitchenOrder(
    val recipe: ColonyRecipe,
    val cargo: Map<ColonyItem, Int>,
    val progress: Float = 0f
)

/**
 * Immutable snapshot of the complete survival simulation.
 * UI-only selections and map rendering assets deliberately remain outside this model.
 */
internal data class SurvivalState(
    val playerX: Float = 0.5f,
    val playerY: Float = 0.55f,
    val globalPlayerPosition: WorldGeoPoint? = null,
    val globalTravelTarget: WorldGeoPoint? = null,
    val exploredWorldChunks: Set<WorldChunkAddress> = emptySet(),
    val playerHp: Int = 100,
    val baseHp: Int = 100,
    val inventory: ColonyInventory = ColonyInventory(
        mapOf(
            ColonyItem.WOOD to 12, ColonyItem.SCRAP to 6, ColonyItem.AMMO to 30,
            ColonyItem.MEDKIT to 1, ColonyItem.FOOD to 8, ColonyItem.SEED to 3,
            ColonyItem.SOYBEAN_SEED to 2, ColonyItem.WATER to 12
        )
    ),
    val day: Int = 1,
    val isNight: Boolean = false,
    val foggy: Boolean = false,
    val kills: Int = 0,
    val message: String = "欢迎来到新家园计划！先捡些材料，把这片废墟收拾成能住人的地方吧！",
    val attackCooldown: Int = 0,
    val elapsedTicks: Int = 0,
    val playerStep: Int = 0,
    val residents: List<SurvivorResident> = listOf(
        SurvivorResident(1, "林芽", 0, origin = "本地·废土居民"),
        SurvivorResident(2, "周砚", 1, origin = "地球·现代"),
        SurvivorResident(3, "陈默", 2, origin = "地球·现代"),
        SurvivorResident(4, "橘枇缇", 2, origin = "GPT · 跨世界伙伴", x = 0.62f, y = 0.48f, isGptCompanion = true)
    ),
    val nextResidentId: Int = 5,
    val selectedResidentId: Int = 1,
    val selectedBuildingId: String? = null,
    val doorStates: Map<String, DoorRuntimeState> = emptyMap(),
    val zombies: List<SurvivorZombie> = emptyList(),
    val walls: List<SurvivorWall> = emptyList(),
    val turretPositions: List<Pair<Float, Float>> = emptyList(),
    val turretCount: Int = 0,
    val resourceNodes: List<SurvivalResourceNode> = startingResourceNodes,
    val clearedTrees: Set<Pair<Float, Float>> = emptySet(),
    val exploredTiles: Set<Int> = SurvivalWorldTerrain.revealTiles(emptySet(), 0.5f, 0.55f),
    val lootCrates: List<SurvivorLoot> = listOf(
        SurvivorLoot(0.16f, 0.22f, 5, 1, 4, 1),
        SurvivorLoot(0.82f, 0.22f, 1, 5, 6, 2),
        SurvivorLoot(0.17f, 0.78f, 2, 2, 10, 1),
        SurvivorLoot(0.84f, 0.78f, 4, 3, 2, 0)
    ),
    val searchedPlaces: Set<String> = emptySet(),
    val homes: List<SurvivorHome> = emptyList(),
    val construction: SurvivorConstruction? = null,
    val farmLevel: Int = 0,
    val farmPlots: List<FarmPlot> = emptyList(),
    val farmLastWorkedDay: Map<String, Int> = emptyMap(),
    val selectedCropType: CropType = CropType.POTATO,
    val kitchenOrders: Map<Int, ResidentKitchenOrder> = emptyMap(),
    val selectedKitchenRecipe: Int = 0,
    val workshopOrders: Map<Int, ResidentWorkshopOrder> = emptyMap(),
    val workshopLevel: Int = 0,
    val cafeteriaLevel: Int = 0,
    val dormLevel: Int = 0,
    val campMorale: Int = 65,
    val storyStage: Int = 0,
    val activeStory: SurvivorStoryEvent? = null,
    val storyChoice: Int = 0,
    val rescuedStranger: Boolean = false,
    val trustScore: Int = 0
)

internal val residentNames = listOf("林芽", "周砚", "小满", "陈默", "阿禾", "苏木", "顾川", "宁宁", "叶舟", "唐梨", "许照", "白露", "程野", "乔安", "闻溪", "陆沉", "夏禾", "沈星", "喵闹", "库梨")
internal val visitorOrigins = listOf("地球·现代", "精灵森域", "矮人炉乡", "兽人旷野", "星际殖民地", "浮空魔法城", "机械纪元", "海底王国")
