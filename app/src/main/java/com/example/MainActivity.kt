package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.CardGiftcard
import androidx.compose.material.icons.outlined.Checkroom
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LocalOffer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.local.ApparelGender
import com.example.data.local.ProductEntity
import com.example.data.local.UserRole
import com.example.ui.BonfreeViewModel
import com.example.ui.components.RewardUnlockCelebrationDialog
import com.example.ui.components.StickyTopNavbar
import com.example.ui.screens.AccountScreen
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.OffersScreen
import com.example.ui.screens.ProductDetailBottomSheet
import com.example.ui.screens.RewardsScreen
import com.example.ui.screens.ShopScreen
import com.example.ui.screens.ShoppingBagBottomSheet
import com.example.ui.theme.BonfreeHubTheme
import com.example.ui.theme.Burgundy
import com.example.ui.theme.BurgundySoft
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.NavyBlue
import com.example.ui.theme.OrangeAccent
import com.example.ui.theme.WarmBeige
import kotlinx.coroutines.delay

object BonfreeRoutes {
    const val HOME = "home"
    const val SHOP = "shop"
    const val OFFERS = "offers"
    const val REWARDS = "rewards"
    const val ACCOUNT = "account"
    const val ADMIN = "admin"
}

private data class NavTabItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BonfreeHubTheme {
                BonfreeHubApp()
            }
        }
    }
}

@Composable
fun BonfreeHubApp(
    viewModel: BonfreeViewModel = viewModel()
) {
    var showSplash by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        delay(550)
        showSplash = false
    }

    Crossfade(
        targetState = showSplash,
        animationSpec = tween(350),
        label = "launchTransition"
    ) { splash ->
        if (splash) {
            BrandLaunchScreen()
        } else {
            BonfreeMainShell(viewModel)
        }
    }
}

@Composable
private fun BrandLaunchScreen() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NavyBlue),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_bonfree_icon_fg),
                contentDescription = "BONFREE HUB Logo",
                modifier = Modifier
                    .size(96.dp)
                    .clip(RoundedCornerShape(24.dp)),
                contentScale = ContentScale.Crop
            )
            Text(
                text = "BONFREE HUB",
                style = MaterialTheme.typography.headlineLarge,
                color = CrispWhite
            )
            Text(
                text = "Everyday Fashion. Great Value.",
                style = MaterialTheme.typography.bodyMedium,
                color = OrangeAccent
            )
        }
    }
}

