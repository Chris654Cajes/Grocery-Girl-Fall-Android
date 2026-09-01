package com.grocerygirlfall.app.data.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.grocerygirlfall.app.data.entity.Quest
import com.grocerygirlfall.app.data.entity.QuestType

@Dao
interface QuestDao {

    @Query("SELECT * FROM quests WHERE type = :type AND epochPeriod = :epochPeriod ORDER BY id ASC")
    fun observeForPeriod(type: QuestType, epochPeriod: Long): LiveData<List<Quest>>

    @Query("SELECT * FROM quests WHERE (type = :daily AND epochPeriod = :today) OR (type = :weekly AND epochPeriod = :thisWeek) OR (type = :monthly AND epochPeriod = :thisMonth) ORDER BY type ASC, id ASC")
    fun observeActiveQuests(
        daily: QuestType = QuestType.DAILY,
        today: Long,
        weekly: QuestType = QuestType.WEEKLY,
        thisWeek: Long,
        monthly: QuestType = QuestType.MONTHLY,
        thisMonth: Long
    ): LiveData<List<Quest>>

    @Query("SELECT * FROM quests WHERE type = :type AND epochPeriod = :epochPeriod ORDER BY id ASC")
    suspend fun getForPeriod(type: QuestType, epochPeriod: Long): List<Quest>

    @Query("SELECT * FROM quests WHERE id = :id")
    suspend fun getById(id: Long): Quest?

    @Query("SELECT * FROM quests WHERE isCompleted = 1 AND isClaimed = 0")
    suspend fun getAllUnclaimedCompleted(): List<Quest>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(quests: List<Quest>)

    @Update
    suspend fun update(quest: Quest)

    @Query("DELETE FROM quests WHERE type = :type AND epochPeriod != :keepEpochPeriod")
    suspend fun clearOldQuests(type: QuestType, keepEpochPeriod: Long)
}
