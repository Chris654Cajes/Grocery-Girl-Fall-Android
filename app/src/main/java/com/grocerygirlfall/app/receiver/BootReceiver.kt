// File: receiver/BootReceiver.kt
package com.grocerygirlfall.app.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.grocerygirlfall.app.util.NotificationHelper
import com.grocerygirlfall.app.util.PreferenceManager
import com.grocerygirlfall.app.util.ReminderManager

class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED ||
            intent.action == "android.intent.action.LOCKED_BOOT_COMPLETED" ||
            intent.action == Intent.ACTION_MY_PACKAGE_REPLACED
        ) {
            // Channels must exist before any post-boot notification can fire.
            NotificationHelper.createChannels(context)

            val prefs = PreferenceManager.getInstance(context)
            val savedTimeMs = prefs.getReminderTimeMs()
            if (savedTimeMs > System.currentTimeMillis()) {
                ReminderManager.scheduleReminder(
                    context,
                    savedTimeMs,
                    prefs.getReminderMessage(),
                    repeatWeekly = prefs.getReminderRepeatWeekly()
                )
            }
        }
    }
}
