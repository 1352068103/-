package com.example.game.survival

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GlobalExplorationTest {
    @Test
    fun revealAlwaysIncludesPlayersCurrentChunk() {
        val point = WorldGeoPoint(1.3521, 103.8198)
        val explored = GlobalExploration.reveal(emptySet(), point, 0.0)
        assertTrue(GlobalExploration.isExplored(explored, point))
    }

    @Test
    fun revealAddsNearbyChunksWithoutRemovingPreviouslyExploredChunks() {
        val first = WorldGeoPoint(1.3521, 103.8198)
        val second = WorldGeoPoint(1.3621, 103.8298)
        val initial = GlobalExploration.reveal(emptySet(), first)
        val expanded = GlobalExploration.reveal(initial, second)
        assertTrue(expanded.containsAll(initial))
        assertTrue(GlobalExploration.isExplored(expanded, second))
        assertTrue(expanded.size > initial.size)
    }

    @Test
    fun revealWrapsAcrossTheAntimeridian() {
        val point = WorldGeoPoint(0.0, 179.999)
        val explored = GlobalExploration.reveal(emptySet(), point, 2_000.0)
        assertTrue(GlobalExploration.isExplored(explored, WorldGeoPoint(0.0, -179.999)))
    }

    @Test
    fun encodingIsStableAndRoundTripsSparseChunks() {
        val chunks = GlobalExploration.reveal(
            emptySet(), WorldGeoPoint(-33.8688, 151.2093), 3_000.0
        )
        val encoded = GlobalExploration.encode(chunks)
        assertEquals(encoded, GlobalExploration.encode(chunks.reversed().toSet()))
        assertEquals(chunks, GlobalExploration.decode(encoded))
    }

    @Test
    fun decoderIgnoresMalformedAndOutOfRangeEntries() {
        val decoded = GlobalExploration.decode("18000:0,bad,18000:36000,1:36000,2:3")
        assertEquals(setOf(WorldChunkAddress(2, 3)), decoded)
        assertFalse(GlobalExploration.isExplored(decoded, WorldGeoPoint(0.0, 0.0)))
    }

    @Test(expected = IllegalArgumentException::class)
    fun revealRejectsUnboundedRadius() {
        GlobalExploration.reveal(emptySet(), WorldGeoPoint(0.0, 0.0), 100_001.0)
    }
}
