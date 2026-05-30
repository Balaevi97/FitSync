package com.example.fitsync.data.db.dao

import com.example.fitsync.data.db.entry.WorkoutListEntry
import androidx.room.*
import com.example.fitsync.data.db.entry.WeightEntry
import com.example.fitsync.data.db.entry.WorkoutLogEntry
import com.example.fitsync.data.db.entry.WorkoutPlanEntry
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkoutDao {

    // WorkoutListEntry Query

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorkoutList(item: WorkoutListEntry)

    @Delete
    suspend fun deleteWorkoutName(entry: WorkoutListEntry)

    @Query("SELECT * FROM workout_list")
    fun getAllList(): Flow<List<WorkoutListEntry>>

    @Query("SELECT * FROM workout_list WHERE date = :date")
    fun getWorkoutListForDate(date: Long): Flow<List<WorkoutListEntry>>

    @Query("SELECT * FROM workout_list ORDER BY name ASC")
    fun getAllWorkoutList(): Flow<List<WorkoutListEntry>>


//    @Insert(onConflict = OnConflictStrategy.REPLACE)
//    suspend fun insertWorkoutLog(log: WorkoutPlanEntry)

    // ახალის დამატება
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertWorkoutLog(log: WorkoutPlanEntry): Long

    // განახლება
    @Update
    suspend fun updateWorkoutLog(log: WorkoutPlanEntry)

    @Query("SELECT * FROM exercise_plan")
    fun getAllLogs(): Flow<List<WorkoutPlanEntry>>

    @Query("SELECT * FROM exercise_plan WHERE dayOfWeek = :day")
    fun getPlanForDay(day: Int): Flow<List<WorkoutPlanEntry>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlan(plan: WorkoutLogEntry)

    @Query("SELECT * FROM exercise_plan WHERE date = :date")
    fun getLogsForDate(date: Long): Flow<List<WorkoutPlanEntry>>

    @Insert
    suspend fun insertLog(log: WorkoutPlanEntry)

    @Update
    suspend fun updateLog(log: WorkoutPlanEntry)

    @Query("SELECT * FROM weight_history ORDER BY date DESC")
    fun getWeightHistory(): Flow<List<WeightEntry>>

    @Insert
    suspend fun insertWeight(weight: WeightEntry)

    @Query("SELECT * FROM exercise_plan WHERE week_index = :weekId")
    fun getWorkoutsByWeekId(weekId: Long): Flow<List<WorkoutPlanEntry>>

    @Query("SELECT * FROM workout_logs WHERE dayOfWeek = :day")
    fun getWorkoutsForDay(day: Int): Flow<List<WorkoutLogEntry>>

    @Delete
    suspend fun deleteExercise(entry: WorkoutPlanEntry)

    @Query("UPDATE exercise_plan SET exerciseName = :newName, muscleGroup = :muscleGroup, comment = :comment, imageUri = :imageUri WHERE exerciseName = :oldName")
    suspend fun updateExercisesByName(oldName: String, newName: String, muscleGroup: String, comment: String, imageUri: String?)

    @Query("DELETE FROM exercise_plan WHERE exerciseName = :name")
    suspend fun deleteExercisesByName(name: String)
}