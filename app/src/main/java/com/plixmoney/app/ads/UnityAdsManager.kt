package com.plixmoney.app.ads

import android.content.Context
import android.util.Log
import com.unity3d.ads.*
import com.plixmoney.app.data.model.AdType
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

class UnityAdsManager(private val context: Context) {
    
    companion object {
        private const val TAG = "UnityAdsManager"
        const val VIDEO_REWARDED_POINTS = 10
        const val INTERSTITIAL_POINTS = 5
    }
    
    private var videoAdLoaded = false
    private var interstitialAdLoaded = false
    
    init {
        setupAdListeners()
    }
    
    private fun setupAdListeners() {
        // Listener para anúncios de vídeo recompensado
        UnityAds.load(PlixMoneyApp.UNITY_VIDEO_PLACEMENT, object : IUnityAdsLoadListener {
            override fun onUnityAdsAdLoaded(placementId: String) {
                Log.d(TAG, "Vídeo recompensado carregado: $placementId")
                videoAdLoaded = true
            }
            
            override fun onUnityAdsFailedToLoad(placementId: String, error: UnityAds.UnityAdsLoadError, message: String) {
                Log.e(TAG, "Falha ao carregar vídeo recompensado: $error - $message")
                videoAdLoaded = false
            }
        })
        
        // Listener para anúncios intersticiais
        UnityAds.load(PlixMoneyApp.UNITY_INTERSTITIAL_PLACEMENT, object : IUnityAdsLoadListener {
            override fun onUnityAdsAdLoaded(placementId: String) {
                Log.d(TAG, "Anúncio intersticial carregado: $placementId")
                interstitialAdLoaded = true
            }
            
            override fun onUnityAdsFailedToLoad(placementId: String, error: UnityAds.UnityAdsLoadError, message: String) {
                Log.e(TAG, "Falha ao carregar anúncio intersticial: $error - $message")
                interstitialAdLoaded = false
            }
        })
    }
    
    suspend fun showVideoRewardedAd(): Result<Int> = suspendCancellableCoroutine { continuation ->
        if (!videoAdLoaded) {
            continuation.resume(Result.failure(Exception("Anúncio não carregado")))
            return@suspendCancellableCoroutine
        }
        
        val showOptions = UnityAdsShowOptions()
        UnityAds.show(context as android.app.Activity, PlixMoneyApp.UNITY_VIDEO_PLACEMENT, showOptions, object : IUnityAdsShowListener {
            override fun onUnityAdsShowFailure(placementId: String, error: UnityAds.UnityAdsShowError, message: String) {
                Log.e(TAG, "Falha ao mostrar vídeo recompensado: $error - $message")
                continuation.resume(Result.failure(Exception(message)))
            }
            
            override fun onUnityAdsShowStart(placementId: String) {
                Log.d(TAG, "Vídeo recompensado iniciado: $placementId")
            }
            
            override fun onUnityAdsShowClick(placementId: String) {
                Log.d(TAG, "Vídeo recompensado clicado: $placementId")
            }
            
            override fun onUnityAdsShowComplete(placementId: String, state: UnityAds.UnityAdsShowCompletionState) {
                Log.d(TAG, "Vídeo recompensado completo: $placementId - $state")
                if (state == UnityAds.UnityAdsShowCompletionState.COMPLETED) {
                    continuation.resume(Result.success(VIDEO_REWARDED_POINTS))
                } else {
                    continuation.resume(Result.failure(Exception("Anúncio não foi completado")))
                }
                // Recarregar o anúncio
                UnityAds.load(PlixMoneyApp.UNITY_VIDEO_PLACEMENT, null)
                videoAdLoaded = false
            }
        })
    }
    
    suspend fun showInterstitialAd(): Result<Int> = suspendCancellableCoroutine { continuation ->
        if (!interstitialAdLoaded) {
            continuation.resume(Result.failure(Exception("Anúncio não carregado")))
            return@suspendCancellableCoroutine
        }
        
        val showOptions = UnityAdsShowOptions()
        UnityAds.show(context as android.app.Activity, PlixMoneyApp.UNITY_INTERSTITIAL_PLACEMENT, showOptions, object : IUnityAdsShowListener {
            override fun onUnityAdsShowFailure(placementId: String, error: UnityAds.UnityAdsShowError, message: String) {
                Log.e(TAG, "Falha ao mostrar anúncio intersticial: $error - $message")
                continuation.resume(Result.failure(Exception(message)))
            }
            
            override fun onUnityAdsShowStart(placementId: String) {
                Log.d(TAG, "Anúncio intersticial iniciado: $placementId")
            }
            
            override fun onUnityAdsShowClick(placementId: String) {
                Log.d(TAG, "Anúncio intersticial clicado: $placementId")
            }
            
            override fun onUnityAdsShowComplete(placementId: String, state: UnityAds.UnityAdsShowCompletionState) {
                Log.d(TAG, "Anúncio intersticial completo: $placementId - $state")
                continuation.resume(Result.success(INTERSTITIAL_POINTS))
                // Recarregar o anúncio
                UnityAds.load(PlixMoneyApp.UNITY_INTERSTITIAL_PLACEMENT, null)
                interstitialAdLoaded = false
            }
        })
    }
    
    fun isVideoAdReady(): Boolean = videoAdLoaded
    fun isInterstitialAdReady(): Boolean = interstitialAdLoaded
    
    fun preloadAds() {
        if (!videoAdLoaded) {
            UnityAds.load(PlixMoneyApp.UNITY_VIDEO_PLACEMENT, null)
        }
        if (!interstitialAdLoaded) {
            UnityAds.load(PlixMoneyApp.UNITY_INTERSTITIAL_PLACEMENT, null)
        }
    }
}