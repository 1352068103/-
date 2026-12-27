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
     * Progressive infinite scaling multiplier (doubles every 16 waves):
     * Wave 1  -> 1.00x
     * Wave 17 -> 2.00x
     * Wave 33 -> 4.00x
     * Wave 49 -> 8.00x ...
     */
    fun twentyWaveDoubleMultiplier(wave: Int): Double {
        val w = (wave - 1).coerceAtLeast(0)
        return 2.0.pow(w / 16.0)
    }

    fun monsterBaseHp(wave: Int): Double {
        val w = (wave - 1).coerceAtLeast(0)
        val tierDouble = twentyWaveDoubleMultiplier(wave)
        val earlyRamp = 1.0 + w * 0.42 + w * w * 0.008
        return (310.0 * earlyRamp * tierDouble)
    }

    fun monsterBaseArmor(wave: Int): Double {
        val w = (wave - 1).coerceAtLeast(0).toDouble()
        return 30.0 + w * 4.5 + kotlin.math.sqrt(w) * 14.0
    }

    fun monsterBaseMagicResist(wave: Int): Double {
        val w = (wave - 1).coerceAtLeast(0).toDouble()
        return 20.0 + w * 3.0 + kotlin.math.sqrt(w) * 9.0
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
        val base = 1.8 + ln(1.0 + wave * 0.7) * 1.10 + (wave * 0.08).coerceAtMost(9.5)
        val raw = base * kind.goldMult * (1f + goldBonusPct)
        return raw.roundToInt().coerceAtLeast(1)
    }

    /**
     * Modest wave-clear bonus (also anti-inflationary).
     */
    fun waveClearGold(wave: Int): Int {
        val bonus = 11.0 + ln(1.0 + wave) * 6.5 + (wave * 0.50).coerceAtMost(60.0)
        val bossBonus = if (wave % 10 == 0) 32.0 else 0.0
        return (bonus + bossBonus).roundToInt()
    }

    /**
     * Unlimited tower upgrade cost curve:
     * Low-cost starter towers upgrade much more cheaply so they spike early to Lv.5/Lv.10!
     */
    fun upgradeCost(type: TowerType, currentLevel: Int): Int {
        val isCheap = type.cost <= 75
        val base = type.cost * (if (isCheap) 0.50 else 0.64)
        val exp = if (isCheap) 1.26 else 1.40
        val raw = base * currentLevel.toDouble().pow(exp)
        return raw.roundToInt().coerceAtLeast(if (isCheap) 14 else 24)
    }

    /**
     * Unlimited tower damage multiplier:
     * Scales smoothly with extra milestone power every 10 levels.
     */
    fun towerDamageAtLevel(baseDamage: Double, level: Int): Double {
        if (level <= 1) return baseDamage
        val lv = level - 1
        val milestone = floor(lv / 10.0)
        return baseDamage * (1.0 + lv * 0.40) * 1.32.pow(milestone)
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
