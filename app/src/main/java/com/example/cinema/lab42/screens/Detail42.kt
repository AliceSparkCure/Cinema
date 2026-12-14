package com.example.cinema.lab42.screens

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
import com.example.cinema.lab42.SessionUi42
import com.example.cinema.lab42.core.SessionManager.loggedUserId
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class DetailViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = (app as CinemaApp).sessionRepository42
    private val _session = MutableStateFlow<SessionUi42?>(null)
    val session: StateFlow<SessionUi42?> = _session

    fun load(id: Long) { viewModelScope.launch { _session.value = repo.getSession(id) } }
    fun delete(id: Long, onDone: () -> Unit) {
        viewModelScope.launch { repo.deleteSession(id); onDone() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Detail42(
    sessionId: Long,
    onBack: () -> Unit,
    onEdit: (Long) -> Unit,
    vm: DetailViewModel = viewModel()
) {
    LaunchedEffect(sessionId) { vm.load(sessionId) }
    val session by vm.session.collectAsState()
    var showDeleteDialog by remember { mutableStateOf(false) }

    val s = session ?: return

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Удалить сеанс?") },
            text = { Text("«${s.movieTitle}» будет удалён безвозвратно.") },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteDialog = false
                    vm.delete(s.id) { onBack() }
                }) { Text("Удалить", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) { Text("Отмена") }
            }
        )
    }

    Scaffold(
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
    ) { padding ->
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
            InfoRow42("Дата и время", s.dateTime)
            InfoRow42("Зал", s.hall)
            InfoRow42("Цена", "${s.price.toInt()} ₽")
            Text("Описание", style = MaterialTheme.typography.titleMedium)
            Text(s.description, style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f))
            Spacer(Modifier.height(8.dp))

            val context = LocalContext.current
            val userId = remember { context.loggedUserId }
            val repo = (context.applicationContext as CinemaApp).sessionRepository42
            val scope = rememberCoroutineScope()
            var isFavorite by remember { mutableStateOf(false) }
            LaunchedEffect(s.id, userId) {
                if (userId != null) isFavorite = repo.isFavorite(userId, s.id)
            }

            OutlinedButton(
                onClick = {
                    if (userId != null) {
                        scope.launch {
                            repo.toggleFavorite(userId, s.id)
                            isFavorite = repo.isFavorite(userId, s.id)
                        }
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
private fun InfoRow42(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
        Text(value, fontWeight = FontWeight.Medium)
    }
    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
}