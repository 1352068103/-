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
        assertEquals(5, LocalTerrainArt.atlasCell(LocalTileKind.FOREST_FLOOR, 0, 0))
        assertEquals(7, LocalTerrainArt.atlasCell(LocalTileKind.ASPHALT, 0, 0))
        assertEquals(9, LocalTerrainArt.atlasCell(LocalTileKind.SIDEWALK, 0, 0))
        assertTrue((LocalTerrainArt.atlasCell(LocalTileKind.RUBBLE, 0, 0) ?: -1) in 10..11)
        assertTrue((LocalTerrainArt.atlasCell(LocalTileKind.WATER, 0, 0) ?: -1) in 12..15)
        assertNull(LocalTerrainArt.atlasCell(LocalTileKind.BUILDING, 0, 0))
    }

    @Test
    fun sourceCellRectsCoverOddSizedAtlasWithoutGapsOrOverflow() {
        assertEquals(listOf(0, 0, 313, 313), LocalTerrainArt.cellSourceRect(0, 1254, 1254).toList())
        assertEquals(listOf(940, 940, 314, 314), LocalTerrainArt.cellSourceRect(15, 1254, 1254).toList())
    }

    @Test
    fun variationIsDeterministicForWorldTileCoordinates() {
        val first = LocalTerrainArt.atlasCell(LocalTileKind.GRASS, -21, 14)
        val second = LocalTerrainArt.atlasCell(LocalTileKind.GRASS, -21, 14)
        assertEquals(first, second)
    }

    @Test
    fun transitionMaskMarksTheWestEdgeOfTheBuildingFootprint() {
        assertTrue(LocalTerrainArt.transitionMask(LocalTileKind.BUILDING, 17, 33) and 8 != 0)
    }

    @Test
    fun transitionMaskIncludesDiagonalNeighbourChanges() {
        val chunk = LocalCityChunkGenerator.generate(LocalChunkAddress(0, 2))
        val candidates = chunk.tiles.indices.filter { index ->
            val x = index % LocalWorldGrid.CHUNK_SIZE_TILES
            val y = index / LocalWorldGrid.CHUNK_SIZE_TILES
            val tileX = chunk.address.x * LocalWorldGrid.CHUNK_SIZE_TILES + x
            val tileY = chunk.address.y * LocalWorldGrid.CHUNK_SIZE_TILES + y
            val centerX = (tileX + 0.5) * LocalWorldGrid.TILE_SIZE_METERS
            val centerY = (tileY + 0.5) * LocalWorldGrid.TILE_SIZE_METERS
            val step = LocalWorldGrid.TILE_SIZE_METERS
            val tile = chunk.tiles[index]
            LocalCityChunkGenerator.tileAtMeters(centerX - step, centerY - step) != tile ||
                LocalCityChunkGenerator.tileAtMeters(centerX + step, centerY - step) != tile ||
                LocalCityChunkGenerator.tileAtMeters(centerX + step, centerY + step) != tile ||
                LocalCityChunkGenerator.tileAtMeters(centerX - step, centerY + step) != tile
        }
        assertTrue(candidates.isNotEmpty())
        val masks = LocalTerrainArt.transitionMasks(chunk)
        assertTrue(masks.all { it in 0..255 })
        assertTrue(candidates.any { index -> masks[index] and 0xF0 != 0 })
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
    fun chunkDecalsMatchDirectSamplingAndAreStable() {
        val chunk = LocalCityChunkGenerator.generate(LocalChunkAddress(-1, 2))
        val first = LocalTerrainArt.decals(chunk)
        val second = LocalTerrainArt.decals(chunk)
        assertEquals(first.toList(), second.toList())
        assertEquals(chunk.tiles.size, first.size)
        first.forEachIndexed { index, decal ->
            val x = chunk.address.x * LocalWorldGrid.CHUNK_SIZE_TILES + index % LocalWorldGrid.CHUNK_SIZE_TILES
            val y = chunk.address.y * LocalWorldGrid.CHUNK_SIZE_TILES + index / LocalWorldGrid.CHUNK_SIZE_TILES
            assertEquals(LocalTerrainArt.decal(chunk.tiles[index], x, y), decal)
        }
    }

    @Test
    fun vegetationOnlyAppearsOnNaturalGroundAndIsDeterministic() {
        repeat(128) { x ->
            assertNull(LocalTerrainArt.vegetation(LocalTileKind.WATER, x, 0))
            assertNull(LocalTerrainArt.vegetation(LocalTileKind.BUILDING, x, 0))
            assertNull(LocalTerrainArt.vegetation(LocalTileKind.ASPHALT, x, 0))
            assertEquals(LocalTerrainArt.vegetation(LocalTileKind.FOREST_FLOOR, x, -x), LocalTerrainArt.vegetation(LocalTileKind.FOREST_FLOOR, x, -x))
        }
    }

    @Test
    fun chunkVegetationRetainsWorldTileCoordinates() {
        val chunk = LocalCityChunkGenerator.generate(LocalChunkAddress(-2, 3))
        val actual = LocalTerrainArt.vegetation(chunk)
        val expected = chunk.tiles.mapIndexedNotNull { index, tile ->
            val x = chunk.address.x * LocalWorldGrid.CHUNK_SIZE_TILES + index % LocalWorldGrid.CHUNK_SIZE_TILES
            val y = chunk.address.y * LocalWorldGrid.CHUNK_SIZE_TILES + index / LocalWorldGrid.CHUNK_SIZE_TILES
            LocalTerrainArt.vegetation(tile, x, y)?.let { Triple(x, y, it) }
        }
        assertEquals(expected, actual)
    }

    @Test
    fun decalsAreDeterministicAndRespectTerrainEligibility() {
        assertEquals(LocalTerrainArt.decal(LocalTileKind.FOREST_FLOOR, -8, 19), LocalTerrainArt.decal(LocalTileKind.FOREST_FLOOR, -8, 19))
        repeat(64) { x ->
            assertNull(LocalTerrainArt.decal(LocalTileKind.WATER, x, 0))
            assertNull(LocalTerrainArt.decal(LocalTileKind.BUILDING, x, 0))
        }
    }

    @Test
    fun decalPlacementStaysInsideTileInterior() {
        LocalTileKind.values().forEach { tile ->
            repeat(80) { x ->
                LocalTerrainArt.decal(tile, x - 40, x * 3)?.let { decal ->
                    assertTrue(decal.offsetX in 0.19f..0.81f)
                    assertTrue(decal.offsetY in 0.19f..0.81f)
                    assertTrue(decal.scale in 0.65f..1.21f)
                }
            }
        }
    }
    @Test
    fun atlasCellsStayInsideFourByFourAtlas() {
        LocalTileKind.values().forEach { kind ->
            val cell = LocalTerrainArt.atlasCell(kind, -9, 31)
            if (cell != null) assertTrue(cell in 0 until LocalTerrainArt.ATLAS_COLUMNS * LocalTerrainArt.ATLAS_ROWS)
        }
    }
}
