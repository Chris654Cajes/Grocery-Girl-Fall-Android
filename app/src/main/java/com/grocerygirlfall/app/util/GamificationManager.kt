package com.grocerygirlfall.app.util

import android.content.Context
import com.grocerygirlfall.app.data.dao.AchievementDao
import com.grocerygirlfall.app.data.dao.QuestDao
import com.grocerygirlfall.app.data.dao.PlayerProgressDao
import com.grocerygirlfall.app.data.entity.Achievement
import com.grocerygirlfall.app.data.entity.Quest
import com.grocerygirlfall.app.data.entity.QuestType
import com.grocerygirlfall.app.data.entity.PlayerProgress
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.TemporalAdjusters
import kotlin.random.Random

/**
 * Result of an XP-granting action, used by the UI layer to show toasts,
 * level-up dialogs, and achievement-unlock dialogs.
 */
data class GamificationEvent(
    val xpGained: Int = 0,
    val coinsGained: Int = 0,
    val leveledUp: Boolean = false,
    val newLevel: Int = 1,
    val unlockedAchievements: List<Achievement> = emptyList(),
    val completedQuests: List<Quest> = emptyList()
)

/** Actions the player can perform that feed the gamification system. */
enum class GameAction {
    ITEM_ADDED,
    ITEM_COMPLETED,
    ITEM_UNCHECKED,
    LIST_CLEARED,
    LIST_IMPORTED,
    LIST_EXPORTED,
    REMINDER_SET
}

