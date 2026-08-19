package com.example.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.ActivityEntity
import com.example.data.model.AthleteProfileEntity
import com.example.data.model.DeviceEntity
import com.example.data.model.HealthMetricsEntity
import com.example.data.model.PersonalRecordEntity
import com.example.data.model.RouteEntity
import com.example.data.model.TelemetrySampleEntity
import com.example.data.model.TrainingSessionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ActivityDao {
    @Query("SELECT * FROM activities ORDER BY timestamp DESC")
    fun getAllActivities(): Flow<List<ActivityEntity>>

    @Query("SELECT * FROM activities WHERE id = :id")
    suspend fun getActivityById(id: Long): ActivityEntity?

    @Query("SELECT * FROM activities WHERE sportType = :sportType ORDER BY timestamp DESC")
    fun getActivitiesBySport(sportType: String): Flow<List<ActivityEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertActivity(activity: ActivityEntity): Long

    @Query("DELETE FROM activities WHERE id = :id")
    suspend fun deleteActivityById(id: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTelemetrySamples(samples: List<TelemetrySampleEntity>)

    @Query("SELECT * FROM telemetry_samples WHERE activityId = :activityId ORDER BY timestampMs ASC")
    suspend fun getTelemetryForActivity(activityId: Long): List<TelemetrySampleEntity>

    @Query("SELECT * FROM telemetry_samples WHERE activityId = :activityId ORDER BY timestampMs ASC")
    fun observeTelemetryForActivity(activityId: Long): Flow<List<TelemetrySampleEntity>>
}

@Dao
interface RouteDao {
    @Query("SELECT * FROM routes ORDER BY id DESC")
    fun getAllRoutes(): Flow<List<RouteEntity>>

    @Query("SELECT * FROM routes WHERE id = :id")
    suspend fun getRouteById(id: Long): RouteEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoute(route: RouteEntity): Long
}

@Dao
interface TrainingDao {
    @Query("SELECT * FROM training_sessions ORDER BY id ASC")
    fun getAllTrainingSessions(): Flow<List<TrainingSessionEntity>>

    @Update
    suspend fun updateTrainingSession(session: TrainingSessionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTrainingSessions(sessions: List<TrainingSessionEntity>)
}

@Dao
interface HealthDao {
    @Query("SELECT * FROM health_metrics ORDER BY dateTimestamp DESC")
    fun getHealthMetricsHistory(): Flow<List<HealthMetricsEntity>>

    @Query("SELECT * FROM health_metrics ORDER BY dateTimestamp DESC LIMIT 1")
    fun getLatestHealthMetrics(): Flow<HealthMetricsEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHealthMetrics(metrics: HealthMetricsEntity)
}

@Dao
interface DeviceDao {
    @Query("SELECT * FROM connected_devices ORDER BY name ASC")
    fun getAllDevices(): Flow<List<DeviceEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateDevice(device: DeviceEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDevices(devices: List<DeviceEntity>)
}

@Dao
interface ProfileDao {
    @Query("SELECT * FROM athlete_profile WHERE id = 1")
    fun getProfile(): Flow<AthleteProfileEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun updateProfile(profile: AthleteProfileEntity)
}

@Dao
interface PersonalRecordDao {
    @Query("SELECT * FROM personal_records ORDER BY recordKey ASC")
    fun getAllPersonalRecords(): Flow<List<PersonalRecordEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPersonalRecords(records: List<PersonalRecordEntity>)
}
