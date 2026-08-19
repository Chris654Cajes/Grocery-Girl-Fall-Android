// File: data/repository/GroceryRepository.kt
package com.grocerygirlfall.app.data.repository

import androidx.lifecycle.LiveData
import com.grocerygirlfall.app.data.dao.GroceryDao
import com.grocerygirlfall.app.data.entity.GroceryItem

/**
 * Repository that provides a clean API for data operations.
 * This abstraction allows the ViewModel to be decoupled from the data layer.
 */
class GroceryRepository(private val groceryDao: GroceryDao) {

    val allItems: LiveData<List<GroceryItem>> = groceryDao.getAllItems()

    suspend fun insert(item: GroceryItem): Long {
        return groceryDao.insert(item)
    }

    suspend fun insertAll(items: List<GroceryItem>): List<Long> {
        return groceryDao.insertAll(items)
    }

    suspend fun update(item: GroceryItem) {
        groceryDao.update(item)
    }

    suspend fun delete(item: GroceryItem) {
        groceryDao.delete(item)
    }

    suspend fun clearAll() {
        groceryDao.clearAll()
    }

    suspend fun updateCartStatus(id: Long, isInCart: Boolean) {
        groceryDao.updateCartStatus(id, isInCart)
    }

    suspend fun toggleCartStatus(item: GroceryItem) {
        val updatedItem = item.copy(isInCart = !item.isInCart)
        update(updatedItem)
    }

    suspend fun getAllItemsSync(): List<GroceryItem> = groceryDao.getAllItemsSync()

    suspend fun getItemsInRange(startMs: Long, endMs: Long): List<GroceryItem> =
        groceryDao.getItemsInRange(startMs, endMs)

    suspend fun getAllNames(): List<String> = groceryDao.getAllNames()
}
