package com.example.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TowerSkillReworkTest {

    @Test
    fun `all fifteen buildable tower ids remain stable`() {
        assertEquals(15, TowerType.BUILDABLE.size)
        assertEquals(
            listOf(1, 2, 3, 4, 5, 6, 7, 8, 9, 11, 13, 14, 15, 20, 21),
            TowerType.BUILDABLE.map { it.id }.sorted()
        )
    }

    @Test
    fun `every tower keeps a readable skill identity`() {
        TowerType.BUILDABLE.forEach { tower ->
            assertTrue("${tower.name} has no skill description", tower.desc.isNotBlank())
            assertTrue("${tower.name} skill description is too short", tower.desc.length >= 16)
        }
    }

    @Test
    fun `rocket mortar can hit enemies at every distance without a dps nerf`() {
        val rocket = TowerType.METEOR_MORTAR
        assertEquals(0f, rocket.minRangeTiles, 0.0001f)
        assertEquals(46.8, rocket.baseDamage * rocket.attackRate, 0.01)
    }

    @Test
    fun `tower categories retain distinct tactical roles`() {
        assertEquals(3, TowerType.BUILDABLE.count { it.category == TowerCategory.SUPPORT })
        assertEquals(4, TowerType.BUILDABLE.count { it.category == TowerCategory.CONTROL })
        assertEquals(8, TowerType.BUILDABLE.count { it.category == TowerCategory.ATTACK })
    }
}
