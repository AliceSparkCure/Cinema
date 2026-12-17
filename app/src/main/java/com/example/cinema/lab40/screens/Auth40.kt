package com.example.cinema.lab40.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.cinema.CinemaApp
import com.example.cinema.lab40.core.SessionManager.loggedEmail
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Auth40(onAuthSuccess: () -> Unit) {
    val context = LocalContext.current
    val authRepo = (context.applicationContext as CinemaApp).authRepository
    val scope = rememberCoroutineScope()

    var isRegister by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(false) }

    fun submit() {
        error = null
        if (email.isBlank() || password.isBlank() || (isRegister && name.isBlank())) {
            error = "Заполните все поля"; return
        }
        if (!email.contains("@")) {
            error = "Некорректный email"; return
        }
        if (password.length < 4) {
            error = "Пароль должен быть не менее 4 символов"; return
        }

        loading = true
        scope.launch {
            if (isRegister) {
                authRepo.register(email, password, name)
                    .onSuccess {
                        context.loggedEmail = email.trim()
                        onAuthSuccess()
                    }
                    .onFailure { error = it.message }
            } else {
                authRepo.login(email, password)
                    .onSuccess { logged ->
                        context.loggedEmail = logged
                        onAuthSuccess()
                    }
                    .onFailure { error = it.message }
            }
            loading = false
        }
    }

    val primary = MaterialTheme.colorScheme.primary
    val background = MaterialTheme.colorScheme.background
    val surface = MaterialTheme.colorScheme.surface

    Box(
        Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(primary.copy(alpha = 0.18f), background)))
    ) {
        Box(
            Modifier
                .size(240.dp)
                .offset(x = (-60).dp, y = (-60).dp)
                .clip(CircleShape)
                .background(primary.copy(alpha = 0.12f))
        )
        Box(
            Modifier
                .size(180.dp)
                .align(Alignment.BottomEnd)
                .offset(x = 50.dp, y = 60.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.12f))
        )

        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(12.dp))

            Box(
                Modifier.size(76.dp).clip(RoundedCornerShape(22.dp)).background(primary),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Person, null, tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(40.dp))
            }

            Spacer(Modifier.height(16.dp))

            Text(
                if (isRegister) "Создайте аккаунт" else "С возвращением",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(4.dp))
            Text(
                if (isRegister) "Заполните данные, чтобы начать" else "Войдите, чтобы продолжить",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(24.dp))

            Card(
                Modifier.fillMaxWidth().shadow(8.dp, RoundedCornerShape(24.dp)),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = surface.copy(alpha = 0.97f))
            ) {
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    TabRow(
                        selectedTabIndex = if (isRegister) 1 else 0,
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                        contentColor = primary
                    ) {
                        Tab(selected = !isRegister, onClick = { isRegister = false; error = null },
                            text = { Text("Вход", fontWeight = if (!isRegister) FontWeight.SemiBold else FontWeight.Normal) })
                        Tab(selected = isRegister, onClick = { isRegister = true; error = null },
                            text = { Text("Регистрация", fontWeight = if (isRegister) FontWeight.SemiBold else FontWeight.Normal) })
                    }

                    AnimatedContent(
                        targetState = isRegister,
                        transitionSpec = {
                            (slideInHorizontally(tween(250)) { if (targetState) it else -it } + fadeIn(tween(250))) togetherWith
                                    (slideOutHorizontally(tween(250)) { if (targetState) -it else it } + fadeOut(tween(200)))
                        },
                        label = "authContent"
                    ) { register ->
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            if (register) {
                                OutlinedTextField(
                                    value = name, onValueChange = { name = it },
                                    label = { Text("Имя") },
                                    leadingIcon = { Icon(Icons.Default.Person, null) },
                                    singleLine = true, shape = RoundedCornerShape(14.dp),
                                    isError = error != null && name.isBlank(),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            OutlinedTextField(
                                value = email, onValueChange = { email = it },
                                label = { Text("Email") },
                                leadingIcon = { Icon(Icons.Default.Email, null) },
                                singleLine = true, shape = RoundedCornerShape(14.dp),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                                isError = error != null && (!email.contains("@") || email.isBlank()),
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = password, onValueChange = { password = it },
                                label = { Text("Пароль") },
                                leadingIcon = { Icon(Icons.Default.Lock, null) },
                                trailingIcon = {
                                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                        Icon(if (passwordVisible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                                            contentDescription = null)
                                    }
                                },
                                singleLine = true, shape = RoundedCornerShape(14.dp),
                                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                                isError = error != null && password.length < 4,
                                modifier = Modifier.fillMaxWidth()
                            )
                            if (error != null) {
                                Row(
                                    Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
                                        .background(MaterialTheme.colorScheme.error.copy(alpha = 0.08f))
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.Warning, null,
                                        tint = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text(error!!, color = MaterialTheme.colorScheme.error,
                                        style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                            Spacer(Modifier.height(4.dp))
                            Button(
                                onClick = { submit() }, enabled = !loading,
                                modifier = Modifier.fillMaxWidth().height(52.dp),
                                shape = RoundedCornerShape(50),
                                colors = ButtonDefaults.buttonColors(containerColor = primary)
                            ) {
                                if (loading) CircularProgressIndicator(
                                    Modifier.size(20.dp), color = MaterialTheme.colorScheme.onPrimary, strokeWidth = 2.dp)
                                else Text(if (register) "Зарегистрироваться" else "Войти", fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
            Text("Нажимая кнопку, вы соглашаетесь с правилами кинотеатра",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.45f),
                textAlign = TextAlign.Center)
        }
    }
}