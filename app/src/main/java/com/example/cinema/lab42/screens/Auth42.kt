package com.example.cinema.lab42.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.cinema.CinemaApp
import com.example.cinema.lab42.core.SessionManager.loggedEmail
import kotlinx.coroutines.launch
import com.example.cinema.lab42.core.SessionManager.loggedUserId

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Auth42(onAuthSuccess: () -> Unit) {
    val context = LocalContext.current
    val authRepo = (context.applicationContext as CinemaApp).authRepository42
    val scope = rememberCoroutineScope()

    var isRegister by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(false) }

    fun submit() {
        error = null
        if (email.isBlank() || password.isBlank() || (isRegister && name.isBlank())) {
            error = "Заполните все поля"
            return
        }
        if (!email.contains("@")) {
            error = "Некорректный email"
            return
        }
        if (password.length < 4) {
            error = "Пароль должен быть не менее 4 символов"
            return
        }

        loading = true
        scope.launch {
            if (isRegister) {
                authRepo.register(email, password, name)
                    .onSuccess { userId ->
                        context.loggedEmail = email.trim()
                        context.loggedUserId = userId
                        onAuthSuccess()
                    }
                    .onFailure { error = it.message }
            } else {
                authRepo.login(email, password)
                    .onSuccess { userId ->
                        context.loggedEmail = email.trim()
                        context.loggedUserId = userId
                        onAuthSuccess()
                    }
                    .onFailure { error = it.message }
            }
            loading = false
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isRegister) "Регистрация" else "Вход") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(16.dp))

            Text(
                if (isRegister) "Создайте аккаунт" else "Войдите в аккаунт",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )

            if (isRegister) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Имя") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Пароль") },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                modifier = Modifier.fillMaxWidth()
            )

            if (error != null) {
                Text(
                    error!!,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Button(
                onClick = { submit() },
                enabled = !loading,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                if (loading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(
                        if (isRegister) "Зарегистрироваться" else "Войти",
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            TextButton(
                onClick = {
                    isRegister = !isRegister
                    error = null
                }
            ) {
                Text(
                    if (isRegister) "Уже есть аккаунт? Войти"
                    else "Нет аккаунта? Зарегистрироваться",
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}