// File: GroceryGirlFallApp.kt
package com.grocerygirlfall.app

import android.app.Application
import androidx.appcompat.app.AppCompatDelegate
import com.grocerygirlfall.app.util.NotificationHelper

class GroceryGirlFallApp : Application() {

    override fun onCreate() {
        super.onCreate()

        // Arcade Quest is dark-mode only.
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)

        // Create notification channels once, eagerly, at process start so
        // they always exist before any notify() call fires later.
        NotificationHelper.createChannels(this)
    }
}
