package com.grocerygirlfall.app.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.grocerygirlfall.app.data.database.AppDatabase
import com.grocerygirlfall.app.data.entity.Achievement
import com.grocerygirlfall.app.data.entity.Quest
import com.grocerygirlfall.app.data.entity.QuestType
import com.grocerygirlfall.app.data.entity.GroceryItem
import com.grocerygirlfall.app.data.entity.PlayerProgress
import com.grocerygirlfall.app.data.repository.GroceryRepository
import com.grocerygirlfall.app.util.GameAction
import com.grocerygirlfall.app.util.GamificationEvent
import com.grocerygirlfall.app.util.GamificationManager
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.TemporalAdjusters

class GroceryViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: GroceryRepository
    private val gamificationManager: GamificationManager

    val allItems: LiveData<List<GroceryItem>>
    val playerProgress: LiveData<PlayerProgress?>
    val achievements: LiveData<List<Achievement>>
    val activeQuests: LiveData<List<Quest>>

    private val _lastDeletedItem = MutableLiveData<GroceryItem?>(null)
    val lastDeletedItem: LiveData<GroceryItem?> = _lastDeletedItem

    private val _snackbarMessage = MutableLiveData<String?>(null)
    val snackbarMessage: LiveData<String?> = _snackbarMessage

    private val _gamificationEvent = MutableLiveData<GamificationEvent?>(null)
    val gamificationEvent: LiveData<GamificationEvent?> = _gamificationEvent

    init {
        val db = AppDatabase.getDatabase(application)
        repository = GroceryRepository(db.groceryDao())
        gamificationManager = GamificationManager(
            application,
            db.playerProgressDao(),
            db.achievementDao(),
            db.questDao()
        )

        allItems = repository.allItems
        playerProgress = db.playerProgressDao().observeProgress()
        achievements = db.achievementDao().observeAll()

        val today = LocalDate.now(ZoneId.systemDefault()).toEpochDay()
        val thisWeek = LocalDate.now(ZoneId.systemDefault()).with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)).toEpochDay()
        val thisMonth = LocalDate.now(ZoneId.systemDefault()).withDayOfMonth(1).toEpochDay()

        activeQuests = db.questDao().observeActiveQuests(
            daily = QuestType.DAILY,
            today = today,
            weekly = QuestType.WEEKLY,
            thisWeek = thisWeek,
            monthly = QuestType.MONTHLY,
            thisMonth = thisMonth
        )

        viewModelScope.launch {
            gamificationManager.ensureAchievementsSeeded()
            gamificationManager.ensureActiveQuests()
            gamificationManager.updateStreakOnAppOpen()
        }
    }

    fun addItem(
        name: String,
        quantity: Int? = null,
        measurement: String? = null,
        measurementValue: Double? = null
    ) {
        if (name.isBlank()) {
            _snackbarMessage.value = "Item name cannot be empty"
            return
        }
        val item = GroceryItem(
            name = name.trim(),
            quantity = quantity,
            measurement = measurement,
            measurementValue = measurementValue
        )
        viewModelScope.launch {
            repository.insert(item)
            _snackbarMessage.value = "Item added successfully"
            postEvent(gamificationManager.recordAction(GameAction.ITEM_ADDED))
        }
    }

    fun importItems(names: List<String>) {
        if (names.isEmpty()) return
        viewModelScope.launch {
            names.forEach { name -> repository.insert(GroceryItem(name = name.trim())) }
            postEvent(gamificationManager.recordAction(GameAction.LIST_IMPORTED, count = names.size))
        }
    }

    fun updateItem(item: GroceryItem) {
        if (item.name.isBlank()) {
            _snackbarMessage.value = "Item name cannot be empty"
            return
        }
        viewModelScope.launch {
            repository.update(item)
            _snackbarMessage.value = "Item updated successfully"
        }
    }

    fun deleteItem(item: GroceryItem) {
        viewModelScope.launch {
            _lastDeletedItem.value = item
            repository.delete(item)
            _snackbarMessage.value = "Item deleted"
        }
    }

    fun undoDelete() {
        val deletedItem = _lastDeletedItem.value ?: return
        viewModelScope.launch {
            repository.insert(deletedItem)
            _lastDeletedItem.value = null
            _snackbarMessage.value = "Item restored"
        }
    }

    fun clearAllItems() {
        viewModelScope.launch {
            repository.clearAll()
            _snackbarMessage.value = "All items cleared"
            postEvent(gamificationManager.recordAction(GameAction.LIST_CLEARED))
        }
    }

    fun toggleCartStatus(item: GroceryItem) {
        viewModelScope.launch {
            val willBeInCart = !item.isInCart
            repository.toggleCartStatus(item)
            val action = if (willBeInCart) GameAction.ITEM_COMPLETED else GameAction.ITEM_UNCHECKED
            postEvent(gamificationManager.recordAction(action))
        }
    }

    fun recordExport() {
        viewModelScope.launch {
            postEvent(gamificationManager.recordAction(GameAction.LIST_EXPORTED))
        }
    }

    fun recordReminderSet() {
        viewModelScope.launch {
            postEvent(gamificationManager.recordAction(GameAction.REMINDER_SET))
        }
    }

    fun claimQuest(questId: Long) {
        viewModelScope.launch {
            gamificationManager.claimQuest(questId)
        }
    }

    suspend fun getAllItemsSync(): List<GroceryItem> = repository.getAllItemsSync()

    suspend fun getItemsInRange(startMs: Long, endMs: Long): List<GroceryItem> =
        repository.getItemsInRange(startMs, endMs)

    suspend fun getAllNames(): List<String> = repository.getAllNames()

    private fun postEvent(event: GamificationEvent) {
        if (event.xpGained > 0 || event.coinsGained > 0 || event.leveledUp ||
            event.unlockedAchievements.isNotEmpty() || event.completedQuests.isNotEmpty()
        ) {
            _gamificationEvent.value = event
        }
    }

    fun consumeGamificationEvent() {
        _gamificationEvent.value = null
    }

    fun resetSnackbarMessage() {
        _snackbarMessage.value = null
    }
}
