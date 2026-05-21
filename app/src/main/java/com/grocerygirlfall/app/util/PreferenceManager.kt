package com.grocerygirlfall.app.util

import android.content.Context
import android.content.SharedPreferences
import androidx.appcompat.app.AppCompatDelegate

class PreferenceManager(context: Context) {

    private val prefs: SharedPreferences = context.getSharedPreferences(
        PREFS_NAME, Context.MODE_PRIVATE
    )

    fun getThemeMode(): Int {
        return prefs.getInt(KEY_THEME_MODE, AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)
    }

    fun setThemeMode(mode: Int) {
        prefs.edit().putInt(KEY_THEME_MODE, mode).apply()
    }

    fun isDarkMode(): Boolean {
        return getThemeMode() == AppCompatDelegate.MODE_NIGHT_YES
    }

    /** Persists the scheduled reminder epoch milliseconds for boot-restore. */
    fun setReminderTimeMs(timeMs: Long) {
        prefs.edit().putLong(KEY_REMINDER_TIME_MS, timeMs).apply()
    }

    fun getReminderTimeMs(): Long {
        return prefs.getLong(KEY_REMINDER_TIME_MS, 0L)
    }

    fun clearReminderTimeMs() {
        prefs.edit().remove(KEY_REMINDER_TIME_MS).apply()
    }

    companion object {
        private const val PREFS_NAME = "grocery_girl_fall_prefs"
        private const val KEY_THEME_MODE = "theme_mode"
        private const val KEY_REMINDER_TIME_MS = "reminder_time_ms"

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
