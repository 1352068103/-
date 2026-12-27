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
            roleTag = "廉价速射主力",
            plainSummary = "全塔攻速最快+8%破甲，造价仅40金且升级极便宜，最快解锁Lv.5/Lv.10精准分支！",
            placementTip = "开局必摆在出怪口或拐角直线处，40金轻松稳住前几波并高效触发装备特效。",
            dmgStars = 3, rangeStars = 3, speedStars = 5, utilityLabel = "性价比", utilityStars = 5
        )
        TowerType.TALISMAN -> TowerGuideInfo(
            roleTag = "追星斩杀",
            plainSummary = "必中法术追踪星星，对高速怪与55%血以下目标额外造成35%伤害！",
            placementTip = "摆在防线中后段拦截残血逃跑怪与闪电兔，精准分支补刀极强。",
            dmgStars = 3, rangeStars = 4, speedStars = 5, utilityLabel = "斩杀", utilityStars = 4
        )
        TowerType.GALE_FAN -> TowerGuideInfo(
            roleTag = "合体全能光环",
            plainSummary = "光环辅助核心！给周围塔加攻击/攻速/破甲/射程，并能全周清矿掉阳光、每波生金！",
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
            roleTag = "低价广域减速",
            plainSummary = "55金超值群体减速（1.55格）！升级便宜，是前期性价比最高的控场防线。",
            placementTip = "放在出怪口或拐角处，配合汽油瓶能把整波怪留在一个爆破圈里狂炸。",
            dmgStars = 2, rangeStars = 3, speedStars = 3, utilityLabel = "控制", utilityStars = 5
        )
        TowerType.POISON_LANTERN -> TowerGuideInfo(
            roleTag = "范围叠毒爆破",
            plainSummary = "1.4格范围叠毒！全塔共享剧毒层数，叠满5层立刻爆掉当前生命3%法伤(可暴击)！",
            placementTip = "放2~3座毒针塔覆盖长弯道叠毒，配合控场易伤分支打Boss极爽。",
            dmgStars = 3, rangeStars = 3, speedStars = 3, utilityLabel = "百分比", utilityStars = 5
        )
        TowerType.ARMOR_BREAKER -> TowerGuideInfo(
            roleTag = "碎甲眩晕",
            plainSummary = "36%碎甲、14%破甲与28%几率眩晕一体！专克铁甲重装怪与狂暴冲锋怪。",
            placementTip = "摆在急转弯或萝卜前核心防线，破甲+易伤诅咒后全塔输出暴涨。",
            dmgStars = 4, rangeStars = 4, speedStars = 3, utilityLabel = "破甲控", utilityStars = 5
        )
        TowerType.BLIZZARD -> TowerGuideInfo(
            roleTag = "全周冰冻脉冲",
            plainSummary = "360°全周极寒光环脉冲！同时减速52%并冰冻2.4格内所有怪兽。",
            placementTip = "放在多路交汇中心或环绕弯道中岛，一次冰住四周全图怪群！",
            dmgStars = 3, rangeStars = 4, speedStars = 3, utilityLabel = "全周控", utilityStars = 5
        )
        TowerType.FLAME_CANNON -> TowerGuideInfo(
            roleTag = "爆燃群攻核心",
            plainSummary = "1.7格广域轰炸+真伤灼烧(3层)，叠满3层再引爆额外真伤！专属群攻分支越炸越猛。",
            placementTip = "放在怪群密集拐角或双路交汇点，70金低门槛就能稳稳统治前中期群怪波！",
            dmgStars = 4, rangeStars = 3, speedStars = 3, utilityLabel = "群攻", utilityStars = 5
        )
        TowerType.LIGHTNING_PILLAR -> TowerGuideInfo(
            roleTag = "六链群雷大师",
            plainSummary = "一道闪电连续弹射6名怪兽且几乎不衰减！群攻分支下可再增至8~10连弹。",
            placementTip = "放在多路并行区域或虫海出口，怪越多总伤害越高，单体塔无法替代！",
            dmgStars = 4, rangeStars = 4, speedStars = 3, utilityLabel = "长链", utilityStars = 5
        )
        TowerType.FOXFIRE -> TowerGuideInfo(
            roleTag = "三箭多线",
            plainSummary = "一次射出3发必中追踪箭，搭配末世/电刀等特效装备触发频繁！",
            placementTip = "紧挨着「光环太阳花」摆放，吃满攻速与攻击光环稳定压血线。",
            dmgStars = 4, rangeStars = 4, speedStars = 3, utilityLabel = "多发", utilityStars = 4
        )
        TowerType.SOLAR_BEAM -> TowerGuideInfo(
            roleTag = "单体熔王激光",
            plainSummary = "纯单体激光持续锁定升温（最高+200%），专注融化高血首领与精英！",
            placementTip = "放在长直道或核心输出位，配合精准分支把Boss按在原地融化。",
            dmgStars = 5, rangeStars = 4, speedStars = 4, utilityLabel = "打王", utilityStars = 5
        )
        TowerType.METEOR_MORTAR -> TowerGuideInfo(
            roleTag = "超远巨型重炮",
            plainSummary = "2.25格巨型爆破半径 + 18%碎甲破甲 + 灼烧，一炮清屏半张地图！",
            placementTip = "后期攒钱放在后排核心位跨路轰炸，点出【广域爆破】直接覆盖全图群怪。",
            dmgStars = 5, rangeStars = 5, speedStars = 2, utilityLabel = "巨爆", utilityStars = 5
        )
        TowerType.SUSANOO -> TowerGuideInfo(
            roleTag = "终极真伤雷暴",
            plainSummary = "高造价终极重器！真伤4链雷暴无视护甲法抗，配群攻分支毁天灭地！",
            placementTip = "后期经济成型后放在黄金核心位，四周摆满太阳花直冲百波。",
            dmgStars = 5, rangeStars = 4, speedStars = 3, utilityLabel = "真伤", utilityStars = 5
        )
    }
}
