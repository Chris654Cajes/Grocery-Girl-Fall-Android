// File: data/entity/PlayerProgress.kt
package com.grocerygirlfall.app.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Single-row entity holding the player's single-player gamification state.
 * There is always exactly one row (id = 1).
 */
@Entity(tableName = "player_progress")
data class PlayerProgress(
    @PrimaryKey
    val id: Int = 1,

    val level: Int = 1,
    val currentXp: Int = 0,
    val coins: Int = 0,

    val currentStreak: Int = 0,
    val longestStreak: Int = 0,
    val lastActiveEpochDay: Long = 0L,

    val totalItemsAdded: Int = 0,
    val totalItemsCompleted: Int = 0,
    val totalListsCleared: Int = 0,
    val totalImports: Int = 0,
    val totalExports: Int = 0,
    val totalRemindersSet: Int = 0
) {
    companion object {
        /** XP required to advance FROM [level] to level+1. Scales up each level. */
        fun xpRequiredForLevel(level: Int): Int = 100 + (level - 1) * 40
    }

    fun xpRequiredForNextLevel(): Int = xpRequiredForLevel(level)

    fun xpProgressFraction(): Float {
        val required = xpRequiredForNextLevel()
        if (required <= 0) return 0f
        return (currentXp.toFloat() / required.toFloat()).coerceIn(0f, 1f)
    }
}
