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

    /**
     * Get all grocery items as LiveData.
     * The UI can observe this to get updates when data changes.
     */
    val allItems: LiveData<List<GroceryItem>> = groceryDao.getAllItems()

    /**
     * Get the count of all grocery items.
     */
    val itemCount: LiveData<Int> = groceryDao.getItemCount()

    /**
     * Insert a new grocery item.
     *
     * @param item The item to insert
     * @return The ID of the inserted item
     */
    suspend fun insert(item: GroceryItem): Long {
        return groceryDao.insert(item)
    }

    /**
     * Update an existing grocery item.
     *
     * @param item The item with updated values
     */
    suspend fun update(item: GroceryItem) {
        groceryDao.update(item)
    }

    /**
     * Delete a grocery item.
     *
     * @param item The item to delete
     */
    suspend fun delete(item: GroceryItem) {
        groceryDao.delete(item)
    }

    /**
     * Delete all grocery items.
     */
    suspend fun clearAll() {
        groceryDao.clearAll()
    }

    /**
     * Get a grocery item by its ID.
     *
     * @param id The ID of the item
     * @return The grocery item, or null if not found
     */
    suspend fun getItemById(id: Long): GroceryItem? {
        return groceryDao.getItemById(id)
    }

    /**
     * Update the cart status of a grocery item.
     *
     * @param id The ID of the item
     * @param isInCart The new cart status
     */
    suspend fun updateCartStatus(id: Long, isInCart: Boolean) {
        groceryDao.updateCartStatus(id, isInCart)
    }

    /**
     * Toggle the cart status of a grocery item.
     * If the item is in the cart, it will be removed.
     * If the item is not in the cart, it will be added.
     *
     * @param item The item to toggle
     */
    suspend fun toggleCartStatus(item: GroceryItem) {
        val updatedItem = item.copy(isInCart = !item.isInCart)
        update(updatedItem)
    }
}