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

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: GroceryItem): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<GroceryItem>): List<Long>

    @Update
    suspend fun update(item: GroceryItem)

    @Delete
    suspend fun delete(item: GroceryItem)

    /**
     * Get all grocery items ordered by timestamp (newest first).
     * Returns LiveData so the UI can observe changes.
     */
    @Query("SELECT * FROM grocery_items ORDER BY timestamp DESC")
    fun getAllItems(): LiveData<List<GroceryItem>>

    @Query("SELECT * FROM grocery_items ORDER BY timestamp DESC")
    suspend fun getAllItemsSync(): List<GroceryItem>

    /** Items added within an inclusive epoch-millisecond timestamp range, for report export. */
    @Query("SELECT * FROM grocery_items WHERE timestamp BETWEEN :startMs AND :endMs ORDER BY timestamp DESC")
    suspend fun getItemsInRange(startMs: Long, endMs: Long): List<GroceryItem>

    /** Delete all grocery items from the database. */
    @Query("DELETE FROM grocery_items")
    suspend fun clearAll()

    /** Toggle the cart status of a grocery item. */
    @Query("UPDATE grocery_items SET is_in_cart = :isInCart WHERE id = :id")
    suspend fun updateCartStatus(id: Long, isInCart: Boolean)

    @Query("SELECT name FROM grocery_items")
    suspend fun getAllNames(): List<String>
}
