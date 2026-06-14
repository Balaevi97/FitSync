package com.example.fitsync.util

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import java.util.Calendar

object WaterReminderScheduler {

    private const val MAX_SLOTS = 20

    fun schedule(context: Context) {
        val prefs = context.getSharedPreferences("user_prefs", Context.MODE_PRIVATE)
        val enabled = prefs.getBoolean("water_reminder_enabled", false)
        val times = parseTimes(prefs.getString("water_custom_times", "") ?: "")

        if (enabled && times.isNotEmpty()) {
            val total = times.size
            times.forEachIndexed { index, (hour, minute) ->
                scheduleAt(
                    context,
                    hour = hour,
                    minute = minute,
                    portionIndex = index + 1,
                    totalCount = total,
                    tag = "water_custom_$index"
                )
            }
            for (index in total until MAX_SLOTS) {
                cancelAlarm(context, "water_custom_$index")
            }
        } else {
            for (index in 0 until MAX_SLOTS) {
                cancelAlarm(context, "water_custom_$index")
            }
        }
    }

    // Reschedules only this one alarm for tomorrow at the same time, instead of
    // recomputing all alarms from "now". A full recompute can overwrite a not-yet-fired
    // today alarm (e.g. 12:00) with tomorrow's time if Doze defers another alarm's
    // fire past it, causing today's reminder to be silently skipped.
    fun rescheduleNextDay(
        context: Context,
        hour: Int,
        minute: Int,
        portionIndex: Int,
        totalCount: Int,
        tag: String
    ) {
        val target = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            add(Calendar.DAY_OF_MONTH, 1)
        }

        scheduleExact(context, target, hour, minute, portionIndex, totalCount, tag)
    }

    private fun cancelAlarm(context: Context, tag: String) {
        val intent = Intent(context, WaterReminderReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            tag.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_NO_CREATE
        )

        if (pendingIntent != null) {
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            alarmManager.cancel(pendingIntent)
            pendingIntent.cancel()
        }
    }

    private fun scheduleAt(
        context: Context,
        hour: Int,
        minute: Int,
        portionIndex: Int,
        totalCount: Int,
        tag: String
    ) {
        val now = Calendar.getInstance()
        val target = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        if (target.before(now)) {
            target.add(Calendar.DAY_OF_MONTH, 1)
        }

        scheduleExact(context, target, hour, minute, portionIndex, totalCount, tag)
    }

    private fun scheduleExact(
        context: Context,
        target: Calendar,
        hour: Int,
        minute: Int,
        portionIndex: Int,
        totalCount: Int,
        tag: String
    ) {
        val intent = Intent(context, WaterReminderReceiver::class.java).apply {
            putExtra("portion_index", portionIndex)
            putExtra("total_count", totalCount)
            putExtra("hour", hour)
            putExtra("minute", minute)
            putExtra("tag", tag)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            tag.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

        if (!alarmManager.canScheduleExactAlarms()) {
            alarmManager.set(AlarmManager.RTC_WAKEUP, target.timeInMillis, pendingIntent)
            return
        }

        alarmManager.setExactAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            target.timeInMillis,
            pendingIntent
        )
    }

    private fun parseTimes(stored: String): List<Pair<Int, Int>> {
        if (stored.isBlank()) return emptyList()
        return stored.split(",").mapNotNull { entry ->
            val parts = entry.split(":")
            val hour = parts.getOrNull(0)?.toIntOrNull()
            val minute = parts.getOrNull(1)?.toIntOrNull()
            if (hour != null && minute != null) hour to minute else null
        }
    }
}