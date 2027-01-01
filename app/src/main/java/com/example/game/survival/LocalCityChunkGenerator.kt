package com.example.game.survival

import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt

/** Immutable, row-major tile payload generated on demand for one local world chunk. */
internal data class LocalChunkSnapshot(
    val address: LocalChunkAddress,
    val tiles: List<LocalTileKind>
) {
    init {
        require(tiles.size == LocalWorldGrid.CHUNK_SIZE_TILES * LocalWorldGrid.CHUNK_SIZE_TILES)
    }

    operator fun get(cell: LocalChunkCell): LocalTileKind =
        tiles[cell.y * LocalWorldGrid.CHUNK_SIZE_TILES + cell.x]
}

/**
 * Deterministic first-pass terrain rasterizer for the authored Daxinganling city.
 *
 * The city occupies a 1,024m square at world origin. Chunks outside it continue as
 * forest-edge terrain, so requesting chunks in any order produces the same result.
 */
internal object LocalCityChunkGenerator {
    private const val CITY_SIZE_METERS = 1_024.0
    private const val CITY_TILE_COUNT = 256

    fun generate(address: LocalChunkAddress): LocalChunkSnapshot {
        val tiles = ArrayList<LocalTileKind>(
            LocalWorldGrid.CHUNK_SIZE_TILES * LocalWorldGrid.CHUNK_SIZE_TILES
        )
        val origin = LocalWorldGrid.chunkOriginMeters(address)
        for (localY in 0 until LocalWorldGrid.CHUNK_SIZE_TILES) {
            for (localX in 0 until LocalWorldGrid.CHUNK_SIZE_TILES) {
                val worldX = origin.first + (localX + 0.5) * LocalWorldGrid.TILE_SIZE_METERS
                val worldY = origin.second + (localY + 0.5) * LocalWorldGrid.TILE_SIZE_METERS
                tiles += tileAt(worldX, worldY)
            }
        }
        return LocalChunkSnapshot(address, tiles)
    }

    fun tileAtMeters(xMeters: Double, yMeters: Double): LocalTileKind {
        require(xMeters.isFinite() && yMeters.isFinite()) { "World coordinates must be finite" }
        return tileAt(xMeters, yMeters)
    }

    private fun tileAt(xMeters: Double, yMeters: Double): LocalTileKind {
        val nx = xMeters / CITY_SIZE_METERS
        val ny = yMeters / CITY_SIZE_METERS
        if (nx !in 0.0..1.0 || ny !in 0.0..1.0) {
            return if (forestNoise(xMeters, yMeters) < 0.72) {
                LocalTileKind.FOREST_FLOOR
            } else LocalTileKind.GRASS
        }

        val x = nx.toFloat()
        val y = ny.toFloat()
        val building = DaxinganlingCityMap.buildings.firstOrNull {
            abs(x - it.x) <= it.width / 2f && abs(y - it.y) <= it.height / 2f
        }
        if (building != null) {
            return if (building.kind == DaxinganlingCityMap.BuildingKind.RUIN) {
                LocalTileKind.RUBBLE
            } else LocalTileKind.BUILDING
        }

        val road = DaxinganlingCityMap.roads.firstOrNull { candidate -> roadTouches(x, y, candidate) }
        if (road != null) return LocalTileKind.ASPHALT

        val sidewalk = DaxinganlingCityMap.roads.any { roadNear(x, y, it, 0.014f) }
        if (sidewalk) return LocalTileKind.SIDEWALK

        val nearForestEdge = min(min(x, 1f - x), min(y, 1f - y)) < 0.075f
        if (nearForestEdge && forestNoise(xMeters, yMeters) < 0.78) {
            return LocalTileKind.FOREST_FLOOR
        }
        return if (forestNoise(xMeters, yMeters) > 0.83) LocalTileKind.DIRT else LocalTileKind.GRASS
    }

    private fun roadTouches(x: Float, y: Float, road: DaxinganlingCityMap.Road): Boolean {
        val radius = when (road.kind) {
            DaxinganlingCityMap.RoadKind.ARTERIAL -> 0.010f
            DaxinganlingCityMap.RoadKind.STREET -> 0.0065f
            DaxinganlingCityMap.RoadKind.SERVICE -> 0.0045f
        }
        return roadNear(x, y, road, radius)
    }

    private fun roadNear(
        x: Float,
        y: Float,
        road: DaxinganlingCityMap.Road,
        radius: Float
    ): Boolean {
        return road.points.zipWithNext().any { (a, b) ->
            val dx = b.first - a.first
            val dy = b.second - a.second
            val lengthSquared = dx * dx + dy * dy
            val t = if (lengthSquared <= 0f) 0f else
                (((x - a.first) * dx + (y - a.second) * dy) / lengthSquared).coerceIn(0f, 1f)
            val nearestX = a.first + t * dx
            val nearestY = a.second + t * dy
            val distanceX = x - nearestX
            val distanceY = y - nearestY
            distanceX * distanceX + distanceY * distanceY <= radius * radius
        }
    }

    private fun forestNoise(x: Double, y: Double): Double {
        val ix = kotlin.math.floor(x / 12.0).toLong()
        val iy = kotlin.math.floor(y / 12.0).toLong()
        var value = ix * -7046029254386353131L + iy * -4658895280553007687L
        value = (value xor (value ushr 30)) * -4658895280553007687L
        value = (value xor (value ushr 27)) * -7723592293110705685L
        value = value xor (value ushr 31)
        return (value ushr 11).toDouble() / (1L shl 53).toDouble()
    }
}
