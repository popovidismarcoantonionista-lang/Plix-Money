package com.plixmoney.app

import android.app.Application
import android.util.Log
import com.unity3d.ads.IUnityAdsInitializationListener
import com.unity3d.ads.IUnityAdsLoadListener
import com.unity3d.ads.IUnityAdsShowListener
import com.unity3d.ads.UnityAds
import com.unity3d.ads.UnityAdsShowOptions
import com.google.firebase.FirebaseApp

class PlixMoneyApp : Application(), IUnityAdsInitializationListener {
    
    companion object {
        private const val TAG = "PlixMoneyApp"
        const val UNITY_GAME_ID = "123456789" // Substitua pelo seu Game ID real
        const val UNITY_VIDEO_PLACEMENT = "video_rewarded"
        const val UNITY_INTERSTITIAL_PLACEMENT = "interstitial"
        
        lateinit var instance: PlixMoneyApp
            private set
    }
    
    override fun onCreate() {
        super.onCreate()
        instance = this
        
        // Inicializar Firebase
        FirebaseApp.initializeApp(this)
        
        // Inicializar Unity Ads
        UnityAds.initialize(this, UNITY_GAME_ID, false, this)
        
        Log.d(TAG, "PlixMoneyApp inicializado")
    }
    
    override fun onInitializationComplete() {
        Log.d(TAG, "Unity Ads inicializado com sucesso")
    }
    
    override fun onInitializationFailed(error: UnityAds.UnityAdsInitializationError, message: String) {
        Log.e(TAG, "Falha na inicialização do Unity Ads: $error - $message")
    }
}