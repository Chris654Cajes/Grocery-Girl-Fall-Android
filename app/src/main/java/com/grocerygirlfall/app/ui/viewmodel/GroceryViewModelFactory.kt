// File: ui/viewmodel/GroceryViewModelFactory.kt
package com.grocerygirlfall.app.ui.viewmodel

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider

/**
 * Factory for creating GroceryViewModel instances.
 * Required because GroceryViewModel takes an Application parameter.
 */
class GroceryViewModelFactory(
    private val application: Application
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(GroceryViewModel::class.java)) {
            return GroceryViewModel(application) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}