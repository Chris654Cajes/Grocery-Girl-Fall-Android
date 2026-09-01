package com.grocerygirlfall.app.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class QuestType { DAILY, WEEKLY, MONTHLY }

/**
 * A quest instance (daily, weekly, or monthly).
 */
@Entity(tableName = "quests")
data class Quest(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val type: QuestType,
    val questKey: String,
    val epochPeriod: Long, // epochDay for DAILY, epochDay of first day of week/month for others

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
