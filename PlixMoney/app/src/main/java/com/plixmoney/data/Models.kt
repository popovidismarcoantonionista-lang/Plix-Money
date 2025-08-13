package com.plixmoney.data

import java.util.UUID

const val POINTS_PER_REWARDED = 10
const val POINTS_PER_INTERSTITIAL = 5
const val POINTS_PER_REAL = 1000 // 1000 pontos = R$1,00

// Slight advantage to app creator: set an effective CPM conversion factor for payouts (e.g., 0.95)
const val PAYOUT_FACTOR = 0.95f

data class UserProfile(
	val id: String = UUID.randomUUID().toString(),
	val name: String = "",
	val email: String = "",
	val pixKey: String = "",
	val isLoggedIn: Boolean = false
)

data class PointsBalance(
	val userId: String,
	val points: Long = 0
) {
	fun toBRL(): Float {
		return (points.toFloat() / POINTS_PER_REAL) * PAYOUT_FACTOR
	}
}

enum class PaymentStatus { PENDING, PAID, FAILED }

data class Transaction(
	val id: String = UUID.randomUUID().toString(),
	val userId: String,
	val dateMillis: Long = System.currentTimeMillis(),
	val valuePoints: Long,
	val valueBRL: Float,
	val status: PaymentStatus = PaymentStatus.PENDING
)