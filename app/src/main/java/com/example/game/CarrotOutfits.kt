package com.example.game

import kotlin.random.Random

enum class CarrotOutfitTheme(
    val label: String,
    val emoji: String,
    val accentHex: Long
) {
    MAID("女仆", "🎀", 0xFFFF76AD),
    SWIM("泳装", "🏖️", 0xFF28B8FF),
    DETECTIVE("侦探", "🔍", 0xFFB0723A),
    ROYAL("古风", "🏮", 0xFFE63946),
    MAGIC("魔法", "🪄", 0xFF9E5CF0),
    JOB("职业", "🧑‍🍳", 0xFF39C95A),
    FESTIVAL("节日", "🎄", 0xFFFF8C24),
    SPORT("运动", "⚽", 0xFF0EA5E9),
    FAIRY("童话", "👑", 0xFFF5B727),
    SCIFI("星际", "🚀", 0xFF6366F1)
}

enum class CarrotHatStyle {
    NONE,
    MAID_FRILL,
    BOW,
    SUN_HAT,
    FLOWER_CROWN,
    DEERSTALKER,
    FEDORA,
    CROWN,
    HAIRPIN,
    WITCH_HAT,
    HALO,
    CHEF_HAT,
    CAP,
    HARD_HAT,
    SANTA_HAT,
    BUNNY_EARS,
    CAT_EARS,
    HEADBAND,
    HELMET,
    ASTRONAUT
}

enum class CarrotDressStyle {
    CLASSIC,
    MAID_APRON,
    SWIMSUIT,
    TRENCH_COAT,
    HANFU,
    ROBE,
    UNIFORM,
    FESTIVAL_COAT,
    JERSEY,
    BALLGOWN,
    SPACE_SUIT
}

enum class CarrotAuraStyle(val label: String, val emoji: String) {
    NONE("无光环", "⚪"),
    SPARKLE("星光闪烁", "✨"),
    SAKURA("落樱飞舞", "🌸"),
    STARS("璀璨星芒", "⭐"),
    HOLY_HALO("神圣光环", "👑"),
    NEON_CYBER("赛博脉冲", "🌐"),
    FLAME("炽热烈焰", "🔥"),
    BUBBLE("梦幻气泡", "🫧"),
    MAGIC("奥术秘阵", "🔮"),
    FROST("冰晶雪华", "❄️")
}

/**
 * 奇迹暖暖式换装部位分类：头部、服装、随身手持、气场光环、整套套装
 */
enum class ApparelCategory(val label: String, val emoji: String) {
    HAT("头部发饰", "👒"),
    DRESS("服装身躯", "👗"),
    PROP("随身手持", "🪄"),
    AURA("气场光环", "✨"),
    SET("整套套装", "👔")
}

data class CarrotApparelItem(
    val id: String,
    val name: String,
    val category: ApparelCategory,
    val rarity: TowerSkinRarity,
    val theme: CarrotOutfitTheme,
    val iconEmoji: String,
    val desc: String,
    val hatStyle: CarrotHatStyle = CarrotHatStyle.NONE,
    val dressStyle: CarrotDressStyle = CarrotDressStyle.CLASSIC,
    val propEmoji: String = "🥕",
    val auraStyle: CarrotAuraStyle = CarrotAuraStyle.NONE,
    val primaryHex: Long = 0xFFFF8A1F,
    val secondaryHex: Long = 0xFFFFE066,
    val accentHex: Long = 0xFF39C95A,
    val parentSetId: String? = null
)

data class CarrotOutfit(
    val id: String,
    val name: String,
    val theme: CarrotOutfitTheme,
    val rarity: TowerSkinRarity,
    val hatStyle: CarrotHatStyle,
    val dressStyle: CarrotDressStyle,
    val primaryHex: Long,
    val secondaryHex: Long,
    val accentHex: Long,
    val propEmoji: String,
    val hasSparkle: Boolean = false,
    val auraStyle: CarrotAuraStyle = CarrotAuraStyle.NONE,
    val hatId: String? = null,
    val dressId: String? = null,
    val propId: String? = null,
    val auraId: String? = null
)

/**
 * 100 collectible Carrot Hero outfits across 10 themes + 1 classic default!
 */
object CarrotOutfitCatalog {

    const val DEFAULT_ID = "classic"

    val DEFAULT = CarrotOutfit(
        id = DEFAULT_ID,
        name = "元气小萝卜",
        theme = CarrotOutfitTheme.FAIRY,
        rarity = TowerSkinRarity.FINE,
        hatStyle = CarrotHatStyle.NONE,
        dressStyle = CarrotDressStyle.CLASSIC,
        primaryHex = 0xFFFF8A1F,
        secondaryHex = 0xFFFFE066,
        accentHex = 0xFF39C95A,
        propEmoji = "🥕",
        hasSparkle = false,
        auraStyle = CarrotAuraStyle.NONE,
        hatId = CarrotApparelCatalog.DEFAULT_HAT_ID,
        dressId = CarrotApparelCatalog.DEFAULT_DRESS_ID,
        propId = CarrotApparelCatalog.DEFAULT_PROP_ID,
        auraId = CarrotApparelCatalog.DEFAULT_AURA_ID
    )

    internal data class Spec(
        val name: String,
        val rarity: TowerSkinRarity,
        val hat: CarrotHatStyle,
        val p: Long,
        val s: Long,
        val a: Long,
        val prop: String,
        val aura: CarrotAuraStyle = CarrotAuraStyle.SPARKLE
    )

    private fun buildTheme(
        prefix: String,
        theme: CarrotOutfitTheme,
        dress: CarrotDressStyle,
        specs: List<Spec>
    ): List<CarrotOutfit> = specs.mapIndexed { idx, sp ->
        val setId = "${prefix}_${idx + 1}"
        CarrotOutfit(
            id = setId,
            name = sp.name,
            theme = theme,
            rarity = sp.rarity,
            hatStyle = sp.hat,
            dressStyle = dress,
            primaryHex = sp.p,
            secondaryHex = sp.s,
            accentHex = sp.a,
            propEmoji = sp.prop,
            hasSparkle = sp.rarity == TowerSkinRarity.EPIC || sp.rarity == TowerSkinRarity.MYTHIC,
            auraStyle = sp.aura,
            hatId = "hat_$setId",
            dressId = "dress_$setId",
            propId = "prop_$setId",
            auraId = "aura_$setId"
        )
    }

