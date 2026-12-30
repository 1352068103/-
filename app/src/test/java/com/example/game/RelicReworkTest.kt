package com.example.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RelicReworkTest {

    @Test
    fun `catalog contains exactly one entry for every one of the 100 relic ids`() {
        val ids = RelicCatalog.ALL.map { it.id }
        assertEquals(100, RelicCatalog.ALL.size)
        assertEquals(100, ids.distinct().size)
        assertEquals(RelicId.values().toSet(), ids.toSet())
    }

    @Test
    fun `new relic set is registered and each new relic has a visible combat profile`() {
        val newIds = setOf(
            RelicId.EMBER_BATTERY, RelicId.FROZEN_FRACTURE, RelicId.STATIC_HIVE,
            RelicId.PLAGUE_CROWN, RelicId.BOUNTY_COMPASS, RelicId.LAST_STAND,
            RelicId.GLASS_TEMPEST, RelicId.RICOCHET_GAMBIT, RelicId.OVERKILL_ENGINE,
            RelicId.GOLDEN_ARMORY, RelicId.WAVE_EATER, RelicId.ROOTED_FORTRESS,
            RelicId.STARFORGED_BARREL, RelicId.HUNTER_MOON, RelicId.MIRROR_VOLLEY,
            RelicId.VOID_TAX, RelicId.CINDER_HEART, RelicId.CRITICAL_MASS,
            RelicId.CHAIN_REACTION, RelicId.AURA_RELAY, RelicId.DEBT_TO_POWER,
            RelicId.BLOOD_MOON, RelicId.TIME_THIEF, RelicId.BOSS_TROPHY,
            RelicId.SWARM_FURNACE, RelicId.SHIELD_EATER, RelicId.POISON_ORCHARD,
            RelicId.RADISH_RESONANCE, RelicId.RELIC_MAGNET
        )
        assertEquals(29, newIds.size)
        val byId = RelicCatalog.ALL.associateBy { it.id }
        newIds.forEach { id ->
            val relic = byId[id] ?: error("Missing catalog entry for $id")
            assertTrue(
                "Relic $id has no implemented stat effect",
                relic.atkPct != 0f || relic.ratePct != 0f || relic.rangePct != 0f ||
                    relic.critRatePct != 0f || relic.critDamagePct != 0f ||
                    relic.piercePct != 0f || relic.goldPct != 0f || relic.auraPct != 0f ||
                    relic.splashPct != 0f || relic.controlPct != 0f
            )
            assertTrue("Relic $id needs a useful description", relic.desc.length >= 12)
        }
    }

    @Test
    fun `legacy dormant relics now carry working profiles and stale curses are reclassified`() {
        val profiled = RelicCatalog.ALL.count { relic ->
            relic.atkPct != 0f || relic.ratePct != 0f || relic.rangePct != 0f ||
                relic.critRatePct != 0f || relic.critDamagePct != 0f || relic.piercePct != 0f ||
                relic.goldPct != 0f || relic.auraPct != 0f || relic.splashPct != 0f || relic.controlPct != 0f
        }
        assertEquals(79, profiled)
        val byId = RelicCatalog.ALL.associateBy { it.id }
        assertEquals(RelicRarity.EPIC, byId.getValue(RelicId.CURSED_GREED).rarity)
        assertEquals(RelicRarity.EPIC, byId.getValue(RelicId.NIGHTMARE_PACT).rarity)
        assertEquals(RelicRarity.EPIC, byId.getValue(RelicId.BLOOD_PACT).rarity)
        assertEquals(RelicRarity.CURSED, byId.getValue(RelicId.DEBT_TO_POWER).rarity)
        assertTrue(byId.getValue(RelicId.DEBT_TO_POWER).desc.contains("生命上限 -20%"))
    }

    @Test
    fun `frost and plague relics expose their actual combat mechanics`() {
        val byId = RelicCatalog.ALL.associateBy { it.id }
        val frost = byId.getValue(RelicId.FROST_ORBIT)
        val plague = byId.getValue(RelicId.TOXIC_CLOUD)
        assertTrue(frost.desc.contains("冻结"))
        assertTrue(frost.atkPct > 0f)
        assertTrue(frost.controlPct >= 0.20f)
        assertTrue(plague.desc.contains("毒云"))
        assertTrue(plague.atkPct >= 0.16f)
        assertTrue(plague.splashPct >= 0.18f)
        assertTrue(plague.controlPct >= 0.18f)
    }

    @Test
    fun `draft offers three different relics and never repeats a cursed relic`() {
        repeat(30) {
            val early = RelicCatalog.pickThree(wave = 1)
            assertEquals(3, early.size)
            assertEquals(3, early.map { it.id }.distinct().size)
            assertFalse(early.any { it.isCursed })

            val late = RelicCatalog.pickThree(wave = 20)
            assertEquals(3, late.size)
            assertEquals(3, late.map { it.id }.distinct().size)
            assertTrue(late.count { it.isCursed } <= 1)
        }
    }

    @Test
    fun `relic stack counts are retained when the same relic is chosen again`() {
        val first = RelicCatalog.ALL.first()
        val stacked = first.copy(stacks = 3)
        assertEquals(3, RelicCatalog.totalStacks(listOf(stacked), first.id))
    }
}
