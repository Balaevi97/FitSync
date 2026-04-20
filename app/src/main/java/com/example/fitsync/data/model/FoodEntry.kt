import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate

@Entity(tableName = "nutrition_history")
data class FoodEntry(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val foodName: String,
    val eatingTime: String,
    val quantity: Int,
    val grams: Double,
    val protein: Double,
    val fat: Double,
    val carbs: Double,
    var dayIndex: Int = 0,
    val date: LocalDate = LocalDate.now()
)