package com.example.game.survival

/**
 * Stylized, playable city layout inspired by the Greater Khingan Mountains region.
 * Coordinates are normalized so the same authored city can be rendered at any canvas size.
 * This is a fictionalized game layout, not a cadastral or navigation-accurate street map.
 */
internal object DaxinganlingCityMap {
    const val NAME = "大兴安岭·加格达奇城区"
    const val SETTING = "东北林区城市 · 末日第十年"
    enum class RoadKind { ARTERIAL, STREET, SERVICE }
    enum class BuildingKind { RESIDENTIAL, SHOP, PUBLIC, INDUSTRIAL, SHELTER, RUIN }

    /**
     * Door profiles separate weather protection from resistance to deliberate intrusion.
     * Pre-outbreak civilian buildings were not designed as defensive positions.
     */
    enum class DoorProfile(
        val weatherProtection: Float,
        val forcedEntryResistance: Float
    ) {
        CIVILIAN_PANEL(0.88f, 0.08f),
        GLASS_AUTOMATIC(0.62f, 0.03f),
        INDUSTRIAL_WEATHER_GATE(0.96f, 0.18f),
        POST_OUTBREAK_REINFORCED(0.90f, 0.86f),
        RUINED_OPENING(0.00f, 0.00f)
    }

    data class Road(val id: String, val kind: RoadKind, val points: List<Pair<Float, Float>>)
    data class Building(
        val id: String, val name: String, val kind: BuildingKind,
        val x: Float, val y: Float, val width: Float, val height: Float,
        val damage: Float, val enterable: Boolean = true,
        val doorProfile: DoorProfile = DoorProfile.CIVILIAN_PANEL
    )
    data class District(val name: String, val x: Float, val y: Float, val width: Float, val height: Float)

