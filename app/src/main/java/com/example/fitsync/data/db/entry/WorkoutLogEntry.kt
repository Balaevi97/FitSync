package com.example.fitsync.data.db.entry

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * ეს გამოყენებულია რომ გეგმა ტაბზე დამატებული ვარჯიშები შევინახოთ ბაზაში
 */

@Entity(tableName = "workout_logs")
data class WorkoutLogEntry(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val exerciseName: String,
    val dayOfWeek: Int,

    val exerciseWeight: Double,
    val sets: Int,
    val reps: Int,
    val muscleGroup: String = "",
    val isCompleted: Boolean = false,
    val date: Long
)