// File: data/dao/GroceryDao.kt
package com.grocerygirlfall.app.data.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.grocerygirlfall.app.data.entity.GroceryItem

/**
 * Data Access Object for the grocery items table.
 * Provides methods for CRUD operations on GroceryItem entities.
 */
@Dao
interface GroceryDao {

    /**
     * Insert a new grocery item into the database.
     * If a conflict occurs, the item will be replaced.
     *
     * @param item The grocery item to insert
     * @return The row ID of the inserted item
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: GroceryItem): Long

    /**
     * Update an existing grocery item in the database.
     *
     * @param item The grocery item with updated values
     */
    @Update
    suspend fun update(item: GroceryItem)

    /**
     * Delete a grocery item from the database.
     *
     * @param item The grocery item to delete
     */
    @Delete
    suspend fun delete(item: GroceryItem)

    /**
     * Get all grocery items ordered by timestamp (newest first).
     * Returns LiveData so the UI can observe changes.
     *
     * @return LiveData list of all grocery items
     */
    @Query("SELECT * FROM grocery_items ORDER BY timestamp DESC")
    fun getAllItems(): LiveData<List<GroceryItem>>

    /**
     * Get a specific grocery item by its ID.
     *
     * @param id The ID of the grocery item
     * @return The grocery item, or null if not found
     */
    @Query("SELECT * FROM grocery_items WHERE id = :id")
    suspend fun getItemById(id: Long): GroceryItem?

    /**
     * Delete all grocery items from the database.
     */
    @Query("DELETE FROM grocery_items")
    suspend fun clearAll()

    /**
     * Toggle the cart status of a grocery item.
     *
     * @param id The ID of the grocery item
     * @param isInCart The new cart status
     */
    @Query("UPDATE grocery_items SET is_in_cart = :isInCart WHERE id = :id")
    suspend fun updateCartStatus(id: Long, isInCart: Boolean)

    /**
     * Get count of all grocery items.
     *
     * @return The total number of items
     */
    @Query("SELECT COUNT(*) FROM grocery_items")
    fun getItemCount(): LiveData<Int>
}