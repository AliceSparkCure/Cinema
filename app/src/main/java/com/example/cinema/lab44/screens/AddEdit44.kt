package com.example.cinema.lab44.screens

import android.app.Application
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.cinema.CinemaApp
import com.example.cinema.lab44.SessionUi44
import com.example.cinema.lab44.data.db.MovieEntity
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class AddEditViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = (app as CinemaApp).sessionRepository44
    private val _movies = MutableStateFlow<List<MovieEntity>>(emptyList())
    val movies: StateFlow<List<MovieEntity>> = _movies
    private val _session = MutableStateFlow<SessionUi44?>(null)
    val session: StateFlow<SessionUi44?> = _session

    init {
        viewModelScope.launch { _movies.value = repo.getMoviesOnce() }
    }

    fun load(id: Long) { viewModelScope.launch { _session.value = repo.getSession(id) } }

    fun save(id: Long?, movieId: Long, dateTime: String, hall: String, price: Double, onDone: () -> Unit) {
        viewModelScope.launch {
            if (id == null) repo.addSession(movieId, dateTime, hall, price)
            else repo.updateSession(id, movieId, dateTime, hall, price)
            onDone()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEdit44(
    sessionId: Long?,
    onDone: () -> Unit,
    vm: AddEditViewModel = viewModel()
) {
    val isEdit = sessionId != null
    val title = if (isEdit) "Изменить сеанс" else "Новый сеанс"

    val movies by vm.movies.collectAsState()
    val loaded by vm.session.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    LaunchedEffect(sessionId) { sessionId?.let { vm.load(it) } }

    var selectedMovieId by remember { mutableStateOf<Long?>(null) }
    var dateTime by remember { mutableStateOf("") }
    var hall by remember { mutableStateOf("Зал 1") }
    var price by remember { mutableStateOf("") }
    var movieMenuOpen by remember { mutableStateOf(false) }
    var hallMenuOpen by remember { mutableStateOf(false) }

    LaunchedEffect(loaded, movies) {
        if (isEdit && loaded != null) {
            selectedMovieId = loaded!!.movieId
            dateTime = loaded!!.dateTime
            hall = loaded!!.hall
            price = loaded!!.price.toInt().toString()
        } else if (!isEdit && selectedMovieId == null && movies.isNotEmpty()) {
            selectedMovieId = movies.first().id
        }
    }

    val currentMovieTitle = movies.firstOrNull { it.id == selectedMovieId }?.title ?: "—"

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text(title) },
                navigationIcon = {
                    IconButton(onClick = onDone) {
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
            ExposedDropdownMenuBox(expanded = movieMenuOpen,
                onExpandedChange = { movieMenuOpen = !movieMenuOpen }) {
                OutlinedTextField(
                    value = currentMovieTitle, onValueChange = {}, readOnly = true,
                    label = { Text("Фильм") },
                    trailingIcon = { Icon(Icons.Default.ArrowDropDown, null) },
                    modifier = Modifier.fillMaxWidth().menuAnchor()
                )
                ExposedDropdownMenu(movieMenuOpen, { movieMenuOpen = false }) {
                    movies.forEach { m ->
                        DropdownMenuItem(text = { Text(m.title) },
                            onClick = { selectedMovieId = m.id; movieMenuOpen = false })
                    }
                }
            }
            OutlinedTextField(
                value = dateTime, onValueChange = { dateTime = it },
                label = { Text("Дата и время (ГГГГ-ММ-ДД ЧЧ:ММ)") },
                placeholder = { Text("2026-12-09 18:30") },
                modifier = Modifier.fillMaxWidth()
            )
            ExposedDropdownMenuBox(expanded = hallMenuOpen,
                onExpandedChange = { hallMenuOpen = !hallMenuOpen }) {
                OutlinedTextField(
                    value = hall, onValueChange = {}, readOnly = true,
                    label = { Text("Зал") },
                    trailingIcon = { Icon(Icons.Default.ArrowDropDown, null) },
                    modifier = Modifier.fillMaxWidth().menuAnchor()
                )
                ExposedDropdownMenu(hallMenuOpen, { hallMenuOpen = false }) {
                    listOf("Зал 1", "Зал 2").forEach { h ->
                        DropdownMenuItem(text = { Text(h) },
                            onClick = { hall = h; hallMenuOpen = false })
                    }
                }
            }
            OutlinedTextField(
                value = price, onValueChange = { price = it.filter { ch -> ch.isDigit() } },
                label = { Text("Цена, ₽") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(onClick = onDone, modifier = Modifier.weight(1f)) {
                    Text("Отмена")
                }
                Button(
                    onClick = {
                        val mId = selectedMovieId ?: return@Button
                        val message = if (isEdit) "Сеанс обновлён" else "Сеанс создан"
                        vm.save(
                            id = sessionId,
                            movieId = mId,
                            dateTime = dateTime.trim(),
                            hall = hall,
                            price = price.toDoubleOrNull() ?: 0.0,
                            onDone = {
                                scope.launch {
                                    launch { snackbarHostState.showSnackbar(message) }
                                    delay(1200)
                                    onDone()
                                }
                            }
                        )
                    },
                    modifier = Modifier.weight(1f),
                    enabled = dateTime.isNotBlank() && price.isNotBlank() && selectedMovieId != null,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Text(if (isEdit) "Сохранить" else "Создать", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}