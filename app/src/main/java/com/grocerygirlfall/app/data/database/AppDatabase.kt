// File: data/database/AppDatabase.kt
package com.grocerygirlfall.app.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

import com.grocerygirlfall.app.data.dao.AchievementDao
import com.grocerygirlfall.app.data.dao.GroceryDao
import com.grocerygirlfall.app.data.dao.PlayerProgressDao
import com.grocerygirlfall.app.data.dao.QuestDao
import com.grocerygirlfall.app.data.entity.Achievement
import com.grocerygirlfall.app.data.entity.GroceryItem
import com.grocerygirlfall.app.data.entity.PlayerProgress
import com.grocerygirlfall.app.data.entity.Quest
import com.grocerygirlfall.app.data.entity.QuestType

class QuestTypeConverter {
    @TypeConverter
    fun fromQuestType(type: QuestType): String = type.name

    @TypeConverter
    fun toQuestType(value: String): QuestType = QuestType.valueOf(value)
}

/**
 * Room database for the Grocery Girl Fall app.
 * This is a singleton that manages the database instance.
 */
@Database(
    entities = [GroceryItem::class, PlayerProgress::class, Achievement::class, Quest::class],
    version = 8,
    exportSchema = false
)
@TypeConverters(QuestTypeConverter::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun groceryDao(): GroceryDao
    abstract fun playerProgressDao(): PlayerProgressDao
    abstract fun achievementDao(): AchievementDao
    abstract fun questDao(): QuestDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        // Migration from version 1 to 2: Add measurement_value column
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("ALTER TABLE grocery_items ADD COLUMN measurement_value REAL")
            }
        }

        // Migration from version 2 to 3: Add gamification tables. Existing
        // grocery_items data is preserved; only new tables are created.
        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `player_progress` (
                        `id` INTEGER NOT NULL,
                        `level` INTEGER NOT NULL,
                        `currentXp` INTEGER NOT NULL,
                        `coins` INTEGER NOT NULL,
                        `currentStreak` INTEGER NOT NULL,
                        `longestStreak` INTEGER NOT NULL,
                        `lastActiveEpochDay` INTEGER NOT NULL,
                        `totalItemsAdded` INTEGER NOT NULL,
                        `totalItemsCompleted` INTEGER NOT NULL,
                        `totalListsCleared` INTEGER NOT NULL,
                        `totalImports` INTEGER NOT NULL,
                        `totalExports` INTEGER NOT NULL,
                        `totalRemindersSet` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                database.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `achievements` (
                        `key` TEXT NOT NULL,
                        `title` TEXT NOT NULL,
                        `description` TEXT NOT NULL,
                        `iconKey` TEXT NOT NULL,
                        `xpReward` INTEGER NOT NULL,
                        `coinReward` INTEGER NOT NULL,
                        `targetValue` INTEGER NOT NULL,
                        `currentValue` INTEGER NOT NULL,
                        `isUnlocked` INTEGER NOT NULL,
                        `unlockedAtMs` INTEGER NOT NULL,
                        PRIMARY KEY(`key`)
                    )
                    """.trimIndent()
                )
                database.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `quests` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `type` TEXT NOT NULL,
                        `questKey` TEXT NOT NULL,
                        `epochPeriod` INTEGER NOT NULL,
                        `title` TEXT NOT NULL,
                        `description` TEXT NOT NULL,
                        `iconKey` TEXT NOT NULL,
                        `targetValue` INTEGER NOT NULL,
                        `xpReward` INTEGER NOT NULL,
                        `coinReward` INTEGER NOT NULL,
                        `currentValue` INTEGER NOT NULL,
                        `isCompleted` INTEGER NOT NULL,
                        `isClaimed` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "grocery_girl_fall_database"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
