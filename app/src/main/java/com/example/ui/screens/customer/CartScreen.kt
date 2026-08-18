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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.ui.theme.AccentPink
import com.example.ui.theme.DiscountGreen
import com.example.ui.theme.PremiumGold
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.RoyalPurpleDark
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.CustomerScreen
import com.example.ui.viewmodel.MarketplaceViewModel

@Composable
fun CartScreen(
    viewModel: MarketplaceViewModel,
    modifier: Modifier = Modifier
) {
    val cartWithProducts by viewModel.cartWithProducts.collectAsState()
    val appliedCoupon by viewModel.appliedCoupon.collectAsState()
    val couponErrorMessage by viewModel.couponErrorMessage.collectAsState()

    var couponInput by remember { mutableStateOf("") }

    val totalMrp = cartWithProducts.sumOf { it.product.originalPrice * it.cartItem.quantity }
    val sellingSubtotal = cartWithProducts.sumOf { it.product.sellingPrice * it.cartItem.quantity }
    val productDiscount = totalMrp - sellingSubtotal
    val couponDiscount = viewModel.calculateDiscount(sellingSubtotal)
    val deliveryFee = if (sellingSubtotal >= 499 || cartWithProducts.isEmpty()) 0.0 else 49.0
    val totalAmount = sellingSubtotal - couponDiscount + deliveryFee
    val totalSavings = productDiscount + couponDiscount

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
            IconButton(onClick = { viewModel.navigateTo(CustomerScreen.HOME) }) {
                Icon(imageVector = Icons.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
            Spacer(modifier = Modifier.width(6.dp))
            Column {
                Text(
                    text = "My Cart (${cartWithProducts.size} Items)",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                if (sellingSubtotal > 0 && sellingSubtotal < 499) {
                    Text(
                        text = "Add ₹${(499 - sellingSubtotal).toInt()} more for FREE Delivery",
                        color = PremiumGold,
                        fontSize = 11.sp
                    )
                } else if (sellingSubtotal >= 499) {
                    Text(
                        text = "✓ You are eligible for FREE Delivery",
                        color = PremiumGold,
                        fontSize = 11.sp
                    )
                }
            }
        }

        if (cartWithProducts.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Filled.ShoppingCart,
                        contentDescription = "Empty Cart",
                        tint = Color.LightGray,
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(text = "Your Cart is Empty", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = RoyalPurple)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = "Explore products and add them to your cart", fontSize = 12.sp, color = Color.Gray)
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = { viewModel.navigateTo(CustomerScreen.EXPLORE) },
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalPurple)
                    ) {
                        Text(text = "Start Shopping")
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Product Items List
                items(cartWithProducts) { cartItemWithProd ->
                    val prod = cartItemWithProd.product
                    val quantity = cartItemWithProd.cartItem.quantity

                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AsyncImage(
                                model = ImageRequest.Builder(LocalContext.current)
                                    .data(prod.imageUrl)
                                    .crossfade(true)
                                    .build(),
                                contentDescription = prod.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(80.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { viewModel.openProductDetails(prod.id) }
                            )

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = prod.title,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )

                                Spacer(modifier = Modifier.height(4.dp))

                                Row(verticalAlignment = Alignment.Bottom) {
                                    Text(
                                        text = "₹${prod.sellingPrice.toInt() * quantity}",
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = RoyalPurple
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "₹${prod.originalPrice.toInt() * quantity}",
                                        fontSize = 11.sp,
                                        color = TextSecondary,
                                        textDecoration = TextDecoration.LineThrough
                                    )
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                // Quantity Controls & Remove
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(Color(0xFFF1F5F9))
                                    ) {
                                        IconButton(
                                            onClick = { viewModel.updateCartQuantity(prod.id, quantity - 1) },
                                            modifier = Modifier.size(26.dp)
                                        ) {
                                            Icon(imageVector = Icons.Filled.Remove, contentDescription = "Decrease", modifier = Modifier.size(12.dp))
                                        }
                                        Text(
                                            text = quantity.toString(),
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp,
                                            modifier = Modifier.padding(horizontal = 8.dp)
                                        )
                                        IconButton(
                                            onClick = { viewModel.updateCartQuantity(prod.id, quantity + 1) },
                                            modifier = Modifier.size(26.dp)
                                        ) {
                                            Icon(imageVector = Icons.Filled.Add, contentDescription = "Increase", modifier = Modifier.size(12.dp))
                                        }
                                    }

                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        IconButton(
                                            onClick = {
                                                viewModel.toggleWishlist(prod.id, false)
                                                viewModel.removeFromCart(prod.id)
                                            },
                                            modifier = Modifier.size(28.dp)
                                        ) {
                                            Icon(imageVector = Icons.Filled.Favorite, contentDescription = "Save to Wishlist", tint = AccentPink, modifier = Modifier.size(18.dp))
                                        }

                                        IconButton(
                                            onClick = { viewModel.removeFromCart(prod.id) },
                                            modifier = Modifier.size(28.dp)
                                        ) {
                                            Icon(imageVector = Icons.Filled.Delete, contentDescription = "Delete", tint = Color.Gray, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Coupon Code Section
                item {
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(imageVector = Icons.Filled.LocalOffer, contentDescription = null, tint = PremiumGold, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(text = "Coupons & Offers", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            if (appliedCoupon != null) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(DiscountGreen.copy(alpha = 0.1f))
                                        .padding(10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(imageVector = Icons.Filled.CheckCircle, contentDescription = null, tint = DiscountGreen, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Column {
                                            Text(text = "Code '${appliedCoupon!!.code}' Applied!", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = DiscountGreen)
                                            Text(text = appliedCoupon!!.discountDescription, fontSize = 10.sp, color = Color.DarkGray)
                                        }
                                    }
                                    Text(
                                        text = "Remove",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.Red,
                                        modifier = Modifier.clickable { viewModel.removeCoupon() }
                                    )
                                }
                            } else {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    OutlinedTextField(
                                        value = couponInput,
                                        onValueChange = { couponInput = it },
                                        placeholder = { Text("Enter KING10 or FESTIVE20", fontSize = 11.sp) },
                                        singleLine = true,
                                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = RoyalPurple),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Button(
                                        onClick = {
                                            if (couponInput.isNotBlank()) {
                                                viewModel.applyCoupon(couponInput, sellingSubtotal)
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = RoyalPurple)
                                    ) {
                                        Text(text = "Apply", fontSize = 12.sp)
                                    }
                                }
                                if (couponErrorMessage != null) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(text = couponErrorMessage!!, fontSize = 11.sp, color = Color.Red)
                                }
                            }
                        }
                    }
                }

                // Price Details Summary Card
                item {
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(text = "Price Details (${cartWithProducts.sumOf { it.cartItem.quantity }} Items)", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = RoyalPurple)

                            Spacer(modifier = Modifier.height(12.dp))

                            PriceRow("Total M.R.P.", "₹${totalMrp.toInt()}")
                            PriceRow("Discount on M.R.P.", "-₹${productDiscount.toInt()}", isGreen = true)
                            if (couponDiscount > 0) {
                                PriceRow("Coupon Discount", "-₹${couponDiscount.toInt()}", isGreen = true)
                            }
                            PriceRow("Delivery Fee", if (deliveryFee == 0.0) "FREE" else "₹${deliveryFee.toInt()}", isGreen = deliveryFee == 0.0)

                            Divider(modifier = Modifier.padding(vertical = 10.dp), color = Color(0xFFF1F5F9))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(text = "Total Amount", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                Text(text = "₹${totalAmount.toInt()}", fontSize = 18.sp, fontWeight = FontWeight.Black, color = RoyalPurple)
                            }

                            if (totalSavings > 0) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(DiscountGreen.copy(alpha = 0.1f))
                                        .padding(8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "You will save ₹${totalSavings.toInt()} on this order!",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = DiscountGreen
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Checkout Bar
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
                        Text(text = "₹${totalAmount.toInt()}", fontSize = 18.sp, fontWeight = FontWeight.Black, color = RoyalPurple)
                        Text(text = "View Price Details", fontSize = 11.sp, color = TextSecondary)
                    }

                    Button(
                        onClick = { viewModel.navigateTo(CustomerScreen.CHECKOUT) },
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalPurple, contentColor = Color.White),
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(text = "Proceed to Checkout", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(imageVector = Icons.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PriceRow(label: String, value: String, isGreen: Boolean = false) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, fontSize = 12.sp, color = Color.DarkGray)
        Text(
            text = value,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (isGreen) DiscountGreen else Color.Black
        )
    }
}
