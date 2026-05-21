package com.grocerygirlfall.app.util

import android.content.Context
import androidx.appcompat.app.AppCompatDelegate

object ThemeManager {

    /**
     * Toggles between light and dark (alien neon) mode.
     * Persists the new mode via PreferenceManager.
     * Returns true if the new mode is dark.
     */
    fun toggle(context: Context): Boolean {
        val prefs = PreferenceManager.getInstance(context)
        val newMode = if (prefs.isDarkMode()) {
            AppCompatDelegate.MODE_NIGHT_NO
        } else {
            AppCompatDelegate.MODE_NIGHT_YES
        }
        prefs.setThemeMode(newMode)
        AppCompatDelegate.setDefaultNightMode(newMode)
        return newMode == AppCompatDelegate.MODE_NIGHT_YES
    }

    fun apply(context: Context) {
        val prefs = PreferenceManager.getInstance(context)
        AppCompatDelegate.setDefaultNightMode(prefs.getThemeMode())
    }
}
