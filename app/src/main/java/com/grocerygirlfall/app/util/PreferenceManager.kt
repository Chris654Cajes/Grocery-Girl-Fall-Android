// File: util/PreferenceManager.kt
package com.grocerygirlfall.app.util

import android.content.Context
import android.content.SharedPreferences

class PreferenceManager(context: Context) {

    private val prefs: SharedPreferences = context.getSharedPreferences(
        PREFS_NAME, Context.MODE_PRIVATE
    )

    /** Persists the scheduled reminder epoch milliseconds for boot-restore. */
    fun setReminderTimeMs(timeMs: Long) {
        prefs.edit().putLong(KEY_REMINDER_TIME_MS, timeMs).apply()
    }

    fun getReminderTimeMs(): Long {
        return prefs.getLong(KEY_REMINDER_TIME_MS, 0L)
    }

    fun setReminderMessage(message: String) {
        prefs.edit().putString(KEY_REMINDER_MESSAGE, message).apply()
    }

    fun getReminderMessage(): String? {
        return prefs.getString(KEY_REMINDER_MESSAGE, null)
    }

    fun setReminderRepeatWeekly(repeat: Boolean) {
        prefs.edit().putBoolean(KEY_REMINDER_REPEAT, repeat).apply()
    }

    fun getReminderRepeatWeekly(): Boolean {
        return prefs.getBoolean(KEY_REMINDER_REPEAT, false)
    }

    fun isDarkMode(): Boolean {
        return prefs.getInt(KEY_THEME_MODE, 0) == 3
    }

    fun setThemeMode(mode: Int) {
        prefs.edit().putInt(KEY_THEME_MODE, mode).apply()
    }

    fun isFirstRun(): Boolean {
        return prefs.getBoolean(KEY_FIRST_RUN, true)
    }

    fun setFirstRunCompleted() {
        prefs.edit().putBoolean(KEY_FIRST_RUN, false).apply()
    }

    companion object {
        private const val PREFS_NAME = "grocery_girl_fall_prefs"
        private const val KEY_REMINDER_TIME_MS = "reminder_time_ms"
        private const val KEY_REMINDER_MESSAGE = "reminder_message"
        private const val KEY_REMINDER_REPEAT = "reminder_repeat_weekly"
        private const val KEY_THEME_MODE = "theme_mode"
        private const val KEY_FIRST_RUN = "first_run"

        @Volatile
        private var INSTANCE: PreferenceManager? = null

        fun getInstance(context: Context): PreferenceManager {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: PreferenceManager(context.applicationContext).also {
                    INSTANCE = it
                }
            }
        }
    }
}
