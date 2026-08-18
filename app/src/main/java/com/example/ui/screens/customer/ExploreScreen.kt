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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Sort
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.ProductCard
import com.example.ui.theme.DiscountGreen
import com.example.ui.theme.PremiumGold
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.StarYellow
import com.example.ui.viewmodel.MarketplaceViewModel
import com.example.ui.viewmodel.SortOption
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExploreScreen(
    viewModel: MarketplaceViewModel,
    modifier: Modifier = Modifier
) {
    val filteredProducts by viewModel.filteredProducts.collectAsState()
    val wishlistItems by viewModel.wishlistItems.collectAsState()
    val wishlistIds = wishlistItems.map { it.productId }.toSet()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()
    val minRatingFilter by viewModel.minRatingFilter.collectAsState()
    val sortOption by viewModel.sortOption.collectAsState()

    var showFilterSheet by remember { mutableStateOf(false) }
    var showSortDropdown by remember { mutableStateOf(false) }

    val sheetState = rememberModalBottomSheetState()
    val scope = rememberCoroutineScope()

    val categories = listOf("All", "Electronics", "Fashion", "Mobiles", "Home & Kitchen", "Beauty", "Grocery", "Sports")

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Search Results & Active Filter Header
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(vertical = 8.dp)
        ) {
            // Horizontal Filter Chips Bar
            LazyRow(
                contentPadding = PaddingValues(horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Filters Button Chip
                item {
                    OutlinedButton(
                        onClick = { showFilterSheet = true },
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier.height(34.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.FilterList,
                            contentDescription = "Filters",
                            tint = RoyalPurple,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = "Filters", fontSize = 11.sp, color = RoyalPurple, fontWeight = FontWeight.SemiBold)
                    }
                }

                // Price Sort Toggle Chip
                item {
                    val isPriceSorted = sortOption == SortOption.PRICE_LOW_TO_HIGH || sortOption == SortOption.PRICE_HIGH_TO_LOW
                    Box {
                        if (isPriceSorted) {
                            Button(
                                onClick = { showSortDropdown = true },
                                shape = RoundedCornerShape(20.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = RoyalPurple),
                                modifier = Modifier.height(34.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp)
                            ) {
                                Text(
                                    text = when (sortOption) {
                                        SortOption.PRICE_LOW_TO_HIGH -> "Price: Low to High"
                                        SortOption.PRICE_HIGH_TO_LOW -> "Price: High to Low"
                                        else -> "Price"
                                    },
                                    fontSize = 11.sp,
                                    color = Color.White,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        } else {
                            OutlinedButton(
                                onClick = { showSortDropdown = true },
                                shape = RoundedCornerShape(20.dp),
                                modifier = Modifier.height(34.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp)
                            ) {
                                Text(text = "Price: Low to High", fontSize = 11.sp, color = RoyalPurple, fontWeight = FontWeight.Medium)
                            }
                        }

                        DropdownMenu(
                            expanded = showSortDropdown,
                            onDismissRequest = { showSortDropdown = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Popular / Relevance", fontSize = 12.sp) },
                                onClick = {
                                    viewModel.setSortOption(SortOption.RELEVANCE)
                                    showSortDropdown = false
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Price: Low to High", fontSize = 12.sp) },
                                onClick = {
                                    viewModel.setSortOption(SortOption.PRICE_LOW_TO_HIGH)
                                    showSortDropdown = false
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Price: High to Low", fontSize = 12.sp) },
                                onClick = {
                                    viewModel.setSortOption(SortOption.PRICE_HIGH_TO_LOW)
                                    showSortDropdown = false
                                }
                            )
                        }
                    }
                }

                // Rating 4+ Filter Chip
                item {
                    val isRating4 = minRatingFilter >= 4.0f
                    if (isRating4) {
                        Button(
                            onClick = { viewModel.setMinRatingFilter(if (isRating4) 0f else 4.0f) },
                            shape = RoundedCornerShape(20.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = RoyalPurple),
                            modifier = Modifier.height(34.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp)
                        ) {
                            Text(text = "Rating 4+", fontSize = 11.sp, color = Color.White, fontWeight = FontWeight.SemiBold)
                        }
                    } else {
                        OutlinedButton(
                            onClick = { viewModel.setMinRatingFilter(4.0f) },
                            shape = RoundedCornerShape(20.dp),
                            modifier = Modifier.height(34.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp)
                        ) {
                            Text(text = "Rating 4+", fontSize = 11.sp, color = RoyalPurple, fontWeight = FontWeight.Medium)
                        }
                    }
                }

                // Categories Chips
                items(categories) { category ->
                    val isSelected = selectedCategory.equals(category, ignoreCase = true)
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(if (isSelected) RoyalPurple else Color(0xFFF1F5F9))
                            .clickable { viewModel.setSelectedCategory(category) }
                            .padding(horizontal = 12.dp, vertical = 7.dp)
                    ) {
                        Text(
                            text = category,
                            color = if (isSelected) PremiumGold else Color.DarkGray,
                            fontSize = 11.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Search Results Heading
            val queryText = if (searchQuery.isNotEmpty()) searchQuery else if (selectedCategory == "All") "Wireless Headphones" else selectedCategory
            
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Showing 12,450 results for ",
                    fontSize = 12.5.sp,
                    color = Color(0xFF475569),
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = "\"$queryText\"",
                    fontSize = 12.5.sp,
                    color = Color(0xFF0F172A),
                    fontWeight = FontWeight.Bold,
                    fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                )
            }
        }

        // Product Grid Listing
        if (filteredProducts.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "No products found",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Gray
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Try searching for a different keyword or category",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = {
                            viewModel.updateSearchQuery("")
                            viewModel.setSelectedCategory("All")
                            viewModel.setMinRatingFilter(0f)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalPurple)
                    ) {
                        Text(text = "Reset All Filters")
                    }
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filteredProducts.chunked(2)) { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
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

                // Load More Button
                item {
                    Spacer(modifier = Modifier.height(8.dp))
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        OutlinedButton(
                            onClick = { /* Simulated pagination */ },
                            shape = RoundedCornerShape(20.dp)
                        ) {
                            Text(text = "Load More Results", fontSize = 12.sp, color = RoyalPurple)
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }

    // Filter Bottom Sheet
    if (showFilterSheet) {
        ModalBottomSheet(
            onDismissRequest = { showFilterSheet = false },
            sheetState = sheetState
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                Text(
                    text = "Filter Products",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = RoyalPurple
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Rating Filter
                Text(
                    text = "Minimum Customer Rating",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(0f, 4.0f, 4.5f).forEach { rating ->
                        val isSelected = minRatingFilter == rating
                        Card(
                            onClick = { viewModel.setMinRatingFilter(rating) },
                            shape = RoundedCornerShape(8.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSelected) RoyalPurple else Color(0xFFF1F5F9)
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (rating == 0f) "All Ratings" else "$rating+",
                                    color = if (isSelected) PremiumGold else Color.DarkGray,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                if (rating > 0f) {
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Icon(
                                        imageVector = Icons.Filled.Star,
                                        contentDescription = null,
                                        tint = StarYellow,
                                        modifier = Modifier.size(12.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = {
                        scope.launch { sheetState.hide() }.invokeOnCompletion {
                            if (!sheetState.isVisible) showFilterSheet = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalPurple),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(text = "Apply Filters", color = Color.White)
                }
            }
        }
    }
}
