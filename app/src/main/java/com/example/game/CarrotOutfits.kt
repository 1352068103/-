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
    val hasSparkle: Boolean = false
)

/**
 * 100 collectible Carrot Hero outfits across 10 themes + 1 classic default!
 */
object CarrotOutfitCatalog {

    val DEFAULT_ID = "classic"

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
        propEmoji = "🥕"
    )

    private data class Spec(
        val name: String,
        val rarity: TowerSkinRarity,
        val hat: CarrotHatStyle,
        val p: Long,
        val s: Long,
        val a: Long,
        val prop: String
    )

    private fun buildTheme(
        prefix: String,
        theme: CarrotOutfitTheme,
        dress: CarrotDressStyle,
        specs: List<Spec>
    ): List<CarrotOutfit> = specs.mapIndexed { idx, sp ->
        CarrotOutfit(
            id = "${prefix}_${idx + 1}",
            name = sp.name,
            theme = theme,
            rarity = sp.rarity,
            hatStyle = sp.hat,
            dressStyle = dress,
            primaryHex = sp.p,
            secondaryHex = sp.s,
            accentHex = sp.a,
            propEmoji = sp.prop,
            hasSparkle = sp.rarity == TowerSkinRarity.EPIC || sp.rarity == TowerSkinRarity.MYTHIC
        )
    }

    val POOL_OUTFITS: List<CarrotOutfit> by lazy {
        buildList {
            // 1. 女仆装 (10)
            addAll(buildTheme("maid", CarrotOutfitTheme.MAID, CarrotDressStyle.MAID_APRON, listOf(
                Spec("经典黑白女仆", TowerSkinRarity.FINE, CarrotHatStyle.MAID_FRILL, 0xFF2D2A32, 0xFFFFFFFF, 0xFFFF85A1, "🎀"),
                Spec("草莓甜心女仆", TowerSkinRarity.RARE, CarrotHatStyle.MAID_FRILL, 0xFFFF6B9D, 0xFFFFFFFF, 0xFFFFD166, "🍓"),
                Spec("抹茶奶霜女仆", TowerSkinRarity.FINE, CarrotHatStyle.MAID_FRILL, 0xFF52B788, 0xFFFFFBF0, 0xFFFFC8DD, "🍵"),
                Spec("巧克力可可女仆", TowerSkinRarity.FINE, CarrotHatStyle.BOW, 0xFF6F4E37, 0xFFFFF3E0, 0xFFFFB703, "🍫"),
                Spec("蓝莓蕾丝女仆", TowerSkinRarity.RARE, CarrotHatStyle.MAID_FRILL, 0xFF4F6DF5, 0xFFFFFFFF, 0xFF90E0EF, "🫐"),
                Spec("兔耳咖啡女仆", TowerSkinRarity.RARE, CarrotHatStyle.BUNNY_EARS, 0xFFFF8FAB, 0xFFFFFBF5, 0xFF5E341A, "☕"),
                Spec("猫耳铃铛女仆", TowerSkinRarity.EPIC, CarrotHatStyle.CAT_EARS, 0xFF3C2F4F, 0xFFFFE5F1, 0xFFFFD83B, "🔔"),
                Spec("薄荷气泡女仆", TowerSkinRarity.RARE, CarrotHatStyle.MAID_FRILL, 0xFF2EC4B6, 0xFFFFFFFF, 0xFFFFF3B0, "🧁"),
                Spec("樱花执事女仆", TowerSkinRarity.EPIC, CarrotHatStyle.FLOWER_CROWN, 0xFFFF99C8, 0xFFFFF5FA, 0xFFFFC300, "🌸"),
                Spec("星月皇家女仆", TowerSkinRarity.MYTHIC, CarrotHatStyle.CROWN, 0xFF5A189A, 0xFFFFF8E8, 0xFFFFD84D, "🌙")
            )))
            // 2. 泳装 (10)
            addAll(buildTheme("swim", CarrotOutfitTheme.SWIM, CarrotDressStyle.SWIMSUIT, listOf(
                Spec("波点阳光泳装", TowerSkinRarity.FINE, CarrotHatStyle.SUN_HAT, 0xFFFF6B6B, 0xFFFFFFFF, 0xFFFFD83B, "☀️"),
                Spec("清爽海浪泳衣", TowerSkinRarity.FINE, CarrotHatStyle.BOW, 0xFF00B4D8, 0xFFE0FBFC, 0xFFFFD166, "🌊"),
                Spec("小黄鸭泳圈装", TowerSkinRarity.RARE, CarrotHatStyle.CAP, 0xFFFFD83B, 0xFFFF8C24, 0xFF38BDF8, "🦆"),
                Spec("西瓜甜瓜泳装", TowerSkinRarity.FINE, CarrotHatStyle.FLOWER_CROWN, 0xFFFF4D6D, 0xFF52B788, 0xFFFFF3B0, "🍉"),
                Spec("珊瑚贝壳泳装", TowerSkinRarity.RARE, CarrotHatStyle.FLOWER_CROWN, 0xFFFF8FA3, 0xFFFFF0F3, 0xFF72EFDD, "🐚"),
                Spec("海军条纹泳装", TowerSkinRarity.RARE, CarrotHatStyle.CAP, 0xFF1D3557, 0xFFFFFFFF, 0xFFE63946, "⚓"),
                Spec("椰林草裙泳装", TowerSkinRarity.EPIC, CarrotHatStyle.SUN_HAT, 0xFF70E000, 0xFFFFD166, 0xFFFF5C8A, "🌺"),
                Spec("蜜桃果冻泳装", TowerSkinRarity.RARE, CarrotHatStyle.BOW, 0xFFFF9EBB, 0xFFFFF5E4, 0xFF4CC9F0, "🍑"),
                Spec("霓虹沙滩女王", TowerSkinRarity.EPIC, CarrotHatStyle.SUN_HAT, 0xFFFF006E, 0xFF3A86FF, 0xFFFFBE0B, "🕶️"),
                Spec("彩虹梦幻人鱼", TowerSkinRarity.MYTHIC, CarrotHatStyle.CROWN, 0xFF00C2D1, 0xFFFF99C8, 0xFFFFE66D, "🧜")
            )))
            // 3. 侦探 (10)
            addAll(buildTheme("det", CarrotOutfitTheme.DETECTIVE, CarrotDressStyle.TRENCH_COAT, listOf(
                Spec("格子风衣侦探", TowerSkinRarity.FINE, CarrotHatStyle.DEERSTALKER, 0xFFB07D4B, 0xFFE9C46A, 0xFF5E341A, "🔍"),
                Spec("焦糖绅士侦探", TowerSkinRarity.FINE, CarrotHatStyle.FEDORA, 0xFF8C5A3C, 0xFFFFE8D6, 0xFFFFC928, "🕵️"),
                Spec("暗夜怪盗侦探", TowerSkinRarity.RARE, CarrotHatStyle.FEDORA, 0xFF2B2D42, 0xFFE5E7EB, 0xFFE63946, "🃏"),
                Spec("薄荷档案员", TowerSkinRarity.FINE, CarrotHatStyle.CAP, 0xFF3D9A8B, 0xFFF1FAEE, 0xFFF4A261, "📋"),
                Spec("玫瑰女侦探", TowerSkinRarity.RARE, CarrotHatStyle.BOW, 0xFFBC4749, 0xFFFFF1E6, 0xFFFFD166, "🌹"),
                Spec("复古怀表名探", TowerSkinRarity.RARE, CarrotHatStyle.DEERSTALKER, 0xFF6B4F3A, 0xFFEDC9AF, 0xFFFFD84D, "⌚"),
                Spec("雨夜风衣探长", TowerSkinRarity.EPIC, CarrotHatStyle.FEDORA, 0xFF355070, 0xFFB56576, 0xFFFFE066, "🌂"),
                Spec("金徽大警长", TowerSkinRarity.EPIC, CarrotHatStyle.CAP, 0xFF1E3A5F, 0xFFFFD83B, 0xFFFFFFFF, "🛡️"),
                Spec("迷雾奇案宗师", TowerSkinRarity.EPIC, CarrotHatStyle.DEERSTALKER, 0xFF4A4E69, 0xFFF2E9E4, 0xFFFF9F1C, "📜"),
                Spec("星轨时空名探", TowerSkinRarity.MYTHIC, CarrotHatStyle.CROWN, 0xFF240046, 0xFFFFD84D, 0xFF4CC9F0, "🧭")
            )))
            // 4. 古风 (10)
            addAll(buildTheme("royal", CarrotOutfitTheme.ROYAL, CarrotDressStyle.HANFU, listOf(
                Spec("桃花粉黛汉服", TowerSkinRarity.FINE, CarrotHatStyle.HAIRPIN, 0xFFFF8FAB, 0xFFFFF0F5, 0xFFFFD166, "🌸"),
                Spec("青花瓷素雅裙", TowerSkinRarity.RARE, CarrotHatStyle.HAIRPIN, 0xFF2A6F97, 0xFFFFFFFF, 0xFF90E0EF, "🏺"),
                Spec("竹影小侠客", TowerSkinRarity.FINE, CarrotHatStyle.HEADBAND, 0xFF2D6A4F, 0xFFD8F3DC, 0xFFFFD166, "🎋"),
                Spec("墨梅书生袍", TowerSkinRarity.FINE, CarrotHatStyle.CAP, 0xFF3D405B, 0xFFF4F1DE, 0xFFE07A5F, "🖌️"),
                Spec("玉兔月宫仙衣", TowerSkinRarity.RARE, CarrotHatStyle.BUNNY_EARS, 0xFFFFC8DD, 0xFFFFFBF0, 0xFFFFE66D, "🐇"),
                Spec("朱雀赤焰锦衣", TowerSkinRarity.EPIC, CarrotHatStyle.HAIRPIN, 0xFFD62828, 0xFFFFB703, 0xFFFFFFFF, "🔥"),
                Spec("紫禁金銮小皇", TowerSkinRarity.EPIC, CarrotHatStyle.CROWN, 0xFFF4A261, 0xFFD62828, 0xFFFFE066, "👑"),
                Spec("红妆十里凤冠", TowerSkinRarity.EPIC, CarrotHatStyle.CROWN, 0xFFC1121F, 0xFFFFD84D, 0xFFFFF3B0, "🏮"),
                Spec("敦煌飞天霓裳", TowerSkinRarity.MYTHIC, CarrotHatStyle.HALO, 0xFF2A9D8F, 0xFFFF9F1C, 0xFFFFE66D, "🪭"),
                Spec("九霄龙袍萝卜", TowerSkinRarity.MYTHIC, CarrotHatStyle.CROWN, 0xFFFFB703, 0xFF9B2226, 0xFFFFF8D6, "🐉")
            )))
            // 5. 魔法 (10)
            addAll(buildTheme("magic", CarrotOutfitTheme.MAGIC, CarrotDressStyle.ROBE, listOf(
                Spec("见习星光魔女", TowerSkinRarity.FINE, CarrotHatStyle.WITCH_HAT, 0xFF5A189A, 0xFFC77DFF, 0xFFFFE66D, "🪄"),
                Spec("南瓜糖果魔女", TowerSkinRarity.FINE, CarrotHatStyle.WITCH_HAT, 0xFFFF7B00, 0xFF3C096C, 0xFFFFD83B, "🎃"),
                Spec("冰晶大法师", TowerSkinRarity.RARE, CarrotHatStyle.WITCH_HAT, 0xFF0096C7, 0xFFCAF0F8, 0xFFFFFFFF, "❄️"),
                Spec("火焰占星袍", TowerSkinRarity.RARE, CarrotHatStyle.WITCH_HAT, 0xFFE63946, 0xFFFFB703, 0xFFFFF3B0, "☄️"),
                Spec("森林德鲁伊", TowerSkinRarity.FINE, CarrotHatStyle.FLOWER_CROWN, 0xFF38B000, 0xFFCCFF33, 0xFFFFD166, "🍃"),
                Spec("粉彩魔法少女", TowerSkinRarity.RARE, CarrotHatStyle.BOW, 0xFFFF5C8A, 0xFFFFF0F6, 0xFFFFE066, "💖"),
                Spec("雷电魔导士", TowerSkinRarity.EPIC, CarrotHatStyle.WITCH_HAT, 0xFF4361EE, 0xFFFFD83B, 0xFF4CC9F0, "⚡"),
                Spec("月影塔罗师", TowerSkinRarity.EPIC, CarrotHatStyle.HALO, 0xFF3A0CA3, 0xFFF72585, 0xFFFFE599, "🔮"),
                Spec("棱光大贤者", TowerSkinRarity.EPIC, CarrotHatStyle.CROWN, 0xFF7209B7, 0xFF4CC9F0, 0xFFFFFFFF, "💎"),
                Spec("宇宙创世星神", TowerSkinRarity.MYTHIC, CarrotHatStyle.HALO, 0xFF1B193F, 0xFFFFD84D, 0xFF64DFDF, "🌌")
            )))
            // 6. 职业 (10)
            addAll(buildTheme("job", CarrotOutfitTheme.JOB, CarrotDressStyle.UNIFORM, listOf(
                Spec("甜点小厨师", TowerSkinRarity.FINE, CarrotHatStyle.CHEF_HAT, 0xFFFFFFFF, 0xFFFF9F1C, 0xFFE63946, "🍰"),
                Spec("白衣小医生", TowerSkinRarity.FINE, CarrotHatStyle.CAP, 0xFFF8FAFC, 0xFF38BDF8, 0xFFFF4D6D, "🩺"),
                Spec("阳光消防员", TowerSkinRarity.RARE, CarrotHatStyle.HARD_HAT, 0xFFE63946, 0xFFFFD83B, 0xFF2B2D42, "🚒"),
                Spec("帅气小飞行员", TowerSkinRarity.RARE, CarrotHatStyle.HELMET, 0xFF457B9D, 0xFFF1FAEE, 0xFFFFB703, "✈️"),
                Spec("邮差送信员", TowerSkinRarity.FINE, CarrotHatStyle.CAP, 0xFF2D6A4F, 0xFFFFD166, 0xFFFFFFFF, "📮"),
                Spec("花园小园丁", TowerSkinRarity.FINE, CarrotHatStyle.SUN_HAT, 0xFF70E000, 0xFFBC6C25, 0xFFFFE66D, "🌻"),
                Spec("咖啡拉花师", TowerSkinRarity.RARE, CarrotHatStyle.CAP, 0xFF6F4E37, 0xFFFFF5E1, 0xFF52B788, "🧋"),
                Spec("工程安全帽", TowerSkinRarity.RARE, CarrotHatStyle.HARD_HAT, 0xFFFFC300, 0xFF495057, 0xFFFFFFFF, "🔧"),
                Spec("交响大指挥家", TowerSkinRarity.EPIC, CarrotHatStyle.FEDORA, 0xFF1F2421, 0xFFFFFFFF, 0xFFFFD84D, "🎻"),
                Spec("银河总船长", TowerSkinRarity.MYTHIC, CarrotHatStyle.CROWN, 0xFF023E8A, 0xFFFFD84D, 0xFF90E0EF, "🎖️")
            )))
            // 7. 节日 (10)
            addAll(buildTheme("fest", CarrotOutfitTheme.FESTIVAL, CarrotDressStyle.FESTIVAL_COAT, listOf(
                Spec("圣诞小红帽", TowerSkinRarity.FINE, CarrotHatStyle.SANTA_HAT, 0xFFD62828, 0xFFFFFFFF, 0xFF2D6A4F, "🎁"),
                Spec("新春红灯笼", TowerSkinRarity.RARE, CarrotHatStyle.BUNNY_EARS, 0xFFE63946, 0xFFFFD83B, 0xFFFFF3B0, "🧧"),
                Spec("端午青粽叶", TowerSkinRarity.FINE, CarrotHatStyle.FLOWER_CROWN, 0xFF38B000, 0xFFFFF3B0, 0xFFFF8C24, "🍙"),
                Spec("中秋花灯兔", TowerSkinRarity.RARE, CarrotHatStyle.BUNNY_EARS, 0xFFFFB703, 0xFFFFF8E1, 0xFFFF5C8A, "🥮"),
                Spec("万圣小幽灵", TowerSkinRarity.FINE, CarrotHatStyle.WITCH_HAT, 0xFF6C5CE7, 0xFFFFFFFF, 0xFFFF9F1C, "👻"),
                Spec("圣诞麋鹿袍", TowerSkinRarity.RARE, CarrotHatStyle.CAT_EARS, 0xFF9C6644, 0xFFE63946, 0xFFFFE66D, "🦌"),
                Spec("樱花祭浴衣", TowerSkinRarity.EPIC, CarrotHatStyle.FLOWER_CROWN, 0xFFFF85A1, 0xFFFFF0F3, 0xFF72EFDD, "🎐"),
                Spec("七夕鹊桥裳", TowerSkinRarity.EPIC, CarrotHatStyle.HALO, 0xFF5E60CE, 0xFFFFC8DD, 0xFFFFE66D, "✨"),
                Spec("狂欢彩虹小丑", TowerSkinRarity.EPIC, CarrotHatStyle.CAP, 0xFFFF006E, 0xFFFFBE0B, 0xFF3A86FF, "🎪"),
                Spec("鎏金跨年礼装", TowerSkinRarity.MYTHIC, CarrotHatStyle.CROWN, 0xFFFF9F1C, 0xFFFFF8D6, 0xFFD62828, "🎆")
            )))
            // 8. 运动 (10)
            addAll(buildTheme("sport", CarrotOutfitTheme.SPORT, CarrotDressStyle.JERSEY, listOf(
                Spec("灌篮小队长", TowerSkinRarity.FINE, CarrotHatStyle.HEADBAND, 0xFFFF6B35, 0xFF2B2D42, 0xFFFFFFFF, "🏀"),
                Spec("绿茵射手王", TowerSkinRarity.FINE, CarrotHatStyle.HEADBAND, 0xFF2EC4B6, 0xFFFFFFFF, 0xFFFFD83B, "⚽"),
                Spec("网球活力裙", TowerSkinRarity.FINE, CarrotHatStyle.CAP, 0xFFAACC00, 0xFFFFFFFF, 0xFFFF5C8A, "🎾"),
                Spec("滑板酷街头", TowerSkinRarity.RARE, CarrotHatStyle.CAP, 0xFF3A86FF, 0xFFFFBE0B, 0xFFFFFFFF, "🛹"),
                Spec("泳池冲刺镜", TowerSkinRarity.FINE, CarrotHatStyle.HEADBAND, 0xFF00B4D8, 0xFF90E0EF, 0xFFFF8C24, "🏊"),
                Spec("啦啦队花球", TowerSkinRarity.RARE, CarrotHatStyle.BOW, 0xFFFF4D6D, 0xFFFFFFFF, 0xFFFFE066, "📣"),
                Spec("滑雪护目镜", TowerSkinRarity.RARE, CarrotHatStyle.HELMET, 0xFF48CAE4, 0xFFFF5C8A, 0xFFFFFFFF, "⛷️"),
                Spec("拳击金腰带", TowerSkinRarity.EPIC, CarrotHatStyle.HEADBAND, 0xFFD62828, 0xFFFFD84D, 0xFF2B2D42, "🥊"),
                Spec("极速赛车手", TowerSkinRarity.EPIC, CarrotHatStyle.HELMET, 0xFFE63946, 0xFFFFFFFF, 0xFF1D3557, "🏎️"),
                Spec("奥运金冠之星", TowerSkinRarity.MYTHIC, CarrotHatStyle.CROWN, 0xFFFFC300, 0xFFFFFFFF, 0xFF0096C7, "🏆")
            )))
            // 9. 童话 (10)
            addAll(buildTheme("fairy", CarrotOutfitTheme.FAIRY, CarrotDressStyle.BALLGOWN, listOf(
                Spec("小红帽斗篷", TowerSkinRarity.FINE, CarrotHatStyle.BOW, 0xFFD62828, 0xFFFFF8E8, 0xFF70E000, "🧺"),
                Spec("白雪甜心裙", TowerSkinRarity.RARE, CarrotHatStyle.BOW, 0xFF1D3557, 0xFFFFD83B, 0xFFE63946, "🍎"),
                Spec("爱丽丝蓝裙", TowerSkinRarity.RARE, CarrotHatStyle.BOW, 0xFF4EA8DE, 0xFFFFFFFF, 0xFFFFE066, "🫖"),
                Spec("青蛙小王子", TowerSkinRarity.FINE, CarrotHatStyle.CROWN, 0xFF52B788, 0xFFCCFF33, 0xFFFFD83B, "🐸"),
                Spec("小木偶背带", TowerSkinRarity.FINE, CarrotHatStyle.CAP, 0xFF0096C7, 0xFFFFB703, 0xFFE63946, "🧸"),
                Spec("睡美人粉袍", TowerSkinRarity.RARE, CarrotHatStyle.CROWN, 0xFFFF85A1, 0xFFFFF0F3, 0xFFFFD84D, "💤"),
                Spec("糖果屋精灵", TowerSkinRarity.EPIC, CarrotHatStyle.FLOWER_CROWN, 0xFFFF9F1C, 0xFFFFC8DD, 0xFF72EFDD, "🍭"),
                Spec("梦幻胡桃夹子", TowerSkinRarity.EPIC, CarrotHatStyle.CAP, 0xFF9B2226, 0xFFFFD83B, 0xFF0A9396, "🥁"),
                Spec("水晶灰姑娘", TowerSkinRarity.EPIC, CarrotHatStyle.CROWN, 0xFF90E0EF, 0xFFFFFFFF, 0xFFFFE66D, "👠"),
                Spec("黄金天鹅公主", TowerSkinRarity.MYTHIC, CarrotHatStyle.HALO, 0xFFFFF8E1, 0xFFFFD84D, 0xFFFF99C8, "🦢")
            )))
            // 10. 星际 (10)
            addAll(buildTheme("scifi", CarrotOutfitTheme.SCIFI, CarrotDressStyle.SPACE_SUIT, listOf(
                Spec("宇航小白兔", TowerSkinRarity.FINE, CarrotHatStyle.ASTRONAUT, 0xFFF8FAFC, 0xFFFF8C24, 0xFF38BDF8, "👨‍🚀"),
                Spec("像素复古装", TowerSkinRarity.FINE, CarrotHatStyle.HEADBAND, 0xFF39C95A, 0xFF1F2937, 0xFFFFD83B, "👾"),
                Spec("赛博霓虹衣", TowerSkinRarity.RARE, CarrotHatStyle.CAT_EARS, 0xFF0F172A, 0xFF22D3EE, 0xFFF472B6, "🎧"),
                Spec("蒸汽齿轮风", TowerSkinRarity.RARE, CarrotHatStyle.FEDORA, 0xFF78350F, 0xFFF59E0B, 0xFFFDE68A, "⚙️"),
                Spec("机甲先锋甲", TowerSkinRarity.RARE, CarrotHatStyle.HELMET, 0xFF475569, 0xFFEF4444, 0xFFFACC15, "🤖"),
                Spec("激光骑士铠", TowerSkinRarity.EPIC, CarrotHatStyle.HELMET, 0xFF1E40AF, 0xFF38BDF8, 0xFFFFFFFF, "⚔️"),
                Spec("全息偶像裙", TowerSkinRarity.EPIC, CarrotHatStyle.CAT_EARS, 0xFFEC4899, 0xFF67E8F9, 0xFFFEF08A, "🎤"),
                Spec("量子光翼装", TowerSkinRarity.EPIC, CarrotHatStyle.HALO, 0xFF6366F1, 0xFFA5F3FC, 0xFFFFFFFF, "🪽"),
                Spec("星云指挥官", TowerSkinRarity.MYTHIC, CarrotHatStyle.CROWN, 0xFF312E81, 0xFFF472B6, 0xFFFDE047, "🌠"),
                Spec("银河创世机神", TowerSkinRarity.MYTHIC, CarrotHatStyle.ASTRONAUT, 0xFF090D2E, 0xFFFFD84D, 0xFF22D3EE, "🪐")
            )))
        }
    }

    private val byIdMap: Map<String, CarrotOutfit> by lazy {
        (listOf(DEFAULT) + POOL_OUTFITS).associateBy { it.id }
    }

    fun findById(id: String): CarrotOutfit = byIdMap[id] ?: DEFAULT
}

