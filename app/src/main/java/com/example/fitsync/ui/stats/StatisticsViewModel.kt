package com.example.fitsync.ui.stats

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.fitsync.data.db.AppDatabase
import com.example.fitsync.data.db.entry.WeightEntry
import com.example.fitsync.data.db.entry.WorkoutLogEntry
import kotlinx.coroutines.flow.Flow

class StatisticsViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getDatabase(application)
    val allLogs: Flow<List<WorkoutLogEntry>> = db.workoutDao().getAllWorkoutLogs()
    val weightHistory: Flow<List<WeightEntry>> = db.weightDao().getWeightHistory()
}