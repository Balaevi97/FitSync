package com.example.fitsync.ui.plan

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.fitsync.data.db.AppDatabase
import com.example.fitsync.data.db.entry.WorkoutLogEntry
import com.example.fitsync.data.db.entry.WorkoutPlanEntry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.LocalDate

class WorkoutViewModel(application: Application) : AndroidViewModel(application) {
    private val workoutDao = AppDatabase.getDatabase(application).workoutDao()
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
                workoutDao.insertWorkoutLog(
                    WorkoutPlanEntry(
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
                )
            } else {
                workoutDao.updateWorkoutLog(
                    existing.copy(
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
                )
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

    fun getLogsForDate(date: LocalDate): Flow<List<WorkoutLogEntry>> {
        val dateLong = date.toEpochDay() * 86400000L
        return workoutDao.getWorkoutLogsForDate(dateLong)
    }

    fun initDayLogs(exercises: List<WorkoutPlanEntry>, date: LocalDate) {
        viewModelScope.launch(Dispatchers.IO) {
            val dateLong = date.toEpochDay() * 86400000L
            val existing = workoutDao.getWorkoutLogsForDate(dateLong).first()
            val existingByName = existing.associateBy { it.exerciseName }

            exercises.forEach { exercise ->
                val existingLog = existingByName[exercise.exerciseName]
                if (existingLog == null) {
                    workoutDao.insertLog(
                        WorkoutLogEntry(
                            exerciseName = exercise.exerciseName,
                            dayOfWeek = exercise.dayOfWeek,
                            exerciseWeight = exercise.exerciseWeight,
                            sets = exercise.sets,
                            reps = exercise.reps,
                            muscleGroup = exercise.muscleGroup,
                            isCompleted = false,
                            date = dateLong
                        )
                    )
                } else if (
                    existingLog.exerciseWeight != exercise.exerciseWeight ||
                    existingLog.sets != exercise.sets ||
                    existingLog.reps != exercise.reps ||
                    existingLog.muscleGroup != exercise.muscleGroup ||
                    existingLog.dayOfWeek != exercise.dayOfWeek
                ) {
                    // დღე ჯერ არ დასრულებულა (24:00), ამიტომ გეგმაში ცვლილება აისახება დღევანდელ ლოგში
                    workoutDao.updateLogDetails(
                        name = exercise.exerciseName,
                        date = dateLong,
                        weight = exercise.exerciseWeight,
                        sets = exercise.sets,
                        reps = exercise.reps,
                        muscleGroup = exercise.muscleGroup,
                        dayOfWeek = exercise.dayOfWeek
                    )
                }
            }
        }
    }

    fun toggleCompletion(exerciseName: String, date: LocalDate, currentValue: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            val dateLong = date.toEpochDay() * 86400000L
            workoutDao.updateCompletion(exerciseName, dateLong, !currentValue)
        }
    }
}
