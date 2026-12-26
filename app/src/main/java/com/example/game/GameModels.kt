package com.example.game

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.RarityCommon
import com.example.ui.theme.RarityEpic
import com.example.ui.theme.RarityFine
import com.example.ui.theme.RarityMythic
import com.example.ui.theme.RarityRare

enum class TowerCategory(val label: String) {
    ATTACK("输出"),
    CONTROL("控制"),
    AURA("光环"),
    ECONOMY("奇策")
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
    val isPulse: Boolean = false
) {
    KUNAI(
        1, "飞镖塔", "飞镖", TowerCategory.ATTACK, 35,
        18.0, 2.1f, 3.3f, 0xFF3F5164, 0xFFFFD84D,
        "疾射单体飞镖，造价低廉"
    ),
    TALISMAN(
        2, "追踪星", "飞星", TowerCategory.ATTACK, 50,
        16.0, 2.6f, 3.6f, 0xFFFF5C8A, 0xFFFFE5EE,
        "自动追踪飞星连发，必中稳定", isHoming = true
    ),
    FLAME_CANNON(
        3, "炎火炮", "炎炮", TowerCategory.ATTACK, 75,
        34.0, 0.95f, 3.1f, 0xFFD9532F, 0xFFFFCA3A,
        "范围爆裂并施加灼烧", splashRadiusTiles = 1.45f, burnDpsRatio = 0.28f
    ),
    FROST_ORB(
        4, "寒霜塔", "寒霜", TowerCategory.CONTROL, 65,
        17.0, 1.25f, 3.4f, 0xFF3B8EA5, 0xFFBCE7F0,
        "范围减速40%，延长输出窗口", splashRadiusTiles = 1.6f, slowPercent = 0.40f, slowDuration = 2.6f
    ),
    POISON_LANTERN(
        5, "毒雾灯", "毒灯", TowerCategory.CONTROL, 70,
        13.0, 1.4f, 3.2f, 0xFF558B2F, 0xFFC5E1A5,
        "范围剧毒持续侵蚀，可叠加", splashRadiusTiles = 1.35f, poisonDpsRatio = 0.42f
    ),
    ARMOR_BREAKER(
        6, "破甲弩", "破甲", TowerCategory.CONTROL, 80,
        30.0, 1.2f, 3.8f, 0xFF6D4C41, 0xFFFFB74D,
        "击碎目标护甲并附带穿透", armorShredRatio = 0.30f, basePierce = 0.25f
    ),
    GALE_FAN(
        7, "旋风轮", "旋风", TowerCategory.ATTACK, 85,
        26.0, 1.15f, 2.8f, 0xFF2D7A5E, 0xFFA8E6CF,
        "自身周围风刃齐发，清群强力", isPulse = true, splashRadiusTiles = 2.8f
    ),
    LIGHTNING_PILLAR(
        8, "雷鸣柱", "雷柱", TowerCategory.ATTACK, 95,
        32.0, 1.15f, 3.7f, 0xFF5B4B9E, 0xFFFFE066,
        "链式闪电弹射4名敌人", chainCount = 4
    ),
    FOXFIRE(
        9, "灵火塔", "灵火", TowerCategory.ATTACK, 100,
        24.0, 1.3f, 3.9f, 0xFF2A9D8F, 0xFF9BF6FF,
        "同时发射3道追踪火球", multiTargets = 3, isHoming = true
    ),
    SNIPER_SHRINE(
        10, "狙击炮", "狙击", TowerCategory.ATTACK, 115,
        92.0, 0.55f, 6.2f, 0xFF264653, 0xFFF4A261,
        "超远射程重击，高破甲暴击", basePierce = 0.35f
    ),
    BLIZZARD(
        11, "冰晶塔", "冰晶", TowerCategory.CONTROL, 120,
        28.0, 1.0f, 3.6f, 0xFF457B9D, 0xFFEAF6FF,
        "范围冰封控场，22%几率冻结", splashRadiusTiles = 1.7f, slowPercent = 0.50f, slowDuration = 2.8f, freezeChance = 0.22f
    ),
    QUAKE_DRUM(
        12, "震地鼓", "震鼓", TowerCategory.CONTROL, 110,
        36.0, 0.7f, 2.6f, 0xFF8D5524, 0xFFFFD166,
        "周期震击周围并几率眩晕", isPulse = true, splashRadiusTiles = 2.6f, stunChance = 0.28f, stunDuration = 1.1f
    ),
    SOLAR_BEAM(
        13, "激光塔", "激光", TowerCategory.ATTACK, 130,
        44.0, 2.0f, 4.2f, 0xFFD99B26, 0xFFFFF3B0,
        "持续锁定照射，伤害渐增", isLaser = true, basePierce = 0.20f
    ),
    METEOR_MORTAR(
        14, "陨石臼", "陨石", TowerCategory.ATTACK, 145,
        115.0, 0.45f, 5.4f, 0xFF7B2D26, 0xFFFF8C42,
        "超远重磅爆裂范围打击", splashRadiusTiles = 2.0f, burnDpsRatio = 0.20f
    ),
    LUCKY_CAT(
        15, "金猪罐", "金猪", TowerCategory.ECONOMY, 125,
        15.0, 0.9f, 3.4f, 0xFFE09F3E, 0xFFFFF3D6,
        "命中额外掉落金币，每波产息", goldPerHit = 1
    ),
    WAR_DRUM_AURA(
        16, "战鼓台", "攻光环", TowerCategory.AURA, 110,
        0.0, 0f, 3.1f, 0xFFFF6B35, 0xFFFFD166,
        "可叠加：范围内友塔攻击+18%", auraAtkBonus = 0.18f
    ),
    HASTE_BANNER_AURA(
        17, "风车塔", "速光环", TowerCategory.AURA, 115,
        0.0, 0f, 3.1f, 0xFF1E847F, 0xFFB7F0E4,
        "可叠加：范围内友塔攻速+15%", auraSpdBonus = 0.15f
    ),
    CRIT_MIRROR_AURA(
        18, "棱镜塔", "暴光环", TowerCategory.AURA, 135,
        0.0, 0f, 3.0f, 0xFF7F4F9E, 0xFFE9D8FD,
        "可叠加：暴击+10% 暴伤+25% 破甲+12%",
        auraCritRateBonus = 0.10f, auraCritDmgBonus = 0.25f, auraPierceBonus = 0.12f
    ),
    RANGE_LANTERN_AURA(
        19, "全能碑", "全光环", TowerCategory.AURA, 160,
        0.0, 0f, 3.4f, 0xFFF5B727, 0xFFFFF0A5,
        "可叠加：射程+12% 攻击+10% 攻速+8%",
        auraAtkBonus = 0.10f, auraSpdBonus = 0.08f, auraRangeBonus = 0.12f
    ),
    SUSANOO(
        20, "穹顶雷", "穹雷", TowerCategory.ATTACK, 240,
        145.0, 1.05f, 4.4f, 0xFF2B2D42, 0xFF64DFDF,
        "高压真伤雷暴，无视高额护甲", chainCount = 3, isTrueDamage = true, basePierce = 0.60f
    )
}

