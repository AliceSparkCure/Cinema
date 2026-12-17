package com.example.cinema.lab39.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cinema.lab39.SessionUi39
import com.example.cinema.lab39.StaticData39
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class DetailViewModel39 : ViewModel() {
    private val _session = MutableStateFlow<SessionUi39?>(null)
    val session: StateFlow<SessionUi39?> = _session

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading

    fun load(id: Long) {
        viewModelScope.launch {
            _isLoading.value = true
            delay(300) // имитация запроса
            _session.value = StaticData39.sessions.firstOrNull { it.id == id }
            _isLoading.value = false
        }
    }
}