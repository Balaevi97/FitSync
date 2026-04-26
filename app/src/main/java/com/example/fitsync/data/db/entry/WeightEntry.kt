package com.example.fitsync.data.db.entry

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate

/**
 * ეს გამოყენებულია რომ წონა ტაბზე დამატებული წონა მონაცემები შევინახოთ ბაზაში
 */

@Entity(tableName = "weight_history")
data class WeightEntry(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val date: LocalDate = LocalDate.now(),
    val weight: Double
)