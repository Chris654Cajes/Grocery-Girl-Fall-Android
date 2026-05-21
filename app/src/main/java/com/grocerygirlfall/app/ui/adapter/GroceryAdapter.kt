package com.grocerygirlfall.app.ui.adapter

import android.content.res.Configuration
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
            binding.textViewItemName.text = item.name

            if (item.hasAmount()) {
                binding.textViewAmount.text = item.getFormattedAmount()
                binding.textViewAmount.visibility = View.VISIBLE
            } else {
                binding.textViewAmount.visibility = View.GONE
            }

            binding.checkboxCart.isChecked = item.isInCart
            updateCartAppearance(item.isInCart)

            binding.checkboxCart.setOnCheckedChangeListener { _, isChecked ->
                if (isChecked != item.isInCart) {
                    onCartToggle(item)
                }
            }

            binding.buttonEdit.setOnClickListener { onEditClick(item) }
            binding.buttonDelete.setOnClickListener { onDeleteClick(item) }
            binding.cardView.setOnClickListener { onCartToggle(item) }
        }

        private fun updateCartAppearance(isInCart: Boolean) {
            val context = binding.root.context
            val isDark = (context.resources.configuration.uiMode and
                    Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES

            if (isInCart) {
                val bgColor = if (isDark) {
                    ContextCompat.getColor(context, R.color.cart_item_background_dark)
                } else {
                    ContextCompat.getColor(context, R.color.cart_item_background_light)
                }
                binding.cardView.setCardBackgroundColor(bgColor)
                binding.textViewItemName.alpha = 0.5f
                binding.textViewAmount.alpha = 0.5f
            } else {
                val bgColor = if (isDark) {
                    ContextCompat.getColor(context, R.color.surface_dark_card)
                } else {
                    ContextCompat.getColor(context, R.color.surface_light)
                }
                binding.cardView.setCardBackgroundColor(bgColor)
                binding.textViewItemName.alpha = 1.0f
                binding.textViewAmount.alpha = 1.0f
            }
        }
    }

    private class GroceryDiffCallback : DiffUtil.ItemCallback<GroceryItem>() {
        override fun areItemsTheSame(oldItem: GroceryItem, newItem: GroceryItem): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: GroceryItem, newItem: GroceryItem): Boolean {
            return oldItem == newItem
        }
    }
}
