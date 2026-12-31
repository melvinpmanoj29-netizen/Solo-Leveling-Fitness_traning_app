package com.example.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "hunter_state")
data class HunterStateEntity(
    @PrimaryKey val id: Int = 1,
    val profileJson: String,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "activity_logs")
data class ActivityLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateKey: String,
    val label: String,
    val category: String,
    val xpEarned: Int,
    val goldEarned: Int,
    val intensity: Int,
    val distanceKm: Float,
    val volumeReps: Int,
    val timestamp: Long
)

@Entity(tableName = "custom_workouts")
data class CustomWorkoutEntity(
    @PrimaryKey val id: String,
    val payloadJson: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Dao
interface HunterStateDao {
    @Query("SELECT * FROM hunter_state WHERE id = 1")
    fun observeState(): Flow<HunterStateEntity?>

    @Query("SELECT * FROM hunter_state WHERE id = 1")
    suspend fun getStateOnce(): HunterStateEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertState(entity: HunterStateEntity)

    @Query("DELETE FROM hunter_state")
    suspend fun clearState()
}

@Dao
interface ActivityLogDao {
    @Query("SELECT * FROM activity_logs ORDER BY timestamp DESC")
    fun observeAll(): Flow<List<ActivityLogEntity>>

    @Query("SELECT * FROM activity_logs ORDER BY timestamp DESC")
    suspend fun getAllOnce(): List<ActivityLogEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(log: ActivityLogEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(logs: List<ActivityLogEntity>)

    @Query("DELETE FROM activity_logs")
    suspend fun clearAll()
}

@Dao
interface CustomWorkoutDao {
    @Query("SELECT * FROM custom_workouts ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<CustomWorkoutEntity>>

    @Query("SELECT * FROM custom_workouts ORDER BY createdAt DESC")
    suspend fun getAllOnce(): List<CustomWorkoutEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: CustomWorkoutEntity)

    @Query("DELETE FROM custom_workouts WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM custom_workouts")
    suspend fun clearAll()
}

@Database(
    entities = [HunterStateEntity::class, ActivityLogEntity::class, CustomWorkoutEntity::class],
    version = 1,
    exportSchema = false
)
abstract class SystemDatabase : RoomDatabase() {
    abstract fun hunterStateDao(): HunterStateDao
    abstract fun activityLogDao(): ActivityLogDao
    abstract fun customWorkoutDao(): CustomWorkoutDao

    companion object {
        @Volatile
        private var INSTANCE: SystemDatabase? = null

        fun getInstance(context: Context): SystemDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    SystemDatabase::class.java,
                    "system_awaken.db"
                ).fallbackToDestructiveMigration().build().also { INSTANCE = it }
            }
        }
    }
}
