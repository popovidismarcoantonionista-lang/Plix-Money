package com.plixmoney.app.ads

import android.app.Activity
import android.util.Log
import com.plixmoney.app.PlixMoneyApplication
import com.unity3d.ads.IUnityAdsLoadListener
import com.unity3d.ads.IUnityAdsShowListener
import com.unity3d.ads.UnityAds
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UnityAdsManager @Inject constructor() {
    
    companion object {
        private const val TAG = "UnityAdsManager"
        const val REWARDED_VIDEO_POINTS = 10L
        const val INTERSTITIAL_POINTS = 5L
    }
    
    private var rewardedVideoListener: AdListener? = null
    private var interstitialListener: AdListener? = null
    
    interface AdListener {
        fun onAdLoaded()
        fun onAdShown()
        fun onAdCompleted(points: Long)
        fun onAdFailed(error: String)
        fun onAdSkipped()
    }
    
    fun loadRewardedVideo(listener: AdListener) {
        rewardedVideoListener = listener
        
        if (!UnityAds.isInitialized()) {
            listener.onAdFailed("Unity Ads not initialized")
            return
        }
        
        UnityAds.load(
            PlixMoneyApplication.REWARDED_VIDEO_PLACEMENT,
            object : IUnityAdsLoadListener {
                override fun onUnityAdsAdLoaded(placementId: String?) {
                    Log.d(TAG, "Rewarded video loaded: $placementId")
                    listener.onAdLoaded()
                }
                
                override fun onUnityAdsFailedToLoad(
                    placementId: String?,
                    error: UnityAds.UnityAdsLoadError?,
                    message: String?
                ) {
                    Log.e(TAG, "Failed to load rewarded video: $message")
                    listener.onAdFailed(message ?: "Failed to load ad")
                }
            }
        )
    }
    
    fun showRewardedVideo(activity: Activity) {
        if (!UnityAds.isReady(PlixMoneyApplication.REWARDED_VIDEO_PLACEMENT)) {
            rewardedVideoListener?.onAdFailed("Ad not ready")
            return
        }
        
        UnityAds.show(
            activity,
            PlixMoneyApplication.REWARDED_VIDEO_PLACEMENT,
            object : IUnityAdsShowListener {
                override fun onUnityAdsShowStart(placementId: String?) {
                    Log.d(TAG, "Rewarded video started: $placementId")
                    rewardedVideoListener?.onAdShown()
                }
                
                override fun onUnityAdsShowClick(placementId: String?) {
                    Log.d(TAG, "Rewarded video clicked: $placementId")
                }
                
                override fun onUnityAdsShowComplete(
                    placementId: String?,
                    state: UnityAds.UnityAdsShowCompletionState?
                ) {
                    Log.d(TAG, "Rewarded video completed: $placementId, state: $state")
                    when (state) {
                        UnityAds.UnityAdsShowCompletionState.COMPLETED -> {
                            rewardedVideoListener?.onAdCompleted(REWARDED_VIDEO_POINTS)
                        }
                        UnityAds.UnityAdsShowCompletionState.SKIPPED -> {
                            rewardedVideoListener?.onAdSkipped()
                        }
                        else -> {
                            rewardedVideoListener?.onAdFailed("Ad not completed")
                        }
                    }
                }
                
                override fun onUnityAdsShowFailure(
                    placementId: String?,
                    error: UnityAds.UnityAdsShowError?,
                    message: String?
                ) {
                    Log.e(TAG, "Failed to show rewarded video: $message")
                    rewardedVideoListener?.onAdFailed(message ?: "Failed to show ad")
                }
            }
        )
    }
    
    fun loadInterstitial(listener: AdListener) {
        interstitialListener = listener
        
        if (!UnityAds.isInitialized()) {
            listener.onAdFailed("Unity Ads not initialized")
            return
        }
        
        UnityAds.load(
            PlixMoneyApplication.INTERSTITIAL_PLACEMENT,
            object : IUnityAdsLoadListener {
                override fun onUnityAdsAdLoaded(placementId: String?) {
                    Log.d(TAG, "Interstitial loaded: $placementId")
                    listener.onAdLoaded()
                }
                
                override fun onUnityAdsFailedToLoad(
                    placementId: String?,
                    error: UnityAds.UnityAdsLoadError?,
                    message: String?
                ) {
                    Log.e(TAG, "Failed to load interstitial: $message")
                    listener.onAdFailed(message ?: "Failed to load ad")
                }
            }
        )
    }
    
    fun showInterstitial(activity: Activity) {
        if (!UnityAds.isReady(PlixMoneyApplication.INTERSTITIAL_PLACEMENT)) {
            interstitialListener?.onAdFailed("Ad not ready")
            return
        }
        
        UnityAds.show(
            activity,
            PlixMoneyApplication.INTERSTITIAL_PLACEMENT,
            object : IUnityAdsShowListener {
                override fun onUnityAdsShowStart(placementId: String?) {
                    Log.d(TAG, "Interstitial started: $placementId")
                    interstitialListener?.onAdShown()
                }
                
                override fun onUnityAdsShowClick(placementId: String?) {
                    Log.d(TAG, "Interstitial clicked: $placementId")
                }
                
                override fun onUnityAdsShowComplete(
                    placementId: String?,
                    state: UnityAds.UnityAdsShowCompletionState?
                ) {
                    Log.d(TAG, "Interstitial completed: $placementId, state: $state")
                    when (state) {
                        UnityAds.UnityAdsShowCompletionState.COMPLETED,
                        UnityAds.UnityAdsShowCompletionState.SKIPPED -> {
                            // For interstitial, we give points even if skipped after showing
                            interstitialListener?.onAdCompleted(INTERSTITIAL_POINTS)
                        }
                        else -> {
                            interstitialListener?.onAdFailed("Ad failed to complete")
                        }
                    }
                }
                
                override fun onUnityAdsShowFailure(
                    placementId: String?,
                    error: UnityAds.UnityAdsShowError?,
                    message: String?
                ) {
                    Log.e(TAG, "Failed to show interstitial: $message")
                    interstitialListener?.onAdFailed(message ?: "Failed to show ad")
                }
            }
        )
    }
    
    fun isRewardedVideoReady(): Boolean {
        return UnityAds.isReady(PlixMoneyApplication.REWARDED_VIDEO_PLACEMENT)
    }
    
    fun isInterstitialReady(): Boolean {
        return UnityAds.isReady(PlixMoneyApplication.INTERSTITIAL_PLACEMENT)
    }
}