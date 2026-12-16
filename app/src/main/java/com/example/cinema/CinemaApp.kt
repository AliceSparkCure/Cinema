package com.example.cinema

import android.app.Application
import com.example.cinema.lab42.data.api.MockServer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class CinemaApp : Application() {

    // ─── Lab40 ───
    val database: com.example.cinema.lab40.data.db.CinemaDatabase by lazy {
        com.example.cinema.lab40.data.db.CinemaDatabase.get(this)
    }
    val sessionRepository: com.example.cinema.lab40.data.SessionRepository by lazy {
        com.example.cinema.lab40.data.SessionRepository(database.sessionDao(), database.movieDao())
    }
    val authRepository: com.example.cinema.lab40.core.auth.AuthRepository by lazy {
        com.example.cinema.lab40.core.auth.AuthRepository(database.userDao())
    }

    // ─── Lab41 ───
    val database41: com.example.cinema.lab41.data.db.CinemaDatabase41 by lazy {
        com.example.cinema.lab41.data.db.CinemaDatabase41.get(this)
    }
    val sessionRepository41: com.example.cinema.lab41.data.SessionRepository41 by lazy {
        com.example.cinema.lab41.data.SessionRepository41(
            database41.sessionDao(), database41.movieDao(), database41.favoriteDao()
        )
    }
    val authRepository41: com.example.cinema.lab41.core.auth.AuthRepository41 by lazy {
        com.example.cinema.lab41.core.auth.AuthRepository41(database41.userDao())
    }

    // ─── Lab42 ───
    val api = com.example.cinema.lab42.data.api.ApiClient.api

    val database42: com.example.cinema.lab42.data.db.CinemaDatabase42 by lazy {
        com.example.cinema.lab42.data.db.CinemaDatabase42.get(this)
    }
    val sessionRepository42: com.example.cinema.lab42.data.SessionRepository42 by lazy {
        com.example.cinema.lab42.data.SessionRepository42(
            database42.sessionDao(), database42.movieDao(), database42.favoriteDao(), api
        )
    }
    val authRepository42: com.example.cinema.lab42.core.auth.AuthRepository42 by lazy {
        com.example.cinema.lab42.core.auth.AuthRepository42(database42.userDao())
    }

    // ─── Lab43 ───
    val api43 = com.example.cinema.lab43.data.api.ApiClient.api

    val database43: com.example.cinema.lab43.data.db.CinemaDatabase43 by lazy {
        com.example.cinema.lab43.data.db.CinemaDatabase43.get(this)
    }
    val sessionRepository43: com.example.cinema.lab43.data.SessionRepository43 by lazy {
        com.example.cinema.lab43.data.SessionRepository43(
            database43.sessionDao(), database43.movieDao(), database43.favoriteDao(), api43
        )
    }
    val authRepository43: com.example.cinema.lab43.core.auth.AuthRepository43 by lazy {
        com.example.cinema.lab43.core.auth.AuthRepository43(database43.userDao())
    }

    // ─── Mock-сервер ───
    var mockServer: MockServer? = null
        private set

    fun startMockServer() {
        if (mockServer == null) {
            try {
                mockServer = MockServer(8080).apply { start() }
            } catch (e: Exception) {
                mockServer = null
            }
        }
    }

    fun stopMockServer() {
        try { mockServer?.stop() } catch (_: Exception) {}
        mockServer = null
    }

    // ─── Lab44 ───
    val api44 = com.example.cinema.lab44.data.api.ApiClient.api

    val database44: com.example.cinema.lab44.data.db.CinemaDatabase44 by lazy {
        com.example.cinema.lab44.data.db.CinemaDatabase44.get(this)
    }
    val sessionRepository44: com.example.cinema.lab44.data.SessionRepository44 by lazy {
        com.example.cinema.lab44.data.SessionRepository44(
            database44.sessionDao(), database44.movieDao(), database44.favoriteDao(), api44
        )
    }
    val authRepository44: com.example.cinema.lab44.core.auth.AuthRepository44 by lazy {
        com.example.cinema.lab44.core.auth.AuthRepository44(database44.userDao())
    }

    override fun onCreate() {
        super.onCreate()
        startMockServer()
        CoroutineScope(Dispatchers.IO).launch {
            sessionRepository.ensureSeeded()
            sessionRepository41.ensureSeeded()
            sessionRepository42.ensureSeeded()
            sessionRepository42.syncFromServer()
            sessionRepository43.ensureSeeded()
            sessionRepository43.syncFromServer()
            sessionRepository44.ensureSeeded()
            sessionRepository44.syncFromServer()
        }
    }

    override fun onTerminate() {
        stopMockServer()
        super.onTerminate()
    }
}