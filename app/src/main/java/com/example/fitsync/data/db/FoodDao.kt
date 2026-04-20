import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface FoodDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFood(entry: FoodEntry)

    @Update
    suspend fun updateFood(entry: FoodEntry)

    @Delete
    suspend fun deleteFood(entry: FoodEntry)

    @Query("SELECT * FROM nutrition_history ORDER BY date DESC")
    fun getAllFood(): Flow<List<FoodEntry>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFoodName(entry: FoodList)

    @Update(onConflict = OnConflictStrategy.REPLACE)
    suspend fun updateFoodName(entry: FoodList)

    @Delete
    suspend fun deleteFoodName(entry: FoodList)

    @Query("SELECT * FROM food_list ORDER BY date DESC")
    fun getAllFoodNames(): Flow<List<FoodList>>
}