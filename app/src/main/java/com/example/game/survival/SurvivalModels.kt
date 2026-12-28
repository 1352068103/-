package com.example.game.survival

import com.example.game.MitamaSoul
import com.example.game.TowerType

enum class DayPhase(val displayName: String, val colorHex: Long, val skyTintAlpha: Float) {
    DAY("白天 · 探索与采集", 0xFFFFD166, 0.0f),
    DUSK("黄昏 · 寒意渐生", 0xFFF77F00, 0.28f),
    NIGHT("黑夜 · 查理在凝视", 0xFF70A2FF, 0.88f)
}

/**
 * Real-world geography inspired biomes across the 96x64 continent.
 */
enum class SurvivalBiome(
    val displayName: String,
    val shortName: String,
    val emoji: String,
    val mapColorHex: Long,
    val accentHex: Long,
    val description: String,
    val tempLabel: String,
    val dangerLevel: Int
) {
    OCEAN("外海碧波", "海洋", "🌊", 0xFF1D4E89, 0xFF48CAE4, "环绕大陆的蔚蓝深海，浅滩处可建造木桥。", "湿润 16°C", 1),
    BEACH("金沙海岸", "海岸", "🏖️", 0xFFE9C46A, 0xFFF4A261, "大陆边缘的暖沙海岸，常见贝壳与椰林。", "温暖 25°C", 1),
    TEMPERATE_FOREST("温带森林", "森林", "🌲", 0xFF2D6A4F, 0xFF80ED99, "生机勃勃的中部平原与松林，最适合建立主城安全屋。", "宜人 20°C", 1),
    RIVER_BASIN("淡水河谷", "河谷", "💧", 0xFF2A9D8F, 0xFF90E0EF, "源于西方雪峰融雪的蜿蜒大河，可搭木桥通行。", "清凉 17°C", 1),
    ALPINE_PEAKS("阿尔卑斯雪峰", "雪峰", "⛰️", 0xFF6C757D, 0xFFCED4DA, "高耸入云的西方山脉，盛产石矿、铁矿与金矿。", "严寒 2°C", 2),
    ARCTIC_TUNDRA("极地冰原", "冰原", "❄️", 0xFFCAF0F8, 0xFF00B4D8, "北方永冻荒原与冰川，潜伏冰狼与冬夜霜角巨鹿。", "极寒 -18°C", 3),
    EQUATORIAL_DESERT("赤道大荒漠", "荒漠", "🏜️", 0xFFF4A261, 0xFFFFD166, "南方炽热沙海与峡谷，藏有绿洲与沙暴蚁狮王。", "酷热 42°C", 3),
    TROPICAL_SWAMP("热带沼泽", "沼泽", "🍄", 0xFF1B4332, 0xFF52B788, "东方潮湿雨林泥潭，遍布荧光蘑菇与九头毒蟒。", "潮湿 29°C", 3),
    VOLCANIC_CALDERA("火山裂谷", "火山", "🌋", 0xFF2B2D42, 0xFFFF4D6D, "东南板块裂谷熔岩高原，产出黑曜石，坐镇熔岩领主！", "熔火 85°C", 4)
}

