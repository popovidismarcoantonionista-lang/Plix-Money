package com.plixmoney.app.ui.screens.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.plixmoney.app.data.model.User
import com.plixmoney.app.data.repository.LocalUserRepository
import com.plixmoney.app.utils.SecurityUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val localUserRepository: LocalUserRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()
    
    init {
        // Verificar se já existe sessão ativa
        checkExistingSession()
    }
    
    private fun checkExistingSession() {
        viewModelScope.launch {
            if (localUserRepository.isUserLoggedIn()) {
                val user = localUserRepository.getCurrentUser()
                if (user != null) {
                    _uiState.value = _uiState.value.copy(
                        user = user,
                        isAuthenticated = true,
                        isLoading = false
                    )
                }
            }
        }
    }
    
    fun updateName(name: String) {
        _uiState.value = _uiState.value.copy(name = SecurityUtils.sanitizeInput(name))
    }
    
    fun updateEmail(email: String) {
        _uiState.value = _uiState.value.copy(email = SecurityUtils.sanitizeInput(email).lowercase())
    }
    
    fun updatePassword(password: String) {
        _uiState.value = _uiState.value.copy(password = password)
    }
    
    fun updatePixKey(pixKey: String) {
        _uiState.value = _uiState.value.copy(pixKey = SecurityUtils.sanitizeInput(pixKey))
    }
    
    fun togglePasswordVisibility() {
        _uiState.value = _uiState.value.copy(isPasswordVisible = !_uiState.value.isPasswordVisible)
    }
    
    fun switchToLogin() {
        _uiState.value = _uiState.value.copy(
            isLoginMode = true,
            errorMessage = null,
            password = "" // Limpar senha ao trocar de modo
        )
    }
    
    fun switchToRegister() {
        _uiState.value = _uiState.value.copy(
            isLoginMode = false,
            errorMessage = null,
            password = "" // Limpar senha ao trocar de modo
        )
    }
    
    fun register() {
        val currentState = _uiState.value
        
        if (!isValidRegisterInput(currentState)) {
            return
        }
        
        _uiState.value = currentState.copy(isLoading = true, errorMessage = null)
        
        viewModelScope.launch {
            localUserRepository.registerUser(
                name = currentState.name,
                email = currentState.email,
                password = currentState.password,
                pixKey = currentState.pixKey
            ).fold(
                onSuccess = { user ->
                    _uiState.value = currentState.copy(
                        isLoading = false,
                        user = user,
                        isAuthenticated = true,
                        successMessage = "Conta criada com sucesso! Bem-vindo(a), ${user.name}!"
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
        
        if (!isValidLoginInput(currentState)) {
            return
        }
        
        _uiState.value = currentState.copy(isLoading = true, errorMessage = null)
        
        viewModelScope.launch {
            localUserRepository.loginUser(
                email = currentState.email,
                password = currentState.password
            ).fold(
                onSuccess = { user ->
                    _uiState.value = currentState.copy(
                        isLoading = false,
                        user = user,
                        isAuthenticated = true,
                        successMessage = "Login realizado com sucesso! Bem-vindo(a) de volta, ${user.name}!"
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
    
    fun clearSuccess() {
        _uiState.value = _uiState.value.copy(successMessage = null)
    }
    
    private fun isValidRegisterInput(state: AuthUiState): Boolean {
        when {
            state.name.isBlank() -> {
                _uiState.value = state.copy(errorMessage = "Nome é obrigatório")
                return false
            }
            state.name.length < 2 -> {
                _uiState.value = state.copy(errorMessage = "Nome deve ter pelo menos 2 caracteres")
                return false
            }
            state.email.isBlank() -> {
                _uiState.value = state.copy(errorMessage = "E-mail é obrigatório")
                return false
            }
            !SecurityUtils.isValidEmail(state.email) -> {
                _uiState.value = state.copy(errorMessage = "E-mail inválido")
                return false
            }
            state.password.isBlank() -> {
                _uiState.value = state.copy(errorMessage = "Senha é obrigatória")
                return false
            }
            !SecurityUtils.isValidPassword(state.password) -> {
                _uiState.value = state.copy(errorMessage = "Senha deve ter pelo menos 6 caracteres")
                return false
            }
            state.pixKey.isBlank() -> {
                _uiState.value = state.copy(errorMessage = "Chave PIX é obrigatória")
                return false
            }
            !SecurityUtils.isValidPixKey(state.pixKey) -> {
                _uiState.value = state.copy(errorMessage = "Chave PIX inválida")
                return false
            }
        }
        return true
    }
    
    private fun isValidLoginInput(state: AuthUiState): Boolean {
        when {
            state.email.isBlank() -> {
                _uiState.value = state.copy(errorMessage = "E-mail é obrigatório")
                return false
            }
            !SecurityUtils.isValidEmail(state.email) -> {
                _uiState.value = state.copy(errorMessage = "E-mail inválido")
                return false
            }
            state.password.isBlank() -> {
                _uiState.value = state.copy(errorMessage = "Senha é obrigatória")
                return false
            }
        }
        return true
    }
}

data class AuthUiState(
    val name: String = "",
    val email: String = "",
    val password: String = "",
    val pixKey: String = "",
    val isPasswordVisible: Boolean = false,
    val isLoginMode: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val user: User? = null,
    val isAuthenticated: Boolean = false
)