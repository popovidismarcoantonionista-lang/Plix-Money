package com.plixmoney.app.ui.history.adapter

data class PaymentItem(
    val id: String,
    val date: String,
    val amount: String,
    val amountInReais: String,
    val status: String,
    val statusColor: Int
)