enum class SurvivalItemType(
    val id: String,
    val displayName: String,
    val description: String,
    val emoji: String,
    val isEdible: Boolean = false,
    val hungerRestore: Float = 0f,
    val healthRestore: Float = 0f,
    val sanityRestore: Float = 0f,
    val isEquippableWeapon: Boolean = false,
    val isEquippableArmor: Boolean = false,
    val isEquippableHead: Boolean = false,
    val isLightSource: Boolean = false,
    val attackBonus: Float = 0f,
    val defenseRatio: Float = 0f,
    val maxDurabilitySec: Float = 0f,
    val isPlaceableStructure: Boolean = false
) {
    LOGS("logs", "原木", "伐木所得，基础燃料、方块与建材", "🪵"),
    TWIGS("twigs", "树枝", "采摘幼苗所得，用于制作火把与工具", "🌿"),
    CUT_GRASS("cut_grass", "干草", "割草丛所得，绳索与生火必备", "🌾"),
    FLINT("flint", "燧石", "敲碎岩石所得，锋利的原始刃石", "🪨"),
    ROCKS("rocks", "圆石", "坚硬岩石碎块，建造石墙与红砖堡垒", "🧱"),
    IRON_ORE("iron_ore", "铁矿石", "来自高山矿脉，锻造精铁工具与盔甲", "⛓️"),
    GOLD_NUGGET("gold", "金块", "闪亮稀有金属，建造防御科技", "🪙"),
    OBSIDIAN("obsidian", "黑曜石", "火山裂谷深处晶石，建造900耐久黑曜神墙！", "🟪"),
    ICE_CRYSTAL("ice_crystal", "寒冰结晶", "极地冰原产出，清凉解暑并制作冰刃", "🧊"),
    GLOW_SPORE("glow_spore", "荧光孢子", "沼泽蘑菇孢子，散发幽暗光芒", "💠"),
    CACTUS_FLESH("cactus", "仙人掌果", "沙漠水源植物，解渴恢复生命与理智", "🌵", isEdible = true, hungerRestore = 16f, healthRestore = 8f, sanityRestore = 6f),

    BERRIES("berries", "生浆果", "野生浆果，直接食用略解饥渴", "🍓", isEdible = true, hungerRestore = 12f, healthRestore = 1f, sanityRestore = 0f),
    COOKED_BERRIES("cooked_berries", "烤浆果", "篝火烘烤后香气扑鼻，回复更多营养", "🫐", isEdible = true, hungerRestore = 22f, healthRestore = 6f, sanityRestore = 2f),
    RAW_CARROT("raw_carrot", "野生胡萝卜", "新鲜从泥土拔出的脆嫩胡萝卜", "🥕", isEdible = true, hungerRestore = 20f, healthRestore = 3f, sanityRestore = 1f),
    ROASTED_CARROT("roasted_carrot", "蜜汁烤胡萝卜", "大火烘烤至金黄冒油，极大滋补身体与精神", "🍠", isEdible = true, hungerRestore = 38f, healthRestore = 16f, sanityRestore = 8f),
    PETALS("petals", "小野花瓣", "香气怡人，可直接食用或编织花环", "🌸", isEdible = true, hungerRestore = 2f, healthRestore = 1f, sanityRestore = 5f),
    MONSTER_MEAT("monster_meat", "怪兽肉", "野兽掉落的生肉，生吃损理智，可烤熟食用", "🥩", isEdible = true, hungerRestore = 20f, healthRestore = -3f, sanityRestore = -10f),
    COOKED_MEAT("cooked_meat", "烤熟肉排", "去除了毒性，提供大量饱食度与生命", "🍗", isEdible = true, hungerRestore = 45f, healthRestore = 15f, sanityRestore = 5f),

    TORCH("torch", "简易火把", "手持移动火源，驱散夜幕与查理，持续45秒", "🔥", isLightSource = true, attackBonus = 4f, maxDurabilitySec = 45f),
    AXE("axe", "燧石手斧", "锋利斧头，伐木速度提升2.8倍", "🪓", isEquippableWeapon = true, attackBonus = 12f, maxDurabilitySec = 120f),
    PICKAXE("pickaxe", "燧石矿镐", "坚硬镐子，采矿速度提升2.8倍", "⛏️", isEquippableWeapon = true, attackBonus = 10f, maxDurabilitySec = 120f),
    SPEAR("spear", "尖刺长矛", "强力近战武器，攻击力38并附带击退", "🗡️", isEquippableWeapon = true, attackBonus = 28f, maxDurabilitySec = 150f),
    IRON_BLADE("iron_blade", "精铁巨剑", "来自高山铁矿，攻击力62的大杀器！", "⚔️", isEquippableWeapon = true, attackBonus = 48f, maxDurabilitySec = 220f),
    OBSIDIAN_GREATSWORD("obsidian_sword", "黑曜屠龙剑", "熔火神铁锻造，攻击力95并附带烈焰灼烧！", "🔱", isEquippableWeapon = true, attackBonus = 81f, maxDurabilitySec = 320f),
    WOOD_SUIT("wood_suit", "木质坚甲", "由原木捆绑制成的护甲，吸收75%伤害", "🛡️", isEquippableArmor = true, defenseRatio = 0.75f, maxDurabilitySec = 180f),
    IRON_ARMOR("iron_armor", "精铁圣铠", "泰拉瑞亚级铁甲，吸收85%伤害！", "🦺", isEquippableArmor = true, defenseRatio = 0.85f, maxDurabilitySec = 320f),
    GARLAND("garland", "芬芳花环", "佩戴在头上，持续缓慢恢复精神值", "👑", isEquippableHead = true, maxDurabilitySec = 160f),

    CAMPFIRE_KIT("campfire_kit", "便携营火", "放置在地上提供温暖大范围火光并可烹饪", "🏕️", isPlaceableStructure = true),
    TURRET_KIT("turret_kit", "胡萝卜守卫机枪", "部署在营地，自动瞄准射击靠近的猎犬与野兽", "🗼", isPlaceableStructure = true),
    TOOTH_TRAP("tooth_trap", "尖刺犬牙陷阱", "布置在地表，敌人踩中造成高额伤害并眩晕", "🪤", isPlaceableStructure = true),
    NIGHTMARE_FUEL("nightmare_fuel", "噩梦燃料", "击败暗影怪与首领掉落，蕴含深渊黑魔法", "🌑")
}

