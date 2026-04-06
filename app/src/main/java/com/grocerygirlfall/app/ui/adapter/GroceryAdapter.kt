// File: ui/adapter/GroceryAdapter.kt
package com.grocerygirlfall.app.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.grocerygirlfall.app.R
import com.grocerygirlfall.app.data.entity.GroceryItem
import com.grocerygirlfall.app.databinding.ItemGroceryBinding

/**
 * RecyclerView Adapter for displaying grocery items.
 * Uses ListAdapter with DiffUtil for efficient list updates.
 */
class GroceryAdapter(
    private val onCartToggle: (GroceryItem) -> Unit,
    private val onEditClick: (GroceryItem) -> Unit,
    private val onDeleteClick: (GroceryItem) -> Unit
) : ListAdapter<GroceryItem, GroceryAdapter.GroceryViewHolder>(GroceryDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): GroceryViewHolder {
        val binding = ItemGroceryBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return GroceryViewHolder(binding)
    }

    override fun onBindViewHolder(holder: GroceryViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class GroceryViewHolder(
        private val binding: ItemGroceryBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: GroceryItem) {
            // Set item name
            binding.textViewItemName.text = item.name

            // Set amount if available
            if (item.hasAmount()) {
                binding.textViewAmount.text = item.getFormattedAmount()
                binding.textViewAmount.visibility = View.VISIBLE
            } else {
                binding.textViewAmount.visibility = View.GONE
            }

            // Set cart status
            binding.checkboxCart.isChecked = item.isInCart

            // Update visual appearance based on cart status
            updateCartAppearance(item.isInCart)

            // Set up click listeners
            binding.checkboxCart.setOnCheckedChangeListener { _, isChecked ->
                // Only trigger if the change is from user interaction
                if (isChecked != item.isInCart) {
                    onCartToggle(item)
                }
            }

            binding.buttonEdit.setOnClickListener {
                onEditClick(item)
            }

            binding.buttonDelete.setOnClickListener {
                onDeleteClick(item)
            }

            // Click on the entire card to toggle cart status
            binding.cardView.setOnClickListener {
                onCartToggle(item)
            }
        }

        private fun updateCartAppearance(isInCart: Boolean) {
            val context = binding.root.context
            
            if (isInCart) {
                // Visual indicator for items in cart
                binding.cardView.setCardBackgroundColor(
                    ContextCompat.getColor(context, R.color.cart_item_background_light)
                )
                binding.textViewItemName.alpha = 0.6f
                binding.textViewAmount.alpha = 0.6f
            } else {
                // Normal appearance
                binding.cardView.setCardBackgroundColor(
                    ContextCompat.getColor(context, R.color.white)
                )
                binding.textViewItemName.alpha = 1.0f
                binding.textViewAmount.alpha = 1.0f
            }
        }
    }

    /**
     * DiffUtil callback for efficient list updates.
     */
    private class GroceryDiffCallback : DiffUtil.ItemCallback<GroceryItem>() {
        override fun areItemsTheSame(oldItem: GroceryItem, newItem: GroceryItem): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: GroceryItem, newItem: GroceryItem): Boolean {
            return oldItem == newItem
        }
    }
}