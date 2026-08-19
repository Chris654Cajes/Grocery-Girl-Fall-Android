// File: util/NotificationHelper.kt
package com.grocerygirlfall.app.util

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.grocerygirlfall.app.R

/**
 * Single source of truth for notification channels and IDs.
 *
 * IMPORTANT FIX: previously, the reminder channel was only created lazily
 * inside the BroadcastReceiver right before firing a notification. On some
 * OEM skins / cold-boot paths that first `createNotificationChannel` call can
 * race with the `notify()` call, or run in a process where the channel was
 * never actually registered with system settings yet, silently dropping the
 * notification. Channels are now created once, eagerly, from Application
 * startup AND defensively again from MainActivity — creating an existing
 * channel is a safe no-op, so this can never do harm and always guarantees
 * the channel exists before any notify() call.
 */
object NotificationHelper {

    const val CHANNEL_REMINDERS = "grocery_reminders"
    const val CHANNEL_GAMIFICATION = "grocery_gamification"

    const val NOTIFICATION_ID_REMINDER = 1001
    const val NOTIFICATION_ID_LEVEL_UP = 1002
    const val NOTIFICATION_ID_ACHIEVEMENT = 1003
    const val NOTIFICATION_ID_QUEST = 1004

    fun createChannels(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val reminderChannel = NotificationChannel(
            CHANNEL_REMINDERS,
            context.getString(R.string.notification_channel_reminders_name),
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = context.getString(R.string.notification_channel_reminders_desc)
            enableVibration(true)
        }

        val gamificationChannel = NotificationChannel(
            CHANNEL_GAMIFICATION,
            context.getString(R.string.notification_channel_gamification_name),
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = context.getString(R.string.notification_channel_gamification_desc)
        }

        manager.createNotificationChannels(listOf(reminderChannel, gamificationChannel))
    }

    fun areNotificationsEnabled(context: Context): Boolean {
        return NotificationManagerCompat.from(context).areNotificationsEnabled()
    }

    fun notify(context: Context, id: Int, notification: android.app.Notification) {
        if (!areNotificationsEnabled(context)) return
        try {
            NotificationManagerCompat.from(context).notify(id, notification)
        } catch (e: SecurityException) {
            // POST_NOTIFICATIONS not granted at the OS level; nothing more we can do.
        }
    }

    fun buildGamificationNotification(
        context: Context,
        title: String,
        message: String
    ): android.app.Notification {
        return NotificationCompat.Builder(context, CHANNEL_GAMIFICATION)
            .setSmallIcon(R.drawable.ic_trophy)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()
    }
}
