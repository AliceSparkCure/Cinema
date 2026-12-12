package com.example.cinema.lab41.data

import com.example.cinema.lab41.SessionUi41
import com.example.cinema.lab41.data.db.FavoriteDao
import com.example.cinema.lab41.data.db.FavoriteEntity
import com.example.cinema.lab41.data.db.MovieDao
import com.example.cinema.lab41.data.db.MovieEntity
import com.example.cinema.lab41.data.db.SessionDao
import com.example.cinema.lab41.data.db.SessionEntity
import com.example.cinema.lab41.data.db.SessionWithMovie
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

data class SessionWithFavorite(
    val session: SessionUi41,
    val isFavorite: Boolean
)

class SessionRepository41(
    private val sessionDao: SessionDao,
    private val movieDao: MovieDao,
    private val favoriteDao: FavoriteDao
) {
    fun observeAll(userId: Long): Flow<List<SessionWithFavorite>> =
        combine(
            sessionDao.observeAllWithMovie(),
            favoriteDao.observeSessionIds(userId)
        ) { sessions, favIds ->
            val set = favIds.toSet()
            sessions.map { SessionWithFavorite(it.toUi(), it.sessionId in set) }
        }

    fun observeFavorites(userId: Long): Flow<List<SessionUi41>> =
        combine(
            sessionDao.observeAllWithMovie(),
            favoriteDao.observeSessionIds(userId)
        ) { sessions, favIds ->
            val set = favIds.toSet()
            sessions.filter { it.sessionId in set }.map { it.toUi() }
        }

    suspend fun getSession(id: Long): SessionUi41? =
        sessionDao.getWithMovieById(id)?.toUi()

    suspend fun getMoviesOnce(): List<MovieEntity> = movieDao.getAll()

    suspend fun addSession(movieId: Long, dateTime: String, hall: String, price: Double) {
        sessionDao.insert(SessionEntity(movieId = movieId, dateTime = dateTime, hall = hall, price = price))
    }

    suspend fun updateSession(id: Long, movieId: Long, dateTime: String, hall: String, price: Double) {
        sessionDao.update(SessionEntity(id = id, movieId = movieId, dateTime = dateTime, hall = hall, price = price))
    }

    suspend fun deleteSession(id: Long) { sessionDao.deleteById(id) }

    suspend fun isFavorite(userId: Long, sessionId: Long): Boolean =
        favoriteDao.exists(userId, sessionId)

    suspend fun toggleFavorite(userId: Long, sessionId: Long) {
        if (favoriteDao.exists(userId, sessionId)) favoriteDao.delete(userId, sessionId)
        else favoriteDao.insert(FavoriteEntity(userId, sessionId))
    }

    suspend fun ensureSeeded() {
        if (movieDao.count() == 0L) {
            val ids = movieDao.insertAll(SeedData41.movies)
            sessionDao.insertAll(SeedData41.sessions(ids))
        }
    }

    private fun SessionWithMovie.toUi() = SessionUi41(
        id = sessionId,
        movieId = movieId,
        movieTitle = title,
        genre = genre,
        description = description,
        durationMin = duration,
        dateTime = dateTime,
        hall = hall,
        price = price,
        poster = poster
    )
}