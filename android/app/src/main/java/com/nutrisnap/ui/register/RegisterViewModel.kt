package com.nutrisnap.ui.register

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nutrisnap.data.ServiceLocator
import com.nutrisnap.ui.common.friendlyMessage
import kotlinx.coroutines.launch

data class RegisterUiState(
    val loading: Boolean = false,
    val error: String? = null,
    val success: Boolean = false,
)

class RegisterViewModel : ViewModel() {
    var state by mutableStateOf(RegisterUiState())
        private set

    fun register(email: String, password: String, name: String?) {
        if (state.loading) return
        state = state.copy(loading = true, error = null)
        viewModelScope.launch {
            runCatching { ServiceLocator.repository.register(email, password, name) }
                .onSuccess { state = state.copy(loading = false, success = true) }
                .onFailure {
                    state = state.copy(loading = false, error = it.friendlyMessage())
                }
        }
    }
}
