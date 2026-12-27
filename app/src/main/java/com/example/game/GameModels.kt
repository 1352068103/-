package com.example.game

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.RarityCommon
import com.example.ui.theme.RarityEpic
import com.example.ui.theme.RarityFine
import com.example.ui.theme.RarityMythic
import com.example.ui.theme.RarityRare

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
    val isBuildable: Boolean = true
) {
    // ─── 辅助 (Unified Aura + Support + Economy) ───
    GALE_FAN(
        7, "光环太阳花", "光", TowerCategory.SUPPORT, 95,
        42.0, 1.25f, 2.9f, 0xFFE67E22, 0xFFFFF3A8,
        "合体全能光环塔：给周围炮塔+18%攻/+16%速/+12%暴/+25%暴伤/+12%破甲/+15%射程，自身全周清矿产阳光+每波生金",
        splashRadiusTiles = 2.6f, goldPerHit = 2,
        auraAtkBonus = 0.18f, auraSpdBonus = 0.16f, auraCritRateBonus = 0.12f,
        auraCritDmgBonus = 0.25f, auraPierceBonus = 0.12f, auraRangeBonus = 0.15f,
        isPulse = true, damageType = DamageType.MAGIC
    ),
    LUCKY_CAT(
        15, "金元宝", "金", TowerCategory.SUPPORT, 110,
        32.0, 1.1f, 2.8f, 0xFFE09F3E, 0xFFFFF3D6,
        "（已并入光环太阳花）",
        goldPerHit = 2, auraAtkBonus = 0.20f, damageType = DamageType.PHYSICAL, isBuildable = false
    ),

    // ─── 控制 (Control: slow, shared-poison burst, armor-shred + stun, freeze) ───
    FROST_ORB(
        4, "便便塔", "慢", TowerCategory.CONTROL, 55,
        30.0, 1.3f, 2.7f, 0xFF8B5E3C, 0xFFFFDFB0,
        "物理范围减速42%，高性价比开局控场",
        splashRadiusTiles = 1.4f, slowPercent = 0.42f, slowDuration = 2.6f, damageType = DamageType.PHYSICAL
    ),
    POISON_LANTERN(
        5, "毒针塔", "毒", TowerCategory.CONTROL, 75,
        26.0, 1.4f, 2.7f, 0xFF558B2F, 0xFFC5E1A5,
        "共用剧毒：全塔共享debuff，叠满5层立刻造成当前生命3%法伤(可暴击)",
        splashRadiusTiles = 1.25f, poisonDpsRatio = 0.03f, basePierce = 0.15f, damageType = DamageType.MAGIC
    ),
    ARMOR_BREAKER(
        6, "鱼刺塔", "刺", TowerCategory.CONTROL, 85,
        46.0, 1.2f, 3.1f, 0xFF456D85, 0xFFFFD166,
        "物理重击：32%碎甲 + 25%穿透 + 24%几率眩晕",
        armorShredRatio = 0.32f, basePierce = 0.25f, stunChance = 0.24f, stunDuration = 1.0f, damageType = DamageType.PHYSICAL
    ),
    BLIZZARD(
        11, "冰冻星", "冰", TowerCategory.CONTROL, 110,
        36.0, 1.05f, 3.0f, 0xFF2B8CBE, 0xFFEAF6FF,
        "法术大范围减速50% + 25%几率原地冰冻",
        splashRadiusTiles = 1.5f, slowPercent = 0.50f, slowDuration = 2.8f, freezeChance = 0.25f, damageType = DamageType.MAGIC
    ),

    // ─── 攻击 (Cheap & high-impact DPS) ───
    KUNAI(
        1, "瓶子炮", "瓶", TowerCategory.ATTACK, 40,
        38.0, 2.25f, 2.9f, 0xFF3A7D5C, 0xFFFFD84D,
        "快速物理点射，性价比极高的开局清怪与拆矿小炮",
        damageType = DamageType.PHYSICAL
    ),
    TALISMAN(
        2, "星星塔", "星", TowerCategory.ATTACK, 65,
        44.0, 2.5f, 3.2f, 0xFFFF5C8A, 0xFFFFE5EE,
        "法术追踪星星必中不偏，专克高速与残影怪",
        isHoming = true, damageType = DamageType.MAGIC
    ),
    FLAME_CANNON(
        3, "汽油瓶", "火", TowerCategory.ATTACK, 75,
        48.0, 1.0f, 2.6f, 0xFFD9532F, 0xFFFFCA3A,
        "法术爆炸 + 真伤灼烧(无视甲抗，可叠3层)",
        splashRadiusTiles = 1.3f, burnDpsRatio = 0.38f, damageType = DamageType.MAGIC
    ),
    LIGHTNING_PILLAR(
        8, "闪电球", "电", TowerCategory.ATTACK, 95,
        40.0, 1.2f, 3.1f, 0xFF5B4B9E, 0xFFFFE066,
        "法术连锁闪电弹射4名怪兽",
        chainCount = 4, damageType = DamageType.MAGIC
    ),
    FOXFIRE(
        9, "多重箭", "箭", TowerCategory.ATTACK, 100,
        32.0, 1.35f, 3.2f, 0xFF2A9D8F, 0xFF9BF6FF,
        "同时发射3发物理必中追踪箭矢",
        multiTargets = 3, isHoming = true, damageType = DamageType.PHYSICAL
    ),
    SOLAR_BEAM(
        13, "手电筒", "光", TowerCategory.ATTACK, 125,
        52.0, 2.0f, 3.4f, 0xFFD99B26, 0xFFFFF3B0,
        "法术激光锁定升温，单挑首领神器",
        isLaser = true, basePierce = 0.22f, damageType = DamageType.MAGIC
    ),
    METEOR_MORTAR(
        14, "火箭炮", "炮", TowerCategory.ATTACK, 140,
        128.0, 0.50f, 4.8f, 0xFFB83227, 0xFFFFCA3A,
        "物理重炮轰炸 + 35%破甲 + 真伤灼烧(可叠3层)",
        splashRadiusTiles = 1.65f, burnDpsRatio = 0.28f, basePierce = 0.35f, damageType = DamageType.PHYSICAL
    ),
    SUSANOO(
        20, "超级炮", "超", TowerCategory.ATTACK, 220,
        165.0, 1.1f, 3.6f, 0xFF2B2D42, 0xFF64DFDF,
        "真伤连锁雷暴，无视护甲与法抗",
        chainCount = 3, isTrueDamage = true, basePierce = 0.65f, damageType = DamageType.TRUE
    );

    val emitsAura: Boolean
        get() = auraAtkBonus > 0f || auraSpdBonus > 0f || auraCritRateBonus > 0f ||
            auraCritDmgBonus > 0f || auraPierceBonus > 0f || auraRangeBonus > 0f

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
    // 8 基础散件（纯技能·不加面板数值）
    COMP_SWORD(
        "sword", "破刃小刀", 0xFFF59E0B, "⚔️", true, null, null,
        "技能·锋芒：每3击附带100%物理斩击",
        "散件技能 · 可二合一合成末世/无尽等神装"
    ),
    COMP_BOW(
        "bow", "速射弓弦", 0xFF10B981, "🏹", true, null, null,
        "技能·连矢：20%几率追加1发60%飞箭",
        "散件技能 · 可二合一合成电刀/末世/飓风"
    ),
    COMP_ROD(
        "rod", "星尘魔杖", 0xFF8B5CF6, "🪄", true, null, null,
        "技能·星弹：命中溅射0.8格35%法伤",
        "散件技能 · 可二合一合成卢登回响/鬼书"
    ),
    COMP_GLOVE(
        "glove", "火花拳套", 0xFFEC4899, "🥊", true, null, null,
        "技能·火花：22%几率弹跳1道50%小电弧",
        "散件技能 · 可二合一合成无尽/冥火/破甲弓"
    ),
    COMP_TEAR(
        "tear", "魔力水滴", 0xFF38BDF8, "💧", true, null, null,
        "技能·回能：18%几率当前冷却减半",
        "散件技能 · 可二合一合成电刀/蓝霸符/冰心"
    ),
    COMP_BELT(
        "belt", "太阳徽记", 0xFF22C55E, "🦺", true, null, null,
        "技能·炙烤：命中附带18%真伤灼烧(1层)",
        "散件技能 · 可二合一合成日炎/鬼书/聚宝剑"
    ),
    COMP_ARMOR(
        "armor", "寒铁碎片", 0xFF64748B, "🛡️", true, null, null,
        "技能·寒霜：20%几率减速25%持续1.2秒",
        "散件技能 · 可二合一合成冰心/飓风/日炎"
    ),
    COMP_SPATULA(
        "spatula", "金铲铲", 0xFFFFC300, "🍳", true, null, null,
        "技能·淘金：30%几率命中额外+2金币",
        "配任意散件合成【神雷金铲皇冠】!"
    ),

    // 16 二合一纯技能成装（零数值加成 · 全特效技能流派）
    GIANT_SLAYER(
        "giant_slayer", "末世破败刃", 0xFFE53935, "🩸", false, "sword", "bow",
        "技能·末世：每次命中额外造成当前生命4%物伤",
        "光明→当前生命6%物伤 · 血刃撕裂专克坦克与首领"
    ),
    STATIKK_SHIV(
        "statikk_shiv", "斯塔缇克电刀", 0xFF00B4D8, "⚡", false, "bow", "tear",
        "技能·电刀：每3击弹射4名敌人110%法伤+破1盾碎甲",
        "光明→每2击弹射5名165%法伤 · 高频清群破次数盾"
    ),
    RABADON(
        "rabadon", "卢登的回响", 0xFF7C3AED, "🔮", false, "rod", "rod",
        "技能·回响：每3击引爆1.85格145%法伤+4发追踪弹",
        "光明→每2击引爆220%法伤+6发弹 · 奥术爆发核心"
    ),
    INFINITY_EDGE(
        "infinity_edge", "无尽天罚剑", 0xFFFFA000, "🗡️", false, "sword", "glove",
        "技能·天罚：每4击必暴天罚重劈240%真伤溅射",
        "光明→每3击340%真伤暴劈 · 极致力大砖飞"
    ),
    GUINSOO(
        "guinsoo", "鬼索幻影刃", 0xFFFF5722, "🔥", false, "rod", "bow",
        "技能·幻影：满5击触发2发75%伤害幻影追击",
        "光明→满5击触发3发110%幻影连击 · 连击神装"
    ),
    JEWELED_GAUNTLET(
        "jeweled_gauntlet", "冥火破盾套", 0xFFAB47BC, "💎", false, "rod", "glove",
        "技能·冥火：每次命中引爆55%额外法伤(对盾×2)",
        "光明→85%额外法伤(对护盾×2) · 专炸法盾与物理盾"
    ),
    SHOJIN(
        "shojin", "青龙疾风矛", 0xFF29B6F6, "🔱", false, "sword", "tear",
        "技能·青龙：40%几率触发90%剑气斩并缩短冷却",
        "光明→60%几率触发135%剑气 · 连招不停歇"
    ),
    LAST_WHISPER(
        "last_whisper", "穿甲狙击弓", 0xFFFB7185, "🎯", false, "bow", "glove",
        "技能·狙击：每3击射出160%真伤破甲箭(碎甲40%)",
        "光明→每2击射出240%真伤箭 · 无视铁甲重炮"
    ),
    BLOOD_GOLD(
        "blood_gold", "聚宝点金剑", 0xFFF59E0B, "🪙", false, "sword", "belt",
        "技能·点金：命中+3金，击杀炸1.5格70%真伤再+8金",
        "光明→命中+5金，击杀炸105%真伤+12金 · 印钞爆破"
    ),
    MORELLO(
        "morello", "鬼书炼狱炎", 0xFFEF4444, "📕", false, "rod", "belt",
        "技能·重伤：1.3格黑炎灼烧(5层)+封锁75%回血",
        "光明→灼烧×1.5+1.7格黑炎 · 完克回血与重生怪"
    ),
    BLUE_BUFF(
        "blue_buff", "蓝霸符瞬星", 0xFF2563EB, "🔷", false, "tear", "tear",
        "技能·瞬星：每2击立即减65%冷却并射2发奥术飞星",
        "光明→每2击减80%冷却并射3发90%飞星 · 机关枪模式"
    ),
    HURRICANE(
        "hurricane", "飓风分裂箭", 0xFF14B8A6, "🌀", false, "bow", "armor",
        "技能·分裂：每次攻击额外向2名敌人射出65%追踪箭",
        "光明→额外向3名敌人射出95%风箭 · 单体变群伤"
    ),
    SUNFIRE_AURA(
        "sunfire_aura", "日炎圣焰盾", 0xFFF97316, "☀️", false, "armor", "belt",
        "技能·圣焰：每2.2s灼烧2.8格120%真伤并加速友塔",
        "光明→每1.5s爆发180%圣焰震波 · 前排光环战神"
    ),
    FROZEN_HEART(
        "frozen_heart", "极寒冰心甲", 0xFF0EA5E9, "❄️", false, "armor", "tear",
        "技能·冰心：每3击引爆1.9格冰星减速55%+38%冰冻",
        "光明→每2击引爆55%几率冰冻 · 全能强控装"
    ),
    SPATULA_CROWN(
        "spatula_crown", "神雷金铲冠", 0xFFFFB703, "👑", false, "spatula", "spatula",
        "技能·天雷：每4击落雷210%真伤破2盾晕+波末+25金",
        "光明→每3击315%真伤破3盾+波末+38金 · 全能神冠"
    ),
    THIEVES_GLOVES(
        "thieves_gloves", "星陨万能套", 0xFFDB2777, "🧤", false, "glove", "glove",
        "技能·星陨：每击随机落雷/冰冻新星/碎甲/爆金币",
        "光明→每击同时连发2种随机技能 · 惊喜百宝箱"
    ),
    CRIT_CONVERTER(
        "crit_converter", "溢暴转攻刃", 0xFFE11D48, "💢", false, "glove", "armor",
        "技能·溢暴转攻：超出100%暴击每1%转+3%攻击并触发真伤斩",
        "光明→每溢出1%暴击转+4.5%攻击 · 暴击溢出流核心神装"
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
    val slot: Int, // 1..3 for TFT equipment slots (normalized on equip)
    val rarity: MitamaRarity, // COMMON/FINE = 散件, RARE/EPIC = 成装, MYTHIC = 光明至臻成装(×1.50技能威力)
    val level: Int, // unused (kept for DB compatibility)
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
            "✨光明强化(×1.5)：${set.fourPieceDesc}"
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
    val overcappedCrit: Float = 0f
)

enum class RelicId {
    GLOBAL_ATK, GLOBAL_SPD, CRIT_BLESSING, ARMOR_CRACK,
    CHEAP_UPGRADE, AURA_OVERDRIVE, WAVE_INTEREST, SLOW_BOOST,
    BOSS_SLAYER, RADISH_HEAL, EXTRA_BOUNTY, FREEZE_TOUCH,
    SOUL_MAGNET, TRUE_SPARK, LONG_REACH, CHAIN_PLUS,
    SPLASH_AMP, LUCKY_CHARM
}

data class RoguelikeRelic(
    val id: RelicId,
    val name: String,
    val desc: String,
    val accentHex: Long,
    val stacks: Int = 1
)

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
    val magicResistMult: Double = 1.0
) {
    NORMAL("粉泥怪", 1.35, 1.25, 1.0f, 1.0f, 0.30f, 0xFFFF7AA2, 0xFFFFE5EE, 1, 1.15),
    FAST("闪电兔", 1.15, 0.95, 1.52f, 1.05f, 0.27f, 0xFF26A65B, 0xFFA8E6CF, 1, 1.0),
    ARMORED("铁甲龟", 3.20, 3.6, 0.78f, 1.40f, 0.35f, 0xFF4A5759, 0xFFFFB703, 1, 1.10),
    SHIELDED("次数盾怪", 2.45, 2.3, 0.52f, 1.30f, 0.34f, 0xFF2A6F97, 0xFF90E0EF, 1, 2.20),
    SWARM("小飞鼠", 0.95, 0.85, 1.34f, 0.85f, 0.23f, 0xFFFF6B6B, 0xFFFAD2E1, 1, 0.85),
    ELITE("尖角王", 7.2, 3.1, 0.88f, 3.0f, 0.41f, 0xFFD62828, 0xFFFFBA08, 2, 1.95),
    BOSS("巨型首领", 19.0, 2.5, 0.66f, 9.0f, 0.52f, 0xFF6A4C93, 0xFFFF595E, 5, 1.80)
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
    var damageReductionTimer: Float = 0f,
    var warlordBoosted: Boolean = false,
    val isSummoned: Boolean = false,
    val pathIndex: Int = 0,
    var poleVaultUsed: Boolean = false,
    var impThrowUsed: Boolean = false,
    var tileAttackCooldown: Float = 0f,
    var lapsRemaining: Int = 0,
    val isTreasure: Boolean = false,
    var grievousWoundsTimer: Float = 0f
) {
    val shield: Double get() = physShield + magicShield + trueShield
    val maxShield: Double get() = maxPhysShield + maxMagicShield + maxTrueShield
}

