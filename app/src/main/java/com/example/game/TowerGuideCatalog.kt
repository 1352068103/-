package com.example.game

data class TowerGuideInfo(
    val roleTag: String,
    val plainSummary: String,
    val placementTip: String,
    val dmgStars: Int,        // 1..5
    val rangeStars: Int,      // 1..5
    val speedStars: Int,      // 1..5
    val utilityLabel: String, // 范围 / 控制 / 辅助 / 打钱 / 破甲
    val utilityStars: Int     // 1..5
)

object TowerGuideCatalog {
    fun forType(type: TowerType): TowerGuideInfo = when (type) {
        TowerType.KUNAI -> TowerGuideInfo(
            roleTag = "高性价比点射",
            plainSummary = "攻速快、造价极低，前期清怪与顺手拆宝箱开局神塔！",
            placementTip = "开局摆在出怪口或拐角直线处，40金轻松稳住前几波。",
            dmgStars = 3, rangeStars = 3, speedStars = 5, utilityLabel = "速射", utilityStars = 4
        )
        TowerType.TALISMAN -> TowerGuideInfo(
            roleTag = "追踪法伤",
            plainSummary = "发射法术追踪星星必中不偏，专克闪电兔和残影闪避怪！",
            placementTip = "摆在弯道或高地中心，全图拦截残血逃跑怪。",
            dmgStars = 3, rangeStars = 4, speedStars = 5, utilityLabel = "必中", utilityStars = 4
        )
        TowerType.GALE_FAN -> TowerGuideInfo(
            roleTag = "合体全能光环",
            plainSummary = "六边形全能光环辅助！给周围塔加攻击/攻速/暴击/暴伤/破甲/射程，并能全周清矿掉阳光、每波生金！",
            placementTip = "摆在核心输出塔群正中央！1座即可激活【光环阵】，2座直接拉满+55%光环倍率。",
            dmgStars = 3, rangeStars = 4, speedStars = 3, utilityLabel = "全能环", utilityStars = 5
        )
        TowerType.LUCKY_CAT -> TowerGuideInfo(
            roleTag = "已并入太阳花",
            plainSummary = "原金元宝攻击环与每波生金能力已全部合并入「光环太阳花」。",
            placementTip = "直接在辅助栏建造「光环太阳花」即可。",
            dmgStars = 2, rangeStars = 3, speedStars = 3, utilityLabel = "已合并", utilityStars = 4
        )
        TowerType.FROST_ORB -> TowerGuideInfo(
            roleTag = "群体减速",
            plainSummary = "性价比超高的开局控场，打中一片怪兽全部减速42%！",
            placementTip = "放在出怪口或拐角处，配合输出塔能拖住整波怪多打好几轮。",
            dmgStars = 2, rangeStars = 3, speedStars = 3, utilityLabel = "控制", utilityStars = 5
        )
        TowerType.POISON_LANTERN -> TowerGuideInfo(
            roleTag = "共用剧毒爆破",
            plainSummary = "所有毒针塔共享中毒层数，叠满5层立刻爆掉目标当前生命3%法伤(可暴击)！",
            placementTip = "放2~3座毒针塔分散或集中叠毒，打高血王怪暴击毒爆极爽。",
            dmgStars = 3, rangeStars = 3, speedStars = 3, utilityLabel = "百分比", utilityStars = 5
        )
        TowerType.ARMOR_BREAKER -> TowerGuideInfo(
            roleTag = "碎甲眩晕",
            plainSummary = "集碎甲、破甲与24%几率眩晕于一体！专治铁甲怪和高速冲锋怪。",
            placementTip = "摆在急转弯或萝卜前核心防线，破甲控住后主力塔一轮集火秒杀。",
            dmgStars = 4, rangeStars = 4, speedStars = 3, utilityLabel = "破甲控", utilityStars = 5
        )
        TowerType.BLIZZARD -> TowerGuideInfo(
            roleTag = "群体冰冻",
            plainSummary = "大范围减速50%，还有25%几率直接把怪兽冻在原地不动！",
            placementTip = "放在多路交汇核心区或顺风加速带出口，直接刹停冲锋怪群。",
            dmgStars = 3, rangeStars = 3, speedStars = 2, utilityLabel = "强控", utilityStars = 5
        )
        TowerType.FLAME_CANNON -> TowerGuideInfo(
            roleTag = "范围灼烧",
            plainSummary = "炮弹落地炸一片，还会点燃怪兽每秒持续真伤灼烧掉血。",
            placementTip = "放在直线通道或双路交汇点，一发炸中越多怪越赚！",
            dmgStars = 4, rangeStars = 3, speedStars = 2, utilityLabel = "范围", utilityStars = 4
        )
        TowerType.LIGHTNING_PILLAR -> TowerGuideInfo(
            roleTag = "连锁闪电",
            plainSummary = "一道闪电连续弹射4个怪兽，怪越密集清场越爽！",
            placementTip = "放在怪群扎堆的转弯处或传送带出口，弹射伤害拉满。",
            dmgStars = 4, rangeStars = 4, speedStars = 3, utilityLabel = "连锁", utilityStars = 4
        )
        TowerType.FOXFIRE -> TowerGuideInfo(
            roleTag = "三箭齐发",
            plainSummary = "一次射出3发必中追踪箭，搭配末世/电刀等特效装备触发爆炸！",
            placementTip = "紧挨着「光环太阳花」摆放，三箭吃满全能光环极猛。",
            dmgStars = 4, rangeStars = 4, speedStars = 3, utilityLabel = "多发", utilityStars = 5
        )
        TowerType.SOLAR_BEAM -> TowerGuideInfo(
            roleTag = "激光升温",
            plainSummary = "锁定同一怪兽持续照射，照得越久伤害越爆炸，首领噩梦！",
            placementTip = "放在长直道或高血首领必经之路，配合减速控场拉满伤害。",
            dmgStars = 5, rangeStars = 4, speedStars = 4, utilityLabel = "打王", utilityStars = 5
        )
        TowerType.METEOR_MORTAR -> TowerGuideInfo(
            roleTag = "超远重炮",
            plainSummary = "超远射程重磅轰炸 + 35%破甲 + 真伤灼烧，覆盖半张地图！",
            placementTip = "放在后排角落就能跨路轰炸，挨着「光环太阳花」直接起飞。",
            dmgStars = 5, rangeStars = 5, speedStars = 1, utilityLabel = "范围", utilityStars = 5
        )
        TowerType.SUSANOO -> TowerGuideInfo(
            roleTag = "终极真伤",
            plainSummary = "终极雷暴真伤连锁3目标，无视护甲与法抗，高层无尽核心！",
            placementTip = "攒够钱放在黄金核心位，四周摆满「光环太阳花」叠加光环。",
            dmgStars = 5, rangeStars = 4, speedStars = 3, utilityLabel = "真伤", utilityStars = 5
        )
    }
}
