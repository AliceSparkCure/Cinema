package com.example.cinema.lab40.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.cinema.CinemaApp
import com.example.cinema.lab40.core.SessionManager.loggedEmail
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen40(onChangeLab: () -> Unit) {
    val context = LocalContext.current
    val email = context.loggedEmail
    val authRepo = (context.applicationContext as CinemaApp).authRepository

    var displayName by remember { mutableStateOf("Гость") }
    LaunchedEffect(email) {
        if (email != null) {
            displayName = withContext(Dispatchers.IO) { authRepo.nameByEmail(email) ?: "Гость" }
        }
    }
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
            Card(colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
                Column(Modifier.padding(16.dp)) {
                    Text("Профиль", style = MaterialTheme.typography.titleMedium)
                    Text(displayName, style = MaterialTheme.typography.bodyMedium)
                    if (email != null) Text(email, style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                }
            }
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
            Text("Версия: lab40 — Room + CRUD",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
        }
    }
}