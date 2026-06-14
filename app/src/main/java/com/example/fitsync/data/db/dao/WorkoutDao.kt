package com.example.fitsync.data.db.dao

import androidx.room.*
import com.example.fitsync.data.db.entry.WorkoutListEntry
import com.example.fitsync.data.db.entry.WorkoutLogEntry
import com.example.fitsync.data.db.entry.WorkoutPlanEntry
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkoutDao {

    // WorkoutListEntry
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorkoutList(item: WorkoutListEntry)

    @Delete
    suspend fun deleteWorkoutName(entry: WorkoutListEntry)

    @Query("SELECT * FROM workout_list ORDER BY name ASC")
    fun getAllWorkoutList(): Flow<List<WorkoutListEntry>>

    // WorkoutPlanEntry
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertWorkoutLog(log: WorkoutPlanEntry): Long

    @Update
    suspend fun updateWorkoutLog(log: WorkoutPlanEntry)

    @Delete
    suspend fun deleteExercise(entry: WorkoutPlanEntry)

    @Query("SELECT * FROM exercise_plan")
    fun getAllLogs(): Flow<List<WorkoutPlanEntry>>

    @Query("UPDATE exercise_plan SET exerciseName = :newName, muscleGroup = :muscleGroup, comment = :comment, imageUri = :imageUri WHERE exerciseName = :oldName")
    suspend fun updateExercisesByName(oldName: String, newName: String, muscleGroup: String, comment: String, imageUri: String?)

    @Query("DELETE FROM exercise_plan WHERE exerciseName = :name")
    suspend fun deleteExercisesByName(name: String)

    // WorkoutLogEntry
    @Query("SELECT * FROM workout_logs ORDER BY date DESC")
    fun getAllWorkoutLogs(): Flow<List<WorkoutLogEntry>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertLog(log: WorkoutLogEntry)

    @Query("UPDATE workout_logs SET isCompleted = :isCompleted WHERE exerciseName = :name AND date = :date")
    suspend fun updateCompletion(name: String, date: Long, isCompleted: Boolean)

    @Query("UPDATE workout_logs SET exerciseWeight = :weight, sets = :sets, reps = :reps, muscleGroup = :muscleGroup, dayOfWeek = :dayOfWeek WHERE exerciseName = :name AND date = :date")
    suspend fun updateLogDetails(name: String, date: Long, weight: Double, sets: Int, reps: Int, muscleGroup: String, dayOfWeek: Int)

    @Query("SELECT * FROM workout_logs WHERE date = :date")
    fun getWorkoutLogsForDate(date: Long): Flow<List<WorkoutLogEntry>>
}