package com.example.data.repository

import com.example.data.model.Product
import com.example.data.model.ProductCategory
import com.example.data.model.ShoppingCartItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class MockMarketplaceRepository {

    private val _categories = MutableStateFlow(
        listOf(
            ProductCategory("cat_1", "Electronics", imageUrl = "https://images.unsplash.com/photo-1505740420928-5e560c06d30e?w=500", itemQuantity = 1250),
            ProductCategory("cat_2", "Fashion", imageUrl = "https://images.unsplash.com/photo-1523381210434-271e8be1f52b?w=500", itemQuantity = 3400),
            ProductCategory("cat_3", "Mobiles", imageUrl = "https://images.unsplash.com/photo-1511707171634-5f897ff02aa9?w=500", itemQuantity = 890),
            ProductCategory("cat_4", "Home & Kitchen", imageUrl = "https://images.unsplash.com/photo-1556911220-e15b29be8c8f?w=500", itemQuantity = 2100),
            ProductCategory("cat_5", "Beauty", imageUrl = "https://images.unsplash.com/photo-1522337360788-8b13dee7a37e?w=500", itemQuantity = 1500),
            ProductCategory("cat_6", "Grocery", imageUrl = "https://images.unsplash.com/photo-1542838132-92c53300491e?w=500", itemQuantity = 4200),
            ProductCategory("cat_7", "Sports", imageUrl = "https://images.unsplash.com/photo-1517649763962-0c623266ddc0?w=500", itemQuantity = 950)
        )
    )
    val categories: StateFlow<List<ProductCategory>> = _categories.asStateFlow()

    private val _products = MutableStateFlow(
        listOf(
            Product(
                id = "p1",
                title = "Elite Audio X1 Pro Noise Cancelling Wireless Headphones",
                category = "Electronics",
                sellingPrice = 1299.0,
                originalPrice = 4499.0,
                imageUrl = "https://images.unsplash.com/photo-1505740420928-5e560c06d30e?w=600",
                rating = 4.7f,
                reviewCount = 1240,
                badge = "70% OFF",
                isFlashSale = true,
                isRecommended = true,
                description = "Experience premium active noise cancellation with 40-hour battery life and immersive bass."
            ),
            Product(
                id = "p2",
                title = "SonicPod Ultra Lightweight Wireless Earbuds with ANC",
                category = "Electronics",
                sellingPrice = 849.0,
                originalPrice = 1599.0,
                imageUrl = "https://images.unsplash.com/photo-1590658268037-6bf12165a8df?w=600",
                rating = 4.5f,
                reviewCount = 856,
                badge = "Hot Deal",
                isTrending = true,
                deliveryTag = "Delivery in 2 Days",
                description = "Ultra compact charging case, quad mics for clear HD calling, IPX5 splash resistant."
            ),
            Product(
                id = "p3",
                title = "StudioMaster Pro Over-Ear Studio Headphones",
                category = "Electronics",
                sellingPrice = 2490.0,
                originalPrice = 5999.0,
                imageUrl = "https://images.unsplash.com/photo-1484704849700-f032a568e944?w=600",
                rating = 4.8f,
                reviewCount = 4200,
                badge = "Bestseller",
                isRecommended = true,
                description = "Professional reference studio sound with ultra soft memory foam ear cushions."
            ),
            Product(
                id = "p4",
                title = "MiniGo Portable IPX7 Waterproof Bluetooth Speaker",
                category = "Electronics",
                sellingPrice = 699.0,
                originalPrice = 1299.0,
                imageUrl = "https://images.unsplash.com/photo-1608043152269-423dbba4e7e1?w=600",
                rating = 4.4f,
                reviewCount = 1800,
                badge = "Trending",
                isTrending = true,
                description = "12W loud stereo output with deep bass boost, 15 hours playback, IPX7 waterproof rating."
            ),
            Product(
                id = "p5",
                title = "SmartSync Gen 4 Health & Fitness Tracker Watch",
                category = "Electronics",
                sellingPrice = 3499.0,
                originalPrice = 6999.0,
                imageUrl = "https://images.unsplash.com/photo-1523275335684-37898b6baf30?w=600",
                rating = 4.6f,
                reviewCount = 212,
                badge = "New Launch",
                isRecommended = true,
                description = "AMOLED screen, continuous SpO2 monitoring, 100+ sports modes, Bluetooth calling."
            ),
            Product(
                id = "p6",
                title = "Titan Gamer X Pro RGB Wireless Mouse",
                category = "Electronics",
                sellingPrice = 1999.0,
                originalPrice = 2499.0,
                imageUrl = "https://images.unsplash.com/photo-1527864550417-7fd91fc51a46?w=600",
                rating = 4.9f,
                reviewCount = 512,
                badge = "Top Rated",
                isTrending = true,
                description = "16,000 DPI optical sensor, custom RGB lighting, ergonomic grip for long sessions."
            )
        )
    )
    val products: StateFlow<List<Product>> = _products.asStateFlow()

    private val _cartItems = MutableStateFlow<List<ShoppingCartItem>>(emptyList())
    val cartItems: StateFlow<List<ShoppingCartItem>> = _cartItems.asStateFlow()

    private val _wishlistProductIds = MutableStateFlow<Set<String>>(emptySet())
    val wishlistProductIds: StateFlow<Set<String>> = _wishlistProductIds.asStateFlow()

    fun addToCart(product: Product, quantity: Int = 1) {
        val current = _cartItems.value.toMutableList()
        val existingIndex = current.indexOfFirst { it.product.id == product.id }
        if (existingIndex >= 0) {
            val oldItem = current[existingIndex]
            current[existingIndex] = oldItem.copy(quantity = oldItem.quantity + quantity)
        } else {
            current.add(ShoppingCartItem(product = product, quantity = quantity))
        }
        _cartItems.value = current
    }

    fun updateCartQuantity(productId: String, quantity: Int) {
        if (quantity <= 0) {
            removeFromCart(productId)
        } else {
            _cartItems.value = _cartItems.value.map {
                if (it.product.id == productId) it.copy(quantity = quantity) else it
            }
        }
    }

    fun removeFromCart(productId: String) {
        _cartItems.value = _cartItems.value.filter { it.product.id != productId }
    }

    fun toggleWishlist(productId: String) {
        val current = _wishlistProductIds.value.toMutableSet()
        if (current.contains(productId)) {
            current.remove(productId)
        } else {
            current.add(productId)
        }
        _wishlistProductIds.value = current
    }
}
