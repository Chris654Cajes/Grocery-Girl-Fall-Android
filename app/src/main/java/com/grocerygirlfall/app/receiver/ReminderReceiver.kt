// File: receiver/ReminderReceiver.kt
package com.grocerygirlfall.app.receiver

import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.grocerygirlfall.app.R
import com.grocerygirlfall.app.ui.activity.MainActivity
import com.grocerygirlfall.app.util.NotificationHelper
import com.grocerygirlfall.app.util.PreferenceManager
import com.grocerygirlfall.app.util.ReminderManager

class ReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        // Defensive: guarantee the channel exists even if this is a cold
        // process start where Application.onCreate hasn't run the eager
        // channel-creation path yet (channel creation is always a safe no-op
        // if it already exists).
        NotificationHelper.createChannels(context)

        val tapIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context, 0, tapIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notificationMessage = intent.getStringExtra(EXTRA_MESSAGE)
            ?: context.getString(R.string.reminder_message)

        val notification = NotificationCompat.Builder(context, NotificationHelper.CHANNEL_REMINDERS)
            .setSmallIcon(R.drawable.ic_alarm)
            .setContentTitle(context.getString(R.string.reminder_notification_title))
            .setContentText(notificationMessage)
            .setStyle(NotificationCompat.BigTextStyle().bigText(notificationMessage))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        NotificationHelper.notify(context, NotificationHelper.NOTIFICATION_ID_REMINDER, notification)

        // Weekly repeat: reschedule the next occurrence.
        val repeatWeekly = intent.getBooleanExtra(EXTRA_REPEAT_WEEKLY, false)
        if (repeatWeekly) {
            val prefs = PreferenceManager.getInstance(context)
            val lastTrigger = System.currentTimeMillis()
            ReminderManager.rescheduleWeekly(context, lastTrigger, notificationMessage)
            prefs.setReminderTimeMs(lastTrigger + 7L * 24 * 60 * 60 * 1000)
            prefs.setReminderRepeatWeekly(true)
        }
    }

    companion object {
        const val EXTRA_MESSAGE = "extra_reminder_message"
        const val EXTRA_REPEAT_WEEKLY = "extra_repeat_weekly"
    }
}
