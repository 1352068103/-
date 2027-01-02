package com.example.game.survival

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LocalTerrainArtTest {
    @Test
    fun everyGroundKindUsesOnlyItsAssignedAtlasCells() {
        assertTrue((LocalTerrainArt.atlasCell(LocalTileKind.GRASS, 0, 0) ?: -1) in 0..2)
        assertTrue((LocalTerrainArt.atlasCell(LocalTileKind.DIRT, 0, 0) ?: -1) in 3..4)
        assertTrue((LocalTerrainArt.atlasCell(LocalTileKind.FOREST_FLOOR, 0, 0) ?: -1) in 5..6)
        assertTrue((LocalTerrainArt.atlasCell(LocalTileKind.ASPHALT, 0, 0) ?: -1) in 7..8)
        assertEquals(9, LocalTerrainArt.atlasCell(LocalTileKind.SIDEWALK, 0, 0))
        assertTrue((LocalTerrainArt.atlasCell(LocalTileKind.RUBBLE, 0, 0) ?: -1) in 10..11)
        assertTrue((LocalTerrainArt.atlasCell(LocalTileKind.WATER, 0, 0) ?: -1) in 12..15)
        assertNull(LocalTerrainArt.atlasCell(LocalTileKind.BUILDING, 0, 0))
    }

    @Test
    fun variationIsDeterministicForWorldTileCoordinates() {
        val first = LocalTerrainArt.atlasCell(LocalTileKind.GRASS, -21, 14)
        val second = LocalTerrainArt.atlasCell(LocalTileKind.GRASS, -21, 14)
        assertEquals(first, second)
    }

    @Test
    fun transitionMaskMarksTheWestEdgeOfTheBuildingFootprint() {
        assertEquals(8, LocalTerrainArt.transitionMask(LocalTileKind.BUILDING, 17, 33))
    }

    @Test
    fun chunkTransitionMasksMatchDirectWorldSampling() {
        val chunk = LocalCityChunkGenerator.generate(LocalChunkAddress(0, 2))
        val masks = LocalTerrainArt.transitionMasks(chunk)
        assertEquals(LocalWorldGrid.CHUNK_SIZE_TILES * LocalWorldGrid.CHUNK_SIZE_TILES, masks.size)
        val index = 3 * LocalWorldGrid.CHUNK_SIZE_TILES + 5
        val tileX = chunk.address.x * LocalWorldGrid.CHUNK_SIZE_TILES + 5
        val tileY = chunk.address.y * LocalWorldGrid.CHUNK_SIZE_TILES + 3
        assertEquals(LocalTerrainArt.transitionMask(chunk.tiles[index], tileX, tileY), masks[index])
    }

    @Test
    fun atlasCellsStayInsideFourByFourAtlas() {
        LocalTileKind.values().forEach { kind ->
            val cell = LocalTerrainArt.atlasCell(kind, -9, 31)
            if (cell != null) assertTrue(cell in 0 until LocalTerrainArt.ATLAS_COLUMNS * LocalTerrainArt.ATLAS_ROWS)
        }
    }
}