    val POOL_OUTFITS: List<CarrotOutfit> by lazy {
        buildList {
            // 1. 女仆装 (10)
            addAll(buildTheme("maid", CarrotOutfitTheme.MAID, CarrotDressStyle.MAID_APRON, listOf(
                Spec("经典黑白女仆", TowerSkinRarity.FINE, CarrotHatStyle.MAID_FRILL, 0xFF2D2A32, 0xFFFFFFFF, 0xFFFF85A1, "🎀", CarrotAuraStyle.SPARKLE),
                Spec("草莓甜心女仆", TowerSkinRarity.RARE, CarrotHatStyle.MAID_FRILL, 0xFFFF6B9D, 0xFFFFFFFF, 0xFFFFD166, "🍓", CarrotAuraStyle.BUBBLE),
                Spec("抹茶奶霜女仆", TowerSkinRarity.FINE, CarrotHatStyle.MAID_FRILL, 0xFF52B788, 0xFFFFFBF0, 0xFFFFC8DD, "🍵", CarrotAuraStyle.SPARKLE),
                Spec("巧克力可可女仆", TowerSkinRarity.FINE, CarrotHatStyle.BOW, 0xFF6F4E37, 0xFFFFF3E0, 0xFFFFB703, "🍫", CarrotAuraStyle.SPARKLE),
                Spec("蓝莓蕾丝女仆", TowerSkinRarity.RARE, CarrotHatStyle.MAID_FRILL, 0xFF4F6DF5, 0xFFFFFFFF, 0xFF90E0EF, "🫐", CarrotAuraStyle.STARS),
                Spec("兔耳咖啡女仆", TowerSkinRarity.RARE, CarrotHatStyle.BUNNY_EARS, 0xFFFF8FAB, 0xFFFFFBF5, 0xFF5E341A, "☕", CarrotAuraStyle.BUBBLE),
                Spec("猫耳铃铛女仆", TowerSkinRarity.EPIC, CarrotHatStyle.CAT_EARS, 0xFF3C2F4F, 0xFFFFE5F1, 0xFFFFD83B, "🔔", CarrotAuraStyle.SAKURA),
                Spec("薄荷气泡女仆", TowerSkinRarity.RARE, CarrotHatStyle.MAID_FRILL, 0xFF2EC4B6, 0xFFFFFFFF, 0xFFFFF3B0, "🧁", CarrotAuraStyle.BUBBLE),
                Spec("樱花执事女仆", TowerSkinRarity.EPIC, CarrotHatStyle.FLOWER_CROWN, 0xFFFF99C8, 0xFFFFF5FA, 0xFFFFC300, "🌸", CarrotAuraStyle.SAKURA),
                Spec("星月皇家女仆", TowerSkinRarity.MYTHIC, CarrotHatStyle.CROWN, 0xFF5A189A, 0xFFFFF8E8, 0xFFFFD84D, "🌙", CarrotAuraStyle.HOLY_HALO)
            )))
            // 2. 泳装 (10)
            addAll(buildTheme("swim", CarrotOutfitTheme.SWIM, CarrotDressStyle.SWIMSUIT, listOf(
                Spec("波点阳光泳装", TowerSkinRarity.FINE, CarrotHatStyle.SUN_HAT, 0xFFFF6B6B, 0xFFFFFFFF, 0xFFFFD83B, "☀️", CarrotAuraStyle.SPARKLE),
                Spec("清爽海浪泳衣", TowerSkinRarity.FINE, CarrotHatStyle.BOW, 0xFF00B4D8, 0xFFE0FBFC, 0xFFFFD166, "🌊", CarrotAuraStyle.BUBBLE),
                Spec("小黄鸭泳圈装", TowerSkinRarity.RARE, CarrotHatStyle.CAP, 0xFFFFD83B, 0xFFFF8C24, 0xFF38BDF8, "🦆", CarrotAuraStyle.BUBBLE),
                Spec("西瓜甜瓜泳装", TowerSkinRarity.FINE, CarrotHatStyle.FLOWER_CROWN, 0xFFFF4D6D, 0xFF52B788, 0xFFFFF3B0, "🍉", CarrotAuraStyle.SPARKLE),
                Spec("珊瑚贝壳泳装", TowerSkinRarity.RARE, CarrotHatStyle.FLOWER_CROWN, 0xFFFF8FA3, 0xFFFFF0F3, 0xFF72EFDD, "🐚", CarrotAuraStyle.BUBBLE),
                Spec("海军条纹泳装", TowerSkinRarity.RARE, CarrotHatStyle.CAP, 0xFF1D3557, 0xFFFFFFFF, 0xFFE63946, "⚓", CarrotAuraStyle.STARS),
                Spec("椰林草裙泳装", TowerSkinRarity.EPIC, CarrotHatStyle.SUN_HAT, 0xFF70E000, 0xFFFFD166, 0xFFFF5C8A, "🌺", CarrotAuraStyle.SAKURA),
                Spec("蜜桃果冻泳装", TowerSkinRarity.RARE, CarrotHatStyle.BOW, 0xFFFF9EBB, 0xFFFFF5E4, 0xFF4CC9F0, "🍑", CarrotAuraStyle.BUBBLE),
                Spec("霓虹沙滩女王", TowerSkinRarity.EPIC, CarrotHatStyle.SUN_HAT, 0xFFFF006E, 0xFF3A86FF, 0xFFFFBE0B, "🕶️", CarrotAuraStyle.NEON_CYBER),
                Spec("彩虹梦幻人鱼", TowerSkinRarity.MYTHIC, CarrotHatStyle.CROWN, 0xFF00C2D1, 0xFFFF99C8, 0xFFFFE66D, "🧜", CarrotAuraStyle.HOLY_HALO)
            )))
            // 3. 侦探 (10)
            addAll(buildTheme("det", CarrotOutfitTheme.DETECTIVE, CarrotDressStyle.TRENCH_COAT, listOf(
                Spec("格子风衣侦探", TowerSkinRarity.FINE, CarrotHatStyle.DEERSTALKER, 0xFFB07D4B, 0xFFE9C46A, 0xFF5E341A, "🔍", CarrotAuraStyle.SPARKLE),
                Spec("焦糖绅士侦探", TowerSkinRarity.FINE, CarrotHatStyle.FEDORA, 0xFF8C5A3C, 0xFFFFE8D6, 0xFFFFC928, "🕵️", CarrotAuraStyle.SPARKLE),
                Spec("暗夜怪盗侦探", TowerSkinRarity.RARE, CarrotHatStyle.FEDORA, 0xFF2B2D42, 0xFFE5E7EB, 0xFFE63946, "🃏", CarrotAuraStyle.STARS),
                Spec("薄荷档案员", TowerSkinRarity.FINE, CarrotHatStyle.CAP, 0xFF3D9A8B, 0xFFF1FAEE, 0xFFF4A261, "📋", CarrotAuraStyle.SPARKLE),
                Spec("玫瑰女侦探", TowerSkinRarity.RARE, CarrotHatStyle.BOW, 0xFFBC4749, 0xFFFFF1E6, 0xFFFFD166, "🌹", CarrotAuraStyle.SAKURA),
                Spec("复古怀表名探", TowerSkinRarity.RARE, CarrotHatStyle.DEERSTALKER, 0xFF6B4F3A, 0xFFEDC9AF, 0xFFFFD84D, "⌚", CarrotAuraStyle.STARS),
                Spec("雨夜风衣探长", TowerSkinRarity.EPIC, CarrotHatStyle.FEDORA, 0xFF355070, 0xFFB56576, 0xFFFFE066, "🌂", CarrotAuraStyle.MAGIC),
                Spec("金徽大警长", TowerSkinRarity.EPIC, CarrotHatStyle.CAP, 0xFF1E3A5F, 0xFFFFD83B, 0xFFFFFFFF, "🛡️", CarrotAuraStyle.HOLY_HALO),
                Spec("迷雾奇案宗师", TowerSkinRarity.EPIC, CarrotHatStyle.DEERSTALKER, 0xFF4A4E69, 0xFFF2E9E4, 0xFFFF9F1C, "📜", CarrotAuraStyle.MAGIC),
                Spec("星轨时空名探", TowerSkinRarity.MYTHIC, CarrotHatStyle.CROWN, 0xFF240046, 0xFFFFD84D, 0xFF4CC9F0, "🧭", CarrotAuraStyle.HOLY_HALO)
            )))
            // 4. 古风 (10)
            addAll(buildTheme("royal", CarrotOutfitTheme.ROYAL, CarrotDressStyle.HANFU, listOf(
                Spec("桃花粉黛汉服", TowerSkinRarity.FINE, CarrotHatStyle.HAIRPIN, 0xFFFF8FAB, 0xFFFFF0F5, 0xFFFFD166, "🌸", CarrotAuraStyle.SAKURA),
                Spec("青花瓷素雅裙", TowerSkinRarity.RARE, CarrotHatStyle.HAIRPIN, 0xFF2A6F97, 0xFFFFFFFF, 0xFF90E0EF, "🏺", CarrotAuraStyle.BUBBLE),
                Spec("竹影小侠客", TowerSkinRarity.FINE, CarrotHatStyle.HEADBAND, 0xFF2D6A4F, 0xFFD8F3DC, 0xFFFFD166, "🎋", CarrotAuraStyle.SPARKLE),
                Spec("墨梅书生袍", TowerSkinRarity.FINE, CarrotHatStyle.CAP, 0xFF3D405B, 0xFFF4F1DE, 0xFFE07A5F, "🖌️", CarrotAuraStyle.SPARKLE),
                Spec("玉兔月宫仙衣", TowerSkinRarity.RARE, CarrotHatStyle.BUNNY_EARS, 0xFFFFC8DD, 0xFFFFFBF0, 0xFFFFE66D, "🐇", CarrotAuraStyle.SAKURA),
                Spec("朱雀赤焰锦衣", TowerSkinRarity.EPIC, CarrotHatStyle.HAIRPIN, 0xFFD62828, 0xFFFFB703, 0xFFFFFFFF, "🔥", CarrotAuraStyle.FLAME),
                Spec("紫禁金銮小皇", TowerSkinRarity.EPIC, CarrotHatStyle.CROWN, 0xFFF4A261, 0xFFD62828, 0xFFFFE066, "👑", CarrotAuraStyle.HOLY_HALO),
                Spec("红妆十里凤冠", TowerSkinRarity.EPIC, CarrotHatStyle.CROWN, 0xFFC1121F, 0xFFFFD84D, 0xFFFFF3B0, "🏮", CarrotAuraStyle.SAKURA),
                Spec("敦煌飞天霓裳", TowerSkinRarity.MYTHIC, CarrotHatStyle.HALO, 0xFF2A9D8F, 0xFFFF9F1C, 0xFFFFE66D, "🪭", CarrotAuraStyle.HOLY_HALO),
                Spec("九霄龙袍萝卜", TowerSkinRarity.MYTHIC, CarrotHatStyle.CROWN, 0xFFFFB703, 0xFF9B2226, 0xFFFFF8D6, "🐉", CarrotAuraStyle.HOLY_HALO)
            )))
            // 5. 魔法 (10)
            addAll(buildTheme("magic", CarrotOutfitTheme.MAGIC, CarrotDressStyle.ROBE, listOf(
                Spec("见习星光魔女", TowerSkinRarity.FINE, CarrotHatStyle.WITCH_HAT, 0xFF5A189A, 0xFFC77DFF, 0xFFFFE66D, "🪄", CarrotAuraStyle.MAGIC),
                Spec("南瓜糖果魔女", TowerSkinRarity.FINE, CarrotHatStyle.WITCH_HAT, 0xFFFF7B00, 0xFF3C096C, 0xFFFFD83B, "🎃", CarrotAuraStyle.FLAME),
                Spec("冰晶大法师", TowerSkinRarity.RARE, CarrotHatStyle.WITCH_HAT, 0xFF0096C7, 0xFFCAF0F8, 0xFFFFFFFF, "❄️", CarrotAuraStyle.FROST),
                Spec("火焰占星袍", TowerSkinRarity.RARE, CarrotHatStyle.WITCH_HAT, 0xFFE63946, 0xFFFFB703, 0xFFFFF3B0, "☄️", CarrotAuraStyle.FLAME),
                Spec("森林德鲁伊", TowerSkinRarity.FINE, CarrotHatStyle.FLOWER_CROWN, 0xFF38B000, 0xFFCCFF33, 0xFFFFD166, "🍃", CarrotAuraStyle.SPARKLE),
                Spec("粉彩魔法少女", TowerSkinRarity.RARE, CarrotHatStyle.BOW, 0xFFFF5C8A, 0xFFFFF0F6, 0xFFFFE066, "💖", CarrotAuraStyle.BUBBLE),
                Spec("雷电魔导士", TowerSkinRarity.EPIC, CarrotHatStyle.WITCH_HAT, 0xFF4361EE, 0xFFFFD83B, 0xFF4CC9F0, "⚡", CarrotAuraStyle.NEON_CYBER),
                Spec("月影塔罗师", TowerSkinRarity.EPIC, CarrotHatStyle.HALO, 0xFF3A0CA3, 0xFFF72585, 0xFFFFE599, "🔮", CarrotAuraStyle.MAGIC),
                Spec("棱光大贤者", TowerSkinRarity.EPIC, CarrotHatStyle.CROWN, 0xFF7209B7, 0xFF4CC9F0, 0xFFFFFFFF, "💎", CarrotAuraStyle.HOLY_HALO),
                Spec("宇宙创世星神", TowerSkinRarity.MYTHIC, CarrotHatStyle.HALO, 0xFF1B193F, 0xFFFFD84D, 0xFF64DFDF, "🌌", CarrotAuraStyle.HOLY_HALO)
            )))
            // 6. 职业 (10)
            addAll(buildTheme("job", CarrotOutfitTheme.JOB, CarrotDressStyle.UNIFORM, listOf(
                Spec("甜点小厨师", TowerSkinRarity.FINE, CarrotHatStyle.CHEF_HAT, 0xFFFFFFFF, 0xFFFF9F1C, 0xFFE63946, "🍰", CarrotAuraStyle.SPARKLE),
                Spec("白衣小医生", TowerSkinRarity.FINE, CarrotHatStyle.CAP, 0xFFF8FAFC, 0xFF38BDF8, 0xFFFF4D6D, "🩺", CarrotAuraStyle.SPARKLE),
                Spec("阳光消防员", TowerSkinRarity.RARE, CarrotHatStyle.HARD_HAT, 0xFFE63946, 0xFFFFD83B, 0xFF2B2D42, "🚒", CarrotAuraStyle.FLAME),
                Spec("帅气小飞行员", TowerSkinRarity.RARE, CarrotHatStyle.HELMET, 0xFF457B9D, 0xFFF1FAEE, 0xFFFFB703, "✈️", CarrotAuraStyle.STARS),
                Spec("邮差送信员", TowerSkinRarity.FINE, CarrotHatStyle.CAP, 0xFF2D6A4F, 0xFFFFD166, 0xFFFFFFFF, "📮", CarrotAuraStyle.SPARKLE),
                Spec("花园小园丁", TowerSkinRarity.FINE, CarrotHatStyle.SUN_HAT, 0xFF70E000, 0xFFBC6C25, 0xFFFFE66D, "🌻", CarrotAuraStyle.SPARKLE),
                Spec("咖啡拉花师", TowerSkinRarity.RARE, CarrotHatStyle.CAP, 0xFF6F4E37, 0xFFFFF5E1, 0xFF52B788, "🧋", CarrotAuraStyle.BUBBLE),
                Spec("工程安全帽", TowerSkinRarity.RARE, CarrotHatStyle.HARD_HAT, 0xFFFFC300, 0xFF495057, 0xFFFFFFFF, "🔧", CarrotAuraStyle.STARS),
                Spec("交响大指挥家", TowerSkinRarity.EPIC, CarrotHatStyle.FEDORA, 0xFF1F2421, 0xFFFFFFFF, 0xFFFFD84D, "🎻", CarrotAuraStyle.MAGIC),
                Spec("银河总船长", TowerSkinRarity.MYTHIC, CarrotHatStyle.CROWN, 0xFF023E8A, 0xFFFFD84D, 0xFF90E0EF, "🎖️", CarrotAuraStyle.HOLY_HALO)
            )))
            // 7. 节日 (10)
            addAll(buildTheme("fest", CarrotOutfitTheme.FESTIVAL, CarrotDressStyle.FESTIVAL_COAT, listOf(
                Spec("圣诞小红帽", TowerSkinRarity.FINE, CarrotHatStyle.SANTA_HAT, 0xFFD62828, 0xFFFFFFFF, 0xFF2D6A4F, "🎁", CarrotAuraStyle.SPARKLE),
                Spec("新春红灯笼", TowerSkinRarity.RARE, CarrotHatStyle.BUNNY_EARS, 0xFFE63946, 0xFFFFD83B, 0xFFFFF3B0, "🧧", CarrotAuraStyle.FLAME),
                Spec("端午青粽叶", TowerSkinRarity.FINE, CarrotHatStyle.FLOWER_CROWN, 0xFF38B000, 0xFFFFF3B0, 0xFFFF8C24, "🍙", CarrotAuraStyle.SPARKLE),
                Spec("中秋花灯兔", TowerSkinRarity.RARE, CarrotHatStyle.BUNNY_EARS, 0xFFFFB703, 0xFFFFF8E1, 0xFFFF5C8A, "🥮", CarrotAuraStyle.SAKURA),
                Spec("万圣小幽灵", TowerSkinRarity.FINE, CarrotHatStyle.WITCH_HAT, 0xFF6C5CE7, 0xFFFFFFFF, 0xFFFF9F1C, "👻", CarrotAuraStyle.MAGIC),
                Spec("圣诞麋鹿袍", TowerSkinRarity.RARE, CarrotHatStyle.CAT_EARS, 0xFF9C6644, 0xFFE63946, 0xFFFFE66D, "🦌", CarrotAuraStyle.SPARKLE),
                Spec("樱花祭浴衣", TowerSkinRarity.EPIC, CarrotHatStyle.FLOWER_CROWN, 0xFFFF85A1, 0xFFFFF0F3, 0xFF72EFDD, "🎐", CarrotAuraStyle.SAKURA),
                Spec("七夕鹊桥裳", TowerSkinRarity.EPIC, CarrotHatStyle.HALO, 0xFF5E60CE, 0xFFFFC8DD, 0xFFFFE66D, "✨", CarrotAuraStyle.STARS),
                Spec("狂欢彩虹小丑", TowerSkinRarity.EPIC, CarrotHatStyle.CAP, 0xFFFF006E, 0xFFFFBE0B, 0xFF3A86FF, "🎪", CarrotAuraStyle.NEON_CYBER),
                Spec("鎏金跨年礼装", TowerSkinRarity.MYTHIC, CarrotHatStyle.CROWN, 0xFFFF9F1C, 0xFFFFF8D6, 0xFFD62828, "🎆", CarrotAuraStyle.HOLY_HALO)
            )))
            // 8. 运动 (10)
            addAll(buildTheme("sport", CarrotOutfitTheme.SPORT, CarrotDressStyle.JERSEY, listOf(
                Spec("灌篮小队长", TowerSkinRarity.FINE, CarrotHatStyle.HEADBAND, 0xFFFF6B35, 0xFF2B2D42, 0xFFFFFFFF, "🏀", CarrotAuraStyle.FLAME),
                Spec("绿茵射手王", TowerSkinRarity.FINE, CarrotHatStyle.HEADBAND, 0xFF2EC4B6, 0xFFFFFFFF, 0xFFFFD83B, "⚽", CarrotAuraStyle.SPARKLE),
                Spec("网球活力裙", TowerSkinRarity.FINE, CarrotHatStyle.CAP, 0xFFAACC00, 0xFFFFFFFF, 0xFFFF5C8A, "🎾", CarrotAuraStyle.SPARKLE),
                Spec("滑板酷街头", TowerSkinRarity.RARE, CarrotHatStyle.CAP, 0xFF3A86FF, 0xFFFFBE0B, 0xFFFFFFFF, "🛹", CarrotAuraStyle.NEON_CYBER),
                Spec("泳池冲刺镜", TowerSkinRarity.FINE, CarrotHatStyle.HEADBAND, 0xFF00B4D8, 0xFF90E0EF, 0xFFFF8C24, "🏊", CarrotAuraStyle.BUBBLE),
                Spec("啦啦队花球", TowerSkinRarity.RARE, CarrotHatStyle.BOW, 0xFFFF4D6D, 0xFFFFFFFF, 0xFFFFE066, "📣", CarrotAuraStyle.BUBBLE),
                Spec("滑雪护目镜", TowerSkinRarity.RARE, CarrotHatStyle.HELMET, 0xFF48CAE4, 0xFFFF5C8A, 0xFFFFFFFF, "⛷️", CarrotAuraStyle.FROST),
                Spec("拳击金腰带", TowerSkinRarity.EPIC, CarrotHatStyle.HEADBAND, 0xFFD62828, 0xFFFFD84D, 0xFF2B2D42, "🥊", CarrotAuraStyle.FLAME),
                Spec("极速赛车手", TowerSkinRarity.EPIC, CarrotHatStyle.HELMET, 0xFFE63946, 0xFFFFFFFF, 0xFF1D3557, "🏎️", CarrotAuraStyle.NEON_CYBER),
                Spec("奥运金冠之星", TowerSkinRarity.MYTHIC, CarrotHatStyle.CROWN, 0xFFFFC300, 0xFFFFFFFF, 0xFF0096C7, "🏆", CarrotAuraStyle.HOLY_HALO)
            )))
            // 9. 童话 (10)
            addAll(buildTheme("fairy", CarrotOutfitTheme.FAIRY, CarrotDressStyle.BALLGOWN, listOf(
                Spec("小红帽斗篷", TowerSkinRarity.FINE, CarrotHatStyle.BOW, 0xFFD62828, 0xFFFFF8E8, 0xFF70E000, "🧺", CarrotAuraStyle.SPARKLE),
                Spec("白雪甜心裙", TowerSkinRarity.RARE, CarrotHatStyle.BOW, 0xFF1D3557, 0xFFFFD83B, 0xFFE63946, "🍎", CarrotAuraStyle.BUBBLE),
                Spec("爱丽丝蓝裙", TowerSkinRarity.RARE, CarrotHatStyle.BOW, 0xFF4EA8DE, 0xFFFFFFFF, 0xFFFFE066, "🫖", CarrotAuraStyle.STARS),
                Spec("青蛙小王子", TowerSkinRarity.FINE, CarrotHatStyle.CROWN, 0xFF52B788, 0xFFCCFF33, 0xFFFFD83B, "🐸", CarrotAuraStyle.SPARKLE),
                Spec("小木偶背带", TowerSkinRarity.FINE, CarrotHatStyle.CAP, 0xFF0096C7, 0xFFFFB703, 0xFFE63946, "🧸", CarrotAuraStyle.SPARKLE),
                Spec("睡美人粉袍", TowerSkinRarity.RARE, CarrotHatStyle.CROWN, 0xFFFF85A1, 0xFFFFF0F3, 0xFFFFD84D, "💤", CarrotAuraStyle.SAKURA),
                Spec("糖果屋精灵", TowerSkinRarity.EPIC, CarrotHatStyle.FLOWER_CROWN, 0xFFFF9F1C, 0xFFFFC8DD, 0xFF72EFDD, "🍭", CarrotAuraStyle.BUBBLE),
                Spec("梦幻胡桃夹子", TowerSkinRarity.EPIC, CarrotHatStyle.CAP, 0xFF9B2226, 0xFFFFD83B, 0xFF0A9396, "🥁", CarrotAuraStyle.STARS),
                Spec("水晶灰姑娘", TowerSkinRarity.EPIC, CarrotHatStyle.CROWN, 0xFF90E0EF, 0xFFFFFFFF, 0xFFFFE66D, "👠", CarrotAuraStyle.FROST),
                Spec("黄金天鹅公主", TowerSkinRarity.MYTHIC, CarrotHatStyle.HALO, 0xFFFFF8E1, 0xFFFFD84D, 0xFFFF99C8, "🦢", CarrotAuraStyle.HOLY_HALO)
            )))
            // 10. 星际 (10)
            addAll(buildTheme("scifi", CarrotOutfitTheme.SCIFI, CarrotDressStyle.SPACE_SUIT, listOf(
                Spec("宇航小白兔", TowerSkinRarity.FINE, CarrotHatStyle.ASTRONAUT, 0xFFF8FAFC, 0xFFFF8C24, 0xFF38BDF8, "👨‍🚀", CarrotAuraStyle.SPARKLE),
                Spec("像素复古装", TowerSkinRarity.FINE, CarrotHatStyle.HEADBAND, 0xFF39C95A, 0xFF1F2937, 0xFFFFD83B, "👾", CarrotAuraStyle.NEON_CYBER),
                Spec("赛博霓虹衣", TowerSkinRarity.RARE, CarrotHatStyle.CAT_EARS, 0xFF0F172A, 0xFF22D3EE, 0xFFF472B6, "🎧", CarrotAuraStyle.NEON_CYBER),
                Spec("蒸汽齿轮风", TowerSkinRarity.RARE, CarrotHatStyle.FEDORA, 0xFF78350F, 0xFFF59E0B, 0xFFFDE68A, "⚙️", CarrotAuraStyle.STARS),
                Spec("机甲先锋甲", TowerSkinRarity.RARE, CarrotHatStyle.HELMET, 0xFF475569, 0xFFEF4444, 0xFFFACC15, "🤖", CarrotAuraStyle.FLAME),
                Spec("激光骑士铠", TowerSkinRarity.EPIC, CarrotHatStyle.HELMET, 0xFF1E40AF, 0xFF38BDF8, 0xFFFFFFFF, "⚔️", CarrotAuraStyle.NEON_CYBER),
                Spec("全息偶像裙", TowerSkinRarity.EPIC, CarrotHatStyle.CAT_EARS, 0xFFEC4899, 0xFF67E8F9, 0xFFFEF08A, "🎤", CarrotAuraStyle.BUBBLE),
                Spec("量子光翼装", TowerSkinRarity.EPIC, CarrotHatStyle.HALO, 0xFF6366F1, 0xFFA5F3FC, 0xFFFFFFFF, "🪽", CarrotAuraStyle.MAGIC),
                Spec("星云指挥官", TowerSkinRarity.MYTHIC, CarrotHatStyle.CROWN, 0xFF312E81, 0xFFF472B6, 0xFFFDE047, "🌠", CarrotAuraStyle.HOLY_HALO),
                Spec("银河创世机神", TowerSkinRarity.MYTHIC, CarrotHatStyle.ASTRONAUT, 0xFF090D2E, 0xFFFFD84D, 0xFF22D3EE, "🪐", CarrotAuraStyle.HOLY_HALO)
            )))
        }
    }

