// File: ui/activity/MainActivity.kt
package com.grocerygirlfall.app.ui.activity

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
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
import androidx.core.content.ContextCompat
import androidx.core.view.GravityCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.drawerlayout.widget.DrawerLayout
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.navigation.NavigationView
import com.google.android.material.snackbar.Snackbar
import com.grocerygirlfall.app.R
import com.grocerygirlfall.app.data.entity.GroceryItem
import com.grocerygirlfall.app.data.entity.PlayerProgress
import com.grocerygirlfall.app.databinding.ActivityMainBinding
import com.grocerygirlfall.app.ui.adapter.GroceryAdapter
import com.grocerygirlfall.app.ui.dialog.AchievementsDialog
import com.grocerygirlfall.app.ui.dialog.AddEditItemDialog
import com.grocerygirlfall.app.ui.dialog.ExportDialog
import com.grocerygirlfall.app.ui.dialog.ImportDialog
import com.grocerygirlfall.app.ui.dialog.PasteListDialog
import com.grocerygirlfall.app.ui.dialog.QuestsDialog
import com.grocerygirlfall.app.ui.dialog.ReminderDialog
import com.grocerygirlfall.app.ui.dialog.CelebrationDialog
import com.grocerygirlfall.app.ui.dialog.MainMenuDialog
import com.grocerygirlfall.app.ui.viewmodel.GroceryViewModel
import com.grocerygirlfall.app.util.DateRangeResolver
import com.grocerygirlfall.app.util.ExportFormat
import com.grocerygirlfall.app.util.ExportManager
import com.grocerygirlfall.app.util.GamificationEvent
import com.grocerygirlfall.app.util.ImportManager
import com.grocerygirlfall.app.util.NotificationHelper
import com.grocerygirlfall.app.util.PreferenceManager
import com.grocerygirlfall.app.util.RangePreset
import com.grocerygirlfall.app.util.ReminderManager
import kotlinx.coroutines.launch
import java.time.LocalDate

class MainActivity : AppCompatActivity(), NavigationView.OnNavigationItemSelectedListener {

    private lateinit var binding: ActivityMainBinding
    private val viewModel: GroceryViewModel by viewModels()
    private lateinit var adapter: GroceryAdapter
    private lateinit var preferenceManager: PreferenceManager

    private var achievementsDialog: AchievementsDialog? = null
    private var questsDialog: QuestsDialog? = null
    private var latestProgress: PlayerProgress? = null

