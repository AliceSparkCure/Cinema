package com.example.cinema.lab44.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoriteDao {
    @Query("SELECT sessionId FROM favorites WHERE userId = :userId")
    fun observeSessionIds(userId: Long): Flow<List<Long>>

    @Query("SELECT EXISTS(SELECT 1 FROM favorites WHERE userId = :userId AND sessionId = :sessionId)")
    suspend fun exists(userId: Long, sessionId: Long): Boolean

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(fav: FavoriteEntity)

    @Query("DELETE FROM favorites WHERE userId = :userId AND sessionId = :sessionId")
    suspend fun delete(userId: Long, sessionId: Long)

    @Query("DELETE FROM favorites")
    suspend fun deleteAll()
}