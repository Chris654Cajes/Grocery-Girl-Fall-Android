// File: data/dao/PlayerProgressDao.kt
package com.grocerygirlfall.app.data.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.grocerygirlfall.app.data.entity.PlayerProgress

@Dao
interface PlayerProgressDao {

    @Query("SELECT * FROM player_progress WHERE id = 1 LIMIT 1")
    fun observeProgress(): LiveData<PlayerProgress?>

    @Query("SELECT * FROM player_progress WHERE id = 1 LIMIT 1")
    suspend fun getProgress(): PlayerProgress?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(progress: PlayerProgress)

    @Update
    suspend fun update(progress: PlayerProgress)
}
