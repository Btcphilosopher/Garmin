package com.example.engine

import com.example.data.model.SportType
import com.example.data.model.TelemetrySampleEntity
import kotlin.math.cos
import kotlin.math.sin

data class LiveSimulationState(
    val sportType: SportType,
    val durationSeconds: Long = 0,
    val distanceMeters: Float = 0f,
    val currentPaceSecondsPerKm: Float = 312f, // 5:12 /km
    val currentSpeedKmh: Float = 11.5f,
    val currentHeartRate: Int = 148,
    val currentCadenceRpm: Int = 168,
    val currentPowerWatts: Int = 245,
    val totalAscentMeters: Float = 82f,
    val totalDescentMeters: Float = 14f,
    val currentGradePct: Float = 2.4f,
    val currentLatitude: Double = 37.7749,
    val currentLongitude: Double = -122.4194,
    val currentAltitudeMeters: Double = 240.0,
    val currentZoneNumber: Int = 3,
    val caloriesBurned: Int = 285,
    val isPaused: Boolean = false,
    val lapCount: Int = 1,
    val currentLapDistanceMeters: Float = 420f,
    val currentLapDurationSeconds: Long = 130
)

object SimulationEngine {
    // Base GPS anchor point (e.g. Alpine Trail San Francisco / Yosemite Yosemite Valley Loop)
    private const val BASE_LAT = 37.7749
    private const val BASE_LNG = -122.4194

    fun generateNextTick(
        currentState: LiveSimulationState,
        activityId: Long
    ): Pair<LiveSimulationState, TelemetrySampleEntity> {
        val dt = 1L // 1 second tick
        val newDuration = currentState.durationSeconds + dt
        val newLapDuration = currentState.currentLapDurationSeconds + dt

        // Speed fluctuation based on sport
        val (baseSpeedMps, baseHr, baseCadence, baseWatts) = when (currentState.sportType) {
            SportType.RUN -> Quadruple(3.2f, 148, 168, 240)
            SportType.CYCLE -> Quadruple(7.5f, 152, 88, 210)
            SportType.SWIM -> Quadruple(1.2f, 135, 34, 0)
            SportType.HIKE -> Quadruple(1.4f, 122, 110, 160)
            SportType.WALK -> Quadruple(1.3f, 105, 102, 0)
            SportType.SKI -> Quadruple(8.5f, 158, 0, 0)
            else -> Quadruple(2.5f, 130, 140, 180)
        }

        // Add subtle sinusoidal terrain variation
        val timeFactor = newDuration.toDouble() / 100.0
        val speedVariation = (sin(timeFactor * 0.5) * 0.3).toFloat()
        val currentSpeedMps = (baseSpeedMps + speedVariation).coerceAtLeast(0.5f)

        val deltaDistance = currentSpeedMps * dt
        val newDistance = currentState.distanceMeters + deltaDistance
        val newLapDistance = currentState.currentLapDistanceMeters + deltaDistance

        // Pace = seconds per kilometer
        val currentPace = if (currentSpeedMps > 0) (1000.0f / currentSpeedMps) else 0f
        val currentKmh = currentSpeedMps * 3.6f

        // Terrain slope & elevation
        val gradePct = (sin(timeFactor * 0.8) * 4.5).toFloat()
        val altChange = (deltaDistance * (gradePct / 100.0)).toDouble()
        val newAltitude = (currentState.currentAltitudeMeters + altChange).coerceIn(50.0, 3000.0)

        var newAscent = currentState.totalAscentMeters
        var newDescent = currentState.totalDescentMeters
        if (altChange > 0) newAscent += altChange.toFloat() else newDescent += Math.abs(altChange).toFloat()

        // Heart rate variation with slope
        val hrSlopeBonus = (gradePct * 2.5f).toInt()
        val newHr = (baseHr + hrSlopeBonus + (cos(timeFactor) * 3).toInt()).coerceIn(60, 195)
        val zoneNumber = when {
            newHr < 130 -> 1
            newHr < 148 -> 2
            newHr < 162 -> 3
            newHr < 176 -> 4
            else -> 5
        }

        // Cadence & Power
        val newCadence = (baseCadence + (sin(timeFactor * 2) * 4).toInt()).coerceAtLeast(0)
        val newPower = (baseWatts + (gradePct * 15f).toInt()).coerceAtLeast(0)

        // Simulating circular track path
        val radius = 0.008 // ~800m loop radius
        val angle = newDuration.toDouble() * 0.002
        val newLat = BASE_LAT + radius * sin(angle)
        val newLng = BASE_LNG + radius * cos(angle)

        // Calories burned ~0.018 * distance in meters
        val newCalories = (newDistance * 0.065f).toInt()

        val nextState = currentState.copy(
            durationSeconds = newDuration,
            distanceMeters = newDistance,
            currentPaceSecondsPerKm = currentPace,
            currentSpeedKmh = currentKmh,
            currentHeartRate = newHr,
            currentCadenceRpm = newCadence,
            currentPowerWatts = newPower,
            totalAscentMeters = newAscent,
            totalDescentMeters = newDescent,
            currentGradePct = gradePct,
            currentLatitude = newLat,
            currentLongitude = newLng,
            currentAltitudeMeters = newAltitude,
            currentZoneNumber = zoneNumber,
            caloriesBurned = newCalories,
            currentLapDurationSeconds = newLapDuration,
            currentLapDistanceMeters = newLapDistance
        )

        val telemetrySample = TelemetrySampleEntity(
            activityId = activityId,
            timestampMs = System.currentTimeMillis(),
            latitude = newLat,
            longitude = newLng,
            altitudeMeters = newAltitude,
            speedMps = currentSpeedMps,
            heartRate = newHr,
            cadenceRpm = newCadence,
            powerWatts = newPower,
            distanceMeters = newDistance,
            verticalSpeedMps = (altChange / dt).toFloat()
        )

        return Pair(nextState, telemetrySample)
    }
}

private data class Quadruple<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