    private val byIdMap: Map<String, CarrotOutfit> by lazy {
        (listOf(DEFAULT) + POOL_OUTFITS).associateBy { it.id }
    }

    fun findById(id: String): CarrotOutfit {
        if (id == DEFAULT_ID) return DEFAULT
        if (id.startsWith("mix:")) {
            return CarrotApparelCatalog.assembleFromMixId(id)
        }
        val direct = byIdMap[id]
        if (direct != null) return direct

        // If it's an apparel item ID (e.g. hat_maid_1, dress_swim_2), return preview outfit for it
        val item = CarrotApparelCatalog.findItem(id)
        if (item != null) {
            return CarrotApparelCatalog.previewOutfitForItem(item)
        }
        return DEFAULT
    }
}

/**
 * 奇迹暖暖式全量服装与配件库（头部、服装、随身手持、气场光环、整套套装）
 */
object CarrotApparelCatalog {

    const val DEFAULT_HAT_ID = "classic_hat"
    const val DEFAULT_DRESS_ID = "classic_dress"
    const val DEFAULT_PROP_ID = "classic_prop"
    const val DEFAULT_AURA_ID = "classic_aura"

    val DEFAULT_HAT = CarrotApparelItem(
        id = DEFAULT_HAT_ID,
        name = "天然小绿叶",
        category = ApparelCategory.HAT,
        rarity = TowerSkinRarity.FINE,
        theme = CarrotOutfitTheme.FAIRY,
        iconEmoji = "🌱",
        desc = "小萝卜头顶天然生长、青翠欲滴的鲜嫩绿叶",
        hatStyle = CarrotHatStyle.NONE
    )

