package com.example.fitsync.data.model


import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.fitsync.data.db.AppDatabase

class StatisticViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getDatabase(application)
    private val workoutDao = db.workoutDao()

}