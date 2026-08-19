package com.example.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.model.ActivityEntity
import com.example.data.model.AthleteProfileEntity
import com.example.data.model.DeviceEntity
import com.example.data.model.HealthMetricsEntity
import com.example.data.model.PersonalRecordEntity
import com.example.data.model.RouteEntity
import com.example.data.model.TelemetrySampleEntity
import com.example.data.model.TrainingSessionEntity

@Database(
    entities = [
        AthleteProfileEntity::class,
        ActivityEntity::class,
        TelemetrySampleEntity::class,
        RouteEntity::class,
        TrainingSessionEntity::class,
        HealthMetricsEntity::class,
        DeviceEntity::class,
        PersonalRecordEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class ApexDatabase : RoomDatabase() {
    abstract fun activityDao(): ActivityDao
    abstract fun routeDao(): RouteDao
    abstract fun trainingDao(): TrainingDao
    abstract fun healthDao(): HealthDao
    abstract fun deviceDao(): DeviceDao
    abstract fun profileDao(): ProfileDao
    abstract fun personalRecordDao(): PersonalRecordDao

    companion object {
        @Volatile
        private var INSTANCE: ApexDatabase? = null

        fun getDatabase(context: Context): ApexDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    ApexDatabase::class.java,
                    "apex_sports_platform.db"
                ).fallbackToDestructiveMigration().build()
                INSTANCE = instance
                instance
            }
        }
    }
}
