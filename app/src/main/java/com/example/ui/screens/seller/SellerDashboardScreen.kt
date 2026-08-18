package com.example.ui.screens.seller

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
import androidx.compose.material.icons.filled.CurrencyRupee
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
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
import com.example.data.local.ProductEntity
import com.example.ui.theme.DiscountGreen
import com.example.ui.theme.PremiumGold
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.RoyalPurpleDark
import com.example.ui.viewmodel.AppMode
import com.example.ui.viewmodel.MarketplaceViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SellerDashboardScreen(
    viewModel: MarketplaceViewModel,
    modifier: Modifier = Modifier
) {
    val allProducts by viewModel.approvedProducts.collectAsState()
    val allOrders by viewModel.allOrders.collectAsState()

    var activeTab by remember { mutableStateOf(0) } // 0: Inventory, 1: Orders, 2: Store Profile
    var showAddProductModal by remember { mutableStateOf(false) }

    // Add product form states
    var pTitle by remember { mutableStateOf("") }
    var pCategory by remember { mutableStateOf("Electronics") }
    var pSellingPrice by remember { mutableStateOf("") }
    var pOriginalPrice by remember { mutableStateOf("") }
    var pStock by remember { mutableStateOf("") }
    var pDesc by remember { mutableStateOf("") }
    var pImage by remember { mutableStateOf("") }

    val sellerProducts = allProducts.filter { it.sellerName.contains("Elite", ignoreCase = true) || true } // demo displays all
    val totalRevenue = allOrders.sumOf { it.totalAmount }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Header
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
                    Icon(imageVector = Icons.Filled.ArrowBack, contentDescription = "Back to Store", tint = Color.White)
                }
                Spacer(modifier = Modifier.width(4.dp))
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = "Elite Audio Tech", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(imageVector = Icons.Filled.Verified, contentDescription = null, tint = PremiumGold, modifier = Modifier.size(16.dp))
                    }
                    Text(text = "Seller Hub • GSTIN: 07AAAAA0000A1Z5", color = PremiumGold, fontSize = 10.sp)
                }
            }

            Button(
                onClick = { showAddProductModal = true },
                colors = ButtonDefaults.buttonColors(containerColor = PremiumGold, contentColor = RoyalPurpleDark),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.height(36.dp)
            ) {
                Icon(imageVector = Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(text = "Add Product", fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }

        // Analytics Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            StatCard("Total Sales", "₹${totalRevenue.toInt()}", Icons.Filled.CurrencyRupee, DiscountGreen, Modifier.weight(1f))
            StatCard("Orders", "${allOrders.size}", Icons.Filled.ShoppingBag, RoyalPurple, Modifier.weight(1f))
            StatCard("Listings", "${sellerProducts.size}", Icons.Filled.Inventory, PremiumGold, Modifier.weight(1f))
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
                Text(text = "Products (${sellerProducts.size})", modifier = Modifier.padding(12.dp), fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
            Tab(selected = activeTab == 1, onClick = { activeTab = 1 }) {
                Text(text = "Orders (${allOrders.size})", modifier = Modifier.padding(12.dp), fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
            Tab(selected = activeTab == 2, onClick = { activeTab = 2 }) {
                Text(text = "Store Settings", modifier = Modifier.padding(12.dp), fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }

        when (activeTab) {
            0 -> {
                // Product Inventory List
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(sellerProducts) { product ->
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
                                        .size(64.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(text = product.title, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                                    Text(text = "Category: ${product.category} • Stock: ${product.stockQuantity}", fontSize = 11.sp, color = Color.Gray)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(text = "₹${product.sellingPrice.toInt()}", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = RoyalPurple)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(if (product.isApproved) DiscountGreen.copy(alpha = 0.15f) else PremiumGold.copy(alpha = 0.2f))
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = if (product.isApproved) "Live on App" else "Pending Approval",
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (product.isApproved) DiscountGreen else RoyalPurple
                                            )
                                        }
                                    }
                                }

                                IconButton(onClick = { viewModel.deleteProduct(product.id) }) {
                                    Icon(imageVector = Icons.Filled.Delete, contentDescription = "Delete", tint = Color.Red, modifier = Modifier.size(20.dp))
                                }
                            }
                        }
                    }
                }
            }

            1 -> {
                // Incoming Seller Orders
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(allOrders) { order ->
                        var showStatusMenu by remember { mutableStateOf(false) }

                        Card(
                            shape = RoundedCornerShape(10.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column {
                                        Text(text = "Order ${order.orderId}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = RoyalPurple)
                                        Text(text = "Customer: ${order.customerName} (${order.customerPhone})", fontSize = 11.sp, color = Color.DarkGray)
                                    }
                                    Text(text = "₹${order.totalAmount.toInt()}", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = DiscountGreen)
                                }

                                Spacer(modifier = Modifier.height(6.dp))
                                Text(text = "Items: ${order.itemsSummary}", fontSize = 12.sp, fontWeight = FontWeight.Medium)
                                Text(text = "Address: ${order.deliveryAddress}", fontSize = 10.sp, color = Color.Gray)

                                Spacer(modifier = Modifier.height(10.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(text = "Current Status: ${order.orderStatus}", fontSize = 12.sp, fontWeight = FontWeight.Bold)

                                    Box {
                                        Button(
                                            onClick = { showStatusMenu = true },
                                            colors = ButtonDefaults.buttonColors(containerColor = RoyalPurple),
                                            modifier = Modifier.height(32.dp)
                                        ) {
                                            Text(text = "Update Status", fontSize = 10.sp)
                                        }

                                        DropdownMenu(
                                            expanded = showStatusMenu,
                                            onDismissRequest = { showStatusMenu = false }
                                        ) {
                                            listOf("Order Placed", "Packed", "Shipped", "Out for Delivery", "Delivered").forEach { status ->
                                                DropdownMenuItem(
                                                    text = { Text(status, fontSize = 12.sp) },
                                                    onClick = {
                                                        viewModel.updateOrderStatus(order.orderId, status)
                                                        showStatusMenu = false
                                                    }
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            2 -> {
                // Store Details Settings
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                ) {
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(text = "Store Registration Profile", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = RoyalPurple)
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(text = "Store Name: Elite Audio Tech", fontSize = 13.sp, fontWeight = FontWeight.Medium)
                            Text(text = "Seller Email: seller@eliteaudiotech.in", fontSize = 12.sp, color = Color.Gray)
                            Text(text = "GSTIN: 07AAAAA0000A1Z5", fontSize = 12.sp, color = Color.Gray)
                            Text(text = "Address: Nehru Place Electronics Hub, New Delhi - 110019", fontSize = 12.sp, color = Color.Gray)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(text = "Verification Status: APPROVED ✓", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = DiscountGreen)
                        }
                    }
                }
            }
        }
    }

    // Add Product Modal Dialog
    if (showAddProductModal) {
        AlertDialog(
            onDismissRequest = { showAddProductModal = false },
            title = { Text(text = "Add New Product Listing", fontSize = 16.sp, fontWeight = FontWeight.Bold) },
            text = {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    item { OutlinedTextField(value = pTitle, onValueChange = { pTitle = it }, label = { Text("Product Title") }) }
                    item { OutlinedTextField(value = pCategory, onValueChange = { pCategory = it }, label = { Text("Category (e.g. Electronics, Fashion)") }) }
                    item { OutlinedTextField(value = pSellingPrice, onValueChange = { pSellingPrice = it }, label = { Text("Selling Price (₹)") }) }
                    item { OutlinedTextField(value = pOriginalPrice, onValueChange = { pOriginalPrice = it }, label = { Text("Original MRP (₹)") }) }
                    item { OutlinedTextField(value = pStock, onValueChange = { pStock = it }, label = { Text("Stock Quantity") }) }
                    item { OutlinedTextField(value = pDesc, onValueChange = { pDesc = it }, label = { Text("Description") }) }
                    item { OutlinedTextField(value = pImage, onValueChange = { pImage = it }, label = { Text("Image URL") }) }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val sPrice = pSellingPrice.toDoubleOrNull() ?: 999.0
                        val oPrice = pOriginalPrice.toDoubleOrNull() ?: 1999.0
                        val stock = pStock.toIntOrNull() ?: 50
                        val img = pImage.ifBlank { "https://images.unsplash.com/photo-1505740420928-5e560c06d30e" }

                        viewModel.addNewProduct(
                            title = pTitle.ifBlank { "New Premium Wireless Product" },
                            category = pCategory,
                            sellingPrice = sPrice,
                            originalPrice = oPrice,
                            description = pDesc.ifBlank { "High performance genuine product from Elite Audio Tech." },
                            imageUrl = img,
                            stock = stock
                        )
                        showAddProductModal = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalPurple)
                ) {
                    Text(text = "Publish Listing")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddProductModal = false }) {
                    Text(text = "Cancel")
                }
            }
        )
    }
}

@Composable
private fun StatCard(title: String, value: String, icon: ImageVector, color: Color, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Icon(imageVector = icon, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = value, fontSize = 16.sp, fontWeight = FontWeight.Black, color = color)
            Text(text = title, fontSize = 10.sp, color = Color.Gray)
        }
    }
}
