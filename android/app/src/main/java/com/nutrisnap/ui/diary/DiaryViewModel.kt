package com.nutrisnap.ui.diary

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nutrisnap.data.ServiceLocator
import com.nutrisnap.data.api.DailySummaryDto
import com.nutrisnap.data.api.MealDto
import com.nutrisnap.ui.common.friendlyMessage
import kotlinx.coroutines.launch
import java.time.LocalDate

data class DiaryUiState(
    val date: LocalDate = LocalDate.now(),
    val loading: Boolean = true,
    val meals: List<MealDto> = emptyList(),
    val summary: DailySummaryDto? = null,
    val error: String? = null,
)

class DiaryViewModel : ViewModel() {
    var state by mutableStateOf(DiaryUiState())
        private set

    init { load() }

    fun load(date: LocalDate = state.date) {
        state = state.copy(date = date, loading = true, error = null)
        viewModelScope.launch {
            runCatching {
                val repo = ServiceLocator.repository
                val iso = date.toString()
                val meals = repo.listMeals(iso)
                val summary = repo.dailySummary(iso)
                meals to summary
            }.onSuccess { (meals, summary) ->
                state = state.copy(loading = false, meals = meals, summary = summary)
            }.onFailure {
                state = state.copy(loading = false, error = it.friendlyMessage())
            }
        }
    }

    fun setDate(date: LocalDate) = load(date)

    fun deleteMeal(id: Int) {
        viewModelScope.launch {
            runCatching { ServiceLocator.repository.deleteMeal(id) }
                .onSuccess { load() }
                .onFailure { state = state.copy(error = it.friendlyMessage()) }
        }
    }

    fun logout() {
        viewModelScope.launch { ServiceLocator.repository.logout() }
    }
}
