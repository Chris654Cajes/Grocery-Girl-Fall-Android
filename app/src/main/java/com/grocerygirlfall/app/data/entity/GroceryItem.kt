// File: data/entity/GroceryItem.kt
package com.grocerygirlfall.app.data.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entity representing a grocery item in the shopping list.
 * Each item can have a name, optional quantity or measurement, and cart status.
 */
@Entity(tableName = "grocery_items")
data class GroceryItem(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    @ColumnInfo(name = "name")
    val name: String,

    @ColumnInfo(name = "quantity")
    val quantity: Int? = null,

    @ColumnInfo(name = "measurement")
    val measurement: String? = null,

    @ColumnInfo(name = "measurement_value")
    val measurementValue: Double? = null,

    @ColumnInfo(name = "is_in_cart")
    val isInCart: Boolean = false,

    @ColumnInfo(name = "timestamp")
    val timestamp: Long = System.currentTimeMillis()
) {
    /**
     * Returns a formatted string representing the quantity/measurement of the item.
     * Example: "5" for quantity, "2 kg" for measurement.
     */
    fun getFormattedAmount(): String {
        return when {
            quantity != null && quantity > 0 -> quantity.toString()
            !measurement.isNullOrBlank() -> {
                measurementValue?.let { value ->
                    "$value $measurement"
                } ?: measurement
            }
            else -> ""
        }
    }

    /**
     * Returns true if this item has any amount information (quantity or measurement).
     */
    fun hasAmount(): Boolean {
        return quantity != null && quantity > 0 || !measurement.isNullOrBlank()
    }
}