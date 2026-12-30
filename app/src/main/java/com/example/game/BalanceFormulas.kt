package com.example.game

import kotlin.math.floor
import kotlin.math.ln
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sqrt

/**
 * Difficulty-aware scaling & anti-inflation economy math:
 * - Wave 1 starts punchy enough that monsters do not evaporate instantly.
 * - Armor, Magic Resist, HP, and Speed scale across waves and DifficultyMode.
 * - Low-cost towers stay responsive while high-tier artillery requires real commitment.
 */
object BalanceFormulas {

    fun twentyWaveDoubleMultiplier(wave: Int): Double {
        val w = (wave - 1).coerceAtLeast(0)
        return when {
            w <= 20 -> 2.0.pow(w / 15.0)
            w <= 50 -> 2.0.pow(20 / 15.0) * 2.0.pow((w - 20) / 10.5)
            else -> 2.0.pow(20 / 15.0) * 2.0.pow(30 / 10.5) * 2.0.pow((w - 50) / 7.5)
        }
    }

    fun monsterBaseHp(wave: Int, difficulty: DifficultyMode = DifficultyMode.STANDARD): Double {
        val w = (wave - 1).coerceAtLeast(0)
        val tierDouble = twentyWaveDoubleMultiplier(wave)
        val earlyRamp = 1.0 + w * 0.50 + w * w * 0.012
        return 390.0 * earlyRamp * tierDouble * difficulty.hpMult
    }

    fun monsterBaseArmor(wave: Int, difficulty: DifficultyMode = DifficultyMode.STANDARD): Double {
        val w = (wave - 1).coerceAtLeast(0).toDouble()
        val highScale = if (w > 30) (w - 30) * 6.5 else 0.0
        return (38.0 + w * 5.8 + sqrt(w) * 16.0 + highScale) * difficulty.armorMult
    }

    fun monsterBaseMagicResist(wave: Int, difficulty: DifficultyMode = DifficultyMode.STANDARD): Double {
        val w = (wave - 1).coerceAtLeast(0).toDouble()
        val highScale = if (w > 30) (w - 30) * 4.5 else 0.0
        return (28.0 + w * 4.2 + sqrt(w) * 12.0 + highScale) * difficulty.armorMult
    }

    /** Prevents high-level control builds from multiplying slow/freeze duration without bound. */
    fun controlDurationScale(evolutionStacks: Int, tailoredControl: Float, genericControl: Float): Float {
        val raw = 1f + evolutionStacks.coerceAtLeast(0) * 0.38f +
            tailoredControl.coerceAtLeast(0f) + genericControl.coerceAtLeast(0f)
        return raw.coerceIn(1f, 1.55f)
    }

    /** True-damage burst ratio awarded when a kill streak reaches a major combo milestone. */
    fun comboFinisherDamageRatio(comboCount: Int): Double = when {
        comboCount >= 100 -> 0.18
        comboCount >= 50 -> 0.12
        comboCount >= 25 -> 0.08
        comboCount >= 10 -> 0.04
        else -> 0.0
    }

    fun monsterCountForWave(wave: Int): Int {
        val isBoss = wave % 10 == 0
        if (isBoss) return (16 + (wave / 4)).coerceAtMost(38)
        return (18 + (wave * 3) / 2).coerceAtMost(78)
    }

    fun monsterSpeed(
        wave: Int,
        kind: MonsterKind,
        difficulty: DifficultyMode = DifficultyMode.STANDARD
    ): Float {
        val waveSpeedBonus = (1f + (wave - 1) * 0.008f).coerceAtMost(1.75f)
        return 1.16f * kind.speedMult * waveSpeedBonus * difficulty.speedMult
    }

    fun goldPerKill(wave: Int, kind: MonsterKind, goldBonusPct: Float): Int {
        val base = 1.85 + ln(1.0 + wave * 0.7) * 1.10 + (wave * 0.08).coerceAtMost(9.5)
        val raw = base * kind.goldMult * (1f + goldBonusPct)
        return raw.roundToInt().coerceAtLeast(1)
    }

    fun waveClearGold(wave: Int): Int {
        val bonus = 12.0 + ln(1.0 + wave) * 6.8 + (wave * 0.50).coerceAtMost(60.0)
        val bossBonus = if (wave % 10 == 0) 36.0 else 0.0
        return (bonus + bossBonus).roundToInt()
    }

    fun upgradeCost(type: TowerType, currentLevel: Int): Int {
        val isCheap = type.cost <= 80
        val base = type.cost * (if (isCheap) 0.48 else 0.62)
        val exp = if (isCheap) 1.25 else 1.38
        val raw = base * currentLevel.toDouble().pow(exp)
        return raw.roundToInt().coerceAtLeast(if (isCheap) 14 else 24)
    }

    fun towerDamageAtLevel(baseDamage: Double, level: Int): Double {
        if (level <= 1) return baseDamage
        val lv = level - 1
        val milestone = floor(lv / 10.0)
        return baseDamage * (1.0 + lv * 0.27) * (1.0 + milestone * 0.22)
    }

    fun towerRateAtLevel(baseRate: Float, level: Int): Float {
        if (baseRate <= 0f) return 0f
        return (baseRate * (1f + (level - 1) * 0.035f)).coerceAtMost(baseRate * 2.6f)
    }

    fun auraStatAtLevel(baseAura: Float, level: Int): Float {
        if (baseAura <= 0f) return 0f
        return baseAura * (1f + (level - 1) * 0.055f)
    }

    fun applyArmor(
        rawDamage: Double,
        armor: Double,
        armorShred: Float,
        pierce: Float,
        isTrueDamage: Boolean
    ): Double {
        if (isTrueDamage) return rawDamage
        val effArmor = (armor * (1.0 - armorShred.coerceIn(0f, 0.70f)) * (1.0 - pierce.coerceIn(0f, 0.75f)))
            .coerceAtLeast(0.0)
        val mitigation = 100.0 / (100.0 + effArmor)
        return (rawDamage * mitigation).coerceAtLeast(1.0)
    }

    fun applyMagicResist(
        rawDamage: Double,
        magicResist: Double,
        pierce: Float = 0f,
        magicShred: Float = 0f
    ): Double {
        val effMr = (magicResist * (1.0 - magicShred.coerceIn(0f, 0.70f)) * (1.0 - pierce.coerceIn(0f, 0.70f)))
            .coerceAtLeast(0.0)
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
