package com.example.fitsync.data.db.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.fitsync.data.db.entry.WeightEntry
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

@Dao
interface WeightDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWeight(entry: WeightEntry)
    @Update
    suspend fun updateWeight(entry: WeightEntry)
    @Delete
    suspend fun deleteWeight(entry: WeightEntry)

    @Query("SELECT * FROM weight_history ORDER BY date DESC")
    fun getWeightHistory(): Flow<List<WeightEntry>>

    @Query("SELECT * FROM weight_history WHERE date = :date LIMIT 1")
    suspend fun getForDate(date: LocalDate): WeightEntry?
}