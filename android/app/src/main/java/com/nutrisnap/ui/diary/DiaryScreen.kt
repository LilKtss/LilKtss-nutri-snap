package com.nutrisnap.ui.diary

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nutrisnap.data.api.DailySummaryDto
import com.nutrisnap.data.api.MealDto
import com.nutrisnap.ui.common.ErrorText
import com.nutrisnap.ui.common.Loading
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DiaryScreen(
    onAddMeal: () -> Unit,
    onOpenProfile: () -> Unit,
    onLoggedOut: () -> Unit,
    viewModel: DiaryViewModel = viewModel(),
) {
    val state = viewModel.state
    var loggingOut by remember { mutableStateOf(false) }

    LaunchedEffect(loggingOut) {
        if (loggingOut) {
            viewModel.logout()
            onLoggedOut()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Diário") },
                actions = {
                    IconButton(onClick = onOpenProfile) {
                        Icon(Icons.Default.Person, contentDescription = "Perfil")
                    }
                    IconButton(onClick = { loggingOut = true }) {
                        Icon(Icons.Default.ExitToApp, contentDescription = "Sair")
                    }
                },
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddMeal) {
                Icon(Icons.Default.Add, contentDescription = "Nova refeição")
            }
        },
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize()) {
            DateSelector(state.date, onPrev = { viewModel.setDate(state.date.minusDays(1)) },
                onNext = { viewModel.setDate(state.date.plusDays(1)) })

            when {
                state.loading -> Loading()
                state.error != null -> Box(Modifier.fillMaxSize().padding(24.dp), Alignment.Center) {
                    ErrorText(state.error)
                }
                else -> DiaryBody(
                    summary = state.summary,
                    meals = state.meals,
                    onDelete = viewModel::deleteMeal,
                )
            }
        }
    }
}

@Composable
private fun DateSelector(
    date: LocalDate,
    onPrev: () -> Unit,
    onNext: () -> Unit,
) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        IconButton(onClick = onPrev) { Text("‹", style = MaterialTheme.typography.titleLarge) }
        Text(date.toString(), style = MaterialTheme.typography.titleMedium)
        IconButton(onClick = onNext) { Text("›", style = MaterialTheme.typography.titleLarge) }
    }
}

@Composable
private fun DiaryBody(
    summary: DailySummaryDto?,
    meals: List<MealDto>,
    onDelete: (Int) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (summary != null) {
            item { SummaryCard(summary) }
        }
        if (meals.isEmpty()) {
            item {
                Text(
                    "Nenhuma refeição neste dia. Toque no + para adicionar.",
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        } else {
            items(meals, key = { it.id }) { meal ->
                MealCard(meal = meal, onDelete = { onDelete(meal.id) })
            }
        }
    }
}

@Composable
private fun SummaryCard(summary: DailySummaryDto) {
    Card {
        Column(Modifier.padding(16.dp)) {
            Text("Total do dia", style = MaterialTheme.typography.labelMedium)
            Spacer(Modifier.height(4.dp))
            Text(
                "${summary.calories.toInt()} kcal",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
            )
            summary.goal_calories?.let {
                val pct = if (it > 0) (summary.calories / it).toFloat().coerceIn(0f, 1f) else 0f
                Spacer(Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { pct },
                    modifier = Modifier.fillMaxWidth(),
                )
                Text(
                    "Meta ${it} kcal",
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            Spacer(Modifier.height(12.dp))
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                MacroStat("P", summary.protein_g, summary.goal_protein_g)
                MacroStat("C", summary.carbs_g, summary.goal_carbs_g)
                MacroStat("G", summary.fat_g, summary.goal_fat_g)
            }
        }
    }
}

@Composable
private fun MacroStat(label: String, value: Double, goal: Double?) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, style = MaterialTheme.typography.labelMedium)
        Text("${value.toInt()} g", fontWeight = FontWeight.SemiBold)
        goal?.let {
            Text("/ ${it.toInt()} g", style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun MealCard(meal: MealDto, onDelete: () -> Unit) {
    Card {
        Column(Modifier.padding(16.dp)) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Column(Modifier.fillMaxWidth(0.85f)) {
                    Text(meal.name, fontWeight = FontWeight.SemiBold)
                    Text(
                        "${meal.meal_type} · ${meal.consumed_on}",
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = "Remover")
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(
                "${meal.calories.toInt()} kcal · P ${meal.protein_g.toInt()}g · " +
                    "C ${meal.carbs_g.toInt()}g · G ${meal.fat_g.toInt()}g",
                style = MaterialTheme.typography.bodyMedium,
            )
            if (meal.items.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                meal.items.forEach { item ->
                    Text(
                        "• ${item.food_name} — ${item.grams.toInt()} g · " +
                            "${item.calories.toInt()} kcal",
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
            meal.notes?.takeIf { it.isNotBlank() }?.let {
                Spacer(Modifier.height(4.dp))
                Text(it, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}
