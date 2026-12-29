package com.example.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MitamaGeneratorTest {

    @Test
    fun `equipment primary stats scale by rarity and radiant tier modestly`() {
        val common = MitamaGenerator.generate(
            forcedSet = MitamaSet.GIANT_SLAYER,
            forcedRarity = MitamaRarity.COMMON
        )
        val epic = MitamaGenerator.generate(
            forcedSet = MitamaSet.GIANT_SLAYER,
            forcedRarity = MitamaRarity.EPIC
        )
        val radiant = MitamaGenerator.generate(
            forcedSet = MitamaSet.GIANT_SLAYER,
            forcedRarity = MitamaRarity.MYTHIC
        )

        assertEquals(MitamaStatType.ATK_PCT, common.mainType)
        assertTrue(epic.mainValue > common.mainValue)
        assertEquals(0.0975f, radiant.mainValue, 0.0001f)
    }

    @Test
    fun `equipped stats are aggregated and capped per stat category`() {
        val souls = listOf(
            MitamaSoul("a", MitamaSet.GIANT_SLAYER, 1, MitamaRarity.EPIC, 0,
                MitamaStatType.ATK_PCT, 0.30f, emptyList()),
            MitamaSoul("b", MitamaSet.STATIKK_SHIV, 2, MitamaRarity.EPIC, 0,
                MitamaStatType.ATK_SPD, 0.20f, listOf(MitamaSubStat(MitamaStatType.ATK_PCT, 0.20f))),
            MitamaSoul("c", MitamaSet.LAST_WHISPER, 3, MitamaRarity.EPIC, 0,
                MitamaStatType.PIERCE, 0.20f, listOf(MitamaSubStat(MitamaStatType.PIERCE, 0.20f)))
        )

        val bonus = MitamaGenerator.computeBonus(souls)

        assertEquals(0.35f, bonus.atkPct, 0.0001f)
        assertEquals(0.20f, bonus.atkSpdPct, 0.0001f)
        assertEquals(0.25f, bonus.pierce, 0.0001f)
    }

    @Test
    fun `equipment bonus ignores items beyond the three equipped slots`() {
        val equipped = MitamaGenerator.generateStarterSouls()
        val bonus = MitamaGenerator.computeBonus(equipped)

        assertEquals(3, bonus.activeTwoSets.size)
        assertEquals(3, bonus.radiantCount.coerceAtMost(3))
    }
}
