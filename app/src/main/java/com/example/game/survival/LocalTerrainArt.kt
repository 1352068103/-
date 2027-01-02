package com.example.game.survival

/**
 * Stable render-only mapping from logical ground kinds to cells in the 4x4 terrain atlas.
 *
 * Tile coordinates are used for variation, never pixels or camera coordinates, so the
 * selected art is deterministic across chunk load order, camera rotation and save/load.
 */
internal object LocalTerrainArt {
    const val ATLAS_COLUMNS = 4
    const val ATLAS_ROWS = 4
    const val CELL_SIZE_PIXELS = 64

    fun atlasCell(tile: LocalTileKind, tileX: Int, tileY: Int): Int? {
        val variants = when (tile) {
            LocalTileKind.GRASS -> GRASS
            LocalTileKind.DIRT -> DIRT
            LocalTileKind.FOREST_FLOOR -> FOREST_FLOOR
            LocalTileKind.ASPHALT -> ASPHALT
            LocalTileKind.SIDEWALK -> SIDEWALK
            LocalTileKind.RUBBLE -> RUBBLE
            LocalTileKind.WATER -> WATER
            LocalTileKind.BUILDING -> return null
        }
        val hash = stableHash(tileX.toLong(), tileY.toLong())
        val variant = Math.floorMod(hash, variants.size.toLong()).toInt()
        return variants[variant]
    }

    /**
     * Eight-neighbour transition mask. Bits 0..3 are N/E/S/W; bits 4..7 are
     * NW/NE/SE/SW. Sampling the world generator keeps the result stable across
     * streamed chunk boundaries and negative tile coordinates.
     */
    fun transitionMask(tile: LocalTileKind, tileX: Int, tileY: Int): Int {
        val centerX = (tileX + 0.5) * LocalWorldGrid.TILE_SIZE_METERS
        val centerY = (tileY + 0.5) * LocalWorldGrid.TILE_SIZE_METERS
        val step = LocalWorldGrid.TILE_SIZE_METERS
        var mask = 0
        if (LocalCityChunkGenerator.tileAtMeters(centerX, centerY - step) != tile) mask = mask or 1
        if (LocalCityChunkGenerator.tileAtMeters(centerX + step, centerY) != tile) mask = mask or 2
        if (LocalCityChunkGenerator.tileAtMeters(centerX, centerY + step) != tile) mask = mask or 4
        if (LocalCityChunkGenerator.tileAtMeters(centerX - step, centerY) != tile) mask = mask or 8
        if (LocalCityChunkGenerator.tileAtMeters(centerX - step, centerY - step) != tile) mask = mask or 16
        if (LocalCityChunkGenerator.tileAtMeters(centerX + step, centerY - step) != tile) mask = mask or 32
        if (LocalCityChunkGenerator.tileAtMeters(centerX + step, centerY + step) != tile) mask = mask or 64
        if (LocalCityChunkGenerator.tileAtMeters(centerX - step, centerY + step) != tile) mask = mask or 128
        return mask
    }

    /** Precompute all edge masks for a streamed chunk outside the Canvas draw pass. */
    fun transitionMasks(chunk: LocalChunkSnapshot): IntArray = IntArray(chunk.tiles.size) { index ->
        val cellX = index % LocalWorldGrid.CHUNK_SIZE_TILES
        val cellY = index / LocalWorldGrid.CHUNK_SIZE_TILES
        val tileX = chunk.address.x * LocalWorldGrid.CHUNK_SIZE_TILES + cellX
        val tileY = chunk.address.y * LocalWorldGrid.CHUNK_SIZE_TILES + cellY
        transitionMask(chunk.tiles[index], tileX, tileY)
    }

    private fun stableHash(x: Long, y: Long): Long {
        var value = x * -7046029254386353131L + y * -4658895280553007687L
        value = (value xor (value ushr 30)) * -4658895280553007687L
        value = (value xor (value ushr 27)) * -7723592293110705685L
        return value xor (value ushr 31)
    }

    private val GRASS = intArrayOf(0, 1, 2)
    private val DIRT = intArrayOf(3, 4)
    private val FOREST_FLOOR = intArrayOf(5, 6)
    private val ASPHALT = intArrayOf(7, 8)
    private val SIDEWALK = intArrayOf(9)
    private val RUBBLE = intArrayOf(10, 11)
    private val WATER = intArrayOf(12, 13, 14, 15)
}
