package com.example.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Characterization tests for the pure balance/economy functions.
 *
 * These tests intentionally lock down current behavior before the battle engine is refactored.
 * If a balance change is desired later, update the expectation and document the gameplay reason.
 */
class BalanceFormulasTest {

    @Test
    fun `monster hp grows across waves and difficulty tiers`() {
        val checkpoints = listOf(1, 5, 10, 20, 40, 80, 120)
        val hp = checkpoints.map { BalanceFormulas.monsterBaseHp(it) }

        assertTrue(hp.zipWithNext().all { (a, b) -> b > a })
        assertTrue(
            BalanceFormulas.monsterBaseHp(20, DifficultyMode.CHALLENGE) >
                BalanceFormulas.monsterBaseHp(20, DifficultyMode.STANDARD)
        )
        assertTrue(
            BalanceFormulas.monsterBaseHp(20, DifficultyMode.INFERNO) >
                BalanceFormulas.monsterBaseHp(20, DifficultyMode.CHALLENGE)
        )
    }

    @Test
    fun `combo finisher damage unlocks at escalating kill streak milestones`() {
        assertEquals(0.0, BalanceFormulas.comboFinisherDamageRatio(9), 0.0001)
        assertEquals(0.04, BalanceFormulas.comboFinisherDamageRatio(10), 0.0001)
        assertEquals(0.08, BalanceFormulas.comboFinisherDamageRatio(25), 0.0001)
        assertEquals(0.12, BalanceFormulas.comboFinisherDamageRatio(50), 0.0001)
        assertEquals(0.18, BalanceFormulas.comboFinisherDamageRatio(100), 0.0001)
    }

    @Test
    fun `combo finisher ratio never decreases at higher streaks`() {
        val ratios = listOf(0, 9, 10, 24, 25, 49, 50, 99, 100, 150)
            .map(BalanceFormulas::comboFinisherDamageRatio)
        assertTrue(ratios.zipWithNext().all { (a, b) -> b >= a })
    }

    @Test
    fun `monster count follows boss and normal wave caps`() {
        assertEquals(19, BalanceFormulas.monsterCountForWave(1))
        assertEquals(18, BalanceFormulas.monsterCountForWave(10))
        assertEquals(38, BalanceFormulas.monsterCountForWave(200))
        assertEquals(78, BalanceFormulas.monsterCountForWave(199))
    }

    @Test
    fun `armor mitigation respects shred pierce and true damage`() {
        val raw = 100.0
        val armored = BalanceFormulas.applyArmor(raw, armor = 100.0, armorShred = 0f, pierce = 0f, isTrueDamage = false)
        val shredded = BalanceFormulas.applyArmor(raw, armor = 100.0, armorShred = 0.5f, pierce = 0f, isTrueDamage = false)
        val pierced = BalanceFormulas.applyArmor(raw, armor = 100.0, armorShred = 0f, pierce = 0.5f, isTrueDamage = false)
        val trueDamage = BalanceFormulas.applyArmor(raw, armor = 100.0, armorShred = 0f, pierce = 0f, isTrueDamage = true)

        assertEquals(50.0, armored, 0.0001)
        assertTrue(shredded > armored)
        assertTrue(pierced > armored)
        assertEquals(raw, trueDamage, 0.0001)
    }

    @Test
    fun `armor and magic resistance modifiers are clamped to supported bounds`() {
        val baselineArmor = BalanceFormulas.applyArmor(
            100.0, 100.0, armorShred = 0f, pierce = 0f, isTrueDamage = false
        )
        val excessiveArmorDebuffs = BalanceFormulas.applyArmor(
            100.0, 100.0, armorShred = 5f, pierce = 5f, isTrueDamage = false
        )
        val baselineMagic = BalanceFormulas.applyMagicResist(100.0, 100.0)
        val excessiveMagicDebuffs = BalanceFormulas.applyMagicResist(
            100.0, 100.0, pierce = 5f, magicShred = 5f
        )

        assertTrue(excessiveArmorDebuffs > baselineArmor)
        assertTrue(excessiveMagicDebuffs > baselineMagic)
        assertTrue(excessiveArmorDebuffs <= 100.0)
        assertTrue(excessiveMagicDebuffs <= 100.0)
    }

    @Test
    fun `tower damage and rate upgrades are monotonic and rate is capped`() {
        val damage = (1..40).map { BalanceFormulas.towerDamageAtLevel(100.0, it) }
        assertTrue(damage.zipWithNext().all { (a, b) -> b > a })

        val baseRate = 0.8f
        val rates = (1..100).map { BalanceFormulas.towerRateAtLevel(baseRate, it) }
        assertTrue(rates.zipWithNext().all { (a, b) -> b >= a })
        assertEquals(baseRate * 2.6f, rates.last(), 0.0001f)
    }


    @Test
    fun `gold income supports ten-level tower progression`() {
        val normalBase = BalanceFormulas.goldPerKill(10, MonsterKind.NORMAL, 0f)
        val eliteBase = BalanceFormulas.goldPerKill(10, MonsterKind.ELITE, 0f)
        val bossBase = BalanceFormulas.goldPerKill(10, MonsterKind.BOSS, 0f)
        assertTrue(normalBase > 0)
        assertTrue(eliteBase > normalBase)
        assertTrue(bossBase > eliteBase)

        assertTrue(BalanceFormulas.waveClearGold(10) > BalanceFormulas.waveClearGold(9))
        assertEquals(0, BalanceFormulas.evolutionMilestoneGold(9))
        assertEquals(75, BalanceFormulas.evolutionMilestoneGold(10))
        assertEquals(125, BalanceFormulas.evolutionMilestoneGold(20))
    }

    @Test
    fun `compact number formatting keeps magnitude suffixes`() {
        assertEquals("999", BalanceFormulas.formatCompact(999.0))
        assertEquals("10.0K", BalanceFormulas.formatCompact(10_000.0))
        assertEquals("1.00M", BalanceFormulas.formatCompact(1_000_000.0))
        assertEquals("1.00B", BalanceFormulas.formatCompact(1_000_000_000.0))
    }
}
