package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cart_items")
data class CartItemEntity(
    @PrimaryKey val productId: String,
    val quantity: Int = 1,
    val selectedVariant: String = "Default",
    val addedAt: Long = System.currentTimeMillis()
)
