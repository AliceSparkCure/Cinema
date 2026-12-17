package com.example.cinema.lab44.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.cinema.lab44.SessionUi44
import com.example.cinema.lab44.core.SessionManager.loggedUserId
import kotlinx.coroutines.flow.collectLatest

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Main44(
    onCardClick: (Long) -> Unit,
    onAddClick: () -> Unit,
    vm: MainViewModel44 = viewModel()
) {
    val context = LocalContext.current
    val userId = remember { context.loggedUserId }
    LaunchedEffect(userId) { userId?.let { vm.bindUser(it) } }

    val sessions by vm.sessions.collectAsState()
    val filter by vm.filter.collectAsState()
    val isOnline by vm.isOnline.collectAsState()
    val syncing by vm.syncing.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(Unit) {
        SnackbarBus.messages.collectLatest { snackbarHostState.showSnackbar(it) }
    }

    var showFilterSheet by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()
    val fabVisible by remember {
        derivedStateOf {
            listState.firstVisibleItemIndex < 3 && listState.firstVisibleItemScrollOffset < 50
        }
    }

    if (showFilterSheet) {
        FilterSheet44(
            filter = filter,
            onDismiss = { showFilterSheet = false },
            onSort = vm::setSort,
            onGenre = vm::setGenre,
            onHall = vm::setHall,
            onToday = vm::setOnlyToday,
            onPrice = vm::setPriceRange,
            onReset = vm::resetFilters
        )
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Сеансы", fontWeight = FontWeight.SemiBold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                ),
                actions = {
                    if (!isOnline) {
                        Icon(Icons.Default.CloudOff, null, tint = MaterialTheme.colorScheme.onPrimary)
                        Spacer(Modifier.width(4.dp))
                    }
                    IconButton(onClick = { vm.sync() }, enabled = !syncing) {
                        if (syncing) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = MaterialTheme.colorScheme.onPrimary,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(Icons.Default.Refresh, "Обновить",
                                tint = MaterialTheme.colorScheme.onPrimary)
                        }
                    }
                    BadgedBox(badge = {
                        if (filter.isActive) Badge(containerColor = MaterialTheme.colorScheme.tertiary)
                    }) {
                        IconButton(onClick = { showFilterSheet = true }) {
                            Icon(Icons.Default.FilterList, "Фильтры",
                                tint = MaterialTheme.colorScheme.onPrimary)
                        }
                    }
                }
            )
        },
        floatingActionButton = {
            AnimatedVisibility(
                visible = fabVisible,
                enter = fadeIn(tween(200)) + slideInVertically(tween(200)) { it / 2 },
                exit = fadeOut(tween(200)) + slideOutVertically(tween(200)) { it / 2 }
            ) {
                FloatingActionButton(
                    onClick = onAddClick,
                    containerColor = MaterialTheme.colorScheme.primary
                ) {
                    Icon(Icons.Default.Add, "Добавить",
                        tint = MaterialTheme.colorScheme.onPrimary)
                }
            }
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            OutlinedTextField(
                value = filter.query,
                onValueChange = vm::setQuery,
                placeholder = { Text("Поиск по названию") },
                leadingIcon = { Icon(Icons.Default.Search, null) },
                trailingIcon = {
                    if (filter.query.isNotEmpty()) {
                        IconButton(onClick = { vm.setQuery("") }) {
                            Icon(Icons.Default.Clear, "Очистить")
                        }
                    }
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)
            )

            if (sessions.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    if (syncing) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.height(8.dp))
                            Text("Загрузка...", style = MaterialTheme.typography.bodyMedium)
                        }
                    } else {
                        Text(
                            if (!isOnline) "Нет данных. Проверьте, что сервер запущен"
                            else "Ничего не найдено",
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                    }
                }
            } else {
                LazyColumn(
                    state = listState,
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(sessions, key = { it.session.id }) { item ->
                        val parallaxProgress by remember(item.session.id) {
                            derivedStateOf {
                                val info = listState.layoutInfo.visibleItemsInfo
                                    .firstOrNull { it.key == item.session.id }
                                    ?: return@derivedStateOf 0f
                                val viewportStart = listState.layoutInfo.viewportStartOffset.toFloat()
                                val viewportEnd = listState.layoutInfo.viewportEndOffset.toFloat()
                                val viewportHeight = viewportEnd - viewportStart
                                if (viewportHeight <= 0f) return@derivedStateOf 0f
                                val centerOfItem = info.offset + info.size / 2f
                                val centerOfViewport = viewportStart + viewportHeight / 2f
                                val normalized = (centerOfItem - centerOfViewport) / (viewportHeight / 2f)
                                normalized.coerceIn(-1f, 1f)
                            }
                        }

                        SessionCard44(
                            session = item.session,
                            isFavorite = item.isFavorite,
                            parallaxProgress = parallaxProgress,
                            onClick = { onCardClick(item.session.id) },
                            onToggleFavorite = { vm.toggleFavorite(item.session.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SessionCard44(
    session: SessionUi44,
    isFavorite: Boolean,
    parallaxProgress: Float,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    val density = LocalDensity.current
    val amplitudePx = with(density) { 16.dp.toPx() }
    val posterOffsetY = parallaxProgress * amplitudePx

    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            PosterImage(
                movieId = session.movieId,
                poster = session.poster,
                initials = session.posterInitials,
                size = 72.dp,
                modifier = Modifier.graphicsLayer {
                    translationY = posterOffsetY
                }
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.Top) {
                    Text(session.movieTitle, style = MaterialTheme.typography.titleMedium,
                        maxLines = 1, overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f))
                    IconButton(onClick = onToggleFavorite, modifier = Modifier.size(32.dp)) {
                        Icon(
                            if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "В избранное",
                            tint = if (isFavorite) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                        )
                    }
                }
                Text("${session.genre} · ${session.durationMin} мин",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
                Spacer(Modifier.height(4.dp))
                AssistChip(onClick = {}, label = { Text(session.dateTime) })
                Spacer(Modifier.height(4.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(session.hall, style = MaterialTheme.typography.bodyMedium)
                    Text("${session.price.toInt()} ₽",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}