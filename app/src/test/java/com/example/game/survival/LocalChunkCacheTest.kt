package com.example.game.survival

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class LocalChunkCacheTest {
    @Test
    fun reusesGeneratedSnapshotForSameAddress() {
        val cache = LocalChunkCache(2)
        var calls = 0
        val generator: (LocalChunkAddress) -> LocalChunkSnapshot = {
            calls++
            LocalChunkSnapshot(it, List(256) { LocalTileKind.GRASS })
        }
        val address = LocalChunkAddress(1, 2)
        val first = cache.getOrGenerate(address, generator)
        val second = cache.getOrGenerate(address, generator)
        assertEquals(first, second)
        assertEquals(1, calls)
    }

    @Test
    fun evictsLeastRecentlyUsedEntryWhenCapacityIsExceeded() {
        val cache = LocalChunkCache(2)
        val a = LocalChunkAddress(0, 0)
        val b = LocalChunkAddress(1, 0)
        val c = LocalChunkAddress(2, 0)
        cache.getOrGenerate(a)
        cache.getOrGenerate(b)
        cache.get(a)
        cache.getOrGenerate(c)
        assertNotNull(cache.get(a))
        assertNull(cache.get(b))
        assertNotNull(cache.get(c))
        assertEquals(2, cache.size)
    }

    @Test
    fun retainDropsChunksOutsideRequestedViewport() {
        val cache = LocalChunkCache(4)
        val keep = LocalChunkAddress(4, 4)
        cache.getOrGenerate(keep)
        cache.getOrGenerate(LocalChunkAddress(5, 5))
        cache.retain(setOf(keep))
        assertNotNull(cache.get(keep))
        assertNull(cache.get(LocalChunkAddress(5, 5)))
        assertEquals(1, cache.size)
    }
}
