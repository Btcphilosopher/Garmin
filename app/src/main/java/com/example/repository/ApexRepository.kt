package com.example.repository

import android.content.Context
import com.example.data.db.ApexDatabase
import com.example.data.model.ActivityEntity
import com.example.data.model.AthleteProfileEntity
import com.example.data.model.DeviceEntity
import com.example.data.model.HealthMetricsEntity
import com.example.data.model.PersonalRecordEntity
import com.example.data.model.RouteEntity
import com.example.data.model.SportType
import com.example.data.model.TelemetrySampleEntity
import com.example.data.model.TrainingSessionEntity
import com.example.data.model.WorkoutStatus
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch

class ApexRepository(context: Context) {
    private val database = ApexDatabase.getDatabase(context)
    private val activityDao = database.activityDao()
    private val routeDao = database.routeDao()
    private val trainingDao = database.trainingDao()
    private val healthDao = database.healthDao()
    private val deviceDao = database.deviceDao()
    private val profileDao = database.profileDao()
    private val prDao = database.personalRecordDao()

    val athleteProfile: Flow<AthleteProfileEntity?> = profileDao.getProfile()
    val allActivities: Flow<List<ActivityEntity>> = activityDao.getAllActivities()
    val allRoutes: Flow<List<RouteEntity>> = routeDao.getAllRoutes()
    val allTrainingSessions: Flow<List<TrainingSessionEntity>> = trainingDao.getAllTrainingSessions()
    val healthMetricsHistory: Flow<List<HealthMetricsEntity>> = healthDao.getHealthMetricsHistory()
    val latestHealthMetrics: Flow<HealthMetricsEntity?> = healthDao.getLatestHealthMetrics()
    val allDevices: Flow<List<DeviceEntity>> = deviceDao.getAllDevices()
    val personalRecords: Flow<List<PersonalRecordEntity>> = prDao.getAllPersonalRecords()

    init {
        CoroutineScope(Dispatchers.IO).launch {
            seedInitialDataIfNeeded()
        }
    }

    suspend fun saveActivity(activity: ActivityEntity, samples: List<TelemetrySampleEntity>): Long {
        val activityId = activityDao.insertActivity(activity)
        val updatedSamples = samples.map { it.copy(activityId = activityId) }
        activityDao.insertTelemetrySamples(updatedSamples)
        return activityId
    }

    suspend fun getActivityById(id: Long): ActivityEntity? {
        return activityDao.getActivityById(id)
    }

    suspend fun getTelemetryForActivity(activityId: Long): List<TelemetrySampleEntity> {
        return activityDao.getTelemetryForActivity(activityId)
    }

    suspend fun updateAthleteProfile(profile: AthleteProfileEntity) {
        profileDao.updateProfile(profile)
    }

    suspend fun updateTrainingSession(session: TrainingSessionEntity) {
        trainingDao.updateTrainingSession(session)
    }

    suspend fun createRoute(route: RouteEntity): Long {
        return routeDao.insertRoute(route)
    }

