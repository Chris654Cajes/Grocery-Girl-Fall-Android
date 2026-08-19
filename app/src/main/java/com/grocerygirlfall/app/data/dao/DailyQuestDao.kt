// File: data/dao/DailyQuestDao.kt
package com.grocerygirlfall.app.data.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.grocerygirlfall.app.data.entity.DailyQuest

@Dao
interface DailyQuestDao {

    @Query("SELECT * FROM daily_quests WHERE epochDay = :epochDay ORDER BY id ASC")
    fun observeForDay(epochDay: Long): LiveData<List<DailyQuest>>

    @Query("SELECT * FROM daily_quests WHERE epochDay = :epochDay ORDER BY id ASC")
    suspend fun getForDay(epochDay: Long): List<DailyQuest>

    @Query("SELECT COUNT(*) FROM daily_quests WHERE epochDay = :epochDay")
    suspend fun countForDay(epochDay: Long): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(quests: List<DailyQuest>)

    @Update
    suspend fun update(quest: DailyQuest)

    @Query("DELETE FROM daily_quests WHERE epochDay != :keepEpochDay")
    suspend fun clearOldQuests(keepEpochDay: Long)
}
