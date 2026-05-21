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

class GroceryViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: GroceryRepository
    val allItems: LiveData<List<GroceryItem>>
    val itemCount: LiveData<Int>

    private val _lastDeletedItem = MutableLiveData<GroceryItem?>(null)
    val lastDeletedItem: LiveData<GroceryItem?> = _lastDeletedItem

    private val _snackbarMessage = MutableLiveData<String?>(null)
    val snackbarMessage: LiveData<String?> = _snackbarMessage

    init {
        val groceryDao = AppDatabase.getDatabase(application).groceryDao()
        repository = GroceryRepository(groceryDao)
        allItems = repository.allItems
        itemCount = repository.itemCount
    }

    fun addItem(
        name: String,
        quantity: Int? = null,
        measurement: String? = null,
        measurementValue: Double? = null
    ) {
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
     * Bulk-imports a list of item names (already cleaned/deduplicated by parser).
     */
    fun importItems(names: List<String>) {
        if (names.isEmpty()) return
        viewModelScope.launch {
            names.forEach { name ->
                repository.insert(GroceryItem(name = name.trim()))
            }
        }
    }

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

    fun deleteItem(item: GroceryItem) {
        viewModelScope.launch {
            _lastDeletedItem.value = item
            repository.delete(item)
            _snackbarMessage.value = "Item deleted"
        }
    }

    fun undoDelete() {
        val deletedItem = _lastDeletedItem.value ?: return
        viewModelScope.launch {
            repository.insert(deletedItem)
            _lastDeletedItem.value = null
            _snackbarMessage.value = "Item restored"
        }
    }

    fun clearAllItems() {
        viewModelScope.launch {
            repository.clearAll()
            _snackbarMessage.value = "All items cleared"
        }
    }

    fun toggleCartStatus(item: GroceryItem) {
        viewModelScope.launch {
            repository.toggleCartStatus(item)
        }
    }

    fun getItemById(id: Long, callback: (GroceryItem?) -> Unit) {
        viewModelScope.launch {
            val item = repository.getItemById(id)
            callback(item)
        }
    }

    fun resetSnackbarMessage() {
        _snackbarMessage.value = null
    }
}
