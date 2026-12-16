package com.example.cinema.lab44.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.cinema.CinemaApp
import com.example.cinema.lab44.core.SessionManager
import com.example.cinema.lab44.core.SessionManager.loggedUserId
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.example.cinema.lab44.core.SessionManager.isDarkTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen44(
    onChangeLab: () -> Unit,
    onOpenProfile: () -> Unit,
    onChangeTheme: (Boolean) -> Unit,
    onLogout: () -> Unit,
    onClearDb: () -> Unit
) {
    val context = LocalContext.current
    val app = context.applicationContext as CinemaApp
    val scope = rememberCoroutineScope()
    val userId = context.loggedUserId
    val authRepo = app.authRepository44

    var displayName by remember { mutableStateOf("Гость") }
    var email by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(userId) {
        if (userId != null) {
            val user = withContext(Dispatchers.IO) { authRepo.getById(userId) }
            displayName = user?.name ?: "Гость"
            email = user?.email
        }
    }

    var darkTheme by remember { mutableStateOf(context.isDarkTheme) }
    var showClearDbDialog by remember { mutableStateOf(false) }

    if (showClearDbDialog) {
        AlertDialog(
            onDismissRequest = { showClearDbDialog = false },
            title = { Text("Очистить базу данных?") },
            text = { Text("Все сеансы, избранное и аккаунты будут удалены. Тема сохранится. Придётся регистрироваться заново.") },
            confirmButton = {
                TextButton(onClick = {
                    showClearDbDialog = false
                    scope.launch {
                        withContext(Dispatchers.IO) {
                            app.sessionRepository44.clearDatabase()
                            app.authRepository44.deleteAll()
                        }
                        onClearDb()
                    }
                }) { Text("Очистить", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { showClearDbDialog = false }) { Text("Отмена") }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Настройки", fontWeight = FontWeight.SemiBold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)) {

            // Профиль
            Card(
                modifier = Modifier.clickable(onClick = onOpenProfile),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text("Профиль", style = MaterialTheme.typography.titleMedium)
                    Text(displayName, style = MaterialTheme.typography.bodyMedium)
                    if (email != null) Text(email!!, style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                    Text("Нажмите, чтобы изменить имя",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                }
            }

            // Внешний вид
            Text("Внешний вид", style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
            Row(Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("Тёмная тема", style = MaterialTheme.typography.titleMedium)
                    Text(if (darkTheme) "Включена" else "Выключена",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                }
                Switch(
                    checked = darkTheme,
                    onCheckedChange = {
                        darkTheme = it
                        onChangeTheme(it)
                    }
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))

            // Аккаунт
            Text("Аккаунт", style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
            OutlinedButton(
                onClick = onLogout,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
            ) {
                Text("Выйти из аккаунта")
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))

            // Данные
            Text("Данные", style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
            Button(
                onClick = { showClearDbDialog = true },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
            ) {
                Text("Очистить базу данных", color = MaterialTheme.colorScheme.onPrimary)
            }

            Spacer(Modifier.weight(1f))

            OutlinedButton(
                onClick = onChangeLab,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Сменить лабораторную")
            }

            Text("Версия: lab44 — темы, выход, очистка",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
        }
    }
}