    val DEFAULT_DRESS = CarrotApparelItem(
        id = DEFAULT_DRESS_ID,
        name = "元气蜜橙身",
        category = ApparelCategory.DRESS,
        rarity = TowerSkinRarity.FINE,
        theme = CarrotOutfitTheme.FAIRY,
        iconEmoji = "🥕",
        desc = "天然饱满清甜的橙红胡萝卜本真造型",
        dressStyle = CarrotDressStyle.CLASSIC
    )

    val DEFAULT_PROP = CarrotApparelItem(
        id = DEFAULT_PROP_ID,
        name = "甜脆胡萝卜",
        category = ApparelCategory.PROP,
        rarity = TowerSkinRarity.FINE,
        theme = CarrotOutfitTheme.FAIRY,
        iconEmoji = "🥕",
        desc = "常伴身旁的元气甜脆小萝卜随身道具",
        propEmoji = "🥕"
    )

    val DEFAULT_AURA = CarrotApparelItem(
        id = DEFAULT_AURA_ID,
        name = "清新自然",
        category = ApparelCategory.AURA,
        rarity = TowerSkinRarity.FINE,
        theme = CarrotOutfitTheme.FAIRY,
        iconEmoji = "⚪",
        desc = "天然质朴、无附加魔法光晕的自然气息",
        auraStyle = CarrotAuraStyle.NONE
    )

