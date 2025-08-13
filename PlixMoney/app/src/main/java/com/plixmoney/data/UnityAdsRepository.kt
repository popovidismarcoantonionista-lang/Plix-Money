package com.plixmoney.data

import android.app.Activity
import android.content.Context
import com.plixmoney.BuildConfig
import com.unity3d.ads.IUnityAdsLoadListener
import com.unity3d.ads.IUnityAdsShowListener
import com.unity3d.ads.UnityAds

class UnityAdsRepository(private val context: Context) : AdsRepository {
	override fun preloadAds() {
		if (!UnityAds.isInitialized()) return
		UnityAds.load(BuildConfig.UNITY_REWARDED_PLACEMENT_ID, object : IUnityAdsLoadListener {
			override fun onUnityAdsAdLoaded(placementId: String?) {}
			override fun onUnityAdsFailedToLoad(placementId: String?, error: UnityAds.UnityAdsLoadError?, message: String?) {}
		})
		UnityAds.load(BuildConfig.UNITY_INTERSTITIAL_PLACEMENT_ID, object : IUnityAdsLoadListener {
			override fun onUnityAdsAdLoaded(placementId: String?) {}
			override fun onUnityAdsFailedToLoad(placementId: String?, error: UnityAds.UnityAdsLoadError?, message: String?) {}
		})
	}

	override fun showRewarded(activity: Activity, onReward: () -> Unit, onError: (String) -> Unit) {
		if (!UnityAds.isInitialized()) { onError("Unity not initialized") ; return }
		UnityAds.show(activity, BuildConfig.UNITY_REWARDED_PLACEMENT_ID, object : IUnityAdsShowListener {
			override fun onUnityAdsShowFailure(placementId: String?, error: UnityAds.UnityAdsShowError?, message: String?) {
				onError(message ?: "show error")
			}
			override fun onUnityAdsShowStart(placementId: String?) {}
			override fun onUnityAdsShowClick(placementId: String?) {}
			override fun onUnityAdsShowComplete(placementId: String?, state: UnityAds.UnityAdsShowCompletionState?) {
				if (state == UnityAds.UnityAdsShowCompletionState.COMPLETED) onReward() else onError("Ad not completed")
			}
		})
	}

	override fun showInterstitial(activity: Activity, onShown: () -> Unit, onError: (String) -> Unit) {
		if (!UnityAds.isInitialized()) { onError("Unity not initialized") ; return }
		UnityAds.show(activity, BuildConfig.UNITY_INTERSTITIAL_PLACEMENT_ID, object : IUnityAdsShowListener {
			override fun onUnityAdsShowFailure(placementId: String?, error: UnityAds.UnityAdsShowError?, message: String?) {
				onError(message ?: "show error")
			}
			override fun onUnityAdsShowStart(placementId: String?) {}
			override fun onUnityAdsShowClick(placementId: String?) {}
			override fun onUnityAdsShowComplete(placementId: String?, state: UnityAds.UnityAdsShowCompletionState?) {
				onShown()
			}
		})
	}
}