enum class MitamaRarity(
    val label: String,
    val stars: Int,
    val color: Color,
    val subStatCount: Int,
    val mainMultiplier: Float,
    val subMultiplier: Float,
    val salvageValue: Int
) {
    COMMON("良", 2, RarityCommon, 1, 0.75f, 0.7f, 6),
    FINE("优", 3, RarityFine, 2, 0.95f, 0.9f, 12),
    RARE("珍", 4, RarityRare, 3, 1.2f, 1.15f, 24),
    EPIC("绝", 5, RarityEpic, 4, 1.5f, 1.4f, 45),
    MYTHIC("极", 6, RarityMythic, 4, 1.9f, 1.75f, 90)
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
    val twoPieceDesc: String,
    val fourPieceDesc: String
) {
    SED_GIRL("seductress", "尖刺", 0xFFFF3E6C, "暴击+12%", "暴击时追加目标当前生命4%真实伤害"),
    SHADOW("shadow", "破军", 0xFFFF8C24, "暴击+12%", "对生命高于70%敌人伤害+32%"),
    WATCHER("watcher", "追猎", 0xFF7B2CBF, "攻击+15%", "对生命低于35%敌人伤害+42%"),
    FORTUNE_CAT("fortune", "聚财", 0xFFF5B727, "攻速+10%", "每波结束额外获得8%金币利息"),
    CLAWS("claws", "裂甲", 0xFF3A86FF, "破甲+15%", "攻击额外无视目标28%护甲"),
    KYOUKOTSU("kyoukotsu", "积金", 0xFFE63946, "攻击+15%", "每持有100金币伤害+8%(最高+48%)"),
    SNOW_SPIRIT("snow", "霜语", 0xFF4EA8DE, "命中+15%", "攻击有14%几率冰冻敌人1.0秒"),
    SCARLET("scarlet", "连射", 0xFF26A65B, "攻击+15%", "攻击有20%几率立刻追加一次打击"),
    NURI("nuri", "共鸣", 0xFFC58C00, "光环+15%", "光环塔辐射增益额外提升35%"),
    TOMB_GUARD("tomb", "逆境", 0xFF5A189A, "暴伤+22%", "每损失1点萝卜生命暴伤+4%")
}

data class MitamaSubStat(
    val type: MitamaStatType,
    val value: Float
)

