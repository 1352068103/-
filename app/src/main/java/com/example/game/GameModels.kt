package com.example.game

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.RarityCommon
import com.example.ui.theme.RarityEpic
import com.example.ui.theme.RarityFine
import com.example.ui.theme.RarityMythic
import com.example.ui.theme.RarityRare

enum class DifficultyMode(
    val label: String,
    val desc: String,
    val hpMult: Double,
    val armorMult: Double,
    val speedMult: Float,
    val rewardMult: Float,
    val accentHex: Long
) {
    STANDARD("标准模式", "稳步攀升 · 策略考验", 1.15, 1.0, 1.0f, 1.0f, 0xFF26A65B),
    CHALLENGE("勇者挑战", "血甲+65% · 词条提前 · 奖励×1.4", 1.65, 1.35, 1.08f, 1.4f, 0xFFFF8C24),
    INFERNO("炼狱无尽", "血甲×2.4 · 移速+16% · 奖励×2.0", 2.40, 1.75, 1.16f, 2.0f, 0xFFE63946),
    SIEGE("灾厄远征", "超长路线 · 怪潮围塔 · 怪物血量×1.55、护甲×1.25", 1.55, 1.25, 1.22f, 2.5f, 0xFF9B2226),
    ZOMBIE("末日尸潮", "尸群×1.7 · 啃食尸体 · 变异尸潮", 0.92, 0.85, 0.96f, 1.25f, 0xFF65A30D)
}

enum class TerrainTileKind(
    val label: String,
    val shortTag: String,
    val desc: String,
    val colorHex: Long,
    val borderHex: Long
) {
    HIGH_GROUND("狙击高地", "高", "高地加成：射程 +25%、暴击率 +18%", 0xFF38BDF8, 0xFF0284C7),
    MANA_NEXUS("聚能法阵", "阵", "法阵加成：攻速 +28%、破甲 +10%", 0xFFC084FC, 0xFF7C3AED),
    GOLD_VEIN("黄金矿脉", "矿", "矿脉加成：每次攻击额外 +2 金币、对盾伤 +25%", 0xFFFACC15, 0xFFD97706),
    VOLCANO_FORGE("狂怒熔台", "熔", "熔台加成：攻击力 +35%、暴伤 +35%，攻速 -10%", 0xFFFB7185, 0xFFDC2626)
}

enum class GroundZoneKind(val label: String, val colorHex: Long) {
    NAPALM("烈焰焦油", 0xFFFF6B35),
    MUD("黏滞泥沼", 0xFF8B5E3C),
    CORROSION("腐蚀尸液", 0xFF9BC53D)
}

data class GroundZone(
    val id: Long,
    val x: Float,
    val y: Float,
    val radius: Float,
    val kind: GroundZoneKind,
    val dps: Double,
    val slowAmount: Float,
    var life: Float,
    val maxLife: Float,
    val ownerTowerId: String,
    var tickTimer: Float = 0.25f
)

enum class WaveFormation(
    val displayName: String,
    val emoji: String,
    val hint: String,
    val colorHex: Long
) {
    BALANCED("常规先遣阵", "⚔️", "均衡混合推进", 0xFF64748B),
    RUSH_SWARM("极速虫潮", "🐇", "闪电兔会冲刺、小飞鼠抱团加速 · 推荐减速与范围控制", 0xFF26A65B),
    IRON_PHALANX("重甲铁壁阵", "🛡️", "铁甲龟会替同伴撑起护阵 · 推荐破甲并优先集火龟龟", 0xFFF59E0B),
    ARCANE_SHIELD("灵盾矩阵", "🔮", "泡泡盾怪会给队友补盾 · 推荐快速点杀盾怪与多段攻击", 0xFF38BDF8),
    ELITE_VANGUARD("精锐突击团", "👹", "尖角王会号令全队冲锋 · 推荐爆发集火先处理队长", 0xFFEF4444),
    BOSS_ASSAULT("首领降临", "👑", "巨型首领亲征 · 备好能量豆与破盾", 0xFF9B5DE5)
}

enum class TowerCategory(val label: String) {
    ATTACK("攻击"),
    CONTROL("控制"),
    SUPPORT("辅助")
}

enum class DamageType(val label: String, val shortLabel: String, val colorHex: Long) {
    PHYSICAL("物理", "物", 0xFFE2E8F0),
    MAGIC("法术", "法", 0xFF38BDF8),
    TRUE("真伤", "真", 0xFFFFD84D)
}

enum class TargetMode(val label: String) {
    FIRST("最前"),
    STRONG("最强"),
    CLOSE("最近"),
    LOW_HP("残血")
}

