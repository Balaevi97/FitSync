import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.fitsync.data.model.CalendarLog
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

@Dao
interface CalendarDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorkoutLog(log: CalendarLog)

    @Query("SELECT * FROM workout_logs WHERE date = :date")
    fun getLogsForDate(date: LocalDate): Flow<List<CalendarLog>>

    @Query("SELECT * FROM workout_logs")
    fun getAllLogs(): Flow<List<CalendarLog>>
}