package com.plixmoney.app.data.model

import kotlinx.datetime.Instant

data class Transaction(
    val id: String = "",
    val userId: String = "",
    val type: TransactionType = TransactionType.WITHDRAWAL,
    val points: Long = 0,
    val amount: Double = 0.0,
    val status: TransactionStatus = TransactionStatus.PENDING,
    val pixKey: String = "",
    val createdAt: Instant? = null,
    val completedAt: Instant? = null,
    val description: String = ""
)

enum class TransactionType {
    WITHDRAWAL,
    EARNING_REWARDED_VIDEO,
    EARNING_INTERSTITIAL
}

enum class TransactionStatus {
    PENDING,
    PROCESSING,
    COMPLETED,
    CANCELLED,
    FAILED
}