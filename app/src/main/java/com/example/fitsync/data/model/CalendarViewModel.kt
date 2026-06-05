package com.example.fitsync.data.model

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.fitsync.data.db.AppDatabase
import com.example.fitsync.data.db.entry.WorkoutPlanEntry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class CalendarViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val dao = db.workoutDao()

//    fun getExercisesForDate(date: Long): Flow<List<WorkoutPlanEntry>> = dao.getLogsForDate(date)

    fun logWorkout(log: WorkoutPlanEntry) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.insertWorkoutLog(log)
        }
    }
}