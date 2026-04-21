package com.nutrisnap.ui.login

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nutrisnap.data.ServiceLocator
import com.nutrisnap.ui.common.friendlyMessage
import kotlinx.coroutines.launch

data class LoginUiState(
    val loading: Boolean = false,
    val error: String? = null,
    val success: Boolean = false,
)

class LoginViewModel : ViewModel() {
    var state by mutableStateOf(LoginUiState())
        private set

    fun login(email: String, password: String) {
        if (state.loading) return
        state = state.copy(loading = true, error = null)
        viewModelScope.launch {
            runCatching { ServiceLocator.repository.login(email, password) }
                .onSuccess { state = state.copy(loading = false, success = true) }
                .onFailure {
                    state = state.copy(loading = false, error = it.friendlyMessage())
                }
        }
    }
}
