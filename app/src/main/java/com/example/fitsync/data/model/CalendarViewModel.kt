import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.Room
import com.example.fitsync.data.db.AppDatabase
import com.example.fitsync.data.model.WorkoutEntry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class CalendarViewModel(application: Application) : AndroidViewModel(application) {
    private val db = Room.databaseBuilder(
        application,
        AppDatabase::class.java, "fitsync-db"
    ).fallbackToDestructiveMigration(false)
        .build()
    private val dao = db.workoutDao()

    fun getExercisesForDate(date: Long): Flow<List<WorkoutEntry>> = dao.getLogsForDate(date)

    fun logWorkout(log: WorkoutEntry) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.insertWorkoutLog(log)
        }
    }
}