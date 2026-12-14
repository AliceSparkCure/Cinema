package com.example.cinema.lab43.screens

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.cinema.CinemaApp
import com.example.cinema.lab43.data.SessionWithFavorite
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class SortBy { DATE, PRICE, TITLE }
enum class PriceRange { ANY, CHEAP, MEDIUM, EXPENSIVE }

data class FilterState(
    val query: String = "",
    val sortBy: SortBy = SortBy.DATE,
    val genre: String? = null,
    val hall: String? = null,
    val onlyToday: Boolean = false,
    val priceRange: PriceRange = PriceRange.ANY
) {
    val isActive: Boolean
        get() = genre != null || hall != null || onlyToday || priceRange != PriceRange.ANY
}

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModel43(app: Application) : AndroidViewModel(app) {
    private val repo = (app as CinemaApp).sessionRepository43
    private val userIdFlow = MutableStateFlow<Long?>(null)
    private val _filter = MutableStateFlow(FilterState())
    val filter: StateFlow<FilterState> = _filter

    val isOnline: StateFlow<Boolean> = repo.isOnline
    private val _syncing = MutableStateFlow(false)
    val syncing: StateFlow<Boolean> = _syncing

    fun bindUser(userId: Long) { userIdFlow.value = userId }

    fun sync() {
        viewModelScope.launch {
            _syncing.value = true
            repo.syncFromServer()
            _syncing.value = false
            SnackbarBus.send(if (repo.isOnline.value) "Данные обновлены" else "Нет соединения с сервером")
        }
    }

    val sessions: StateFlow<List<SessionWithFavorite>> = userIdFlow
        .flatMapLatest { uid ->
            if (uid == null) flowOf(emptyList())
            else combine(repo.observeAll(uid), _filter) { list, f ->
                list.filter { it.matches(f) }.sortedByFilter(f)
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun setQuery(q: String) { _filter.value = _filter.value.copy(query = q) }
    fun setSort(s: SortBy) { _filter.value = _filter.value.copy(sortBy = s) }
    fun setGenre(g: String?) { _filter.value = _filter.value.copy(genre = g) }
    fun setHall(h: String?) { _filter.value = _filter.value.copy(hall = h) }
    fun setOnlyToday(b: Boolean) { _filter.value = _filter.value.copy(onlyToday = b) }
    fun setPriceRange(p: PriceRange) { _filter.value = _filter.value.copy(priceRange = p) }
    fun resetFilters() {
        _filter.value = _filter.value.copy(
            genre = null, hall = null, onlyToday = false, priceRange = PriceRange.ANY
        )
    }

    fun toggleFavorite(sessionId: Long) {
        val uid = userIdFlow.value ?: return
        viewModelScope.launch {
            repo.toggleFavorite(uid, sessionId)
            val isFav = repo.isFavorite(uid, sessionId)
            SnackbarBus.send(if (isFav) "Добавлено в избранное" else "Удалено из избранного")
        }
    }

    private fun SessionWithFavorite.matches(f: FilterState): Boolean {
        val s = this.session
        if (f.query.isNotBlank() && !s.movieTitle.contains(f.query, ignoreCase = true)) return false
        if (f.genre != null && s.genre != f.genre) return false
        if (f.hall != null && s.hall != f.hall) return false
        if (f.onlyToday) {
            val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
            if (!s.dateTime.startsWith(today)) return false
        }
        when (f.priceRange) {
            PriceRange.CHEAP -> if (s.price >= 400) return false
            PriceRange.MEDIUM -> if (s.price < 400 || s.price > 500) return false
            PriceRange.EXPENSIVE -> if (s.price <= 500) return false
            PriceRange.ANY -> {}
        }
        return true
    }

    private fun List<SessionWithFavorite>.sortedByFilter(f: FilterState): List<SessionWithFavorite> =
        when (f.sortBy) {
            SortBy.DATE -> sortedBy { it.session.dateTime }
            SortBy.PRICE -> sortedBy { it.session.price }
            SortBy.TITLE -> sortedBy { it.session.movieTitle.lowercase() }
        }
}