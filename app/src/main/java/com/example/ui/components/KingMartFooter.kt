package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Divider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.PremiumGold
import com.example.ui.theme.RoyalPurpleDark
import com.example.ui.viewmodel.CustomerScreen

@Composable
fun KingMartFooter(
    onNavigate: (CustomerScreen) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(RoyalPurpleDark)
            .padding(16.dp),
        horizontalAlignment = Alignment.Start
    ) {
        Text(
            text = "KINGMART",
            fontSize = 20.sp,
            fontWeight = FontWeight.Black,
            color = PremiumGold
        )
        Text(
            text = "India's Marketplace for Every Product",
            fontSize = 12.sp,
            color = Color.White.copy(alpha = 0.8f)
        )

        Spacer(modifier = Modifier.height(16.dp))

        Row(modifier = Modifier.fillMaxWidth()) {
            // Column 1: Shop With Us
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "SHOP WITH US",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = PremiumGold
                )
                Spacer(modifier = Modifier.height(6.dp))
                FooterLink("Categories") { onNavigate(CustomerScreen.EXPLORE) }
                FooterLink("Flash Sale") { onNavigate(CustomerScreen.HOME) }
                FooterLink("Best Sellers") { onNavigate(CustomerScreen.EXPLORE) }
                FooterLink("New Arrivals") { onNavigate(CustomerScreen.EXPLORE) }
            }

            // Column 2: Customer Care
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "CUSTOMER CARE",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = PremiumGold
                )
                Spacer(modifier = Modifier.height(6.dp))
                FooterLink("My Orders") { onNavigate(CustomerScreen.MY_ORDERS) }
                FooterLink("Track Order") { onNavigate(CustomerScreen.TRACK_ORDER) }
                FooterLink("Wishlist") { onNavigate(CustomerScreen.WISHLIST) }
                FooterLink("Help & Support") { onNavigate(CustomerScreen.HELP_SUPPORT) }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Divider(color = Color.White.copy(alpha = 0.15f))

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "© 2026 KINGMART India Technologies Pvt. Ltd. All Rights Reserved.",
            fontSize = 10.sp,
            color = Color.Gray
        )
    }
}

@Composable
private fun FooterLink(text: String, onClick: () -> Unit) {
    Text(
        text = text,
        fontSize = 11.sp,
        color = Color.LightGray,
        modifier = Modifier
            .padding(vertical = 3.dp)
            .clickable { onClick() }
    )
}