enum class TowerType(
    val id: Int,
    val displayName: String,
    val shortName: String,
    val category: TowerCategory,
    val cost: Int,
    val baseDamage: Double,
    val attackRate: Float,        // attacks per second
    val rangeTiles: Float,
    val colorHex: Long,
    val accentHex: Long,
    val desc: String,
    val splashRadiusTiles: Float = 0f,
    val slowPercent: Float = 0f,
    val slowDuration: Float = 0f,
    val freezeChance: Float = 0f,
    val burnDpsRatio: Float = 0f,
    val poisonDpsRatio: Float = 0f,
    val armorShredRatio: Float = 0f,
    val basePierce: Float = 0f,
    val chainCount: Int = 0,
    val stunChance: Float = 0f,
    val stunDuration: Float = 0f,
    val goldPerHit: Int = 0,
    val multiTargets: Int = 1,
    val auraAtkBonus: Float = 0f,
    val auraSpdBonus: Float = 0f,
    val auraCritRateBonus: Float = 0f,
    val auraCritDmgBonus: Float = 0f,
    val auraPierceBonus: Float = 0f,
    val auraRangeBonus: Float = 0f,
    val isLaser: Boolean = false,
    val isTrueDamage: Boolean = false,
    val isHoming: Boolean = false,
    val isPulse: Boolean = false,
    val damageType: DamageType = DamageType.PHYSICAL,
    val isBuildable: Boolean = true,
    val minRangeTiles: Float = 0f
) {
    // ─── 辅助 (Distinct Support Roles: Sun/Haste vs Crit/Bounty) ───
    GALE_FAN(
        7, "光环太阳花", "光", TowerCategory.SUPPORT, 115,
        24.0, 0.36f, 2.6f, 0xFFE67E22, 0xFFFFF3A8,
        "阳光充能：周围友塔攻击+8%、攻速+20%；日耀脉冲削次数盾、照破闪避，并赚取金币",
        splashRadiusTiles = 2.6f, goldPerHit = 1,
        auraAtkBonus = 0.08f, auraSpdBonus = 0.20f,
        isPulse = true, damageType = DamageType.MAGIC
    ),
    LUCKY_CAT(
        15, "招财战鼓猫", "猫", TowerCategory.SUPPORT, 95,
        28.0, 0.45f, 2.7f, 0xFFE09F3E, 0xFFFFF3D6,
        "悬赏标记：自身命中额外产金并标记目标；击杀悬赏目标获得额外金币，专精经济滚雪球",
        goldPerHit = 2,
        auraCritRateBonus = 0f, auraCritDmgBonus = 0f, auraRangeBonus = 0f,
        isHoming = true, damageType = DamageType.PHYSICAL, isBuildable = true
    ),
    HEALER_BELL(
        21, "铃兰医护塔", "愈", TowerCategory.SUPPORT, 135,
        0.0, 0.0f, 2.8f, 0xFF65BFA5, 0xFFE1FFF2,
        "持续治疗：每秒修复范围内友方防御塔16点耐久；优先照顾受损塔，灾厄远征中可修复被围攻的防线",
        isBuildable = true
    ),

    // ─── 控制 (Distinct Crowd-Control: Mud+Knockback / Plague Contagion / Armor Spear / Cryo Shatter) ───
    FROST_ORB(
        4, "便便塔", "慢", TowerCategory.CONTROL, 55,
        26.0, 0.50f, 2.8f, 0xFF8B5E3C, 0xFFFFDFB0,
        "黏黏泥潭：落点留下3.5秒减速泥浆并持续蹭血；每第4次命中把普通怪往回推0.7格",
        splashRadiusTiles = 1.45f, slowPercent = 0.45f, slowDuration = 2.5f, damageType = DamageType.PHYSICAL
    ),
    POISON_LANTERN(
        5, "毒针塔", "毒", TowerCategory.CONTROL, 75,
        24.0, 0.52f, 2.9f, 0xFF558B2F, 0xFFC5E1A5,
        "毒泡泡连锁：叠满5层爆出当前生命2%的毒伤并禁疗；中毒怪倒下时把毒层传给附近敌人",
        splashRadiusTiles = 1.30f, poisonDpsRatio = 0.02f, basePierce = 0.08f, damageType = DamageType.MAGIC
    ),
    ARMOR_BREAKER(
        6, "鱼刺塔", "刺", TowerCategory.CONTROL, 95,
        58.0, 0.48f, 3.2f, 0xFF456D85, 0xFFFFD166,
        "穿甲鱼刺：持续削弱护甲，32%概率眩晕；敌人护甲越厚，额外真伤越高，专扎铁壳怪",
        armorShredRatio = 0.50f, basePierce = 0.18f, stunChance = 0.32f, stunDuration = 1.15f, damageType = DamageType.PHYSICAL
    ),
    BLIZZARD(
        11, "冰冻星", "冰", TowerCategory.CONTROL, 115,
        34.0, 0.42f, 2.6f, 0xFF2B8CBE, 0xFFEAF6FF,
        "冰冰风暴：范围减速并概率冻住敌人；友军物理攻击和火箭命中冰冻目标时触发碎冰增伤",
        splashRadiusTiles = 2.6f, slowPercent = 0.52f, slowDuration = 3.0f, freezeChance = 0.32f, isPulse = true, damageType = DamageType.MAGIC
    ),

    // ─── 攻击 (Each tower has a genuine mechanical niche, no Rocket monopoly!) ───
    KUNAI(
        1, "瓶子炮", "瓶", TowerCategory.ATTACK, 40,
        36.0, 0.90f, 3.0f, 0xFF3A7D5C, 0xFFFFD84D,
        "专注连射：连续盯住同一目标会越打越疼；每6次攻击射出穿透电磁束，换目标仍保留部分专注",
        basePierce = 0.10f, damageType = DamageType.PHYSICAL
    ),
    TALISMAN(
        2, "星星塔", "星", TowerCategory.ATTACK, 65,
        42.0, 0.78f, 3.3f, 0xFFFF5C8A, 0xFFFFE5EE,
        "追星弹射：星弹自动追踪并弹射；高速或残血怪必暴击，击杀后返还40%剩余冷却",
        isHoming = true, damageType = DamageType.MAGIC
    ),
    FLAME_CANNON(
        3, "汽油瓶", "火", TowerCategory.ATTACK, 75,
        46.0, 0.44f, 2.8f, 0xFFD9532F, 0xFFFFCA3A,
        "汽油火海：落地留下3.5秒燃烧区域，持续灼烧并破除闪避；连续命中叠满3层后追加爆燃真伤",
        splashRadiusTiles = 1.55f, burnDpsRatio = 0.45f, damageType = DamageType.MAGIC
    ),
    LIGHTNING_PILLAR(
        8, "闪电球", "电", TowerCategory.ATTACK, 110,
        48.0, 0.50f, 3.2f, 0xFF5B4B9E, 0xFFFFE066,
        "噼啪连锁电：闪电最多弹射6个目标并施加感电；感电怪受到攻击时更疼，连续受击还会放出电弧",
        chainCount = 6, damageType = DamageType.MAGIC
    ),
    FOXFIRE(
        9, "多重箭", "箭", TowerCategory.ATTACK, 125,
        24.0, 0.52f, 3.3f, 0xFF2A9D8F, 0xFF9BF6FF,
        "四连发连弩：一轮射出4支追踪箭；怪物少时集中火力，怪群出现时自动分散清场",
        multiTargets = 4, isHoming = true, damageType = DamageType.PHYSICAL
    ),
    SOLAR_BEAM(
        13, "手电筒", "光", TowerCategory.ATTACK, 150,
        52.0, 0.68f, 3.4f, 0xFFD99B26, 0xFFFFF3B0,
        "持续灼光：锁定同一目标会逐渐升温增伤，并同时融化护甲与魔抗，越打越克制首领",
        isLaser = true, basePierce = 0.14f, damageType = DamageType.MAGIC
    ),
    METEOR_MORTAR(
        14, "火箭炮", "炮", TowerCategory.ATTACK, 205,
        180.0, 0.26f, 4.2f, 0xFFB83227, 0xFFFFCA3A,
        "全距爆破：重型火箭落地造成大范围爆炸并附带燃烧、削甲；不再有近身盲区，漏怪也能补炮",
        splashRadiusTiles = 2.05f, burnDpsRatio = 0.24f, armorShredRatio = 0.12f, basePierce = 0.10f,
        damageType = DamageType.PHYSICAL, minRangeTiles = 0f
    ),
    SUSANOO(
        20, "超级炮", "超", TowerCategory.ATTACK, 260,
        155.0, 0.36f, 3.7f, 0xFF2B2D42, 0xFF64DFDF,
        "蓄能天雷：每次开火前积攒轨道能量，蓄满后打出3倍真伤，并沿途电击多个目标",
        chainCount = 4, isTrueDamage = true, basePierce = 0.35f, damageType = DamageType.TRUE
    );

    val emitsAura: Boolean
        get() = auraAtkBonus > 0f || auraSpdBonus > 0f || auraCritRateBonus > 0f ||
            auraCritDmgBonus > 0f || auraPierceBonus > 0f || auraRangeBonus > 0f

    val evoGroup: TowerEvoGroup
        get() = when (this) {
            GALE_FAN, LUCKY_CAT, HEALER_BELL -> TowerEvoGroup.SUPPORT
            FROST_ORB, POISON_LANTERN, ARMOR_BREAKER, BLIZZARD -> TowerEvoGroup.CONTROL
            FLAME_CANNON, LIGHTNING_PILLAR, METEOR_MORTAR, SUSANOO -> TowerEvoGroup.AOE_STORM
            KUNAI, TALISMAN, FOXFIRE, SOLAR_BEAM -> TowerEvoGroup.PRECISION
        }

    companion object {
        val BUILDABLE: List<TowerType> by lazy { entries.filter { it.isBuildable } }
    }
}

enum class MitamaRarity(
    val label: String,
    val stars: Int,
    val color: Color,
    val subStatCount: Int,
    val mainMultiplier: Float,
    val subMultiplier: Float,
    val salvageValue: Int,
    val goldDustValue: Int
) {
    COMMON("良", 2, RarityCommon, 1, 0.75f, 0.7f, 6, 5),
    FINE("优", 3, RarityFine, 2, 0.95f, 0.9f, 12, 10),
    RARE("珍", 4, RarityRare, 3, 1.2f, 1.15f, 24, 22),
    EPIC("绝", 5, RarityEpic, 4, 1.5f, 1.4f, 45, 48),
    MYTHIC("极", 6, RarityMythic, 4, 1.9f, 1.75f, 90, 100)
}

enum class MitamaStatType(val label: String, val isPercent: Boolean) {
    ATK_FLAT("攻击", false),
    ATK_PCT("攻击%", true),
    ATK_SPD("攻速%", true),
    CRIT_RATE("暴击%", true),
    CRIT_DMG("暴伤%", true),
    PIERCE("破甲%", true),
    RANGE_PCT("射程%", true),
    AURA_AMP("光环%", true),
    EFFECT_HIT("命中%", true),
    GOLD_BONUS("掉落%", true)
}

