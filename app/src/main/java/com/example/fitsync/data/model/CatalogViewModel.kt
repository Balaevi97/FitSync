package com.example.fitsync.data.model

import com.example.fitsync.data.db.entry.WorkoutListEntry
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.fitsync.data.db.AppDatabase
import com.example.fitsync.data.db.entry.FoodListEntry
import com.example.fitsync.data.db.entry.MealEntry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
class CatalogViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getDatabase(application)
    private val foodDao = db.foodDao()
    private val workoutDao = db.workoutDao()

    val foodHistory: Flow<List<MealEntry>> = foodDao.getAllFood()
    val foodNames: Flow<List<FoodListEntry>> = foodDao.getAllFoodNames()
    val workoutNames: Flow<List<WorkoutListEntry>> = workoutDao.getAllWorkoutList()
    val allFood: Flow<List<MealEntry>> = foodDao.getAllFood()

    fun addFood(entry: MealEntry) {
        viewModelScope.launch(Dispatchers.IO) {
            foodDao.insertFood(entry)
        }
    }

    fun updateFood(entry: MealEntry) {
        viewModelScope.launch(Dispatchers.IO) {
            foodDao.updateFood(entry)
        }
    }

    fun deleteFood(entry: MealEntry) {
        viewModelScope.launch(Dispatchers.IO) {
            foodDao.deleteFood(entry)
        }
    }

    fun addFoodName(name: String) {
        viewModelScope.launch(Dispatchers.IO) {
            foodDao.insertFoodName(FoodListEntry(name = name))
        }
    }

    fun addWorkoutName(name: String) {
        viewModelScope.launch(Dispatchers.IO) {
            workoutDao.insertWorkoutList(WorkoutListEntry(name = name))
        }
    }

    fun saveFoodName(
        existing: FoodListEntry?, name: String, uri: String?,
        protein: Double = 0.0, carbs: Double = 0.0,
        fat: Double = 0.0, weight: Double, quantity: Int, calories: Double
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            val entry = (existing ?: FoodListEntry(name = name)).copy(
                name = name,
                imageUri = uri,
                protein = protein,
                carbs = carbs,
                fat = fat,
                weight = weight,
                quantity = quantity,
                totalCalories = calories,
                caloriesForProtein = protein * 4,
                caloriesForFat = fat * 9,
                caloriesForCarbs = carbs * 4
            )
            foodDao.insertFoodName(entry)
        }
    }

    fun deleteFoodName(item: FoodListEntry) {
        viewModelScope.launch(Dispatchers.IO) { foodDao.deleteFoodName(item) }
    }

    fun saveWorkoutName(
        existing: WorkoutListEntry?,
        name: String,
        uri: String?,
        comment: String,
        muscleGroup: String
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            val entry = existing?.copy(
                name = name,
                imageUri = uri,
                comment = comment,        // ← დაამატე
                muscleGroup = muscleGroup // ← დაამატე
            ) ?: WorkoutListEntry(
                name = name,
                imageUri = uri,
                comment = comment,        // ← დაამატე
                muscleGroup = muscleGroup // ← დაამატე
            )
            workoutDao.insertWorkoutList(entry)
        }
    }

    fun deleteWorkoutName(item: WorkoutListEntry) {
        viewModelScope.launch(Dispatchers.IO) { workoutDao.deleteWorkoutName(item) }
    }

}