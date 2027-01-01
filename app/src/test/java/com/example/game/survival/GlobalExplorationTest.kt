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

    @Test
    fun fogRunsMergeAdjacentChunksAndStayOrderedByLatitude() {
        val chunks = setOf(
            WorldChunkAddress(4, 8),
            WorldChunkAddress(2, 20),
            WorldChunkAddress(4, 7),
            WorldChunkAddress(4, 10),
            WorldChunkAddress(2, 21),
            WorldChunkAddress(4, 8)
        )
        assertEquals(
            listOf(
                WorldChunkRun(2, 20, 21),
                WorldChunkRun(4, 7, 8),
                WorldChunkRun(4, 10, 10)
            ),
            GlobalExploration.fogRuns(chunks)
        )
    }

    @Test
    fun fogRunsForEmptyExplorationAreEmpty() {
        assertTrue(GlobalExploration.fogRuns(emptySet()).isEmpty())
    }


    @Test
    fun visibleFogRunsSkipsRowsOutsideViewportAndClipsLongitude() {
        val runs = listOf(
            WorldChunkRun(1, 10, 12),
            WorldChunkRun(5, 2, 8),
            WorldChunkRun(5, 20, 25),
            WorldChunkRun(9, 3, 6)
        )
        assertEquals(
            listOf(WorldChunkRun(5, 4, 7)),
            GlobalExploration.visibleFogRuns(runs, 4, 6, 4, 7)
        )
    }

    @Test
    fun visibleFogRunsReturnsEmptyWhenViewportDoesNotIntersectExploration() {
        val runs = listOf(WorldChunkRun(5, 10, 20))
        assertTrue(GlobalExploration.visibleFogRuns(runs, 6, 8, 10, 20).isEmpty())
        assertTrue(GlobalExploration.visibleFogRuns(runs, 1, 4, 10, 20).isEmpty())
    }

    @Test(expected = IllegalArgumentException::class)
    fun revealRejectsUnboundedRadius() {
        GlobalExploration.reveal(emptySet(), WorldGeoPoint(0.0, 0.0), 100_001.0)
    }
}
