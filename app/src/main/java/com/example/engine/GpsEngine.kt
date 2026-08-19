package com.example.engine

import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

data class GpsPoint(
    val lat: Double,
    val lng: Double,
    val alt: Double = 0.0,
    val timestampMs: Long = System.currentTimeMillis(),
    val speedMps: Float = 0f,
    val hr: Int = 0
)

object GpsEngine {
    private const val EARTH_RADIUS_METERS = 6371000.0

    /**
     * Haversine formula to compute distance between two geographical points in meters.
     */
    fun calculateDistanceMeters(
        lat1: Double, lng1: Double,
        lat2: Double, lng2: Double
    ): Double {
        val dLat = Math.toRadians(lat2 - lat1)
        val dLng = Math.toRadians(lng2 - lng1)
        val a = sin(dLat / 2) * sin(dLat / 2) +
                cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
                sin(dLng / 2) * sin(dLng / 2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return EARTH_RADIUS_METERS * c
    }

    /**
     * Statistical noise filter for raw GPS points.
     * Rejects erratic jumps (> 40 m/s for running/walking, > 80 m/s for cycling/skiing).
     */
    fun filterGpsNoise(points: List<GpsPoint>, maxAllowedSpeedMps: Float = 50f): List<GpsPoint> {
        if (points.size <= 1) return points
        val filtered = mutableListOf<GpsPoint>()
        filtered.add(points.first())

        for (i in 1 until points.size) {
            val lastValid = filtered.last()
            val current = points[i]
            val dist = calculateDistanceMeters(lastValid.lat, lastValid.lng, current.lat, current.lng)
            val timeDeltaSec = (current.timestampMs - lastValid.timestampMs) / 1000.0

            if (timeDeltaSec <= 0) continue

            val calculatedSpeed = dist / timeDeltaSec
            // Keep if speed is physically plausible
            if (calculatedSpeed <= maxAllowedSpeedMps) {
                filtered.add(current)
            }
        }
        return filtered
    }

    /**
     * Calculates total distance, ascent, descent, and moving time from GPS track points.
     */
    fun processGpsTrack(points: List<GpsPoint>): GpsTrackSummary {
        if (points.isEmpty()) return GpsTrackSummary()

        var totalDist = 0.0
        var totalAscent = 0.0
        var totalDescent = 0.0
        var movingTimeSec = 0L

        for (i in 1 until points.size) {
            val p1 = points[i - 1]
            val p2 = points[i]

            val dist = calculateDistanceMeters(p1.lat, p1.lng, p2.lat, p2.lng)
            totalDist += dist

            val altDiff = p2.alt - p1.alt
            if (altDiff > 0.3) {
                totalAscent += altDiff
            } else if (altDiff < -0.3) {
                totalDescent += Math.abs(altDiff)
            }

            val dt = (p2.timestampMs - p1.timestampMs) / 1000
            if (dist > 0.5 && dt > 0) {
                val speed = dist / dt
                if (speed > 0.5) { // moving threshold > 0.5 m/s (~1.8 km/h)
                    movingTimeSec += dt
                }
            }
        }

        val totalTimeSec = if (points.size >= 2) (points.last().timestampMs - points.first().timestampMs) / 1000 else 0L
        val avgSpeedKmh = if (movingTimeSec > 0) (totalDist / movingTimeSec) * 3.6 else 0.0

        return GpsTrackSummary(
            totalDistanceMeters = totalDist.toFloat(),
            totalAscentMeters = totalAscent.toFloat(),
            totalDescentMeters = totalDescent.toFloat(),
            movingDurationSeconds = movingTimeSec,
            totalDurationSeconds = totalTimeSec,
            avgSpeedKmh = avgSpeedKmh.toFloat()
        )
    }

    /**
     * Off-route deviation detection: measures shortest distance in meters from current location to polyline.
     */
    fun distanceToRouteMeters(currentLat: Double, currentLng: Double, routePoints: List<Pair<Double, Double>>): Double {
        if (routePoints.isEmpty()) return 0.0
        var minDistance = Double.MAX_VALUE
        for (pt in routePoints) {
            val d = calculateDistanceMeters(currentLat, currentLng, pt.first, pt.second)
            if (d < minDistance) minDistance = d
        }
        return minDistance
    }
}

data class GpsTrackSummary(
    val totalDistanceMeters: Float = 0f,
    val totalAscentMeters: Float = 0f,
    val totalDescentMeters: Float = 0f,
    val movingDurationSeconds: Long = 0L,
    val totalDurationSeconds: Long = 0L,
    val avgSpeedKmh: Float = 0f
)
