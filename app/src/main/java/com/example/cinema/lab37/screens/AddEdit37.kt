package com.example.cinema.lab37.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.*
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.cinema.lab37.SessionUi37
import com.example.cinema.lab37.StaticData37

enum class AddEditMode37 { ADD, EDIT }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEdit37(
    mode: AddEditMode37,
    initial: SessionUi37?,
    onBack: () -> Unit
) {
    val title = if (mode == AddEditMode37.ADD) "Новый сеанс" else "Изменить сеанс"

    var selectedMovieId by remember {
        mutableStateOf(initial?.movieId ?: StaticData37.movies.first().first)
    }
    var dateTime by remember { mutableStateOf(initial?.dateTime ?: "") }
    var hall by remember { mutableStateOf(initial?.hall ?: StaticData37.halls.first()) }
    var price by remember { mutableStateOf(initial?.price?.toInt()?.toString() ?: "") }

    var movieMenuOpen by remember { mutableStateOf(false) }
    var hallMenuOpen by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(title) },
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
            Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            ExposedDropdownMenuBox(
                expanded = movieMenuOpen,
                onExpandedChange = { movieMenuOpen = !movieMenuOpen }
            ) {
                val movieTitle = StaticData37.movies.firstOrNull { it.first == selectedMovieId }?.second ?: "—"
                OutlinedTextField(
                    value = movieTitle,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Фильм") },
                    trailingIcon = { Icon(Icons.Default.ArrowDropDown, null) },
                    modifier = Modifier.fillMaxWidth().menuAnchor()
                )
                ExposedDropdownMenu(movieMenuOpen, { movieMenuOpen = false }) {
                    StaticData37.movies.forEach { (id, name) ->
                        DropdownMenuItem(
                            text = { Text(name) },
                            onClick = { selectedMovieId = id; movieMenuOpen = false }
                        )
                    }
                }
            }
            OutlinedTextField(
                value = dateTime,
                onValueChange = { dateTime = it },
                label = { Text("Дата и время (ГГГГ-ММ-ДД ЧЧ:ММ)") },
                placeholder = { Text("2026-12-09 18:30") },
                modifier = Modifier.fillMaxWidth()
            )
            ExposedDropdownMenuBox(
                expanded = hallMenuOpen,
                onExpandedChange = { hallMenuOpen = !hallMenuOpen }
            ) {
                OutlinedTextField(
                    value = hall,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Зал") },
                    trailingIcon = { Icon(Icons.Default.ArrowDropDown, null) },
                    modifier = Modifier.fillMaxWidth().menuAnchor()
                )
                ExposedDropdownMenu(hallMenuOpen, { hallMenuOpen = false }) {
                    StaticData37.halls.forEach { h ->
                        DropdownMenuItem(
                            text = { Text(h) },
                            onClick = { hall = h; hallMenuOpen = false }
                        )
                    }
                }
            }
            OutlinedTextField(
                value = price,
                onValueChange = { price = it.filter { ch -> ch.isDigit() } },
                label = { Text("Цена, ₽") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(onClick = onBack, modifier = Modifier.weight(1f)) {
                    Text("Отмена")
                }
                Button(
                    onClick = onBack,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Text(
                        if (mode == AddEditMode37.ADD) "Создать" else "Сохранить",
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}