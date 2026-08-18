package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "coupons")
data class CouponEntity(
    @PrimaryKey val code: String, // e.g. KING10, FESTIVE20, WELCOME100
    val discountDescription: String,
    val discountType: String, // "PERCENTAGE" or "FLAT"
    val discountValue: Double, // e.g. 10.0 for 10%, or 100.0 for ₹100
    val minOrderValue: Double = 499.0,
    val maxDiscount: Double = 500.0,
    val expiryDate: String = "31 Dec 2026",
    val isActive: Boolean = true
) {
    val minOrderAmount: Double get() = minOrderValue
}