    val HATS: List<CarrotApparelItem> by lazy {
        listOf(DEFAULT_HAT) + CarrotOutfitCatalog.POOL_OUTFITS.map { o ->
            CarrotApparelItem(
                id = "hat_${o.id}",
                name = "${o.name.take(4)}·${o.hatStyle.name.lowercase().replace('_', ' ').take(6)}发饰",
                category = ApparelCategory.HAT,
                rarity = o.rarity,
                theme = o.theme,
                iconEmoji = when (o.hatStyle) {
                    CarrotHatStyle.CAT_EARS -> "🐱"
                    CarrotHatStyle.BUNNY_EARS -> "🐰"
                    CarrotHatStyle.CROWN -> "👑"
                    CarrotHatStyle.WITCH_HAT -> "🧙"
                    CarrotHatStyle.SUN_HAT -> "👒"
                    CarrotHatStyle.FLOWER_CROWN -> "🌸"
                    CarrotHatStyle.ASTRONAUT, CarrotHatStyle.HELMET -> "🪖"
                    CarrotHatStyle.BOW -> "🎀"
                    CarrotHatStyle.CHEF_HAT -> "🧑‍🍳"
                    CarrotHatStyle.HALO -> "😇"
                    else -> "🧢"
                },
                desc = "来自【${o.name}】的特色头部饰品",
                hatStyle = o.hatStyle,
                primaryHex = o.primaryHex,
                secondaryHex = o.secondaryHex,
                accentHex = o.accentHex,
                parentSetId = o.id
            )
        }
    }

