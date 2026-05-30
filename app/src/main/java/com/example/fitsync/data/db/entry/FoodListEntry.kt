package com.example.fitsync.data.db.entry

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate

/**
 * ეს გამოყენებულია რომ კატალოგში დამატებული საკვები შევინახოთ ბაზაში
 */

@Entity(tableName = "food_list")
data class FoodListEntry(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val imageUri: String? = null,
    val date: LocalDate = LocalDate.now(),
    val protein: Double = 0.0,
    val carbs: Double = 0.0,
    val fat: Double = 0.0,
    val caloriesForProtein: Double = 0.0,
    val caloriesForFat: Double = 0.0,
    val caloriesForCarbs: Double = 0.0,
    val weight: Double = 0.0,
    val quantity: Int = 0,
    val totalCalories: Double = 0.0
)