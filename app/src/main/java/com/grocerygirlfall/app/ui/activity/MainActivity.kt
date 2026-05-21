package com.grocerygirlfall.app.ui.activity

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.util.TypedValue
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.content.ContextCompat
import androidx.core.view.GravityCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.drawerlayout.widget.DrawerLayout
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.navigation.NavigationView
import com.google.android.material.snackbar.Snackbar
import com.grocerygirlfall.app.R
import com.grocerygirlfall.app.data.entity.GroceryItem
import com.grocerygirlfall.app.databinding.ActivityMainBinding
import com.grocerygirlfall.app.ui.adapter.GroceryAdapter
import com.grocerygirlfall.app.ui.dialog.AddEditItemDialog
import com.grocerygirlfall.app.ui.dialog.PasteListDialog
import com.grocerygirlfall.app.ui.dialog.ReminderDialog
import com.grocerygirlfall.app.ui.viewmodel.GroceryViewModel
import com.grocerygirlfall.app.util.ExportManager
import com.grocerygirlfall.app.util.PreferenceManager
import com.grocerygirlfall.app.util.ReminderManager
import com.grocerygirlfall.app.util.ThemeManager

class MainActivity : AppCompatActivity(), NavigationView.OnNavigationItemSelectedListener {

    private lateinit var binding: ActivityMainBinding
    private val viewModel: GroceryViewModel by viewModels()
    private lateinit var adapter: GroceryAdapter
    private lateinit var preferenceManager: PreferenceManager

