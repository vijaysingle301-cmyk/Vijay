package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Grid3x3
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Kitchen
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.PremiumGold
import com.example.ui.theme.RoyalPurple

data class CategoryItem(
    val name: String,
    val icon: ImageVector,
    val color: Color
)

@Composable
fun CategoryRow(
    selectedCategory: String,
    onCategorySelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val categories = listOf(
        CategoryItem("All", Icons.Filled.Grid3x3, RoyalPurple),
        CategoryItem("Electronics", Icons.Filled.Tv, Color(0xFF0284C7)),
        CategoryItem("Fashion", Icons.Filled.ShoppingBag, Color(0xFFDB2777)),
        CategoryItem("Mobiles", Icons.Filled.Smartphone, Color(0xFF7C3AED)),
        CategoryItem("Home & Kitchen", Icons.Filled.Kitchen, Color(0xFFEA580C)),
        CategoryItem("Beauty", Icons.Filled.Face, Color(0xFFE11D48)),
        CategoryItem("Grocery", Icons.Filled.Home, Color(0xFF16A34A)),
        CategoryItem("Sports", Icons.Filled.FitnessCenter, Color(0xFFD97706))
    )

    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = "Shop by Category",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = RoyalPurple,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        )

        LazyRow(
            contentPadding = PaddingValues(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            items(categories) { category ->
                val isSelected = selectedCategory.equals(category.name, ignoreCase = true)

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .width(68.dp)
                        .clickable { onCategorySelected(category.name) }
                ) {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(CircleShape)
                            .background(if (isSelected) PremiumGold else category.color.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = category.icon,
                            contentDescription = category.name,
                            tint = if (isSelected) RoyalPurple else category.color,
                            modifier = Modifier.size(26.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = category.name,
                        fontSize = 11.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = if (isSelected) RoyalPurple else Color.DarkGray,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        lineHeight = 13.sp
                    )
                }
            }
        }
    }
}
