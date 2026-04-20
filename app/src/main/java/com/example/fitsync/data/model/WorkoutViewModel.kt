import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.Room
import com.example.fitsync.data.db.AppDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class WorkoutViewModel(application: Application) : AndroidViewModel(application) {
    private val db = Room.databaseBuilder(
        application,
        AppDatabase::class.java, "fitsync-db"
    ).fallbackToDestructiveMigration(false)
        .build()

    private val workoutDao = db.workoutDao()

    fun saveWorkoutName(existing: WorkoutList?, name: String, uri: String?) {
        viewModelScope.launch(Dispatchers.IO) {
            val entry =
                existing?.copy(name = name, imageUri = uri) ?: WorkoutList(name = name, imageUri = uri)
            workoutDao.insertWorkoutList(entry)
        }
    }

    fun deleteWorkoutName(item: WorkoutList) {
        viewModelScope.launch(Dispatchers.IO) { workoutDao.insertWorkoutList(item) }
    }

}
