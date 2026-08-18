package com.example.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CompassCalibration
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AccentPink
import com.example.ui.theme.PremiumGold
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.RoyalPurpleDark
import com.example.ui.viewmodel.CustomerScreen

@Composable
fun KingMartBottomNav(
    currentScreen: CustomerScreen,
    cartItemCount: Int,
    wishlistItemCount: Int,
    onScreenSelected: (CustomerScreen) -> Unit,
    modifier: Modifier = Modifier
) {
    NavigationBar(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding(),
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 8.dp
    ) {
        val navItems = listOf(
            Triple(CustomerScreen.HOME, "Home", Icons.Filled.Home to Icons.Outlined.Home),
            Triple(CustomerScreen.EXPLORE, "Explore", Icons.Filled.Explore to Icons.Outlined.Explore),
            Triple(CustomerScreen.CART, "Cart", Icons.Filled.ShoppingCart to Icons.Outlined.ShoppingCart),
            Triple(CustomerScreen.WISHLIST, "Wishlist", Icons.Filled.Favorite to Icons.Outlined.FavoriteBorder),
            Triple(CustomerScreen.PROFILE, "Profile", Icons.Filled.Person to Icons.Outlined.Person)
        )

        navItems.forEach { (screen, label, icons) ->
            val isSelected = currentScreen == screen
            val (filledIcon, outlinedIcon) = icons

            NavigationBarItem(
                selected = isSelected,
                onClick = { onScreenSelected(screen) },
                icon = {
                    if (screen == CustomerScreen.CART && cartItemCount > 0) {
                        BadgedBox(
                            badge = {
                                Badge(
                                    containerColor = AccentPink,
                                    contentColor = Color.White
                                ) {
                                    Text(text = cartItemCount.toString(), fontSize = 9.sp)
                                }
                            }
                        ) {
                            Icon(
                                imageVector = if (isSelected) filledIcon else outlinedIcon,
                                contentDescription = label,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    } else if (screen == CustomerScreen.WISHLIST && wishlistItemCount > 0) {
                        BadgedBox(
                            badge = {
                                Badge(
                                    containerColor = RoyalPurple,
                                    contentColor = Color.White
                                ) {
                                    Text(text = wishlistItemCount.toString(), fontSize = 9.sp)
                                }
                            }
                        ) {
                            Icon(
                                imageVector = if (isSelected) filledIcon else outlinedIcon,
                                contentDescription = label,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    } else {
                        Icon(
                            imageVector = if (isSelected) filledIcon else outlinedIcon,
                            contentDescription = label,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                },
                label = {
                    Text(
                        text = label,
                        fontSize = 11.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = AccentPink,
                    selectedTextColor = AccentPink,
                    indicatorColor = AccentPink.copy(alpha = 0.12f),
                    unselectedIconColor = Color.DarkGray,
                    unselectedTextColor = Color.DarkGray
                )
            )
        }
    }
}
