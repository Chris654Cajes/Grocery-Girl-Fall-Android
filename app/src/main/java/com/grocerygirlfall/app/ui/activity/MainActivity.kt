// File: ui/activity/MainActivity.kt
package com.grocerygirlfall.app.ui.activity

import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.snackbar.Snackbar
import com.grocerygirlfall.app.R
import com.grocerygirlfall.app.data.entity.GroceryItem
import com.grocerygirlfall.app.databinding.ActivityMainBinding
import com.grocerygirlfall.app.ui.adapter.GroceryAdapter
import com.grocerygirlfall.app.ui.dialog.AddEditItemDialog
import com.grocerygirlfall.app.ui.viewmodel.GroceryViewModel
import com.grocerygirlfall.app.util.PreferenceManager

/**
 * Main activity displaying the grocery list.
 * Handles CRUD operations and theme switching.
 */
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val viewModel: GroceryViewModel by viewModels()
    private lateinit var adapter: GroceryAdapter
    private lateinit var preferenceManager: PreferenceManager

    override fun onCreate(savedInstanceState: Bundle?) {
        // Apply theme before super.onCreate
        preferenceManager = PreferenceManager.getInstance(this)
        AppCompatDelegate.setDefaultNightMode(preferenceManager.getThemeMode())

        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupToolbar()
        setupRecyclerView()
        setupFab()
        observeViewModel()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayShowTitleEnabled(true)
    }

    private fun setupRecyclerView() {
        adapter = GroceryAdapter(
            onCartToggle = { item -> viewModel.toggleCartStatus(item) },
            onEditClick = { item -> showEditDialog(item) },
            onDeleteClick = { item -> showDeleteConfirmation(item) }
        )

        binding.recyclerViewGroceries.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = this@MainActivity.adapter
        }
    }

    private fun setupFab() {
        binding.fabAddItem.setOnClickListener {
            showAddDialog()
        }
    }

    private fun observeViewModel() {
        // Observe grocery items
        viewModel.allItems.observe(this) { items ->
            adapter.submitList(items)
            updateEmptyState(items.isEmpty())
        }

        // Observe snackbar messages
        viewModel.snackbarMessage.observe(this) { message ->
            message?.let {
                showSnackbar(it)
                viewModel.resetSnackbarMessage()
            }
        }

        // Observe last deleted item for undo
        viewModel.lastDeletedItem.observe(this) { item ->
            if (item != null) {
                showUndoSnackbar(item)
            }
        }
    }

    private fun updateEmptyState(isEmpty: Boolean) {
        binding.recyclerViewGroceries.visibility = if (isEmpty) View.GONE else View.VISIBLE
        binding.emptyStateLayout.visibility = if (isEmpty) View.VISIBLE else View.GONE
    }

    private fun showAddDialog() {
        AddEditItemDialog(
            context = this,
            item = null,
            onSave = { name, quantity, measurement, measurementValue ->
                viewModel.addItem(name, quantity, measurement, measurementValue)
            }
        ).show()
    }

    private fun showEditDialog(item: GroceryItem) {
        AddEditItemDialog(
            context = this,
            item = item,
            onSave = { name, quantity, measurement, measurementValue ->
                val updatedItem = item.copy(
                    name = name,
                    quantity = quantity,
                    measurement = measurement,
                    measurementValue = measurementValue
                )
                viewModel.updateItem(updatedItem)
            }
        ).show()
    }

    private fun showDeleteConfirmation(item: GroceryItem) {
        viewModel.deleteItem(item)
    }

    private fun showSnackbar(message: String) {
        Snackbar.make(binding.root, message, Snackbar.LENGTH_SHORT).show()
    }

    private fun showUndoSnackbar(deletedItem: GroceryItem) {
        Snackbar.make(binding.root, R.string.item_deleted, Snackbar.LENGTH_LONG)
            .setAction(R.string.undo) {
                viewModel.undoDelete()
            }
            .show()
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_main, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_clear_all -> {
                showClearAllConfirmation()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun showClearAllConfirmation() {
        Snackbar.make(binding.root, R.string.all_items_cleared, Snackbar.LENGTH_LONG)
            .setAction(R.string.clear_all) {
                viewModel.clearAllItems()
            }
            .show()
    }
}