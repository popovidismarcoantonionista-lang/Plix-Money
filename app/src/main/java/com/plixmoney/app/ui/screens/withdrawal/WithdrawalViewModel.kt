package com.plixmoney.app.ui.screens.withdrawal

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.plixmoney.app.data.model.User
import com.plixmoney.app.data.repository.TransactionRepository
import com.plixmoney.app.data.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class WithdrawalViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val transactionRepository: TransactionRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(WithdrawalUiState())
    val uiState: StateFlow<WithdrawalUiState> = _uiState.asStateFlow()
    
    init {
        loadUserData()
    }
    
    private fun loadUserData() {
        val userId = userRepository.getCurrentUserId()
        if (userId == null) {
            _uiState.value = _uiState.value.copy(
                errorMessage = "Usuário não encontrado"
            )
            return
        }
        
        viewModelScope.launch {
            userRepository.observeUser(userId).collect { user ->
                _uiState.value = _uiState.value.copy(
                    user = user,
                    isLoading = false
                )
            }
        }
    }
    
    fun updateWithdrawalAmount(amount: String) {
        val cleanAmount = amount.filter { it.isDigit() }
        val points = cleanAmount.toLongOrNull() ?: 0L
        val reais = points / User.POINTS_TO_REAL_RATE
        
        _uiState.value = _uiState.value.copy(
            withdrawalAmountText = cleanAmount,
            withdrawalPoints = points,
            withdrawalReais = reais,
            errorMessage = null
        )
    }
    
    fun confirmWithdrawal() {
        val currentState = _uiState.value
        val user = currentState.user
        
        if (user == null) {
            _uiState.value = currentState.copy(errorMessage = "Usuário não encontrado")
            return
        }
        
        val pointsToWithdraw = currentState.withdrawalPoints
        
        when {
            pointsToWithdraw < 1000 -> {
                _uiState.value = currentState.copy(
                    errorMessage = "Valor mínimo para saque é 1000 pontos (R$ 1,00)"
                )
                return
            }
            pointsToWithdraw > user.points -> {
                _uiState.value = currentState.copy(
                    errorMessage = "Saldo insuficiente"
                )
                return
            }
            user.pixKey.isBlank() -> {
                _uiState.value = currentState.copy(
                    errorMessage = "Chave PIX não cadastrada"
                )
                return
            }
        }
        
        _uiState.value = currentState.copy(isProcessing = true, errorMessage = null)
        
        viewModelScope.launch {
            // Create withdrawal transaction
            transactionRepository.createWithdrawalTransaction(
                userId = user.id,
                points = pointsToWithdraw,
                amount = currentState.withdrawalReais,
                pixKey = user.pixKey
            ).fold(
                onSuccess = { transaction ->
                    // Update user points
                    userRepository.withdrawPoints(user.id, pointsToWithdraw).fold(
                        onSuccess = {
                            _uiState.value = currentState.copy(
                                isProcessing = false,
                                isWithdrawalComplete = true,
                                successMessage = "Saque solicitado com sucesso! " +
                                        "O pagamento será processado em até 24 horas.",
                                withdrawalAmountText = "",
                                withdrawalPoints = 0L,
                                withdrawalReais = 0.0
                            )
                        },
                        onFailure = { error ->
                            _uiState.value = currentState.copy(
                                isProcessing = false,
                                errorMessage = error.message ?: "Erro ao processar saque"
                            )
                        }
                    )
                },
                onFailure = { error ->
                    _uiState.value = currentState.copy(
                        isProcessing = false,
                        errorMessage = error.message ?: "Erro ao criar transação"
                    )
                }
            )
        }
    }
    
    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }
    
    fun clearSuccess() {
        _uiState.value = _uiState.value.copy(
            successMessage = null,
            isWithdrawalComplete = false
        )
    }
    
    fun resetWithdrawal() {
        _uiState.value = _uiState.value.copy(
            withdrawalAmountText = "",
            withdrawalPoints = 0L,
            withdrawalReais = 0.0,
            isWithdrawalComplete = false,
            successMessage = null,
            errorMessage = null
        )
    }
}

data class WithdrawalUiState(
    val isLoading: Boolean = true,
    val isProcessing: Boolean = false,
    val user: User? = null,
    val withdrawalAmountText: String = "",
    val withdrawalPoints: Long = 0L,
    val withdrawalReais: Double = 0.0,
    val isWithdrawalComplete: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
)