enum class ObstacleKind(val label: String, val baseHp: Double, val goldBonus: Int, val colorHex: Long) {
    MOSS_ROCK("小石块", 95.0, 22, 0xFF7D8570),
    BAMBOO_CLUMP("小树丛", 130.0, 28, 0xFF3D9957),
    STONE_LANTERN("彩灯柱", 190.0, 42, 0xFFC0A078),
    GOLDEN_CHEST("黄金宝箱", 260.0, 68, 0xFFF5B727),
    SHRINE_SEAL("紫晶矿", 340.0, 55, 0xFF9B5DE5),
    BOSS_BLOCK("封锁方块", 420.0, 35, 0xFFE63946)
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

enum class TowerEvolution(
    val category: TowerCategory,
    val displayName: String,
    val emoji: String,
    val shortDesc: String,
    val accentHex: Long
) {
    // ATTACK evolutions
    DOUBLE_SHOT(TowerCategory.ATTACK, "连射狂潮", "🎯", "每次攻击额外发射 1 发副弹（伤害55%）", 0xFFFF7A00),
    CHAIN_ARC(TowerCategory.ATTACK, "雷暴连锁", "⚡", "命中触发紫色连锁闪电弹射 2 名敌人", 0xFF8B5CF6),
    CRIT_CANNON(TowerCategory.ATTACK, "暴击重炮", "💥", "暴击率+20%、暴伤+65%，暴击小范围溅射", 0xFFEF4444),
    // CONTROL evolutions
    SHATTER_ICE(TowerCategory.CONTROL, "极寒碎冰", "❄️", "伤害+45%、范围+18%，命中附带破甲易伤", 0xFF06B6D4),
    PULSE_RING(TowerCategory.CONTROL, "连环脉冲", "🌀", "攻速+45%，每击释放扩散震波伤害周围", 0xFF3B82F6),
    FROST_GOLD(TowerCategory.CONTROL, "点金霜冻", "🪙", "每次命中额外 +2 金币（升2级 +4）", 0xFFF59E0B),
    // SUPPORT evolutions
    MEGA_AURA(TowerCategory.SUPPORT, "光环扩音", "📣", "光环范围+35%，光环增益效果+45%", 0xFFFF9F1C),
    GOLD_RAIN(TowerCategory.SUPPORT, "摇钱金光", "💰", "每波结束必掉大阳光球，自身金币+25%", 0xFFFACC15),
    WAR_DRUM(TowerCategory.SUPPORT, "狂热节拍", "🥁", "光环攻速再+25%，定期触发周围塔迷你狂暴", 0xFFEC4899);

    companion object {
        fun forCategory(cat: TowerCategory): List<TowerEvolution> = entries.filter { it.category == cat }
    }
}

enum class WaveEvent(
    val displayName: String,
    val emoji: String,
    val shortDesc: String,
    val colorHex: Long
) {
    NONE("", "", "", 0xFF000000),
    GOLD_RUSH("黄金狂欢", "💰", "全图金币×2 + 天降阳光球", 0xFFF59E0B),
    HASTE_STORM("极速风暴", "⚡", "全场炮塔攻速 +40%", 0xFF0EA5E9),
    CRIT_PARTY("暴击派对", "🔥", "全场暴击+30% 暴伤+40%", 0xFFEF4444),
    TREASURE_GOBLIN("宝箱兔来袭", "🎁", "击杀闪光宝藏兔爆金币+装备+1抽!", 0xFFEC4899),
    SLOW_MO("慢动作时刻", "❄️", "全场怪物移速 -30%", 0xFF06B6D4),
    CANDY_RAIN("糖果雨", "🍬", "送 1 颗能量豆 + 3 颗大阳光球", 0xFF22C55E)
}

data class ActiveSynergy(
    val id: String,
    val emoji: String,
    val name: String,
    val count: Int,
    val nextThreshold: Int,
    val tier: Int, // 0 = inactive, 1 = bronze, 2 = gold, 3 = prismatic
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
    var kills: Int = 0,
    var sealTimer: Float = 0f,
    var slowAuraTimer: Float = 0f,
    var slowAuraFactor: Float = 0f,
    var overdriveTimer: Float = 0f,
    var guinsooStacks: Int = 0,
    var evolutions: List<TowerEvolution> = emptyList(),
    var warDrumTimer: Float = 4.5f,
    var attackCount: Int = 0,
    var sunfireTimer: Float = 1.8f
) {
    /** Tower unlocks an evolution pick at Lv.5 and a second pick at Lv.10! */
    fun unlockedEvolutionCount(): Int = (if (level >= 5) 1 else 0) + (if (level >= 10) 1 else 0)
    fun canEvolveNow(): Boolean = evolutions.size < unlockedEvolutionCount()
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
    val triggerEquipSkill: Boolean = false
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
    val cols: Int,
    val rows: Int,
    val paths: List<List<Pair<Int, Int>>>,
    val waterTiles: Set<Pair<Int, Int>>,
    val decorTrees: Set<Pair<Int, Int>>,
    val obstacles: List<Triple<Int, Int, ObstacleKind>>,
    val theme: MapTheme = MapTheme.ORCHARD,
    val conveyorTiles: Map<Pair<Int, Int>, ConveyorKind> = emptyMap()
) {
    /** Primary path alias for compatibility with single-path helpers. */
    val path: List<Pair<Int, Int>> get() = paths.first()
    val spawnPoints: List<Pair<Int, Int>> get() = paths.map { it.first() }.distinct()
    val coreTile: Pair<Int, Int> get() = paths.first().last()
    val allPathTiles: Set<Pair<Int, Int>> by lazy { paths.flatten().toSet() }
}

enum class AppScreen {
    TITLE,
    BATTLE,
    SHRINE,
    HUB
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
    val relics: List<RoguelikeRelic> = emptyList(),
    val pendingRelicChoices: List<RoguelikeRelic> = emptyList(),
    val focusedObstacleId: Long? = null,
    val droppedSoulsThisRun: Int = 0,
    val monsterHpMultPreview: Double = 1.0,
    val monsterArmorPreview: Double = 12.0,
    val monsterMagicResistPreview: Double = 14.0,
    val waveGoldEarned: Int = 0,
    val totalGoldEarned: Int = 0,
    val activeBoss: Monster? = null,
    val bossSkillBanner: String? = null,
    val bossSkillBannerTimer: Float = 0f,
    val unlockedAffixCount: Int = 0,
    val nextBossWave: Int = 10,
    val nextBossType: BossType = BossType.OROCHI,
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
    val frameVersion: Long = 0L
)
