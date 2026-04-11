import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.Room
import com.example.fitsync.data.db.AppDatabase
import com.example.fitsync.data.model.CalendarLog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import java.time.LocalDate

class CalendarViewModel(application: Application) : AndroidViewModel(application) {
    private val db = Room.databaseBuilder(
        application,
        AppDatabase::class.java, "fitsync-db"
    ).build()
    private val dao = db.calendarDao()

    // ფუნქცია, რომელიც აბრუნებს კონკრეტული დღის ვარჯიშებს
    fun getExercisesForDate(date: LocalDate): Flow<List<CalendarLog>> = dao.getLogsForDate(date)

    // ვარჯიშის "ლოგირება" (შენახვა)
    fun logWorkout(log: CalendarLog) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.insertWorkoutLog(log)
        }
    }
}