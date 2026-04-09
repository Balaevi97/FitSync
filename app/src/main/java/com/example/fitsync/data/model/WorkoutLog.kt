package com.example.fitsync.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "workout_logs")
data class WorkoutLog(
    @PrimaryKey(autoGenerate = true) val logId: Int = 0,
    val date: Long,
    val exerciseName: String,
    val actualWeight: Double,
    val actualSets: Int,
    val actualReps: Int,
    val isCompleted: Boolean = false
)