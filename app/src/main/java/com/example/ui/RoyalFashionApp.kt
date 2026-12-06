package com.example.ui

import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.R
import com.example.ui.components.WhatsAppFallbackDialog
import com.example.ui.screens.AdminScreen
import com.example.ui.screens.CartScreen
import com.example.ui.screens.CategoriesScreen
import com.example.ui.screens.CategoryProductsScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ProductDetailScreen
import com.example.ui.screens.ProfileStoreScreen
import com.example.ui.screens.WishlistScreen
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SoftChampagne
import com.example.ui.viewmodel.RoyalFashionViewModel
import com.example.util.ExternalActionHelper
import com.example.util.WhatsAppEnquiryBuilder
import com.example.util.WhatsAppLaunchResult
import kotlinx.coroutines.delay

object Routes {
    const val HOME = "home"
    const val CATEGORIES = "categories"
    const val WISHLIST = "wishlist"
    const val CART = "cart"
    const val PROFILE = "profile"
    const val ADMIN = "admin"
    const val CATEGORY_PRODUCTS = "category/{collectionName}"
    const val PRODUCT_DETAIL = "product/{productId}"

    fun categoryProducts(collectionName: String): String =
        "category/${Uri.encode(collectionName)}"

    fun productDetail(productId: Long): String = "product/$productId"
}

