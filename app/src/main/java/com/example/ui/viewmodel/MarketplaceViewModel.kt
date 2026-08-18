package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.CartItemEntity
import com.example.data.local.CouponEntity
import com.example.data.local.OrderEntity
import com.example.data.local.ProductEntity
import com.example.data.local.ReviewEntity
import com.example.data.local.SellerEntity
import com.example.data.local.UserAddressEntity
import com.example.data.local.WalletTransaction
import com.example.data.local.WishlistItemEntity
import com.example.data.repository.MarketplaceRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

enum class AppMode {
    CUSTOMER, SELLER, ADMIN
}

enum class CustomerScreen {
    HOME, EXPLORE, CART, WISHLIST, PROFILE, PRODUCT_DETAILS, CHECKOUT, ORDER_SUCCESS, MY_ORDERS, TRACK_ORDER, HELP_SUPPORT, WALLET
}

enum class SortOption {
    RELEVANCE, PRICE_LOW_TO_HIGH, PRICE_HIGH_TO_LOW, RATING, NEWEST
}

data class CartItemWithProduct(
    val cartItem: CartItemEntity,
    val product: ProductEntity
)

class MarketplaceViewModel(private val repository: MarketplaceRepository) : ViewModel() {

    // App Navigation & State
    private val _currentMode = MutableStateFlow(AppMode.CUSTOMER)
    val currentMode: StateFlow<AppMode> = _currentMode.asStateFlow()

    private val _currentCustomerScreen = MutableStateFlow(CustomerScreen.HOME)
    val currentCustomerScreen: StateFlow<CustomerScreen> = _currentCustomerScreen.asStateFlow()

    private val _selectedProductId = MutableStateFlow<String?>(null)
    val selectedProductId: StateFlow<String?> = _selectedProductId.asStateFlow()

    private val _selectedOrderId = MutableStateFlow<String?>(null)
    val selectedOrderId: StateFlow<String?> = _selectedOrderId.asStateFlow()

    // Search and Filters
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow("All")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    private val _minRatingFilter = MutableStateFlow(0f)
    val minRatingFilter: StateFlow<Float> = _minRatingFilter.asStateFlow()

    private val _sortOption = MutableStateFlow(SortOption.RELEVANCE)
    val sortOption: StateFlow<SortOption> = _sortOption.asStateFlow()

    // Applied Coupon
    private val _appliedCoupon = MutableStateFlow<CouponEntity?>(null)
    val appliedCoupon: StateFlow<CouponEntity?> = _appliedCoupon.asStateFlow()

    private val _couponErrorMessage = MutableStateFlow<String?>(null)
    val couponErrorMessage: StateFlow<String?> = _couponErrorMessage.asStateFlow()

    // Last Placed Order for Order Success Screen
    private val _lastPlacedOrder = MutableStateFlow<OrderEntity?>(null)
    val lastPlacedOrder: StateFlow<OrderEntity?> = _lastPlacedOrder.asStateFlow()

    // KINGMART Wallet State
    private val _walletMainBalance = MutableStateFlow(850.0)
    val walletMainBalance: StateFlow<Double> = _walletMainBalance.asStateFlow()

    private val _walletCashbackBalance = MutableStateFlow(250.0)
    val walletCashbackBalance: StateFlow<Double> = _walletCashbackBalance.asStateFlow()

    private val _walletRefundBalance = MutableStateFlow(150.0)
    val walletRefundBalance: StateFlow<Double> = _walletRefundBalance.asStateFlow()

    private val _walletTransactions = MutableStateFlow<List<WalletTransaction>>(
        listOf(
            WalletTransaction(
                id = "w1",
                title = "Added to Wallet",
                subtitle = "Top Up via Google Pay UPI",
                amount = 500.0,
                isCredit = true,
                category = "Top Up",
                date = "10 Aug 2026, 10:30 AM",
                referenceId = "TXN982104"
            ),
            WalletTransaction(
                id = "w2",
                title = "VIP Member Cashback",
                subtitle = "Festive Season Bonus Reward",
                amount = 250.0,
                isCredit = true,
                category = "Cashback",
                date = "08 Aug 2026, 09:15 AM",
                referenceId = "CB882190"
            ),
            WalletTransaction(
                id = "w3",
                title = "Order Refund Credit",
                subtitle = "Refund for Order #KM-91024",
                amount = 150.0,
                isCredit = true,
                category = "Refund",
                date = "05 Aug 2026, 04:20 PM",
                referenceId = "RF332019"
            ),
            WalletTransaction(
                id = "w4",
                title = "Paid for Order #KM-8821",
                subtitle = "Elite Audio Headphones",
                amount = 350.0,
                isCredit = false,
                category = "Purchase",
                date = "02 Aug 2026, 02:10 PM",
                referenceId = "TXN552198"
            )
        )
    )
    val walletTransactions: StateFlow<List<WalletTransaction>> = _walletTransactions.asStateFlow()

