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
            roleTag = "攻速辅助",
            plainSummary = "既能快速点射打怪拆矿，还能让周围炮塔攻速+15%（可叠加）！",
            placementTip = "紧挨着火箭炮、多重箭或手电筒摆放，便宜又全队提速。",
            dmgStars = 2, rangeStars = 3, speedStars = 5, utilityLabel = "攻速环", utilityStars = 5
        )
        TowerType.TALISMAN -> TowerGuideInfo(
            roleTag = "暴击辅助",
            plainSummary = "追踪星星必中不偏，同时给周围炮塔加暴击+12%、暴伤+25%和破甲+10%！",
            placementTip = "放在输出塔群中心，整片核心火力暴击率与破甲肉眼可见暴涨。",
            dmgStars = 2, rangeStars = 4, speedStars = 5, utilityLabel = "暴击环", utilityStars = 5
        )
        TowerType.GALE_FAN -> TowerGuideInfo(
            roleTag = "全能拆矿",
            plainSummary = "向四周一圈喷射太阳环清群拆金矿，还能给周围塔加射程+15%、攻击+10%、攻速+8%！",
            placementTip = "放在被路线和宝箱围住的黄金位置，拆矿和给队友拓射程一举两得！",
            dmgStars = 3, rangeStars = 3, speedStars = 3, utilityLabel = "全能环", utilityStars = 5
        )
        TowerType.LUCKY_CAT -> TowerGuideInfo(
            roleTag = "打钱攻击环",
            plainSummary = "攻击命中必掉+2金币且每波生利息，同时给周围炮塔加20%攻击力！",
            placementTip = "前中期尽早架在输出塔旁，既帮主力加攻击又能疯狂滚动经济。",
            dmgStars = 2, rangeStars = 3, speedStars = 3, utilityLabel = "双收益", utilityStars = 5
        )
        TowerType.FROST_ORB -> TowerGuideInfo(
            roleTag = "群体减速",
            plainSummary = "性价比超高的开局控场，打中一片怪兽全部减速42%！",
            placementTip = "放在出怪口或拐角处，配合输出塔能拖住整波怪多打好几轮。",
            dmgStars = 2, rangeStars = 3, speedStars = 3, utilityLabel = "控制", utilityStars = 5
        )
        TowerType.POISON_LANTERN -> TowerGuideInfo(
            roleTag = "剧毒破甲",
            plainSummary = "范围挂上持续剧毒掉血，还自带15%破甲，专磨高血厚皮怪。",
            placementTip = "放在路线前半段或逆流减速带上，怪兽边走边狂掉血。",
            dmgStars = 3, rangeStars = 3, speedStars = 3, utilityLabel = "持续", utilityStars = 4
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
            plainSummary = "炮弹落地炸一片，还会点燃怪兽每秒持续灼烧掉血。",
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
            plainSummary = "一次射出3发必中追踪箭，清小怪和打首领都极稳。",
            placementTip = "放在「瓶子炮」「金元宝」辅助光环旁边，三箭吃满加成极猛。",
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
            plainSummary = "超远射程重磅轰炸 + 35%破甲 + 灼烧，覆盖半张地图！",
            placementTip = "放在后排角落就能跨路轰炸，挨着「瓶子炮」提速后直接起飞。",
            dmgStars = 5, rangeStars = 5, speedStars = 1, utilityLabel = "范围", utilityStars = 5
        )
        TowerType.SUSANOO -> TowerGuideInfo(
            roleTag = "终极真伤",
            plainSummary = "终极雷暴真伤连锁3目标，无视65%高额护甲，高层无尽核心！",
            placementTip = "攒够钱放在黄金核心位，四周架满「金元宝/星星/瓶子炮」光环。",
            dmgStars = 5, rangeStars = 4, speedStars = 3, utilityLabel = "破甲", utilityStars = 5
        )
    }
}
