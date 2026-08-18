package com.example.ui.screens.customer

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.ProductEntity
import com.example.data.local.SellerEntity
import com.example.ui.components.CategoryRow
import com.example.ui.components.FlashSaleSection
import com.example.ui.components.HeroBannerCarousel
import com.example.ui.components.KingMartFooter
import com.example.ui.components.ProductCard
import com.example.ui.components.WhyChooseKingMart
import com.example.ui.theme.DiscountGreen
import com.example.ui.theme.PremiumGold
import com.example.ui.theme.RoyalPurple
import com.example.ui.viewmodel.CustomerScreen
import com.example.ui.viewmodel.MarketplaceViewModel

@Composable
fun HomeScreen(
    viewModel: MarketplaceViewModel,
    modifier: Modifier = Modifier
) {
    val approvedProducts by viewModel.approvedProducts.collectAsState()
    val wishlistItems by viewModel.wishlistItems.collectAsState()
    val wishlistIds = wishlistItems.map { it.productId }.toSet()
    val sellers by viewModel.allSellers.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()

    // Real-time filtering of product repository as user types
    val filteredHomeProducts = remember(approvedProducts, searchQuery) {
        if (searchQuery.isBlank()) {
            emptyList()
        } else {
            val q = searchQuery.trim()
            approvedProducts.filter { product ->
                product.title.contains(q, ignoreCase = true) ||
                product.category.contains(q, ignoreCase = true) ||
                product.description.contains(q, ignoreCase = true) ||
                product.sellerName.contains(q, ignoreCase = true) ||
                product.badge.contains(q, ignoreCase = true)
            }
        }
    }

    val flashSaleProducts = approvedProducts.filter { it.isFlashSale }
    val trendingProducts = approvedProducts.filter { it.isTrending }
    val bestSellerProducts = approvedProducts.filter { it.badge.equals("Bestseller", ignoreCase = true) }
    val recommendedProducts = approvedProducts.filter { it.isRecommended }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // If searchQuery is active, show Real-time Filtered Results
        if (searchQuery.isNotBlank()) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.Search,
                                    contentDescription = null,
                                    tint = RoyalPurple,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Real-time Search Results",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = RoyalPurple
                                )
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Found ${filteredHomeProducts.size} matching items for \"$searchQuery\"",
                                fontSize = 12.sp,
                                color = Color.Gray
                            )
                        }

                        IconButton(onClick = { viewModel.updateSearchQuery("") }) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "Clear search",
                                tint = RoyalPurple
                            )
                        }
                    }
                }
            }

            if (filteredHomeProducts.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 24.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Filled.SearchOff,
                                contentDescription = null,
                                tint = Color.Gray,
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "No products found",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = RoyalPurple
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "No items match \"$searchQuery\". Try checking for typos or searching another term like headphones, watch, or audio.",
                                fontSize = 12.sp,
                                color = Color.Gray,
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(onClick = { viewModel.updateSearchQuery("") }) {
                                    Text("Clear Search", fontSize = 12.sp, color = RoyalPurple)
                                }
                                Button(
                                    onClick = {
                                        viewModel.setSelectedCategory("All")
                                        viewModel.navigateTo(CustomerScreen.EXPLORE)
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = RoyalPurple)
                                ) {
                                    Text("Explore All Catalog", fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
            } else {
                items(filteredHomeProducts.chunked(2)) { pair ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 5.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        pair.forEach { product ->
                            ProductCard(
                                product = product,
                                isWishlisted = wishlistIds.contains(product.id),
                                onProductClick = { viewModel.openProductDetails(it) },
                                onWishlistToggle = { id, isW -> viewModel.toggleWishlist(id, isW) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (pair.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        } else {
            // Default Homepage Content when searchQuery is empty
            // 1. Hero Banner Carousel
            item {
                HeroBannerCarousel(
                    onCategoryClick = { category ->
                        viewModel.setSelectedCategory(category)
                        viewModel.navigateTo(CustomerScreen.EXPLORE)
                    },
                    modifier = Modifier.padding(12.dp)
                )
            }

            // 2. Shop by Category
            item {
                CategoryRow(
                    selectedCategory = selectedCategory,
                    onCategorySelected = { category ->
                        viewModel.setSelectedCategory(category)
                        viewModel.navigateTo(CustomerScreen.EXPLORE)
                    }
                )
                Spacer(modifier = Modifier.height(10.dp))
            }

            // 3. Flash Sale
            item {
                FlashSaleSection(
                    products = if (flashSaleProducts.isNotEmpty()) flashSaleProducts else approvedProducts.take(4),
                    wishlistProductIds = wishlistIds,
                    onProductClick = { viewModel.openProductDetails(it) },
                    onWishlistToggle = { id, isW -> viewModel.toggleWishlist(id, isW) }
                )
                Spacer(modifier = Modifier.height(10.dp))
            }

            // 4. Trending Now
            item {
                SectionHeader(title = "Trending Now", onSeeAllClick = {
                    viewModel.setSelectedCategory("All")
                    viewModel.navigateTo(CustomerScreen.EXPLORE)
                })
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(if (trendingProducts.isNotEmpty()) trendingProducts else approvedProducts) { product ->
                        ProductCard(
                            product = product,
                            isWishlisted = wishlistIds.contains(product.id),
                            onProductClick = { viewModel.openProductDetails(it) },
                            onWishlistToggle = { id, isW -> viewModel.toggleWishlist(id, isW) },
                            modifier = Modifier.width(160.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            // 5. Best Sellers
            item {
                SectionHeader(title = "Best Sellers", onSeeAllClick = {
                    viewModel.setSelectedCategory("All")
                    viewModel.navigateTo(CustomerScreen.EXPLORE)
                })
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(if (bestSellerProducts.isNotEmpty()) bestSellerProducts else approvedProducts.take(5)) { product ->
                        ProductCard(
                            product = product,
                            isWishlisted = wishlistIds.contains(product.id),
                            onProductClick = { viewModel.openProductDetails(it) },
                            onWishlistToggle = { id, isW -> viewModel.toggleWishlist(id, isW) },
                            modifier = Modifier.width(160.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            // 6. Trusted Sellers
            item {
                TrustedSellersRow(sellers = sellers)
                Spacer(modifier = Modifier.height(16.dp))
            }

            // 7. Recommended for You (Grid)
            item {
                SectionHeader(title = "Recommended for You", onSeeAllClick = {
                    viewModel.setSelectedCategory("All")
                    viewModel.navigateTo(CustomerScreen.EXPLORE)
                })
            }

            items(recommendedProducts.chunked(2)) { pair ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 5.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    pair.forEach { product ->
                        ProductCard(
                            product = product,
                            isWishlisted = wishlistIds.contains(product.id),
                            onProductClick = { viewModel.openProductDetails(it) },
                            onWishlistToggle = { id, isW -> viewModel.toggleWishlist(id, isW) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (pair.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }

            // 8. Why Choose KINGMART
            item {
                Spacer(modifier = Modifier.height(10.dp))
                WhyChooseKingMart()
                Spacer(modifier = Modifier.height(10.dp))
            }

            // 9. Footer
            item {
                KingMartFooter(onNavigate = { viewModel.navigateTo(it) })
            }
        }
    }
}

@Composable
private fun SectionHeader(
    title: String,
    onSeeAllClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = RoyalPurple
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.clickable { onSeeAllClick() }
        ) {
            Text(
                text = "See All",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = PremiumGold
            )
            Spacer(modifier = Modifier.width(2.dp))
            Icon(
                imageVector = Icons.Filled.ArrowForward,
                contentDescription = null,
                tint = PremiumGold,
                modifier = Modifier.size(14.dp)
            )
        }
    }
}

@Composable
private fun TrustedSellersRow(sellers: List<SellerEntity>) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFFF1F5F9))
            .padding(vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Filled.Verified,
                contentDescription = null,
                tint = RoyalPurple,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "Trusted Verified Sellers",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = RoyalPurple
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        LazyRow(
            contentPadding = PaddingValues(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(sellers) { seller ->
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(RoyalPurple.copy(alpha = 0.1f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = seller.storeName.take(1),
                                color = RoyalPurple,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = seller.storeName,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                                Icon(
                                    imageVector = Icons.Filled.Verified,
                                    contentDescription = null,
                                    tint = PremiumGold,
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "★ ${seller.rating}",
                                    fontSize = 10.sp,
                                    color = PremiumGold,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = " • ${seller.productsCount} Products",
                                    fontSize = 10.sp,
                                    color = Color.Gray
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
