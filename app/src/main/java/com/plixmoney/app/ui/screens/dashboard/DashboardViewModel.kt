package com.plixmoney.app.ui.screens.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.plixmoney.app.data.model.User
import com.plixmoney.app.data.repository.LocalUserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val localUserRepository: LocalUserRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()
    
    init {
        loadUserData()
    }
    
    private fun loadUserData() {
        viewModelScope.launch {
            try {
                val user = localUserRepository.getCurrentUser()
                if (user != null) {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        user = user,
                        errorMessage = null
                    )
                    
                    // Observar mudanças no usuário
                    localUserRepository.observeCurrentUser().collect { updatedUser ->
                        _uiState.value = _uiState.value.copy(
                            user = updatedUser,
                            isLoading = false
                        )
                    }
                } else {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = "Usuário não encontrado. Faça login novamente."
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = e.message ?: "Erro ao carregar dados do usuário"
                )
            }
        }
    }
    
    fun refreshData() {
        _uiState.value = _uiState.value.copy(isLoading = true)
        
        viewModelScope.launch {
            try {
                val user = localUserRepository.getCurrentUser()
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    user = user,
                    errorMessage = null
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = e.message ?: "Erro ao atualizar dados"
                )
            }
        }
    }
    
    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }
    
    fun logout() {
        viewModelScope.launch {
            localUserRepository.logout()
            _uiState.value = DashboardUiState() // Reset state
        }
    }
    
    fun getSessionsCount(): Int {
        return runCatching {
            // Esta operação seria síncrona se necessário
            0 // Placeholder - implementar se necessário
        }.getOrDefault(0)
    }
}

data class DashboardUiState(
    val isLoading: Boolean = true,
    val user: User? = null,
    val errorMessage: String? = null
)