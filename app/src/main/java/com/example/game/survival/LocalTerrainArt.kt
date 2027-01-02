package com.example.game.survival

/**
 * Stable render-only mapping from logical ground kinds to cells in the 4x4 terrain atlas.
 *
 * Tile coordinates are used for variation, never pixels or camera coordinates, so the
 * selected art is deterministic across chunk load order, camera rotation and save/load.
 */
internal enum class LocalTerrainDecalKind { LEAF, NEEDLE, PEBBLE, CRACK, RUBBLE_CHIP }

internal data class LocalTerrainDecal(val kind: LocalTerrainDecalKind, val offsetX: Float, val offsetY: Float, val scale: Float, val rotationDegrees: Float)

internal enum class LocalVegetationKind { PINE, BROADLEAF, DEAD_TREE, BUSH }
internal data class LocalVegetation(val kind: LocalVegetationKind, val offsetX: Float, val offsetY: Float, val scale: Float, val rotationDegrees: Float)

internal object LocalTerrainArt {
    const val ATLAS_COLUMNS = 4
    const val ATLAS_ROWS = 4
    fun cellSourceRect(cell: Int, bitmapWidth: Int, bitmapHeight: Int): IntArray {
        require(cell in 0 until ATLAS_COLUMNS * ATLAS_ROWS)
        val column = cell % ATLAS_COLUMNS
        val row = cell / ATLAS_COLUMNS
        val left = column * bitmapWidth / ATLAS_COLUMNS
        val top = row * bitmapHeight / ATLAS_ROWS
        val right = (column + 1) * bitmapWidth / ATLAS_COLUMNS
        val bottom = (row + 1) * bitmapHeight / ATLAS_ROWS
        return intArrayOf(left, top, right - left, bottom - top)
    }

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

    /** Sparse render-only decoration selected from stable world tile coordinates. */
    fun decal(tile: LocalTileKind, tileX: Int, tileY: Int): LocalTerrainDecal? {
        val hash = stableHash(tileX.toLong() xor 0x51EDL, tileY.toLong() xor 0xA17EL)
        val chance = Math.floorMod(hash ushr 8, 100L).toInt()
        val kind = when (tile) {
            LocalTileKind.GRASS -> if (chance < 13) LocalTerrainDecalKind.LEAF else return null
            LocalTileKind.FOREST_FLOOR -> when { chance < 24 -> LocalTerrainDecalKind.NEEDLE; chance < 31 -> LocalTerrainDecalKind.LEAF; else -> return null }
            LocalTileKind.DIRT -> if (chance < 12) LocalTerrainDecalKind.PEBBLE else return null
            LocalTileKind.ASPHALT, LocalTileKind.SIDEWALK -> if (chance < 7) LocalTerrainDecalKind.CRACK else return null
            LocalTileKind.RUBBLE -> if (chance < 28) LocalTerrainDecalKind.RUBBLE_CHIP else return null
            LocalTileKind.WATER, LocalTileKind.BUILDING -> return null
        }
        val x = (Math.floorMod(hash ushr 17, 10_000L) / 10_000f) * 0.62f + 0.19f
        val y = (Math.floorMod(hash ushr 29, 10_000L) / 10_000f) * 0.62f + 0.19f
        val scale = 0.65f + Math.floorMod(hash ushr 41, 100L).toFloat() / 180f
        val rotation = Math.floorMod(hash ushr 49, 360L).toFloat()
        return LocalTerrainDecal(kind, x, y, scale, rotation)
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

    /** Sparse forest props, deterministic by world tile and cached per visible chunk. */
    fun vegetation(tile: LocalTileKind, tileX: Int, tileY: Int): LocalVegetation? {
        if (tile != LocalTileKind.FOREST_FLOOR && tile != LocalTileKind.GRASS) return null
        val hash = stableHash(tileX.toLong() xor 0x7A31L, tileY.toLong() xor 0xC0FFEE)
        val roll = Math.floorMod(hash ushr 11, 100L).toInt()
        val kind = when (tile) {
            LocalTileKind.FOREST_FLOOR -> when {
                roll < 22 -> LocalVegetationKind.PINE
                roll < 34 -> LocalVegetationKind.BROADLEAF
                roll < 38 -> LocalVegetationKind.DEAD_TREE
                roll < 57 -> LocalVegetationKind.BUSH
                else -> return null
            }
            LocalTileKind.GRASS -> when {
                roll < 4 -> LocalVegetationKind.BROADLEAF
                roll < 13 -> LocalVegetationKind.BUSH
                else -> return null
            }
            else -> return null
        }
        return LocalVegetation(
            kind,
            0.18f + Math.floorMod(hash ushr 19, 6400L).toFloat() / 10_000f,
            0.18f + Math.floorMod(hash ushr 31, 6400L).toFloat() / 10_000f,
            0.72f + Math.floorMod(hash ushr 43, 100L).toFloat() / 180f,
            Math.floorMod(hash ushr 51, 360L).toFloat()
        )
    }

    fun vegetation(chunk: LocalChunkSnapshot): List<Triple<Int, Int, LocalVegetation>> =
        chunk.tiles.mapIndexedNotNull { index, tile ->
            val tileX = chunk.address.x * LocalWorldGrid.CHUNK_SIZE_TILES + index % LocalWorldGrid.CHUNK_SIZE_TILES
            val tileY = chunk.address.y * LocalWorldGrid.CHUNK_SIZE_TILES + index / LocalWorldGrid.CHUNK_SIZE_TILES
            vegetation(tile, tileX, tileY)?.let { Triple(tileX, tileY, it) }
        }

    /** Precompute render-only decals for a streamed chunk outside the Canvas draw pass. */
    fun decals(chunk: LocalChunkSnapshot): Array<LocalTerrainDecal?> = Array(chunk.tiles.size) { index ->
        val cellX = index % LocalWorldGrid.CHUNK_SIZE_TILES
        val cellY = index / LocalWorldGrid.CHUNK_SIZE_TILES
        val tileX = chunk.address.x * LocalWorldGrid.CHUNK_SIZE_TILES + cellX
        val tileY = chunk.address.y * LocalWorldGrid.CHUNK_SIZE_TILES + cellY
        decal(chunk.tiles[index], tileX, tileY)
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
    private val FOREST_FLOOR = intArrayOf(5)
    // Lane-marking cells 6 and 8 are reserved for road-centerline rendering.
    private val ASPHALT = intArrayOf(7)
    private val SIDEWALK = intArrayOf(9)
    private val RUBBLE = intArrayOf(10, 11)
    private val WATER = intArrayOf(12, 13, 14, 15)
}
