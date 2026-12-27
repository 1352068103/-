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
    // ─── 辅助 (Support + Aura + Economy: ALL attack AND radiate stackable buffs!) ───
    KUNAI(
        1, "瓶子炮", "瓶", TowerCategory.SUPPORT, 40,
        18.0, 2.2f, 2.8f, 0xFF3A7D5C, 0xFFFFD84D,
        "快速点射 + 辐射光环：周围炮塔攻速+15%",
        auraSpdBonus = 0.15f
    ),
    TALISMAN(
        2, "星星塔", "星", TowerCategory.SUPPORT, 65,
        22.0, 2.5f, 3.1f, 0xFFFF5C8A, 0xFFFFE5EE,
        "追踪必中 + 辐射光环：周围暴击+12% 暴伤+25% 破甲+10%",
        auraCritRateBonus = 0.12f, auraCritDmgBonus = 0.25f, auraPierceBonus = 0.10f, isHoming = true
    ),
    GALE_FAN(
        7, "太阳花", "日", TowerCategory.SUPPORT, 85,
        28.0, 1.2f, 2.4f, 0xFFE67E22, 0xFFFFF3A8,
        "全周清群拆矿 + 全能光环：周围射程+15% 攻击+10% 攻速+8%",
        splashRadiusTiles = 2.4f, auraAtkBonus = 0.10f, auraSpdBonus = 0.08f, auraRangeBonus = 0.15f, isPulse = true
    ),
    LUCKY_CAT(
        15, "金元宝", "金", TowerCategory.SUPPORT, 110,
        24.0, 1.1f, 2.8f, 0xFFE09F3E, 0xFFFFF3D6,
        "命中掉+2金且产利息 + 攻击光环：周围攻击+20%",
        goldPerHit = 2, auraAtkBonus = 0.20f
    ),

    // ─── 控制 (Control: slow, poison, armor-shred + stun, freeze) ───
    FROST_ORB(
        4, "便便塔", "慢", TowerCategory.CONTROL, 55,
        20.0, 1.3f, 2.7f, 0xFF8B5E3C, 0xFFFFDFB0,
        "范围减速42%，性价比最高的开局控场",
        splashRadiusTiles = 1.4f, slowPercent = 0.42f, slowDuration = 2.6f
    ),
    POISON_LANTERN(
        5, "毒针塔", "毒", TowerCategory.CONTROL, 75,
        16.0, 1.4f, 2.7f, 0xFF558B2F, 0xFFC5E1A5,
        "范围剧毒持续掉血 + 15%破甲，专克肉盾",
        splashRadiusTiles = 1.25f, poisonDpsRatio = 0.45f, basePierce = 0.15f
    ),
    ARMOR_BREAKER(
        6, "鱼刺塔", "刺", TowerCategory.CONTROL, 85,
        34.0, 1.2f, 3.1f, 0xFF456D85, 0xFFFFD166,
        "32%碎甲 + 25%穿透 + 24%几率眩晕敌人",
        armorShredRatio = 0.32f, basePierce = 0.25f, stunChance = 0.24f, stunDuration = 1.0f
    ),
    BLIZZARD(
        11, "冰冻星", "冰", TowerCategory.CONTROL, 110,
        30.0, 1.05f, 3.0f, 0xFF2B8CBE, 0xFFEAF6FF,
        "大范围减速50% + 25%几率原地冰冻",
        splashRadiusTiles = 1.5f, slowPercent = 0.50f, slowDuration = 2.8f, freezeChance = 0.25f
    ),

    // ─── 攻击 (Pure high-impact DPS) ───
    FLAME_CANNON(
        3, "汽油瓶", "火", TowerCategory.ATTACK, 75,
        36.0, 1.0f, 2.6f, 0xFFD9532F, 0xFFFFCA3A,
        "范围爆炸并持续灼烧敌人",
        splashRadiusTiles = 1.3f, burnDpsRatio = 0.30f
    ),
    LIGHTNING_PILLAR(
        8, "闪电球", "电", TowerCategory.ATTACK, 95,
        34.0, 1.2f, 3.1f, 0xFF5B4B9E, 0xFFFFE066,
        "连锁闪电弹射4名怪兽",
        chainCount = 4
    ),
    FOXFIRE(
        9, "多重箭", "箭", TowerCategory.ATTACK, 100,
        26.0, 1.35f, 3.2f, 0xFF2A9D8F, 0xFF9BF6FF,
        "同时发射3发必中追踪箭矢",
        multiTargets = 3, isHoming = true
    ),
    SOLAR_BEAM(
        13, "手电筒", "光", TowerCategory.ATTACK, 125,
        46.0, 2.0f, 3.4f, 0xFFD99B26, 0xFFFFF3B0,
        "持续激光锁定升温，单挑首领神器",
        isLaser = true, basePierce = 0.22f
    ),
    METEOR_MORTAR(
        14, "火箭炮", "炮", TowerCategory.ATTACK, 140,
        118.0, 0.50f, 4.8f, 0xFFB83227, 0xFFFFCA3A,
        "超远重炮轰炸 + 35%破甲 + 灼烧",
        splashRadiusTiles = 1.65f, burnDpsRatio = 0.22f, basePierce = 0.35f
    ),
    SUSANOO(
        20, "超级炮", "超", TowerCategory.ATTACK, 220,
        150.0, 1.1f, 3.6f, 0xFF2B2D42, 0xFF64DFDF,
        "真伤连锁雷暴，无视65%高额护甲",
        chainCount = 3, isTrueDamage = true, basePierce = 0.65f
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
    SED_GIRL("seductress", "暴击真伤", 0xFFFF3E6C, "暴击+12%", "暴击时追加目标当前生命4%真实伤害"),
    SHADOW("shadow", "满血重击", 0xFFFF8C24, "暴击+12%", "对生命高于70%敌人伤害+32%"),
    WATCHER("watcher", "残血斩杀", 0xFF7B2CBF, "攻击+15%", "对生命低于35%敌人伤害+42%"),
    FORTUNE_CAT("fortune", "波次生息", 0xFFF5B727, "攻速+10%", "每波结束额外获得8%金币利息"),
    CLAWS("claws", "无视护甲", 0xFF3A86FF, "破甲+15%", "攻击额外无视目标28%护甲"),
    KYOUKOTSU("kyoukotsu", "富贵增伤", 0xFFE63946, "攻击+15%", "每持有100金币伤害+8%(最高+48%)"),
    SNOW_SPIRIT("snow", "几率冰冻", 0xFF4EA8DE, "命中+15%", "攻击有14%几率冰冻敌人1.0秒"),
    SCARLET("scarlet", "概率连射", 0xFF26A65B, "攻击+15%", "攻击有20%几率立刻追加一次打击"),
    NURI("nuri", "光环增强", 0xFFC58C00, "光环+15%", "光环塔辐射增益额外提升35%"),
    TOMB_GUARD("tomb", "低血暴伤", 0xFF5A189A, "暴伤+22%", "每损失1点萝卜生命暴伤+4%")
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

    fun slotRoman(): String = slot.toString()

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
    NORMAL("粉泥怪", 1.15, 1.15, 1.0f, 1.0f, 0.30f, 0xFFFF7AA2, 0xFFFFE5EE, 1),
    FAST("闪电兔", 0.95, 0.80, 1.52f, 1.05f, 0.27f, 0xFF26A65B, 0xFFA8E6CF, 1),
    ARMORED("铁甲龟", 2.75, 3.6, 0.78f, 1.40f, 0.35f, 0xFF4A5759, 0xFFFFB703, 1),
    SHIELDED("泡泡怪", 2.15, 2.3, 0.98f, 1.30f, 0.32f, 0xFF2A6F97, 0xFF90E0EF, 1),
    SWARM("小飞鼠", 0.78, 0.70, 1.34f, 0.85f, 0.23f, 0xFFFF6B6B, 0xFFFAD2E1, 1),
    ELITE("尖角王", 6.4, 3.0, 0.88f, 3.0f, 0.41f, 0xFFD62828, 0xFFFFBA08, 2),
    BOSS("巨型首领", 34.0, 4.2, 0.66f, 9.0f, 0.52f, 0xFF6A4C93, 0xFFFF595E, 5)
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
    var maxShield: Double = 0.0,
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
    var tileAttackCooldown: Float = 0f
)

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
    var overdriveTimer: Float = 0f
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
    val frameVersion: Long = 0L
)