private data class TopNavItem(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val topNavItems = listOf(
    TopNavItem(Routes.HOME, R.string.nav_home, Icons.Filled.Home, Icons.Outlined.Home, "nav_home"),
    TopNavItem(Routes.CATEGORIES, R.string.nav_categories, Icons.Filled.Category, Icons.Outlined.Category, "nav_categories"),
    TopNavItem(Routes.WISHLIST, R.string.nav_wishlist, Icons.Filled.Favorite, Icons.Outlined.FavoriteBorder, "nav_wishlist"),
    TopNavItem(Routes.CART, R.string.nav_cart, Icons.Filled.ShoppingBag, Icons.Outlined.ShoppingBag, "nav_cart"),
    TopNavItem(Routes.PROFILE, R.string.nav_profile, Icons.Filled.Person, Icons.Outlined.Person, "nav_profile")
)

private val topLevelRoutes = topNavItems.map { it.route }.toSet()

@Composable
fun RoyalFashionApp(
    viewModel: RoyalFashionViewModel,
    showLaunchSplash: Boolean = true
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: Routes.HOME
    val isTopLevel = currentRoute in topLevelRoutes

    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val snackbarHostState = remember { SnackbarHostState() }

    var splashVisible by remember { mutableStateOf(showLaunchSplash) }

    LaunchedEffect(showLaunchSplash) {
        if (showLaunchSplash) {
            delay(850L)
            splashVisible = false
        }
    }

    LaunchedEffect(uiState.snackbarMessage) {
        val message = uiState.snackbarMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(message)
        viewModel.consumeSnackbar()
    }

    fun navigateToTopTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    fun triggerWhatsApp(message: String) {
        val phone = uiState.storeInfo.phone
        when (val result = ExternalActionHelper.launchWhatsApp(context, phone, message)) {
            WhatsAppLaunchResult.Launched -> Unit
            is WhatsAppLaunchResult.FallbackRequired -> {
                viewModel.showWhatsAppFallback(result.message, result.phone)
            }
        }
    }

    fun triggerMaps() {
        val launched = ExternalActionHelper.launchMaps(context, uiState.storeInfo.address)
        if (!launched) {
            viewModel.showSnackbar("Store Address: ${uiState.storeInfo.address}")
        }
    }

    fun triggerDialer() {
        val launched = ExternalActionHelper.launchDialer(context, uiState.storeInfo.phone)
        if (!launched) {
            viewModel.showSnackbar("Boutique Phone: ${uiState.storeInfo.phone}")
        }
    }

    fun triggerInstagram() {
        val launched = ExternalActionHelper.launchInstagram(context, uiState.storeInfo.instagram)
        if (!launched) {
            viewModel.showSnackbar("Instagram: ${uiState.storeInfo.instagram}")
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useNavigationRail = maxWidth >= 840.dp

            Row(modifier = Modifier.fillMaxSize()) {
                if (useNavigationRail && isTopLevel) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .fillMaxHeight()
                            .statusBarsPadding()
                    ) {
                        Spacer(modifier = Modifier.height(16.dp))
                        topNavItems.forEach { item ->
                            val selected = currentRoute == item.route
                            val badgeCount = when (item.route) {
                                Routes.CART -> uiState.cartSummary.totalItemCount
                                Routes.WISHLIST -> uiState.wishlistIds.size
                                else -> 0
                            }
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateToTopTab(item.route) },
                                icon = {
                                    NavBadgedIcon(
                                        icon = if (selected) item.selectedIcon else item.unselectedIcon,
                                        label = stringResource(item.labelRes),
                                        badgeCount = badgeCount
                                    )
                                },
                                label = { Text(stringResource(item.labelRes)) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.onPrimary,
                                    selectedTextColor = MaterialTheme.colorScheme.onSurface,
                                    indicatorColor = MaterialTheme.colorScheme.primary
                                ),
                                modifier = Modifier.testTag(item.testTag)
                            )
                        }
                    }
                }

                Scaffold(
                    modifier = Modifier.weight(1f),
                    containerColor = MaterialTheme.colorScheme.background,
                    contentWindowInsets = WindowInsets.safeDrawing,
                    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                    bottomBar = {
                        if (!useNavigationRail && isTopLevel) {
                            NavigationBar(
                                containerColor = MaterialTheme.colorScheme.surface,
                                tonalElevation = 4.dp
                            ) {
                                topNavItems.forEach { item ->
                                    val selected = currentRoute == item.route
                                    val badgeCount = when (item.route) {
                                        Routes.CART -> uiState.cartSummary.totalItemCount
                                        Routes.WISHLIST -> uiState.wishlistIds.size
                                        else -> 0
                                    }
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { navigateToTopTab(item.route) },
                                        icon = {
                                            NavBadgedIcon(
                                                icon = if (selected) item.selectedIcon else item.unselectedIcon,
                                                label = stringResource(item.labelRes),
                                                badgeCount = badgeCount
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = stringResource(item.labelRes),
                                                style = MaterialTheme.typography.labelSmall,
                                                maxLines = 1
                                            )
                                        },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = MaterialTheme.colorScheme.onPrimary,
                                            selectedTextColor = MaterialTheme.colorScheme.onSurface,
                                            indicatorColor = MaterialTheme.colorScheme.primary,
                                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                        ),
                                        modifier = Modifier.testTag(item.testTag)
                                    )
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = Routes.HOME,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(
                                top = if (isTopLevel) innerPadding.calculateTopPadding() else 0.dp,
                                bottom = if (isTopLevel) innerPadding.calculateBottomPadding() else 0.dp
                            )
                    ) {
                        composable(Routes.HOME) {
                            HomeScreen(
                                uiState = uiState,
                                onSearchChange = viewModel::updateSearchQuery,
                                onClearSearch = viewModel::clearSearch,
                                onCategoryClick = { categoryName ->
                                    navController.navigate(Routes.categoryProducts(categoryName))
                                },
                                onCollectionClick = { collection ->
                                    if (collection == "OPEN_CATEGORIES_TAB") {
                                        navigateToTopTab(Routes.CATEGORIES)
                                    } else {
                                        navController.navigate(Routes.categoryProducts(collection))
                                    }
                                },
                                onProductClick = { productId ->
                                    navController.navigate(Routes.productDetail(productId))
                                },
                                onToggleWishlist = viewModel::toggleWishlist,
                                onWhatsAppEnquiry = {
                                    triggerWhatsApp(
                                        WhatsAppEnquiryBuilder.buildGeneralEnquiry(uiState.storeInfo.storeName)
                                    )
                                },
                                onOpenStoreInfo = { navigateToTopTab(Routes.PROFILE) },
                                onRetryLoad = viewModel::loadInitialData
                            )
                        }

                        composable(Routes.CATEGORIES) {
                            CategoriesScreen(
                                uiState = uiState,
                                onCategoryClick = { categoryName ->
                                    navController.navigate(Routes.categoryProducts(categoryName))
                                }
                            )
                        }

                        composable(Routes.WISHLIST) {
                            WishlistScreen(
                                wishlistProducts = uiState.wishlistProducts,
                                onProductClick = { productId ->
                                    navController.navigate(Routes.productDetail(productId))
                                },
                                onToggleWishlist = viewModel::toggleWishlist,
                                onExploreCatalogue = { navigateToTopTab(Routes.HOME) }
                            )
                        }

                        composable(Routes.CART) {
                            CartScreen(
                                cartSummary = uiState.cartSummary,
                                onProductClick = { productId ->
                                    navController.navigate(Routes.productDetail(productId))
                                },
                                onUpdateQuantity = viewModel::updateCartQuantity,
                                onRemoveItem = viewModel::removeCartItem,
                                onClearCart = viewModel::clearCart,
                                onWhatsAppCartEnquiry = {
                                    triggerWhatsApp(
                                        WhatsAppEnquiryBuilder.buildCartEnquiry(
                                            storeName = uiState.storeInfo.storeName,
                                            cartSummary = uiState.cartSummary
                                        )
                                    )
                                },
                                onContinueShopping = { navigateToTopTab(Routes.HOME) }
                            )
                        }

                        composable(Routes.PROFILE) {
                            ProfileStoreScreen(
                                storeInfo = uiState.storeInfo,
                                totalCatalogueCount = uiState.products.size,
                                wishlistCount = uiState.wishlistIds.size,
                                cartCount = uiState.cartSummary.totalItemCount,
                                onOpenMaps = { triggerMaps() },
                                onWhatsAppEnquiry = {
                                    triggerWhatsApp(
                                        WhatsAppEnquiryBuilder.buildGeneralEnquiry(uiState.storeInfo.storeName)
                                    )
                                },
                                onCallStore = { triggerDialer() },
                                onOpenInstagram = { triggerInstagram() },
                                onOpenAdminPanel = { navController.navigate(Routes.ADMIN) }
                            )
                        }

                        composable(
                            route = Routes.CATEGORY_PRODUCTS,
                            arguments = listOf(navArgument("collectionName") { type = NavType.StringType })
                        ) { entry ->
                            val rawName = entry.arguments?.getString("collectionName") ?: "All Catalogue"
                            val decodedName = Uri.decode(rawName)
                            CategoryProductsScreen(
                                collectionTitle = decodedName,
                                uiState = uiState,
                                onBack = { navController.popBackStack() },
                                onProductClick = { productId ->
                                    navController.navigate(Routes.productDetail(productId))
                                },
                                onToggleWishlist = viewModel::toggleWishlist
                            )
                        }

                        composable(
                            route = Routes.PRODUCT_DETAIL,
                            arguments = listOf(navArgument("productId") { type = NavType.LongType })
                        ) { entry ->
                            val productId = entry.arguments?.getLong("productId") ?: -1L
                            ProductDetailScreen(
                                productId = productId,
                                uiState = uiState,
                                onBack = { navController.popBackStack() },
                                onAddToCart = viewModel::addToCart,
                                onToggleWishlist = viewModel::toggleWishlist,
                                onWhatsAppEnquiry = { product, selectedSize, qty ->
                                    triggerWhatsApp(
                                        WhatsAppEnquiryBuilder.buildProductEnquiry(
                                            storeName = uiState.storeInfo.storeName,
                                            product = product,
                                            selectedSize = selectedSize,
                                            quantity = qty
                                        )
                                    )
                                }
                            )
                        }

                        composable(Routes.ADMIN) {
                            AdminScreen(
                                uiState = uiState,
                                onBack = { navController.popBackStack() },
                                onVerifyPin = viewModel::verifyAdminPin,
                                onLockPanel = viewModel::lockAdminPanel,
                                onSaveStoreInfo = viewModel::saveStoreInfo,
                                onSaveProduct = viewModel::saveProduct,
                                onDeleteProduct = viewModel::deleteProduct,
                                onResetDemoData = viewModel::resetDemoData
                            )
                        }
                    }
                }
            }
        }

        // WhatsApp Unavailable Fallback Dialog
        uiState.whatsappFallback?.let { fallback ->
            WhatsAppFallbackDialog(
                message = fallback.message,
                phone = fallback.phone,
                onCopyMessage = {
                    clipboardManager.setText(AnnotatedString(fallback.message))
                    viewModel.dismissWhatsAppFallback()
                    viewModel.showSnackbar("Enquiry message copied to clipboard")
                },
                onCallStore = {
                    viewModel.dismissWhatsAppFallback()
                    triggerDialer()
                },
                onDismiss = viewModel::dismissWhatsAppFallback
            )
        }

        // Branded Launch Screen Reveal Overlay
        AnimatedVisibility(
            visible = splashVisible,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(ObsidianBlack),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_royal_icon),
                        contentDescription = "Royal Fashion Emblem",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(116.dp)
                            .clip(CircleShape)
                            .border(1.5.dp, SoftChampagne.copy(alpha = 0.7f), CircleShape)
                    )
                    Text(
                        text = uiState.storeInfo.storeName.uppercase(),
                        style = MaterialTheme.typography.headlineLarge.copy(letterSpacing = 4.sp),
                        color = PureWhite
                    )
                    Text(
                        text = uiState.storeInfo.tagline,
                        style = MaterialTheme.typography.bodyMedium.copy(letterSpacing = 1.2.sp),
                        color = SoftChampagne
                    )
                }
            }
        }
    }
}

@Composable
private fun NavBadgedIcon(
    icon: ImageVector,
    label: String,
    badgeCount: Int
) {
    if (badgeCount > 0) {
        BadgedBox(
            badge = {
                Badge(
                    containerColor = MaterialTheme.colorScheme.secondary,
                    contentColor = MaterialTheme.colorScheme.onSecondary
                ) {
                    Text(text = if (badgeCount > 99) "99+" else badgeCount.toString())
                }
            }
        ) {
            Icon(imageVector = icon, contentDescription = label)
        }
    } else {
        Icon(imageVector = icon, contentDescription = label)
    }
}
