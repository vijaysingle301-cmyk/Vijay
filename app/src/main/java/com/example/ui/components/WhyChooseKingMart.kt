package com.example.ui.components

import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CurrencyRupee
import androidx.compose.material.icons.filled.HeadsetMic
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.PremiumGold
import com.example.ui.theme.RoyalPurpleDark

data class TrustFactor(
    val title: String,
    val description: String,
    val icon: ImageVector
)

@Composable
fun WhyChooseKingMart(
    modifier: Modifier = Modifier
) {
    val factors = listOf(
        TrustFactor("Wide Range", "100,000+ Verified Products", Icons.Filled.LocalOffer),
        TrustFactor("Trusted Sellers", "100% Genuine Marketplace", Icons.Filled.Verified),
        TrustFactor("Fast Delivery", "Free Shipping across India", Icons.Filled.LocalShipping),
        TrustFactor("Best Quality", "Rigorous 7-step Inspection", Icons.Filled.Security),
        TrustFactor("24/7 Support", "Instant Resolution Helper", Icons.Filled.HeadsetMic),
        TrustFactor("Best Prices", "Direct Marketplace Savings", Icons.Filled.CurrencyRupee)
    )

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(12.dp),
        colors = CardDefaults.cardColors(containerColor = RoyalPurpleDark),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Why Choose KINGMART",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = PremiumGold
            )
            Text(
                text = "India's Most Trusted Multi-Vendor E-Commerce Destination",
                fontSize = 11.sp,
                color = Color.White.copy(alpha = 0.8f)
            )

            Spacer(modifier = Modifier.height(14.dp))

            // 2-column list of factors
            factors.chunked(2).forEach { pair ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    pair.forEach { factor ->
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(PremiumGold.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = factor.icon,
                                    contentDescription = factor.title,
                                    tint = PremiumGold,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = factor.title,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                Text(
                                    text = factor.description,
                                    fontSize = 10.sp,
                                    color = Color.LightGray,
                                    lineHeight = 12.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
