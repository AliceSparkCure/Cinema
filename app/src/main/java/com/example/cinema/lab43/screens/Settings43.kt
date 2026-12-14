package com.example.cinema.lab43.screens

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
import com.example.cinema.lab43.core.SessionManager.loggedUserId
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen43(onChangeLab: () -> Unit, onOpenProfile: () -> Unit) {
    val context = LocalContext.current
    val app = context.applicationContext as CinemaApp
    val userId = context.loggedUserId
    val authRepo = app.authRepository43

    var displayName by remember { mutableStateOf("Гость") }
    var email by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(userId) {
        if (userId != null) {
            val user = withContext(Dispatchers.IO) { authRepo.getById(userId) }
            displayName = user?.name ?: "Гость"
            email = user?.email
        }
    }

    // Состояние переключателя синхронизировано с реальным состоянием сервера
    var serverOn by remember { mutableStateOf(app.mockServer != null) }
    var darkSwitch by remember { mutableStateOf(false) }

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

            // ─── Мок-сервер (ДОЛЖЕН БЫТЬ ЗДЕСЬ) ───
            Row(Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Мок-сервер", style = MaterialTheme.typography.titleMedium)
                    Text(
                        if (serverOn) "Включён (порт 8080)" else "Выключен — режим офлайн",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }
                Switch(
                    checked = serverOn,
                    onCheckedChange = { on ->
                        if (on) app.startMockServer() else app.stopMockServer()
                        serverOn = on
                    }
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))

            Row(Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("Тёмная тема", style = MaterialTheme.typography.titleMedium)
                    Text("Появится в лабораторной 44",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                }
                Switch(checked = darkSwitch, onCheckedChange = { darkSwitch = it }, enabled = false)
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))

            Button(onClick = onChangeLab, modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)) {
                Text("Сменить лабораторную")
            }

            Text("Версия: lab43 — Retrofit + офлайн",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
        }
    }
}