package com.example.fitsync.data.repository

import com.example.fitsync.data.db.dao.WeightDao
import com.example.fitsync.data.db.entry.WeightEntry
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

class WeightRepository(private val weightDao: WeightDao) {
    suspend fun addWeight(weight: Double) {
        val entry = WeightEntry(date = LocalDate.now(), weight = weight)
        weightDao.insertWeight(entry)

    }
    suspend fun updateWeight(weight: Double) {
        val entry = WeightEntry(date = LocalDate.now(), weight = weight)
        weightDao.updateWeight(entry)
    }
    suspend fun deleteWeight(weight: Double) {
        val entry = WeightEntry(date = LocalDate.now(), weight = weight)
        weightDao.deleteWeight(entry)
    }
    fun getWeightHistory(): Flow<List<WeightEntry>> {
        return weightDao.getWeightHistory()
    }
    suspend fun getForDate(date: LocalDate): WeightEntry? {
        return weightDao.getForDate(date)
    }


}