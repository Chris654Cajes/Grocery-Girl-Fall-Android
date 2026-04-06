// File: ui/viewmodel/GroceryViewModel.kt
package com.grocerygirlfall.app.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.grocerygirlfall.app.data.database.AppDatabase
import com.grocerygirlfall.app.data.entity.GroceryItem
import com.grocerygirlfall.app.data.repository.GroceryRepository
import kotlinx.coroutines.launch

/**
 * ViewModel for the grocery list feature.
 * Handles all UI-related data operations and business logic.
 */
class GroceryViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: GroceryRepository
    val allItems: LiveData<List<GroceryItem>>
    val itemCount: LiveData<Int>

    // LiveData for the last deleted item (for undo functionality)
    private val _lastDeletedItem = MutableLiveData<GroceryItem?>()
    val lastDeletedItem: LiveData<GroceryItem?> = _lastDeletedItem

    // LiveData for showing snackbar messages
    private val _snackbarMessage = MutableLiveData<String>()
    val snackbarMessage: LiveData<String> = _snackbarMessage

    init {
        val groceryDao = AppDatabase.getDatabase(application).groceryDao()
        repository = GroceryRepository(groceryDao)
        allItems = repository.allItems
        itemCount = repository.itemCount
    }

    /**
     * Add a new grocery item.
     *
     * @param name The name of the item
     * @param quantity Optional quantity (if using quantity mode)
     * @param measurement Optional measurement unit (if using measurement mode)
     * @param measurementValue Optional numeric value for the measurement
     */
    fun addItem(name: String, quantity: Int? = null, measurement: String? = null, measurementValue: Double? = null) {
        if (name.isBlank()) {
            _snackbarMessage.value = "Item name cannot be empty"
            return
        }

        val item = GroceryItem(
            name = name.trim(),
            quantity = quantity,
            measurement = measurement,
            measurementValue = measurementValue
        )
        viewModelScope.launch {
            repository.insert(item)
            _snackbarMessage.value = "Item added successfully"
        }
    }

    /**
     * Update an existing grocery item.
     *
     * @param item The item with updated values
     */
    fun updateItem(item: GroceryItem) {
        if (item.name.isBlank()) {
            _snackbarMessage.value = "Item name cannot be empty"
            return
        }

        viewModelScope.launch {
            repository.update(item)
            _snackbarMessage.value = "Item updated successfully"
        }
    }

    /**
     * Delete a grocery item.
     * The deleted item is stored for potential undo.
     *
     * @param item The item to delete
     */
    fun deleteItem(item: GroceryItem) {
        viewModelScope.launch {
            _lastDeletedItem.value = item
            repository.delete(item)
            _snackbarMessage.value = "Item deleted"
        }
    }

    /**
     * Undo the last deletion.
     */
    fun undoDelete() {
        val deletedItem = _lastDeletedItem.value ?: return
        viewModelScope.launch {
            repository.insert(deletedItem)
            _lastDeletedItem.value = null
            _snackbarMessage.value = "Item restored"
        }
    }

    /**
     * Clear all grocery items.
     */
    fun clearAllItems() {
        viewModelScope.launch {
            repository.clearAll()
            _snackbarMessage.value = "All items cleared"
        }
    }

    /**
     * Toggle the cart status of a grocery item.
     *
     * @param item The item to toggle
     */
    fun toggleCartStatus(item: GroceryItem) {
        viewModelScope.launch {
            repository.toggleCartStatus(item)
        }
    }

    /**
     * Get a grocery item by its ID.
     *
     * @param id The ID of the item
     * @param callback Called with the item when retrieved
     */
    fun getItemById(id: Long, callback: (GroceryItem?) -> Unit) {
        viewModelScope.launch {
            val item = repository.getItemById(id)
            callback(item)
        }
    }

    /**
     * Reset the snackbar message after it's been consumed.
     */
    fun resetSnackbarMessage() {
        _snackbarMessage.value = null
    }
}