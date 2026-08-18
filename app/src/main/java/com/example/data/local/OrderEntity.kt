package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "orders")
data class OrderEntity(
    @PrimaryKey val orderId: String,
    val customerName: String,
    val customerPhone: String,
    val deliveryAddress: String,
    val itemsSummary: String, // e.g. "SonicPod Earbuds x 1, Silk Saree x 2"
    val totalAmount: Double, // in ₹
    val paymentMethod: String, // "UPI", "Credit/Debit Card", "Net Banking", "Cash on Delivery"
    val paymentStatus: String = "PAID",
    val orderStatus: String = "Order Placed", // "Order Placed", "Packed", "Shipped", "Out for Delivery", "Delivered"
    val trackingNumber: String,
    val createdAt: Long = System.currentTimeMillis(),
    val sellerId: String = "seller_101"
) {
    val orderDate: String get() = "Today"
}
