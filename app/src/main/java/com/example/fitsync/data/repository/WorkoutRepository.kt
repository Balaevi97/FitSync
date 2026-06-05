package com.example.fitsync.data.repository

import com.example.fitsync.data.db.dao.WorkoutDao
import com.example.fitsync.data.db.entry.WorkoutLogEntry
import com.example.fitsync.data.db.entry.WeightEntry
import com.example.fitsync.data.db.entry.WorkoutPlanEntry
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

class WorkoutRepository(private val workoutDao: WorkoutDao) {

//    fun getLogsForDate(date: Long): Flow<List<WorkoutPlanEntry>> = workoutDao.getLogsForDate(date)

    suspend fun savePlan(plan: WorkoutLogEntry) {
        workoutDao.insertPlan(plan)
    }

    fun getPlanForDay(day: Int): Flow<List<WorkoutLogEntry>> = workoutDao.getWorkoutsForDay(day)

  //  fun getWorkoutsByWeek(week: Int): Flow<List<WorkoutPlanEntry>> = workoutDao.getWorkoutsByWeek(week)

//    suspend fun logWorkout(workout: WorkoutPlanEntry) {
//        workoutDao.insertLog(workout)
//    }
//
//    suspend fun updateWorkout(workout: WorkoutPlanEntry) {
//        workoutDao.updateLog(workout)
//    }
//
//    fun getAllLogs(): Flow<List<WorkoutPlanEntry>> = workoutDao.getAllLogs()
//
//    suspend fun deleteLog(log: WorkoutPlanEntry) {
//        workoutDao.updateLog(log)
//    }
//
//    suspend fun saveLog(log: WorkoutPlanEntry) {
//        workoutDao.insertLog(log)
//    }

//    suspend fun saveWorkout(workout: WorkoutPlanEntry) {
//        workoutDao.insertLog(workout)
//    }

    suspend fun deleteWorkout(workout: WorkoutPlanEntry) {
        workoutDao.updateLog(workout)
    }

    suspend fun saveWeight(weight: Double) {
        val entry = WeightEntry(date = LocalDate.now(), weight = weight)
        workoutDao.insertWeight(entry)

    }

    fun getWeightHistory(): Flow<List<WeightEntry>> = workoutDao.getWeightHistory()


    suspend fun updateLog(log: WorkoutPlanEntry) {
        workoutDao.updateLog(log)
    }

}