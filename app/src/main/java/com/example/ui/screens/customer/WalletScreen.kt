package com.example.ui.screens.customer

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AddCard
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.Redeem
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.WalletTransaction
import com.example.ui.theme.AccentPink
import com.example.ui.theme.DiscountGreen
import com.example.ui.theme.PremiumGold
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.RoyalPurpleDark
import com.example.ui.viewmodel.CustomerScreen
import com.example.ui.viewmodel.MarketplaceViewModel
import kotlinx.coroutines.launch

@Composable
fun WalletScreen(
    viewModel: MarketplaceViewModel,
    modifier: Modifier = Modifier
) {
    val mainBalance by viewModel.walletMainBalance.collectAsState()
    val cashbackBalance by viewModel.walletCashbackBalance.collectAsState()
    val refundBalance by viewModel.walletRefundBalance.collectAsState()
    val transactions by viewModel.walletTransactions.collectAsState()

    val totalBalance = mainBalance + cashbackBalance + refundBalance

    var addAmountText by remember { mutableStateOf("500") }
    var selectedTopUpSource by remember { mutableStateOf("UPI (Google Pay / PhonePe)") }
    var selectedCategoryFilter by remember { mutableStateOf("All") }
    var searchQuery by remember { mutableStateOf("") }

    var showAddMoneyDialog by remember { mutableStateOf(false) }
    var showScratchDialog by remember { mutableStateOf(false) }
    var showTransferDialog by remember { mutableStateOf(false) }
    var scratchClaimedAmount by remember { mutableDoubleStateOf(0.0) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val filteredTransactions = remember(transactions, selectedCategoryFilter, searchQuery) {
        transactions.filter { txn ->
            val matchesCategory = when (selectedCategoryFilter) {
                "Top Up" -> txn.category == "Top Up"
                "Purchases" -> txn.category == "Purchase"
                "Cashbacks" -> txn.category == "Cashback"
                "Refunds" -> txn.category == "Refund"
                else -> true
            }
            val matchesQuery = searchQuery.isBlank() ||
                    txn.title.contains(searchQuery, ignoreCase = true) ||
                    txn.subtitle.contains(searchQuery, ignoreCase = true) ||
                    txn.referenceId.contains(searchQuery, ignoreCase = true)

            matchesCategory && matchesQuery
        }
    }

    Box(modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Header Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(RoyalPurple)
                    .padding(horizontal = 8.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { viewModel.navigateTo(CustomerScreen.PROFILE) }) {
                    Icon(imageVector = Icons.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Spacer(modifier = Modifier.width(4.dp))
                Icon(imageVector = Icons.Filled.AccountBalanceWallet, contentDescription = null, tint = PremiumGold, modifier = Modifier.size(22.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "KINGMART Wallet",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Instant 1-Click Payments & Cashbacks",
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 10.5.sp
                    )
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // 1. Hero Balance Card
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = RoyalPurpleDark),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Filled.AccountBalanceWallet,
                                        contentDescription = null,
                                        tint = PremiumGold,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "TOTAL WALLET BALANCE",
                                        color = Color.White.copy(alpha = 0.8f),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 0.5.sp
                                    )
                                }

                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(PremiumGold)
                                        .padding(horizontal = 8.dp, vertical = 3.dp)
                                ) {
                                    Text(
                                        text = "VIP PASS",
                                        color = RoyalPurpleDark,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Black
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Text(
                                text = "₹" + "%.2f".format(totalBalance),
                                fontSize = 32.sp,
                                fontWeight = FontWeight.Black,
                                color = Color.White
                            )

                            Spacer(modifier = Modifier.height(14.dp))
                            Divider(color = Color.White.copy(alpha = 0.15f))
                            Spacer(modifier = Modifier.height(14.dp))

                            // 3 Column Breakdown Pills
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                BalancePill(
                                    label = "Main Cash",
                                    amount = mainBalance,
                                    badgeColor = DiscountGreen,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                BalancePill(
                                    label = "Cashback Bonus",
                                    amount = cashbackBalance,
                                    badgeColor = PremiumGold,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                BalancePill(
                                    label = "Refund Credits",
                                    amount = refundBalance,
                                    badgeColor = AccentPink,
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            // Action Buttons Row
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Button(
                                    onClick = { showAddMoneyDialog = true },
                                    colors = ButtonDefaults.buttonColors(containerColor = PremiumGold, contentColor = RoyalPurpleDark),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f).height(42.dp)
                                ) {
                                    Icon(imageVector = Icons.Filled.AddCard, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(text = "Add Money", fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                                }

                                Button(
                                    onClick = {
                                        val randomReward = listOf(25.0, 50.0, 75.0, 100.0).random()
                                        scratchClaimedAmount = randomReward
                                        showScratchDialog = true
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.2f), contentColor = Color.White),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f).height(42.dp)
                                ) {
                                    Icon(imageVector = Icons.Filled.CardGiftcard, contentDescription = null, tint = PremiumGold, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(text = "Scratch Rewards", fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                                }
                            }
                        }
                    }
                }

                // 2. Add Money Quick Card
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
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
                                    Icon(imageVector = Icons.Filled.AddCard, contentDescription = null, tint = RoyalPurple, modifier = Modifier.size(20.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(text = "Quick Top-Up Wallet", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = RoyalPurple)
                                }

                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(DiscountGreen.copy(alpha = 0.15f))
                                        .padding(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Text(text = "0% Extra Charges", color = DiscountGreen, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            // Preset Amount Chips
                            Text(text = "Select or Enter Top-Up Amount:", fontSize = 11.5.sp, color = Color.Gray)
                            Spacer(modifier = Modifier.height(6.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                val presets = listOf("200", "500", "1000", "2000")
                                presets.forEach { amt ->
                                    val isSelected = addAmountText == amt
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(if (isSelected) RoyalPurple else Color(0xFFF1F5F9))
                                            .clickable { addAmountText = amt }
                                            .padding(vertical = 8.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "₹$amt",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSelected) Color.White else Color(0xFF334155)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            OutlinedTextField(
                                value = addAmountText,
                                onValueChange = { addAmountText = it.filter { ch -> ch.isDigit() } },
                                label = { Text("Custom Amount (₹)") },
                                leadingIcon = { Text("₹", fontWeight = FontWeight.Bold, color = RoyalPurple, modifier = Modifier.padding(start = 12.dp)) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Button(
                                onClick = {
                                    val amt = addAmountText.toDoubleOrNull() ?: 0.0
                                    if (amt >= 10.0) {
                                        viewModel.addMoneyToWallet(amt, selectedTopUpSource)
                                        scope.launch { snackbarHostState.showSnackbar("₹${amt.toInt()} added to KINGMART Wallet successfully!") }
                                        addAmountText = "500"
                                    } else {
                                        scope.launch { snackbarHostState.showSnackbar("Minimum top-up amount is ₹10") }
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = RoyalPurple),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth().height(44.dp)
                            ) {
                                Text(text = "Proceed to Add Money", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }
                        }
                    }
                }

                // 3. Cashback & Rewards Banner
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = PremiumGold.copy(alpha = 0.15f)),
                        border = androidx.compose.foundation.BorderStroke(1.dp, PremiumGold.copy(alpha = 0.5f))
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(PremiumGold),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(imageVector = Icons.Filled.Redeem, contentDescription = null, tint = RoyalPurpleDark, modifier = Modifier.size(24.dp))
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Earn 5% Cashback on Every Order!",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = RoyalPurpleDark
                                )
                                Text(
                                    text = "Pay via KINGMART Wallet during checkout to unlock instant bonus cashbacks automatically.",
                                    fontSize = 11.sp,
                                    color = Color.DarkGray
                                )
                            }
                        }
                    }
                }

                // 4. Transaction History Header & Search/Filters
                item {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(imageVector = Icons.Filled.History, contentDescription = null, tint = RoyalPurple, modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(text = "Transaction History", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = RoyalPurple)
                            }

                            Text(
                                text = "${filteredTransactions.size} Records",
                                fontSize = 12.sp,
                                color = Color.Gray,
                                fontWeight = FontWeight.Medium
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Search Input
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text("Search by reference, order, or description...", fontSize = 11.5.sp) },
                            leadingIcon = { Icon(imageVector = Icons.Filled.Search, contentDescription = null, tint = Color.Gray) },
                            singleLine = true,
                            shape = RoundedCornerShape(20.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                unfocusedBorderColor = Color(0xFFE2E8F0),
                                focusedBorderColor = RoyalPurple
                            )
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        // Category Filter Chips
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            val categories = listOf("All", "Top Up", "Purchases", "Cashbacks", "Refunds")
                            items(categories) { cat ->
                                val isSelected = selectedCategoryFilter == cat
                                FilterChip(
                                    selected = isSelected,
                                    onClick = { selectedCategoryFilter = cat },
                                    label = { Text(text = cat, fontSize = 11.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = RoyalPurple,
                                        selectedLabelColor = Color.White,
                                        containerColor = Color(0xFFF1F5F9),
                                        labelColor = Color(0xFF334155)
                                    ),
                                    shape = RoundedCornerShape(16.dp),
                                    border = null
                                )
                            }
                        }
                    }
                }

                // 5. Transaction List Items
                if (filteredTransactions.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = "No transactions found matching filter.", fontSize = 12.sp, color = Color.Gray)
                        }
                    }
                } else {
                    items(filteredTransactions, key = { it.id }) { txn ->
                        TransactionItemCard(transaction = txn)
                    }
                }
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }

    // Modal Dialog: Add Money Detailed Modal
    if (showAddMoneyDialog) {
        AlertDialog(
            onDismissRequest = { showAddMoneyDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Filled.AddCard, contentDescription = null, tint = RoyalPurple)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = "Add Money to KINGMART Wallet", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(text = "Enter Amount:", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    OutlinedTextField(
                        value = addAmountText,
                        onValueChange = { addAmountText = it.filter { ch -> ch.isDigit() } },
                        leadingIcon = { Text("₹", fontWeight = FontWeight.Bold, color = RoyalPurple, modifier = Modifier.padding(start = 12.dp)) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text(text = "Select Payment Source:", fontSize = 12.sp, fontWeight = FontWeight.Bold)

                    val sources = listOf(
                        "UPI (Google Pay / PhonePe / Paytm)",
                        "Credit / Debit Card",
                        "Net Banking (All Indian Banks)"
                    )

                    sources.forEach { src ->
                        val isSel = selectedTopUpSource == src
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSel) RoyalPurple.copy(alpha = 0.08f) else Color.Transparent)
                                .clickable { selectedTopUpSource = src }
                                .padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = isSel,
                                onClick = { selectedTopUpSource = src },
                                colors = RadioButtonDefaults.colors(selectedColor = RoyalPurple)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = src, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val amt = addAmountText.toDoubleOrNull() ?: 0.0
                        if (amt >= 10.0) {
                            viewModel.addMoneyToWallet(amt, selectedTopUpSource)
                            showAddMoneyDialog = false
                            scope.launch { snackbarHostState.showSnackbar("₹${amt.toInt()} added to Wallet!") }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalPurple)
                ) {
                    Text(text = "Add ₹$addAmountText Now")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddMoneyDialog = false }) {
                    Text(text = "Cancel")
                }
            }
        )
    }

    // Modal Dialog: Scratch Reward Reveal
    if (showScratchDialog) {
        AlertDialog(
            onDismissRequest = { showScratchDialog = false },
            title = {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(PremiumGold),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(imageVector = Icons.Filled.CardGiftcard, contentDescription = null, tint = RoyalPurpleDark, modifier = Modifier.size(32.dp))
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = "Congratulations!", fontSize = 18.sp, fontWeight = FontWeight.Black, color = RoyalPurple)
                }
            },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "You won ₹${scratchClaimedAmount.toInt()} Cashback!",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = DiscountGreen
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Reward has been instantly credited into your KINGMART Wallet cashback bonus balance.",
                        fontSize = 11.5.sp,
                        color = Color.Gray,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.claimCashbackReward(scratchClaimedAmount, "Scratch Card Reward")
                        showScratchDialog = false
                        scope.launch { snackbarHostState.showSnackbar("₹${scratchClaimedAmount.toInt()} Cashback claimed!") }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PremiumGold, contentColor = RoyalPurpleDark),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(text = "Claim to Wallet", fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

@Composable
private fun BalancePill(
    label: String,
    amount: Double,
    badgeColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(Color.White.copy(alpha = 0.12f))
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            fontSize = 9.5.sp,
            color = Color.LightGray,
            fontWeight = FontWeight.Medium
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = "₹" + "%.0f".format(amount),
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = badgeColor
        )
    }
}

