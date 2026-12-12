package com.example.cinema.lab41.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.FlowRow

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilterSheet41(
    filter: FilterState,
    onDismiss: () -> Unit,
    onSort: (SortBy) -> Unit,
    onGenre: (String?) -> Unit,
    onHall: (String?) -> Unit,
    onToday: (Boolean) -> Unit,
    onPrice: (PriceRange) -> Unit,
    onReset: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Сортировка", style = MaterialTheme.typography.titleMedium)
            ChipRow(
                options = listOf("Дата" to SortBy.DATE, "Цена" to SortBy.PRICE, "Название" to SortBy.TITLE),
                selected = filter.sortBy,
                onSelect = onSort
            )

            Text("Жанр", style = MaterialTheme.typography.titleMedium)
            ChipRow(
                options = listOf(
                    "Все" to null,
                    "Фантастика" to "Фантастика",
                    "Биография" to "Биография",
                    "Комедия" to "Комедия",
                    "Боевик" to "Боевик",
                    "Триллер" to "Триллер"
                ),
                selected = filter.genre,
                onSelect = onGenre
            )

            Text("Зал", style = MaterialTheme.typography.titleMedium)
            ChipRow(
                options = listOf("Все" to null, "Зал 1" to "Зал 1", "Зал 2" to "Зал 2"),
                selected = filter.hall,
                onSelect = onHall
            )

            Text("Цена", style = MaterialTheme.typography.titleMedium)
            ChipRow(
                options = listOf(
                    "Любая" to PriceRange.ANY,
                    "< 400 ₽" to PriceRange.CHEAP,
                    "400–500 ₽" to PriceRange.MEDIUM,
                    "> 500 ₽" to PriceRange.EXPENSIVE
                ),
                selected = filter.priceRange,
                onSelect = onPrice
            )

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                Text("Только сегодня", style = MaterialTheme.typography.titleMedium)
                Switch(checked = filter.onlyToday, onCheckedChange = onToday)
            }

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(onClick = onReset, modifier = Modifier.weight(1f)) {
                    Text("Сбросить")
                }
                Button(onClick = onDismiss, modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)) {
                    Text("Готово")
                }
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class, androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
private fun <T> ChipRow(
    options: List<Pair<String, T>>,
    selected: T,
    onSelect: (T) -> Unit
) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        options.forEach { (label, value) ->
            FilterChip(
                selected = selected == value,
                onClick = { onSelect(value) },
                label = { Text(label) }
            )
        }
    }
}