    val DRESSES: List<CarrotApparelItem> by lazy {
        listOf(DEFAULT_DRESS) + CarrotOutfitCatalog.POOL_OUTFITS.map { o ->
            CarrotApparelItem(
                id = "dress_${o.id}",
                name = "${o.name}·华服",
                category = ApparelCategory.DRESS,
                rarity = o.rarity,
                theme = o.theme,
                iconEmoji = when (o.dressStyle) {
                    CarrotDressStyle.MAID_APRON -> "👗"
                    CarrotDressStyle.SWIMSUIT -> "🩱"
                    CarrotDressStyle.TRENCH_COAT -> "🧥"
                    CarrotDressStyle.HANFU -> "👘"
                    CarrotDressStyle.ROBE -> "🪄"
                    CarrotDressStyle.UNIFORM -> "👔"
                    CarrotDressStyle.BALLGOWN -> "💃"
                    CarrotDressStyle.SPACE_SUIT -> "🚀"
                    else -> "👕"
                },
                desc = "来自【${o.name}】的主题身体服饰",
                dressStyle = o.dressStyle,
                primaryHex = o.primaryHex,
                secondaryHex = o.secondaryHex,
                accentHex = o.accentHex,
                parentSetId = o.id
            )
        }
    }

    val PROPS: List<CarrotApparelItem> by lazy {
        listOf(DEFAULT_PROP) + CarrotOutfitCatalog.POOL_OUTFITS.map { o ->
            CarrotApparelItem(
                id = "prop_${o.id}",
                name = "${o.name.take(4)}·${o.propEmoji}随身手持",
                category = ApparelCategory.PROP,
                rarity = o.rarity,
                theme = o.theme,
                iconEmoji = o.propEmoji,
                desc = "【${o.name}】的萌趣专属手持配件",
                propEmoji = o.propEmoji,
                primaryHex = o.primaryHex,
                secondaryHex = o.secondaryHex,
                accentHex = o.accentHex,
                parentSetId = o.id
            )
        }
    }