data class ItemStack(
    val item: SurvivalItemType,
    var count: Int,
    var currentDurability: Float = item.maxDurabilitySec
)

enum class CraftCategory(val displayName: String, val icon: String) {
    SURVIVAL("生存照明", "🔥"),
    TOOLS("工具武器", "⚔️"),
    STRUCTURES("建筑防御", "🏕️"),
    COOKING("烹饪料理", "🍲")
}

data class CraftRecipe(
    val id: String,
    val result: SurvivalItemType,
    val resultCount: Int = 1,
    val category: CraftCategory,
    val ingredients: Map<SurvivalItemType, Int>,
    val requiresNearCampfire: Boolean = false,
    val description: String
)

object SurvivalRecipeCatalog {
    val ALL_RECIPES = listOf(
        CraftRecipe(
            id = "craft_torch",
            result = SurvivalItemType.TORCH,
            category = CraftCategory.SURVIVAL,
            ingredients = mapOf(SurvivalItemType.TWIGS to 2, SurvivalItemType.CUT_GRASS to 2),
            description = "制造便携火把，黑夜必备生存道具！"
        ),
        CraftRecipe(
            id = "craft_campfire",
            result = SurvivalItemType.CAMPFIRE_KIT,
            category = CraftCategory.SURVIVAL,
            ingredients = mapOf(SurvivalItemType.LOGS to 3, SurvivalItemType.CUT_GRASS to 3),
            description = "搭建固定营火，照亮营地、取暖并可烹饪食物。"
        ),
        CraftRecipe(
            id = "craft_garland",
            result = SurvivalItemType.GARLAND,
            category = CraftCategory.SURVIVAL,
            ingredients = mapOf(SurvivalItemType.PETALS to 6),
            description = "编织花环戴在头上，持续平复狂躁精神值。"
        ),
        CraftRecipe(
            id = "craft_axe",
            result = SurvivalItemType.AXE,
            category = CraftCategory.TOOLS,
            ingredients = mapOf(SurvivalItemType.TWIGS to 1, SurvivalItemType.FLINT to 1),
            description = "石斧，大幅加快伐木速度，收集原木。"
        ),
        CraftRecipe(
            id = "craft_pickaxe",
            result = SurvivalItemType.PICKAXE,
            category = CraftCategory.TOOLS,
            ingredients = mapOf(SurvivalItemType.TWIGS to 2, SurvivalItemType.FLINT to 2),
            description = "石镐，用于粉碎大岩石开采燧石、铁矿与黑曜石。"
        ),
        CraftRecipe(
            id = "craft_spear",
            result = SurvivalItemType.SPEAR,
            category = CraftCategory.TOOLS,
            ingredients = mapOf(SurvivalItemType.TWIGS to 2, SurvivalItemType.CUT_GRASS to 2, SurvivalItemType.FLINT to 1),
            description = "猎犬战斗利器，提供38点高额攻击与击退。"
        ),
        CraftRecipe(
            id = "craft_iron_blade",
            result = SurvivalItemType.IRON_BLADE,
            category = CraftCategory.TOOLS,
            ingredients = mapOf(SurvivalItemType.IRON_ORE to 3, SurvivalItemType.LOGS to 2),
            description = "高山精铁巨剑，62点强力斩击横扫各路精英！"
        ),
        CraftRecipe(
            id = "craft_obsidian_sword",
            result = SurvivalItemType.OBSIDIAN_GREATSWORD,
            category = CraftCategory.TOOLS,
            ingredients = mapOf(SurvivalItemType.OBSIDIAN to 3, SurvivalItemType.IRON_ORE to 2, SurvivalItemType.NIGHTMARE_FUEL to 1),
            description = "终极神兵！95点高伤且自带火山灼烧！"
        ),
        CraftRecipe(
            id = "craft_wood_suit",
            result = SurvivalItemType.WOOD_SUIT,
            category = CraftCategory.TOOLS,
            ingredients = mapOf(SurvivalItemType.LOGS to 6, SurvivalItemType.CUT_GRASS to 3),
            description = "木甲可抵挡75%物理伤害，极大幅提高生还率！"
        ),
        CraftRecipe(
            id = "craft_iron_armor",
            result = SurvivalItemType.IRON_ARMOR,
            category = CraftCategory.TOOLS,
            ingredients = mapOf(SurvivalItemType.IRON_ORE to 4, SurvivalItemType.GOLD_NUGGET to 1),
            description = "精铁圣铠，抵挡85%所有野兽与首领伤害！"
        ),
        CraftRecipe(
            id = "craft_turret",
            result = SurvivalItemType.TURRET_KIT,
            category = CraftCategory.STRUCTURES,
            ingredients = mapOf(SurvivalItemType.LOGS to 4, SurvivalItemType.FLINT to 3, SurvivalItemType.GOLD_NUGGET to 1),
            description = "自动胡萝卜防御炮塔，自动警戒并击退凶残野兽！"
        ),
        CraftRecipe(
            id = "craft_trap",
            result = SurvivalItemType.TOOTH_TRAP,
            category = CraftCategory.STRUCTURES,
            ingredients = mapOf(SurvivalItemType.LOGS to 2, SurvivalItemType.FLINT to 2),
            description = "布置在地面的锋利荆棘陷阱，怪物踩中遭受120重创并眩晕。"
        ),
        CraftRecipe(
            id = "cook_carrot",
            result = SurvivalItemType.ROASTED_CARROT,
            category = CraftCategory.COOKING,
            ingredients = mapOf(SurvivalItemType.RAW_CARROT to 1),
            requiresNearCampfire = true,
            description = "在营火旁烤胡萝卜，恢复38饱食、16生命与8理智！"
        ),
        CraftRecipe(
            id = "cook_berries",
            result = SurvivalItemType.COOKED_BERRIES,
            category = CraftCategory.COOKING,
            ingredients = mapOf(SurvivalItemType.BERRIES to 1),
            requiresNearCampfire = true,
            description = "在营火旁烤熟浆果，营养大幅提升。"
        ),
        CraftRecipe(
            id = "cook_meat",
            result = SurvivalItemType.COOKED_MEAT,
            category = CraftCategory.COOKING,
            ingredients = mapOf(SurvivalItemType.MONSTER_MEAT to 1),
            requiresNearCampfire = true,
            description = "在火上烤透怪兽肉，去除毒性转化为美味大肉排！"
        )
    )
}

