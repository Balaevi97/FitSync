package com.example.fitsync.ui.catalog

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.fitsync.data.db.AppDatabase
import com.example.fitsync.data.db.entry.FoodListEntry
import com.example.fitsync.data.db.entry.MealEntry
import com.example.fitsync.data.db.entry.WorkoutListEntry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class CatalogViewModel(application: Application) : AndroidViewModel(application) {
    private val foodDao = AppDatabase.getDatabase(application).foodDao()
    private val workoutDao = AppDatabase.getDatabase(application).workoutDao()

    val allFood: Flow<List<MealEntry>> = foodDao.getAllFood()
    val foodNames: Flow<List<FoodListEntry>> = foodDao.getAllFoodNames()
    val workoutNames: Flow<List<WorkoutListEntry>> = workoutDao.getAllWorkoutList()

    fun addFood(entry: MealEntry) {
        viewModelScope.launch(Dispatchers.IO) { foodDao.insertFood(entry) }
    }

    fun updateFood(entry: MealEntry) {
        viewModelScope.launch(Dispatchers.IO) { foodDao.updateFood(entry) }
    }

    fun deleteFood(entry: MealEntry) {
        viewModelScope.launch(Dispatchers.IO) { foodDao.deleteFood(entry) }
    }

    fun deleteAllFood() {
        viewModelScope.launch(Dispatchers.IO) { foodDao.deleteAllFood() }
    }

    fun saveFoodName(
        existing: FoodListEntry?,
        name: String,
        uri: String?,
        protein: Double = 0.0,
        carbs: Double = 0.0,
        fat: Double = 0.0,
        weight: Double,
        quantity: Int,
        calories: Double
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
                comment = comment,
                muscleGroup = muscleGroup
            ) ?: WorkoutListEntry(
                name = name,
                imageUri = uri,
                comment = comment,
                muscleGroup = muscleGroup
            )
            workoutDao.insertWorkoutList(entry)
        }
    }

    fun deleteWorkoutName(item: WorkoutListEntry) {
        viewModelScope.launch(Dispatchers.IO) { workoutDao.deleteWorkoutName(item) }
    }
}