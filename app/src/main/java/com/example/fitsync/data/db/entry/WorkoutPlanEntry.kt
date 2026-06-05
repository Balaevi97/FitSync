package com.example.fitsync.data.db.entry

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * ეს გამოყენებულია რომ გეგმა ტაბზე დამატებული ვარჯიშები შევინახოთ ბაზაში
 */


@Entity(tableName = "exercise_plan")
data class WorkoutPlanEntry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    @ColumnInfo(name = "week_index", defaultValue = "0") val weekIndex: Int = 0,
    val exerciseName: String,
    val exerciseWeight: Double,
    val sets: Int,
    val reps: Int,
    val muscleGroup: String = "",
    val dayOfWeek: Int = 0,
    val comment: String = "",
    val imageUri: String? = null,
    val date: Long
)