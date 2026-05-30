package com.example.fitsync.data.db.entry

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate

/**
 * ეს გამოყენებულია რომ კატალოგში დამატებული ვარჯიშები შევინახოთ ბაზაში
 */

@Entity(tableName = "workout_list")
data class WorkoutListEntry(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val muscleGroup: String = "",
    val imageUri: String? = null,
    val comment: String = "",
    val date: LocalDate = LocalDate.now()
)