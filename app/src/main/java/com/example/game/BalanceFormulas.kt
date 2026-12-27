package com.example.game

import kotlin.math.floor
import kotlin.math.ln
import kotlin.math.pow
import kotlin.math.roundToInt

/**
 * Balanced non-inflationary economy & infinite scaling math:
 * - Monster HP & Armor scale continuously from wave 1 with NO cap,
 *   explicitly DOUBLING every 20 waves (2^((wave - 1) / 20)).
 * - Gold drops grow conservatively (sub-linear / logarithmic) to avoid inflation.
 * - Towers have unlimited upgrade levels with steady multiplicative growth and steeper costs.
 */
object BalanceFormulas {

    /**
     * Progressive infinite scaling multiplier (doubles every 11 waves):
     * Wave 1  -> 1.00x
     * Wave 12 -> 2.00x
     * Wave 23 -> 4.00x
     * Wave 34 -> 8.00x ...
     */
    fun twentyWaveDoubleMultiplier(wave: Int): Double {
        val w = (wave - 1).coerceAtLeast(0)
        return 2.0.pow(w / 11.0)
    }

    fun monsterBaseHp(wave: Int): Double {
        val w = (wave - 1).coerceAtLeast(0)
        val tierDouble = twentyWaveDoubleMultiplier(wave)
        val earlyRamp = 1.0 + w * 0.34 + w * w * 0.006
        return (185.0 * earlyRamp * tierDouble)
    }

    fun monsterBaseArmor(wave: Int): Double {
        val w = (wave - 1).coerceAtLeast(0)
        val tierDouble = twentyWaveDoubleMultiplier(wave)
        val earlyBase = 24.0 + w * 3.8
        return earlyBase * tierDouble
    }

    fun monsterBaseMagicResist(wave: Int): Double {
        val w = (wave - 1).coerceAtLeast(0)
        val tierDouble = twentyWaveDoubleMultiplier(wave)
        val earlyBase = 14.0 + w * 2.4
        return earlyBase * tierDouble
    }

    fun monsterCountForWave(wave: Int): Int {
        val isBoss = wave % 10 == 0
        if (isBoss) return 16 + (wave / 5).coerceAtMost(28)
        return (18 + (wave * 4) / 3).coerceAtMost(60)
    }

    fun monsterSpeed(wave: Int, kind: MonsterKind): Float {
        val waveSpeedBonus = (1f + (wave - 1) * 0.006f).coerceAtMost(1.55f)
        return 1.14f * kind.speedMult * waveSpeedBonus
    }

    /**
     * Anti-inflation gold per kill: grows logarithmically so wave 100 doesn't drop 10,000 coins per creep!
     */
    fun goldPerKill(wave: Int, kind: MonsterKind, goldBonusPct: Float): Int {
        val base = 2.6 + ln(1.0 + wave * 0.9) * 1.50
        val raw = base * kind.goldMult * (1f + goldBonusPct)
        return raw.roundToInt().coerceAtLeast(2)
    }

    /**
     * Modest wave-clear bonus (also anti-inflationary).
     */
    fun waveClearGold(wave: Int): Int {
        val bonus = 16.0 + ln(1.0 + wave) * 9.5 + (wave * 0.45).coerceAtMost(45.0)
        val bossBonus = if (wave % 10 == 0) 35.0 else 0.0
        return (bonus + bossBonus).roundToInt()
    }

    /**
     * Unlimited tower upgrade cost curve:
     * Keeps gold tight and meaningful even at high waves.
     */
    fun upgradeCost(type: TowerType, currentLevel: Int): Int {
        val base = type.cost * 0.62
        val raw = base * currentLevel.toDouble().pow(1.38)
        return raw.roundToInt().coerceAtLeast(20)
    }

    /**
     * Unlimited tower damage multiplier:
     * Scales smoothly with extra milestone power every 10 levels.
     */
    fun towerDamageAtLevel(baseDamage: Double, level: Int): Double {
        if (level <= 1) return baseDamage
        val lv = level - 1
        val milestone = floor(lv / 10.0)
        return baseDamage * (1.0 + lv * 0.36) * 1.28.pow(milestone)
    }

    /**
     * Attack speed scales mildly with level (capped to stay visually readable).
     */
    fun towerRateAtLevel(baseRate: Float, level: Int): Float {
        if (baseRate <= 0f) return 0f
        return (baseRate * (1f + (level - 1) * 0.045f)).coerceAtMost(baseRate * 3.8f)
    }

    /**
     * Aura bonuses scale softly with level so upgrading aura towers is rewarding forever!
     */
    fun auraStatAtLevel(baseAura: Float, level: Int): Float {
        if (baseAura <= 0f) return 0f
        return baseAura * (1f + (level - 1) * 0.09f)
    }

    /**
     * Damage mitigation formula from armor after shred & armor pierce.
     * Effective armor uses hyperbolic curve so damage is never completely 0,
     * yet high-wave armor strongly rewards 鱼刺塔 / 裂甲 / 暴击镜 / 超级炮!
     */
    fun applyArmor(
        rawDamage: Double,
        armor: Double,
        armorShred: Float,
        pierce: Float,
        isTrueDamage: Boolean
    ): Double {
        if (isTrueDamage) return rawDamage
        val effArmor = (armor * (1.0 - armorShred.coerceIn(0f, 0.75f)) * (1.0 - pierce.coerceIn(0f, 0.9f)))
            .coerceAtLeast(0.0)
        val mitigation = 100.0 / (100.0 + effArmor)
        return (rawDamage * mitigation).coerceAtLeast(1.0)
    }

    /**
     * Magic damage mitigation from monster magic resist after magic/armor pierce.
     */
    fun applyMagicResist(
        rawDamage: Double,
        magicResist: Double,
        pierce: Float = 0f
    ): Double {
        val effMr = (magicResist * (1.0 - pierce.coerceIn(0f, 0.85f))).coerceAtLeast(0.0)
        val mitigation = 100.0 / (100.0 + effMr)
        return (rawDamage * mitigation).coerceAtLeast(1.0)
    }

    fun formatCompact(value: Double): String {
        return when {
            value >= 1_000_000_000 -> String.format("%.2fB", value / 1_000_000_000)
            value >= 1_000_000 -> String.format("%.2fM", value / 1_000_000)
            value >= 10_000 -> String.format("%.1fK", value / 1_000)
            else -> value.roundToInt().toString()
        }
    }

    fun formatInt(value: Int): String = formatCompact(value.toDouble())
}
