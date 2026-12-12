package com.example.cinema

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import android.app.Application
import com.example.cinema.lab41.core.auth.AuthRepository41
import com.example.cinema.lab41.data.SessionRepository41
import com.example.cinema.lab41.data.db.CinemaDatabase41

class CinemaApp : Application() {
    // Lab40
    val database: com.example.cinema.lab40.data.db.CinemaDatabase by lazy {
        com.example.cinema.lab40.data.db.CinemaDatabase.get(this)
    }
    val sessionRepository: com.example.cinema.lab40.data.SessionRepository by lazy {
        com.example.cinema.lab40.data.SessionRepository(database.sessionDao(), database.movieDao())
    }
    val authRepository: com.example.cinema.lab40.core.auth.AuthRepository by lazy {
        com.example.cinema.lab40.core.auth.AuthRepository(database.userDao())
    }

    // Lab41
    val database41: CinemaDatabase41 by lazy { CinemaDatabase41.get(this) }
    val sessionRepository41: SessionRepository41 by lazy {
        SessionRepository41(database41.sessionDao(), database41.movieDao(), database41.favoriteDao())
    }
    val authRepository41: AuthRepository41 by lazy {
        AuthRepository41(database41.userDao())
    }

    override fun onCreate() {
        super.onCreate()
        CoroutineScope(Dispatchers.IO).launch {
            sessionRepository.ensureSeeded()
            sessionRepository41.ensureSeeded()
        }
    }
}