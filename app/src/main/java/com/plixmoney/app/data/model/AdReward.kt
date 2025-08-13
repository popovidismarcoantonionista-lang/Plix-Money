package com.plixmoney.app.data.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class AdReward(
    val id: String = "",
    val userId: String = "",
    val adType: AdType = AdType.VIDEO_REWARDED,
    val pointsEarned: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
) : Parcelable

enum class AdType {
    VIDEO_REWARDED,    // 10 pontos
    INTERSTITIAL       // 5 pontos
}