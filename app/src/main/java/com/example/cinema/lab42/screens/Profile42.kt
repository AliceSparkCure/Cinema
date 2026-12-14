package com.example.cinema.lab42.screens

import android.app.Application
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.cinema.CinemaApp
import com.example.cinema.lab42.core.SessionManager.loggedUserId
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ProfileViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = (app as CinemaApp).authRepository42
    private val _email = MutableStateFlow<String?>(null)
    private val _name = MutableStateFlow("")
    val email: StateFlow<String?> = _email
    val name: StateFlow<String> = _name
    private var userId: Long = -1

    fun load(id: Long) {
        userId = id
        viewModelScope.launch {
            repo.getById(id)?.let {
                _email.value = it.email
                _name.value = it.name
            }
        }
    }

    fun save(newName: String, onDone: () -> Unit) {
        viewModelScope.launch {
            if (userId > 0) repo.updateName(userId, newName)
            onDone()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Profile42(
    onBack: () -> Unit,
    vm: ProfileViewModel = viewModel()
) {
    val context = LocalContext.current
    val uid = remember { context.loggedUserId }
    LaunchedEffect(uid) { uid?.let { vm.load(it) } }

    val email by vm.email.collectAsState()
    val initialName by vm.name.collectAsState()

    var name by remember { mutableStateOf("") }
    LaunchedEffect(initialName) { if (name.isBlank()) name = initialName }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Профиль", fontWeight = FontWeight.SemiBold) },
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
            Modifier.fillMaxSize().padding(padding).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(value = name, onValueChange = { name = it },
                label = { Text("Имя") }, singleLine = true,
                modifier = Modifier.fillMaxWidth())

            OutlinedTextField(value = email ?: "", onValueChange = {},
                readOnly = true, enabled = false,
                label = { Text("Email (не изменяется)") },
                modifier = Modifier.fillMaxWidth())

            Button(
                onClick = {
                    vm.save(name) {
                        scope.launch {
                            snackbarHostState.showSnackbar("Имя обновлено")
                            kotlinx.coroutines.delay(900)
                            onBack()
                        }
                    }
                },
                enabled = name.isNotBlank() && name != initialName,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) { Text("Сохранить", fontWeight = FontWeight.SemiBold) }
        }
    }
}