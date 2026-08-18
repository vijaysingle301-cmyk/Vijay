package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.ProductEntity
import com.example.ui.theme.AccentPink
import com.example.ui.theme.PremiumGold
import com.example.ui.theme.RoyalPurple
import kotlinx.coroutines.delay

@Composable
fun FlashSaleSection(
    products: List<ProductEntity>,
    wishlistProductIds: Set<String>,
    onProductClick: (String) -> Unit,
    onWishlistToggle: (String, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    var hours by remember { mutableStateOf(3) }
    var minutes by remember { mutableStateOf(42) }
    var seconds by remember { mutableStateOf(18) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(1000)
            if (seconds > 0) {
                seconds--
            } else {
                seconds = 59
                if (minutes > 0) {
                    minutes--
                } else {
                    minutes = 59
                    if (hours > 0) hours--
                }
            }
        }
    }

    if (products.isEmpty()) return

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp),
        colors = CardDefaults.cardColors(containerColor = RoyalPurple.copy(alpha = 0.05f)),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(vertical = 12.dp)) {
            // Header Row with Flash Icon & Countdown Timer
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.FlashOn,
                        contentDescription = "Flash Sale",
                        tint = AccentPink,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "FLASH SALE",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Black,
                        color = RoyalPurple
                    )
                }

                // Countdown Timer Badges
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = "Ends In: ", fontSize = 11.sp, color = Color.Gray, fontWeight = FontWeight.Medium)
                    TimerPill("%02d".format(hours))
                    Text(text = ":", fontWeight = FontWeight.Bold, color = AccentPink)
                    TimerPill("%02d".format(minutes))
                    Text(text = ":", fontWeight = FontWeight.Bold, color = AccentPink)
                    TimerPill("%02d".format(seconds))
                }
            }

            Spacer(modifier = Modifier.padding(top = 8.dp))

            // Products LazyRow
            LazyRow(
                contentPadding = PaddingValues(horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(products) { product ->
                    ProductCard(
                        product = product,
                        isWishlisted = wishlistProductIds.contains(product.id),
                        onProductClick = onProductClick,
                        onWishlistToggle = onWishlistToggle,
                        modifier = Modifier.width(160.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun TimerPill(timeStr: String) {
    Box(
        modifier = Modifier
            .padding(horizontal = 2.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(AccentPink)
            .padding(horizontal = 5.dp, vertical = 2.dp)
    ) {
        Text(
            text = timeStr,
            color = Color.White,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold
        )
    }
}
