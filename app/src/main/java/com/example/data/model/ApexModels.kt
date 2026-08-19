package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class SportType(val displayName: String, val defaultIconName: String) {
    RUN("Run", "directions_run"),
    CYCLE("Cycle", "directions_bike"),
    SWIM("Swim", "pool"),
    HIKE("Hike", "hiking"),
    WALK("Walk", "directions_walk"),
    SKI("Ski", "downhill_skiing"),
    ROW("Rowing", "rowing"),
    GYM("Gym Strength", "fitness_center"),
    GOLF("Golf", "sports_golf"),
    OTHER("Other Sport", "sports");

    companion object {
        fun fromString(typeStr: String): SportType {
            return try {
                valueOf(typeStr.uppercase())
            } catch (e: Exception) {
                RUN
            }
        }
    }
}

enum class MapType(val displayName: String) {
    OUTDOOR("Outdoor Vector"),
    SATELLITE("Satellite Hybrid"),
    TERRAIN("Topographic Contour"),
    NIGHT("Tactical Night Mode")
}

enum class WorkoutStatus {
    PLANNED, COMPLETED, MISSED, MODIFIED
}

enum class DeviceType(val displayName: String) {
    WATCH("GPS Sports Watch"),
    BIKE_COMPUTER("Edge Bike Computer"),
    HR_CHEST_STRAP("HRM-Pro Chest Strap"),
    POWER_METER("Rally Dual Power Pedals"),
    FOOT_POD("Running Dynamics Pod"),
    SMART_SCALE("Index Body Composition")
}

@Entity(tableName = "athlete_profile")
data class AthleteProfileEntity(
    @PrimaryKey val id: Int = 1,
    val name: String = "Alex Vance",
    val age: Int = 29,
    val heightCm: Float = 180f,
    val weightKg: Float = 73.5f,
    val maxHeartRate: Int = 192,
    val restingHeartRate: Int = 48,
    val vo2Max: Int = 54,
    val weeklyRunTargetKm: Float = 40.0f,
    val weeklyCycleTargetKm: Float = 100.0f,
    val weeklyWalkTargetKm: Float = 20.0f,
    val primarySport: String = "RUN",
    val zone1HrMax: Int = 130,
    val zone2HrMax: Int = 148,
    val zone3HrMax: Int = 162,
    val zone4HrMax: Int = 176,
    val zone5HrMax: Int = 192
)

@Entity(tableName = "activities")
data class ActivityEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val sportType: String, // SportType name
    val timestamp: Long = System.currentTimeMillis(),
    val durationSeconds: Long,
    val distanceMeters: Float,
    val avgPaceSecondsPerKm: Float,
    val maxPaceSecondsPerKm: Float,
    val avgSpeedKmh: Float,
    val maxSpeedKmh: Float,
    val avgHeartRate: Int,
    val maxHeartRate: Int,
    val avgCadenceRpm: Int,
    val avgPowerWatts: Int,
    val totalAscentMeters: Float,
    val totalDescentMeters: Float,
    val avgGradePct: Float,
    val caloriesBurned: Int,
    val trainingLoadScore: Float, // TRIMP / TSS
    val swolfScore: Int = 0,
    val poolLengthMeters: Int = 25,
    val strokeCount: Int = 0,
    val weatherCondition: String = "Clear, 18°C, Wind 12 km/h NW",
    val notes: String = "",
    val gpxExportReady: Boolean = true
)

@Entity(tableName = "telemetry_samples")
data class TelemetrySampleEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val activityId: Long,
    val timestampMs: Long,
    val latitude: Double,
    val longitude: Double,
    val altitudeMeters: Double,
    val speedMps: Float,
    val heartRate: Int,
    val cadenceRpm: Int,
    val powerWatts: Int,
    val distanceMeters: Float,
    val verticalSpeedMps: Float = 0f
)

@Entity(tableName = "routes")
data class RouteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val sportType: String,
    val distanceMeters: Float,
    val elevationGainMeters: Float,
    val estimatedDurationMinutes: Int,
    val terrainType: String, // Trail, Road, Gravel, Mixed
    val waypointCount: Int,
    val startLat: Double,
    val startLng: Double,
    val waypointsJson: String, // JSON representation of turn points
    val trackPointsJson: String // JSON representation of polyline path
)

@Entity(tableName = "training_sessions")
data class TrainingSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dayOfWeek: String, // MON, TUE, WED, THU, FRI, SAT, SUN
    val workoutTitle: String,
    val sportType: String,
    val targetDistanceKm: Float,
    val targetDurationMinutes: Int,
    val description: String,
    val status: String = WorkoutStatus.PLANNED.name,
    val completedActivityId: Long? = null
)

@Entity(tableName = "health_metrics")
data class HealthMetricsEntity(
    @PrimaryKey val dateTimestamp: Long, // Start of day epoch
    val sleepDurationMinutes: Int,
    val sleepQualityScore: Int, // 0-100
    val deepSleepMinutes: Int,
    val remSleepMinutes: Int,
    val lightSleepMinutes: Int,
    val restingHeartRate: Int,
    val hrvMs: Int, // Heart Rate Variability (ms)
    val stressLevel: Int, // 0-100
    val bodyBatteryPct: Int, // 0-100
    val recoveryPct: Int, // 0-100
    val acuteTrainingLoad: Float, // ATL
    val chronicTrainingLoad: Float, // CTL
    val trainingStressBalance: Float // TSB = CTL - ATL
)

@Entity(tableName = "connected_devices")
data class DeviceEntity(
    @PrimaryKey val deviceId: String,
    val name: String,
    val type: String,
    val batteryPct: Int,
    val firmwareVersion: String,
    val isConnected: Boolean,
    val activeSensors: String // e.g. "GPS, HR, Power, Cadence"
)

@Entity(tableName = "personal_records")
data class PersonalRecordEntity(
    @PrimaryKey val recordKey: String, // e.g. "FASTEST_5K", "LONGEST_RIDE", "MAX_CLIMB"
    val title: String,
    val sportType: String,
    val valueDisplay: String,
    val dateAchieved: String,
    val activityId: Long? = null
)
