package com.example.fitsync.data.db.entry

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate

/**
 * ეს გამოყენებულია რომ გეგმა ტაბზე დამატებული საკვები შევინახოთ ბაზაში
 */

@Entity(tableName = "nutrition_history")
data class MealEntry(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val foodName: String,
    val eatingTime: String,
    val quantity: Int,
    val grams: Double,
    val protein: Double,
    val fat: Double,
    val carbs: Double,
    val dayIndex: Int = 0,
    val date: LocalDate = LocalDate.now(),

    val imageUri: String? = null,
    val caloriesForProtein: Double = 0.0,
    val caloriesForFat: Double = 0.0,
    val caloriesForCarbs: Double = 0.0,
    val totalCalories: Double = 0.0
)