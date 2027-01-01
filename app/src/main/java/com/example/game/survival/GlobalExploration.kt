package com.example.game.survival

import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min

/**
 * Sparse global exploration mask. Each cell is a 0.01° geographic chunk;
 * only visited chunks are stored, so the whole planet is never preallocated.
 */
internal data class WorldChunkRun(
    val latitudeBand: Int,
    val startLongitudeBand: Int,
    val endLongitudeBand: Int
)

internal object GlobalExploration {
    const val DEFAULT_REVEAL_RADIUS_METERS = 1_500.0
    private const val CELL_EDGE_ALLOWANCE_METERS = 800.0

    fun isExplored(chunks: Set<WorldChunkAddress>, point: WorldGeoPoint): Boolean =
        WorldChunkAddress.from(point) in chunks

    /**
     * Reveals chunks whose centres fall within the reveal radius plus half a
     * chunk diagonal. The allowance ensures the player's own cell is revealed.
     */
    fun reveal(
        explored: Set<WorldChunkAddress>,
        center: WorldGeoPoint,
        radiusMeters: Double = DEFAULT_REVEAL_RADIUS_METERS
    ): Set<WorldChunkAddress> {
        require(radiusMeters.isFinite() && radiusMeters >= 0.0) {
            "Reveal radius must be a finite non-negative distance"
        }
        if (radiusMeters > 100_000.0) {
            throw IllegalArgumentException("A single reveal radius cannot exceed 100 km")
        }

        val searchRadius = radiusMeters + CELL_EDGE_ALLOWANCE_METERS
        val latitudeDelta = Math.toDegrees(searchRadius / GlobalWorldGeometry.EARTH_MEAN_RADIUS_METERS)
        val minLatitude = max(-90.0, center.latitude - latitudeDelta)
        val maxLatitude = min(90.0, center.latitude + latitudeDelta)
        val minBand = floor((minLatitude + 90.0) / WorldChunkAddress.DEGREES_PER_CHUNK)
            .toInt().coerceIn(0, WorldChunkAddress.LATITUDE_BANDS - 1)
        val maxBand = floor((maxLatitude + 90.0) / WorldChunkAddress.DEGREES_PER_CHUNK)
            .toInt().coerceIn(0, WorldChunkAddress.LATITUDE_BANDS - 1)

        val cosine = abs(cos(Math.toRadians(center.latitude)))
        val longitudeDelta = if (cosine < 1e-9) 180.0 else min(
            180.0,
            Math.toDegrees(searchRadius / (GlobalWorldGeometry.EARTH_MEAN_RADIUS_METERS * cosine))
        )
        val allLongitudes = longitudeDelta >= 180.0
        val longitudeSteps = if (allLongitudes) {
            WorldChunkAddress.LONGITUDE_BANDS / 2
        } else {
            ceil(longitudeDelta / WorldChunkAddress.DEGREES_PER_CHUNK).toInt() + 1
        }
        val centerAddress = WorldChunkAddress.from(center)
        val result = explored.toMutableSet()

        for (latitudeBand in minBand..maxBand) {
            if (allLongitudes) {
                for (longitudeBand in 0 until WorldChunkAddress.LONGITUDE_BANDS) {
                    addIfWithin(result, latitudeBand, longitudeBand, center, searchRadius)
                }
            } else {
                for (offset in -longitudeSteps..longitudeSteps) {
                    val address = WorldChunkAddress.wrapped(
                        latitudeBand,
                        centerAddress.longitudeBand + offset
                    )
                    addIfWithin(result, address.latitudeBand, address.longitudeBand, center, searchRadius)
                }
            }
        }
        result += centerAddress
        return result
    }

    private fun addIfWithin(
        result: MutableSet<WorldChunkAddress>,
        latitudeBand: Int,
        longitudeBand: Int,
        center: WorldGeoPoint,
        searchRadius: Double
    ) {
        val point = WorldGeoPoint(
            (latitudeBand + 0.5) * WorldChunkAddress.DEGREES_PER_CHUNK - 90.0,
            (longitudeBand + 0.5) * WorldChunkAddress.DEGREES_PER_CHUNK - 180.0
        )
        if (GlobalWorldGeometry.distanceMeters(center, point) <= searchRadius) {
            result += WorldChunkAddress(latitudeBand, longitudeBand)
        }
    }