    val districts = listOf(
        District("北部住宅区", 0.04f, 0.05f, 0.38f, 0.30f),
        District("老商业街", 0.56f, 0.06f, 0.39f, 0.28f),
        District("行政与医疗区", 0.05f, 0.62f, 0.36f, 0.30f),
        District("林业工业区", 0.59f, 0.63f, 0.36f, 0.29f)
    )
    val roads = listOf(
        Road("north-south-main", RoadKind.ARTERIAL, listOf(0.50f to 0.02f, 0.49f to 0.25f, 0.51f to 0.50f, 0.50f to 0.74f, 0.52f to 0.98f)),
        Road("east-west-main", RoadKind.ARTERIAL, listOf(0.02f to 0.48f, 0.25f to 0.47f, 0.50f to 0.50f, 0.75f to 0.49f, 0.98f to 0.51f)),
        Road("north-west", RoadKind.STREET, listOf(0.08f to 0.08f, 0.22f to 0.20f, 0.37f to 0.34f, 0.49f to 0.47f)),
        Road("north-east", RoadKind.STREET, listOf(0.52f to 0.47f, 0.66f to 0.32f, 0.83f to 0.18f, 0.94f to 0.08f)),
        Road("south-west", RoadKind.STREET, listOf(0.49f to 0.53f, 0.34f to 0.69f, 0.20f to 0.82f, 0.08f to 0.92f)),
        Road("south-east", RoadKind.STREET, listOf(0.52f to 0.53f, 0.67f to 0.68f, 0.83f to 0.82f, 0.94f to 0.93f)),
        Road("west-loop", RoadKind.SERVICE, listOf(0.10f to 0.35f, 0.18f to 0.39f, 0.29f to 0.40f, 0.40f to 0.37f)),
        Road("east-loop", RoadKind.SERVICE, listOf(0.60f to 0.37f, 0.73f to 0.39f, 0.84f to 0.38f, 0.92f to 0.34f)),
        Road("south-link", RoadKind.SERVICE, listOf(0.39f to 0.62f, 0.46f to 0.70f, 0.54f to 0.78f, 0.61f to 0.87f))
    )
    val buildings = listOf(
        Building("apt-01", "林场家属楼", BuildingKind.RESIDENTIAL, 0.12f, 0.13f, 0.105f, 0.075f, 0.28f),
        Building("apt-02", "居民楼", BuildingKind.RESIDENTIAL, 0.27f, 0.11f, 0.10f, 0.075f, 0.52f),
        Building("apt-03", "居民楼", BuildingKind.RESIDENTIAL, 0.13f, 0.28f, 0.12f, 0.07f, 0.18f),
        Building("apt-04", "居民楼", BuildingKind.RESIDENTIAL, 0.31f, 0.27f, 0.095f, 0.07f, 0.67f),
        Building("mall-01", "百货商场", BuildingKind.SHOP, 0.67f, 0.12f, 0.14f, 0.095f, 0.74f, doorProfile = DoorProfile.GLASS_AUTOMATIC),
        Building("market-01", "林区超市", BuildingKind.SHOP, 0.86f, 0.25f, 0.105f, 0.075f, 0.43f, doorProfile = DoorProfile.GLASS_AUTOMATIC),
        Building("hotel-01", "旅馆", BuildingKind.SHOP, 0.62f, 0.28f, 0.10f, 0.07f, 0.31f),
        Building("school-01", "实验学校", BuildingKind.PUBLIC, 0.13f, 0.72f, 0.14f, 0.09f, 0.36f),
        Building("hospital-01", "人民医院", BuildingKind.PUBLIC, 0.31f, 0.84f, 0.13f, 0.085f, 0.48f, doorProfile = DoorProfile.GLASS_AUTOMATIC),
        Building("station-01", "派出所", BuildingKind.PUBLIC, 0.10f, 0.86f, 0.085f, 0.065f, 0.22f),
        Building("station-02", "客运站", BuildingKind.PUBLIC, 0.32f, 0.68f, 0.105f, 0.07f, 0.61f),
        Building("sawmill-01", "木材加工厂", BuildingKind.INDUSTRIAL, 0.69f, 0.72f, 0.15f, 0.10f, 0.57f, doorProfile = DoorProfile.INDUSTRIAL_WEATHER_GATE),
        Building("warehouse-01", "林业仓库", BuildingKind.INDUSTRIAL, 0.87f, 0.85f, 0.12f, 0.08f, 0.38f, doorProfile = DoorProfile.INDUSTRIAL_WEATHER_GATE),
        Building("garage-01", "维修车间", BuildingKind.INDUSTRIAL, 0.66f, 0.88f, 0.105f, 0.07f, 0.81f, doorProfile = DoorProfile.INDUSTRIAL_WEATHER_GATE),
        Building("gas-01", "加油站", BuildingKind.RUIN, 0.87f, 0.67f, 0.085f, 0.065f, 0.92f, doorProfile = DoorProfile.RUINED_OPENING),
        Building("shelter-01", "大本营", BuildingKind.SHELTER, 0.50f, 0.50f, 0.14f, 0.11f, 0.12f, false, DoorProfile.POST_OUTBREAK_REINFORCED),
        Building("ruin-01", "坍塌楼体", BuildingKind.RUIN, 0.43f, 0.18f, 0.07f, 0.06f, 0.95f, false, DoorProfile.RUINED_OPENING),
        Building("ruin-02", "废弃楼体", BuildingKind.RUIN, 0.78f, 0.42f, 0.085f, 0.07f, 0.88f, false, DoorProfile.RUINED_OPENING),
        Building("ruin-03", "烧毁厂房", BuildingKind.RUIN, 0.77f, 0.91f, 0.10f, 0.055f, 0.97f, false, DoorProfile.RUINED_OPENING)
    )
    val wrecks = listOf(0.38f to 0.46f, 0.58f to 0.53f, 0.23f to 0.48f, 0.73f to 0.50f, 0.47f to 0.31f, 0.56f to 0.76f)
    val forestBelts = listOf(
        0.03f to 0.10f, 0.06f to 0.20f, 0.04f to 0.34f,
        0.95f to 0.12f, 0.97f to 0.24f, 0.96f to 0.39f,
        0.04f to 0.72f, 0.06f to 0.84f, 0.04f to 0.94f,
        0.95f to 0.72f, 0.96f to 0.84f, 0.94f to 0.95f
    )

    fun isValid(): Boolean =
        roads.all { road -> road.points.size >= 2 && road.points.all { it.first in 0f..1f && it.second in 0f..1f } } &&
            buildings.all { it.x in 0f..1f && it.y in 0f..1f && it.width > 0f && it.height > 0f &&
                it.x - it.width / 2f >= 0f && it.x + it.width / 2f <= 1f &&
                it.y - it.height / 2f >= 0f && it.y + it.height / 2f <= 1f }
}
