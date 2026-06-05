package com.example.fitsync.data.db.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.fitsync.data.db.entry.FoodListEntry
import com.example.fitsync.data.db.entry.MealEntry
import kotlinx.coroutines.flow.Flow

@Dao
interface FoodDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFood(entry: MealEntry)

    @Update
    suspend fun updateFood(entry: MealEntry)

    @Delete
    suspend fun deleteFood(entry: MealEntry)

    @Query("SELECT * FROM nutrition_history ORDER BY date DESC")
    fun getAllFood(): Flow<List<MealEntry>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFoodName(entry: FoodListEntry)

    @Update(onConflict = OnConflictStrategy.REPLACE)
    suspend fun updateFoodName(entry: FoodListEntry)

    @Delete
    suspend fun deleteFoodName(entry: FoodListEntry)

    @Query("SELECT * FROM food_list ORDER BY date DESC")
    fun getAllFoodNames(): Flow<List<FoodListEntry>>
}