// File: util/PreferenceManager.kt
package com.grocerygirlfall.app.util

import android.content.Context
import android.content.SharedPreferences
import androidx.appcompat.app.AppCompatDelegate

/**
 * Manages app preferences using SharedPreferences.
 * Handles theme settings persistence.
 */
class PreferenceManager(context: Context) {

    private val prefs: SharedPreferences = context.getSharedPreferences(
        PREFS_NAME, Context.MODE_PRIVATE
    )

    /**
     * Get the current theme mode.
     * Returns one of: AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM,
     *                 AppCompatDelegate.MODE_NIGHT_NO,
     *                 AppCompatDelegate.MODE_NIGHT_YES
     */
    fun getThemeMode(): Int {
        return prefs.getInt(KEY_THEME_MODE, AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)
    }

    /**
     * Set the theme mode and persist it.
     */
    fun setThemeMode(mode: Int) {
        prefs.edit().putInt(KEY_THEME_MODE, mode).apply()
    }

    /**
     * Check if dark mode is currently active.
     */
    fun isDarkMode(): Boolean {
        return getThemeMode() == AppCompatDelegate.MODE_NIGHT_YES
    }

    companion object {
        private const val PREFS_NAME = "grocery_girl_fall_prefs"
        private const val KEY_THEME_MODE = "theme_mode"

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