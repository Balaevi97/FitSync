package com.example.fitsync.util

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.annotation.RequiresPermission
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.fitsync.MainActivity
import com.example.fitsync.R

class WaterReminderReceiver : BroadcastReceiver() {

    @RequiresPermission(Manifest.permission.POST_NOTIFICATIONS)
    override fun onReceive(context: Context, intent: Intent) {
        val portionIndex = intent.getIntExtra("portion_index", 1)
        val totalCount = intent.getIntExtra("total_count", 1)
        val hour = intent.getIntExtra("hour", 0)
        val minute = intent.getIntExtra("minute", 0)
        val tag = intent.getStringExtra("tag")

        val prefs = context.getSharedPreferences("user_prefs", Context.MODE_PRIVATE)
        val enabled = prefs.getBoolean("water_reminder_enabled", false)
        val waterAmount = prefs.getFloat("water_liters", 0f)

        if (enabled && waterAmount > 0f) {
            val drunkAmount = (waterAmount / totalCount) * portionIndex
            val time = "%02d:%02d".format(hour, minute)
            val title = Strings.waterReminderTitle
            val message = Strings.waterReminderMessage(time, "%.1f".format(drunkAmount))
            showNotification(context, title, message)
        }

        if (tag != null) {
            WaterReminderScheduler.rescheduleNextDay(context, hour, minute, portionIndex, totalCount, tag)
        } else {
            WaterReminderScheduler.schedule(context)
        }
    }

    @RequiresPermission(Manifest.permission.POST_NOTIFICATIONS)
    private fun showNotification(context: Context, title: String, message: String) {
        val channelId = "water_reminder"

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Water Reminders",
                NotificationManager.IMPORTANCE_DEFAULT
            )
            val manager = context.getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }

        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPendingIntent = PendingIntent.getActivity(
            context,
            0,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_fitness_notification)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(contentPendingIntent)
            .build()

        NotificationManagerCompat.from(context)
            .notify(System.currentTimeMillis().toInt(), notification)
    }
}