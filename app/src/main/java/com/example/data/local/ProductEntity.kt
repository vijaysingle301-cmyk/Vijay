package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey val id: String,
    val title: String,
    val category: String, // Electronics, Fashion, Mobiles, Home & Kitchen, Beauty, Grocery, Sports
    val sellingPrice: Double, // in ₹
    val originalPrice: Double, // in ₹
    val discountPercent: Int,
    val imageUrl: String,
    val rating: Float,
    val reviewCount: Int,
    val sellerId: String,
    val sellerName: String,
    val isVerifiedSeller: Boolean = true,
    val deliveryTag: String = "Delivery by Tomorrow", // e.g. "Delivery by Tomorrow", "Delivery in 2 Days"
    val isFreeDelivery: Boolean = true,
    val badge: String = "", // "Bestseller", "Hot Deal", "New Launch", "Flash Sale", ""
    val description: String,
    val specifications: String, // JSON or comma-separated specs
    val stockCount: Int = 50,
    val isApproved: Boolean = true, // Admin approval status
    val isFlashSale: Boolean = false,
    val isTrending: Boolean = false,
    val isRecommended: Boolean = true
) {
    val stockQuantity: Int get() = stockCount
}