enum class WorldObjectKind(
    val displayName: String,
    val maxHp: Float,
    val toolRequired: SurvivalItemType?,
    val drops: List<Pair<SurvivalItemType, Int>>
) {
    TREE_PINE("红杉巨松", 100f, SurvivalItemType.AXE, listOf(SurvivalItemType.LOGS to 2, SurvivalItemType.TWIGS to 1)),
    GLACIAL_SPRUCE("极地冷杉", 110f, SurvivalItemType.AXE, listOf(SurvivalItemType.LOGS to 2, SurvivalItemType.ICE_CRYSTAL to 1)),
    PALM_TREE("绿洲椰树", 85f, SurvivalItemType.AXE, listOf(SurvivalItemType.LOGS to 2, SurvivalItemType.BERRIES to 1)),
    BOULDER("大理石矿岩", 120f, SurvivalItemType.PICKAXE, listOf(SurvivalItemType.ROCKS to 2, SurvivalItemType.FLINT to 2, SurvivalItemType.GOLD_NUGGET to 1)),
    IRON_ORE_NODE("精铁矿脉", 150f, SurvivalItemType.PICKAXE, listOf(SurvivalItemType.IRON_ORE to 2, SurvivalItemType.ROCKS to 1)),
    OBSIDIAN_NODE("黑曜石晶簇", 220f, SurvivalItemType.PICKAXE, listOf(SurvivalItemType.OBSIDIAN to 2, SurvivalItemType.GOLD_NUGGET to 1)),
    ICE_CRYSTAL_NODE("极地冰晶", 90f, SurvivalItemType.PICKAXE, listOf(SurvivalItemType.ICE_CRYSTAL to 2, SurvivalItemType.FLINT to 1)),
    CACTUS("荒漠仙人掌", 50f, SurvivalItemType.AXE, listOf(SurvivalItemType.CACTUS_FLESH to 2, SurvivalItemType.TWIGS to 1)),
    GLOW_MUSHROOM("沼泽荧光菇", 35f, null, listOf(SurvivalItemType.GLOW_SPORE to 2, SurvivalItemType.PETALS to 1)),
    BERRY_BUSH("甜心浆果丛", 30f, null, listOf(SurvivalItemType.BERRIES to 2)),
    WILD_CARROT_PATCH("野生地龙胡萝卜", 20f, null, listOf(SurvivalItemType.RAW_CARROT to 1)),
    SAPLING("细长灌木树枝", 20f, null, listOf(SurvivalItemType.TWIGS to 2)),
    GRASS_TUFT("丰饶干草簇", 20f, null, listOf(SurvivalItemType.CUT_GRASS to 2)),
    FLOWER("幽香野花", 10f, null, listOf(SurvivalItemType.PETALS to 2)),
    BOSS_ALTAR("远古首领祭坛", 9999f, null, emptyList()),
    CAMPFIRE("燃烧营火", 500f, null, emptyList()),
    SURVIVAL_TURRET("哨戒防御炮塔", 300f, null, emptyList()),
    TOOTH_TRAP("犬牙陷阱", 50f, null, emptyList())
}

