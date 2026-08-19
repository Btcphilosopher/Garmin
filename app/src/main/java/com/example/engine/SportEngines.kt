package com.example.engine

import com.example.data.model.ActivityEntity
import com.example.data.model.SportType
import com.example.data.model.TelemetrySampleEntity
import kotlin.math.pow

object RunningEngine {
    /**
     * Grade Adjusted Pace (GAP): adjusts flat pace based on incline/decline grade %.
     * Minetti equation approximation.
     */
    fun calculateGradeAdjustedPaceSeconds(paceSecondsPerKm: Float, gradePct: Float): Float {
        if (paceSecondsPerKm <= 0) return 0f
        // Cost factor for grade
        val g = gradePct / 100.0f
        val costFactor = 1.0f + 0.035f * gradePct + 0.0006f * (gradePct * gradePct)
        val adjustedPace = paceSecondsPerKm / costFactor.coerceAtLeast(0.4f)
        return adjustedPace.coerceAtLeast(120f) // min 2:00 /km
    }

    /**
     * Stride length in meters given speed in m/s and cadence in steps per minute (spm).
     */
    fun calculateStrideLengthMeters(speedMps: Float, cadenceSpm: Int): Float {
        if (cadenceSpm <= 0) return 0f
        // Cadence in SPM is steps per minute (both feet). Step frequency per second = cadenceSpm / 60
        val stepsPerSec = cadenceSpm / 60.0f
        val strideLength = speedMps / stepsPerSec
        return strideLength
    }
}

object CyclingEngine {
    /**
     * Normalized Power (NP): 30-second rolling average 4th power algorithm.
     */
    fun calculateNormalizedPower(powerWattsList: List<Int>): Int {
        if (powerWattsList.isEmpty()) return 0
        if (powerWattsList.size < 30) return powerWattsList.average().toInt()

        val rolling30sAvgs = mutableListOf<Double>()
        for (i in 29 until powerWattsList.size) {
            val windowAvg = powerWattsList.subList(i - 29, i + 1).average()
            rolling30sAvgs.add(windowAvg.pow(4))
        }
        val mean4thPower = rolling30sAvgs.average()
        val np = mean4thPower.pow(0.25)
        return np.toInt()
    }

    /**
     * Intensity Factor (IF) = Normalized Power / Functional Threshold Power (FTP)
     */
    fun calculateIntensityFactor(normalizedPower: Int, ftpWatts: Int = 250): Float {
        if (ftpWatts <= 0) return 0f
        return (normalizedPower.toFloat() / ftpWatts).coerceAtMost(2.0f)
    }

    /**
     * Training Stress Score (TSS) = (durationSeconds * NP * IF) / (FTP * 3600) * 100
     */
    fun calculateTss(durationSeconds: Long, normalizedPower: Int, ftpWatts: Int = 250): Float {
        val ifScore = calculateIntensityFactor(normalizedPower, ftpWatts)
        val tss = (durationSeconds * normalizedPower * ifScore) / (ftpWatts * 3600.0f) * 100.0f
        return tss
    }
}

object SwimmingEngine {
    /**
     * SWOLF = Time in seconds to complete pool length + stroke count for that length.
     */
    fun calculateSwolf(timeSecondsPerLength: Int, strokeCount: Int): Int {
        return timeSecondsPerLength + strokeCount
    }
}

object ElevationEngine {
    /**
     * Vertical Ascent Velocity (VAM): meters climbed per hour (m/h).
     */
    fun calculateVamMetersPerHour(ascentMeters: Float, durationSeconds: Long): Float {
        if (durationSeconds <= 0) return 0f
        val durationHours = durationSeconds / 3600.0f
        return ascentMeters / durationHours
    }

    /**
     * Grade percentage: (Elevation Gain / Distance) * 100
     */
    fun calculateGradePct(elevationGainMeters: Float, distanceMeters: Float): Float {
        if (distanceMeters <= 0) return 0f
        return (elevationGainMeters / distanceMeters) * 100.0f
    }
}

enum class NavigationTurn(val description: String, val iconName: String) {
    STRAIGHT("Continue straight on trail", "arrow_upward"),
    SLIGHT_LEFT("Slight left in 150m", "turn_slight_left"),
    TURN_LEFT("Turn left onto Ridge Path", "turn_left"),
    SHARP_LEFT("Sharp left uphill trail", "turn_sharp_left"),
    SLIGHT_RIGHT("Slight right onto fire road", "turn_slight_right"),
    TURN_RIGHT("Turn right at junction", "turn_right"),
    SHARP_RIGHT("Sharp right hairpin turn", "turn_sharp_right"),
    U_TURN("U-turn back to course", "u_turn_left"),
    WAYPOINT_REACHED("Waypoint Reached: Alpine Summit", "flag")
}

data class NavigationInstruction(
    val turn: NavigationTurn,
    val distanceToTurnMeters: Float,
    val roadName: String,
    val elevationAtTurnMeters: Float
)

object NavigationEngine {
    fun getInstructionsForRoute(distanceCoveredMeters: Float, totalRouteDistance: Float): NavigationInstruction {
        val progressPct = if (totalRouteDistance > 0) distanceCoveredMeters / totalRouteDistance else 0f
        val distRemaining = (totalRouteDistance - distanceCoveredMeters).coerceAtLeast(0f)

        return when {
            progressPct < 0.15f -> NavigationInstruction(NavigationTurn.SLIGHT_RIGHT, 180f, "Pine Ridge Trailhead", 240f)
            progressPct < 0.35f -> NavigationInstruction(NavigationTurn.TURN_LEFT, 120f, "Summit Ridge Ascent", 410f)
            progressPct < 0.60f -> NavigationInstruction(NavigationTurn.SHARP_RIGHT, 90f, "High Pass Singletrack", 680f)
            progressPct < 0.85f -> NavigationInstruction(NavigationTurn.SLIGHT_LEFT, 250f, "Forest Fire Descent", 520f)
            else -> NavigationInstruction(NavigationTurn.WAYPOINT_REACHED, distRemaining, "Finish Line", 260f)
        }
    }
}