enum class MitamaSet(
    val id: String,
    val displayName: String,
    val colorHex: Long,
    val emoji: String,
    val isComponent: Boolean,
    val recipeA: String? = null,
    val recipeB: String? = null,
    val twoPieceDesc: String,
    val fourPieceDesc: String,
    val atkPct: Float = 0f,
    val atkSpd: Float = 0f,
    val critRate: Float = 0f,
    val critDmg: Float = 0f,
    val pierce: Float = 0f,
    val rangePct: Float = 0f,
    val auraAmp: Float = 0f,
    val goldBonus: Float = 0f
) {
    COMP_SWORD(
        "sword", "叮当小短刀", 0xFFF59E0B, "⚔️", true, null, null,
        "技能·锋芒：每3击附带45%物理斩击",
        "散件技能 · 可合成咔嚓巨龙剪、咚咚大力剑等成装"
    ),
    COMP_BOW(
        "bow", "呼呼风弦", 0xFF10B981, "🏹", true, null, null,
        "技能·连矢：28%几率追加1发65%飞箭",
        "散件技能 · 可合成噼啪弹弹糖、咔嚓巨龙剪、呼啦啦旋风翅"
    ),
    COMP_ROD(
        "rod", "噗噜星星杖", 0xFF8B5CF6, "🪄", true, null, null,
        "技能·星弹：命中溅射0.85格25%法伤",
        "散件技能 · 可合成闪闪星星镜、噗噗焦糖书"
    ),
    COMP_GLOVE(
        "glove", "啪嗒电电手套", 0xFFEC4899, "🥊", true, null, null,
        "技能·火花：28%几率弹跳1道55%小电弧",
        "散件技能 · 可合成咚咚大力剑、啵啵紫晶球、嗖嗖穿甲箭"
    ),
    COMP_TEAR(
        "tear", "咕噜蓝水滴", 0xFF38BDF8, "💧", true, null, null,
        "技能·回能：15%几率使当前冷却缩短35%",
        "散件技能 · 可合成噼啪弹弹糖、蓝莓魔力糖、冰冰凉凉心"
    ),
    COMP_BELT(
        "belt", "暖烘烘腰包", 0xFF22C55E, "🦺", true, null, null,
        "技能·炙烤：命中附带22%真伤灼烧(1层)",
        "散件技能 · 可合成暖阳太阳牌、噗噗焦糖书、叮叮金币袋"
    ),
    COMP_ARMOR(
        "armor", "冰凉凉护片", 0xFF64748B, "🛡️", true, null, null,
        "技能·寒霜：25%几率减速25%持续1.6秒",
        "散件技能 · 可合成冰冰凉凉心、呼啦啦旋风翅、暖阳太阳牌"
    ),
    COMP_SPATULA(
        "spatula", "金灿灿锅铲", 0xFFFFC300, "🍳", true, null, null,
        "技能·淘金：30%几率命中额外+2金币",
        "与任意散件合成【轰隆隆雷神锅】"
    ),

    GIANT_SLAYER(
        "giant_slayer", "咔嚓巨龙剪", 0xFFE53935, "🩸", false, "sword", "bow",
        "技能·末世：命中撕裂当前生命4%物伤，首领有伤害上限",
        "光明→撕裂强度小幅提升，不提高触发频率 · 专精重甲与高生命目标"
    ),
    STATIKK_SHIV(
        "statikk_shiv", "噼啪弹弹糖", 0xFF00B4D8, "⚡", false, "bow", "tear",
        "技能·电刀：每2击弹射4名敌人约59%法伤并碎甲",
        "光明→最多弹射5名敌人，触发间隔不变 · 弹射清群并削弱护甲"
    ),
    RABADON(
        "rabadon", "闪闪星星镜", 0xFF7C3AED, "🔮", false, "rod", "rod",
        "技能·回响：每2击引爆范围法伤并发射4枚较弱追踪弹",
        "光明→额外增加1枚追踪弹，触发间隔不变 · 范围爆发与追踪兼备"
    ),
    INFINITY_EDGE(
        "infinity_edge", "咚咚大力剑", 0xFFFFA000, "🗡️", false, "sword", "glove",
        "技能·天罚：每3击造成约97%攻击力范围真伤",
        "光明→真伤威力小幅提升，仍每3击触发 · 以稳定爆发击穿重甲"
    ),
    GUINSOO(
        "guinsoo", "呼啦啦火焰轮", 0xFFFF5722, "🔥", false, "rod", "bow",
        "技能·幻影：每3击发射2道约61%真伤幻影",
        "光明→额外增加1道幻影，触发间隔不变 · 持续作战与追击"
    ),
    JEWELED_GAUNTLET(
        "jeweled_gauntlet", "啵啵紫晶球", 0xFFAB47BC, "💎", false, "rod", "glove",
        "技能·冥火：每次命中附加约40%法伤，对护盾伤害翻倍",
        "光明→额外伤害小幅提升，不改变触发频率 · 强化对护盾目标的压制"
    ),
    SHOJIN(
        "shojin", "转转小龙枪", 0xFF29B6F6, "🔱", false, "sword", "tear",
        "技能·青龙：40%几率触发约68%真伤剑气并略微缩短冷却",
        "光明→触发概率小幅提升，不产生额外连击 · 兼顾输出与技能循环"
    ),
    LAST_WHISPER(
        "last_whisper", "嗖嗖穿甲箭", 0xFFFB7185, "🎯", false, "bow", "glove",
        "技能·狙击：每2击射出约65%真伤破甲箭",
        "光明→强化破甲箭威力，不缩短触发间隔 · 针对高护甲敌人"
    ),
    BLOOD_GOLD(
        "blood_gold", "叮叮金币袋", 0xFFF59E0B, "🪙", false, "sword", "belt",
        "技能·点金：命中+2金，击杀造成范围真伤并额外+5金",
        "光明→命中+3金，击杀炸105%真伤+8金 · 兼顾击杀收益与范围伤害"
    ),
    MORELLO(
        "morello", "噗噗焦糖书", 0xFFEF4444, "📕", false, "rod", "belt",
        "技能·重伤：范围黑炎持续灼烧并封锁75%回血",
        "光明→扩大灼烧范围，不增加叠层上限 · 压制治疗与再生能力"
    ),
    BLUE_BUFF(
        "blue_buff", "蓝莓魔力糖", 0xFF2563EB, "🔷", false, "tear", "tear",
        "技能·瞬星：每2击缩短约一半剩余冷却并射2发飞星",
        "光明→多射1发飞星，冷却缩减不再突破上限 · 强化技能循环与飞星追击"
    ),
    HURRICANE(
        "hurricane", "呼啦啦旋风翅", 0xFF14B8A6, "🌀", false, "bow", "armor",
        "技能·分裂：每次攻击额外向2名敌人射出约47%追踪箭",
        "光明→最多额外攻击3名敌人，伤害不随目标数膨胀 · 提升多目标覆盖"
    ),
    SUNFIRE_AURA(
        "sunfire_aura", "暖阳太阳牌", 0xFFF97316, "☀️", false, "armor", "belt",
        "技能·圣焰：每2.2秒造成范围真伤灼烧并轻微加速友塔",
        "光明→提升圣焰威力，不缩短触发间隔 · 强化范围支援与持续灼烧"
    ),
    FROZEN_HEART(
        "frozen_heart", "冰冰凉凉心", 0xFF0EA5E9, "❄️", false, "armor", "tear",
        "技能·冰心：每2击造成范围伤害、减速并有38%概率冰冻",
        "光明→冰冻概率小幅提升，触发间隔不变 · 范围减速与冻结控制"
    ),
    SPATULA_CROWN(
        "spatula_crown", "轰隆隆雷神锅", 0xFFFFB703, "👑", false, "spatula", "spatula",
        "技能·天雷：每3击落雷造成约90%真伤、破盾并短暂眩晕",
        "光明→额外破盾并略增威力，不缩短触发间隔+波末+24金 · 兼具破盾、控制与落雷打击"
    ),
    THIEVES_GLOVES(
        "thieves_gloves", "变变变魔术手套", 0xFFDB2777, "🧤", false, "glove", "glove",
        "技能·星陨：每击随机触发落雷、冰冻、碎甲或金币效果",
        "光明→随机效果略微强化，每次攻击仍只触发一种 · 每次攻击带来一种随机战术效果"
    ),
    CRIT_CONVERTER(
        "crit_converter", "红彤彤暴击轮", 0xFFE11D48, "💢", false, "glove", "armor",
        "技能·溢暴：暴击附带真伤斩，溢出暴击转化攻击力（有上限）",
        "光明→真伤斩略强，溢出暴击收益受上限约束 · 溢出暴击可转化为额外攻击"
    );

    companion object {
        val COMPONENTS: List<MitamaSet> by lazy { entries.filter { it.isComponent } }
        val COMPLETED: List<MitamaSet> by lazy { entries.filter { !it.isComponent } }
    }

    fun isCompleted(): Boolean = !isComponent

    fun recipeLabel(): String {
        if (isComponent) return "基础散件"
        if (this == SPATULA_CROWN) return "🍳金铲铲 + 任意散件"
        val a = entries.firstOrNull { it.id == recipeA }
        val b = entries.firstOrNull { it.id == recipeB }
        return if (a != null && b != null) "${a.emoji}${a.displayName} + ${b.emoji}${b.displayName}" else "成装"
    }
}

