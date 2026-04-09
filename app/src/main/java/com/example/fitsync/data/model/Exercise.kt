package com.example.fitsync.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "exercise_plan")
data class ExercisePlan(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val dayOfWeek: Int,
    val defaultWeight: Double,
    val defaultSets: Int,
    val defaultReps: Int
)