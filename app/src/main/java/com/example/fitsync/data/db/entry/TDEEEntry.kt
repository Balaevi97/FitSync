package com.example.fitsync.data.db.entry

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate

@Entity(tableName = "TDEE_history")
data class TDEEEntry (
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val date: LocalDate = LocalDate.now(),
    val age: Int,
    val height: Double,
    val weight: Double,
    val tdee: Double,
    val workoutTdee: Double,
    val restTdee: Double,
    val waterConsume: Double
)
