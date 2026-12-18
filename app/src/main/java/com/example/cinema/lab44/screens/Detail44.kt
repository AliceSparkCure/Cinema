package com.example.cinema.lab44.screens

import android.app.Application
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.cinema.CinemaApp
import com.example.cinema.lab44.SessionUi44
import com.example.cinema.lab44.core.SessionManager.loggedUserId
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.graphics.graphicsLayer

class DetailViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = (app as CinemaApp).sessionRepository44
    private val _session = MutableStateFlow<SessionUi44?>(null)
    val session: StateFlow<SessionUi44?> = _session

    fun load(id: Long) { viewModelScope.launch { _session.value = repo.getSession(id) } }

    fun delete(id: Long, onDone: (Result<Unit>) -> Unit) {
        viewModelScope.launch {
            val result = repo.deleteSession(id)
            SnackbarBus.send(
                if (result.isSuccess) "Сеанс удалён"
                else "Нет соединения с сервером"
            )
            onDone(result)
        }
    }

    fun toggleFavorite(userId: Long, sessionId: Long, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            try {
                repo.toggleFavorite(userId, sessionId)
                val isFav = repo.isFavorite(userId, sessionId)
                SnackbarBus.send(if (isFav) "Добавлено в избранное" else "Удалено из избранного")
                onResult(isFav)
            } catch (e: Exception) {
                SnackbarBus.send("Ошибка при работе с избранным")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Detail44(
    sessionId: Long,
    onBack: () -> Unit,
    onEdit: (Long) -> Unit,
    vm: DetailViewModel = viewModel()
) {
    LaunchedEffect(sessionId) { vm.load(sessionId) }
    val session by vm.session.collectAsState()
    var showDeleteDialog by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val userId = remember { context.loggedUserId }
    val repo = remember { (context.applicationContext as CinemaApp).sessionRepository44 }

    var isFavorite by remember { mutableStateOf(false) }
    LaunchedEffect(sessionId, userId) {
        if (userId != null) {
            isFavorite = try { repo.isFavorite(userId, sessionId) } catch (_: Exception) { false }
        }
    }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(Unit) {
        SnackbarBus.messages.collectLatest { snackbarHostState.showSnackbar(it) }
    }

    val s = session ?: return

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Удалить сеанс?") },
            text = { Text("«${s.movieTitle}» будет удалён безвозвратно.") },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteDialog = false
                    vm.delete(s.id) { result ->
                        if (result.isSuccess) {
                            kotlinx.coroutines.MainScope().launch {
                                delay(900)
                                onBack()
                            }
                        }
                    }
                }) { Text("Удалить", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) { Text("Отмена") }
            }
        )
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Сеанс") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    )
    { padding ->
        val scrollState = rememberScrollState()
        Column(
            Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(Modifier.fillMaxWidth().height(180.dp), contentAlignment = Alignment.Center) {
                PosterImage(s.movieId, s.poster, s.posterInitials, 180.dp,
                    modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp)
            }
            Text(s.movieTitle, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AssistChip(onClick = {}, label = { Text(s.genre) })
                AssistChip(onClick = {}, label = { Text("${s.durationMin} мин") })
            }
            InfoRow44("Дата и время", s.dateTime)
            InfoRow44("Зал", s.hall)
            InfoRow44("Цена", "${s.price.toInt()} ₽")
            Text("Описание", style = MaterialTheme.typography.titleMedium)
            Text(s.description, style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f))
            Spacer(Modifier.height(8.dp))

            OutlinedButton(
                onClick = {
                    if (userId != null) {
                        vm.toggleFavorite(userId, s.id) { newState -> isFavorite = newState }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                    contentDescription = null
                )
                Spacer(Modifier.width(8.dp))
                Text(if (isFavorite) "Убрать из избранного" else "В избранное")
            }

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(
                    onClick = { showDeleteDialog = true },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) {
                    Icon(Icons.Default.Delete, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Удалить")
                }
                Button(
                    onClick = { onEdit(s.id) },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Icon(Icons.Default.Edit, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Изменить")
                }
            }
        }
    }
}

@Composable
private fun InfoRow44(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
        Text(value, fontWeight = FontWeight.Medium)
    }
    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
}