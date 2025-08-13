package com.plixmoney.app.data.model

import kotlinx.datetime.Instant

data class User(
    val id: String = "",
    val name: String = "",
    val email: String = "",
    val pixKey: String = "",
    val points: Long = 0,
    val totalEarned: Double = 0.0,
    val totalWithdrawn: Double = 0.0,
    val createdAt: Instant? = null,
    val lastLoginAt: Instant? = null
) {
    companion object {
        const val POINTS_TO_REAL_RATE = 1000.0 // 1000 pontos = R$ 1,00
    }
    
    fun pointsToReais(): Double {
        return points / POINTS_TO_REAL_RATE
    }
    
    fun canWithdraw(pointsToWithdraw: Long): Boolean {
        return points >= pointsToWithdraw && pointsToWithdraw >= 1000
    }
}