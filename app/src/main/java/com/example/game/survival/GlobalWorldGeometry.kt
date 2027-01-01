package com.example.game.survival

import kotlin.math.*

/**
 * Geographic coordinates for the persistent, planet-scale survival world.
 *
 * Positions are stored as WGS84-style latitude/longitude degrees. Distances and
 * movement use a spherical geodesic in metres, so 1 game metre represents
 * approximately 1 real-world surface metre. Longitude wraps at the antimeridian.
 */
internal data class WorldGeoPoint(
    val latitude: Double,
    val longitude: Double
) {
    init {
        require(latitude in -90.0..90.0) { "Latitude must be between -90 and 90 degrees" }
        require(longitude in -180.0..180.0) { "Longitude must be between -180 and 180 degrees" }
    }
}

internal data class WorldChunkAddress(val latitudeBand: Int, val longitudeBand: Int) {
    companion object {
        const val DEGREES_PER_CHUNK = 0.01
        const val LATITUDE_BANDS = 18_000
        const val LONGITUDE_BANDS = 36_000

        fun from(point: WorldGeoPoint): WorldChunkAddress {
            val lat = floor((point.latitude + 90.0) / DEGREES_PER_CHUNK).toInt()
                .coerceIn(0, LATITUDE_BANDS - 1)
            val lon = floor((point.longitude + 180.0) / DEGREES_PER_CHUNK).toInt()
                .coerceIn(0, LONGITUDE_BANDS - 1)
            return WorldChunkAddress(lat, lon)
        }

        fun wrapped(latitudeBand: Int, longitudeBand: Int): WorldChunkAddress =
            WorldChunkAddress(
                latitudeBand.coerceIn(0, LATITUDE_BANDS - 1),
                ((longitudeBand % LONGITUDE_BANDS) + LONGITUDE_BANDS) % LONGITUDE_BANDS
            )
    }
}

internal object GlobalWorldGeometry {
    const val EARTH_MEAN_RADIUS_METERS = 6_371_008.8
    const val EARTH_EQUATORIAL_CIRCUMFERENCE_METERS = 40_075_016.686

    fun distanceMeters(from: WorldGeoPoint, to: WorldGeoPoint): Double {
        val lat1 = Math.toRadians(from.latitude)
        val lat2 = Math.toRadians(to.latitude)
        val dLat = lat2 - lat1
        val dLon = Math.toRadians(shortestLongitudeDelta(from.longitude, to.longitude))
        val a = sin(dLat / 2).pow(2) + cos(lat1) * cos(lat2) * sin(dLon / 2).pow(2)
        return 2.0 * EARTH_MEAN_RADIUS_METERS * asin(sqrt(a.coerceIn(0.0, 1.0)))
    }

    /** Move along a great-circle bearing by a real-world distance in metres. */
    fun moveMeters(start: WorldGeoPoint, eastMeters: Double, northMeters: Double): WorldGeoPoint {
        val distance = hypot(eastMeters, northMeters)
        if (distance == 0.0) return start
        val bearing = atan2(eastMeters, northMeters)
        val angularDistance = distance / EARTH_MEAN_RADIUS_METERS
        val lat1 = Math.toRadians(start.latitude)
        val lon1 = Math.toRadians(start.longitude)
        val lat2 = asin(
            sin(lat1) * cos(angularDistance) +
                cos(lat1) * sin(angularDistance) * cos(bearing)
        )
        val lon2 = lon1 + atan2(
            sin(bearing) * sin(angularDistance) * cos(lat1),
            cos(angularDistance) - sin(lat1) * sin(lat2)
        )
        return WorldGeoPoint(
            Math.toDegrees(lat2).coerceIn(-90.0, 90.0),
            normalizeLongitude(Math.toDegrees(lon2))
        )
    }

