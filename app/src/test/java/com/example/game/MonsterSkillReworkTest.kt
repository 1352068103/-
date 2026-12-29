package com.example.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MonsterSkillReworkTest {

    @Test
    fun `active monster archetypes each have a distinct readable skill`() {
        val activeKinds = MonsterKind.entries.filter { it.skillCooldown > 0f }
        assertEquals(
            setOf(MonsterKind.FAST, MonsterKind.ARMORED, MonsterKind.SHIELDED, MonsterKind.ELITE),
            activeKinds.toSet()
        )
        activeKinds.forEach { kind ->
            assertTrue("${kind.label} needs a skill name", kind.skillName.isNotBlank())
            assertTrue("${kind.label} needs a counterplay hint", kind.skillDesc.length >= 12)
            assertTrue("${kind.label} cooldown must be reasonable", kind.skillCooldown in 4f..10f)
        }
    }

    @Test
    fun `basic slime and boss keep their separate behavior systems`() {
        assertEquals(0f, MonsterKind.NORMAL.skillCooldown, 0.0001f)
        assertEquals(0f, MonsterKind.BOSS.skillCooldown, 0.0001f)
        assertFalse(MonsterKind.NORMAL.skillName.isBlank())
    }

    @Test
    fun `wave formations explain the new enemy counterplay`() {
        assertTrue(WaveFormation.RUSH_SWARM.hint.contains("抱团加速"))
        assertTrue(WaveFormation.IRON_PHALANX.hint.contains("护阵"))
        assertTrue(WaveFormation.ARCANE_SHIELD.hint.contains("补盾"))
        assertTrue(WaveFormation.ELITE_VANGUARD.hint.contains("冲锋"))
    }
}
