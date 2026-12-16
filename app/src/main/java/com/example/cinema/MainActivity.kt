package com.example.cinema

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.cinema.ui.theme.CinemaTheme
import com.example.cinema.lab37.MainActivity37
import com.example.cinema.lab38.MainActivity38
import com.example.cinema.lab39.MainActivity39
import com.example.cinema.lab40.MainActivity40
import com.example.cinema.lab41.MainActivity41
import com.example.cinema.lab42.MainActivity42
import com.example.cinema.lab43.MainActivity43
import com.example.cinema.lab44.MainActivity44

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CinemaTheme {
                Surface(color = MaterialTheme.colorScheme.background) {
                    LabSelector()
                }
            }
        }
    }
}

private val labs = listOf(
    37 to "Вёрстка экранов",
    38 to "Авторизация и регистрация",
    39 to "Сплэш, список, нижнее меню",
    40 to "Карточки, CRUD, Room",
    41 to "Избранное, поиск, фильтры, профиль",
    42 to "Retrofit + оффлайн",
    43 to "Анимации и единый стиль",
    44 to "Темы, выход, очистка",
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LabSelector() {
    val context = LocalContext.current
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("cinema — лабораторные", fontWeight = FontWeight.SemiBold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { padding ->
        LazyColumn(
            Modifier.fillMaxSize().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(labs) { (lab, desc) ->
                val activity = when (lab) {
                    37 -> MainActivity37::class.java
                    38 -> MainActivity38::class.java
                    39 -> MainActivity39::class.java
                    40 -> MainActivity40::class.java
                    41 -> MainActivity41::class.java
                    42 -> MainActivity42::class.java
                    43 -> MainActivity43::class.java
                    44 -> MainActivity44::class.java
                    else -> null
                }
                Card(
                    onClick = {
                        activity?.let { context.startActivity(Intent(context, it)) }
                    },
                    enabled = activity != null,
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (activity != null)
                            MaterialTheme.colorScheme.secondaryContainer
                        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    )
                ) {
                    Row(
                        Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Лаб $lab",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.width(72.dp)
                        )
                        Column(Modifier.weight(1f)) {
                            Text(desc, style = MaterialTheme.typography.bodyLarge)
                            if (activity == null) Text(
                                "скоро",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                            )
                        }
                    }
                }
            }
        }
    }
}