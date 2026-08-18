package com.example.ui.screens.customer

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
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.PinDrop
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.OrderEntity
import com.example.ui.components.TrackOrderStepperComponent
import com.example.ui.theme.DiscountGreen
import com.example.ui.theme.PremiumGold
import com.example.ui.theme.RoyalPurple
import com.example.ui.viewmodel.CustomerScreen
import com.example.ui.viewmodel.MarketplaceViewModel

@Composable
fun TrackOrderScreen(
    viewModel: MarketplaceViewModel,
    modifier: Modifier = Modifier
) {
    val allOrders by viewModel.allOrders.collectAsState()
    val selectedOrderId by viewModel.selectedOrderId.collectAsState()

    val activeOrder = allOrders.find { it.orderId == selectedOrderId } ?: allOrders.firstOrNull()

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
            IconButton(onClick = { viewModel.navigateTo(CustomerScreen.PROFILE) }) {
                Icon(imageVector = Icons.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "Order Tracking",
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }

        if (allOrders.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "No orders found.", color = Color.Gray)
            }
        } else if (activeOrder != null) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Active Selected Order Tracking Stepper
                item {
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(text = "Order ID: ${activeOrder.orderId}", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = RoyalPurple)
                                    Text(text = "Placed on ${activeOrder.orderDate}", fontSize = 11.sp, color = Color.Gray)
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(DiscountGreen.copy(alpha = 0.15f))
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(text = activeOrder.orderStatus, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = DiscountGreen)
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            // Stepper Progress Component
                            TrackOrderStepperComponent(
                                orderStatus = activeOrder.orderStatus,
                                orderId = activeOrder.orderId,
                                initialExpanded = true
                            )

                            Spacer(modifier = Modifier.height(16.dp))
                            Divider(color = Color(0xFFF1F5F9))
                            Spacer(modifier = Modifier.height(12.dp))

                            Text(text = "Items:", fontSize = 11.sp, color = Color.Gray)
                            Text(text = activeOrder.itemsSummary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(text = "Delivery Address:", fontSize = 11.sp, color = Color.Gray)
                            Text(text = activeOrder.deliveryAddress, fontSize = 12.sp, color = Color.DarkGray)

                            Spacer(modifier = Modifier.height(8.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(text = "Total Paid: ₹${activeOrder.totalAmount.toInt()}", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = RoyalPurple)
                                Text(text = "Payment: ${activeOrder.paymentMethod}", fontSize = 12.sp, color = Color.Gray)
                            }
                        }
                    }
                }

                // All History Orders List
                item {
                    Text(text = "All Past Orders", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = RoyalPurple)
                }

                items(allOrders) { order ->
                    val isSelected = order.orderId == activeOrder.orderId
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 2.dp),
                        shape = RoundedCornerShape(10.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) RoyalPurple.copy(alpha = 0.05f) else Color.White
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(text = order.orderId, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                Text(text = "₹${order.totalAmount.toInt()}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = RoyalPurple)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(text = order.itemsSummary, fontSize = 11.sp, color = Color.DarkGray, maxLines = 1)
                            Text(text = "Status: ${order.orderStatus} • ${order.orderDate}", fontSize = 10.sp, color = Color.Gray)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OrderTrackingStepper(currentStatus: String) {
    val steps = listOf("Order Placed", "Packed", "Shipped", "Out for Delivery", "Delivered")
    val currentIndex = when (currentStatus.lowercase()) {
        "order placed", "confirmed" -> 0
        "packed" -> 1
        "shipped" -> 2
        "out for delivery" -> 3
        "delivered" -> 4
        else -> 2
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        steps.forEachIndexed { index, step ->
            val isCompleted = index <= currentIndex
            val isCurrent = index == currentIndex

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(vertical = 4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(if (isCompleted) DiscountGreen else Color(0xFFE2E8F0)),
                    contentAlignment = Alignment.Center
                ) {
                    if (isCompleted) {
                        Icon(imageVector = Icons.Filled.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                    } else {
                        Text(text = "${index + 1}", fontSize = 10.sp, color = Color.Gray)
                    }
                }

                Spacer(modifier = Modifier.width(10.dp))

                Text(
                    text = step,
                    fontSize = 12.sp,
                    fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                    color = if (isCompleted) Color.Black else Color.Gray
                )
            }
        }
    }
}
