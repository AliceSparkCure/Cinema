package com.example.cinema.lab40.data

import com.example.cinema.lab40.SessionUi40
import com.example.cinema.lab40.data.db.MovieDao
import com.example.cinema.lab40.data.db.MovieEntity
import com.example.cinema.lab40.data.db.SessionDao
import com.example.cinema.lab40.data.db.SessionEntity
import com.example.cinema.lab40.data.db.SessionWithMovie
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class SessionRepository(
    private val sessionDao: SessionDao,
    private val movieDao: MovieDao
) {
    val sessions: Flow<List<SessionUi40>> =
        sessionDao.observeAllWithMovie().map { list -> list.map { it.toUi() } }

    suspend fun getSession(id: Long): SessionUi40? =
        sessionDao.getWithMovieById(id)?.toUi()

    suspend fun getMoviesOnce(): List<MovieEntity> = movieDao.getAll()

    suspend fun addSession(movieId: Long, dateTime: String, hall: String, price: Double) {
        sessionDao.insert(SessionEntity(movieId = movieId, dateTime = dateTime, hall = hall, price = price))
    }

    suspend fun updateSession(id: Long, movieId: Long, dateTime: String, hall: String, price: Double) {
        sessionDao.update(SessionEntity(id = id, movieId = movieId, dateTime = dateTime, hall = hall, price = price))
    }

    suspend fun deleteSession(id: Long) {
        sessionDao.deleteById(id)
    }

    suspend fun ensureSeeded() {
        if (movieDao.count() == 0L) {
            val ids = movieDao.insertAll(SeedData.movies)
            sessionDao.insertAll(SeedData.sessions(ids))
        }
    }

    private fun SessionWithMovie.toUi() = SessionUi40(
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