@Composable
private fun TransactionItemCard(transaction: WalletTransaction) {
    val isCredit = transaction.isCredit
    val categoryIcon: ImageVector = when (transaction.category) {
        "Top Up" -> Icons.Filled.ArrowDownward
        "Cashback" -> Icons.Filled.CardGiftcard
        "Refund" -> Icons.Filled.Refresh
        else -> Icons.Filled.ArrowUpward
    }

    val iconBgColor = if (isCredit) DiscountGreen.copy(alpha = 0.12f) else RoyalPurple.copy(alpha = 0.12f)
    val iconTint = if (isCredit) DiscountGreen else RoyalPurple

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(iconBgColor),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = categoryIcon,
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = transaction.title,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0F172A)
                    )
                    Text(
                        text = transaction.subtitle,
                        fontSize = 10.5.sp,
                        color = Color(0xFF64748B)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = transaction.date,
                            fontSize = 9.5.sp,
                            color = Color.Gray
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "• Ref: ${transaction.referenceId}",
                            fontSize = 9.5.sp,
                            color = Color.Gray
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = (if (isCredit) "+ ₹" else "- ₹") + "%.0f".format(transaction.amount),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Black,
                    color = if (isCredit) DiscountGreen else Color(0xFF0F172A)
                )

                Spacer(modifier = Modifier.height(2.dp))

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(DiscountGreen.copy(alpha = 0.1f))
                        .padding(horizontal = 4.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = transaction.status,
                        fontSize = 8.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = DiscountGreen
                    )
                }
            }
        }
    }
}