data class MitamaSubStat(
    val type: MitamaStatType,
    val value: Float
)

data class MitamaSoul(
    val id: String,
    val set: MitamaSet,
    val slot: Int,
    val rarity: MitamaRarity,
    val level: Int,
    val mainType: MitamaStatType,
    val mainBaseValue: Float,
    val substats: List<MitamaSubStat>,
    val equippedTowerId: String? = null,
    val locked: Boolean = false
) {
    val isRadiant: Boolean
        get() = rarity == MitamaRarity.MYTHIC && !set.isComponent

    val tierLabel: String
        get() = when {
            set.isComponent -> "散件"
            isRadiant -> "光明"
            else -> "成装"
        }

    val tierMultiplier: Float
        get() = if (isRadiant) 1.50f else 1.0f

    val mainValue: Float
        get() = mainBaseValue * tierMultiplier

    fun enhanceCost(): Int = 100

    fun slotRoman(): String = when (slot) {
        1 -> "Ⅰ"
        2 -> "Ⅱ"
        3 -> "Ⅲ"
        else -> slot.toString()
    }

    fun formatStat(type: MitamaStatType, value: Float): String {
        return if (type.isPercent) {
            "${type.label} +${String.format("%.0f", value * 100f)}%"
        } else {
            "${type.label} +${value.toInt()}"
        }
    }

    fun summaryLine(): String {
        return if (isRadiant) {
            "✨光明强化：${set.fourPieceDesc}"
        } else {
            set.twoPieceDesc
        }
    }
}

data class ComputedMitamaBonus(
    val atkFlat: Double = 0.0,
    val atkPct: Float = 0f,
    val atkSpdPct: Float = 0f,
    val critRate: Float = 0f,
    val critDmg: Float = 0f,
    val pierce: Float = 0f,
    val rangePct: Float = 0f,
    val auraAmp: Float = 0f,
    val effectHit: Float = 0f,
    val goldBonus: Float = 0f,
    val activeTwoSets: List<MitamaSet> = emptyList(),
    val activeFourSet: MitamaSet? = null,
    val radiantCount: Int = 0
)

data class ComputedTowerStats(
    val damage: Double,
    val attackRate: Float,
    val rangeTiles: Float,
    val critRate: Float,
    val critDmg: Float,
    val pierce: Float,
    val auraAtkBonus: Float,
    val auraSpdBonus: Float,
    val auraCritRateBonus: Float,
    val auraCritDmgBonus: Float,
    val auraPierceBonus: Float,
    val auraRangeBonus: Float,
    val emitAtkBonus: Float = 0f,
    val emitSpdBonus: Float = 0f,
    val emitCritRateBonus: Float = 0f,
    val emitCritDmgBonus: Float = 0f,
    val emitPierceBonus: Float = 0f,
    val emitRangeBonus: Float = 0f,
    val stackedAuraSources: Int,
    val effectHit: Float,
    val goldBonus: Float,
    val activeTwoSets: List<MitamaSet>,
    val activeFourSet: MitamaSet?,
    val radiantCount: Int = 0,
    val overcappedCrit: Float = 0f,
    val terrainTile: TerrainTileKind? = null,
    val isLoneWolf: Boolean = false
)

enum class RelicRarity(val label: String, val colorHex: Long) {
    COMMON("普通", 0xFF26A65B),
    RARE("稀有", 0xFF3A86FF),
    EPIC("史诗", 0xFF9B5DE5),
    CURSED("禁忌契约", 0xFFE63946)
}

enum class RelicId {
    SHATTER_ICE_NOVA,
    CONDUCTIVE_CHAIN,
    PLAGUE_SPREAD,
    LONE_WOLF,
    ELITE_SQUAD,
    EXECUTIONER,
    SHIELD_BREAKER,
    KNOCKBACK_GALE,
    ECHO_CAST,
    ARCANE_OVERLOAD,
    CHEAP_UPGRADE,
    WAVE_INTEREST,
    BOSS_SLAYER,
    SPLASH_AMP,
    AURA_OVERDRIVE,
    FAST_LEVELING,
    RADISH_AEGIS,
    CHRONO_RIFT,
    CURSED_GLASS_CANNON,
    CURSED_BLOOD_BOUNTY,
    CURSED_IRON_TRIAL,
    VOID_BATTERY, BLOOD_PACT, FROST_ORBIT, THUNDER_PRISM, GOLDEN_TOUCH,
    BERSERK_CORE, PHANTOM_BLADE, METEOR_SHOWER, VENOM_BLADE, SOLAR_CROWN,
    ASTRAL_FOCUS, IRON_DEFENDER, VAMPIRIC_DRAIN, OVERCLOCK_CHIP, LUCKY_COIN,
    SHADOW_STEP, GIGA_DRILL, CRYSTAL_HEART, TEMPEST_GALE, DIVINE_GRACE,
    CURSED_GREED, ABYSSAL_GAZE, BLAZE_WALK, CHRONO_WEAVER, TOXIC_CLOUD,
    THUNDER_LORD, NIGHTMARE_PACT, FROST_HEART, CELESTIAL_BLESSING, WEALTH_IS_POWER,
    ARCANE_SHIELD, TITAN_STRENGTH, SWARM_KILLER, BOSS_HUNTER, MYSTIC_ECHO,
    GOLDEN_SPARK, SHADOW_DANCER, ABYSS_CHAIN, PHOENIX_FEATHER, STORM_CALLER,
    CRYSTAL_SHARD, BERSERK_RAGE, ELITE_SLAYER, SACRED_HALO, VOID_WALKER,
    METEOR_CORE, FROST_BITE, BLOOD_HARVEST, AURA_MASTER, INFINITE_GROWTH,
    EMBER_BATTERY,
    FROZEN_FRACTURE,
    STATIC_HIVE,
    PLAGUE_CROWN,
    BOUNTY_COMPASS,
    LAST_STAND,
    GLASS_TEMPEST,
    RICOCHET_GAMBIT,
    OVERKILL_ENGINE,
    GOLDEN_ARMORY,
    WAVE_EATER,
    ROOTED_FORTRESS,
    STARFORGED_BARREL,
    HUNTER_MOON,
    MIRROR_VOLLEY,
    VOID_TAX,
    CINDER_HEART,
    CRITICAL_MASS,
    CHAIN_REACTION,
    AURA_RELAY,
    DEBT_TO_POWER,
    BLOOD_MOON,
    TIME_THIEF,
    BOSS_TROPHY,
    SWARM_FURNACE,
    SHIELD_EATER,
    POISON_ORCHARD,
    RADISH_RESONANCE,
    RELIC_MAGNET
}

data class RoguelikeRelic(
    val id: RelicId,
    val name: String,
    val desc: String,
    val accentHex: Long,
    val rarity: RelicRarity = RelicRarity.COMMON,
    val emoji: String = "✨",
    val stacks: Int = 1,
    val atkPct: Float = 0f,
    val ratePct: Float = 0f,
    val rangePct: Float = 0f,
    val critRatePct: Float = 0f,
    val critDamagePct: Float = 0f,
    val piercePct: Float = 0f,
    val goldPct: Float = 0f,
    val auraPct: Float = 0f,
    val splashPct: Float = 0f,
    val controlPct: Float = 0f
) {
    val isCursed: Boolean get() = rarity == RelicRarity.CURSED
}

