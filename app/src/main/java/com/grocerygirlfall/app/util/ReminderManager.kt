// File: util/ReminderManager.kt
package com.grocerygirlfall.app.util

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import com.grocerygirlfall.app.receiver.ReminderReceiver

object ReminderManager {

    private const val REQUEST_CODE = 2001
    private const val ONE_WEEK_MS = 7L * 24 * 60 * 60 * 1000

    /**
     * Returns true if the app is currently allowed to schedule EXACT alarms.
     * On API < 31 exact alarms are always permitted (normal permission).
     */
    fun canScheduleExactAlarms(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            alarmManager.canScheduleExactAlarms()
        } else {
            true
        }
    }

    /**
     * Builds the Settings intent that lets the user grant the
     * "Alarms & reminders" special permission. Only relevant on API 31+.
     */
    fun buildExactAlarmSettingsIntent(context: Context): Intent {
        return Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
            data = Uri.parse("package:${context.packageName}")
        }
    }

    fun scheduleReminder(
        context: Context,
        triggerAtMs: Long,
        message: String? = null,
        repeatWeekly: Boolean = false
    ) {
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            if (message != null) putExtra(ReminderReceiver.EXTRA_MESSAGE, message)
            putExtra(ReminderReceiver.EXTRA_REPEAT_WEEKLY, repeatWeekly)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

        when {
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
                if (alarmManager.canScheduleExactAlarms()) {
                    alarmManager.setExactAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        triggerAtMs,
                        pendingIntent
                    )
                } else {
                    // Exact-alarm permission not granted: fall back to an
                    // inexact alarm so the reminder still fires (possibly a
                    // little late) instead of silently never firing.
                    alarmManager.set(AlarmManager.RTC_WAKEUP, triggerAtMs, pendingIntent)
                }
            }
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.M -> {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAtMs,
                    pendingIntent
                )
            }
            else -> {
                alarmManager.setExact(AlarmManager.RTC_WAKEUP, triggerAtMs, pendingIntent)
            }
        }
    }

    /** Re-schedules a weekly-repeating reminder for 7 days after it last fired. */
    fun rescheduleWeekly(context: Context, lastTriggerMs: Long, message: String?) {
        scheduleReminder(context, lastTriggerMs + ONE_WEEK_MS, message, repeatWeekly = true)
    }

    fun cancelReminder(context: Context) {
        val intent = Intent(context, ReminderReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        alarmManager.cancel(pendingIntent)
    }
}