    // Notification permission launcher (Android 13+)
    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            showReminderDialog()
        } else {
            Toast.makeText(this, "Notification permission denied", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        preferenceManager = PreferenceManager.getInstance(this)
        AppCompatDelegate.setDefaultNightMode(preferenceManager.getThemeMode())

        super.onCreate(savedInstanceState)

        // Edge-to-edge: let the app draw behind system bars
        WindowCompat.setDecorFitsSystemWindows(window, false)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Apply WindowInsets so content is not obscured by system bars
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { _, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())

            // 1. Status bar space for the AppBar
            binding.appBarLayout.setPadding(0, systemBars.top, 0, 0)

            // 2. Navigation bar / side insets for the main content area
            // We pad left/right but NOT bottom to prevent the FAB from jumping
            // when the container padding is recalculated.
            binding.coordinatorLayout.setPadding(
                systemBars.left,
                0,
                systemBars.right,
                0
            )

            // 3. Navigation drawer insets (top for status bar, bottom for nav bar)
            binding.navigationView.setPadding(0, systemBars.top, 0, systemBars.bottom)

            // 4. FAB position and List padding
            // We only update if bottomInset > 0 to prevent "dropping" when popups appear
            val bottomInset = systemBars.bottom
            if (bottomInset > 0) {
                val params = binding.fabAddItem.layoutParams as ViewGroup.MarginLayoutParams
                val baseMargin = TypedValue.applyDimension(
                    TypedValue.COMPLEX_UNIT_DIP, 16f, resources.displayMetrics
                ).toInt()
                params.bottomMargin = baseMargin + bottomInset
                binding.fabAddItem.layoutParams = params

                val basePadding = TypedValue.applyDimension(
                    TypedValue.COMPLEX_UNIT_DIP, 16f, resources.displayMetrics
                ).toInt()
                binding.recyclerViewGroceries.setPadding(
                    binding.recyclerViewGroceries.paddingLeft,
                    binding.recyclerViewGroceries.paddingTop,
                    binding.recyclerViewGroceries.paddingRight,
                    basePadding + bottomInset
                )
            }

            insets
        }

        setupToolbar()
        setupDrawer()
        setupRecyclerView()
        setupFab()
        observeViewModel()
    }

    // ─── Toolbar & Drawer ────────────────────────────────────────────────────

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply {
            setDisplayShowTitleEnabled(true)
            // Hamburger on the left; icon color is set via navigationIconTint in theme
            setDisplayHomeAsUpEnabled(true)
            setHomeAsUpIndicator(R.drawable.ic_menu)
        }
    }

    private fun setupDrawer() {
        binding.navigationView.setNavigationItemSelectedListener(this)

        // Hamburger click opens the drawer directly
        binding.toolbar.setNavigationOnClickListener {
            binding.drawerLayout.openDrawer(GravityCompat.START)
        }

        // Handle back press to close drawer if it's open
        val onBackPressedCallback = object : OnBackPressedCallback(false) {
            override fun handleOnBackPressed() {
                binding.drawerLayout.closeDrawer(GravityCompat.START)
            }
        }
        onBackPressedDispatcher.addCallback(this, onBackPressedCallback)

        binding.drawerLayout.addDrawerListener(object : DrawerLayout.SimpleDrawerListener() {
            override fun onDrawerOpened(drawerView: View) {
                onBackPressedCallback.isEnabled = true
            }
            override fun onDrawerClosed(drawerView: View) {
                onBackPressedCallback.isEnabled = false
            }
        })
    }

    override fun onNavigationItemSelected(item: MenuItem): Boolean {
        binding.drawerLayout.closeDrawer(GravityCompat.START)
        when (item.itemId) {
            R.id.nav_paste_list -> showPasteListDialog()
            R.id.nav_export_list -> exportList()
            R.id.nav_set_reminder -> requestReminderPermissionAndShow()
            R.id.nav_toggle_theme -> toggleTheme()
            R.id.nav_clear_all -> showClearAllConfirmation()
        }
        return true
    }

    // ─── Toolbar menu (overflow) ──────────────────────────────────────────────

    override fun onCreateOptionsMenu(menu: android.view.Menu): Boolean {
        menuInflater.inflate(R.menu.menu_main, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_paste_list -> { showPasteListDialog(); true }
            R.id.action_export_list -> { exportList(); true }
            R.id.action_set_reminder -> { requestReminderPermissionAndShow(); true }
            R.id.action_toggle_theme -> { toggleTheme(); true }
            R.id.action_clear_all -> { showClearAllConfirmation(); true }
            else -> super.onOptionsItemSelected(item)
        }
    }

    // ─── RecyclerView ─────────────────────────────────────────────────────────

    private fun setupRecyclerView() {
        adapter = GroceryAdapter(
            onCartToggle = { item -> viewModel.toggleCartStatus(item) },
            onEditClick = { item -> showEditDialog(item) },
            onDeleteClick = { item -> viewModel.deleteItem(item) }
        )
        binding.recyclerViewGroceries.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = this@MainActivity.adapter
        }
    }

    private fun setupFab() {
        binding.fabAddItem.setOnClickListener { showAddDialog() }
        binding.ivEmptyAdd.setOnClickListener { showAddDialog() }
    }

    // ─── ViewModel Observers ──────────────────────────────────────────────────

    private fun observeViewModel() {
        viewModel.allItems.observe(this) { items ->
            adapter.submitList(items)
            updateEmptyState(items.isEmpty())
        }

        viewModel.snackbarMessage.observe(this) { message ->
            message?.let {
                showSnackbar(it)
                viewModel.resetSnackbarMessage()
            }
        }

        viewModel.lastDeletedItem.observe(this) { item ->
            if (item != null) showUndoSnackbar(item)
        }
    }

    private fun updateEmptyState(isEmpty: Boolean) {
        binding.recyclerViewGroceries.visibility = if (isEmpty) View.GONE else View.VISIBLE
        binding.emptyStateLayout.visibility = if (isEmpty) View.VISIBLE else View.GONE
    }

    // ─── Add / Edit Dialogs ───────────────────────────────────────────────────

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
                viewModel.updateItem(
                    item.copy(
                        name = name,
                        quantity = quantity,
                        measurement = measurement,
                        measurementValue = measurementValue
                    )
                )
            }
        ).show()
    }

    // ─── Paste / Import ───────────────────────────────────────────────────────

    private fun showPasteListDialog() {
        val currentNames = viewModel.allItems.value?.map { it.name } ?: emptyList()
        PasteListDialog(
            context = this,
            existingNames = currentNames,
            onImport = { items, skipped ->
                if (items.isEmpty() && skipped == 0) {
                    showSnackbar(getString(R.string.no_items_found))
                } else {
                    viewModel.importItems(items)
                    val msg = buildString {
                        if (items.isNotEmpty()) {
                            append(getString(R.string.items_imported, items.size))
                        }
                        if (skipped > 0) {
                            if (isNotEmpty()) append(" · ")
                            append(getString(R.string.duplicates_skipped, skipped))
                        }
                    }
                    showSnackbar(msg)
                }
            }
        ).show()
    }

    // ─── Export ───────────────────────────────────────────────────────────────

    private fun exportList() {
        val items = viewModel.allItems.value ?: emptyList()
        if (items.isEmpty()) {
            showSnackbar(getString(R.string.export_empty))
            return
        }

        val uri = ExportManager.exportToTxt(this, items)
        if (uri == null) {
            showSnackbar(getString(R.string.export_failed))
            return
        }

        Snackbar.make(binding.coordinatorLayout, getString(R.string.export_success), Snackbar.LENGTH_LONG)
            .setAction(getString(R.string.share_list)) {
                startActivity(
                    android.content.Intent.createChooser(
                        ExportManager.buildShareIntent(uri),
                        getString(R.string.export_title)
                    )
                )
            }
            .show()
    }

    // ─── Reminder ─────────────────────────────────────────────────────────────

    private fun requestReminderPermissionAndShow() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            when {
                ContextCompat.checkSelfPermission(
                    this, Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED -> showReminderDialog()

                shouldShowRequestPermissionRationale(Manifest.permission.POST_NOTIFICATIONS) -> {
                    AlertDialog.Builder(this)
                        .setTitle("Notification Permission")
                        .setMessage("This app needs notification permission to send you shopping reminders.")
                        .setPositiveButton("Grant") { _, _ ->
                            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }
                        .setNegativeButton(R.string.cancel, null)
                        .show()
                }

                else -> notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        } else {
            showReminderDialog()
        }
    }

    private fun showReminderDialog() {
        ReminderDialog(this) { triggerAtMs, displayText ->
            ReminderManager.scheduleReminder(
                this,
                triggerAtMs,
                getString(R.string.reminder_message)
            )
            preferenceManager.setReminderTimeMs(triggerAtMs)
            showSnackbar(getString(R.string.reminder_set_success, displayText))
        }.show()
    }

    // ─── Theme ────────────────────────────────────────────────────────────────

    private fun toggleTheme() {
        ThemeManager.toggle(this)
        // Recreate so the new theme is fully applied
        recreate()
    }

    // ─── Clear All ────────────────────────────────────────────────────────────

    private fun showClearAllConfirmation() {
        AlertDialog.Builder(this)
            .setTitle(R.string.clear_all)
            .setMessage("Remove all items from your grocery list?")
            .setPositiveButton(R.string.clear_all) { _, _ -> viewModel.clearAllItems() }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    // ─── Snackbar helpers ─────────────────────────────────────────────────────

    private fun showSnackbar(message: String) {
        Snackbar.make(binding.coordinatorLayout, message, Snackbar.LENGTH_SHORT).show()
    }

    private fun showUndoSnackbar(deletedItem: GroceryItem) {
        Snackbar.make(binding.coordinatorLayout, R.string.item_deleted, Snackbar.LENGTH_LONG)
            .setAction(R.string.undo) { viewModel.undoDelete() }
            .show()
    }
}
