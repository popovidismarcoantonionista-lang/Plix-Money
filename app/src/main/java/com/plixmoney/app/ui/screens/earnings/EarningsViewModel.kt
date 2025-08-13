package com.plixmoney.app.ui.screens.earnings

import android.app.Activity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.plixmoney.app.ads.UnityAdsManager
import com.plixmoney.app.data.model.TransactionType
import com.plixmoney.app.data.repository.TransactionRepository
import com.plixmoney.app.data.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class EarningsViewModel @Inject constructor(
    private val unityAdsManager: UnityAdsManager,
    private val userRepository: UserRepository,
    private val transactionRepository: TransactionRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(EarningsUiState())
    val uiState: StateFlow<EarningsUiState> = _uiState.asStateFlow()
    
    private val rewardedVideoListener = object : UnityAdsManager.AdListener {
        override fun onAdLoaded() {
            _uiState.value = _uiState.value.copy(
                isRewardedVideoLoading = false,
                isRewardedVideoReady = true
            )
        }
        
        override fun onAdShown() {
            _uiState.value = _uiState.value.copy(
                isRewardedVideoShowing = true
            )
        }
        
        override fun onAdCompleted(points: Long) {
            _uiState.value = _uiState.value.copy(
                isRewardedVideoShowing = false,
                isRewardedVideoReady = false
            )
            awardPoints(TransactionType.EARNING_REWARDED_VIDEO, points)
        }
        
        override fun onAdFailed(error: String) {
            _uiState.value = _uiState.value.copy(
                isRewardedVideoLoading = false,
                isRewardedVideoShowing = false,
                isRewardedVideoReady = false,
                errorMessage = "Erro no vídeo recompensado: $error"
            )
        }
        
        override fun onAdSkipped() {
            _uiState.value = _uiState.value.copy(
                isRewardedVideoShowing = false,
                isRewardedVideoReady = false,
                errorMessage = "Vídeo foi pulado. Assista até o final para ganhar pontos."
            )
        }
    }
    
    private val interstitialListener = object : UnityAdsManager.AdListener {
        override fun onAdLoaded() {
            _uiState.value = _uiState.value.copy(
                isInterstitialLoading = false,
                isInterstitialReady = true
            )
        }
        
        override fun onAdShown() {
            _uiState.value = _uiState.value.copy(
                isInterstitialShowing = true
            )
        }
        
        override fun onAdCompleted(points: Long) {
            _uiState.value = _uiState.value.copy(
                isInterstitialShowing = false,
                isInterstitialReady = false
            )
            awardPoints(TransactionType.EARNING_INTERSTITIAL, points)
        }
        
        override fun onAdFailed(error: String) {
            _uiState.value = _uiState.value.copy(
                isInterstitialLoading = false,
                isInterstitialShowing = false,
                isInterstitialReady = false,
                errorMessage = "Erro no anúncio intersticial: $error"
            )
        }
        
        override fun onAdSkipped() {
            _uiState.value = _uiState.value.copy(
                isInterstitialShowing = false,
                isInterstitialReady = false
            )
            awardPoints(TransactionType.EARNING_INTERSTITIAL, UnityAdsManager.INTERSTITIAL_POINTS)
        }
    }
    
    init {
        loadAds()
    }
    
    fun loadRewardedVideo() {
        _uiState.value = _uiState.value.copy(
            isRewardedVideoLoading = true,
            errorMessage = null
        )
        unityAdsManager.loadRewardedVideo(rewardedVideoListener)
    }
    
    fun showRewardedVideo(activity: Activity) {
        unityAdsManager.showRewardedVideo(activity)
    }
    
    fun loadInterstitial() {
        _uiState.value = _uiState.value.copy(
            isInterstitialLoading = true,
            errorMessage = null
        )
        unityAdsManager.loadInterstitial(interstitialListener)
    }
    
    fun showInterstitial(activity: Activity) {
        unityAdsManager.showInterstitial(activity)
    }
    
    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }
    
    fun clearSuccessMessage() {
        _uiState.value = _uiState.value.copy(successMessage = null)
    }
    
    private fun loadAds() {
        // Load both ad types initially
        loadRewardedVideo()
        loadInterstitial()
    }
    
    private fun awardPoints(type: TransactionType, points: Long) {
        val userId = userRepository.getCurrentUserId()
        if (userId == null) {
            _uiState.value = _uiState.value.copy(
                errorMessage = "Usuário não encontrado"
            )
            return
        }
        
        viewModelScope.launch {
            // Create transaction record
            transactionRepository.createEarningTransaction(userId, type, points)
            
            // Update user points
            userRepository.updateUserPoints(userId, points).fold(
                onSuccess = {
                    val message = when (type) {
                        TransactionType.EARNING_REWARDED_VIDEO -> 
                            "Parabéns! Você ganhou $points pontos assistindo ao vídeo!"
                        TransactionType.EARNING_INTERSTITIAL -> 
                            "Você ganhou $points pontos com o anúncio!"
                        else -> "Pontos adicionados com sucesso!"
                    }
                    
                    _uiState.value = _uiState.value.copy(
                        successMessage = message,
                        totalEarnedToday = _uiState.value.totalEarnedToday + points
                    )
                    
                    // Reload ads for next use
                    when (type) {
                        TransactionType.EARNING_REWARDED_VIDEO -> loadRewardedVideo()
                        TransactionType.EARNING_INTERSTITIAL -> loadInterstitial()
                        else -> {}
                    }
                },
                onFailure = { error ->
                    _uiState.value = _uiState.value.copy(
                        errorMessage = "Erro ao adicionar pontos: ${error.message}"
                    )
                }
            )
        }
    }
}

data class EarningsUiState(
    val isRewardedVideoLoading: Boolean = false,
    val isRewardedVideoReady: Boolean = false,
    val isRewardedVideoShowing: Boolean = false,
    val isInterstitialLoading: Boolean = false,
    val isInterstitialReady: Boolean = false,
    val isInterstitialShowing: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val totalEarnedToday: Long = 0L
)