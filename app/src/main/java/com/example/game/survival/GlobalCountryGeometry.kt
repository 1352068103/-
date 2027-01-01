package com.example.game.survival

import kotlin.math.abs
import kotlin.math.round

/**
 * Point-in-country test for Natural Earth outer rings.
 * Ring longitudes are unwrapped around the query point so islands near the
 * antimeridian (for example Fiji) remain selectable from either map edge.
 */
internal object GlobalCountryGeometry {
    /** A polygon contains a point only when it is inside the outer ring and outside every hole. */
    fun containsPolygon(
        point: WorldGeoPoint,
        outerRing: List<Pair<Double, Double>>,
        holeRings: List<List<Pair<Double, Double>>> = emptyList()
    ): Boolean = contains(point, outerRing) && holeRings.none { hole -> contains(point, hole) }

    fun contains(point: WorldGeoPoint, ring: List<Pair<Double, Double>>): Boolean {
        if (ring.size < 3) return false
        val latitude = point.latitude
        var inside = false
        for (index in ring.indices) {
            val nextIndex = (index + 1) % ring.size
            val firstLongitude = relativeLongitude(point.longitude, ring[index].first)
            val secondLongitude = relativeLongitude(point.longitude, ring[nextIndex].first)
            val firstLatitude = ring[index].second
            val secondLatitude = ring[nextIndex].second

            val cross = (secondLongitude - firstLongitude) * (latitude - firstLatitude) -
                (secondLatitude - firstLatitude) * (0.0 - firstLongitude)
            if (abs(cross) < 1e-9 &&
                0.0 >= minOf(firstLongitude, secondLongitude) - 1e-9 &&
                0.0 <= maxOf(firstLongitude, secondLongitude) + 1e-9 &&
                latitude >= minOf(firstLatitude, secondLatitude) - 1e-9 &&
                latitude <= maxOf(firstLatitude, secondLatitude) + 1e-9
            ) return true

            if ((firstLatitude > latitude) != (secondLatitude > latitude)) {
                val crossingLongitude = firstLongitude +
                    (latitude - firstLatitude) * (secondLongitude - firstLongitude) /
                    (secondLatitude - firstLatitude)
                if (crossingLongitude > 0.0) inside = !inside
            }
        }
        return inside
    }

    private fun relativeLongitude(origin: Double, longitude: Double): Double {
        var delta = longitude - origin
        while (delta > 180.0) delta -= 360.0
        while (delta < -180.0) delta += 360.0
        return delta
    }
    
    /** Unwrap a ring so adjacent vertices follow the shortest longitude interval. */
    fun unwrapRing(ring: List<Pair<Double, Double>>): List<Pair<Double, Double>> {
        if (ring.isEmpty()) return emptyList()
        val unwrapped = ArrayList<Pair<Double, Double>>(ring.size)
        var previousLongitude = ring.first().first
        unwrapped += ring.first()
        ring.drop(1).forEach { point ->
            var longitude = point.first
            while (longitude - previousLongitude > 180.0) longitude -= 360.0
            while (longitude - previousLongitude < -180.0) longitude += 360.0
            unwrapped += longitude to point.second
            previousLongitude = longitude
        }
        return unwrapped
    }

    /** Shift an unwrapped inner ring onto the same 360-degree world copy as its outer ring. */
    fun alignRingTo(
        referenceRing: List<Pair<Double, Double>>,
        ring: List<Pair<Double, Double>>
    ): List<Pair<Double, Double>> {
        if (referenceRing.isEmpty() || ring.isEmpty()) return ring
        val referenceCenter = (referenceRing.minOf { it.first } + referenceRing.maxOf { it.first }) / 2.0
        val ringCenter = (ring.minOf { it.first } + ring.maxOf { it.first }) / 2.0
        val shift = 360.0 * round((referenceCenter - ringCenter) / 360.0)
        return ring.map { (longitude, latitude) -> longitude + shift to latitude }
    }
}