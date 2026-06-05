import android.content.Context
import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.example.fitsync.util.AppLanguage
import com.example.fitsync.util.LanguageConfig

object WaterReminderScheduler {

    fun schedule(context: Context, totalWater: Double) {
        val workManager = WorkManager.getInstance(context)

        // გავაუქმოთ ძველი
        workManager.cancelAllWorkByTag("water_reminder")

        val portion = totalWater / 3
        val isGeorgian = LanguageConfig.currentLanguage == AppLanguage.GEORGIAN

        // 12:00 — დალიე 1 პორცია
        scheduleAt(workManager, hour = 12, minute = 0,
            waterAmount = totalWater.toFloat(),
            drunkAmount = portion.toFloat(),
            isGeorgian = isGeorgian,
            tag = "water_12"
        )

        // 16:00 — დალიე 2 პორცია
        scheduleAt(workManager, hour = 16, minute = 0,
            waterAmount = totalWater.toFloat(),
            drunkAmount = (portion * 2).toFloat(),
            isGeorgian = isGeorgian,
            tag = "water_16"
        )

        // 20:00 — დალიე 3 პორცია
        scheduleAt(workManager, hour = 20, minute = 0,
            waterAmount = totalWater.toFloat(),
            drunkAmount = totalWater.toFloat(),
            isGeorgian = isGeorgian,
            tag = "water_20"
        )
    }

    private fun scheduleAt(
        workManager: WorkManager,
        hour: Int,
        minute: Int,
        waterAmount: Float,
        drunkAmount: Float,
        isGeorgian: Boolean,
        tag: String
    ) {
        val now = java.util.Calendar.getInstance()
        val target = java.util.Calendar.getInstance().apply {
            set(java.util.Calendar.HOUR_OF_DAY, hour)
            set(java.util.Calendar.MINUTE, minute)
            set(java.util.Calendar.SECOND, 0)
        }

        // თუ დრო გავიდა, ხვალ გამოვიდეს
        if (target.before(now)) {
            target.add(java.util.Calendar.DAY_OF_MONTH, 1)
        }

        val delay = target.timeInMillis - now.timeInMillis

        val data = Data.Builder()
            .putFloat("water_amount", waterAmount)
            .putFloat("drunk_amount", drunkAmount)
            .putBoolean("is_georgian", isGeorgian)
            .build()

        val request = OneTimeWorkRequestBuilder<WaterReminderWorker>()
            .setInitialDelay(delay, java.util.concurrent.TimeUnit.MILLISECONDS)
            .setInputData(data)
            .addTag("water_reminder")
            .addTag(tag)
            .build()

        workManager.enqueueUniqueWork(tag, ExistingWorkPolicy.REPLACE, request)
    }
}