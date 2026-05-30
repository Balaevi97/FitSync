package com.example.fitsync.data.repository

import com.example.fitsync.data.db.dao.FoodDao
import com.example.fitsync.data.db.entry.FoodListEntry
import com.example.fitsync.data.db.entry.MealEntry
import kotlinx.coroutines.flow.Flow


class FoodRepository(private val foodDao: FoodDao) {
    suspend fun insertFood(entry: MealEntry) {
        foodDao.insertFood(entry)
    }

    suspend fun updateFood(entry: MealEntry) {
        foodDao.updateFood(entry)
    }

    suspend fun deleteFood(entry: MealEntry) {
        foodDao.deleteFood(entry)
    }

    fun getAllFood(): Flow<List<MealEntry>> {
        return foodDao.getAllFood()
    }

    suspend fun insertFoodName(entry: FoodListEntry) {
        foodDao.insertFoodName(entry)
    }

    suspend fun updateFoodName(entry: FoodListEntry) {
        foodDao.updateFoodName(entry)
    }

    suspend fun deleteFoodName(entry: FoodListEntry) {
        foodDao.deleteFoodName(entry)
    }

    fun getAllFoodNames(): Flow<List<FoodListEntry>> {
        return foodDao.getAllFoodNames()
    }



}