object CarrotOutfitGachaPool {
    const val SINGLE_COST = 40
    const val TEN_COST = 360

    fun rollOne(
        pityCount: Int,
        ownedIds: Set<String>
    ): GachaPullResult {
        val forceHigh = pityCount >= 9
        val r = Random.nextFloat()
        val targetRarity = when {
            forceHigh && r < 0.20f -> TowerSkinRarity.MYTHIC
            forceHigh -> TowerSkinRarity.EPIC
            r < 0.05f -> TowerSkinRarity.MYTHIC
            r < 0.20f -> TowerSkinRarity.EPIC
            r < 0.52f -> TowerSkinRarity.RARE
            else -> TowerSkinRarity.FINE
        }
        val candidates = CarrotOutfitCatalog.POOL_OUTFITS.filter { it.rarity == targetRarity }
        val chosen = (candidates.ifEmpty { CarrotOutfitCatalog.POOL_OUTFITS }).random()
        val dup = chosen.id in ownedIds
        return GachaPullResult(
            kind = GachaItemKind.CARROT_OUTFIT,
            title = chosen.name,
            subtitle = if (dup) "重复外观 · 可分解+${chosen.rarity.salvageDust}金晶" else "${chosen.theme.label} · ${chosen.rarity.label}",
            rarityColorHex = when (chosen.rarity) {
                TowerSkinRarity.MYTHIC -> 0xFFFF3E6C
                TowerSkinRarity.EPIC -> 0xFFFF8C24
                TowerSkinRarity.RARE -> 0xFF8A4DB8
                TowerSkinRarity.FINE -> 0xFF2C93D6
            },
            isDuplicateRefund = dup,
            carrotOutfitId = chosen.id
        )
    }
}
