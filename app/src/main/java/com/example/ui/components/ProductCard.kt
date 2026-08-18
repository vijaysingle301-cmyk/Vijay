package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material.icons.outlined.Autorenew
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.example.data.local.ProductEntity
import com.example.ui.theme.AccentPink
import com.example.ui.theme.DiscountGreen
import com.example.ui.theme.PremiumGold
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.StarYellow
import com.example.ui.theme.TextSecondary

@Composable
fun ProductCard(
    product: ProductEntity,
    isWishlisted: Boolean,
    onProductClick: (String) -> Unit,
    onWishlistToggle: (String, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onProductClick(product.id) },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column {
            // Product Image Container with Badges & Wishlist
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .background(Color(0xFFF1F5F9))
            ) {
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(product.imageUrl)
                        .crossfade(true)
                        .build(),
                    contentDescription = product.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.matchParentSize()
                )

                // Top Left: Discount or Status Badge
                val badgeText = if (product.discountPercent > 0) "${product.discountPercent}% OFF" else product.badge
                val isBestseller = badgeText.equals("Bestseller", ignoreCase = true)
                val badgeBg = if (isBestseller) RoyalPurple else AccentPink

                if (badgeText.isNotEmpty()) {
                    Box(
                        modifier = Modifier
                            .padding(8.dp)
                            .align(Alignment.TopStart)
                            .clip(RoundedCornerShape(4.dp))
                            .background(badgeBg)
                            .padding(horizontal = 6.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = badgeText,
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Top Right: Wishlist Heart
                IconButton(
                    onClick = { onWishlistToggle(product.id, isWishlisted) },
                    modifier = Modifier
                        .padding(6.dp)
                        .align(Alignment.TopEnd)
                        .size(32.dp)
                        .background(Color.White.copy(alpha = 0.92f), CircleShape)
                ) {
                    Icon(
                        imageVector = if (isWishlisted) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = "Wishlist",
                        tint = if (isWishlisted) Color.Red else Color(0xFF1E293B),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            // Product Information
            Column(
                modifier = Modifier.padding(10.dp)
            ) {
                Text(
                    text = product.title,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF0F172A),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 16.sp
                )

                Spacer(modifier = Modifier.height(4.dp))

                // Rating & Review Count
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(1.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        repeat(5) { index ->
                            val starRating = product.rating
                            Icon(
                                imageVector = Icons.Filled.Star,
                                contentDescription = null,
                                tint = if (index < starRating.toInt()) StarYellow else Color(0xFFCBD5E1),
                                modifier = Modifier.size(12.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    val reviewFormatted = when {
                        product.reviewCount >= 1000 -> "${(product.reviewCount / 100) / 10.0}k"
                        else -> product.reviewCount.toString()
                    }
                    Text(
                        text = "($reviewFormatted)",
                        fontSize = 11.sp,
                        color = TextSecondary
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Price Row: Vibrant Pink Selling Price, Line-Through Original Price
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Start
                ) {
                    Text(
                        text = "₹${product.sellingPrice.toInt()}",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Black,
                        color = AccentPink
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "₹${product.originalPrice.toInt()}",
                        fontSize = 11.sp,
                        color = Color.Gray,
                        textDecoration = TextDecoration.LineThrough
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Delivery Tag 1
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val isTomorrow = product.deliveryTag.contains("Tomorrow", ignoreCase = true)
                    Icon(
                        imageVector = if (isTomorrow) Icons.Outlined.CheckCircle else Icons.Outlined.CheckCircle,
                        contentDescription = null,
                        tint = DiscountGreen,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = product.deliveryTag,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = DiscountGreen
                    )
                }

                Spacer(modifier = Modifier.height(2.dp))

                // Delivery Tag 2
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val subTag = when {
                        product.id == "p1" -> "Free Delivery"
                        product.id == "p2" -> "7 Day Easy Return"
                        product.id == "p3" -> "Certified Brand"
                        product.id == "p4" -> "Free Shipping"
                        product.id == "p5" -> "Brand Warranty"
                        else -> if (product.isFreeDelivery) "Free Shipping" else "Certified Brand"
                    }
                    Icon(
                        imageVector = when {
                            subTag.contains("Return", ignoreCase = true) -> Icons.Outlined.Autorenew
                            subTag.contains("Certified", ignoreCase = true) || subTag.contains("Warranty", ignoreCase = true) -> Icons.Outlined.Verified
                            else -> Icons.Outlined.LocalShipping
                        },
                        contentDescription = null,
                        tint = Color.Gray,
                        modifier = Modifier.size(11.dp)
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = subTag,
                        fontSize = 10.sp,
                        color = Color.Gray
                    )
                }
            }
        }
    }
}