    // Notification permission launcher (Android 13+)
    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            checkExactAlarmThenShowReminder()
        } else {
            Toast.makeText(this, R.string.notification_permission_message, Toast.LENGTH_SHORT).show()
        }
    }

    // Exact alarm settings launcher (Android 12+) — result is informational only;
    // we proceed to the reminder dialog either way since a fallback inexact
    // alarm is always scheduled if exact permission wasn't granted.
    private val exactAlarmSettingsLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        showReminderDialog()
    }

    // Import file picker
    private val importFileLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) handleImportedFile(uri)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        preferenceManager = PreferenceManager.getInstance(this)

        if (preferenceManager.isFirstRun()) {
            startActivity(Intent(this, IntroActivity::class.java))
            finish()
            return
        }

        // Defensive: guarantee channels exist even if this Activity is somehow
        // reached without Application.onCreate having run first.
        NotificationHelper.createChannels(this)

        WindowCompat.setDecorFitsSystemWindows(window, false)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { _, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())

            binding.appBarLayout.setPadding(0, systemBars.top, 0, 0)
            binding.coordinatorLayout.setPadding(systemBars.left, 0, systemBars.right, 0)
            binding.navigationView.setPadding(0, systemBars.top, 0, systemBars.bottom)

            val bottomInset = systemBars.bottom
            if (bottomInset > 0) {
                val params = binding.fabAddItem.layoutParams as ViewGroup.MarginLayoutParams
                val baseMargin = TypedValue.applyDimension(
                    TypedValue.COMPLEX_UNIT_DIP, 20f, resources.displayMetrics
                ).toInt()
                params.bottomMargin = baseMargin + bottomInset
                binding.fabAddItem.layoutParams = params

                val basePadding = TypedValue.applyDimension(
                    TypedValue.COMPLEX_UNIT_DIP, 88f, resources.displayMetrics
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
        setupHudButtons()
        observeViewModel()
    }

    // ─── Toolbar & Drawer ────────────────────────────────────────────────────

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply {
            setDisplayShowTitleEnabled(true)
            setDisplayHomeAsUpEnabled(true)
            setHomeAsUpIndicator(R.drawable.ic_menu)
        }
    }

    private fun setupDrawer() {
        binding.navigationView.setNavigationItemSelectedListener(this)

        binding.toolbar.setNavigationOnClickListener {
            binding.drawerLayout.openDrawer(GravityCompat.START)
        }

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
        if (item.itemId == R.id.nav_main_menu) {
            showMainMenuDialog()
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
            R.id.action_main_menu -> {
                showMainMenuDialog()
                true
            }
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

    private fun setupHudButtons() {
        binding.buttonAchievements.setOnClickListener { showAchievementsDialog() }
        binding.buttonQuests.setOnClickListener { showQuestsDialog() }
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

        viewModel.playerProgress.observe(this) { progress ->
            if (progress != null) {
                latestProgress = progress
                bindHud(progress)
            }
        }

        viewModel.achievements.observe(this) { achievements ->
            achievementsDialog?.submitList(achievements)
            updateAchievementsHud(achievements)
        }

        viewModel.activeQuests.observe(this) { quests ->
            questsDialog?.submitList(quests)
            updateQuestPreview(quests)
        }

        viewModel.gamificationEvent.observe(this) { event ->
            if (event != null) {
                handleGamificationEvent(event)
                viewModel.consumeGamificationEvent()
            }
        }
    }

    private fun bindHud(progress: PlayerProgress) {
        binding.textPlayerLevel.text = getString(R.string.hud_level, progress.level)
        binding.textPlayerXp.text =
            getString(R.string.hud_xp, progress.currentXp, progress.xpRequiredForNextLevel())
        binding.progressXp.max = progress.xpRequiredForNextLevel().coerceAtLeast(1)
        binding.progressXp.progress = progress.currentXp
        binding.textStreak.text = getString(R.string.hud_streak, progress.currentStreak)
        binding.textCoins.text = getString(R.string.hud_coins, progress.coins)
    }

    private fun updateAchievementsHud(achievements: List<com.grocerygirlfall.app.data.entity.Achievement>) {
        val unlocked = achievements.count { it.isUnlocked }
        binding.textUnlockedCount.text = getString(R.string.hud_achievements_count, unlocked, achievements.size)
    }

    private fun updateQuestPreview(quests: List<com.grocerygirlfall.app.data.entity.Quest>) {
        val active = quests.filter { !it.isClaimed }.firstOrNull { !it.isCompleted }
            ?: quests.firstOrNull { !it.isClaimed }

        if (active != null) {
            binding.layoutQuestPreview.visibility = View.VISIBLE
            binding.textQuestSummary.text = getString(R.string.hud_quest_summary, active.title, active.currentValue, active.targetValue)
            binding.progressQuestMini.max = active.targetValue.coerceAtLeast(1)
            binding.progressQuestMini.progress = active.currentValue
        } else {
            binding.layoutQuestPreview.visibility = View.GONE
        }
    }

    private fun handleGamificationEvent(event: GamificationEvent) {
        // Show quiet XP/coin toast first (if any and no bigger celebration is queued).
        if (event.xpGained > 0 && !event.leveledUp && event.unlockedAchievements.isEmpty()) {
            Toast.makeText(this, getString(R.string.xp_gained_toast, event.xpGained), Toast.LENGTH_SHORT).show()
        }

        if (event.leveledUp) {
            CelebrationDialog(
                context = this,
                title = getString(R.string.level_up_title),
                message = getString(R.string.level_up_message, event.newLevel),
                rewardText = null,
                iconRes = R.drawable.ic_star_filled
            ).show()
        }

        for (achievement in event.unlockedAchievements) {
            CelebrationDialog(
                context = this,
                title = getString(R.string.achievement_unlocked_title),
                message = achievement.title,
                rewardText = getString(R.string.quest_reward, achievement.xpReward, achievement.coinReward),
                iconRes = R.drawable.ic_trophy
            ).show()

            val notification = NotificationHelper.buildGamificationNotification(
                this, getString(R.string.achievement_unlocked_title), achievement.title
            )
            NotificationHelper.notify(this, NotificationHelper.NOTIFICATION_ID_ACHIEVEMENT, notification)
        }

        if (event.completedQuests.isNotEmpty()) {
            val names = event.completedQuests.joinToString(", ") { it.title }
            showSnackbar("Quest complete: $names")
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

    // ─── Paste List ───────────────────────────────────────────────────────────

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
                    showSnackbar(buildImportSummary(items.size, skipped))
                }
            }
        ).show()
    }

    // ─── Import from file ─────────────────────────────────────────────────────

    private fun showImportDialog() {
        ImportDialog(this) {
            importFileLauncher.launch(arrayOf("*/*"))
        }.show()
    }

    private fun handleImportedFile(uri: Uri) {
        lifecycleScope.launch {
            val existingNames = viewModel.getAllNames()
            val result = ImportManager.importFromUri(this@MainActivity, uri, existingNames)
            if (!result.success) {
                showSnackbar(getString(R.string.import_failed))
                return@launch
            }
            if (result.newItems.isEmpty() && result.skippedDuplicates == 0) {
                showSnackbar(getString(R.string.no_items_found))
            } else {
                viewModel.importItems(result.newItems)
                showSnackbar(buildImportSummary(result.newItems.size, result.skippedDuplicates))
            }
        }
    }

    private fun buildImportSummary(added: Int, skipped: Int): String {
        return buildString {
            if (added > 0) append(getString(R.string.items_imported, added))
            if (skipped > 0) {
                if (isNotEmpty()) append(" \u00b7 ")
                append(getString(R.string.duplicates_skipped, skipped))
            }
        }
    }

    // ─── Export ───────────────────────────────────────────────────────────────

    private fun showExportDialog() {
        ExportDialog(this) { preset, customStart, customEnd, format ->
            generateExport(preset, customStart, customEnd, format)
        }.show()
    }

    private fun generateExport(
        preset: RangePreset,
        customStart: LocalDate?,
        customEnd: LocalDate?,
        format: ExportFormat
    ) {
        lifecycleScope.launch {
            val resolved = DateRangeResolver.resolve(preset, customStart, customEnd)
            val items = viewModel.getItemsInRange(resolved.startMs, resolved.endMs)
            if (items.isEmpty()) {
                showSnackbar(getString(R.string.export_empty))
                return@launch
            }

            val progress = latestProgress ?: PlayerProgress()
            val uris = ExportManager.exportReport(this@MainActivity, items, progress, resolved.label, format)

            if (uris.isEmpty()) {
                showSnackbar(getString(R.string.export_failed))
                return@launch
            }

            viewModel.recordExport()

            Snackbar.make(binding.coordinatorLayout, getString(R.string.export_success), Snackbar.LENGTH_LONG)
                .setAction(getString(R.string.share_list)) {
                    startActivity(
                        Intent.createChooser(
                            ExportManager.buildShareIntent(uris),
                            getString(R.string.export_title)
                        )
                    )
                }
                .show()
        }
    }

    // ─── Reminder ─────────────────────────────────────────────────────────────

    private fun requestReminderPermissionAndShow() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            when {
                ContextCompat.checkSelfPermission(
                    this, Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED -> checkExactAlarmThenShowReminder()

                shouldShowRequestPermissionRationale(Manifest.permission.POST_NOTIFICATIONS) -> {
                    AlertDialog.Builder(this)
                        .setTitle(R.string.notification_permission_title)
                        .setMessage(R.string.notification_permission_message)
                        .setPositiveButton(R.string.grant) { _, _ ->
                            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }
                        .setNegativeButton(R.string.cancel, null)
                        .show()
                }

                else -> notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        } else {
            checkExactAlarmThenShowReminder()
        }
    }

    private fun checkExactAlarmThenShowReminder() {
        if (!ReminderManager.canScheduleExactAlarms(this)) {
            AlertDialog.Builder(this)
                .setTitle(R.string.exact_alarm_permission_title)
                .setMessage(getString(R.string.exact_alarm_permission_message, getString(R.string.app_name)))
                .setPositiveButton(R.string.open_settings) { _, _ ->
                    exactAlarmSettingsLauncher.launch(ReminderManager.buildExactAlarmSettingsIntent(this))
                }
                .setNegativeButton(R.string.cancel) { _, _ -> showReminderDialog() }
                .setOnCancelListener { showReminderDialog() }
                .show()
        } else {
            showReminderDialog()
        }
    }

    private fun showReminderDialog() {
        ReminderDialog(this) { triggerAtMs, displayText, repeatWeekly ->
            val message = getString(R.string.reminder_message)
            ReminderManager.scheduleReminder(this, triggerAtMs, message, repeatWeekly)
            preferenceManager.setReminderTimeMs(triggerAtMs)
            preferenceManager.setReminderMessage(message)
            preferenceManager.setReminderRepeatWeekly(repeatWeekly)
            viewModel.recordReminderSet()
            showSnackbar(getString(R.string.reminder_set_success, displayText))
        }.show()
    }

    // ─── Achievements & Quests ────────────────────────────────────────────────

    private fun showAchievementsDialog() {
        val current = viewModel.achievements.value ?: emptyList()
        val dialog = AchievementsDialog(this, current)
        dialog.setOnDismissListener { achievementsDialog = null }
        achievementsDialog = dialog
        dialog.show()
    }

    private fun showQuestsDialog() {
        val current = viewModel.activeQuests.value ?: emptyList()
        val dialog = QuestsDialog(this, current) { quest -> viewModel.claimQuest(quest.id) }
        dialog.setOnDismissListener { questsDialog = null }
        questsDialog = dialog
        dialog.show()
    }

    private fun showMainMenuDialog() {
        MainMenuDialog(this) { action ->
            when (action) {
                MainMenuDialog.Action.PASTE -> showPasteListDialog()
                MainMenuDialog.Action.IMPORT -> showImportDialog()
                MainMenuDialog.Action.EXPORT -> showExportDialog()
                MainMenuDialog.Action.REMINDER -> requestReminderPermissionAndShow()
                MainMenuDialog.Action.QUESTS -> showQuestsDialog()
                MainMenuDialog.Action.ACHIEVEMENTS -> showAchievementsDialog()
                MainMenuDialog.Action.CLEAR_ALL -> showClearAllConfirmation()
            }
        }.show()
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
