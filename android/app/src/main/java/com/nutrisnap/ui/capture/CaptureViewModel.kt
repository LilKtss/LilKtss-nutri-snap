package com.nutrisnap.ui.capture

import android.content.Context
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nutrisnap.data.ServiceLocator
import com.nutrisnap.data.api.MealCreate
import com.nutrisnap.data.api.MealItemDto
import com.nutrisnap.ui.common.friendlyMessage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.time.LocalDate

data class CaptureUiState(
    val photoUri: Uri? = null,
    val analyzing: Boolean = false,
    val saving: Boolean = false,
    val note: String? = null,
    val items: List<MealItemDto> = emptyList(),
    val mealName: String = "Refeição",
    val mealType: String = "lunch",
    val consumedOn: LocalDate = LocalDate.now(),
    val notes: String = "",
    val error: String? = null,
    val saved: Boolean = false,
)

class CaptureViewModel : ViewModel() {
    var state by mutableStateOf(CaptureUiState())
        private set

    fun setPhotoUri(uri: Uri?) {
        state = state.copy(photoUri = uri, items = emptyList(), note = null, error = null)
    }

    fun setName(v: String) { state = state.copy(mealName = v) }
    fun setType(v: String) { state = state.copy(mealType = v) }
    fun setConsumedOn(v: LocalDate) { state = state.copy(consumedOn = v) }
    fun setNotes(v: String) { state = state.copy(notes = v) }

    fun updateItem(index: Int, item: MealItemDto) {
        state = state.copy(
            items = state.items.toMutableList().apply {
                if (index in indices) this[index] = item
            },
        )
    }

    fun removeItem(index: Int) {
        state = state.copy(
            items = state.items.toMutableList().apply {
                if (index in indices) removeAt(index)
            },
        )
    }

    fun addManualItem() {
        val newItem = MealItemDto(food_name = "", grams = 100.0)
        state = state.copy(items = state.items + newItem)
    }

    fun analyze(context: Context) {
        val uri = state.photoUri ?: return
        if (state.analyzing) return
        state = state.copy(analyzing = true, error = null)
        viewModelScope.launch {
            runCatching {
                val file = withContext(Dispatchers.IO) { copyUriToCache(context, uri) }
                ServiceLocator.repository.analyzeImage(file)
            }.onSuccess { result ->
                val items = result.items.map {
                    MealItemDto(
                        food_name = it.food_name,
                        grams = it.grams,
                        calories = it.calories,
                        protein_g = it.protein_g,
                        carbs_g = it.carbs_g,
                        fat_g = it.fat_g,
                    )
                }
                state = state.copy(analyzing = false, items = items, note = result.note)
            }.onFailure {
                state = state.copy(analyzing = false, error = it.friendlyMessage())
            }
        }
    }

    fun save() {
        if (state.saving || state.items.isEmpty()) return
        state = state.copy(saving = true, error = null)
        viewModelScope.launch {
            runCatching {
                ServiceLocator.repository.createMeal(
                    MealCreate(
                        name = state.mealName.ifBlank { "Refeição" },
                        meal_type = state.mealType,
                        consumed_on = state.consumedOn.toString(),
                        notes = state.notes.ifBlank { null },
                        items = state.items,
                    )
                )
            }.onSuccess {
                state = state.copy(saving = false, saved = true)
            }.onFailure {
                state = state.copy(saving = false, error = it.friendlyMessage())
            }
        }
    }

    private fun copyUriToCache(context: Context, uri: Uri): File {
        val dir = File(context.cacheDir, "images").apply { mkdirs() }
        val file = File(dir, "upload-${System.currentTimeMillis()}.jpg")
        context.contentResolver.openInputStream(uri).use { input ->
            requireNotNull(input) { "Could not open image" }
            FileOutputStream(file).use { output -> input.copyTo(output) }
        }
        return file
    }
}
