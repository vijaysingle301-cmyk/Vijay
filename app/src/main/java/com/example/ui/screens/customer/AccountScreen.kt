package com.example.ui.screens.customer

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.HelpCenter
import androidx.compose.material.icons.filled.ListAlt
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Support
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AccentPink
import com.example.ui.theme.DiscountGreen
import com.example.ui.theme.PremiumGold
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.RoyalPurpleDark
import com.example.ui.viewmodel.AppMode
import com.example.ui.viewmodel.CustomerScreen
import com.example.ui.viewmodel.MarketplaceViewModel

@Composable
fun AccountScreen(
    viewModel: MarketplaceViewModel,
    modifier: Modifier = Modifier
) {
    val allOrders by viewModel.allOrders.collectAsState()
    val wishlistItems by viewModel.wishlistItems.collectAsState()
    val walletMain by viewModel.walletMainBalance.collectAsState()
    val walletCashback by viewModel.walletCashbackBalance.collectAsState()
    val walletRefund by viewModel.walletRefundBalance.collectAsState()
    val totalWalletBalance = walletMain + walletCashback + walletRefund

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Profile Header Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = RoyalPurpleDark)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(PremiumGold),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "R",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Black,
                            color = RoyalPurpleDark
                        )
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Rahul Gupta",
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "+91 98765 12345 • rahul@kingmart.in",
                            color = Color.LightGray,
                            fontSize = 11.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(PremiumGold.copy(alpha = 0.2f))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "KINGMART VIP Member",
                                color = PremiumGold,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // KINGMART Wallet VIP Banner Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 2.dp)
                    .clickable { viewModel.navigateTo(CustomerScreen.WALLET) },
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, RoyalPurple.copy(alpha = 0.2f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(RoyalPurple.copy(alpha = 0.1f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AccountBalanceWallet,
                                contentDescription = null,
                                tint = RoyalPurple,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "KINGMART Wallet",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = RoyalPurple
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(DiscountGreen.copy(alpha = 0.15f))
                                        .padding(horizontal = 6.dp, vertical = 1.dp)
                                ) {
                                    Text(
                                        text = "Active",
                                        color = DiscountGreen,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            Text(
                                text = "Instant checkout & 5% cashback rewards",
                                fontSize = 10.5.sp,
                                color = Color.Gray
                            )
                        }
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "₹" + "%.2f".format(totalWalletBalance),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Black,
                            color = DiscountGreen
                        )
                        Text(
                            text = "Top Up >",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = RoyalPurple
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
        }

        // Quick Dashboard Actions Grid
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickCard(
                    title = "My Orders (${allOrders.size})",
                    icon = Icons.Filled.ListAlt,
                    onClick = { viewModel.navigateTo(CustomerScreen.MY_ORDERS) },
                    modifier = Modifier.weight(1f)
                )
                QuickCard(
                    title = "Wishlist (${wishlistItems.size})",
                    icon = Icons.Filled.Favorite,
                    onClick = { viewModel.navigateTo(CustomerScreen.WISHLIST) },
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
        }

        // Role Switch Banners (Seller & Admin Portal Access)
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = PremiumGold.copy(alpha = 0.15f))
            ) {
                Row(
                    modifier = Modifier
                        .padding(12.dp)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Filled.Storefront, contentDescription = null, tint = RoyalPurple, modifier = Modifier.size(24.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(text = "Become a KINGMART Seller", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = RoyalPurple)
                            Text(text = "Manage products, orders & sales analytics", fontSize = 10.sp, color = Color.DarkGray)
                        }
                    }

                    Button(
                        onClick = { viewModel.setAppMode(AppMode.SELLER) },
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalPurple, contentColor = Color.White),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.height(34.dp)
                    ) {
                        Text(text = "Open Dashboard", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Account Links List
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column {
                    AccountOptionRow("KINGMART Wallet & Cashbacks", Icons.Filled.AccountBalanceWallet) {
                        viewModel.navigateTo(CustomerScreen.WALLET)
                    }
                    Divider(color = Color(0xFFF1F5F9))

                    AccountOptionRow("All Orders & Purchase History", Icons.Filled.ListAlt) {
                        viewModel.navigateTo(CustomerScreen.MY_ORDERS)
                    }
                    Divider(color = Color(0xFFF1F5F9))

                    AccountOptionRow("Track Active Orders", Icons.Filled.TrackChanges) {
                        allOrders.firstOrNull()?.let { viewModel.openOrderDetails(it.orderId) } ?: viewModel.navigateTo(CustomerScreen.MY_ORDERS)
                    }
                    Divider(color = Color(0xFFF1F5F9))

                    AccountOptionRow("Saved Delivery Addresses", Icons.Filled.LocationOn) {
                        viewModel.navigateTo(CustomerScreen.CHECKOUT)
                    }
                    Divider(color = Color(0xFFF1F5F9))

                    AccountOptionRow("Coupons & Offers", Icons.Filled.ConfirmationNumber) {
                        viewModel.navigateTo(CustomerScreen.CART)
                    }
                    Divider(color = Color(0xFFF1F5F9))

                    AccountOptionRow("Help & Support", Icons.Filled.HelpCenter) {
                        viewModel.navigateTo(CustomerScreen.HELP_SUPPORT)
                    }
                    Divider(color = Color(0xFFF1F5F9))

                    AccountOptionRow("Returns & Refunds Policy", Icons.Filled.Support) {
                        viewModel.navigateTo(CustomerScreen.HELP_SUPPORT)
                    }
                    Divider(color = Color(0xFFF1F5F9))

                    AccountOptionRow("Admin System Console", Icons.Filled.Person) {
                        viewModel.setAppMode(AppMode.ADMIN)
                    }
                    Divider(color = Color(0xFFF1F5F9))

                    AccountOptionRow("Logout", Icons.Filled.Logout, textColor = Color.Red) {
                        viewModel.navigateTo(CustomerScreen.HOME)
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickCard(
    title: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = RoyalPurple, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = title, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = RoyalPurple)
        }
    }
}

@Composable
private fun AccountOptionRow(
    title: String,
    icon: ImageVector,
    textColor: Color = Color.Black,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(imageVector = icon, contentDescription = null, tint = if (textColor == Color.Red) Color.Red else RoyalPurple, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(12.dp))
            Text(text = title, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = textColor)
        }
        Icon(imageVector = Icons.Filled.ArrowForwardIos, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(14.dp))
    }
}
