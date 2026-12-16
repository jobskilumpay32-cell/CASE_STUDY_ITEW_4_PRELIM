package com.example.groupings.feature.auth.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.groupings.feature.auth.data.AuthRepository
import com.example.groupings.feature.auth.domain.AuthUser
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AuthUiState(
    val isLoading: Boolean = false,
    val statusMessage: String? = null,
    val errorMessage: String? = null
)

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    val currentUser: StateFlow<AuthUser?> = authRepository.currentUserFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(2_000),
            initialValue = authRepository.currentUser()
        )

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun clearMessages() {
        _uiState.update { it.copy(statusMessage = null, errorMessage = null) }
    }

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, statusMessage = null, errorMessage = null) }
            authRepository.signInWithEmail(email, password)
                .onSuccess { user ->
                    _uiState.update {
                        it.copy(isLoading = false, statusMessage = "Signed in as ${user.email ?: user.uid}")
                    }
                }
                .onFailure { throwable ->
                    _uiState.update {
                        it.copy(isLoading = false, errorMessage = throwable.localizedMessage ?: "Sign-in failed")
                    }
                }
        }
    }

    fun register(email: String, password: String, displayName: String? = null) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, statusMessage = null, errorMessage = null) }
            authRepository.registerWithEmail(email, password, displayName)
                .onSuccess { user ->
                    _uiState.update {
                        it.copy(isLoading = false, statusMessage = "Account created for ${user.email ?: user.uid}")
                    }
                }
                .onFailure { throwable ->
                    _uiState.update {
                        it.copy(isLoading = false, errorMessage = throwable.localizedMessage ?: "Registration failed")
                    }
                }
        }
    }

    fun onGoogleIdTokenReceived(idToken: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, statusMessage = null, errorMessage = null) }
            authRepository.signInWithGoogleIdToken(idToken)
                .onSuccess { user ->
                    _uiState.update {
                        it.copy(isLoading = false, statusMessage = "Signed in with Google as ${user.displayName ?: user.email ?: user.uid}")
                    }
                }
                .onFailure { throwable ->
                    _uiState.update {
                        it.copy(isLoading = false, errorMessage = throwable.localizedMessage ?: "Google sign-in failed")
                    }
                }
        }
    }

    fun onGoogleSignInError(message: String) {
        _uiState.update {
            it.copy(isLoading = false, statusMessage = null, errorMessage = message)
        }
    }

    fun updateProfileName(displayName: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, statusMessage = null, errorMessage = null) }
            authRepository.updateDisplayName(displayName)
                .onSuccess { user ->
                    _uiState.update {
                        it.copy(isLoading = false, statusMessage = "Updated name to ${user.displayName.orEmpty()}")
                    }
                }
                .onFailure { throwable ->
                    _uiState.update {
                        it.copy(isLoading = false, errorMessage = throwable.localizedMessage ?: "Profile update failed")
                    }
                }
        }
    }

    fun sendPasswordReset(email: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, statusMessage = null, errorMessage = null) }
            authRepository.sendPasswordReset(email)
                .onSuccess {
                    _uiState.update {
                        it.copy(isLoading = false, statusMessage = "Password reset email sent.")
                    }
                }
                .onFailure { throwable ->
                    _uiState.update {
                        it.copy(isLoading = false, errorMessage = throwable.localizedMessage ?: "Password reset failed")
                    }
                }
        }
    }

    fun logout() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, statusMessage = null, errorMessage = null) }
            authRepository.signOut()
                .onSuccess {
                    _uiState.update {
                        it.copy(isLoading = false, statusMessage = "Signed out.")
                    }
                }
                .onFailure { throwable ->
                    _uiState.update {
                        it.copy(isLoading = false, errorMessage = throwable.localizedMessage ?: "Sign-out failed")
                    }
                }
        }
    }
}
