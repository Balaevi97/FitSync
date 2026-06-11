package com.example.fitsync.ui.weight

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.fitsync.data.db.AppDatabase
import com.example.fitsync.data.db.entry.WeightEntry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import java.time.LocalDate

class WeightViewModel(application: Application) : AndroidViewModel(application) {
    private val weightDao = AppDatabase.getDatabase(application).weightDao()
    val weightHistory: Flow<List<WeightEntry>> = weightDao.getWeightHistory()

    fun saveWeight(weight: Double) {
        viewModelScope.launch(Dispatchers.IO) {
            val today = LocalDate.now()
            val existing = weightDao.getForDate(today)
            if (existing != null) {
                weightDao.insertWeight(existing.copy(weight = weight))
            } else {
                weightDao.insertWeight(WeightEntry(date = today, weight = weight))
            }
        }
    }

    fun saveWeightForDate(date: LocalDate, weight: Double) {
        viewModelScope.launch(Dispatchers.IO) {
            val existing = weightDao.getForDate(date)
            if (existing == null) {
                weightDao.insertWeight(WeightEntry(date = date, weight = weight))
            }
        }
    }
}