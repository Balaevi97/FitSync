package com.example.fitsync.data.repository

import com.example.fitsync.data.db.WorkoutDao
import com.example.fitsync.data.model.ExercisePlan
import com.example.fitsync.data.model.WeightEntry
import com.example.fitsync.data.model.WorkoutEntry
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

class WorkoutRepository(private val workoutDao: WorkoutDao) {

    fun getLogsForDate(date: Long): Flow<List<WorkoutEntry>> = workoutDao.getLogsForDate(date)

    suspend fun savePlan(plan: ExercisePlan) {
        workoutDao.insertPlan(plan)
    }

    suspend fun logWorkout(log: WorkoutEntry) {
        workoutDao.insertLog(log)
    }

    suspend fun addWeight(weight: Double) {
        val entry = WeightEntry(date = LocalDate.now(), weight = weight)
        workoutDao.insertWeight(entry)
    }
    fun getWeightHistory(): Flow<List<WeightEntry>> = workoutDao.getWeightHistory()
}