package com.example.data.local

data class WalletTransaction(
    val id: String,
    val title: String,
    val subtitle: String,
    val amount: Double,
    val isCredit: Boolean,
    val category: String, // "Top Up", "Purchase", "Cashback", "Refund"
    val date: String,
    val referenceId: String,
    val status: String = "SUCCESS"
)
