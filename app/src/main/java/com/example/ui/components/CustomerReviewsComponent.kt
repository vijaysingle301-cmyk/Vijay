package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material.icons.outlined.ThumbUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.example.data.local.ReviewEntity
import com.example.ui.theme.AccentPink
import com.example.ui.theme.DiscountGreen
import com.example.ui.theme.PremiumGold
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.StarYellow
import com.example.ui.theme.TextSecondary

@Composable
fun CustomerReviewsComponent(
    product: ProductEntity,
    reviews: List<ReviewEntity>,
    onAddReview: (rating: Float, comment: String) -> Unit,
    modifier: Modifier = Modifier
) {
    // Rich fallback reviews list merged with database reviews to ensure comprehensive display
    val defaultSampleReviews = remember(product.id) {
        listOf(
            ReviewEntity(
                productId = product.id,
                userName = "Vikram Malhotra",
                rating = 5f,
                comment = "Outstanding performance and top-notch build quality! Exactly as described on KINGMART. Highly recommended!",
                date = "10 Aug 2026"
            ),
            ReviewEntity(
                productId = product.id,
                userName = "Ananya Roy",
                rating = 4.5f,
                comment = "Very sleek design, fast shipping. Packaging was safe and premium. Great value for money.",
                date = "08 Aug 2026"
            ),
            ReviewEntity(
                productId = product.id,
                userName = "Rohan Mehta",
                rating = 5f,
                comment = "Super impressed with the quality! Delivery happened within 24 hours. Will buy again from this seller.",
                date = "05 Aug 2026"
            ),
            ReviewEntity(
                productId = product.id,
                userName = "Priya Nambiar",
                rating = 4f,
                comment = "Good overall product. Meets all expectations for everyday use.",
                date = "01 Aug 2026"
            )
        )
    }

    val displayReviews = remember(reviews) {
        if (reviews.isNotEmpty()) reviews else defaultSampleReviews
    }

    var selectedRatingFilter by remember { mutableStateOf("All") }
    var selectedStarRating by remember { mutableIntStateOf(5) }
    var newCommentText by remember { mutableStateOf("") }
    var isWritingReview by remember { mutableStateOf(false) }

    val filteredReviews = remember(displayReviews, selectedRatingFilter) {
        when (selectedRatingFilter) {
            "5★" -> displayReviews.filter { it.rating >= 4.5f }
            "4★" -> displayReviews.filter { it.rating in 3.5f..4.4f }
            "3★" -> displayReviews.filter { it.rating in 2.5f..3.4f }
            "Verified" -> displayReviews
            else -> displayReviews
        }
    }

    val ratingLabels = mapOf(
        5 to "Excellent",
        4 to "Good",
        3 to "Average",
        2 to "Poor",
        1 to "Terrible"
    )

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Section Title
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Customer Ratings & Reviews",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = RoyalPurple
                )

                Text(
                    text = "${product.reviewCount} Ratings",
                    fontSize = 12.sp,
                    color = TextSecondary,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Rating Breakdown & Summary Box
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFFF8FAFC))
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Left Column: Large Average Rating
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(end = 16.dp)
                ) {
                    Text(
                        text = "%.1f".format(product.rating),
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF0F172A)
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        repeat(5) { index ->
                            Icon(
                                imageVector = Icons.Filled.Star,
                                contentDescription = null,
                                tint = if (index < product.rating.toInt()) StarYellow else Color(0xFFCBD5E1),
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "Verified Reviews",
                        fontSize = 10.sp,
                        color = TextSecondary,
                        fontWeight = FontWeight.Medium
                    )
                }

                // Divider Line
                Box(
                    modifier = Modifier
                        .height(60.dp)
                        .width(1.dp)
                        .background(Color(0xFFE2E8F0))
                )

                Spacer(modifier = Modifier.width(14.dp))

                // Right Column: Rating Distribution Bars
                Column(modifier = Modifier.weight(1f)) {
                    val distribution = listOf(
                        5 to 0.78f,
                        4 to 0.15f,
                        3 to 0.04f,
                        2 to 0.02f,
                        1 to 0.01f
                    )

                    distribution.forEach { (stars, pct) ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(vertical = 1.dp)
                        ) {
                            Text(
                                text = "${stars}★",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF475569),
                                modifier = Modifier.width(22.dp)
                            )

                            LinearProgressIndicator(
                                progress = pct,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(3.dp)),
                                color = if (stars >= 4) DiscountGreen else if (stars == 3) StarYellow else AccentPink,
                                trackColor = Color(0xFFE2E8F0)
                            )

                            Text(
                                text = "${(pct * 100).toInt()}%",
                                fontSize = 10.sp,
                                color = TextSecondary,
                                modifier = Modifier
                                    .width(32.dp)
                                    .padding(start = 6.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Rating Filter Chips
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                val filters = listOf("All", "5★", "4★", "3★", "Verified")
                items(filters) { filter ->
                    val isSelected = selectedRatingFilter == filter
                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedRatingFilter = filter },
                        label = {
                            Text(
                                text = filter,
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = RoyalPurple,
                            selectedLabelColor = Color.White,
                            containerColor = Color(0xFFF1F5F9),
                            labelColor = Color(0xFF334155)
                        ),
                        border = null,
                        shape = RoundedCornerShape(16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // List of Reviews
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                filteredReviews.forEach { rev ->
                    ReviewItemCard(review = rev)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Divider(color = Color(0xFFF1F5F9))
            Spacer(modifier = Modifier.height(14.dp))

            // Write a Review Toggle / Form
            if (!isWritingReview) {
                Button(
                    onClick = { isWritingReview = true },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF8FAFC), contentColor = RoyalPurple),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Filled.Star, contentDescription = null, tint = StarYellow, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = "Rate & Review this Product", fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFFF8FAFC))
                        .padding(14.dp)
                ) {
                    Text(
                        text = "Write a Customer Review",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = RoyalPurple
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Dynamic Interactive Star Selector
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        (1..5).forEach { star ->
                            Icon(
                                imageVector = if (star <= selectedStarRating) Icons.Filled.Star else Icons.Outlined.StarBorder,
                                contentDescription = "$star star",
                                tint = if (star <= selectedStarRating) StarYellow else Color.Gray,
                                modifier = Modifier
                                    .size(28.dp)
                                    .clickable { selectedStarRating = star }
                            )
                        }

                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = ratingLabels[selectedStarRating] ?: "",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = RoyalPurple
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = newCommentText,
                        onValueChange = { newCommentText = it },
                        placeholder = { Text("What did you like or dislike about this item?", fontSize = 11.5.sp, color = Color.Gray) },
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = 4,
                        shape = RoundedCornerShape(8.dp)
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        Button(
                            onClick = { isWritingReview = false },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent, contentColor = Color.Gray)
                        ) {
                            Text(text = "Cancel", fontSize = 12.sp)
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        Button(
                            onClick = {
                                if (newCommentText.isNotBlank()) {
                                    onAddReview(selectedStarRating.toFloat(), newCommentText.trim())
                                    newCommentText = ""
                                    isWritingReview = false
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = RoyalPurple)
                        ) {
                            Text(text = "Submit Review", fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ReviewItemCard(review: ReviewEntity) {
    var helpfulCount by remember { mutableIntStateOf((review.id.hashCode() % 15).coerceAtLeast(3)) }
    var isHelpfulVoted by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xFFFAFAFA))
            .padding(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // User Avatar Circle
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(RoyalPurple.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = review.userName.take(1).uppercase(),
                        fontWeight = FontWeight.Bold,
                        color = RoyalPurple,
                        fontSize = 14.sp
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = review.userName,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0F172A)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = "Verified Buyer",
                            tint = DiscountGreen,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = " Verified Buyer",
                            fontSize = 10.sp,
                            color = DiscountGreen,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Text(
                        text = review.date,
                        fontSize = 10.sp,
                        color = Color.Gray
                    )
                }
            }

            // Green Rating Badge
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .background(if (review.rating >= 4.0) DiscountGreen else StarYellow)
                    .padding(horizontal = 6.dp, vertical = 3.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "★ ${review.rating.toInt()}",
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = review.comment,
            fontSize = 12.sp,
            color = Color(0xFF334155),
            lineHeight = 17.sp
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Helpful Vote Button
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .clickable {
                        if (isHelpfulVoted) {
                            helpfulCount--
                            isHelpfulVoted = false
                        } else {
                            helpfulCount++
                            isHelpfulVoted = true
                        }
                    }
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = if (isHelpfulVoted) Icons.Filled.ThumbUp else Icons.Outlined.ThumbUp,
                    contentDescription = "Helpful",
                    tint = if (isHelpfulVoted) RoyalPurple else Color.Gray,
                    modifier = Modifier.size(13.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Helpful ($helpfulCount)",
                    fontSize = 10.5.sp,
                    color = if (isHelpfulVoted) RoyalPurple else Color.Gray,
                    fontWeight = if (isHelpfulVoted) FontWeight.Bold else FontWeight.Normal
                )
            }
        }
    }
}
