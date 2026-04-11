package com.example.fitsync.data.db

import WeightDao
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.fitsync.data.model.ExercisePlan
import com.example.fitsync.data.model.WorkoutLog
import com.example.fitsync.data.model.WeightEntry

@Database(
    entities = [ExercisePlan::class, WorkoutLog::class, WeightEntry::class],
    version = 2,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun workoutDao(): WorkoutDao
    abstract fun weightDao(): WeightDao
}