package com.example.game.survival

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class LocalWorldGridTest {
    @Test
    fun convertsMetersToFourMeterTilesUsingFloor() {
        assertEquals(LocalTileAddress(0, 0), LocalWorldGrid.tileAtMeters(0.0, 0.0))
        assertEquals(LocalTileAddress(2, -1), LocalWorldGrid.tileAtMeters(8.1, -0.1))
        assertEquals(LocalTileAddress(-1, -2), LocalWorldGrid.tileAtMeters(-0.1, -4.1))
    }

    @Test
    fun negativeTilesUseMathematicalChunkDivisionAndPositiveLocalCells() {
        val tile = LocalTileAddress(-1, -17)
        assertEquals(LocalChunkAddress(-1, -2), LocalWorldGrid.chunkOf(tile))
        assertEquals(LocalChunkCell(15, 15), LocalWorldGrid.localCellOf(tile))
    }

    @Test
    fun chunkEnumerationIsStableAndIncludesTheCenter() {
        assertEquals(
            listOf(
                LocalChunkAddress(3, 4), LocalChunkAddress(4, 4), LocalChunkAddress(5, 4),
                LocalChunkAddress(3, 5), LocalChunkAddress(4, 5), LocalChunkAddress(5, 5),
                LocalChunkAddress(3, 6), LocalChunkAddress(4, 6), LocalChunkAddress(5, 6)
            ),
            LocalWorldGrid.chunksAround(LocalChunkAddress(4, 5), 1)
        )
    }

    @Test
    fun rejectsInvalidCoordinatesAndChunkRadius() {
        assertThrows(IllegalArgumentException::class.java) {
            LocalWorldGrid.tileAtMeters(Double.NaN, 0.0)
        }
        assertThrows(IllegalArgumentException::class.java) {
            LocalWorldGrid.chunksAround(LocalChunkAddress(0, 0), -1)
        }
    }
}