    /** Move toward a destination along the shortest great-circle path, capped by real metres. */
    fun moveToward(
        start: WorldGeoPoint,
        destination: WorldGeoPoint,
        maxDistanceMeters: Double
    ): WorldGeoPoint {
        require(maxDistanceMeters >= 0.0) { "Travel distance cannot be negative" }
        val remaining = distanceMeters(start, destination)
        if (remaining <= maxDistanceMeters || remaining < 0.001) return destination
        if (maxDistanceMeters == 0.0) return start

        val lat1 = Math.toRadians(start.latitude)
        val lat2 = Math.toRadians(destination.latitude)
        val deltaLongitude = Math.toRadians(shortestLongitudeDelta(start.longitude, destination.longitude))
        val bearing = atan2(
            sin(deltaLongitude) * cos(lat2),
            cos(lat1) * sin(lat2) - sin(lat1) * cos(lat2) * cos(deltaLongitude)
        )
        return moveMeters(
            start,
            eastMeters = sin(bearing) * maxDistanceMeters,
            northMeters = cos(bearing) * maxDistanceMeters
        )
    }

    fun normalizeLongitude(longitude: Double): Double {
        val wrapped = ((longitude + 180.0) % 360.0 + 360.0) % 360.0 - 180.0
        return if (wrapped == -180.0 && longitude > 0.0) 180.0 else wrapped
    }

    private fun shortestLongitudeDelta(from: Double, to: Double): Double =
        normalizeLongitude(to - from)
}

/** Converts the 2:1 equirectangular overview viewport to geographic coordinates. */
internal object GlobalMapProjection {
    fun screenToGeo(
        screenX: Double, screenY: Double,
        viewportWidth: Double, viewportHeight: Double,
        zoom: Double = 1.0, panX: Double = 0.0, panY: Double = 0.0
    ): WorldGeoPoint? {
        if (viewportWidth <= 0.0 || viewportHeight <= 0.0 || zoom <= 0.0) return null
        val worldWidth = min(viewportWidth, viewportHeight * 2.0)
        val worldHeight = worldWidth / 2.0
        val worldLeft = (viewportWidth - worldWidth) / 2.0
        val worldTop = (viewportHeight - worldHeight) / 2.0
        val localX = (screenX - worldLeft - panX) / zoom
        val localY = (screenY - worldTop - panY) / zoom
        if (localX !in 0.0..worldWidth || localY !in 0.0..worldHeight) return null
        val longitude = localX / worldWidth * 360.0 - 180.0
        val latitude = 90.0 - localY / worldHeight * 180.0
        return WorldGeoPoint(latitude.coerceIn(-90.0, 90.0), longitude.coerceIn(-180.0, 180.0))
    }

    fun geoToScreen(
        point: WorldGeoPoint, viewportWidth: Double, viewportHeight: Double,
        zoom: Double = 1.0, panX: Double = 0.0, panY: Double = 0.0
    ): Pair<Double, Double>? {
        if (viewportWidth <= 0.0 || viewportHeight <= 0.0 || zoom <= 0.0) return null
        val worldWidth = min(viewportWidth, viewportHeight * 2.0)
        val worldHeight = worldWidth / 2.0
        val left = (viewportWidth - worldWidth) / 2.0
        val top = (viewportHeight - worldHeight) / 2.0
        return (left + panX + (point.longitude + 180.0) / 360.0 * worldWidth * zoom) to
            (top + panY + (90.0 - point.latitude) / 180.0 * worldHeight * zoom)
    }

    fun clampPan(
        viewportWidth: Double, viewportHeight: Double, zoom: Double, panX: Double, panY: Double
    ): Pair<Double, Double> {
        if (viewportWidth <= 0.0 || viewportHeight <= 0.0 || zoom <= 0.0) return 0.0 to 0.0
        val worldWidth = min(viewportWidth, viewportHeight * 2.0)
        val worldHeight = worldWidth / 2.0
        val left = (viewportWidth - worldWidth) / 2.0
        val top = (viewportHeight - worldHeight) / 2.0
        val minX = min(0.0, viewportWidth - left - worldWidth * zoom)
        val maxX = max(0.0, -left)
        val minY = min(0.0, viewportHeight - top - worldHeight * zoom)
        val maxY = max(0.0, -top)
        return panX.coerceIn(minX, maxX) to panY.coerceIn(minY, maxY)
    }
}
