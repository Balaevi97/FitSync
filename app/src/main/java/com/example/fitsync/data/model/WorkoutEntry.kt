package com.example.fitsync.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "workout_logs")
data class WorkoutEntry(
    @PrimaryKey(autoGenerate = true) var Id: Long = System.currentTimeMillis(),
    var date: Long,
    var exerciseName: String,
    var actualWeight: Double,
    var actualSets: Int,
    var actualReps: Int,
    var muscleGroup: String = "",
    var dayIndex: Int = 0,
    var isCompleted: Boolean = false
)