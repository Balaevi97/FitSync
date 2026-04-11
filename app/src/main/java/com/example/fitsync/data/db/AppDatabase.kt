package com.example.fitsync.data.db

import CalendarDao
import WeightDao
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters          // ← androidx.room, არა androidx.room3!
import com.example.fitsync.data.model.ExercisePlan
import com.example.fitsync.data.model.WorkoutLog
import com.example.fitsync.data.model.WeightEntry

@Database(
    entities = [ExercisePlan::class, WorkoutLog::class, WeightEntry::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)          // ← შენი ახალი Converters კლასი
abstract class AppDatabase : RoomDatabase() {
    abstract fun workoutDao(): WorkoutDao
    abstract fun weightDao(): WeightDao
    abstract fun calendarDao(): CalendarDao
}