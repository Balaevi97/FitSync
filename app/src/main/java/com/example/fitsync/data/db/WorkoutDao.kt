package com.example.fitsync.data.db

import WorkoutList
import androidx.room.*
import com.example.fitsync.data.model.ExercisePlan
import com.example.fitsync.data.model.*
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkoutDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorkoutList(item: WorkoutList)

    @Delete
    suspend fun deleteWorkoutName(entry: WorkoutList)

    @Query("SELECT * FROM workout_list")
    fun getAllList(): Flow<List<WorkoutList>>

    @Query("SELECT * FROM workout_list WHERE date = :date")
    fun getWorkoutListForDate(date: Long): Flow<List<WorkoutList>>

    @Query("SELECT * FROM workout_list ORDER BY name ASC")
    fun getAllWorkoutList(): Flow<List<WorkoutList>>


    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorkoutLog(log: WorkoutEntry)

    @Query("SELECT * FROM workout_logs")
    fun getAllLogs(): Flow<List<WorkoutEntry>>

    @Query("SELECT * FROM exercise_plan WHERE dayOfWeek = :day")
    fun getPlanForDay(day: Int): Flow<List<ExercisePlan>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlan(plan: ExercisePlan)

    @Query("SELECT * FROM workout_logs WHERE date = :date")
    fun getLogsForDate(date: Long): Flow<List<WorkoutEntry>>

    @Insert
    suspend fun insertLog(log: WorkoutEntry)

    @Update
    suspend fun updateLog(log: WorkoutEntry)

    @Query("SELECT * FROM weight_history ORDER BY date DESC")
    fun getWeightHistory(): Flow<List<WeightEntry>>

    @Insert
    suspend fun insertWeight(weight: WeightEntry)
}