package com.example.ui.screens.customer

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Money
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.UserAddressEntity
import com.example.ui.theme.DiscountGreen
import com.example.ui.theme.PremiumGold
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.RoyalPurpleDark
import com.example.ui.viewmodel.CustomerScreen
import com.example.ui.viewmodel.MarketplaceViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CheckoutScreen(
    viewModel: MarketplaceViewModel,
    modifier: Modifier = Modifier
) {
    val cartWithProducts by viewModel.cartWithProducts.collectAsState()
    val savedAddresses by viewModel.savedAddresses.collectAsState()
    val appliedCoupon by viewModel.appliedCoupon.collectAsState()

    val walletMain by viewModel.walletMainBalance.collectAsState()
    val walletCashback by viewModel.walletCashbackBalance.collectAsState()
    val walletRefund by viewModel.walletRefundBalance.collectAsState()
    val totalWalletBalance = walletMain + walletCashback + walletRefund

    val sellingSubtotal = cartWithProducts.sumOf { it.product.sellingPrice * it.cartItem.quantity }
    val couponDiscount = viewModel.calculateDiscount(sellingSubtotal)
    val deliveryFee = if (sellingSubtotal >= 499 || cartWithProducts.isEmpty()) 0.0 else 49.0
    val totalAmount = sellingSubtotal - couponDiscount + deliveryFee

    var selectedAddressId by remember(savedAddresses) {
        mutableStateOf(savedAddresses.firstOrNull { it.isDefault }?.id ?: savedAddresses.firstOrNull()?.id ?: "")
    }

    var selectedPaymentMethod by remember { mutableStateOf("KINGMART Wallet") }
    var showAddAddressDialog by remember { mutableStateOf(false) }

    // Dialog state
    var newName by remember { mutableStateOf("") }
    var newPhone by remember { mutableStateOf("") }
    var newPincode by remember { mutableStateOf("") }
    var newHouseNo by remember { mutableStateOf("") }
    var newStreet by remember { mutableStateOf("") }
    var newCity by remember { mutableStateOf("") }
    var newState by remember { mutableStateOf("") }

    val activeAddress = savedAddresses.find { it.id == selectedAddressId } ?: savedAddresses.firstOrNull()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(RoyalPurple)
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { viewModel.navigateTo(CustomerScreen.CART) }) {
                Icon(imageVector = Icons.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "Checkout & Payment",
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Step 1: Select Delivery Address
            item {
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(imageVector = Icons.Filled.LocationOn, contentDescription = null, tint = RoyalPurple, modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(text = "Delivery Address", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            }
                            TextButton(onClick = { showAddAddressDialog = true }) {
                                Icon(imageVector = Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(2.dp))
                                Text(text = "Add New", fontSize = 12.sp, color = RoyalPurple)
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        savedAddresses.forEach { addr ->
                            val isSelected = addr.id == selectedAddressId
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSelected) RoyalPurple.copy(alpha = 0.06f) else Color.Transparent)
                                    .border(
                                        width = 1.dp,
                                        color = if (isSelected) RoyalPurple else Color(0xFFE2E8F0),
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    .clickable { selectedAddressId = addr.id }
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = isSelected,
                                    onClick = { selectedAddressId = addr.id },
                                    colors = RadioButtonDefaults.colors(selectedColor = RoyalPurple)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Column {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(text = addr.name, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(Color(0xFFE2E8F0))
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Text(text = addr.addressType, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "${addr.houseNo}, ${addr.streetArea}, ${addr.city}, ${addr.state} - ${addr.pincode}",
                                        fontSize = 11.sp,
                                        color = Color.DarkGray
                                    )
                                    Text(text = "Mobile: ${addr.mobile}", fontSize = 11.sp, color = Color.Gray)
                                }
                            }
                        }
                    }
                }
            }

            // Step 2: Order Items Summary
            item {
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(text = "Order Summary (${cartWithProducts.size} Items)", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = RoyalPurple)
                        Spacer(modifier = Modifier.height(8.dp))

                        cartWithProducts.forEach { item ->
                            Row(
                                modifier = Modifier.padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "• ${item.product.title}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = "x${item.cartItem.quantity}",
                                    fontSize = 12.sp,
                                    color = Color.Gray,
                                    modifier = Modifier.padding(horizontal = 8.dp)
                                )
                                Text(
                                    text = "₹${(item.product.sellingPrice * item.cartItem.quantity).toInt()}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = RoyalPurple
                                )
                            }
                        }
                    }
                }
            }

            // Step 3: Payment Method Options
            item {
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(text = "Select Payment Method", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = RoyalPurple)
                        Spacer(modifier = Modifier.height(10.dp))

                        val paymentMethods = listOf(
                            PaymentOption("KINGMART Wallet", "Available Balance: ₹${"%.2f".format(totalWalletBalance)} • Earn 5% Cashback", Icons.Filled.AccountBalanceWallet),
                            PaymentOption("UPI (Google Pay / PhonePe / Paytm)", "Instant 100% Safe Payment", Icons.Filled.QrCode),
                            PaymentOption("Credit / Debit Card", "Visa, Mastercard, RuPay", Icons.Filled.CreditCard),
                            PaymentOption("Net Banking", "All Major Indian Banks Supported", Icons.Filled.Payment),
                            PaymentOption("Cash on Delivery (COD)", "Pay with cash upon delivery", Icons.Filled.Money)
                        )

                        paymentMethods.forEach { method ->
                            val isSelected = selectedPaymentMethod == method.title
                            val isWallet = method.title == "KINGMART Wallet"
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSelected) RoyalPurple.copy(alpha = 0.06f) else Color.Transparent)
                                    .border(
                                        width = if (isWallet && isSelected) 1.5.dp else 1.dp,
                                        color = if (isSelected) RoyalPurple else Color(0xFFE2E8F0),
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    .clickable { selectedPaymentMethod = method.title }
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    RadioButton(
                                        selected = isSelected,
                                        onClick = { selectedPaymentMethod = method.title },
                                        colors = RadioButtonDefaults.colors(selectedColor = RoyalPurple)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Icon(imageVector = method.icon, contentDescription = null, tint = RoyalPurple, modifier = Modifier.size(22.dp))
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(text = method.title, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                            if (isWallet) {
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Box(
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(4.dp))
                                                        .background(DiscountGreen.copy(alpha = 0.15f))
                                                        .padding(horizontal = 6.dp, vertical = 1.dp)
                                                ) {
                                                    Text(text = "Fastest", color = DiscountGreen, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                                }
                                            }
                                        }
                                        Text(text = method.subtitle, fontSize = 10.sp, color = if (isWallet) DiscountGreen else Color.Gray, fontWeight = if (isWallet) FontWeight.Bold else FontWeight.Normal)
                                    }
                                }

                                if (isWallet) {
                                    TextButton(
                                        onClick = { viewModel.navigateTo(CustomerScreen.WALLET) },
                                        modifier = Modifier.height(30.dp)
                                    ) {
                                        Text(text = "Top Up", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = RoyalPurple)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Bottom Place Order Bar
        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
            shape = RoundedCornerShape(0.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(text = "Total: ₹${totalAmount.toInt()}", fontSize = 18.sp, fontWeight = FontWeight.Black, color = RoyalPurple)
                    Text(text = "Inclusive of taxes & delivery", fontSize = 10.sp, color = Color.Gray)
                }

                Button(
                    onClick = {
                        val addrStr = if (activeAddress != null)
                            "${activeAddress.houseNo}, ${activeAddress.streetArea}, ${activeAddress.city}, ${activeAddress.state} - ${activeAddress.pincode}"
                        else "Delhi NCR - 110001"

                        viewModel.placeOrder(
                            customerName = activeAddress?.name ?: "Customer",
                            customerPhone = activeAddress?.mobile ?: "+91 98765 43210",
                            deliveryAddress = addrStr,
                            paymentMethod = selectedPaymentMethod,
                            subtotal = sellingSubtotal
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PremiumGold, contentColor = RoyalPurpleDark),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.height(48.dp)
                ) {
                    Text(text = "Place Order", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            }
        }
    }

    // Add New Address Dialog
    if (showAddAddressDialog) {
        AlertDialog(
            onDismissRequest = { showAddAddressDialog = false },
            title = { Text(text = "Add Delivery Address", fontSize = 16.sp, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = newName, onValueChange = { newName = it }, label = { Text("Full Name") }, singleLine = true)
                    OutlinedTextField(value = newPhone, onValueChange = { newPhone = it }, label = { Text("Mobile Number") }, singleLine = true)
                    OutlinedTextField(value = newPincode, onValueChange = { newPincode = it }, label = { Text("Pincode") }, singleLine = true)
                    OutlinedTextField(value = newHouseNo, onValueChange = { newHouseNo = it }, label = { Text("Flat / House No / Building") }, singleLine = true)
                    OutlinedTextField(value = newStreet, onValueChange = { newStreet = it }, label = { Text("Street / Area / Colony") }, singleLine = true)
                    OutlinedTextField(value = newCity, onValueChange = { newCity = it }, label = { Text("City") }, singleLine = true)
                    OutlinedTextField(value = newState, onValueChange = { newState = it }, label = { Text("State") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newName.isNotBlank() && newPhone.isNotBlank()) {
                            viewModel.addNewAddress(newName, newPhone, newPincode, newHouseNo, newStreet, newCity, newState)
                            showAddAddressDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalPurple)
                ) {
                    Text(text = "Save Address")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddAddressDialog = false }) {
                    Text(text = "Cancel")
                }
            }
        )
    }
}

private data class PaymentOption(
    val title: String,
    val subtitle: String,
    val icon: ImageVector
)
