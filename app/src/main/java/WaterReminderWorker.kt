import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.annotation.RequiresPermission
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.work.Worker
import androidx.work.WorkerParameters
import com.example.fitsync.R

class WaterReminderWorker(
    context: Context,
    params: WorkerParameters
) : Worker(context, params) {

    @RequiresPermission(Manifest.permission.POST_NOTIFICATIONS)
    override fun doWork(): Result {
        val waterAmount = inputData.getFloat("water_amount", 0f)
        val drunkAmount = inputData.getFloat("drunk_amount", 0f)
        val isGeorgian = inputData.getBoolean("is_georgian", true)

        val title: String
        val message: String

        if (isGeorgian) {
            title = "💧 წყლის შეხსენება"
            message = "უკვე დალიე ${"%.1f".format(drunkAmount)} ლიტრი — დარჩა ${"%.1f".format(waterAmount - drunkAmount)} ლიტრი"
        } else {
            title = "💧 Water Reminder"
            message = "You've drunk ${"%.1f".format(drunkAmount)}L — ${"%.1f".format(waterAmount - drunkAmount)}L remaining"
        }

        showNotification(title, message)
        return Result.success()
    }

    @RequiresPermission(Manifest.permission.POST_NOTIFICATIONS)
    private fun showNotification(title: String, message: String) {
        val channelId = "water_reminder"

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Water Reminders",
                NotificationManager.IMPORTANCE_DEFAULT
            )
            val manager = applicationContext.getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }

        val notification = NotificationCompat.Builder(applicationContext, channelId)
            .setSmallIcon(R.drawable.ic_water) // შენი იკონი
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(applicationContext)
            .notify(System.currentTimeMillis().toInt(), notification)
    }
}