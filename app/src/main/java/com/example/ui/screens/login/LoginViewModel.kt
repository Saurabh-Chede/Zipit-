package com.example.ui.screens.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.MockShipmentRepository
import com.example.data.ShipmentRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LoginUiState(
    val emailOrDriverId: String = "",
    val password: String = "",
    val isPasswordVisible: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isSignedIn: Boolean = false,
)

class LoginViewModel(
    private val repository: ShipmentRepository = MockShipmentRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onEmailOrIdChange(value: String) {
        _uiState.update { it.copy(emailOrDriverId = value, errorMessage = null) }
    }

    fun onPasswordChange(value: String) {
        _uiState.update { it.copy(password = value, errorMessage = null) }
    }

    fun togglePasswordVisibility() {
        _uiState.update { it.copy(isPasswordVisible = !it.isPasswordVisible) }
    }

    fun fillDemoCredentials() {
        _uiState.update {
            it.copy(
                emailOrDriverId = "marcus.vance@zipitdelivery.io",
                password = "zipit-shift-2026",
                errorMessage = null,
            )
        }
    }

    fun submitSignIn() {
        val current = _uiState.value
        if (current.isLoading) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = repository.signIn(current.emailOrDriverId, current.password)
            result.fold(
                onSuccess = {
                    _uiState.update { it.copy(isLoading = false, isSignedIn = true) }
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = err.message ?: "Unable to verify courier credentials.",
                        )
                    }
                },
            )
        }
    }
}
