import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.Room
import com.example.fitsync.data.db.AppDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
class NutritionViewModel(application: Application) : AndroidViewModel(application) {
    private val db = Room.databaseBuilder(
        application,
        AppDatabase::class.java, "fitsync-db"
    ).fallbackToDestructiveMigration()
        .build()

    private val foodDao = db.foodDao()
    private val workoutDao = db.workoutDao()

    val foodHistory: Flow<List<FoodEntry>> = foodDao.getAllFood()
    val foodNames: Flow<List<FoodList>> = foodDao.getAllFoodNames()
    val workoutNames: Flow<List<WorkoutList>> = workoutDao.getAllWorkoutList()

    fun addFood(entry: FoodEntry) {
        viewModelScope.launch(Dispatchers.IO) {
            foodDao.insertFood(entry)
        }
    }

    fun updateFood(entry: FoodEntry) {
        viewModelScope.launch(Dispatchers.IO) {
            foodDao.updateFood(entry)
        }
    }

    fun deleteFood(entry: FoodEntry) {
        viewModelScope.launch(Dispatchers.IO) {
            foodDao.deleteFood(entry)
        }
    }

    fun addFoodName(name: String) {
        viewModelScope.launch(Dispatchers.IO) {
            foodDao.insertFoodName(FoodList(name = name))
        }
    }

    fun addWorkoutName(name: String) {
        viewModelScope.launch(Dispatchers.IO) {
            workoutDao.insertWorkoutList(WorkoutList(name = name))
        }
    }

    fun saveFoodName(existing: FoodList?, name: String, uri: String?) {
        viewModelScope.launch(Dispatchers.IO) {
            val entry =
                existing?.copy(name = name, imageUri = uri) ?: FoodList(name = name, imageUri = uri)
            foodDao.insertFoodName(entry)
        }
    }

    fun deleteFoodName(item: FoodList) {
        viewModelScope.launch(Dispatchers.IO) { foodDao.deleteFoodName(item) }
    }

    fun saveWorkoutName(existing: WorkoutList?, name: String, uri: String?) {
        viewModelScope.launch(Dispatchers.IO) {
            val entry =
                existing?.copy(name = name, imageUri = uri) ?: WorkoutList(name = name, imageUri = uri)
            workoutDao.insertWorkoutList(entry)
        }
    }

    fun deleteWorkoutName(item: WorkoutList) {
        viewModelScope.launch(Dispatchers.IO) { workoutDao.deleteWorkoutName(item) }
    }
}