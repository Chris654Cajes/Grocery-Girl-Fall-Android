// File: data/database/AppDatabase.kt
package com.grocerygirlfall.app.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.grocerygirlfall.app.data.dao.GroceryDao
import com.grocerygirlfall.app.data.entity.GroceryItem

/**
 * Room database for the Grocery Girl Fall app.
 * This is a singleton that manages the database instance.
 */
@Database(
    entities = [GroceryItem::class],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    /**
     * Returns the DAO for grocery items.
     */
    abstract fun groceryDao(): GroceryDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        // Migration from version 1 to 2: Add measurement_value column
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("ALTER TABLE grocery_items ADD COLUMN measurement_value REAL")
            }
        }

        /**
         * Gets the singleton database instance.
         * Creates the database if it doesn't exist.
         *
         * @param context The application context
         * @return The AppDatabase instance
         */
        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "grocery_girl_fall_database"
                )
                    .addMigrations(MIGRATION_1_2)
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
