package com.example.game.survival

import kotlin.math.floor

/** Metric world position shared by entities, collision, and streamed terrain. */
internal data class LocalWorldPosition(val xMeters: Double, val yMeters: Double) {
    init {
        require(xMeters.isFinite() && yMeters.isFinite()) { "World coordinates must be finite" }
    }
}

/** Integer-addressed local survival world. Global latitude/longitude remains navigation-only. */
internal data class LocalTileAddress(val x: Int, val y: Int)
internal data class LocalChunkAddress(val x: Int, val y: Int)
internal data class LocalChunkCell(val x: Int, val y: Int)

internal enum class LocalTileKind {
    GRASS, DIRT, ASPHALT, SIDEWALK, WATER, FOREST_FLOOR, BUILDING, RUBBLE
}

internal object LocalWorldGrid {
    const val TILE_SIZE_METERS = 4.0
    const val CHUNK_SIZE_TILES = 16
    const val CHUNK_SIZE_METERS = TILE_SIZE_METERS * CHUNK_SIZE_TILES

    fun tileAtMeters(xMeters: Double, yMeters: Double): LocalTileAddress {
        require(xMeters.isFinite() && yMeters.isFinite()) { "World coordinates must be finite" }
        return LocalTileAddress(
            floor(xMeters / TILE_SIZE_METERS).toInt(),
            floor(yMeters / TILE_SIZE_METERS).toInt()
        )
    }

    fun chunkOf(tile: LocalTileAddress): LocalChunkAddress =
        LocalChunkAddress(
            Math.floorDiv(tile.x, CHUNK_SIZE_TILES),
            Math.floorDiv(tile.y, CHUNK_SIZE_TILES)
        )

    fun localCellOf(tile: LocalTileAddress): LocalChunkCell =
        LocalChunkCell(
            Math.floorMod(tile.x, CHUNK_SIZE_TILES),
            Math.floorMod(tile.y, CHUNK_SIZE_TILES)
        )

    fun chunkOriginMeters(chunk: LocalChunkAddress): Pair<Double, Double> =
        chunk.x * CHUNK_SIZE_METERS to chunk.y * CHUNK_SIZE_METERS

    /** Returns a stable row-major square around the centre chunk. */
    fun chunksAround(center: LocalChunkAddress, radius: Int): List<LocalChunkAddress> {
        require(radius >= 0) { "Chunk radius cannot be negative" }
        val result = ArrayList<LocalChunkAddress>((radius * 2 + 1) * (radius * 2 + 1))
        for (y in center.y - radius..center.y + radius) {
            for (x in center.x - radius..center.x + radius) {
                result += LocalChunkAddress(x, y)
            }
        }
        return result
    }
}
