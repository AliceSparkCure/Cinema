package com.example.cinema.lab43.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface MovieDao {
    @Query("SELECT * FROM movies ORDER BY id ASC")
    fun observeAll(): Flow<List<MovieEntity>>

    @Query("DELETE FROM movies")
    suspend fun deleteAll()

    @Query("SELECT * FROM movies ORDER BY id ASC")
    suspend fun getAll(): List<MovieEntity>

    @Query("SELECT * FROM movies WHERE id = :id")
    suspend fun getById(id: Long): MovieEntity?

    @Query("SELECT COUNT(*) FROM movies")
    suspend fun count(): Long

    @Insert
    suspend fun insertAll(movies: List<MovieEntity>): List<Long>
}