    // Database Observables
    val allProducts: StateFlow<List<ProductEntity>> = repository.allProducts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val approvedProducts: StateFlow<List<ProductEntity>> = repository.approvedProducts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val wishlistItems: StateFlow<List<WishlistItemEntity>> = repository.wishlistItems
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val cartItems: StateFlow<List<CartItemEntity>> = repository.cartItems
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allOrders: StateFlow<List<OrderEntity>> = repository.allOrders
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allSellers: StateFlow<List<SellerEntity>> = repository.allSellers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeCoupons: StateFlow<List<CouponEntity>> = repository.activeCoupons
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allCoupons: StateFlow<List<CouponEntity>> = activeCoupons

    val savedAddresses: StateFlow<List<UserAddressEntity>> = repository.savedAddresses
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Filtered Products for Explore / Search
    val filteredProducts: StateFlow<List<ProductEntity>> = combine(
        approvedProducts,
        _searchQuery,
        _selectedCategory,
        _minRatingFilter,
        _sortOption
    ) { products, query, category, rating, sort ->
        var result = products.filter { product ->
            val matchesQuery = query.isEmpty() ||
                    product.title.contains(query, ignoreCase = true) ||
                    product.category.contains(query, ignoreCase = true) ||
                    product.description.contains(query, ignoreCase = true)
            val matchesCategory = category == "All" || product.category.equals(category, ignoreCase = true)
            val matchesRating = product.rating >= rating
            matchesQuery && matchesCategory && matchesRating
        }

        result = when (sort) {
            SortOption.RELEVANCE -> result
            SortOption.PRICE_LOW_TO_HIGH -> result.sortedBy { it.sellingPrice }
            SortOption.PRICE_HIGH_TO_LOW -> result.sortedByDescending { it.sellingPrice }
            SortOption.RATING -> result.sortedByDescending { it.rating }
            SortOption.NEWEST -> result.sortedByDescending { it.id }
        }

        result
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Cart Items Combined with Product details
    val cartWithProducts: StateFlow<List<CartItemWithProduct>> = combine(
        cartItems,
        allProducts
    ) { items, products ->
        val productMap = products.associateBy { it.id }
        items.mapNotNull { cartItem ->
            productMap[cartItem.productId]?.let { product ->
                CartItemWithProduct(cartItem = cartItem, product = product)
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun getReviewsForProduct(productId: String) = repository.getReviewsForProduct(productId)

    // Navigation & Mode Handlers
    fun setAppMode(mode: AppMode) {
        _currentMode.value = mode
    }

    fun navigateTo(screen: CustomerScreen) {
        _currentCustomerScreen.value = screen
    }

    fun openProductDetails(productId: String) {
        _selectedProductId.value = productId
        _currentCustomerScreen.value = CustomerScreen.PRODUCT_DETAILS
    }

    fun openOrderDetails(orderId: String) {
        _selectedOrderId.value = orderId
        _currentCustomerScreen.value = CustomerScreen.TRACK_ORDER
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setSelectedCategory(category: String) {
        _selectedCategory.value = category
    }

    fun setMinRatingFilter(rating: Float) {
        _minRatingFilter.value = rating
    }

    fun setSortOption(sort: SortOption) {
        _sortOption.value = sort
    }

    // Cart & Wishlist Actions
    fun addToCart(productId: String, quantity: Int = 1, variant: String = "Default") {
        viewModelScope.launch {
            repository.addToCart(productId, quantity, variant)
        }
    }

    fun updateCartQuantity(productId: String, quantity: Int) {
        viewModelScope.launch {
            repository.updateCartQuantity(productId, quantity)
        }
    }

    fun removeFromCart(productId: String) {
        viewModelScope.launch {
            repository.removeFromCart(productId)
        }
    }

    fun toggleWishlist(productId: String, currentlyWishlisted: Boolean) {
        viewModelScope.launch {
            repository.toggleWishlist(productId, currentlyWishlisted)
        }
    }

    // Coupon Action
    fun applyCoupon(code: String, orderSubtotal: Double) {
        viewModelScope.launch {
            repository.getCouponByCode(code.trim().uppercase()).collect { coupon ->
                if (coupon != null && coupon.isActive) {
                    if (orderSubtotal >= coupon.minOrderValue) {
                        _appliedCoupon.value = coupon
                        _couponErrorMessage.value = null
                    } else {
                        _couponErrorMessage.value = "Min order value for ${coupon.code} is ₹${coupon.minOrderValue.toInt()}"
                    }
                } else {
                    _couponErrorMessage.value = "Invalid or expired coupon code"
                }
            }
        }
    }

    fun removeCoupon() {
        _appliedCoupon.value = null
        _couponErrorMessage.value = null
    }

    // Wallet Actions
    fun addMoneyToWallet(amount: Double, paymentSource: String) {
        if (amount <= 0) return
        _walletMainBalance.value += amount

        val newTxn = WalletTransaction(
            id = "w_${System.currentTimeMillis()}",
            title = "Added Money to Wallet",
            subtitle = "Top Up via $paymentSource",
            amount = amount,
            isCredit = true,
            category = "Top Up",
            date = "Today, Just Now",
            referenceId = "TXN${(100000..999999).random()}"
        )
        _walletTransactions.value = listOf(newTxn) + _walletTransactions.value
    }

    fun claimCashbackReward(bonusAmount: Double, rewardTitle: String) {
        if (bonusAmount <= 0) return
        _walletCashbackBalance.value += bonusAmount

        val newTxn = WalletTransaction(
            id = "w_${System.currentTimeMillis()}",
            title = rewardTitle,
            subtitle = "Scratch Card Reward Credited",
            amount = bonusAmount,
            isCredit = true,
            category = "Cashback",
            date = "Today, Just Now",
            referenceId = "CB${(100000..999999).random()}"
        )
        _walletTransactions.value = listOf(newTxn) + _walletTransactions.value
    }

    fun payWithWallet(amount: Double, orderSummary: String): Boolean {
        var remainingToDeduct = amount

        // First deduct from main balance
        if (_walletMainBalance.value >= remainingToDeduct) {
            _walletMainBalance.value -= remainingToDeduct
            remainingToDeduct = 0.0
        } else {
            remainingToDeduct -= _walletMainBalance.value
            _walletMainBalance.value = 0.0
        }

        // Next deduct from refund balance
        if (remainingToDeduct > 0) {
            if (_walletRefundBalance.value >= remainingToDeduct) {
                _walletRefundBalance.value -= remainingToDeduct
                remainingToDeduct = 0.0
            } else {
                remainingToDeduct -= _walletRefundBalance.value
                _walletRefundBalance.value = 0.0
            }
        }

        // Next deduct from cashback balance
        if (remainingToDeduct > 0) {
            _walletCashbackBalance.value = (_walletCashbackBalance.value - remainingToDeduct).coerceAtLeast(0.0)
        }

        val newTxn = WalletTransaction(
            id = "w_${System.currentTimeMillis()}",
            title = "Paid using KINGMART Wallet",
            subtitle = if (orderSummary.length > 30) orderSummary.take(28) + "..." else orderSummary,
            amount = amount,
            isCredit = false,
            category = "Purchase",
            date = "Today, Just Now",
            referenceId = "TXN${(100000..999999).random()}"
        )
        _walletTransactions.value = listOf(newTxn) + _walletTransactions.value

        // Auto grant 5% instant cashback for using KINGMART Wallet!
        val cashbackBonus = (amount * 0.05).coerceAtLeast(15.0)
        _walletCashbackBalance.value += cashbackBonus
        val cashbackTxn = WalletTransaction(
            id = "w_cb_${System.currentTimeMillis()}",
            title = "5% Wallet Payment Cashback",
            subtitle = "Instant Bonus for Wallet Purchase",
            amount = cashbackBonus,
            isCredit = true,
            category = "Cashback",
            date = "Today, Just Now",
            referenceId = "CB${(100000..999999).random()}"
        )
        _walletTransactions.value = listOf(cashbackTxn) + _walletTransactions.value

        return true
    }

    // Place Order Action
    fun placeOrder(
        customerName: String,
        customerPhone: String,
        deliveryAddress: String,
        paymentMethod: String,
        subtotal: Double
    ) {
        viewModelScope.launch {
            val cartList = cartWithProducts.value
            if (cartList.isEmpty()) return@launch

            val itemsSummary = cartList.joinToString(", ") { "${it.product.title} x ${it.cartItem.quantity}" }
            val discount = calculateDiscount(subtotal)
            val deliveryFee = if (subtotal >= 499) 0.0 else 49.0
            val totalAmount = subtotal - discount + deliveryFee

            if (paymentMethod.contains("Wallet", ignoreCase = true)) {
                payWithWallet(totalAmount, itemsSummary)
            }

            val order = OrderEntity(
                orderId = "KM-${(10000..99999).random()}",
                customerName = customerName,
                customerPhone = customerPhone,
                deliveryAddress = deliveryAddress,
                itemsSummary = itemsSummary,
                totalAmount = totalAmount,
                paymentMethod = paymentMethod,
                paymentStatus = "PAID",
                orderStatus = "Order Placed",
                trackingNumber = "KMTRK${UUID.randomUUID().toString().take(8).uppercase()}",
                createdAt = System.currentTimeMillis()
            )

            repository.placeOrder(order)
            _lastPlacedOrder.value = order
            _appliedCoupon.value = null
            _currentCustomerScreen.value = CustomerScreen.ORDER_SUCCESS
        }
    }

    fun calculateDiscount(subtotal: Double): Double {
        val coupon = _appliedCoupon.value ?: return 0.0
        return if (coupon.discountType == "PERCENTAGE") {
            val disc = (subtotal * coupon.discountValue) / 100.0
            disc.coerceAtMost(coupon.maxDiscount)
        } else {
            coupon.discountValue.coerceAtMost(subtotal)
        }
    }

    // Seller Dashboard Actions
    fun addNewProduct(
        title: String,
        category: String,
        sellingPrice: Double,
        originalPrice: Double,
        description: String,
        imageUrl: String,
        stock: Int
    ) {
        viewModelScope.launch {
            val discountPercent = (((originalPrice - sellingPrice) / originalPrice) * 100).toInt().coerceAtLeast(0)
            val newProd = ProductEntity(
                id = "p_${System.currentTimeMillis()}",
                title = title,
                category = category,
                sellingPrice = sellingPrice,
                originalPrice = originalPrice,
                discountPercent = discountPercent,
                imageUrl = if (imageUrl.isBlank()) "https://images.unsplash.com/photo-1505740420928-5e560c06d30e" else imageUrl,
                rating = 4.5f,
                reviewCount = 1,
                sellerId = "seller_101",
                sellerName = "Elite Audio Tech",
                description = description,
                specifications = "Original Manufacturer Warranty",
                stockCount = stock,
                isApproved = true
            )
            repository.addProduct(newProd)
        }
    }

    fun deleteProduct(productId: String) {
        viewModelScope.launch {
            repository.deleteProduct(productId)
        }
    }

    // Admin Dashboard Actions
    fun toggleProductApproval(productId: String, currentStatus: Boolean) {
        viewModelScope.launch {
            repository.setProductApproval(productId, !currentStatus)
        }
    }

    fun toggleSellerVerification(sellerId: String, currentStatus: Boolean) {
        viewModelScope.launch {
            repository.setSellerApproval(sellerId, !currentStatus)
        }
    }

    fun addCoupon(code: String, description: String, discountType: String, discountValue: Double, minOrderValue: Double) {
        viewModelScope.launch {
            val newCoupon = CouponEntity(
                code = code,
                discountDescription = description,
                discountType = discountType,
                discountValue = discountValue,
                minOrderValue = minOrderValue
            )
            repository.addCoupon(newCoupon)
        }
    }

    fun updateOrderStatus(orderId: String, newStatus: String) {
        viewModelScope.launch {
            repository.updateOrderStatus(orderId, newStatus)
        }
    }

    fun addNewAddress(name: String, phone: String, pincode: String, houseNo: String, street: String, city: String, state: String) {
        viewModelScope.launch {
            val newAddress = UserAddressEntity(
                id = "addr_${System.currentTimeMillis()}",
                name = name,
                mobile = phone,
                pincode = pincode,
                houseNo = houseNo,
                streetArea = street,
                city = city,
                state = state,
                isDefault = false
            )
            repository.addAddress(newAddress)
        }
    }

    fun addReview(productId: String, userName: String, rating: Float, comment: String) {
        viewModelScope.launch {
            val review = ReviewEntity(
                productId = productId,
                userName = userName,
                rating = rating,
                comment = comment,
                date = "Today"
            )
            repository.addReview(review)
        }
    }
}

class MarketplaceViewModelFactory(private val repository: MarketplaceRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MarketplaceViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return MarketplaceViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
