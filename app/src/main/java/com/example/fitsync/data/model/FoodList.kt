import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate

@Entity(tableName = "food_list")
data class FoodList(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val imageUri: String? = null,
    var date: LocalDate = LocalDate.now(),
    var protein: Double = 0.0,
    var carbs: Double = 0.0,
    var fat: Double = 0.0,
    var caloriesForProtein: Double = 0.0,
    var caloriesForFat: Double = 0.0,
    var caloriesForCarbs: Double = 0.0,
    var weight: Double = 0.0,
    var quantity: Int = 0,
    var totalCalories: Double = 0.0
)