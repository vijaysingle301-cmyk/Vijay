package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "sellers")
data class SellerEntity(
    @PrimaryKey val sellerId: String,
    val storeName: String,
    val ownerName: String,
    val email: String,
    val phone: String,
    val rating: Float = 4.8f,
    val totalSales: Double = 185000.0,
    val productsCount: Int = 12,
    val commissionRate: Double = 8.5, // 8.5% platform commission
    val payoutsPending: Double = 24500.0,
    val isApproved: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
) {
    val id: String get() = sellerId
    val isVerified: Boolean get() = isApproved
    val gstin: String get() = "07AAAAA0000A1Z5"
}
