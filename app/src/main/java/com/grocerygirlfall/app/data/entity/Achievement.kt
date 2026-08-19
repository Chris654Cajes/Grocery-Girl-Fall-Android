// File: data/entity/Achievement.kt
package com.grocerygirlfall.app.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * A single-player achievement/badge. The catalog of achievements is defined in
 * code (see GamificationManager.ACHIEVEMENT_CATALOG) and rows are seeded on
 * first run; this entity only tracks unlock state and progress per key.
 */
@Entity(tableName = "achievements")
data class Achievement(
    @PrimaryKey
    val key: String,

    val title: String,
    val description: String,
    val iconKey: String,
    val xpReward: Int,
    val coinReward: Int,
    val targetValue: Int,

    val currentValue: Int = 0,
    val isUnlocked: Boolean = false,
    val unlockedAtMs: Long = 0L
)
