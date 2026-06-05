package com.example.fitsync.data.model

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
    private val db = AppDatabase.getDatabase(application)
    private val dao = db.weightDao()
    val weightHistory: Flow<List<WeightEntry>> = dao.getWeightHistory()

    fun saveWeight(weight: Double) {
        viewModelScope.launch(Dispatchers.IO) {
            val today = LocalDate.now()
            val existing = dao.getForDate(today)  // ← შეამოწმე არსებობს თუ არა
            if (existing != null) {
                dao.insertWeight(existing.copy(weight = weight))  // ← განაახლე
            } else {
                dao.insertWeight(WeightEntry(date = today, weight = weight))  // ← ახალი
            }
        }
    }

    fun saveWeightForDate(date: LocalDate, weight: Double) {
        viewModelScope.launch(Dispatchers.IO) {
            val existing = dao.getForDate(date)
            if (existing == null) {
                dao.insertWeight(WeightEntry(date = date, weight = weight))
            }
        }
    }
}