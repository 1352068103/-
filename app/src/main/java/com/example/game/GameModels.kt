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
    val damageType: DamageType = DamageType.PHYSICAL
) {
    // ─── 辅助 (Support + Aura + Economy: ALL attack AND radiate stackable buffs!) ───
    KUNAI(
        1, "瓶子炮", "瓶", TowerCategory.SUPPORT, 40,
        30.0, 2.2f, 2.8f, 0xFF3A7D5C, 0xFFFFD84D,
        "快速物理点射 + 辐射光环：周围炮塔攻速+15%",
        auraSpdBonus = 0.15f, damageType = DamageType.PHYSICAL
    ),
    TALISMAN(
        2, "星星塔", "星", TowerCategory.SUPPORT, 65,
        34.0, 2.5f, 3.1f, 0xFFFF5C8A, 0xFFFFE5EE,
        "法术追踪必中 + 光环：周围暴击+12% 暴伤+25% 破甲+10%",
        auraCritRateBonus = 0.12f, auraCritDmgBonus = 0.25f, auraPierceBonus = 0.10f, isHoming = true, damageType = DamageType.MAGIC
    ),
    GALE_FAN(
        7, "太阳花", "日", TowerCategory.SUPPORT, 85,
        38.0, 1.2f, 2.4f, 0xFFE67E22, 0xFFFFF3A8,
        "全周法术清群拆矿 + 光环：射程+15% 攻击+10% 攻速+8%",
        splashRadiusTiles = 2.4f, auraAtkBonus = 0.10f, auraSpdBonus = 0.08f, auraRangeBonus = 0.15f, isPulse = true, damageType = DamageType.MAGIC
    ),
    LUCKY_CAT(
        15, "金元宝", "金", TowerCategory.SUPPORT, 110,
        32.0, 1.1f, 2.8f, 0xFFE09F3E, 0xFFFFF3D6,
        "命中掉+2金产利息 + 光环：周围攻击+20%",
        goldPerHit = 2, auraAtkBonus = 0.20f, damageType = DamageType.PHYSICAL
    ),

    // ─── 控制 (Control: slow, poison, armor-shred + stun, freeze) ───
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

    // ─── 攻击 (Pure high-impact DPS) ───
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
    // 8 基础散件
    COMP_SWORD(
        "sword", "大剑", 0xFFF59E0B, "⚔️", true, null, null,
        "攻击+18%", "基础散件 · 可二合一合成成装",
        atkPct = 0.18f
    ),
    COMP_BOW(
        "bow", "弯弓", 0xFF10B981, "🏹", true, null, null,
        "攻速+18%", "基础散件 · 可二合一合成成装",
        atkSpd = 0.18f
    ),
    COMP_ROD(
        "rod", "魔棒", 0xFF8B5CF6, "🪄", true, null, null,
        "伤害+20%", "基础散件 · 可二合一合成成装",
        atkPct = 0.20f
    ),
    COMP_GLOVE(
        "glove", "拳套", 0xFFEC4899, "🥊", true, null, null,
        "暴击+15%", "基础散件 · 可二合一合成成装",
        critRate = 0.15f
    ),
    COMP_TEAR(
        "tear", "水滴", 0xFF38BDF8, "💧", true, null, null,
        "攻速+12% · 破甲+10%", "基础散件 · 可二合一合成成装",
        atkSpd = 0.12f, pierce = 0.10f
    ),
    COMP_BELT(
        "belt", "腰带", 0xFF22C55E, "🦺", true, null, null,
        "射程+10% · 攻击+10%", "基础散件 · 可二合一合成成装",
        rangePct = 0.10f, atkPct = 0.10f
    ),
    COMP_ARMOR(
        "armor", "铁甲", 0xFF64748B, "🛡️", true, null, null,
        "破甲+16% · 攻击+8%", "基础散件 · 可二合一合成成装",
        pierce = 0.16f, atkPct = 0.08f
    ),
    COMP_SPATULA(
        "spatula", "金铲铲", 0xFFFFC300, "🍳", true, null, null,
        "全属性+8%", "配任意散件合成【金铲铲皇冠】!",
        atkPct = 0.08f, atkSpd = 0.08f, critRate = 0.08f, pierce = 0.08f
    ),

    // 16 二合一成装（简单易懂·无斩杀）
    INFINITY_EDGE(
        "infinity_edge", "暴击大剑", 0xFFFFA000, "🗡️", false, "sword", "glove",
        "暴击+35% · 暴伤+45%", "大剑+拳套：高暴击高暴伤核心",
        critRate = 0.35f, critDmg = 0.45f
    ),
    GUINSOO(
        "guinsoo", "越打越快刀", 0xFFFF5722, "🔥", false, "rod", "bow",
        "攻击+12% · 攻速+24%", "魔棒+弯弓：每次命中叠+4%攻速(上限+72%)",
        atkPct = 0.12f, atkSpd = 0.24f
    ),
    GIANT_SLAYER(
        "giant_slayer", "打王神剑", 0xFFE53935, "⚒️", false, "sword", "bow",
        "攻击+24% · 攻速+18%", "大剑+弯弓：打首领/精英额外+28%伤害",
        atkPct = 0.24f, atkSpd = 0.18f
    ),
    JEWELED_GAUNTLET(
        "jeweled_gauntlet", "法爆拳套", 0xFFAB47BC, "💎", false, "rod", "glove",
        "攻击+22% · 暴击+26% · 暴伤+35%", "魔棒+拳套：法术与技能暴击爆发",
        atkPct = 0.22f, critRate = 0.26f, critDmg = 0.35f
    ),
    SHOJIN(
        "shojin", "连发长矛", 0xFF29B6F6, "🔱", false, "sword", "tear",
        "攻击+20% · 攻速+26% · 破甲+18%", "大剑+水滴：均衡高频破甲神器",
        atkPct = 0.20f, atkSpd = 0.26f, pierce = 0.18f
    ),
    LAST_WHISPER(
        "last_whisper", "破甲神弓", 0xFFFB7185, "🎯", false, "bow", "glove",
        "攻速+22% · 暴击+24%", "弯弓+拳套：暴击时碎甲30%",
        atkSpd = 0.22f, critRate = 0.24f
    ),
    BLOOD_GOLD(
        "blood_gold", "招财宝剑", 0xFFF59E0B, "🪙", false, "sword", "belt",
        "攻击+28% · 掉落+12%", "大剑+腰带：每次命中额外+3金币",
        atkPct = 0.28f, goldBonus = 0.12f
    ),
    STATIKK_SHIV(
        "statikk_shiv", "闪电飞刃", 0xFF00B4D8, "⚡", false, "bow", "tear",
        "攻速+28% · 破甲+14%", "弯弓+水滴：暴击触发连环闪电",
        atkSpd = 0.28f, pierce = 0.14f
    ),
    MORELLO(
        "morello", "灼烧宝书", 0xFFEF4444, "📕", false, "rod", "belt",
        "攻击+24% · 射程+10%", "魔棒+腰带：命中附加真伤灼烧(叠3层)",
        atkPct = 0.24f, rangePct = 0.10f
    ),
    BLUE_BUFF(
        "blue_buff", "疾速水滴", 0xFF2563EB, "🔷", false, "tear", "tear",
        "攻速+42% · 暴击+14% · 破甲+10%", "水滴+水滴：超高攻速引擎",
        atkSpd = 0.42f, critRate = 0.14f, pierce = 0.10f
    ),
    RABADON(
        "rabadon", "超级法帽", 0xFF7C3AED, "🎩", false, "rod", "rod",
        "伤害+52% · 光环+12%", "魔棒+魔棒：简单粗暴大幅加伤害",
        atkPct = 0.52f, auraAmp = 0.12f
    ),
    HURRICANE(
        "hurricane", "双发旋风弓", 0xFF14B8A6, "🌀", false, "bow", "armor",
        "攻速+24% · 暴击+12%", "弯弓+铁甲：35%概率额外再射一发",
        atkSpd = 0.24f, critRate = 0.12f
    ),
    SUNFIRE_AURA(
        "sunfire_aura", "增益光环盾", 0xFFF97316, "☀️", false, "armor", "belt",
        "射程+14% · 光环+26% · 攻击+12%", "铁甲+腰带：大幅强化周围炮塔",
        rangePct = 0.14f, auraAmp = 0.26f, atkPct = 0.12f
    ),
    FROZEN_HEART(
        "frozen_heart", "寒冰铁甲", 0xFF0EA5E9, "❄️", false, "armor", "tear",
        "破甲+22% · 攻速+14%", "铁甲+水滴：22%概率冰冻敌人1秒",
        pierce = 0.22f, atkSpd = 0.14f
    ),
    SPATULA_CROWN(
        "spatula_crown", "金铲铲皇冠", 0xFFFFB703, "👑", false, "spatula", "spatula",
        "全属性+24% · 射程+12%", "金铲铲+任意散件：超强全能皇冠!",
        atkPct = 0.26f, atkSpd = 0.24f, critRate = 0.18f, pierce = 0.18f, rangePct = 0.12f, goldBonus = 0.15f
    ),
    THIEVES_GLOVES(
        "thieves_gloves", "万能手套", 0xFFDB2777, "🧤", false, "glove", "glove",
        "攻+22% · 速+24% · 暴+28% · 破+16%", "拳套+拳套：综合全面强力装",
        atkPct = 0.22f, atkSpd = 0.24f, critRate = 0.28f, pierce = 0.16f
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
    val rarity: MitamaRarity, // COMMON/FINE = 散件, RARE/EPIC = 成装, MYTHIC = 光明至臻成装(×1.50)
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
        val parts = mutableListOf<String>()
        val m = tierMultiplier
        if (set.atkPct > 0f) parts.add("攻+${(set.atkPct * m * 100).toInt()}%")
        if (set.atkSpd > 0f) parts.add("速+${(set.atkSpd * m * 100).toInt()}%")
        if (set.critRate > 0f) parts.add("暴+${(set.critRate * m * 100).toInt()}%")
        if (set.critDmg > 0f) parts.add("暴伤+${(set.critDmg * m * 100).toInt()}%")
        if (set.pierce > 0f) parts.add("破+${(set.pierce * m * 100).toInt()}%")
        if (set.rangePct > 0f) parts.add("程+${(set.rangePct * m * 100).toInt()}%")
        if (set.auraAmp > 0f) parts.add("环+${(set.auraAmp * m * 100).toInt()}%")
        if (set.goldBonus > 0f) parts.add("金+${(set.goldBonus * m * 100).toInt()}%")
        return parts.joinToString(" · ").ifEmpty { set.twoPieceDesc }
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
    val radiantCount: Int = 0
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
    BOSS("巨型首领", 26.0, 4.0, 0.66f, 9.0f, 0.52f, 0xFF6A4C93, 0xFFFF595E, 5, 2.40)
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
    val isTreasure: Boolean = false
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
    var warDrumTimer: Float = 4.5f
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
    val goldPerHit: Int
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
