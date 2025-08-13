package com.plixmoney.app.data.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Payment(
    val id: String = "",
    val userId: String = "",
    val amount: Int = 0, // Pontos
    val amountInReais: Double = 0.0, // Valor em reais
    val pixKey: String = "",
    val status: PaymentStatus = PaymentStatus.PENDING,
    val createdAt: Long = System.currentTimeMillis(),
    val processedAt: Long? = null
) : Parcelable

enum class PaymentStatus {
    PENDING,
    COMPLETED,
    FAILED
}