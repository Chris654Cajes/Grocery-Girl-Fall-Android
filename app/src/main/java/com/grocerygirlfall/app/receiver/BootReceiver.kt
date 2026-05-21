package com.grocerygirlfall.app.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.grocerygirlfall.app.util.ReminderManager
import com.grocerygirlfall.app.util.PreferenceManager

class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED ||
            intent.action == "android.intent.action.LOCKED_BOOT_COMPLETED"
        ) {
            val prefs = PreferenceManager.getInstance(context)
            val savedTimeMs = prefs.getReminderTimeMs()
            if (savedTimeMs > System.currentTimeMillis()) {
                ReminderManager.scheduleReminder(context, savedTimeMs)
            }
        }
    }
}
