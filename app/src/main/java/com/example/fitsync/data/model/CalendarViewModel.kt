import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.Room
import com.example.fitsync.data.db.AppDatabase
import com.example.fitsync.data.model.WorkoutLog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import java.time.LocalDate

class CalendarViewModel(application: Application) : AndroidViewModel(application) {
    private val db = Room.databaseBuilder(
        application,
        AppDatabase::class.java, "fitsync-db"
    ).fallbackToDestructiveMigration(false)
        .build()
    private val dao = db.workoutDao()

    fun getExercisesForDate(date: Long): Flow<List<WorkoutLog>> = dao.getLogsForDate(date)

    fun logWorkout(log: WorkoutLog) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.insertWorkoutLog(log)
        }
    }
}