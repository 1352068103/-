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
            val relic = byId[id]
            assertTrue("Missing catalog entry for $id", relic != null)
            assertTrue(
                "Relic $id has no implemented stat effect",
                relic!!.let {
                    it.atkPct != 0f || it.ratePct != 0f || it.rangePct != 0f ||
                        it.critRatePct != 0f || it.critDamagePct != 0f ||
                        it.piercePct != 0f || it.goldPct != 0f || it.auraPct != 0f ||
                        it.splashPct != 0f || it.controlPct != 0f
                }
            )
            assertTrue("Relic $id needs a useful description", relic.desc.length >= 12)
        }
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