class GamificationManager(
    private val context: Context,
    private val progressDao: PlayerProgressDao,
    private val achievementDao: AchievementDao,
    private val questDao: QuestDao
) {

    companion object {
        private const val XP_ITEM_ADDED = 5
        private const val XP_ITEM_COMPLETED = 10
        private const val XP_LIST_CLEARED = 25
        private const val XP_LIST_IMPORTED = 8
        private const val XP_LIST_EXPORTED = 15
        private const val XP_REMINDER_SET = 10

        private const val COINS_ITEM_COMPLETED = 2
        private const val COINS_LIST_CLEARED = 10

        val ACHIEVEMENT_CATALOG = listOf(
            Achievement("first_step", "First Step", "Add your very first item", "quest", 20, 5, 1),
            Achievement("century_club", "Century Club", "Add 100 items in total", "trophy", 100, 30, 100),
            Achievement("checklist_hero", "Checklist Hero", "Check off 25 items", "check_circle", 60, 15, 25),
            Achievement("checklist_legend", "Checklist Legend", "Check off 250 items", "trophy", 200, 60, 250),
            Achievement("tidy_shopper", "Tidy Shopper", "Clear your list 5 times", "star", 50, 15, 5),
            Achievement("import_master", "Import Master", "Import 50 items via paste or file", "import", 60, 20, 50),
            Achievement("streak_starter", "Streak Starter", "Reach a 3-day streak", "flame", 40, 10, 3),
            Achievement("streak_warrior", "Streak Warrior", "Reach a 7-day streak", "flame", 100, 30, 7),
            Achievement("streak_legend", "Streak Legend", "Reach a 30-day streak", "flame", 400, 120, 30),
            Achievement("planner", "Planner", "Set 10 shopping reminders", "alarm", 50, 15, 10),
            Achievement("archivist", "Archivist", "Export your list 10 times", "export", 60, 20, 10)
        )

        private data class QuestTemplate(
            val key: String,
            val title: String,
            val description: String,
            val iconKey: String,
            val target: Int,
            val xp: Int,
            val coins: Int
        )

        private val DAILY_QUEST_POOL = listOf(
            QuestTemplate("add_3", "Stock Up", "Add 3 items to your list", "quest", 3, 15, 5),
            QuestTemplate("complete_5", "Cart Sweep", "Check off 5 items", "check_circle", 5, 20, 8),
            QuestTemplate("clear_list", "Fresh Start", "Clear your entire list", "star", 1, 25, 10),
            QuestTemplate("import_list", "Bulk Loader", "Import items via paste or file", "import", 1, 15, 5),
            QuestTemplate("export_list", "Cartographer", "Export a report of your list", "export", 1, 20, 8),
            QuestTemplate("add_5", "Big Haul", "Add 5 items to your list", "quest", 5, 20, 8),
            QuestTemplate("complete_3", "Quick Wins", "Check off 3 items", "check_circle", 3, 12, 5)
        )

        private val WEEKLY_QUEST_POOL = listOf(
            QuestTemplate("add_20", "Weekly Stock", "Add 20 items this week", "quest", 20, 100, 40),
            QuestTemplate("complete_30", "Shopping Spree", "Check off 30 items this week", "check_circle", 30, 150, 60),
            QuestTemplate("clear_list_3", "Clean Slate", "Clear your list 3 times", "star", 3, 120, 50),
            QuestTemplate("import_3", "Importer Extraordinaire", "Import 3 times this week", "import", 3, 80, 30),
            QuestTemplate("reminder_5", "Organized", "Set 5 reminders this week", "alarm", 5, 100, 40)
        )

        private val MONTHLY_QUEST_POOL = listOf(
            QuestTemplate("add_100", "Monthly Haul", "Add 100 items this month", "quest", 100, 500, 200),
            QuestTemplate("complete_150", "Grocery Legend", "Check off 150 items this month", "check_circle", 150, 750, 300),
            QuestTemplate("clear_list_10", "Tidy Pro", "Clear your list 10 times", "star", 10, 400, 150),
            QuestTemplate("import_10", "Data Entry King", "Import 10 times this month", "import", 10, 300, 120)
        )
    }

    private fun todayEpochDay(): Long =
        LocalDate.now(ZoneId.systemDefault()).toEpochDay()

    private fun thisWeekEpochDay(): Long =
        LocalDate.now(ZoneId.systemDefault()).with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)).toEpochDay()

    private fun thisMonthEpochDay(): Long =
        LocalDate.now(ZoneId.systemDefault()).withDayOfMonth(1).toEpochDay()

    suspend fun getOrCreateProgress(): PlayerProgress {
        val existing = progressDao.getProgress()
        if (existing != null) return existing
        val fresh = PlayerProgress(lastActiveEpochDay = todayEpochDay())
        progressDao.insert(fresh)
        return fresh
    }

    suspend fun ensureAchievementsSeeded() {
        if (achievementDao.count() == 0) {
            achievementDao.insertAll(ACHIEVEMENT_CATALOG)
        }
    }

    suspend fun ensureActiveQuests(): List<Quest> {
        val today = todayEpochDay()
        val thisWeek = thisWeekEpochDay()
        val thisMonth = thisMonthEpochDay()

        // Check if we already have quests for these periods.
        val existingDaily = questDao.getForPeriod(QuestType.DAILY, today)
        val existingWeekly = questDao.getForPeriod(QuestType.WEEKLY, thisWeek)
        val existingMonthly = questDao.getForPeriod(QuestType.MONTHLY, thisMonth)

        if (existingDaily.isNotEmpty() || existingWeekly.isNotEmpty() || existingMonthly.isNotEmpty()) {
            return (existingDaily + existingWeekly + existingMonthly)
        }

        // Clear only if we are seeding new ones
        questDao.clearOldQuests(QuestType.DAILY, today)
        questDao.clearOldQuests(QuestType.WEEKLY, thisWeek)
        questDao.clearOldQuests(QuestType.MONTHLY, thisMonth)

        val allActive = mutableListOf<Quest>()

        // Seed Daily
        var daily = questDao.getForPeriod(QuestType.DAILY, today)
        if (daily.isEmpty()) {
            val chosen = DAILY_QUEST_POOL.shuffled(Random(System.currentTimeMillis())).take(3)
            questDao.insertAll(chosen.map { t ->
                Quest(type = QuestType.DAILY, questKey = t.key, epochPeriod = today, title = t.title, description = t.description, iconKey = t.iconKey, targetValue = t.target, xpReward = t.xp, coinReward = t.coins)
            })
            daily = questDao.getForPeriod(QuestType.DAILY, today)
        }
        allActive.addAll(daily)

        // Seed Weekly
        var weekly = questDao.getForPeriod(QuestType.WEEKLY, thisWeek)
        if (weekly.isEmpty()) {
            val chosen = WEEKLY_QUEST_POOL.shuffled(Random(System.currentTimeMillis() + 1)).take(2)
            questDao.insertAll(chosen.map { t ->
                Quest(type = QuestType.WEEKLY, questKey = t.key, epochPeriod = thisWeek, title = t.title, description = t.description, iconKey = t.iconKey, targetValue = t.target, xpReward = t.xp, coinReward = t.coins)
            })
            weekly = questDao.getForPeriod(QuestType.WEEKLY, thisWeek)
        }
        allActive.addAll(weekly)

        // Seed Monthly
        var monthly = questDao.getForPeriod(QuestType.MONTHLY, thisMonth)
        if (monthly.isEmpty()) {
            val chosen = MONTHLY_QUEST_POOL.shuffled(Random(System.currentTimeMillis() + 2)).take(1)
            questDao.insertAll(chosen.map { t ->
                Quest(type = QuestType.MONTHLY, questKey = t.key, epochPeriod = thisMonth, title = t.title, description = t.description, iconKey = t.iconKey, targetValue = t.target, xpReward = t.xp, coinReward = t.coins)
            })
            monthly = questDao.getForPeriod(QuestType.MONTHLY, thisMonth)
        }
        allActive.addAll(monthly)

        return allActive
    }

    /** Call once per app foreground/session start to update the daily streak. */
    suspend fun updateStreakOnAppOpen(): PlayerProgress {
        val progress = getOrCreateProgress()
        val today = todayEpochDay()
        if (progress.lastActiveEpochDay == today) return progress

        val dayDiff = today - progress.lastActiveEpochDay
        val newStreak = when {
            progress.lastActiveEpochDay == 0L -> 1
            dayDiff == 1L -> progress.currentStreak + 1
            else -> 1
        }
        val updated = progress.copy(
            currentStreak = newStreak,
            longestStreak = maxOf(newStreak, progress.longestStreak),
            lastActiveEpochDay = today
        )
        progressDao.update(updated)
        return updated
    }

    /**
     * Central entry point: apply the effects of [action] and return a
     * [GamificationEvent] describing what the UI should celebrate.
     */
    suspend fun recordAction(action: GameAction, count: Int = 1): GamificationEvent {
        ensureAchievementsSeeded()
        var progress = getOrCreateProgress()

        var xp = 0
        var coins = 0

        when (action) {
            GameAction.ITEM_ADDED -> {
                xp = XP_ITEM_ADDED * count
                progress = progress.copy(totalItemsAdded = progress.totalItemsAdded + count)
            }
            GameAction.ITEM_COMPLETED -> {
                xp = XP_ITEM_COMPLETED * count
                coins = COINS_ITEM_COMPLETED * count
                progress = progress.copy(totalItemsCompleted = progress.totalItemsCompleted + count)
            }
            GameAction.ITEM_UNCHECKED -> {
                // No penalty — just don't grant anything.
            }
            GameAction.LIST_CLEARED -> {
                xp = XP_LIST_CLEARED
                coins = COINS_LIST_CLEARED
                progress = progress.copy(totalListsCleared = progress.totalListsCleared + 1)
            }
            GameAction.LIST_IMPORTED -> {
                xp = XP_LIST_IMPORTED
                progress = progress.copy(totalImports = progress.totalImports + count)
            }
            GameAction.LIST_EXPORTED -> {
                xp = XP_LIST_EXPORTED
                progress = progress.copy(totalExports = progress.totalExports + 1)
            }
            GameAction.REMINDER_SET -> {
                xp = XP_REMINDER_SET
                progress = progress.copy(totalRemindersSet = progress.totalRemindersSet + 1)
            }
        }

        val (afterXp, leveledUp, newLevel) = applyXp(progress, xp)
        val afterCoins = afterXp.copy(coins = afterXp.coins + coins)
        progressDao.update(afterCoins)

        val unlocked = evaluateAchievements(afterCoins)
        val completedQuests = evaluateQuests(action, count)

        return GamificationEvent(
            xpGained = xp,
            coinsGained = coins,
            leveledUp = leveledUp,
            newLevel = newLevel,
            unlockedAchievements = unlocked,
            completedQuests = completedQuests
        )
    }

    private fun applyXp(progress: PlayerProgress, xpGained: Int): Triple<PlayerProgress, Boolean, Int> {
        if (xpGained <= 0) return Triple(progress, false, progress.level)

        var level = progress.level
        var currentXp = progress.currentXp + xpGained
        var leveledUp = false

        var required = PlayerProgress.xpRequiredForLevel(level)
        while (currentXp >= required) {
            currentXp -= required
            level += 1
            leveledUp = true
            required = PlayerProgress.xpRequiredForLevel(level)
        }

        return Triple(progress.copy(level = level, currentXp = currentXp), leveledUp, level)
    }

    private suspend fun evaluateAchievements(progress: PlayerProgress): List<Achievement> {
        val unlockedNow = mutableListOf<Achievement>()
        val all = achievementDao.getAll()

        for (achievement in all) {
            if (achievement.isUnlocked) continue

            val progressValue = when (achievement.key) {
                "first_step", "century_club" -> progress.totalItemsAdded
                "checklist_hero", "checklist_legend" -> progress.totalItemsCompleted
                "tidy_shopper" -> progress.totalListsCleared
                "import_master" -> progress.totalImports
                "streak_starter", "streak_warrior", "streak_legend" -> progress.longestStreak
                "planner" -> progress.totalRemindersSet
                "archivist" -> progress.totalExports
                else -> achievement.currentValue
            }

            val shouldUnlock = progressValue >= achievement.targetValue
            if (shouldUnlock) {
                val updated = achievement.copy(
                    currentValue = progressValue,
                    isUnlocked = true,
                    unlockedAtMs = System.currentTimeMillis()
                )
                achievementDao.update(updated)
                unlockedNow.add(updated)

                // Achievement rewards are additional XP/coins on top of the action's own reward.
                val current = getOrCreateProgress()
                val (afterXp, _, _) = applyXp(current, updated.xpReward)
                progressDao.update(afterXp.copy(coins = afterXp.coins + updated.coinReward))
            } else if (progressValue != achievement.currentValue) {
                achievementDao.update(achievement.copy(currentValue = progressValue))
            }
        }
        return unlockedNow
    }

    private suspend fun evaluateQuests(action: GameAction, count: Int): List<Quest> {
        val activeQuests = ensureActiveQuests()
        if (activeQuests.isEmpty()) return emptyList()

        val relevantKeys = when (action) {
            GameAction.ITEM_ADDED -> setOf("add_3", "add_5", "add_20", "add_100")
            GameAction.ITEM_COMPLETED -> setOf("complete_5", "complete_3", "complete_30", "complete_150")
            GameAction.LIST_CLEARED -> setOf("clear_list", "clear_list_3", "clear_list_10")
            GameAction.LIST_IMPORTED -> setOf("import_list", "import_3", "import_10")
            GameAction.LIST_EXPORTED -> setOf("export_list")
            GameAction.REMINDER_SET -> setOf("reminder_5")
            else -> emptySet()
        }
        if (relevantKeys.isEmpty()) return emptyList()

        val completedNow = mutableListOf<Quest>()
        for (quest in activeQuests) {
            if (quest.isCompleted) continue
            if (quest.questKey !in relevantKeys) continue

            val newValue = (quest.currentValue + count).coerceAtMost(quest.targetValue)
            val nowComplete = newValue >= quest.targetValue
            val updated = quest.copy(currentValue = newValue, isCompleted = nowComplete)
            questDao.update(updated)
            if (nowComplete) completedNow.add(updated)
        }
        return completedNow
    }

    /** Claim a completed quest's reward. Returns the updated quest, or null if not claimable. */
    suspend fun claimQuest(questId: Long): Quest? {
        val quest = questDao.getById(questId) ?: return null
        if (!quest.isCompleted || quest.isClaimed) return null

        val progress = getOrCreateProgress()
        val (afterXp, _, _) = applyXp(progress, quest.xpReward)
        progressDao.update(afterXp.copy(coins = afterXp.coins + quest.coinReward))

        val claimed = quest.copy(isClaimed = true)
        questDao.update(claimed)
        return claimed
    }
}
