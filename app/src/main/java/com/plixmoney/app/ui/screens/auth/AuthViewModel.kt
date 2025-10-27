package com.plixmoney.app.ui.screens.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.plixmoney.app.data.model.User
import com.plixmoney.app.data.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val userRepository: UserRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()
    
    fun updateName(name: String) {
        _uiState.value = _uiState.value.copy(name = name)
    }
    
    fun updateEmail(email: String) {
        _uiState.value = _uiState.value.copy(email = email)
    }
    
    fun updatePixKey(pixKey: String) {
        _uiState.value = _uiState.value.copy(pixKey = pixKey)
    }
    
    fun register() {
        val currentState = _uiState.value
        
        if (!isValidInput(currentState)) {
            return
        }
        
        _uiState.value = currentState.copy(isLoading = true, errorMessage = null)
        
        viewModelScope.launch {
            userRepository.createUser(
                name = currentState.name,
                email = currentState.email,
                pixKey = currentState.pixKey
            ).fold(
                onSuccess = { user ->
                    _uiState.value = currentState.copy(
                        isLoading = false,
                        user = user,
                        isAuthenticated = true
                    )
                },
                onFailure = { error ->
                    _uiState.value = currentState.copy(
                        isLoading = false,
                        errorMessage = error.message ?: "Erro ao criar conta"
                    )
                }
            )
        }
    }
    
    fun login() {
        val currentState = _uiState.value
        
        if (currentState.email.isBlank()) {
            _uiState.value = currentState.copy(errorMessage = "E-mail é obrigatório")
            return
        }
        
        _uiState.value = currentState.copy(isLoading = true, errorMessage = null)
        
        viewModelScope.launch {
            userRepository.loginUser(currentState.email).fold(
                onSuccess = { user ->
                    _uiState.value = currentState.copy(
                        isLoading = false,
                        user = user,
                        isAuthenticated = true
                    )
                },
                onFailure = { error ->
                    _uiState.value = currentState.copy(
                        isLoading = false,
                        errorMessage = error.message ?: "Erro ao fazer login"
                    )
                }
            )
        }
    }
    
    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }
    
    private fun isValidInput(state: AuthUiState): Boolean {
        when {
            state.name.isBlank() -> {
                _uiState.value = state.copy(errorMessage = "Nome é obrigatório")
                return false
            }
            state.email.isBlank() -> {
                _uiState.value = state.copy(errorMessage = "E-mail é obrigatório")
                return false
            }
            !android.util.Patterns.EMAIL_ADDRESS.matcher(state.email).matches() -> {
                _uiState.value = state.copy(errorMessage = "E-mail inválido")
                return false
            }
            state.pixKey.isBlank() -> {
                _uiState.value = state.copy(errorMessage = "Chave PIX é obrigatória")
                return false
            }
        }
        return true
    }
}

data class AuthUiState(
    val name: String = "",
    val email: String = "",
    val pixKey: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val user: User? = null,
    val isAuthenticated: Boolean = false
)