package com.example.fitsync.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.fitsync.data.db.dao.FoodDao
import com.example.fitsync.data.db.dao.WeightDao
import com.example.fitsync.data.db.dao.WorkoutDao
import com.example.fitsync.data.db.entry.*

@Database(
    entities = [
        WorkoutLogEntry::class,
        WorkoutPlanEntry::class,
        WeightEntry::class,
        MealEntry::class,
        WorkoutListEntry::class,
        FoodListEntry::class
    ],
    version = 5,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun workoutDao(): WorkoutDao
    abstract fun weightDao(): WeightDao
    abstract fun foodDao(): FoodDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "fitsync-db"
                )
                    .fallbackToDestructiveMigration(false)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}