data class WorldObject(
    val id: Long,
    val kind: WorldObjectKind,
    var x: Float,
    var y: Float,
    var hp: Float = kind.maxHp,
    var fuelTimeSec: Float = 75f,
    var regrowTimer: Float = 0f,
    var attackCooldown: Float = 0f
)

enum class CreatureKind(
    val displayName: String,
    val maxHp: Float,
    val moveSpeed: Float,
    val attackDmg: Float,
    val attackCooldown: Float,
    val isHostile: Boolean,
    val isBoss: Boolean = false,
    val accentColorHex: Long = 0xFFFF3838,
    val drops: List<Pair<SurvivalItemType, Int>>
) {
    RABBIT("怯弱小兔", 25f, 2.6f, 0f, 0f, false, false, 0xFFF8F9FA, listOf(SurvivalItemType.BERRIES to 1, SurvivalItemType.RAW_CARROT to 1)),
    HOUND("嗜血红眼猎犬", 85f, 2.7f, 15f, 1.2f, true, false, 0xFFFF0054, listOf(SurvivalItemType.MONSTER_MEAT to 1, SurvivalItemType.FLINT to 1)),
    SHADOW_CRAWLER("暗影窥视者", 140f, 2.2f, 22f, 1.5f, true, false, 0xFF9D4EDD, listOf(SurvivalItemType.NIGHTMARE_FUEL to 1, SurvivalItemType.PETALS to 2)),
    FROST_WOLF("极地冰狼", 130f, 3.0f, 20f, 1.1f, true, false, 0xFF00B4D8, listOf(SurvivalItemType.ICE_CRYSTAL to 1, SurvivalItemType.MONSTER_MEAT to 1)),
    DESERT_SCORPION("荒漠毒蝎", 145f, 2.3f, 24f, 1.3f, true, false, 0xFFF4A261, listOf(SurvivalItemType.FLINT to 2, SurvivalItemType.GOLD_NUGGET to 1)),
    SWAMP_SLIME("剧毒史莱姆", 110f, 1.8f, 18f, 1.4f, true, false, 0xFF52B788, listOf(SurvivalItemType.GLOW_SPORE to 2, SurvivalItemType.BERRIES to 1)),
    LAVA_IMP("熔岩小鬼", 180f, 2.8f, 28f, 1.2f, true, false, 0xFFFF5400, listOf(SurvivalItemType.OBSIDIAN to 1, SurvivalItemType.NIGHTMARE_FUEL to 1)),
    TREEGUARD_BOSS("远古树人雷夫", 900f, 1.35f, 45f, 2.2f, true, true, 0xFF52B788, listOf(SurvivalItemType.LOGS to 8, SurvivalItemType.NIGHTMARE_FUEL to 2, SurvivalItemType.GOLD_NUGGET to 3)),
    DEERCLOPS_BOSS("冬夜霜角巨鹿", 1600f, 1.5f, 60f, 2.0f, true, true, 0xFF00F5D4, listOf(SurvivalItemType.ICE_CRYSTAL to 5, SurvivalItemType.GOLD_NUGGET to 5, SurvivalItemType.NIGHTMARE_FUEL to 4)),
    SAND_TITAN_BOSS("沙暴蚁狮王", 1800f, 1.55f, 56f, 1.9f, true, true, 0xFFFFD166, listOf(SurvivalItemType.GOLD_NUGGET to 6, SurvivalItemType.IRON_ORE to 4, SurvivalItemType.NIGHTMARE_FUEL to 3)),
    SWAMP_HYDRA_BOSS("沼泽九头毒蟒", 2000f, 1.45f, 64f, 1.8f, true, true, 0xFF80ED99, listOf(SurvivalItemType.GLOW_SPORE to 6, SurvivalItemType.MONSTER_MEAT to 5, SurvivalItemType.NIGHTMARE_FUEL to 4)),
    MAGMA_LORD_BOSS("黑曜熔岩领主", 2800f, 1.6f, 75f, 1.7f, true, true, 0xFFFF4D6D, listOf(SurvivalItemType.OBSIDIAN to 8, SurvivalItemType.GOLD_NUGGET to 8, SurvivalItemType.NIGHTMARE_FUEL to 6))
}

