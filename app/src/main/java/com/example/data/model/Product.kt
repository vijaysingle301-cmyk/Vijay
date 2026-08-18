package com.example.data.model

data class Product(
    val id: String,
    val title: String,
    val category: String,
    val sellingPrice: Double,
    val originalPrice: Double,
    val discountPercent: Int = if (originalPrice > 0) (((originalPrice - sellingPrice) / originalPrice) * 100).toInt().coerceAtLeast(0) else 0,
    val imageUrl: String,
    val rating: Float = 4.5f,
    val reviewCount: Int = 120,
    val sellerId: String = "seller_1",
    val sellerName: String = "KingMart Official",
    val isVerifiedSeller: Boolean = true,
    val deliveryTag: String = "Delivery by Tomorrow",
    val isFreeDelivery: Boolean = true,
    val badge: String = "",
    val description: String = "",
    val specifications: String = "",
    val stockCount: Int = 50,
    val isApproved: Boolean = true,
    val isFlashSale: Boolean = false,
    val isTrending: Boolean = false,
    val isRecommended: Boolean = true
)

data class ProductCategory(
    val id: String,
    val name: String,
    val iconResName: String = "",
    val imageUrl: String = "",
    val itemQuantity: Int = 0
)

data class ShoppingCartItem(
    val product: Product,
    val quantity: Int = 1,
    val selectedVariant: String = "Standard"
) {
    val totalPrice: Double get() = product.sellingPrice * quantity
}
