package com.example.fitsync.data.model

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.fitsync.data.db.AppDatabase
import com.example.fitsync.data.db.entry.WorkoutPlanEntry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class WorkoutViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getDatabase(application)
    private val workoutDao = db.workoutDao()
    val allExercises: Flow<List<WorkoutPlanEntry>> = workoutDao.getAllLogs()

    fun addWorkouts(
        existing: WorkoutPlanEntry?,
        date: Long,
        weekIndex: Int,
        exerciseName: String,
        actualWeight: Double,
        actualSets: Int,
        actualReps: Int,
        muscleGroup: String,
        dayIndex: Int,
        comment: String,
        imageUri: String?
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            if (existing == null) {
                // ახალი — id=0, ბაზა ავტომატურად მიანჭებს უნიკალურ id-ს
                val entry = WorkoutPlanEntry(
                    date = date,
                    weekIndex = weekIndex,
                    exerciseName = exerciseName,
                    exerciseWeight = actualWeight,
                    sets = actualSets,
                    reps = actualReps,
                    muscleGroup = muscleGroup,
                    dayOfWeek = dayIndex,
                    comment = comment,
                    imageUri = imageUri
                )
                workoutDao.insertWorkoutLog(entry)
            } else {
                // განახლება — არსებული id-ით
                val entry = existing.copy(
                    date = date,
                    weekIndex = weekIndex,
                    exerciseName = exerciseName,
                    exerciseWeight = actualWeight,
                    sets = actualSets,
                    reps = actualReps,
                    muscleGroup = muscleGroup,
                    dayOfWeek = dayIndex,
                    comment = comment,
                    imageUri = imageUri
                )
                workoutDao.updateWorkoutLog(entry)
            }
        }
    }

    fun updateExercisesByName(oldName: String, newName: String, muscleGroup: String, comment: String, imageUri: String?) {
        viewModelScope.launch(Dispatchers.IO) {
            workoutDao.updateExercisesByName(oldName, newName, muscleGroup, comment, imageUri)
        }
    }

    fun deleteExercisesByName(name: String) {
        viewModelScope.launch(Dispatchers.IO) {
            workoutDao.deleteExercisesByName(name)
        }
    }

    fun deleteExercise(entry: WorkoutPlanEntry) {
        viewModelScope.launch(Dispatchers.IO) {
            workoutDao.deleteExercise(entry)
        }
    }
}