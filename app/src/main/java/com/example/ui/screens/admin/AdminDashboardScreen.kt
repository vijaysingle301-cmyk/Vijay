package com.example.ui.screens.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.CurrencyRupee
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.ui.theme.DiscountGreen
import com.example.ui.theme.PremiumGold
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.RoyalPurpleDark
import com.example.ui.viewmodel.AppMode
import com.example.ui.viewmodel.MarketplaceViewModel

@Composable
fun AdminDashboardScreen(
    viewModel: MarketplaceViewModel,
    modifier: Modifier = Modifier
) {
    val allProducts by viewModel.approvedProducts.collectAsState()
    val allSellers by viewModel.allSellers.collectAsState()
    val allOrders by viewModel.allOrders.collectAsState()
    val allCoupons by viewModel.allCoupons.collectAsState()

    var activeTab by remember { mutableStateOf(0) } // 0: Sellers, 1: Products, 2: Coupons, 3: Orders
    var showAddCouponModal by remember { mutableStateOf(false) }

    // Coupon form states
    var cCode by remember { mutableStateOf("") }
    var cDesc by remember { mutableStateOf("") }
    var cType by remember { mutableStateOf("PERCENTAGE") }
    var cValue by remember { mutableStateOf("") }
    var cMinOrder by remember { mutableStateOf("499") }

    val totalGMV = allOrders.sumOf { it.totalAmount }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Top Admin Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(RoyalPurpleDark)
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { viewModel.setAppMode(AppMode.CUSTOMER) }) {
                    Icon(imageVector = Icons.Filled.ArrowBack, contentDescription = "Exit Admin", tint = Color.White)
                }
                Spacer(modifier = Modifier.width(4.dp))
                Column {
                    Text(text = "KINGMART Admin Console", color = PremiumGold, fontSize = 16.sp, fontWeight = FontWeight.Black)
                    Text(text = "Multi-Vendor Marketplace Control Center", color = Color.White, fontSize = 10.sp)
                }
            }

            if (activeTab == 2) {
                Button(
                    onClick = { showAddCouponModal = true },
                    colors = ButtonDefaults.buttonColors(containerColor = PremiumGold, contentColor = RoyalPurpleDark),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.height(34.dp)
                ) {
                    Icon(imageVector = Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = "New Coupon", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // System Analytics Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AdminStatCard("Platform GMV", "₹${totalGMV.toInt()}", Icons.Filled.CurrencyRupee, DiscountGreen, Modifier.weight(1f))
            AdminStatCard("Total Orders", "${allOrders.size}", Icons.Filled.ShoppingBag, RoyalPurple, Modifier.weight(1f))
            AdminStatCard("Sellers", "${allSellers.size}", Icons.Filled.Storefront, PremiumGold, Modifier.weight(1f))
        }

        // Navigation Tabs
        TabRow(
            selectedTabIndex = activeTab,
            containerColor = Color.White,
            contentColor = RoyalPurple,
            indicator = { tabPositions ->
                TabRowDefaults.Indicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[activeTab]),
                    color = RoyalPurple
                )
            }
        ) {
            Tab(selected = activeTab == 0, onClick = { activeTab = 0 }) {
                Text(text = "Sellers (${allSellers.size})", modifier = Modifier.padding(10.dp), fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
            Tab(selected = activeTab == 1, onClick = { activeTab = 1 }) {
                Text(text = "Products (${allProducts.size})", modifier = Modifier.padding(10.dp), fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
            Tab(selected = activeTab == 2, onClick = { activeTab = 2 }) {
                Text(text = "Coupons (${allCoupons.size})", modifier = Modifier.padding(10.dp), fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
            Tab(selected = activeTab == 3, onClick = { activeTab = 3 }) {
                Text(text = "All Orders", modifier = Modifier.padding(10.dp), fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }

        when (activeTab) {
            0 -> {
                // Sellers Management
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(allSellers) { seller ->
                        Card(
                            shape = RoundedCornerShape(10.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(RoyalPurple.copy(alpha = 0.1f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(text = seller.storeName.take(1), fontWeight = FontWeight.Bold, fontSize = 18.sp, color = RoyalPurple)
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(text = seller.storeName, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                        if (seller.isVerified) {
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Icon(imageVector = Icons.Filled.Verified, contentDescription = "Verified", tint = PremiumGold, modifier = Modifier.size(14.dp))
                                        }
                                    }
                                    Text(text = "Email: ${seller.email} • GSTIN: ${seller.gstin}", fontSize = 11.sp, color = Color.Gray)
                                    Text(text = "Rating: ★ ${seller.rating} • ${seller.productsCount} Products Listed", fontSize = 11.sp, color = RoyalPurple)
                                }

                                Button(
                                    onClick = { viewModel.toggleSellerVerification(seller.id, !seller.isVerified) },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (seller.isVerified) Color(0xFFE2E8F0) else DiscountGreen,
                                        contentColor = if (seller.isVerified) Color.Black else Color.White
                                    ),
                                    modifier = Modifier.height(32.dp)
                                ) {
                                    Text(text = if (seller.isVerified) "Verified ✓" else "Approve", fontSize = 10.sp)
                                }
                            }
                        }
                    }
                }
            }

            1 -> {
                // Products Catalog Moderation
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(allProducts) { product ->
                        Card(
                            shape = RoundedCornerShape(10.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AsyncImage(
                                    model = ImageRequest.Builder(LocalContext.current)
                                        .data(product.imageUrl)
                                        .crossfade(true)
                                        .build(),
                                    contentDescription = product.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(60.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(text = product.title, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                                    Text(text = "Seller: ${product.sellerName} • Category: ${product.category}", fontSize = 10.sp, color = Color.Gray)
                                    Text(text = "₹${product.sellingPrice.toInt()} (MRP: ₹${product.originalPrice.toInt()})", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = RoyalPurple)
                                }

                                IconButton(onClick = { viewModel.deleteProduct(product.id) }) {
                                    Icon(imageVector = Icons.Filled.Delete, contentDescription = "Delete", tint = Color.Red, modifier = Modifier.size(20.dp))
                                }
                            }
                        }
                    }
                }
            }

            2 -> {
                // Coupons Manager
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(allCoupons) { coupon ->
                        Card(
                            shape = RoundedCornerShape(10.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(imageVector = Icons.Filled.ConfirmationNumber, contentDescription = null, tint = PremiumGold, modifier = Modifier.size(28.dp))
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(text = coupon.code, fontSize = 15.sp, fontWeight = FontWeight.Black, color = RoyalPurple)
                                    Text(text = coupon.discountDescription, fontSize = 11.sp, color = Color.DarkGray)
                                    Text(text = "Min Order: ₹${coupon.minOrderAmount.toInt()}", fontSize = 10.sp, color = Color.Gray)
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(DiscountGreen.copy(alpha = 0.15f))
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(text = "Active", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = DiscountGreen)
                                }
                            }
                        }
                    }
                }
            }

            3 -> {
                // System Orders Audit
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(allOrders) { order ->
                        Card(
                            shape = RoundedCornerShape(10.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(text = "ID: ${order.orderId}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = RoyalPurple)
                                    Text(text = "₹${order.totalAmount.toInt()}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = DiscountGreen)
                                }
                                Text(text = "Customer: ${order.customerName} (${order.customerPhone})", fontSize = 11.sp, color = Color.DarkGray)
                                Text(text = "Items: ${order.itemsSummary}", fontSize = 11.sp, color = Color.Gray)
                                Text(text = "Status: ${order.orderStatus} • Date: ${order.orderDate}", fontSize = 10.sp, color = RoyalPurple)
                            }
                        }
                    }
                }
            }
        }
    }

    // Add Coupon Modal Dialog
    if (showAddCouponModal) {
        AlertDialog(
            onDismissRequest = { showAddCouponModal = false },
            title = { Text(text = "Create Platform Promo Coupon", fontSize = 16.sp, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = cCode, onValueChange = { cCode = it }, label = { Text("Coupon Code (e.g. SUPER50)") })
                    OutlinedTextField(value = cDesc, onValueChange = { cDesc = it }, label = { Text("Description (e.g. Flat ₹50 OFF)") })
                    OutlinedTextField(value = cValue, onValueChange = { cValue = it }, label = { Text("Discount Amount or Percent") })
                    OutlinedTextField(value = cMinOrder, onValueChange = { cMinOrder = it }, label = { Text("Min Order Amount (₹)") })
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val valD = cValue.toDoubleOrNull() ?: 50.0
                        val minD = cMinOrder.toDoubleOrNull() ?: 499.0
                        viewModel.addCoupon(cCode.uppercase().ifBlank { "PROMO20" }, cDesc.ifBlank { "Special Offer" }, cType, valD, minD)
                        showAddCouponModal = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalPurple)
                ) {
                    Text(text = "Create Coupon")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddCouponModal = false }) {
                    Text(text = "Cancel")
                }
            }
        )
    }
}

@Composable
private fun AdminStatCard(title: String, value: String, icon: ImageVector, color: Color, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Icon(imageVector = icon, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = value, fontSize = 15.sp, fontWeight = FontWeight.Black, color = color)
            Text(text = title, fontSize = 10.sp, color = Color.Gray)
        }
    }
}
