package com.example.game.survival

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LocalCityChunkGeneratorTest {
    @Test
    fun generatedChunkHasExactlyOneRowMajorTileForEveryCell() {
        val chunk = LocalCityChunkGenerator.generate(LocalChunkAddress(0, 0))
        assertEquals(256, chunk.tiles.size)
        assertEquals(chunk.tiles[0], chunk[LocalChunkCell(0, 0)])
        assertEquals(chunk.tiles[255], chunk[LocalChunkCell(15, 15)])
    }

    @Test
    fun authoredBuildingsAndRoadsAreRasterizedIntoTileKinds() {
        val building = LocalCityChunkGenerator.tileAtMeters(122.0, 133.0)
        val mainRoad = LocalCityChunkGenerator.tileAtMeters(512.0, 250.0)
        assertEquals(LocalTileKind.BUILDING, building)
        assertEquals(LocalTileKind.ASPHALT, mainRoad)
    }

    @Test
    fun chunksAreDeterministicRegardlessOfGenerationOrder() {
        val address = LocalChunkAddress(3, -2)
        val first = LocalCityChunkGenerator.generate(address)
        LocalCityChunkGenerator.generate(LocalChunkAddress(-4, 5))
        val second = LocalCityChunkGenerator.generate(address)
        assertEquals(first, second)
    }

    @Test
    fun chunksOutsideCityContinueAsForestOrGrass() {
        val chunk = LocalCityChunkGenerator.generate(LocalChunkAddress(20, 20))
        assertTrue(chunk.tiles.all {
            it == LocalTileKind.FOREST_FLOOR || it == LocalTileKind.GRASS
        })
    }
}
