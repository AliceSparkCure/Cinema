package com.example.cinema.lab44.data

import com.example.cinema.lab44.SessionUi44
import com.example.cinema.lab44.data.api.CinemaApi
import com.example.cinema.lab44.data.api.SessionDto
import com.example.cinema.lab44.data.api.toEntity
import com.example.cinema.lab44.data.api.toRequest
import com.example.cinema.lab44.data.db.FavoriteDao
import com.example.cinema.lab44.data.db.FavoriteEntity
import com.example.cinema.lab44.data.db.MovieDao
import com.example.cinema.lab44.data.db.MovieEntity
import com.example.cinema.lab44.data.db.SessionDao
import com.example.cinema.lab44.data.db.SessionEntity
import com.example.cinema.lab44.data.db.SessionWithMovie
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine

data class SessionWithFavorite(
    val session: SessionUi44,
    val isFavorite: Boolean
)

class SessionRepository44(
    private val sessionDao: SessionDao,
    private val movieDao: MovieDao,
    private val favoriteDao: FavoriteDao,
    private val api: CinemaApi
) {
    private val _isOnline = MutableStateFlow(true)
    val isOnline: StateFlow<Boolean> = _isOnline

    fun observeAll(userId: Long): Flow<List<SessionWithFavorite>> =
        combine(
            sessionDao.observeAllWithMovie(),
            favoriteDao.observeSessionIds(userId)
        ) { sessions, favIds ->
            val set = favIds.toSet()
            sessions.map { SessionWithFavorite(it.toUi(), it.sessionId in set) }
        }

    fun observeFavorites(userId: Long): Flow<List<SessionUi44>> =
        combine(
            sessionDao.observeAllWithMovie(),
            favoriteDao.observeSessionIds(userId)
        ) { sessions, favIds ->
            val set = favIds.toSet()
            sessions.filter { it.sessionId in set }.map { it.toUi() }
        }

    suspend fun getSession(id: Long): SessionUi44? =
        sessionDao.getWithMovieById(id)?.toUi()

    suspend fun getMoviesOnce(): List<MovieEntity> = movieDao.getAll()

    suspend fun syncFromServer() {
        try {
            val movies = api.getMovies()
            val sessions = api.getSessions()
            movieDao.deleteAll()
            movieDao.insertAll(movies.map { it.toEntity() })
            sessionDao.deleteAll()
            sessionDao.insertAll(sessions.map { it.toEntity() })
            _isOnline.value = true
        } catch (e: Exception) {
            _isOnline.value = false
        }
    }

    suspend fun addSession(movieId: Long, dateTime: String, hall: String, price: Double): Result<Unit> {
        return try {
            val dto = SessionDto(movieId = movieId, dateTime = dateTime, hall = hall, price = price)
            val created = api.createSession(dto.toRequest())
            sessionDao.insert(created.toEntity())
            _isOnline.value = true
            Result.success(Unit)
        } catch (e: Exception) {
            _isOnline.value = false
            Result.failure(e)
        }
    }

    suspend fun updateSession(id: Long, movieId: Long, dateTime: String, hall: String, price: Double): Result<Unit> {
        return try {
            val dto = SessionDto(id = id, movieId = movieId, dateTime = dateTime, hall = hall, price = price)
            val updated = api.updateSession(id, dto.toRequest())
            sessionDao.update(updated.toEntity())
            _isOnline.value = true
            Result.success(Unit)
        } catch (e: Exception) {
            _isOnline.value = false
            Result.failure(e)
        }
    }

    suspend fun deleteSession(id: Long): Result<Unit> {
        return try {
            api.deleteSession(id)
            sessionDao.deleteById(id)
            _isOnline.value = true
            Result.success(Unit)
        } catch (e: Exception) {
            _isOnline.value = false
            Result.failure(e)
        }
    }

    suspend fun isFavorite(userId: Long, sessionId: Long): Boolean =
        favoriteDao.exists(userId, sessionId)

    suspend fun toggleFavorite(userId: Long, sessionId: Long) {
        if (favoriteDao.exists(userId, sessionId)) favoriteDao.delete(userId, sessionId)
        else favoriteDao.insert(FavoriteEntity(userId, sessionId))
    }

    suspend fun ensureSeeded() {
        if (movieDao.count() == 0L) {
            val ids = movieDao.insertAll(SeedData44.movies)
            sessionDao.insertAll(SeedData44.sessions(ids))
        }
    }

    private fun SessionWithMovie.toUi() = SessionUi44(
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

    suspend fun clearDatabase() {
        sessionDao.deleteAll()
        movieDao.deleteAll()
        favoriteDao.deleteAll()
        // Заново засеять фильмы и сеансы
        ensureSeeded()
    }
}