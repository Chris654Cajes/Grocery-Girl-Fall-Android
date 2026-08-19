// File: data/dao/AchievementDao.kt
package com.grocerygirlfall.app.data.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.grocerygirlfall.app.data.entity.Achievement

@Dao
interface AchievementDao {

    @Query("SELECT * FROM achievements ORDER BY isUnlocked DESC, targetValue ASC")
    fun observeAll(): LiveData<List<Achievement>>

    @Query("SELECT * FROM achievements")
    suspend fun getAll(): List<Achievement>

    @Query("SELECT * FROM achievements WHERE key = :key LIMIT 1")
    suspend fun getByKey(key: String): Achievement?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(achievements: List<Achievement>)

    @Update
    suspend fun update(achievement: Achievement)

    @Query("SELECT COUNT(*) FROM achievements")
    suspend fun count(): Int
}
