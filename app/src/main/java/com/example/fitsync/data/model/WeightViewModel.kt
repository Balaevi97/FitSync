import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.Room
import com.example.fitsync.data.db.AppDatabase
import com.example.fitsync.data.model.WeightEntry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import java.time.LocalDate

class WeightViewModel(application: Application) : AndroidViewModel(application) {
    private val db = Room.databaseBuilder(
        application,
        AppDatabase::class.java, "fitsync-db"
    ).fallbackToDestructiveMigration(false)
        .build()
    private val dao = db.weightDao()
    val weightHistory: Flow<List<WeightEntry>> = dao.getAllWeights()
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
}