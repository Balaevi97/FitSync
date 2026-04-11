package com.example.fitsync.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate

@Entity(tableName = "workout_logs")
data class CalendarLog(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val exerciseName: String,
    val muscleGroup: String,
    val sets: Int,
    val reps: Int,
    val weight: Double,
    val date: LocalDate // ეს თარიღი დააკავშირებს ვარჯიშს კალენდართან
)