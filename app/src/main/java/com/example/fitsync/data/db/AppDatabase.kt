package com.example.fitsync.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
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
        FoodListEntry::class,
//        WeekPlanEntry::class
    ],
    version = 5,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun workoutDao(): WorkoutDao
    abstract fun weightDao(): WeightDao
    abstract fun foodDao(): FoodDao
//    abstract fun weekPlanDao(): WeekPlanDao


    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "fitsync-db"
                )
                    .fallbackToDestructiveMigration(false)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }

    val MIGRATION_4_5 = object : Migration(4, 5) {
        override fun migrate(database: SupportSQLiteDatabase) {
            database.execSQL("ALTER TABLE exercise_plan ADD COLUMN imageUri TEXT")
        }
    }
}