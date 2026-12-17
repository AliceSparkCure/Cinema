package com.example.cinema.lab39.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cinema.lab39.SessionUi39
import com.example.cinema.lab39.StaticData39
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class MainViewModel39 : ViewModel() {
    private val _sessions = MutableStateFlow<List<SessionUi39>>(emptyList())
    val sessions: StateFlow<List<SessionUi39>> = _sessions

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading

    init {
        loadSessions()
    }

    fun loadSessions() {
        viewModelScope.launch {
            _isLoading.value = true
            delay(400) // имитация запроса
            _sessions.value = StaticData39.sessions
            _isLoading.value = false
        }
    }
}