package com.example.fitsync.data.db

import FoodDao
import WeightDao
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.fitsync.data.model.ExercisePlan
import com.example.fitsync.data.model.WorkoutEntry
import com.example.fitsync.data.model.WeightEntry

@Database(
    entities = [ExercisePlan::class, WorkoutEntry::class, WeightEntry::class, FoodEntry::class, WorkoutList::class, FoodList::class],
    version = 12,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun workoutDao(): WorkoutDao
    abstract fun weightDao(): WeightDao
    abstract fun foodDao(): FoodDao
}