data class SurvivalCreature(
    val id: Long,
    val kind: CreatureKind,
    var x: Float,
    var y: Float,
    var hp: Float = kind.maxHp,
    var attackTimer: Float = 0f,
    var targetPlayer: Boolean = kind.isHostile,
    var hitFlashTimer: Float = 0f,
    var stunTimer: Float = 0f,
    var burnTimer: Float = 0f,
    var burnDps: Float = 0f,
    var homeX: Float = x,
    var homeY: Float = y
)

data class RoguelikeBoon(
    val id: String,
    val name: String,
    val tag: String,
    val description: String,
    val emoji: String,
    val isRarityRare: Boolean = false
)

object RoguelikeBoonCatalog {
    val ALL_BOONS = listOf(
        RoguelikeBoon("shadow_pact", "暗影同盟", "理智契约", "精神值低于40时移速+40%，暗影怪变成中立友军并为你攻击猎犬！", "🌑", true),
        RoguelikeBoon("iron_stomach", "饕餮胃袋", "生存强韧", "饱食度上限+40，直接食用生食不再扣除理智，饥饿消耗速度-35%。", "🥩"),
        RoguelikeBoon("ember_soul", "永恒余烬", "光明庇护", "身躯散发微光，查理攻击延迟+3秒；所有近战武器命中附带烈焰灼烧！", "🔥", true),
        RoguelikeBoon("beaver_frenzy", "采伐大师", "工作效率", "砍树与开采矿石只需1击即可摧毁，掉落资源数量额外+1。", "🪓"),
        RoguelikeBoon("bramble_thorns", "荆棘反噬", "攻守兼备", "受到攻击时反弹200%真实伤害，并将敌人击退震晕0.8秒。", "🌵"),
        RoguelikeBoon("forager_magnet", "荒野引力", "便利采集", "拾取磁场范围扩大至5.5格，掉落地面的所有资源自动吸入背包！", "🧲"),
        RoguelikeBoon("haven_hearth", "暖炉疗愈", "营地强化", "在营火旁休息时，每秒恢复生命与4点精神值，营火照明范围+30%。", "🏕️"),
        RoguelikeBoon("tesla_coil", "雷电防卫", "塔防工程", "所建造的守卫炮塔发射穿透连锁闪电，攻速提升40%！", "⚡", true),
        RoguelikeBoon("wild_runner", "荒野疾行", "移动身法", "常态移动速度永久提高35%，采集与攻击无后摇硬直。", "👟"),
        RoguelikeBoon("herbalist", "自然秘语", "草药调和", "每采摘一朵小野花，立刻恢复18点生命与12点精神值！", "🌸"),
        RoguelikeBoon("vampiric_bite", "嗜血之矛", "战斗恢复", "使用武器或拳击造成伤害时，将25%伤害转化为生命吸血。", "🩸", true),
        RoguelikeBoon("bottomless_bag", "暗影次元袋", "背包拓展", "背包栏位扩展，同类物资堆叠上限提升至99个。", "🎒")
    )
}

