package com.example.cinema.lab43.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

data class SessionWithMovie(
    val sessionId: Long,
    val movieId: Long,
    val title: String,
    val genre: String,
    val description: String,
    val duration: Int,
    val poster: String,
    val dateTime: String,
    val hall: String,
    val price: Double
)

@Dao
interface SessionDao {
    @Query("""
        SELECT s.id AS sessionId, s.movieId, m.title, m.genre, m.description,
               m.duration, m.poster, s.dateTime, s.hall, s.price
        FROM sessions s
        INNER JOIN movies m ON s.movieId = m.id
        ORDER BY s.dateTime ASC
    """)
    fun observeAllWithMovie(): Flow<List<SessionWithMovie>>

    @Query("""
        SELECT s.id AS sessionId, s.movieId, m.title, m.genre, m.description,
               m.duration, m.poster, s.dateTime, s.hall, s.price
        FROM sessions s
        INNER JOIN movies m ON s.movieId = m.id
        WHERE s.id = :id
    """)
    suspend fun getWithMovieById(id: Long): SessionWithMovie?

    @Query("SELECT COUNT(*) FROM sessions")
    suspend fun count(): Long

    @Insert
    suspend fun insert(session: SessionEntity): Long

    @Insert
    suspend fun insertAll(sessions: List<SessionEntity>)

    @Update
    suspend fun update(session: SessionEntity)

    @Query("DELETE FROM sessions WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM sessions")
    suspend fun deleteAll()
}