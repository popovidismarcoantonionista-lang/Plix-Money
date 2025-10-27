package com.plixmoney.app

import android.app.Application
import com.unity3d.ads.IUnityAdsInitializationListener
import com.unity3d.ads.UnityAds
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class PlixMoneyApplication : Application() {
    
    companion object {
        const val UNITY_GAME_ID = "5678901"
        const val REWARDED_VIDEO_PLACEMENT = "Rewarded_Android"
        const val INTERSTITIAL_PLACEMENT = "Interstitial_Android"
        const val TEST_MODE = false
    }
    
    override fun onCreate() {
        super.onCreate()
        initializeUnityAds()
    }
    
    private fun initializeUnityAds() {
        UnityAds.initialize(
            this,
            UNITY_GAME_ID,
            TEST_MODE,
            object : IUnityAdsInitializationListener {
                override fun onInitializationComplete() {
                    android.util.Log.d("UnityAds", "Unity Ads initialized successfully")
                }
                
                override fun onInitializationFailed(
                    error: UnityAds.UnityAdsInitializationError?,
                    message: String?
                ) {
                    android.util.Log.e("UnityAds", "Unity Ads initialization failed: $message")
                }
            }
        )
    }
}