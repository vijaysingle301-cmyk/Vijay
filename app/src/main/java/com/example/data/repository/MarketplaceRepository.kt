package com.example.data.repository

import com.example.data.local.CartItemEntity
import com.example.data.local.CouponEntity
import com.example.data.local.MarketplaceDao
import com.example.data.local.OrderEntity
import com.example.data.local.ProductEntity
import com.example.data.local.ReviewEntity
import com.example.data.local.SellerEntity
import com.example.data.local.UserAddressEntity
import com.example.data.local.WishlistItemEntity
import kotlinx.coroutines.flow.Flow

class MarketplaceRepository(private val dao: MarketplaceDao) {

    // --- PRODUCTS ---
    val allProducts: Flow<List<ProductEntity>> = dao.getAllProducts()
    val approvedProducts: Flow<List<ProductEntity>> = dao.getApprovedProducts()

    fun getProductById(id: String): Flow<ProductEntity?> = dao.getProductById(id)

    fun getProductsBySeller(sellerId: String): Flow<List<ProductEntity>> = dao.getProductsBySeller(sellerId)

    suspend fun addProduct(product: ProductEntity) = dao.insertProduct(product)

    suspend fun updateProduct(product: ProductEntity) = dao.updateProduct(product)

    suspend fun deleteProduct(id: String) = dao.deleteProductById(id)

    suspend fun setProductApproval(id: String, isApproved: Boolean) = dao.updateProductApproval(id, isApproved)

    // --- CART ---
    val cartItems: Flow<List<CartItemEntity>> = dao.getCartItems()

    suspend fun addToCart(productId: String, quantity: Int = 1, variant: String = "Default") {
        dao.insertCartItem(CartItemEntity(productId = productId, quantity = quantity, selectedVariant = variant))
    }

    suspend fun updateCartQuantity(productId: String, quantity: Int) {
        if (quantity <= 0) {
            dao.deleteCartItem(productId)
        } else {
            dao.updateCartQuantity(productId, quantity)
        }
    }

    suspend fun removeFromCart(productId: String) = dao.deleteCartItem(productId)

    suspend fun clearCart() = dao.clearCart()

    // --- WISHLIST ---
    val wishlistItems: Flow<List<WishlistItemEntity>> = dao.getWishlistItems()

    suspend fun toggleWishlist(productId: String, currentlyWishlisted: Boolean) {
        if (currentlyWishlisted) {
            dao.deleteWishlistItem(productId)
        } else {
            dao.insertWishlistItem(WishlistItemEntity(productId = productId))
        }
    }

    // --- ORDERS ---
    val allOrders: Flow<List<OrderEntity>> = dao.getAllOrders()

    fun getOrderById(orderId: String): Flow<OrderEntity?> = dao.getOrderById(orderId)

    suspend fun placeOrder(order: OrderEntity) {
        dao.insertOrder(order)
        dao.clearCart()
    }

    suspend fun updateOrderStatus(orderId: String, status: String) = dao.updateOrderStatus(orderId, status)

    // --- SELLERS ---
    val allSellers: Flow<List<SellerEntity>> = dao.getAllSellers()

    suspend fun registerSeller(seller: SellerEntity) = dao.insertSeller(seller)

    suspend fun setSellerApproval(sellerId: String, isApproved: Boolean) = dao.updateSellerApproval(sellerId, isApproved)

    // --- COUPONS ---
    val activeCoupons: Flow<List<CouponEntity>> = dao.getAllCoupons()

    fun getCouponByCode(code: String): Flow<CouponEntity?> = dao.getCouponByCode(code)

    suspend fun addCoupon(coupon: CouponEntity) = dao.insertCoupon(coupon)

    // --- REVIEWS ---
    fun getReviewsForProduct(productId: String): Flow<List<ReviewEntity>> = dao.getReviewsForProduct(productId)

    suspend fun addReview(review: ReviewEntity) = dao.insertReview(review)

    // --- ADDRESSES ---
    val savedAddresses: Flow<List<UserAddressEntity>> = dao.getAllAddresses()

    suspend fun addAddress(address: UserAddressEntity) = dao.insertAddress(address)

    suspend fun deleteAddress(id: String) = dao.deleteAddress(id)
}
