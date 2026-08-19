package com.example.engine

import com.example.data.model.AthleteProfileEntity
import kotlin.math.exp

data class HeartRateZoneInfo(
    val zoneNumber: Int,
    val name: String,
    val minHr: Int,
    val maxHr: Int,
    val description: String
)

object PhysiologyEngine {

    /**
     * Calculates 5 Heart Rate Zones based on Max HR and Resting HR (Karvonen method or standard % HRmax).
     */
    fun calculateHrZones(profile: AthleteProfileEntity): List<HeartRateZoneInfo> {
        val maxHr = profile.maxHeartRate
        val restHr = profile.restingHeartRate
        val hrr = (maxHr - restHr).coerceAtLeast(40)

        val z1Min = restHr + (hrr * 0.50).toInt()
        val z1Max = restHr + (hrr * 0.60).toInt()
        val z2Max = restHr + (hrr * 0.70).toInt()
        val z3Max = restHr + (hrr * 0.80).toInt()
        val z4Max = restHr + (hrr * 0.90).toInt()
        val z5Max = maxHr

        return listOf(
            HeartRateZoneInfo(1, "Zone 1 — Recovery", z1Min, z1Max, "Easy pace, active recovery & warm-up"),
            HeartRateZoneInfo(2, "Zone 2 — Aerobic Base", z1Max + 1, z2Max, "Endurance building, fat burning base pace"),
            HeartRateZoneInfo(3, "Zone 3 — Tempo", z2Max + 1, z3Max, "Aerobic endurance, steady effort"),
            HeartRateZoneInfo(4, "Zone 4 — Threshold", z3Max + 1, z4Max, "Lactate threshold, hard sustainable effort"),
            HeartRateZoneInfo(5, "Zone 5 — Anaeobic / Max", z4Max + 1, z5Max, "Maximum exertion, short intervals")
        )
    }

    /**
     * Determines which zone a specific heart rate falls into.
     */
    fun getZoneForHr(hr: Int, profile: AthleteProfileEntity): Int {
        val zones = calculateHrZones(profile)
        for (z in zones) {
            if (hr <= z.maxHr) return z.zoneNumber
        }
        return 5
    }

    /**
     * Calculates TRIMP (Training Impulse) score for a workout session based on HR and duration.
     * TRIMP = Duration(min) * ΔHR * e^(1.92 * ΔHR)
     */
    fun calculateTrimp(durationSeconds: Long, avgHr: Int, profile: AthleteProfileEntity): Float {
        if (durationSeconds <= 0 || avgHr <= profile.restingHeartRate) return 0f
        val durationMin = durationSeconds / 60.0f
        val hrFraction = (avgHr - profile.restingHeartRate).toFloat() / (profile.maxHeartRate - profile.restingHeartRate).coerceAtLeast(1)
        val clampedHrFraction = hrFraction.coerceIn(0.1f, 1.0f)

        // Gender weighted factor (1.92 for male/default)
        val trimp = durationMin * clampedHrFraction * exp(1.92 * clampedHrFraction)
        return trimp.toFloat()
    }

    /**
     * Estimates VO2 Max from running pace and average heart rate.
     */
    fun estimateRunningVo2Max(avgSpeedMps: Float, avgHr: Int, profile: AthleteProfileEntity): Int {
        if (avgSpeedMps < 1.5f || avgHr < 100) return profile.vo2Max
        val speedMpm = avgSpeedMps * 60.0f // meters per minute
        // Oxygen cost equation for running: VO2 = 0.2 * speed + 3.5
        val vo2Submax = 0.2f * speedMpm + 3.5f
        val hrPercent = avgHr.toFloat() / profile.maxHeartRate
        val vo2MaxEstimate = (vo2Submax / hrPercent).toInt().coerceIn(30, 85)
        return vo2MaxEstimate
    }

    /**
     * Estimates required recovery time in hours after an activity.
     */
    fun calculateRecoveryHours(trimpLoad: Float, hrvMs: Int = 55): Int {
        val baseHours = when {
            trimpLoad < 30f -> 6
            trimpLoad < 70f -> 12
            trimpLoad < 120f -> 24
            trimpLoad < 200f -> 36
            else -> 48
        }
        // Higher HRV reduces needed recovery time
        val hrvModifier = if (hrvMs > 65) 0.85f else if (hrvMs < 40) 1.25f else 1.0f
        return (baseHours * hrvModifier).toInt().coerceIn(4, 72)
    }

    /**
     * Calculates Body Battery level (0-100%) based on sleep score, stress level, and recent load.
     */
    fun calculateBodyBattery(sleepQuality: Int, stressLevel: Int, lastTrimp: Float): Int {
        val recharge = (sleepQuality * 0.7f).toInt()
        val drain = (stressLevel * 0.4f + lastTrimp * 0.2f).toInt()
        val battery = (50 + recharge - drain).coerceIn(10, 100)
        return battery
    }
}