data class MitamaSoul(
    val id: String,
    val set: MitamaSet,
    val slot: Int, // 1..6 (壹~陆号位)
    val rarity: MitamaRarity,
    val level: Int, // 0..15
    val mainType: MitamaStatType,
    val mainBaseValue: Float,
    val substats: List<MitamaSubStat>,
    val equippedTowerId: String? = null,
    val locked: Boolean = false
) {
    val mainValue: Float
        get() = mainBaseValue * (1f + level * 0.14f)

    fun enhanceCost(): Int {
        return 12 + level * 7 + (rarity.stars * 3)
    }

    fun slotRoman(): String = when (slot) {
        1 -> "壹"
        2 -> "贰"
        3 -> "叁"
        4 -> "肆"
        5 -> "伍"
        6 -> "陆"
        else -> "$slot"
    }

    fun formatStat(type: MitamaStatType, value: Float): String {
        return if (type.isPercent) {
            "${type.label} +${String.format("%.1f", value * 100f)}%"
        } else {
            "${type.label} +${value.toInt()}"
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
    val activeFourSet: MitamaSet? = null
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
    val stackedAuraSources: Int,
    val effectHit: Float,
    val goldBonus: Float,
    val activeTwoSets: List<MitamaSet>,
    val activeFourSet: MitamaSet?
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
    val coreDamage: Int
) {
    NORMAL("粉泥怪", 1.0, 1.0, 1.0f, 1.0f, 0.30f, 0xFFFF7AA2, 0xFFFFE5EE, 1),
    FAST("闪电兔", 0.72, 0.6, 1.48f, 1.05f, 0.27f, 0xFF26A65B, 0xFFA8E6CF, 1),
    ARMORED("铁甲龟", 1.75, 2.2, 0.76f, 1.35f, 0.35f, 0xFF4A5759, 0xFFFFB703, 1),
    SHIELDED("泡泡怪", 1.35, 1.6, 0.96f, 1.25f, 0.32f, 0xFF2A6F97, 0xFF90E0EF, 1),
    SWARM("小飞鼠", 0.55, 0.5, 1.28f, 0.8f, 0.23f, 0xFFFF6B6B, 0xFFFAD2E1, 1),
    ELITE("尖角王", 3.6, 1.9, 0.85f, 2.8f, 0.41f, 0xFFD62828, 0xFFFFBA08, 2),
    BOSS("巨型首领", 12.5, 2.6, 0.62f, 8.0f, 0.52f, 0xFF6A4C93, 0xFFFF595E, 5)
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
    var armorShred: Float = 0f,
    var slowAmount: Float = 0f,
    var slowTimer: Float = 0f,
    var freezeTimer: Float = 0f,
    var stunTimer: Float = 0f,
    var burnDps: Double = 0.0,
    var burnTimer: Float = 0f,
    var poisonDps: Double = 0.0,
    var poisonTimer: Float = 0f,
    val speedTilesPerSec: Float,
    val goldReward: Int,
    var hitFlash: Float = 0f,
    val affixes: List<MonsterAffix> = emptyList(),
    var shield: Double = 0.0,
    val maxShield: Double = 0.0,
    val bossType: BossType? = null,
    var skillCooldown: Float = 0f,
    val skillMaxCooldown: Float = 0f,
    var spawnAge: Float = 0f,
    var frenzyTimer: Float = 0f,
    var damageReductionTimer: Float = 0f,
    var warlordBoosted: Boolean = false,
    val isSummoned: Boolean = false
)

enum class ObstacleKind(val label: String, val baseHp: Double, val goldBonus: Int, val colorHex: Long) {
    MOSS_ROCK("小石块", 95.0, 22, 0xFF7D8570),
    BAMBOO_CLUMP("小树丛", 130.0, 28, 0xFF3D9957),
    STONE_LANTERN("彩灯柱", 190.0, 42, 0xFFC0A078),
    GOLDEN_CHEST("黄金宝箱", 260.0, 68, 0xFFF5B727),
    SHRINE_SEAL("符灵水晶", 340.0, 55, 0xFF9B5DE5)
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
    var slowAuraFactor: Float = 0f
)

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

data class GameMapDef(
    val id: String,
    val name: String,
    val subtitle: String,
    val cols: Int,
    val rows: Int,
    val path: List<Pair<Int, Int>>,
    val waterTiles: Set<Pair<Int, Int>>,
    val decorTrees: Set<Pair<Int, Int>>,
    val obstacles: List<Triple<Int, Int, ObstacleKind>>
)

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
    val waveGoldEarned: Int = 0,
    val totalGoldEarned: Int = 0,
    val activeBoss: Monster? = null,
    val bossSkillBanner: String? = null,
    val bossSkillBannerTimer: Float = 0f,
    val unlockedAffixCount: Int = 0,
    val nextBossWave: Int = 10,
    val nextBossType: BossType = BossType.OROCHI,
    val frameVersion: Long = 0L
)