enum class MonsterKind(
    val label: String,
    val hpMult: Double,
    val armorMult: Double,
    val speedMult: Float,
    val goldMult: Float,
    val radiusRatio: Float,
    val bodyHex: Long,
    val accentHex: Long,
    val coreDamage: Int,
    val magicResistMult: Double = 1.0,
    val skillName: String = "",
    val skillDesc: String = "",
    val skillCooldown: Float = 0f
) {
    NORMAL("粉泥怪", 1.35, 1.25, 1.0f, 1.0f, 0.30f, 0xFFFF7AA2, 0xFFFFE5EE, 1, 1.15,
        "黏糊糊", "普通基础怪物，负责组成波次节奏"),
    FAST("闪电兔", 1.15, 0.95, 1.54f, 1.05f, 0.27f, 0xFF26A65B, 0xFFA8E6CF, 1, 1.0,
        "蹦蹦冲刺", "每隔一段时间短暂高速冲刺，逼迫玩家提前布置拦截火力", 5.8f),
    ARMORED("铁甲龟", 3.30, 3.8, 0.78f, 1.40f, 0.35f, 0xFF4A5759, 0xFFFFB703, 1, 1.10,
        "龟壳护阵", "周期性缩进龟壳，为附近同伴提供短暂减伤", 7.2f),
    SHIELDED("泡泡盾怪", 2.55, 2.3, 0.56f, 1.35f, 0.34f, 0xFF2A6F97, 0xFF90E0EF, 1, 2.35,
        "泡泡分发", "周期性给附近同伴补充泡泡护盾，优先击破它能拆散敌群", 7.8f),
    SWARM("小飞鼠", 0.98, 0.85, 1.38f, 0.85f, 0.23f, 0xFFFF6B6B, 0xFFFAD2E1, 1, 0.85,
        "抱团乱窜", "附近同伴越多，整群移动越快；范围攻击能有效拆群"),
    ELITE("尖角王", 7.6, 3.2, 0.88f, 3.0f, 0.41f, 0xFFD62828, 0xFFFFBA08, 2, 2.0,
        "冲锋号令", "周期性号令附近同伴集体冲刺，优先处理队长可打断推进节奏", 9.0f),
    BOSS("巨型首领", 20.5, 2.7, 0.68f, 9.0f, 0.52f, 0xFF6A4C93, 0xFFFF595E, 5, 1.95)
}

data class Monster(
    val id: Long,
    val kind: MonsterKind,
    val wave: Int,
    var progress: Float, // 0f .. path.size - 1
    var x: Float,
    var y: Float,
    val maxHp: Double,
    var hp: Double,
    var baseArmor: Double,
    var baseMagicResist: Double = 0.0,
    var armorShred: Float = 0f,
    var magicShred: Float = 0f,
    var slowAmount: Float = 0f,
    var slowTimer: Float = 0f,
    var freezeTimer: Float = 0f,
    var stunTimer: Float = 0f,
    var burnDps: Double = 0.0,
    var burnTimer: Float = 0f,
    var burnStacks: Int = 0,
    var poisonDps: Double = 0.0,
    var poisonTimer: Float = 0f,
    var poisonStacks: Int = 0,
    var poisonTickTimer: Float = 0f,
    var poisonCritRate: Float = 0.05f,
    var poisonCritDmg: Float = 1.6f,
    val speedTilesPerSec: Float,
    val goldReward: Int,
    var hitFlash: Float = 0f,
    val affixes: List<MonsterAffix> = emptyList(),
    var physShield: Double = 0.0,
    var maxPhysShield: Double = 0.0,
    var magicShield: Double = 0.0,
    var maxMagicShield: Double = 0.0,
    var trueShield: Double = 0.0,
    var maxTrueShield: Double = 0.0,
    var hitShield: Int = 0,
    var maxHitShield: Int = 0,
    val bossType: BossType? = null,
    var skillCooldown: Float = 0f,
    val skillMaxCooldown: Float = 0f,
    var spawnAge: Float = 0f,
    var frenzyTimer: Float = 0f,
    var zombieAuraCooldown: Float = 3.0f,
    var isZombieInfected: Boolean = false,
    var isRottingBrute: Boolean = false,
    var isZombieScreamer: Boolean = false,
    var isZombieExploder: Boolean = false,
    var isZombieBroodmother: Boolean = false,
    var isZombieArmoredKing: Boolean = false,
    var zombieScreamCooldown: Float = 5.0f,
    var zombieBroodCooldown: Float = 7.5f,
    var zombieBroodHatches: Int = 0,
    var damageReductionTimer: Float = 0f,
    var warlordBoosted: Boolean = false,
    var siegeAttackCooldown: Float = 0.65f,
    val isSummoned: Boolean = false,
    val pathIndex: Int = 0,
    var poleVaultUsed: Boolean = false,
    var impThrowUsed: Boolean = false,
    var tileAttackCooldown: Float = 0f,
    var lapsRemaining: Int = 0,
    val maxLaps: Int = 1,
    val isTreasure: Boolean = false,
    var grievousWoundsTimer: Float = 0f,
    var vulnRatio: Float = 0f,
    var vulnTimer: Float = 0f,
    var shockedTimer: Float = 0f,
    var shockedHitCounter: Int = 0,
    var bountyMarkTimer: Float = 0f,
    var dodgeDisabledTimer: Float = 0f,
    var knockbackResistTimer: Float = 0f,
    var enrageTriggered: Boolean = false
) {
    val shield: Double get() = physShield + magicShield + trueShield
    val maxShield: Double get() = maxPhysShield + maxMagicShield + maxTrueShield
}

enum class ObstacleKind(val label: String, val baseHp: Double, val goldBonus: Int, val colorHex: Long) {
    MOSS_ROCK("小石块", 105.0, 16, 0xFF7D8570),
    BAMBOO_CLUMP("小树丛", 145.0, 20, 0xFF3D9957),
    STONE_LANTERN("彩灯柱", 210.0, 28, 0xFFC0A078),
    GOLDEN_CHEST("黄金宝箱", 280.0, 44, 0xFFF5B727),
    SHRINE_SEAL("紫晶矿", 360.0, 36, 0xFF9B5DE5),
    BOSS_BLOCK("封锁方块", 440.0, 24, 0xFFE63946)
}

data class MapObstacle(
    val id: Long,
    val gx: Int,
    val gy: Int,
    val kind: ObstacleKind,
    val maxHp: Double,
    var hp: Double,
    var hitFlash: Float = 0f
)

enum class TowerEvoGroup {
    PRECISION,
    AOE_STORM,
    CONTROL,
    SUPPORT
}