@Composable
private fun BonfreeMainShell(viewModel: BonfreeViewModel) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: BonfreeRoutes.HOME

    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val customerTransactions by viewModel.customerTransactions.collectAsStateWithLifecycle()
    val allProducts by viewModel.allProducts.collectAsStateWithLifecycle()
    val filteredProducts by viewModel.filteredProducts.collectAsStateWithLifecycle()
    val shopFilter by viewModel.shopFilter.collectAsStateWithLifecycle()
    val activeOffers by viewModel.activeOffers.collectAsStateWithLifecycle()
    val allOffers by viewModel.allOffers.collectAsStateWithLifecycle()
    val activeRewards by viewModel.activeRewards.collectAsStateWithLifecycle()
    val allRewards by viewModel.allRewards.collectAsStateWithLifecycle()
    val loyaltyRules by viewModel.loyaltyRules.collectAsStateWithLifecycle()
    val allCustomers by viewModel.allCustomers.collectAsStateWithLifecycle()
    val recentTransactions by viewModel.recentTransactions.collectAsStateWithLifecycle()
    val adminReportSummary by viewModel.adminReportSummary.collectAsStateWithLifecycle()
    val bagItems by viewModel.bagItems.collectAsStateWithLifecycle()
    val authState by viewModel.authState.collectAsStateWithLifecycle()
    val statusBanner by viewModel.statusBanner.collectAsStateWithLifecycle()
    val celebratedReward by viewModel.unlockedRewardCelebration.collectAsStateWithLifecycle()
    val adminSelectedCustomer by viewModel.adminSelectedCustomer.collectAsStateWithLifecycle()

    var inspectedProduct by remember { mutableStateOf<ProductEntity?>(null) }
    var showBagSheet by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(statusBanner) {
        val msg = statusBanner
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusBanner()
        }
    }

    val navTabs = remember {
        listOf(
            NavTabItem(BonfreeRoutes.HOME, "Home", Icons.Filled.Home, Icons.Outlined.Home),
            NavTabItem(BonfreeRoutes.SHOP, "Shop", Icons.Filled.Checkroom, Icons.Outlined.Checkroom),
            NavTabItem(BonfreeRoutes.OFFERS, "Offers", Icons.Filled.LocalOffer, Icons.Outlined.LocalOffer),
            NavTabItem(BonfreeRoutes.REWARDS, "Rewards", Icons.Filled.CardGiftcard, Icons.Outlined.CardGiftcard),
            NavTabItem(BonfreeRoutes.ACCOUNT, "Account", Icons.Filled.AccountCircle, Icons.Outlined.AccountCircle)
        )
    }

    fun navigateToTab(route: String) {
        navController.navigate(route) {
            popUpTo(BonfreeRoutes.HOME) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    if (currentRoute == BonfreeRoutes.ADMIN) {
        AdminDashboardScreen(
            currentUser = currentUser,
            customers = allCustomers,
            selectedCustomer = adminSelectedCustomer,
            recentTransactions = recentTransactions,
            rewards = allRewards,
            offers = allOffers,
            rules = loyaltyRules,
            reportSummary = adminReportSummary,
            onBack = { navController.popBackStack() },
            onSelectCustomer = viewModel::selectCustomerForAdmin,
            onLookupCustomerQr = viewModel::adminLookupCustomerByQr,
            onAdjustStamps = viewModel::adminAdjustCustomerStamps,
            onSaveReward = viewModel::adminSaveReward,
            onDeleteReward = viewModel::adminDeleteReward,
            onSaveOffer = viewModel::adminSaveOffer,
            onDeleteOffer = viewModel::adminDeleteOffer,
            onUpdateRules = viewModel::adminUpdateLoyaltyRules,
            onAddCatalogProduct = viewModel::adminAddCatalogProduct
        )
    } else {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useNavigationRail = maxWidth >= 700.dp

            Scaffold(
                containerColor = WarmBeige,
                contentWindowInsets = WindowInsets.navigationBars,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                topBar = {
                    StickyTopNavbar(
                        bagCount = bagItems.sumOf { it.quantity },
                        isSignedIn = currentUser != null,
                        isAdmin = currentUser?.role == UserRole.ADMIN,
                        onLogoClick = { navigateToTab(BonfreeRoutes.HOME) },
                        onSearchClick = {
                            viewModel.setGenderFilter("ALL")
                            navigateToTab(BonfreeRoutes.SHOP)
                        },
                        onAccountClick = { navigateToTab(BonfreeRoutes.ACCOUNT) },
                        onBagClick = { showBagSheet = true }
                    )
                },
                bottomBar = {
                    if (!useNavigationRail) {
                        NavigationBar(
                            containerColor = CrispWhite,
                            tonalElevation = 6.dp
                        ) {
                            navTabs.forEach { tab ->
                                val selected = currentRoute == tab.route
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateToTab(tab.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label
                                        )
                                    },
                                    label = { Text(tab.label) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = Burgundy,
                                        selectedTextColor = Burgundy,
                                        indicatorColor = BurgundySoft,
                                        unselectedIconColor = NavyBlue.copy(alpha = 0.7f),
                                        unselectedTextColor = NavyBlue.copy(alpha = 0.7f)
                                    ),
                                    modifier = Modifier.testTag("bottom_nav_${tab.route}")
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useNavigationRail) {
                        NavigationRail(
                            containerColor = CrispWhite,
                            modifier = Modifier.fillMaxHeight()
                        ) {
                            Spacer(modifier = Modifier.height(12.dp))
                            navTabs.forEach { tab ->
                                val selected = currentRoute == tab.route
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { navigateToTab(tab.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label
                                        )
                                    },
                                    label = { Text(tab.label) },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = Burgundy,
                                        selectedTextColor = Burgundy,
                                        indicatorColor = BurgundySoft
                                    )
                                )
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        NavHost(
                            navController = navController,
                            startDestination = BonfreeRoutes.HOME,
                            modifier = Modifier
                                .widthIn(max = 960.dp)
                                .fillMaxSize()
                        ) {
                            composable(BonfreeRoutes.HOME) {
                                HomeScreen(
                                    products = allProducts,
                                    offers = activeOffers,
                                    rules = loyaltyRules,
                                    isSignedIn = currentUser != null,
                                    onExploreMen = {
                                        viewModel.selectCategoryFromHome(ApparelGender.MEN, "All")
                                        navigateToTab(BonfreeRoutes.SHOP)
                                    },
                                    onExploreWomen = {
                                        viewModel.selectCategoryFromHome(ApparelGender.WOMEN, "All")
                                        navigateToTab(BonfreeRoutes.SHOP)
                                    },
                                    onCategorySelected = { gender, category ->
                                        viewModel.selectCategoryFromHome(gender, category)
                                        navigateToTab(BonfreeRoutes.SHOP)
                                    },
                                    onSeeAllNewArrivals = {
                                        viewModel.openNewArrivalsFromHome()
                                        navigateToTab(BonfreeRoutes.SHOP)
                                    },
                                    onProductClick = { inspectedProduct = it },
                                    onQuickAddProduct = { product ->
                                        val defaultSize = product.sizesCsv.split(",").firstOrNull()?.trim() ?: "M"
                                        viewModel.addToBag(product, defaultSize)
                                    },
                                    onOpenOffers = { navigateToTab(BonfreeRoutes.OFFERS) },
                                    onJoinRewards = { navigateToTab(BonfreeRoutes.REWARDS) },
                                    onOpenContact = { navigateToTab(BonfreeRoutes.ACCOUNT) }
                                )
                            }

                            composable(BonfreeRoutes.SHOP) {
                                ShopScreen(
                                    products = filteredProducts,
                                    filter = shopFilter,
                                    onGenderChange = viewModel::setGenderFilter,
                                    onCategoryChange = viewModel::setCategoryFilter,
                                    onSearchChange = viewModel::setSearchQuery,
                                    onNewArrivalsToggle = viewModel::setNewArrivalsOnly,
                                    onProductClick = { inspectedProduct = it },
                                    onQuickAddProduct = { product ->
                                        val defaultSize = product.sizesCsv.split(",").firstOrNull()?.trim() ?: "M"
                                        viewModel.addToBag(product, defaultSize)
                                    }
                                )
                            }

                            composable(BonfreeRoutes.OFFERS) {
                                OffersScreen(
                                    offers = activeOffers,
                                    onCopyPromoCode = viewModel::showMessage,
                                    onGoToRewards = { navigateToTab(BonfreeRoutes.REWARDS) }
                                )
                            }

                            composable(BonfreeRoutes.REWARDS) {
                                RewardsScreen(
                                    currentUser = currentUser,
                                    transactions = customerTransactions,
                                    rewards = activeRewards,
                                    offers = activeOffers,
                                    rules = loyaltyRules,
                                    authState = authState,
                                    onClearAuthError = viewModel::clearAuthError,
                                    onLogin = viewModel::loginCustomer,
                                    onRegister = viewModel::registerCustomer,
                                    onRedeemReward = viewModel::redeemReward,
                                    onOpenOffers = { navigateToTab(BonfreeRoutes.OFFERS) },
                                    onOpenAdminPortal = { navController.navigate(BonfreeRoutes.ADMIN) }
                                )
                            }

                            composable(BonfreeRoutes.ACCOUNT) {
                                AccountScreen(
                                    currentUser = currentUser,
                                    authState = authState,
                                    onClearAuthError = viewModel::clearAuthError,
                                    onGoToRewards = { navigateToTab(BonfreeRoutes.REWARDS) },
                                    onLogout = viewModel::logout,
                                    onAdminLogin = viewModel::loginAdmin,
                                    onOpenAdminDashboard = { navController.navigate(BonfreeRoutes.ADMIN) }
                                )
                            }

                            composable(BonfreeRoutes.ADMIN) {
                                // Handled above outside standard customer bottom-bar shell
                            }
                        }
                    }
                }
            }
        }
    }

    inspectedProduct?.let { product ->
        ProductDetailBottomSheet(
            product = product,
            onAddToBag = viewModel::addToBag,
            onDismiss = { inspectedProduct = null }
        )
    }

    if (showBagSheet) {
        ShoppingBagBottomSheet(
            bagItems = bagItems,
            onUpdateQuantity = viewModel::updateBagQuantity,
            onClearBag = viewModel::clearBag,
            onReserveInStore = {
                showBagSheet = false
                viewModel.showMessage("In-store try-on list saved! Show your Bag & Rewards QR at BONFREE HUB.")
            },
            onDismiss = { showBagSheet = false }
        )
    }

    celebratedReward?.let { reward ->
        RewardUnlockCelebrationDialog(
            reward = reward,
            onDismiss = viewModel::dismissCelebration
        )
    }
}