    /**
     * Converts sparse explored cells into horizontal runs for map rendering.
     * The result is deterministic and can be memoized until the explored set changes.
     */
    fun fogRuns(chunks: Set<WorldChunkAddress>): List<WorldChunkRun> {
        if (chunks.isEmpty()) return emptyList()
        val runs = ArrayList<WorldChunkRun>()
        chunks.groupBy { it.latitudeBand }.toSortedMap().forEach { (latitudeBand, row) ->
            val longitudes = row.asSequence().map { it.longitudeBand }.distinct().sorted().toList()
            if (longitudes.isEmpty()) return@forEach
            var start = longitudes.first()
            var end = start
            longitudes.drop(1).forEach { longitude ->
                if (longitude == end + 1) {
                    end = longitude
                } else {
                    runs += WorldChunkRun(latitudeBand, start, end)
                    start = longitude
                    end = longitude
                }
            }
            runs += WorldChunkRun(latitudeBand, start, end)
        }
        return runs
    }


    /**
     * Selects only runs intersecting the visible geographic chunk rectangle.
     * Runs are latitude-sorted, so binary search skips all rows north of the
     * viewport before scanning the small visible latitude window.
     */
    fun visibleFogRuns(
        runs: List<WorldChunkRun>,
        minLatitudeBand: Int,
        maxLatitudeBand: Int,
        minLongitudeBand: Int,
        maxLongitudeBand: Int
    ): List<WorldChunkRun> {
        if (runs.isEmpty() || minLatitudeBand > maxLatitudeBand ||
            minLongitudeBand > maxLongitudeBand
        ) return emptyList()
        val firstLatitude = minLatitudeBand.coerceIn(0, WorldChunkAddress.LATITUDE_BANDS - 1)
        val lastLatitude = maxLatitudeBand.coerceIn(0, WorldChunkAddress.LATITUDE_BANDS - 1)
        val firstLongitude = minLongitudeBand.coerceIn(0, WorldChunkAddress.LONGITUDE_BANDS - 1)
        val lastLongitude = maxLongitudeBand.coerceIn(0, WorldChunkAddress.LONGITUDE_BANDS - 1)
        if (firstLatitude > lastLatitude || firstLongitude > lastLongitude) return emptyList()

        var low = 0
        var high = runs.size
        while (low < high) {
            val middle = (low + high) ushr 1
            if (runs[middle].latitudeBand < firstLatitude) low = middle + 1 else high = middle
        }

        val visible = ArrayList<WorldChunkRun>()
        var index = low
        while (index < runs.size && runs[index].latitudeBand <= lastLatitude) {
            val run = runs[index]
            if (run.endLongitudeBand >= firstLongitude &&
                run.startLongitudeBand <= lastLongitude
            ) {
                visible += run.copy(
                    startLongitudeBand = max(run.startLongitudeBand, firstLongitude),
                    endLongitudeBand = min(run.endLongitudeBand, lastLongitude)
                )
            }
            index++
        }
        return visible
    }

    /** Stable compact representation for persistence; malformed entries are ignored on load. */
    fun encode(chunks: Set<WorldChunkAddress>): String =
        chunks.asSequence()
            .sortedWith(compareBy<WorldChunkAddress> { it.latitudeBand }.thenBy { it.longitudeBand })
            .joinToString(",") { "${it.latitudeBand}:${it.longitudeBand}" }

    fun decode(encoded: String): Set<WorldChunkAddress> {
        if (encoded.isBlank()) return emptySet()
        return encoded.split(',')
            .mapNotNull { token ->
                val parts = token.split(':')
                if (parts.size != 2) return@mapNotNull null
                val latitude = parts[0].toIntOrNull() ?: return@mapNotNull null
                val longitude = parts[1].toIntOrNull() ?: return@mapNotNull null
                if (latitude !in 0 until WorldChunkAddress.LATITUDE_BANDS ||
                    longitude !in 0 until WorldChunkAddress.LONGITUDE_BANDS
                ) return@mapNotNull null
                WorldChunkAddress(latitude, longitude)
            }.toSet()
    }
}