enum class TowerEvolution(
    val group: TowerEvoGroup,
    val displayName: String,
    val emoji: String,
    val shortDesc: String,
    val accentHex: Long,
    /** Tower-specific branches; legacy values stay available for old saved runs. */
    val ownerType: TowerType? = null,
    val damagePct: Float = 0f,
    val ratePct: Float = 0f,
    val rangePct: Float = 0f,
    val critRatePct: Float = 0f,
    val critDamagePct: Float = 0f,
    val piercePct: Float = 0f,
    val splashPct: Float = 0f,
    val chainBonus: Int = 0,
    val goldPct: Float = 0f,
    val controlPct: Float = 0f,
    val auraPct: Float = 0f
) {
    // PRECISION evolutions (瓶子炮/星星塔/多重箭/手电筒)
    DOUBLE_SHOT(TowerEvoGroup.PRECISION, "连射狂潮", "🎯", "每次攻击额外发射 1 发副弹（伤害65%）", 0xFFFF7A00),
    CRIT_CANNON(TowerEvoGroup.PRECISION, "致命专注", "💥", "暴击率+24%、暴伤+70%，对精英/首领+35%伤害", 0xFFEF4444),
    RAPID_OVERCLOCK(TowerEvoGroup.PRECISION, "超频连发", "⚡", "攻速+38%、射程+18%、破甲+12%，专注点杀", 0xFF0EA5E9),

    // AOE_STORM evolutions (汽油瓶/闪电球/火箭炮/超级炮)
    BLAST_EXPAND(TowerEvoGroup.AOE_STORM, "广域爆破", "💣", "溅射半径+38% / 弹射+2目标，群攻伤害+38%", 0xFFF97316),
    CLUSTER_CORE(TowerEvoGroup.AOE_STORM, "聚怪轰杀", "🔥", "每多命中1名敌人伤害+14%（最高+84%）", 0xFFEF4444),
    AFTERSHOCK(TowerEvoGroup.AOE_STORM, "余震裂变", "🌋", "引爆1.7格70%真实余震波并碎甲24%", 0xFF8B5CF6),

    // CONTROL evolutions (便便塔/毒针塔/鱼刺塔/冰冻星)
    SHATTER_ICE(TowerEvoGroup.CONTROL, "极寒碎甲", "❄️", "伤害+48%、范围+22%，命中额外碎甲25%", 0xFF06B6D4),
    PULSE_RING(TowerEvoGroup.CONTROL, "寒潮延控", "🌀", "攻速+40%，减速/冰冻/眩晕/泥沼/剧毒持续+38%", 0xFF3B82F6),
    VULN_CURSE(TowerEvoGroup.CONTROL, "易伤诅咒", "🧪", "受击目标受到全塔伤害额外+22%（持续4.0s）", 0xFF84CC16),

    // SUPPORT evolutions (光环太阳花 / 招财战鼓猫)
    MEGA_AURA(TowerEvoGroup.SUPPORT, "光环扩音", "📣", "光环范围+35%，光环增益效果+50%", 0xFFFF9F1C),
    GOLD_RAIN(TowerEvoGroup.SUPPORT, "摇钱金光", "💰", "每波结束掉大阳光球，辅助生金+40%且攻击+30%", 0xFFFACC15),
    WAR_DRUM(TowerEvoGroup.SUPPORT, "狂热节拍", "🥁", "光环攻速再+25%，定期触发周围塔迷你狂暴", 0xFFEC4899),

    // Tower-specific branches replace the old group-wide menu. Old enum values remain for save compatibility.
    KUNAI_FOCUS_DRILL(TowerEvoGroup.PRECISION, "定点钻心", "🎯", "伤害提高18%、暴击率提高8%，强化持续点杀", 0xFF16A34A, TowerType.KUNAI, damagePct=0.18f, critRatePct=0.08f),
    KUNAI_RAIL_BURST(TowerEvoGroup.PRECISION, "电磁贯穿", "⚡", "射程与穿透提升，强化直线贯穿", 0xFF0EA5E9, TowerType.KUNAI, rangePct=0.16f, piercePct=0.22f, chainBonus=1),
    TALISMAN_STARFALL(TowerEvoGroup.PRECISION, "流星追猎", "🌠", "追踪星弹弹射更多目标，专门处理分散怪群", 0xFF8B5CF6, TowerType.TALISMAN, chainBonus=2, rangePct=0.08f),
    TALISMAN_LAST_WISH(TowerEvoGroup.PRECISION, "终愿裁星", "💗", "强化暴击与单体收割，快速拔除残血精英", 0xFFEC4899, TowerType.TALISMAN, damagePct=0.16f, critRatePct=0.18f, critDamagePct=0.24f),
    FLAME_CINDER_FIELD(TowerEvoGroup.AOE_STORM, "余烬领域", "🔥", "扩大火区覆盖并强化区域压制，适合守路口", 0xFFF97316, TowerType.FLAME_CANNON, splashPct=0.30f, controlPct=0.20f),
    FLAME_FLASH_IGNITION(TowerEvoGroup.AOE_STORM, "瞬燃引爆", "💥", "牺牲覆盖换取更高爆发，强化燃烧输出", 0xFFDC2626, TowerType.FLAME_CANNON, damagePct=0.28f, critDamagePct=0.18f),
    FROST_MUD_KING(TowerEvoGroup.CONTROL, "深渊泥王", "🟤", "泥沼减速与控制时间大幅提高，专精拖延", 0xFF8B5E3C, TowerType.FROST_ORB, controlPct=0.42f, splashPct=0.14f),
    FROST_BACKWASH(TowerEvoGroup.CONTROL, "逆流寒潮", "❄️", "提高伤害与控制持续时间，适合守住萝卜门", 0xFF38BDF8, TowerType.FROST_ORB, damagePct=0.18f, controlPct=0.16f),
    POISON_PLAGUE_WELL(TowerEvoGroup.CONTROL, "瘟疫母巢", "☣️", "毒素覆盖更广、持续更久，适合密集虫潮", 0xFF65A30D, TowerType.POISON_LANTERN, controlPct=0.32f, splashPct=0.20f),
    POISON_EXECUTION_NEEDLE(TowerEvoGroup.CONTROL, "腐心毒针", "🧪", "强化毒伤与穿透，针对高血量精英", 0xFF84CC16, TowerType.POISON_LANTERN, damagePct=0.24f, piercePct=0.16f),
    ARMOR_PINPOINT(TowerEvoGroup.CONTROL, "穿甲手术", "🐟", "大幅提升破甲与单点击杀能力", 0xFF456D85, TowerType.ARMOR_BREAKER, damagePct=0.20f, piercePct=0.28f),
    ARMOR_TRIPWIRE(TowerEvoGroup.CONTROL, "鱼刺绊索", "🪤", "提高控制覆盖与攻速，成为精英拦截塔", 0xFFFFD166, TowerType.ARMOR_BREAKER, ratePct=0.14f, controlPct=0.34f),
    GALE_SOLAR_GRID(TowerEvoGroup.SUPPORT, "日耀电网", "☀️", "强化光环并扩大团队增益覆盖", 0xFFFF9F1C, TowerType.GALE_FAN, auraPct=0.32f, rangePct=0.14f),
    GALE_GOLDEN_HARVEST(TowerEvoGroup.SUPPORT, "丰收日轮", "🌻", "提高经济收益并补充少量输出", 0xFFFACC15, TowerType.GALE_FAN, goldPct=0.48f, damagePct=0.10f),
    LUCKY_CAT_BOUNTY_HUNT(TowerEvoGroup.SUPPORT, "悬赏猎团", "🐱", "强化悬赏标记与自身命中收益，偏向金币滚雪球", 0xFFE09F3E, TowerType.LUCKY_CAT, damagePct=0.16f, critRatePct=0.10f, auraPct=0.12f),
    LUCKY_CAT_GOLD_PARADE(TowerEvoGroup.SUPPORT, "招财巡游", "🪙", "提升命中赏金与悬赏击杀奖励，专精经济循环", 0xFFFFF3D6, TowerType.LUCKY_CAT, goldPct=0.55f, auraPct=0.10f),
    LIGHTNING_CHAIN_STORM(TowerEvoGroup.AOE_STORM, "万链雷暴", "🌩️", "闪电链覆盖更多敌人，群怪越密越强", 0xFF5B4B9E, TowerType.LIGHTNING_PILLAR, chainBonus=3, rangePct=0.08f),
    LIGHTNING_OVERLOAD(TowerEvoGroup.AOE_STORM, "超载电核", "🔋", "强化单次雷击威力，偏向精英点杀", 0xFFFFE066, TowerType.LIGHTNING_PILLAR, damagePct=0.26f, critDamagePct=0.18f),
    FOXFIRE_HAIL(TowerEvoGroup.PRECISION, "万箭齐鸣", "🏹", "提高齐射频率与多目标覆盖，专门清怪海", 0xFF2A9D8F, TowerType.FOXFIRE, ratePct=0.22f, chainBonus=1),
    FOXFIRE_HUNTER_MARK(TowerEvoGroup.PRECISION, "猎首箭契", "🎯", "强化集中火力与暴击，快速拔除关键目标", 0xFF14B8A6, TowerType.FOXFIRE, damagePct=0.22f, critRatePct=0.14f),
    BLIZZARD_WHITEOUT(TowerEvoGroup.CONTROL, "极昼白霜", "🌨️", "扩大冰暴控制圈并延长冻结，偏向全线控场", 0xFF7DD3FC, TowerType.BLIZZARD, splashPct=0.24f, controlPct=0.38f),
    BLIZZARD_SHATTER_PRISM(TowerEvoGroup.CONTROL, "碎晶棱镜", "💎", "牺牲控制覆盖换取更高伤害与穿透", 0xFF0EA5E9, TowerType.BLIZZARD, damagePct=0.24f, piercePct=0.18f),
    SOLAR_BEAM_SUNLANCE(TowerEvoGroup.PRECISION, "日冕长枪", "🔆", "射程与破甲提升，专精长直道狙击", 0xFFD99B26, TowerType.SOLAR_BEAM, rangePct=0.20f, piercePct=0.22f),
    SOLAR_BEAM_PRISM_CORE(TowerEvoGroup.PRECISION, "棱镜熔炉", "🔶", "强化持续输出与暴击伤害，专精融化单体", 0xFFFFF3B0, TowerType.SOLAR_BEAM, damagePct=0.30f, critDamagePct=0.18f),
    MORTAR_SIEGE_RADIUS(TowerEvoGroup.AOE_STORM, "攻城震荡", "💣", "爆炸范围显著扩大，适合多路线交汇点", 0xFFB83227, TowerType.METEOR_MORTAR, splashPct=0.38f, damagePct=0.08f),
    MORTAR_METEOR_RAIN(TowerEvoGroup.AOE_STORM, "流星连坠", "☄️", "牺牲单发威力换取更密集的火力覆盖", 0xFFFFCA3A, TowerType.METEOR_MORTAR, ratePct=0.24f, rangePct=0.08f),
    SUSANOO_STORM_ENGINE(TowerEvoGroup.AOE_STORM, "雷暴引擎", "⚡", "提高攻击频率与覆盖范围，增加雷击压制", 0xFF64DFDF, TowerType.SUSANOO, ratePct=0.28f, rangePct=0.08f),
    SUSANOO_DIVINE_VERDICT(TowerEvoGroup.AOE_STORM, "神罚裁决", "👑", "牺牲蓄能速度换取更高真伤与首领压制", 0xFF2B2D42, TowerType.SUSANOO, damagePct=0.32f, piercePct=0.18f),
    HEALER_BELL_SANCTUARY(TowerEvoGroup.SUPPORT, "圣铃结界", "🔔", "治疗范围扩大30%，范围内防御塔受到的围攻伤害降低12%", 0xFF65BFA5, TowerType.HEALER_BELL, rangePct=0.30f, auraPct=0.12f),
    HEALER_BELL_EMERGENCY(TowerEvoGroup.SUPPORT, "急救共鸣", "💚", "治疗速度提高45%，每隔一段时间为最受损友塔提供一次额外修复", 0xFF22C99A, TowerType.HEALER_BELL, ratePct=0.45f, controlPct=0.12f);

    companion object {
        fun forTower(type: TowerType): List<TowerEvolution> =
            entries.filter { it.ownerType == type }.ifEmpty { entries.filter { it.ownerType == null && it.group == type.evoGroup } }
    }
}