    val AURAS: List<CarrotApparelItem> by lazy {
        listOf(DEFAULT_AURA) + listOf(
            CarrotApparelItem("aura_sparkle", "璀璨星光", ApparelCategory.AURA, TowerSkinRarity.FINE, CarrotOutfitTheme.FAIRY, "✨", "金色流星点缀的璀璨星芒光芒", auraStyle = CarrotAuraStyle.SPARKLE),
            CarrotApparelItem("aura_sakura", "落樱飞舞", ApparelCategory.AURA, TowerSkinRarity.RARE, CarrotOutfitTheme.ROYAL, "🌸", "柔美粉樱花瓣随风轻盈环绕", auraStyle = CarrotAuraStyle.SAKURA),
            CarrotApparelItem("aura_bubble", "梦幻泡泡", ApparelCategory.AURA, TowerSkinRarity.RARE, CarrotOutfitTheme.SWIM, "🫧", "七彩轻盈的水晶气泡在身侧浮动", auraStyle = CarrotAuraStyle.BUBBLE),
            CarrotApparelItem("aura_stars", "群星璀璨", ApparelCategory.AURA, TowerSkinRarity.RARE, CarrotOutfitTheme.SPORT, "⭐", "闪耀动感的四芒星耀光芒", auraStyle = CarrotAuraStyle.STARS),
            CarrotApparelItem("aura_flame", "炽热烈焰", ApparelCategory.AURA, TowerSkinRarity.EPIC, CarrotOutfitTheme.FESTIVAL, "🔥", "升腾欢跃的暖橙烈火星火", auraStyle = CarrotAuraStyle.FLAME),
            CarrotApparelItem("aura_neon", "赛博脉冲", ApparelCategory.AURA, TowerSkinRarity.EPIC, CarrotOutfitTheme.SCIFI, "🌐", "青粉双色赛博光环脉冲波纹", auraStyle = CarrotAuraStyle.NEON_CYBER),
            CarrotApparelItem("aura_magic", "奥术秘阵", ApparelCategory.AURA, TowerSkinRarity.EPIC, CarrotOutfitTheme.MAGIC, "🔮", "神秘紫色符文与星轨秘法回旋", auraStyle = CarrotAuraStyle.MAGIC),
            CarrotApparelItem("aura_frost", "冰晶雪华", ApparelCategory.AURA, TowerSkinRarity.EPIC, CarrotOutfitTheme.FAIRY, "❄️", "晶莹剔透的极寒霜雪冰花", auraStyle = CarrotAuraStyle.FROST),
            CarrotApparelItem("aura_holy", "神圣光环", ApparelCategory.AURA, TowerSkinRarity.MYTHIC, CarrotOutfitTheme.ROYAL, "👑", "至尊神圣的金辉日光冕与圣光环", auraStyle = CarrotAuraStyle.HOLY_HALO)
        )
    }

    val SETS: List<CarrotApparelItem> by lazy {
        listOf(
            CarrotApparelItem(
                id = CarrotOutfitCatalog.DEFAULT_ID,
                name = CarrotOutfitCatalog.DEFAULT.name,
                category = ApparelCategory.SET,
                rarity = TowerSkinRarity.FINE,
                theme = CarrotOutfitTheme.FAIRY,
                iconEmoji = "🥕",
                desc = "初始天然经典小萝卜造型",
                hatStyle = CarrotHatStyle.NONE,
                dressStyle = CarrotDressStyle.CLASSIC,
                propEmoji = "🥕",
                auraStyle = CarrotAuraStyle.NONE
            )
        ) + CarrotOutfitCatalog.POOL_OUTFITS.map { o ->
            CarrotApparelItem(
                id = o.id,
                name = o.name,
                category = ApparelCategory.SET,
                rarity = o.rarity,
                theme = o.theme,
                iconEmoji = o.propEmoji,
                desc = "${o.theme.label}系列豪华完整套装（包含头饰+华服+手持+特效）",
                hatStyle = o.hatStyle,
                dressStyle = o.dressStyle,
                propEmoji = o.propEmoji,
                auraStyle = o.auraStyle,
                primaryHex = o.primaryHex,
                secondaryHex = o.secondaryHex,
                accentHex = o.accentHex,
                parentSetId = o.id
            )
        }
    }

    val ALL_ITEMS: List<CarrotApparelItem> by lazy {
        HATS + DRESSES + PROPS + AURAS + SETS
    }

    private val byIdMap: Map<String, CarrotApparelItem> by lazy {
        ALL_ITEMS.associateBy { it.id }
    }

    fun findItem(id: String): CarrotApparelItem? = byIdMap[id]

    fun createMixId(hatId: String, dressId: String, propId: String, auraId: String): String =
        "mix:h=$hatId:d=$dressId:p=$propId:a=$auraId"

    data class MixParts(
        val hatId: String,
        val dressId: String,
        val propId: String,
        val auraId: String
    )

    fun parseMixId(id: String): MixParts {
        if (!id.startsWith("mix:")) {
            // It's a set ID or classic
            val set = CarrotOutfitCatalog.findById(id)
            return MixParts(
                hatId = set.hatId ?: DEFAULT_HAT_ID,
                dressId = set.dressId ?: DEFAULT_DRESS_ID,
                propId = set.propId ?: DEFAULT_PROP_ID,
                auraId = set.auraId ?: DEFAULT_AURA_ID
            )
        }
        var h = DEFAULT_HAT_ID
        var d = DEFAULT_DRESS_ID
        var p = DEFAULT_PROP_ID
        var a = DEFAULT_AURA_ID
        id.removePrefix("mix:").split(":").forEach { seg ->
            val kv = seg.split("=", limit = 2)
            if (kv.size == 2) {
                when (kv[0]) {
                    "h" -> h = kv[1]
                    "d" -> d = kv[1]
                    "p" -> p = kv[1]
                    "a" -> a = kv[1]
                }
            }
        }
        return MixParts(h, d, p, a)
    }

    fun assembleFromMixId(mixId: String): CarrotOutfit {
        val parts = parseMixId(mixId)
        val hatItem = findItem(parts.hatId) ?: DEFAULT_HAT
        val dressItem = findItem(parts.dressId) ?: DEFAULT_DRESS
        val propItem = findItem(parts.propId) ?: DEFAULT_PROP
        val auraItem = findItem(parts.auraId) ?: DEFAULT_AURA

        val p = if (dressItem.id != DEFAULT_DRESS_ID) dressItem.primaryHex else hatItem.primaryHex
        val s = if (dressItem.id != DEFAULT_DRESS_ID) dressItem.secondaryHex else hatItem.secondaryHex
        val acc = if (hatItem.id != DEFAULT_HAT_ID) hatItem.accentHex else dressItem.accentHex

        val mixRarity = maxOf(
            hatItem.rarity,
            dressItem.rarity,
            propItem.rarity,
            auraItem.rarity
        )

        return CarrotOutfit(
            id = mixId,
            name = "${hatItem.name.take(2)}${dressItem.name.take(2)}混搭",
            theme = dressItem.theme,
            rarity = mixRarity,
            hatStyle = hatItem.hatStyle,
            dressStyle = dressItem.dressStyle,
            primaryHex = p,
            secondaryHex = s,
            accentHex = acc,
            propEmoji = propItem.propEmoji,
            hasSparkle = auraItem.auraStyle != CarrotAuraStyle.NONE || mixRarity == TowerSkinRarity.EPIC || mixRarity == TowerSkinRarity.MYTHIC,
            auraStyle = auraItem.auraStyle,
            hatId = hatItem.id,
            dressId = dressItem.id,
            propId = propItem.id,
            auraId = auraItem.id
        )
    }

