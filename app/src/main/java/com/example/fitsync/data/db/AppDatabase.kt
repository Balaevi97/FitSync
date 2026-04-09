package com.example.fitsync.data.db

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.fitsync.data.model.*

@Database(
    entities = [ExercisePlan::class, WorkoutLog::class, WeightEntry::class],
    version = 1
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun workoutDao(): WorkoutDao
}