data class GroundDrop(
    val id: Long,
    val item: SurvivalItemType,
    val count: Int,
    var x: Float,
    var y: Float
)

data class FloatingCombatText(
    val id: Long,
    val text: String,
    var x: Float,
    var y: Float,
    val colorHex: Long,
    var lifeSec: Float = 1.0f
)

data class SurvivalProjectile(
    val id: Long,
    val startX: Float,
    val startY: Float,
    var currX: Float = startX,
    var currY: Float = startY,
    val targetId: Long,
    val damage: Float,
    val isTesla: Boolean,
    val colorHex: Long = 0xFFFFD166,
    val splashRadius: Float = 0f,
    val isRocket: Boolean = false,
    val isArrow: Boolean = false,
    val isStar: Boolean = false,
    val isFlame: Boolean = false,
    val isPoison: Boolean = false,
    val isFrost: Boolean = false,
    val radius: Float = 5f,
    val speed: Float = 9.5f,
    val isCrit: Boolean = false
)

data class SurvivalLightningBeam(
    val id: Long,
    val points: List<Pair<Float, Float>>,
    var lifeSec: Float = 0.28f,
    val colorHex: Long = 0xFF48CAE4,
    val strokeWidth: Float = 6f
)

/**
 * Minecraft + Terraria + Don't Starve inspired building blocks & furniture.
 */
enum class HousePieceType(
    val displayName: String,
    val emoji: String,
    val maxHp: Float,
    val cost: Map<SurvivalItemType, Int>,
    val blocksMonsters: Boolean = false,
    val blocksPlayer: Boolean = false,
    val isBridge: Boolean = false
) {
    WOOD_WALL("木方块", "🪵", 180f, mapOf(SurvivalItemType.LOGS to 1), blocksMonsters = true, blocksPlayer = true),
    STONE_WALL("圆石块", "🪨", 420f, mapOf(SurvivalItemType.ROCKS to 1), blocksMonsters = true, blocksPlayer = true),
    BRICK_WALL("红砖墙", "🧱", 560f, mapOf(SurvivalItemType.ROCKS to 2), blocksMonsters = true, blocksPlayer = true),
    OBSIDIAN_WALL("黑曜墙", "🟪", 950f, mapOf(SurvivalItemType.OBSIDIAN to 1), blocksMonsters = true, blocksPlayer = true),
    GLASS_WINDOW("玻璃窗", "🪟", 140f, mapOf(SurvivalItemType.FLINT to 1), blocksMonsters = true, blocksPlayer = true),
    WOOD_DOOR("自动木门", "🚪", 180f, mapOf(SurvivalItemType.LOGS to 2), blocksMonsters = true, blocksPlayer = false),
    WOOD_FLOOR("木板桥", "🟫", 200f, mapOf(SurvivalItemType.LOGS to 1), isBridge = true),
    WOOD_BACKWALL("背景墙", "🏚️", 120f, mapOf(SurvivalItemType.LOGS to 1)),
    WALL_TORCH("壁挂火把", "🔥", 100f, mapOf(SurvivalItemType.TWIGS to 1, SurvivalItemType.CUT_GRASS to 1)),
    FURNITURE_SET("桌椅家具", "🪑", 140f, mapOf(SurvivalItemType.LOGS to 2)),
    WORKBENCH("工匠台", "⚒️", 200f, mapOf(SurvivalItemType.LOGS to 3)),
    DEMOLISH("拆除返还", "⛏️", 0f, emptyMap())
}

data class HouseTile(
    val gx: Int,
    val gy: Int,
    val piece: HousePieceType,
    var hp: Float = piece.maxHp
)