enum class WaveEvent(
    val displayName: String,
    val emoji: String,
    val shortDesc: String,
    val colorHex: Long
) {
    NONE("", "", "", 0xFF000000),
    GOLD_RUSH("黄金狂欢", "💰", "全图金币×1.8 + 天降阳光球", 0xFFF59E0B),
    HASTE_STORM("极速风暴", "⚡", "全场炮塔攻速 +35%", 0xFF0EA5E9),
    CRIT_PARTY("暴击派对", "🔥", "全场暴击+25% 暴伤+35%", 0xFFEF4444),
    TREASURE_GOBLIN("宝箱兔来袭", "🎁", "击杀闪光宝藏兔爆金币+装备+1抽!", 0xFFEC4899),
    SLOW_MO("寒流时刻", "❄️", "全场怪物移速 -25%", 0xFF06B6D4),
    CANDY_RAIN("补给空投", "🍬", "送 1 颗能量豆 + 2 颗大阳光球", 0xFF22C55E),
    ZOMBIE_HORDE_SURGE("尸潮突破", "🧟", "本波丧尸数量额外 +22%，分多路持续压迫", 0xFF65A30D),
    ZOMBIE_NIGHT_RUSH("黑夜暴走", "🌑", "感染者移动速度 +18%，优先拦截快尸", 0xFF475569),
    ZOMBIE_INFESTATION("腐化滋生", "☣️", "丧尸啃食尸体时恢复量提高，附近感染者更多", 0xFF84CC16),
    ZOMBIE_SUPPLY_CACHE("幸存者补给", "📦", "获得 90 金币与 1 颗能量豆", 0xFF22C55E),
    ZOMBIE_BLOOD_MOON("血月变异", "🩸", "尖啸者与腐烂巨尸出现率提高", 0xFFB91C1C)
}

data class ActiveSynergy(
    val id: String,
    val emoji: String,
    val name: String,
    val count: Int,
    val nextThreshold: Int,
    val tier: Int,
    val desc: String,
    val accentHex: Long
)

data class TowerInstance(
    val id: String,
    val type: TowerType,
    val gx: Int,
    val gy: Int,
    var level: Int = 1,
    var totalInvestedGold: Int = type.cost,
    var cooldown: Float = 0f,
    var angleRad: Float = 0f,
    var targetMode: TargetMode = TargetMode.FIRST,
    var pulseAnim: Float = 0f,
    var lastTargetId: Long? = null,
    var laserRamp: Float = 0f,
    var focusTargetId: Long? = null,
    var focusStacks: Int = 0,
    var idleCharge: Float = 0f,
    var kills: Int = 0,
    var sealTimer: Float = 0f,
    var slowAuraTimer: Float = 0f,
    var slowAuraFactor: Float = 0f,
    var overdriveTimer: Float = 0f,
    var guinsooStacks: Int = 0,
    var evolutions: List<TowerEvolution> = emptyList(),
    var warDrumTimer: Float = 4.5f,
    var attackCount: Int = 0,
    var sunfireTimer: Float = 1.8f,
    var durability: Double = 240.0,
    var maxDurability: Double = 240.0,
    var siegeRecoveryDelay: Float = 0f,
    /** Shared per-tower gate prevents a crowd of monsters from stacking hit events every frame. */
    var siegeHitCooldown: Float = 0f,
    var corrosionTimer: Float = 0f
) {
    /** One meaningful evolution milestone every ten tower levels. Legacy saved evolutions remain valid. */
    fun unlockedEvolutionCount(): Int = maxOf(level / 10, evolutions.size.coerceAtMost(2))
    fun nextEvolutionLevel(): Int = (evolutions.size + 1) * 10
    fun canEvolveNow(): Boolean = level >= nextEvolutionLevel()
    fun chosenEvolution(): TowerEvolution? = evolutions.firstOrNull()
    fun evolutionStacks(evo: TowerEvolution): Int = evolutions.count { it == evo }
}

data class Projectile(
    val id: Long,
    val towerId: String,
    val type: TowerType,
    var x: Float,
    var y: Float,
    val startX: Float,
    val startY: Float,
    val targetMonsterId: Long?,
    val targetObstacleId: Long?,
    var targetX: Float,
    var targetY: Float,
    val speedTilesPerSec: Float,
    val damage: Double,
    val isCrit: Boolean,
    val pierce: Float,
    val effectHit: Float,
    val goldPerHit: Int,
    val triggerEquipSkill: Boolean = false,
    val bounceCountLeft: Int = 0
)

data class BeamEffect(
    val id: Long,
    val points: List<Pair<Float, Float>>,
    val colorHex: Long,
    var life: Float,
    val maxLife: Float,
    val width: Float = 3f
)

data class RingEffect(
    val id: Long,
    val x: Float,
    val y: Float,
    val maxRadius: Float,
    val colorHex: Long,
    var life: Float,
    val maxLife: Float
)

data class FloatingText(
    val id: Long,
    var x: Float,
    var y: Float,
    val text: String,
    val colorHex: Long,
    var life: Float,
    val maxLife: Float,
    val isLarge: Boolean = false
)