    private suspend fun seedInitialDataIfNeeded() {
        val existingProfile = profileDao.getProfile().firstOrNull()
        if (existingProfile == null) {
            // Seed Athlete Profile
            profileDao.updateProfile(AthleteProfileEntity())

            // Seed Personal Records
            prDao.insertPersonalRecords(
                listOf(
                    PersonalRecordEntity("FASTEST_1K", "Fastest 1 KM", "RUN", "03:42 /km", "12 Jul 2026"),
                    PersonalRecordEntity("FASTEST_5K", "Fastest 5 KM", "RUN", "21:42 (4:20/km)", "04 Aug 2026"),
                    PersonalRecordEntity("FASTEST_10K", "Fastest 10 KM", "RUN", "45:18 (4:31/km)", "18 May 2026"),
                    PersonalRecordEntity("HALF_MARATHON", "Half Marathon PR", "RUN", "1h 38m 24s", "22 Mar 2026"),
                    PersonalRecordEntity("LONGEST_RIDE", "Longest Ride", "CYCLE", "112.4 km", "15 Jun 2026"),
                    PersonalRecordEntity("MAX_CLIMB", "Biggest Elevation Climb", "HIKE", "1,480 m", "01 Aug 2026")
                )
            )

            // Seed Devices
            deviceDao.insertDevices(
                listOf(
                    DeviceEntity("dev_01", "Garmin Forerunner 965", "WATCH", 84, "v18.23", true, "GPS, HR, Accel, Baro, Temp"),
                    DeviceEntity("dev_02", "Rally RK200 Dual Power", "POWER_METER", 92, "v4.10", true, "Power 200Hz, Cadence, L/R Balance"),
                    DeviceEntity("dev_03", "HRM-Pro Plus Chest Strap", "HR_CHEST_STRAP", 78, "v8.80", true, "ECG Heart Rate, Running Dynamics"),
                    DeviceEntity("dev_04", "Edge 1040 Solar", "BIKE_COMPUTER", 100, "v21.16", false, "Multi-Band GNSS, Solar Chg"),
                    DeviceEntity("dev_05", "Varia RCT715 Radar Camera", "WATCH", 65, "v3.20", true, "Vehicle Radar 140m, HD Cam")
                )
            )

            // Seed Training Sessions
            trainingDao.insertTrainingSessions(
                listOf(
                    TrainingSessionEntity(1, "MON", "Rest & Active Mobility", "WALK", 0f, 30, "Foam rolling + light 20 min walk", WorkoutStatus.COMPLETED.name),
                    TrainingSessionEntity(2, "TUE", "8 KM Aerobic Zone 2", "RUN", 8.0f, 42, "Keep HR strictly below 148 BPM", WorkoutStatus.COMPLETED.name),
                    TrainingSessionEntity(3, "WED", "Interval Session 5x1000m", "RUN", 10.0f, 50, "1km warmup, 5x 1km @ 3:55/km with 2 min rest", WorkoutStatus.PLANNED.name),
                    TrainingSessionEntity(4, "THU", "40 KM Endurance Cycling", "CYCLE", 40.0f, 85, "Cadence > 90 RPM, Power 190W avg", WorkoutStatus.PLANNED.name),
                    TrainingSessionEntity(5, "FRI", "Rest Day & Recovery", "REST", 0f, 0, "Hydration & 8h sleep focus", WorkoutStatus.PLANNED.name),
                    TrainingSessionEntity(6, "SAT", "18 KM Mountain Trail Long Run", "RUN", 18.0f, 105, "Technical singletrack + 500m ascent", WorkoutStatus.PLANNED.name),
                    TrainingSessionEntity(7, "SUN", "2,500m Pool Swim", "SWIM", 2.5f, 55, "Freestyle drill sets + SWOLF efficiency", WorkoutStatus.PLANNED.name)
                )
            )

            // Seed Health Metrics (7 Days)
            val now = System.currentTimeMillis()
            val dayMs = 86400000L
            for (i in 0..6) {
                val t = now - (i * dayMs)
                healthDao.insertHealthMetrics(
                    HealthMetricsEntity(
                        dateTimestamp = t,
                        sleepDurationMinutes = 460 + (i * 12) % 40,
                        sleepQualityScore = 82 + (i * 3) % 15,
                        deepSleepMinutes = 95 + (i * 5) % 20,
                        remSleepMinutes = 110 + (i * 4) % 15,
                        lightSleepMinutes = 255,
                        restingHeartRate = 47 + (i % 3),
                        hrvMs = 58 + (i * 4) % 12,
                        stressLevel = 22 + (i * 5) % 18,
                        bodyBatteryPct = 85 - (i * 2),
                        recoveryPct = 78 + (i * 2) % 18,
                        acuteTrainingLoad = 64f + i * 2f,
                        chronicTrainingLoad = 52f,
                        trainingStressBalance = 12f - i * 3f
                    )
                )
            }

            // Seed Routes
            routeDao.insertRoute(
                RouteEntity(
                    name = "Alpine Summit Ridge Loop",
                    sportType = "HIKE",
                    distanceMeters = 12400f,
                    elevationGainMeters = 680f,
                    estimatedDurationMinutes = 160,
                    terrainType = "Technical Trail",
                    waypointCount = 6,
                    startLat = 37.7749,
                    startLng = -122.4194,
                    waypointsJson = "[{\"name\":\"Trailhead\",\"dist\":0},{\"name\":\"Pine Ridge Pass\",\"dist\":3200},{\"name\":\"Summit Cross\",\"dist\":6400},{\"name\":\"Alpine Shelter\",\"dist\":9100}]",
                    trackPointsJson = "[]"
                )
            )
            routeDao.insertRoute(
                RouteEntity(
                    name = "Coastal Highway Power TT",
                    sportType = "CYCLE",
                    distanceMeters = 42500f,
                    elevationGainMeters = 340f,
                    estimatedDurationMinutes = 80,
                    terrainType = "Paved Highway",
                    waypointCount = 4,
                    startLat = 37.7800,
                    startLng = -122.4100,
                    waypointsJson = "[]",
                    trackPointsJson = "[]"
                )
            )

            // Seed Recent Activities
            val act1Id = activityDao.insertActivity(
                ActivityEntity(
                    title = "Morning Trail Run — Alpine Ridge",
                    sportType = "RUN",
                    timestamp = now - 36000000L,
                    durationSeconds = 2008, // 33m 28s
                    distanceMeters = 6420f,
                    avgPaceSecondsPerKm = 312f, // 5:12 /km
                    maxPaceSecondsPerKm = 255f, // 4:15 /km
                    avgSpeedKmh = 11.5f,
                    maxSpeedKmh = 14.1f,
                    avgHeartRate = 148,
                    maxHeartRate = 172,
                    avgCadenceRpm = 168,
                    avgPowerWatts = 245,
                    totalAscentMeters = 82f,
                    totalDescentMeters = 18f,
                    avgGradePct = 2.1f,
                    caloriesBurned = 380,
                    trainingLoadScore = 64.5f,
                    weatherCondition = "Sunny 16°C, Wind 8 km/h NW",
                    notes = "Felt strong on climbs. Cadence crisp and steady."
                )
            )
            val act2Id = activityDao.insertActivity(
                ActivityEntity(
                    title = "Coastal Gravel Endurance Ride",
                    sportType = "CYCLE",
                    timestamp = now - (2 * dayMs),
                    durationSeconds = 7420, // 2h 03m
                    distanceMeters = 54200f,
                    avgPaceSecondsPerKm = 137f,
                    maxPaceSecondsPerKm = 90f,
                    avgSpeedKmh = 26.3f,
                    maxSpeedKmh = 48.2f,
                    avgHeartRate = 152,
                    maxHeartRate = 178,
                    avgCadenceRpm = 88,
                    avgPowerWatts = 215,
                    totalAscentMeters = 420f,
                    totalDescentMeters = 410f,
                    avgGradePct = 1.8f,
                    caloriesBurned = 1240,
                    trainingLoadScore = 142.0f,
                    weatherCondition = "Partly Cloudy 19°C, Wind 14 km/h W",
                    notes = "Good power output on coastal headwind sections."
                )
            )

            // Seed Telemetry for Act 1
            val sampleList = mutableListOf<TelemetrySampleEntity>()
            var cumDist = 0f
            for (i in 0..60) {
                cumDist += 107f
                sampleList.add(
                    TelemetrySampleEntity(
                        activityId = act1Id,
                        timestampMs = now - 36000000L + (i * 30000L),
                        latitude = 37.7749 + (i * 0.0001),
                        longitude = -122.4194 + (i * 0.00015),
                        altitudeMeters = 240.0 + (Math.sin(i * 0.2) * 25.0),
                        speedMps = 3.2f + (Math.sin(i * 0.5) * 0.4f).toFloat(),
                        heartRate = 142 + (i % 20),
                        cadenceRpm = 166 + (i % 6),
                        powerWatts = 230 + (i % 30),
                        distanceMeters = cumDist,
                        verticalSpeedMps = (Math.cos(i * 0.2) * 0.3).toFloat()
                    )
                )
            }
            activityDao.insertTelemetrySamples(sampleList)
        }
    }
}
