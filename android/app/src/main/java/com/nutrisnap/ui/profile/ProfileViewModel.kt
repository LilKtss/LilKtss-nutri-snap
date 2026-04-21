package com.nutrisnap.ui.profile

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nutrisnap.data.ServiceLocator
import com.nutrisnap.data.api.UserDto
import com.nutrisnap.data.api.UserUpdate
import com.nutrisnap.ui.common.friendlyMessage
import kotlinx.coroutines.launch

data class ProfileUiState(
    val loading: Boolean = true,
    val user: UserDto? = null,
    val saving: Boolean = false,
    val savedAt: Long? = null,
    val error: String? = null,
    val deleted: Boolean = false,
)

class ProfileViewModel : ViewModel() {
    var state by mutableStateOf(ProfileUiState())
        private set

    init { load() }

    fun load() {
        state = state.copy(loading = true, error = null)
        viewModelScope.launch {
            runCatching { ServiceLocator.repository.me() }
                .onSuccess { state = state.copy(loading = false, user = it) }
                .onFailure { state = state.copy(loading = false, error = it.friendlyMessage()) }
        }
    }

    fun save(update: UserUpdate) {
        state = state.copy(saving = true, error = null)
        viewModelScope.launch {
            runCatching { ServiceLocator.repository.updateMe(update) }
                .onSuccess {
                    state = state.copy(
                        saving = false,
                        user = it,
                        savedAt = System.currentTimeMillis(),
                    )
                }
                .onFailure { state = state.copy(saving = false, error = it.friendlyMessage()) }
        }
    }

    fun deleteAccount() {
        viewModelScope.launch {
            runCatching { ServiceLocator.repository.deleteMe() }
                .onSuccess { state = state.copy(deleted = true) }
                .onFailure { state = state.copy(error = it.friendlyMessage()) }
        }
    }
}
