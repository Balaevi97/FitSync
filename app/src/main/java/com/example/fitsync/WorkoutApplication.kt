package com.example.fitsync

import android.app.Application
import androidx.room.Room
import com.example.fitsync.data.db.AppDatabase
import com.example.fitsync.data.repository.WorkoutRepository

class WorkoutApplication : Application() {
    val database by lazy {
        Room.databaseBuilder(this, AppDatabase::class.java, "workout_db")
            .fallbackToDestructiveMigration(false)
            .build()
    }

    val repository by lazy { WorkoutRepository(database.workoutDao()) }
}