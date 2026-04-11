package com.example.fitsync.data.db

import androidx.room.*
import com.example.fitsync.data.model.ExercisePlan
import com.example.fitsync.data.model.*
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkoutDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorkoutLog(log: WorkoutLog)

    @Query("SELECT * FROM workout_logs")
    fun getAllLogs(): Flow<List<WorkoutLog>>

    @Query("SELECT * FROM exercise_plan WHERE dayOfWeek = :day")
    fun getPlanForDay(day: Int): Flow<List<ExercisePlan>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlan(plan: ExercisePlan)

    @Query("SELECT * FROM workout_logs WHERE date = :date")
    fun getLogsForDate(date: Long): Flow<List<WorkoutLog>>

    @Insert
    suspend fun insertLog(log: WorkoutLog)

    @Update
    suspend fun updateLog(log: WorkoutLog)

    @Query("SELECT * FROM weight_history ORDER BY date DESC")
    fun getWeightHistory(): Flow<List<WeightEntry>>

    @Insert
    suspend fun insertWeight(weight: WeightEntry)
}