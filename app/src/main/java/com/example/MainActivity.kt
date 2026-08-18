package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.local.AppDatabase
import com.example.data.repository.MarketplaceRepository
import com.example.ui.components.KingMartBottomNav
import com.example.ui.components.KingMartHeader
import com.example.ui.screens.admin.AdminDashboardScreen
import com.example.ui.screens.customer.AccountScreen
import com.example.ui.screens.customer.CartScreen
import com.example.ui.screens.customer.CheckoutScreen
import com.example.ui.screens.customer.ExploreScreen
import com.example.ui.screens.customer.HelpSupportScreen
import com.example.ui.screens.customer.HomeScreen
import com.example.ui.screens.customer.MyOrdersScreen
import com.example.ui.screens.customer.OrderSuccessScreen
import com.example.ui.screens.customer.ProductDetailsScreen
import com.example.ui.screens.customer.TrackOrderScreen
import com.example.ui.screens.customer.WalletScreen
import com.example.ui.screens.customer.WishlistScreen
import com.example.ui.screens.seller.SellerDashboardScreen
import com.example.ui.theme.KingMartTheme
import com.example.ui.theme.PremiumGold
import com.example.ui.theme.RoyalPurple
import com.example.ui.viewmodel.AppMode
import com.example.ui.viewmodel.CustomerScreen
import com.example.ui.viewmodel.MarketplaceViewModel
import com.example.ui.viewmodel.MarketplaceViewModelFactory
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val db = AppDatabase.getDatabase(this)
        val repository = MarketplaceRepository(db.marketplaceDao())
        val factory = MarketplaceViewModelFactory(repository)

        setContent {
            KingMartTheme {
                val viewModel: MarketplaceViewModel = viewModel(factory = factory)
                KingMartApp(viewModel = viewModel)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KingMartApp(viewModel: MarketplaceViewModel) {
    val currentMode by viewModel.currentMode.collectAsState()
    val currentCustomerScreen by viewModel.currentCustomerScreen.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val cartWithProducts by viewModel.cartWithProducts.collectAsState()
    val wishlistItems by viewModel.wishlistItems.collectAsState()

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val navController = rememberNavController()

    val totalCartCount = cartWithProducts.sumOf { it.cartItem.quantity }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    // Sync ViewModel screen state with Jetpack NavController
    LaunchedEffect(currentCustomerScreen) {
        val targetRoute = currentCustomerScreen.name.lowercase()
        if (currentRoute != targetRoute) {
            navController.navigate(targetRoute) {
                if (currentCustomerScreen in listOf(
                        CustomerScreen.HOME,
                        CustomerScreen.EXPLORE,
                        CustomerScreen.CART,
                        CustomerScreen.WISHLIST,
                        CustomerScreen.PROFILE
                    )
                ) {
                    popUpTo(CustomerScreen.HOME.name.lowercase()) {
                        saveState = true
                    }
                    launchSingleTop = true
                    restoreState = true
                }
            }
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = currentMode == AppMode.CUSTOMER,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = Color.White
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                ) {
                    androidx.compose.foundation.layout.Column {
                        Text(
                            text = "KINGMART",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Black,
                            color = RoyalPurple
                        )
                        Text(
                            text = "India's Marketplace for Every Product",
                            fontSize = 11.sp,
                            color = Color.Gray
                        )

                        androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = 16.dp))

                        val menuItems = listOf(
                            "Home" to CustomerScreen.HOME,
                            "Explore Categories" to CustomerScreen.EXPLORE,
                            "My Cart" to CustomerScreen.CART,
                            "My Saved Wishlist" to CustomerScreen.WISHLIST,
                            "KINGMART Wallet" to CustomerScreen.WALLET,
                            "My Profile & Orders" to CustomerScreen.PROFILE,
                            "Track Orders" to CustomerScreen.TRACK_ORDER,
                            "Help & Customer Care" to CustomerScreen.HELP_SUPPORT
                        )

                        menuItems.forEach { (label, screen) ->
                            NavigationDrawerItem(
                                label = { Text(text = label, fontWeight = FontWeight.SemiBold) },
                                selected = currentCustomerScreen == screen,
                                onClick = {
                                    viewModel.navigateTo(screen)
                                    scope.launch { drawerState.close() }
                                },
                                colors = NavigationDrawerItemDefaults.colors(
                                    selectedContainerColor = PremiumGold.copy(alpha = 0.2f),
                                    selectedTextColor = RoyalPurple
                                )
                            )
                        }

                        androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = 20.dp))
                        androidx.compose.material3.Divider(color = Color(0xFFE2E8F0))
                        androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = 16.dp))

                        Text(
                            text = "Switch Application Portal",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = RoyalPurple
                        )

                        androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = 8.dp))

                        NavigationDrawerItem(
                            label = { Text(text = "Customer Shopping Website") },
                            selected = currentMode == AppMode.CUSTOMER,
                            onClick = {
                                viewModel.setAppMode(AppMode.CUSTOMER)
                                scope.launch { drawerState.close() }
                            }
                        )

                        NavigationDrawerItem(
                            label = { Text(text = "Seller Hub Portal") },
                            selected = currentMode == AppMode.SELLER,
                            onClick = {
                                viewModel.setAppMode(AppMode.SELLER)
                                scope.launch { drawerState.close() }
                            }
                        )

                        NavigationDrawerItem(
                            label = { Text(text = "Platform Admin System") },
                            selected = currentMode == AppMode.ADMIN,
                            onClick = {
                                viewModel.setAppMode(AppMode.ADMIN)
                                scope.launch { drawerState.close() }
                            }
                        )
                    }
                }
            }
        }
    ) {
        Scaffold(
            topBar = {
                if (currentMode == AppMode.CUSTOMER && currentCustomerScreen != CustomerScreen.PRODUCT_DETAILS) {
                    KingMartHeader(
                        searchQuery = searchQuery,
                        cartItemCount = totalCartCount,
                        currentMode = currentMode,
                        onSearchQueryChange = { query ->
                            viewModel.updateSearchQuery(query)
                        },
                        onCartClick = { viewModel.navigateTo(CustomerScreen.CART) },
                        onProfileClick = { viewModel.navigateTo(CustomerScreen.PROFILE) },
                        onMenuClick = { scope.launch { drawerState.open() } },
                        onModeSelect = { mode -> viewModel.setAppMode(mode) }
                    )
                }
            },
            bottomBar = {
                if (currentMode == AppMode.CUSTOMER) {
                    KingMartBottomNav(
                        currentScreen = currentCustomerScreen,
                        cartItemCount = totalCartCount,
                        wishlistItemCount = wishlistItems.size,
                        onScreenSelected = { screen -> viewModel.navigateTo(screen) }
                    )
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                when (currentMode) {
                    AppMode.CUSTOMER -> {
                        NavHost(
                            navController = navController,
                            startDestination = CustomerScreen.HOME.name.lowercase()
                        ) {
                            composable(CustomerScreen.HOME.name.lowercase()) {
                                HomeScreen(viewModel = viewModel)
                            }
                            composable(CustomerScreen.EXPLORE.name.lowercase()) {
                                ExploreScreen(viewModel = viewModel)
                            }
                            composable(CustomerScreen.CART.name.lowercase()) {
                                CartScreen(viewModel = viewModel)
                            }
                            composable(CustomerScreen.WISHLIST.name.lowercase()) {
                                WishlistScreen(viewModel = viewModel)
                            }
                            composable(CustomerScreen.PROFILE.name.lowercase()) {
                                AccountScreen(viewModel = viewModel)
                            }
                            composable(CustomerScreen.MY_ORDERS.name.lowercase()) {
                                MyOrdersScreen(viewModel = viewModel)
                            }
                            composable(CustomerScreen.PRODUCT_DETAILS.name.lowercase()) {
                                ProductDetailsScreen(viewModel = viewModel)
                            }
                            composable(CustomerScreen.CHECKOUT.name.lowercase()) {
                                CheckoutScreen(viewModel = viewModel)
                            }
                            composable(CustomerScreen.ORDER_SUCCESS.name.lowercase()) {
                                OrderSuccessScreen(viewModel = viewModel)
                            }
                            composable(CustomerScreen.TRACK_ORDER.name.lowercase()) {
                                TrackOrderScreen(viewModel = viewModel)
                            }
                            composable(CustomerScreen.HELP_SUPPORT.name.lowercase()) {
                                HelpSupportScreen(viewModel = viewModel)
                            }
                            composable(CustomerScreen.WALLET.name.lowercase()) {
                                WalletScreen(viewModel = viewModel)
                            }
                        }
                    }
                    AppMode.SELLER -> {
                        SellerDashboardScreen(viewModel = viewModel)
                    }
                    AppMode.ADMIN -> {
                        AdminDashboardScreen(viewModel = viewModel)
                    }
                }
            }
        }
    }
}
