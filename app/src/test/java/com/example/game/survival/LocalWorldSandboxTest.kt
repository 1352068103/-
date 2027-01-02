package com.example.game.survival

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LocalWorldSandboxTest {
    @Test
    fun entityChunkMembershipTracksMetricPositionAcrossChunkBoundaries() {
        val entity = LocalWorldEntity("survivor-1", LocalWorldEntity.Kind.RESIDENT,
            LocalWorldPosition(63.0, 12.0), 0.3)
        assertEquals(LocalChunkAddress(0, 0), entity.chunk)
        assertEquals(LocalChunkAddress(1, 0), entity.movedTo(LocalWorldPosition(65.0, 12.0)).chunk)
    }

    @Test
    fun entityIndexQueriesByIdChunkAndRadius() {
        val player = LocalWorldEntity("player", LocalWorldEntity.Kind.PLAYER, LocalWorldPosition(8.0, 8.0), 0.4)
        val resident = LocalWorldEntity("resident", LocalWorldEntity.Kind.RESIDENT, LocalWorldPosition(12.0, 8.0), 0.3)
        val far = LocalWorldEntity("far", LocalWorldEntity.Kind.INFECTED, LocalWorldPosition(200.0, 200.0), 0.35)
        val index = LocalWorldEntityIndex(listOf(player, resident, far))
        assertEquals(listOf(player, resident), index.inChunk(LocalChunkAddress(0, 0)).sortedBy { it.id })
        assertEquals(setOf("player", "resident"), index.within(player.position, 5.0).map { it.id }.toSet())
        assertNull(index.remove("resident").get("resident"))
        assertEquals(far.copy(radiusMeters = 0.5), index.upsert(far.copy(radiusMeters = 0.5)).get("far"))
    }

    @Test
    fun collisionAllowsForestAndRoadButBlocksBuildingAndRubble() {
        assertTrue(LocalWorldCollision.isWalkable(LocalWorldPosition(500.0, 250.0)))
        assertFalse(LocalWorldCollision.isWalkable(LocalWorldPosition(122.0, 133.0)))
        assertFalse(LocalWorldCollision.isWalkable(LocalWorldPosition(440.0, 184.0)))
        assertTrue(LocalWorldCollision.isWalkable(LocalWorldPosition(-80.0, -80.0)))
    }

    @Test
    fun movementStopsAtBuildingAndSlidesAlongItsEdge() {
        val start = LocalWorldPosition(60.0, 133.0)
        val moved = LocalWorldCollision.move(start, 40.0, 0.0, stepMeters = 1.0)
        assertTrue(moved.xMeters <= 69.0)
        assertEquals(133.0, moved.yMeters, 0.0)
    }

    @Test
    fun duplicateEntityIdsAreRejected() {
        val entity = LocalWorldEntity("same", LocalWorldEntity.Kind.ITEM, LocalWorldPosition(0.0, 0.0), 0.1)
        try {
            LocalWorldEntityIndex(listOf(entity, entity))
            throw AssertionError("Expected duplicate id rejection")
        } catch (_: IllegalArgumentException) {
            // Expected.
        }
    }
}
