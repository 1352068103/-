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
            roleTag = "连击穿透机枪",
            plainSummary = "连续攻击同一目标每击+12%伤害（最多+120%），每第6发打出穿透3名敌人的电磁光束！",
            placementTip = "摆在出怪长直道或高地，40金超低成本快速升Lv.4解锁连射狂潮，性价比无人能敌。",
            dmgStars = 3, rangeStars = 3, speedStars = 5, utilityLabel = "专注", utilityStars = 5
        )
        TowerType.TALISMAN -> TowerGuideInfo(
            roleTag = "弹射追星收割",
            plainSummary = "追踪法术星弹额外弹射1名敌人；对高速怪与55%血以下必暴击且+40%伤害，击杀返还40%冷却！",
            placementTip = "放在防线中后段收割残血与闪电兔，触发【闪电链/残血斩杀】时连续清场。",
            dmgStars = 4, rangeStars = 4, speedStars = 5, utilityLabel = "收割", utilityStars = 5
        )
        TowerType.GALE_FAN -> TowerGuideInfo(
            roleTag = "太阳光环核心",
            plainSummary = "给周围友塔+14%攻/+14%速并每波产阳光；耀斑脉冲可削减【次数盾】并剥除敌人【残影闪避】！",
            placementTip = "放在输出塔群中心，配合高攻速塔或破解闪避怪，注意射程与暴击已分给招财猫。",
            dmgStars = 2, rangeStars = 3, speedStars = 3, utilityLabel = "攻速环", utilityStars = 5
        )
        TowerType.LUCKY_CAT -> TowerGuideInfo(
            roleTag = "悬赏经济核心",
            plainSummary = "不再提供暴击光环；命中额外产出金币并给目标挂悬赏，击杀悬赏目标获得额外金币。",
            placementTip = "放在怪物密集经过的路线旁，覆盖率越高越能滚雪球；不必挤进主力输出塔堆。",
            dmgStars = 2, rangeStars = 4, speedStars = 3, utilityLabel = "赏金", utilityStars = 5
        )
        TowerType.HEALER_BELL -> TowerGuideInfo(
            roleTag = "防线维修与急救",
            plainSummary = "每秒修复范围内友方防御塔耐久，等级越高治疗越强、范围越大；能在灾厄远征里抵消持续围攻。",
            placementTip = "放在多个火力点之间的安全位置，覆盖高价值输出塔；避免让医护塔自己暴露在最前线。",
            dmgStars = 1, rangeStars = 3, speedStars = 1, utilityLabel = "修复", utilityStars = 5
        )
        TowerType.FROST_ORB -> TowerGuideInfo(
            roleTag = "泥沼击退防线",
            plainSummary = "在路径上留下持续3.5秒的45%减速泥沼地带，并且每第4发炮弹将非首领怪往回击退0.7格！",
            placementTip = "摆在急转弯或萝卜门前当门神，配合冰冻星与火海可把整波怪死死拖在原地。",
            dmgStars = 2, rangeStars = 3, speedStars = 4, utilityLabel = "击退", utilityStars = 5
        )
        TowerType.POISON_LANTERN -> TowerGuideInfo(
            roleTag = "瘟疫重伤传播",
            plainSummary = "封锁目标75%回血效果！5层毒爆掉当前生命3.5%法伤，中毒怪死后还会将毒素传染给周围敌人！",
            placementTip = "自愈怪与回血Boss的绝对天敌，抽到【瘟疫传染】肉鸽卡后可一传十清爆密集虫潮。",
            dmgStars = 3, rangeStars = 3, speedStars = 3, utilityLabel = "重伤", utilityStars = 5
        )
        TowerType.ARMOR_BREAKER -> TowerGuideInfo(
            roleTag = "重甲克星长矛",
            plainSummary = "50%碎甲+18%破甲+32%眩晕，并按目标护甲值直接追加真实伤害——敌人越硬扎得越疼！",
            placementTip = "专克【铁甲龟】【重甲铁壁阵】与高护甲Boss，是纯物理阵容必配的核心破甲位。",
            dmgStars = 4, rangeStars = 4, speedStars = 3, utilityLabel = "真伤破甲", utilityStars = 5
        )
        TowerType.BLIZZARD -> TowerGuideInfo(
            roleTag = "碎冰阵眼核心",
            plainSummary = "360°全周减速52%+32%冰冻！凡是被物理或爆炸击中的冰冻目标将额外触发+35%碎冰爆发！",
            placementTip = "放在多路交汇中心，搭配多重箭/鱼刺塔/火箭炮打出高额【碎冰联动】爆发。",
            dmgStars = 3, rangeStars = 3, speedStars = 3, utilityLabel = "碎冰", utilityStars = 5
        )
        TowerType.FLAME_CANNON -> TowerGuideInfo(
            roleTag = "火海灼烧核心",
            plainSummary = "轰炸落地留下3.5秒持续烧伤的焦油火海并禁用目标闪避！叠满3层灼烧引爆高额真伤！",
            placementTip = "放在顺风带或拐角必经之地，焦油火海能覆盖全队经过的怪，前中期清场极强。",
            dmgStars = 4, rangeStars = 3, speedStars = 3, utilityLabel = "火海", utilityStars = 5
        )
        TowerType.LIGHTNING_PILLAR -> TowerGuideInfo(
            roleTag = "感电超导链雷",
            plainSummary = "6链法术闪电为敌人施加4秒【感电】状态：全塔对其伤害+15%，且每受击2次溅射连锁电弧！",
            placementTip = "和瓶子炮/多重箭等高频塔绝配！敌人越密集，感电触发的连锁电弧越多。",
            dmgStars = 4, rangeStars = 4, speedStars = 4, utilityLabel = "感电", utilityStars = 5
        )
        TowerType.FOXFIRE -> TowerGuideInfo(
            roleTag = "破盾四连弩",
            plainSummary = "每次齐射4发必中箭（单怪时集中齐射+35%伤害），拆【次数盾】和【灵盾矩阵】速度全游戏第一！",
            placementTip = "放在【聚能法阵】或太阳花旁吃满攻速，遇到次数盾怪海时它是救命主力。",
            dmgStars = 4, rangeStars = 4, speedStars = 4, utilityLabel = "破盾", utilityStars = 5
        )
        TowerType.SOLAR_BEAM -> TowerGuideInfo(
            roleTag = "双抗熔毁激光",
            plainSummary = "持续锁定升温至+240%伤害，同时每击熔毁目标护甲与法抗最高60%，团队打Boss的灵魂核心！",
            placementTip = "放在长直道狙击高地或熔台，配合冰冻星定住Boss即可原地光速融化。",
            dmgStars = 5, rangeStars = 4, speedStars = 4, utilityLabel = "熔双抗", utilityStars = 5
        )
        TowerType.METEOR_MORTAR -> TowerGuideInfo(
            roleTag = "超距重炮(有盲区)",
            plainSummary = "超远2.15格巨爆+碎冰联动，但1.65格内有近身盲区无法开火！需要前排控制或速射塔护航。",
            placementTip = "切忌贴着出怪口乱摆！必须放在后排高地/孤狼点位跨路炮轰，外圈火力统治半张图。",
            dmgStars = 5, rangeStars = 5, speedStars = 2, utilityLabel = "超距", utilityStars = 5
        )
        TowerType.SUSANOO -> TowerGuideInfo(
            roleTag = "蓄能轨道天雷",
            plainSummary = "空窗期持续蓄能，最高打出3.0倍无视双抗真伤4链天雷！清漏网Boss和精英一发入魂！",
            placementTip = "后期神装，放在【孤狼狙击】高地或战线后方充当终极斩杀炮台。",
            dmgStars = 5, rangeStars = 4, speedStars = 3, utilityLabel = "蓄能真伤", utilityStars = 5
        )
    }
}
