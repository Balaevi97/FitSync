import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.fitsync.data.db.AppDatabase
import com.example.fitsync.data.db.entry.WorkoutPlanEntry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

 class WorkoutViewModel(application: Application) : AndroidViewModel(application) {
     private val db = AppDatabase.getDatabase(application)
    private val workoutDao = db.workoutDao()


    fun addWorkouts(existing: WorkoutPlanEntry?, date: Long, weekIndex: Int, exerciseName: String, actualWeight: Double, actualSets: Int, actualReps: Int, muscleGroup: String, dayIndex: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            val entry =
                existing?.copy(date = date, weekIndex = weekIndex, exerciseName = exerciseName, exerciseWeight = actualWeight, sets = actualSets, reps = actualReps, muscleGroup = muscleGroup, dayOfWeek = dayIndex) ?:
                WorkoutPlanEntry(date = date, weekIndex = weekIndex, exerciseName = exerciseName, exerciseWeight = actualWeight, sets = actualSets, reps = actualReps, muscleGroup = muscleGroup, dayOfWeek = dayIndex)
            workoutDao.insertWorkoutLog(entry)
        }
    }


}