enum class TerrariaNpcKind(
    val displayName: String,
    val title: String,
    val emoji: String,
    val bodyColorHex: Long,
    val hatColorHex: Long
) {
    GUIDE("向导萝卜", "理智守护 · 减缓饥饿", "🧭", 0xFF52B788, 0xFF8D5524),
    NURSE("护士兔妹", "室内每秒回血+8", "🩺", 0xFFFFB5A7, 0xFFF8F9FA),
    ARMS_DEALER("军火商", "自动射杀来犯妖兽", "🔫", 0xFF6C757D, 0xFF343A40),
    WIZARD("奥术法师", "发射追踪冰焰魔弹", "🪄", 0xFF7209B7, 0xFF3A0CA3)
}

data class TerrariaNpc(
    val id: Long,
    val kind: TerrariaNpcKind,
    val houseId: Int,
    var x: Float,
    var y: Float,
    var attackCooldown: Float = 0f,
    var homeX: Float = x,
    var homeY: Float = y
)

data class TerrariaHouse(
    val id: Int,
    val interiorTiles: Set<Pair<Int, Int>>,
    val centerX: Float,
    val centerY: Float,
    val isValid: Boolean,
    val statusText: String,
    val residentNpc: TerrariaNpcKind? = null
)

data class BossLandmark(
    val id: String,
    val name: String,
    val bossKind: CreatureKind,
    val biome: SurvivalBiome,
    val gx: Int,
    val gy: Int
)

/**
 * Immutable snapshot consumed by Compose UI & Canvas.
 */
data class SurvivalSnapshot(
    val frameVersion: Long,
    val mapWidthTiles: Int,
    val mapHeightTiles: Int,
    val currentBiome: SurvivalBiome,
    val exploredPercent: Int,
    val worldSeed: Int,
    val isGameOver: Boolean,
    val gameOverReason: String,
    val daysSurvived: Int,
    val timeInDaySec: Float,
    val dayTotalDurationSec: Float,
    val currentPhase: DayPhase,
    val health: Float,
    val maxHealth: Float,
    val hunger: Float,
    val maxHunger: Float,
    val sanity: Float,
    val maxSanity: Float,
    val playerX: Float,
    val playerY: Float,
    val playerFacingAngle: Float,
    val isPlayerMoving: Boolean,
    val attackSwingTimer: Float,
    val chopMineTimer: Float,
    val playerHitFlash: Float,
    val equippedWeapon: SurvivalItemType?,
    val equippedTowerWeapon: TowerType?,
    val equippedArmor: SurvivalItemType?,
    val equippedHead: SurvivalItemType?,
    val equippedLight: SurvivalItemType?,
    val equippedMitama: List<MitamaSoul>,
    val forgedMitamaBag: List<MitamaSoul>,
    val gearStats: SurvivalGearStats,
    val torchFuelSec: Float,
    val isInLightSource: Boolean,
    val isIndoors: Boolean,
    val darknessDangerTimer: Float,
    val charlieAttacking: Boolean,
    val inventory: List<ItemStack>,
    val activeBoons: Set<String>,
    val pendingBoonChoices: List<RoguelikeBoon>,
    val worldObjects: List<WorldObject>,
    val deployedTowers: List<SurvivalTower>,
    val creatures: List<SurvivalCreature>,
    val groundDrops: List<GroundDrop>,
    val floatingTexts: List<FloatingCombatText>,
    val turretProjectiles: List<SurvivalProjectile>,
    val lightningBeams: List<SurvivalLightningBeam>,
    val ringEffects: List<SurvivalRingEffect>,
    val buildModeEnabled: Boolean,
    val selectedHousePiece: HousePieceType,
    val houseWalls: List<HouseTile>,
    val houseBackwalls: Set<Pair<Int, Int>>,
    val validHouses: List<TerrariaHouse>,
    val npcs: List<TerrariaNpc>,
    val housingCheckMessage: String?,
    val landmarks: List<BossLandmark>,
    val activeNearbyBoss: SurvivalCreature?,
    val totalTreesChopped: Int,
    val totalMonstersSlain: Int,
    val totalBossesSlain: Int,
    val houndWaveTimer: Float,
    val houndWarningAlert: Boolean,
    val bossWarningAlert: Boolean,
    val nearCampfire: Boolean,
    val nearestInteractObjectId: Long?,
    val interactActionLabel: String,
    val statusBannerText: String?
)