    fun previewOutfitForItem(item: CarrotApparelItem): CarrotOutfit = when (item.category) {
        ApparelCategory.HAT -> CarrotOutfit(
            id = item.id,
            name = item.name,
            theme = item.theme,
            rarity = item.rarity,
            hatStyle = item.hatStyle,
            dressStyle = CarrotDressStyle.CLASSIC,
            primaryHex = item.primaryHex,
            secondaryHex = item.secondaryHex,
            accentHex = item.accentHex,
            propEmoji = "🥕",
            auraStyle = CarrotAuraStyle.NONE
        )
        ApparelCategory.DRESS -> CarrotOutfit(
            id = item.id,
            name = item.name,
            theme = item.theme,
            rarity = item.rarity,
            hatStyle = CarrotHatStyle.NONE,
            dressStyle = item.dressStyle,
            primaryHex = item.primaryHex,
            secondaryHex = item.secondaryHex,
            accentHex = item.accentHex,
            propEmoji = "🥕",
            auraStyle = CarrotAuraStyle.NONE
        )
        ApparelCategory.PROP -> CarrotOutfit(
            id = item.id,
            name = item.name,
            theme = item.theme,
            rarity = item.rarity,
            hatStyle = CarrotHatStyle.NONE,
            dressStyle = CarrotDressStyle.CLASSIC,
            primaryHex = 0xFFFF8A1F,
            secondaryHex = 0xFFFFE066,
            accentHex = 0xFF39C95A,
            propEmoji = item.propEmoji,
            auraStyle = CarrotAuraStyle.NONE
        )
        ApparelCategory.AURA -> CarrotOutfit(
            id = item.id,
            name = item.name,
            theme = item.theme,
            rarity = item.rarity,
            hatStyle = CarrotHatStyle.NONE,
            dressStyle = CarrotDressStyle.CLASSIC,
            primaryHex = 0xFFFF8A1F,
            secondaryHex = 0xFFFFE066,
            accentHex = 0xFF39C95A,
            propEmoji = "🥕",
            hasSparkle = true,
            auraStyle = item.auraStyle
        )
        ApparelCategory.SET -> CarrotOutfitCatalog.findById(item.parentSetId ?: item.id)
    }

    fun isItemUnlocked(unlockedSet: Set<String>, itemId: String): Boolean {
        if (itemId == CarrotOutfitCatalog.DEFAULT_ID ||
            itemId == DEFAULT_HAT_ID ||
            itemId == DEFAULT_DRESS_ID ||
            itemId == DEFAULT_PROP_ID ||
            itemId == DEFAULT_AURA_ID
        ) return true

        if (itemId in unlockedSet) return true
        val item = findItem(itemId)
        if (item?.parentSetId != null && item.parentSetId in unlockedSet) return true
        if (item?.category == ApparelCategory.AURA && item.auraStyle != CarrotAuraStyle.NONE) {
            val matchingSetUnlocked = unlockedSet.any { setId ->
                val set = CarrotOutfitCatalog.findById(setId)
                set.auraStyle == item.auraStyle
            }
            if (matchingSetUnlocked) return true
        }
        return false
    }

    /**
     * All items eligible to be pulled from the Grand Miracle Nikki Mixed Gacha Pool!
     */
    val GACHA_POOL_ITEMS: List<CarrotApparelItem> by lazy {
        ALL_ITEMS.filter {
            it.id != CarrotOutfitCatalog.DEFAULT_ID &&
                it.id != DEFAULT_HAT_ID &&
                it.id != DEFAULT_DRESS_ID &&
                it.id != DEFAULT_PROP_ID &&
                it.id != DEFAULT_AURA_ID
        }
    }
}

/**
 * 奇迹暖暖式衣服配件大混池 (Grand Apparel Mix Pool)
 * 可抽取头部配件、主题华服、随身道具、气场光环与豪华整套大奖！
 */
object CarrotOutfitGachaPool {
    const val SINGLE_COST = 40
    const val TEN_COST = 360
    const val PITY_LIMIT = 40

    fun rollOne(
        pityCount: Int,
        ownedIds: Set<String>
    ): GachaPullResult {
        val forceHigh = pityCount >= PITY_LIMIT - 1
        val r = Random.nextFloat()
        val targetRarity = when {
            forceHigh && r < 0.20f -> TowerSkinRarity.MYTHIC
            forceHigh -> TowerSkinRarity.EPIC
            r < 0.006f -> TowerSkinRarity.MYTHIC
            r < 0.030f -> TowerSkinRarity.EPIC
            r < 0.400f -> TowerSkinRarity.RARE
            else -> TowerSkinRarity.FINE
        }

        // Weighted category drop: 35% Dress, 30% Hat, 20% Prop, 10% Aura, 5% Jackpot Set!
        val catRoll = Random.nextFloat()
        val targetCategory = when {
            catRoll < 0.05f -> ApparelCategory.SET
            catRoll < 0.40f -> ApparelCategory.DRESS
            catRoll < 0.70f -> ApparelCategory.HAT
            catRoll < 0.90f -> ApparelCategory.PROP
            else -> ApparelCategory.AURA
        }

        val candidates = CarrotApparelCatalog.GACHA_POOL_ITEMS.filter {
            it.rarity == targetRarity && it.category == targetCategory
        }.ifEmpty {
            CarrotApparelCatalog.GACHA_POOL_ITEMS.filter { it.rarity == targetRarity }
        }.ifEmpty {
            CarrotApparelCatalog.GACHA_POOL_ITEMS
        }

        val chosen = candidates.random()
        val isDup = CarrotApparelCatalog.isItemUnlocked(ownedIds, chosen.id)

        return GachaPullResult(
            kind = GachaItemKind.CARROT_OUTFIT,
            title = chosen.name,
            subtitle = if (isDup) "重复外观 · 可分解+${chosen.rarity.salvageDust}金晶" else "${chosen.category.emoji}${chosen.category.label} · ${chosen.theme.label} · ${chosen.rarity.label}",
            rarityColorHex = when (chosen.rarity) {
                TowerSkinRarity.MYTHIC -> 0xFFFF3E6C
                TowerSkinRarity.EPIC -> 0xFFFF8C24
                TowerSkinRarity.RARE -> 0xFF8A4DB8
                TowerSkinRarity.FINE -> 0xFF2C93D6
            },
            isDuplicateRefund = isDup,
            carrotOutfitId = chosen.id
        )
    }
}