data class SunOrb(
    val id: Long,
    val x: Float,
    val y: Float,
    val goldValue: Int,
    var life: Float,
    val maxLife: Float
)

data class LawnmowerSweep(
    val id: Long,
    val pathIndex: Int,
    var progress: Float,
    var x: Float,
    var y: Float
)

enum class BgmTrack(val label: String) {
    LOBBY("果园大厅"),
    ORCHARD("阳光果园"),
    DESERT("黄金沙洲"),
    SNOW("冰晶雪谷"),
    SAKURA("樱花秘境"),
    VOLCANO("熔岩堡垒")
}

enum class MapTheme(
    val bgmTrack: BgmTrack,
    val accentHex: Long,
    val backdropTopHex: Long,
    val backdropBottomHex: Long,
    val frameOuterHex: Long,
    val frameMidHex: Long,
    val pathShadowHex: Long,
    val pathOutlineHex: Long,
    val pathBorderHex: Long,
    val pathFillHex: Long,
    val pathDashHex: Long,
    val waterHex: Long,
    val waterHighlightHex: Long,
    val tileTintHex: Long
) {
    ORCHARD(
        BgmTrack.ORCHARD, 0xFF52C77E, 0xFF4F8938, 0xFF3A6E28,
        0xFF4F3017, 0xFFC88C52, 0x403A5922, 0xFF7D562E,
        0xFFDFC191, 0xFFFFF3CF, 0xFFD6B278, 0xFF4ECDC4, 0xFF9CEBFC, 0x18FFFFFF
    ),
    DESERT(
        BgmTrack.DESERT, 0xFFF4A261, 0xFFB8762E, 0xFF8C511B,
        0xFF522D14, 0xFFD4924A, 0x405E3410, 0xFF7A4419,
        0xFFE4BE84, 0xFFFBE7C1, 0xFFC98C47, 0xFF2EA9B8, 0xFF89ECEE, 0x1A6B3E0A
    ),
    SNOW(
        BgmTrack.SNOW, 0xFF72D5FF, 0xFF4E86B5, 0xFF33618A,
        0xFF244363, 0xFF7EB4DE, 0x3A2D4F6E, 0xFF4F7EA3,
        0xFFB5D8F0, 0xFFF3FAFF, 0xFF7DBCE6, 0xFF7CD4F2, 0xFFD6F7FF, 0x1C3B6F99
    ),
    SAKURA(
        BgmTrack.SAKURA, 0xFFFF8FAB, 0xFF3F7D59, 0xFF2F5E46,
        0xFF5A3343, 0xFFC27A94, 0x38364A3E, 0xFF7D4B5E,
        0xFFF2CED8, 0xFFFFF2F5, 0xFFE58FB0, 0xFF5EC2D6, 0xFFB9F2FA, 0x16FFFFFF
    ),
    VOLCANO(
        BgmTrack.VOLCANO, 0xFFFF6B35, 0xFF3B1F1B, 0xFF241110,
        0xFF1F1210, 0xFF7C3F2C, 0x55120A08, 0xFF2D1712,
        0xFF9E5F47, 0xFFD99A73, 0xFFFFCE66, 0xFFFF6B2B, 0xFFFFCC66, 0x1CFFE0B2
    )
}

enum class ConveyorKind(
    val label: String,
    val speedMult: Float,
    val trackHex: Long,
    val chevronHex: Long
) {
    BOOST("顺风加速带", 1.85f, 0xFFFF9F1C, 0xFFFFF3B0),
    REVERSE("逆流减速带", 0.62f, 0xFF00B4D8, 0xFFD0F4FF)
}

data class GameMapDef(
    val id: String,
    val name: String,
    val subtitle: String,
    val mechanicTag: String,
    val cols: Int,
    val rows: Int,
    val paths: List<List<Pair<Int, Int>>>,
    val waterTiles: Set<Pair<Int, Int>>,
    val decorTrees: Set<Pair<Int, Int>>,
    val obstacles: List<Triple<Int, Int, ObstacleKind>>,
    val theme: MapTheme = MapTheme.ORCHARD,
    val conveyorTiles: Map<Pair<Int, Int>, ConveyorKind> = emptyMap(),
    val terrainTiles: Map<Pair<Int, Int>, TerrainTileKind> = emptyMap(),
    val hiddenTerrainTiles: Map<Pair<Int, Int>, TerrainTileKind> = emptyMap()
) {
    val path: List<Pair<Int, Int>> get() = paths.first()
    val spawnPoints: List<Pair<Int, Int>> get() = paths.map { it.first() }.distinct()
    val coreTile: Pair<Int, Int> get() = paths.first().last()
    val allPathTiles: Set<Pair<Int, Int>> by lazy { paths.flatten().toSet() }
}

enum class AppScreen {
    TITLE,
    BATTLE,
    SHRINE,
    HUB,
    SURVIVAL
}

enum class GameStatus {
    PREPARING,
    RUNNING,
    PAUSED,
    RELIC_PICK,
    GAME_OVER
}

data class GameSnapshot(
    val map: GameMapDef,
    val difficulty: DifficultyMode = DifficultyMode.STANDARD,
    val wave: Int = 1,
    val maxWaves: Int = Int.MAX_VALUE,
    val status: GameStatus = GameStatus.PREPARING,
    val gold: Int = 240,
    val coreHp: Int = 20,
    val maxCoreHp: Int = 20,
    val speedMultiplier: Int = 1,
    val kills: Int = 0,
    val remainingToSpawn: Int = 0,
    val autoNextWave: Boolean = true,
    val nextWaveTimer: Float = 0f,
    val towers: List<TowerInstance> = emptyList(),
    val monsters: List<Monster> = emptyList(),
    val obstacles: List<MapObstacle> = emptyList(),
    val projectiles: List<Projectile> = emptyList(),
    val beams: List<BeamEffect> = emptyList(),
    val rings: List<RingEffect> = emptyList(),
    val floatingTexts: List<FloatingText> = emptyList(),
    val groundZones: List<GroundZone> = emptyList(),
    val revealedTerrainTiles: Map<Pair<Int, Int>, TerrainTileKind> = emptyMap(),
    val relics: List<RoguelikeRelic> = emptyList(),
    val pendingRelicChoices: List<RoguelikeRelic> = emptyList(),
    val relicRerollsLeft: Int = 2,
    val focusedObstacleId: Long? = null,
    val droppedSoulsThisRun: Int = 0,
    val monsterHpMultPreview: Double = 1.0,
    val monsterArmorPreview: Double = 12.0,
    val monsterMagicResistPreview: Double = 14.0,
    val waveGoldEarned: Int = 0,
    val totalGoldEarned: Int = 0,
    val activeBoss: Monster? = null,
    val activeBossCount: Int = 0,
    val bossSkillBanner: String? = null,
    val bossSkillBannerTimer: Float = 0f,
    val unlockedAffixCount: Int = 0,
    val nextBossWave: Int = 10,
    val nextBossType: BossType = BossType.OROCHI,
    val nextWaveFormation: WaveFormation = WaveFormation.BALANCED,
    val plantFood: Int = 1,
    val lawnmowersLeft: Int = 1,
    val sunOrbs: List<SunOrb> = emptyList(),
    val lawnmowers: List<LawnmowerSweep> = emptyList(),
    val comboCount: Int = 0,
    val comboTimer: Float = 0f,
    val comboMaxTimer: Float = 3.5f,
    val stormCharge: Float = 0f,
    val activeWaveEvent: WaveEvent = WaveEvent.NONE,
    val activeSynergies: List<ActiveSynergy> = emptyList(),
    val zombieEvolutionPoints: Int = 0,
    val zombieLastStandBonus: Float = 0f,
    val zombieInfectionStudy: Boolean = false,
    val zombieHordeStudy: Boolean = false,
    val zombieFortificationStudy: Boolean = false,
    val zombieInfectionMastery: Boolean = false,
    val zombieHordeMastery: Boolean = false,
    val zombieFortificationMastery: Boolean = false,
    val frameVersion: Long = 0L
)
