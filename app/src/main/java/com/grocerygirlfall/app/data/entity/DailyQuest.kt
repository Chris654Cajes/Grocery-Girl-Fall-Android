// File: data/entity/DailyQuest.kt
package com.grocerygirlfall.app.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * A daily quest instance. A fresh set of quests is generated for each
 * calendar day (keyed by [epochDay]); old rows are cleared out when a new
 * day's set is generated.
 */
@Entity(tableName = "daily_quests")
data class DailyQuest(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val questKey: String,
    val epochDay: Long,

    val title: String,
    val description: String,
    val iconKey: String,
    val targetValue: Int,
    val xpReward: Int,
    val coinReward: Int,

    val currentValue: Int = 0,
    val isCompleted: Boolean = false,
    val isClaimed: Boolean = false
)
