package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.LocalOffer
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.ProductEntity
import com.example.data.model.FashionCategories
import com.example.data.model.FashionCategoryInfo
import com.example.data.model.ProductImageCatalog
import com.example.ui.components.EmptyStateView
import com.example.ui.components.ProductCard
import com.example.ui.components.RoyalBrandLogoLockup
import com.example.ui.components.SectionHeaderRow
import com.example.ui.theme.HeritageEmerald
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SoftChampagne
import com.example.ui.viewmodel.RoyalFashionUiState

@Composable
fun HomeScreen(
    uiState: RoyalFashionUiState,
    onSearchChange: (String) -> Unit,
    onClearSearch: () -> Unit,
    onCategoryClick: (String) -> Unit,
    onCollectionClick: (String) -> Unit,
    onProductClick: (Long) -> Unit,
    onToggleWishlist: (ProductEntity) -> Unit,
    onWhatsAppEnquiry: () -> Unit,
    onOpenStoreInfo: () -> Unit,
    onRetryLoad: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (uiState.isLoading) {
        Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.secondary)
                Text(
                    text = "Curating ${uiState.storeInfo.storeName}…",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        return
    }

    if (uiState.errorMessage != null && uiState.products.isEmpty()) {
        EmptyStateView(
            icon = Icons.Outlined.ErrorOutline,
            title = "Something went wrong",
            subtitle = uiState.errorMessage,
            actionLabel = "Retry",
            onAction = onRetryLoad,
            modifier = modifier.fillMaxSize()
        )
        return
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        val gridColumns = when {
            maxWidth >= 900.dp -> 4
            maxWidth >= 600.dp -> 3
            else -> 2
        }
        val horizontalPadding = if (maxWidth >= 600.dp) 24.dp else 16.dp

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("home_scroll_list"),
            contentPadding = PaddingValues(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // Top Editorial Header + Store Location shortcut
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            start = horizontalPadding,
                            end = horizontalPadding,
                            top = 12.dp
                        ),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RoyalBrandLogoLockup(
                        storeName = uiState.storeInfo.storeName,
                        tagline = uiState.storeInfo.tagline,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = onOpenStoreInfo,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("home_store_info_button")
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            modifier = Modifier.size(40.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Outlined.Storefront,
                                    contentDescription = "Store Information",
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Search Bar
            item {
                OutlinedTextField(
                    value = uiState.searchQuery,
                    onValueChange = onSearchChange,
                    placeholder = {
                        Text(
                            text = stringResource(R.string.search_placeholder),
                            style = MaterialTheme.typography.bodyMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Search,
                            contentDescription = "Search",
                            tint = MaterialTheme.colorScheme.secondary
                        )
                    },
                    trailingIcon = {
                        AnimatedVisibility(
                            visible = uiState.searchQuery.isNotEmpty(),
                            enter = fadeIn(),
                            exit = fadeOut()
                        ) {
                            IconButton(
                                onClick = onClearSearch,
                                modifier = Modifier.testTag("clear_search_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Close,
                                    contentDescription = "Clear search"
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = horizontalPadding)
                        .testTag("home_search_input")
                )
            }

            // Active Search Results Mode
            if (uiState.searchQuery.isNotBlank()) {
                val results = uiState.searchResults
                item {
                    SectionHeaderRow(
                        title = "Search Results (${results.size})",
                        subtitle = "Matching \"${uiState.searchQuery.trim()}\"",
                        actionLabel = "Clear",
                        onActionClick = onClearSearch,
                        modifier = Modifier.padding(horizontal = horizontalPadding)
                    )
                }
                if (results.isEmpty()) {
                    item {
                        EmptyStateView(
                            icon = Icons.Outlined.Search,
                            title = stringResource(R.string.no_results_title),
                            subtitle = stringResource(R.string.no_results_subtitle),
                            actionLabel = "Show Full Catalogue",
                            onAction = onClearSearch
                        )
                    }
                } else {
                    val rows = results.chunked(gridColumns)
                    items(rows, key = { row -> row.joinToString("-") { it.id.toString() } }) { rowItems ->
                        ProductGridRow(
                            products = rowItems,
                            columns = gridColumns,
                            wishlistIds = uiState.wishlistIds,
                            onProductClick = onProductClick,
                            onToggleWishlist = onToggleWishlist,
                            modifier = Modifier.padding(horizontal = horizontalPadding)
                        )
                    }
                }
            } else {
                // Hero Editorial Banner
                item {
                    HeroEditorialBanner(
                        storeName = uiState.storeInfo.storeName,
                        onExploreClick = { onCollectionClick("All Catalogue") },
                        modifier = Modifier.padding(horizontal = horizontalPadding)
                    )
                }

                // Shop Categories Strip
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        SectionHeaderRow(
                            title = stringResource(R.string.section_categories),
                            subtitle = "Curated Collections",
                            actionLabel = stringResource(R.string.see_all),
                            onActionClick = { onCollectionClick("OPEN_CATEGORIES_TAB") },
                            modifier = Modifier.padding(horizontal = horizontalPadding)
                        )
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = horizontalPadding),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.testTag("home_categories_row")
                        ) {
                            items(FashionCategories.all, key = { it.name }) { cat ->
                                CategoryPillCard(
                                    category = cat,
                                    onClick = { onCategoryClick(cat.name) }
                                )
                            }
                        }
                    }
                }

                // Trending Now Horizontal Showcase
                if (uiState.trendingProducts.isNotEmpty()) {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            SectionHeaderRow(
                                title = stringResource(R.string.section_trending),
                                subtitle = "Most Desired Pieces",
                                actionLabel = stringResource(R.string.see_all),
                                onActionClick = { onCollectionClick("Trending Now") },
                                modifier = Modifier.padding(horizontal = horizontalPadding)
                            )
                            HorizontalProductStrip(
                                products = uiState.trendingProducts.take(8),
                                wishlistIds = uiState.wishlistIds,
                                horizontalPadding = horizontalPadding,
                                onProductClick = onProductClick,
                                onToggleWishlist = onToggleWishlist
                            )
                        }
                    }
                }

                // Special Offers Editorial Feature + Strip
                if (uiState.specialOfferProducts.isNotEmpty()) {
                    item {
                        SpecialOfferBannerCard(
                            offerCount = uiState.specialOfferProducts.size,
                            onShopOffers = { onCollectionClick("Special Offers") },
                            modifier = Modifier.padding(horizontal = horizontalPadding)
                        )
                    }
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            SectionHeaderRow(
                                title = stringResource(R.string.section_special_offers),
                                subtitle = "Seasonal Atelier Privileges",
                                actionLabel = stringResource(R.string.see_all),
                                onActionClick = { onCollectionClick("Special Offers") },
                                modifier = Modifier.padding(horizontal = horizontalPadding)
                            )
                            HorizontalProductStrip(
                                products = uiState.specialOfferProducts.take(6),
                                wishlistIds = uiState.wishlistIds,
                                horizontalPadding = horizontalPadding,
                                onProductClick = onProductClick,
                                onToggleWishlist = onToggleWishlist
                            )
                        }
                    }
                }

                // New Arrivals
                if (uiState.newArrivalProducts.isNotEmpty()) {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            SectionHeaderRow(
                                title = stringResource(R.string.section_new_arrivals),
                                subtitle = "Fresh From The Atelier",
                                actionLabel = stringResource(R.string.see_all),
                                onActionClick = { onCollectionClick("New Arrivals") },
                                modifier = Modifier.padding(horizontal = horizontalPadding)
                            )
                            HorizontalProductStrip(
                                products = uiState.newArrivalProducts.take(8),
                                wishlistIds = uiState.wishlistIds,
                                horizontalPadding = horizontalPadding,
                                onProductClick = onProductClick,
                                onToggleWishlist = onToggleWishlist
                            )
                        }
                    }
                }

                // Best Sellers Responsive Grid
                if (uiState.bestSellerProducts.isNotEmpty()) {
                    item {
                        SectionHeaderRow(
                            title = stringResource(R.string.section_best_sellers),
                            subtitle = "Client Favourites",
                            actionLabel = stringResource(R.string.see_all),
                            onActionClick = { onCollectionClick("Best Sellers") },
                            modifier = Modifier.padding(horizontal = horizontalPadding)
                        )
                    }
                    val bestSellerRows = uiState.bestSellerProducts.take(6).chunked(gridColumns)
                    items(bestSellerRows, key = { row -> "best_" + row.joinToString("-") { it.id.toString() } }) { rowItems ->
                        ProductGridRow(
                            products = rowItems,
                            columns = gridColumns,
                            wishlistIds = uiState.wishlistIds,
                            onProductClick = onProductClick,
                            onToggleWishlist = onToggleWishlist,
                            modifier = Modifier.padding(horizontal = horizontalPadding)
                        )
                    }
                }

                // WhatsApp Boutique Concierge CTA Card
                item {
                    WhatsAppConciergeCard(
                        storeName = uiState.storeInfo.storeName,
                        address = uiState.storeInfo.address,
                        openingHours = uiState.storeInfo.openingHours,
                        onWhatsAppClick = onWhatsAppEnquiry,
                        modifier = Modifier.padding(horizontal = horizontalPadding)
                    )
                }
            }
        }
    }
}

@Composable
private fun HeroEditorialBanner(
    storeName: String,
    onExploreClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .height(228.dp)
            .testTag("home_hero_banner")
            .clickable(onClick = onExploreClick),
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Image(
                painter = painterResource(id = R.drawable.img_hero_banner),
                contentDescription = "$storeName seasonal lookbook campaign",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            0.0f to ObsidianBlack.copy(alpha = 0.88f),
                            0.52f to ObsidianBlack.copy(alpha = 0.62f),
                            1.0f to Color.Transparent
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(0.68f)
                    .padding(20.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    color = SoftChampagne.copy(alpha = 0.22f),
                    border = BorderStroke(1.dp, SoftChampagne.copy(alpha = 0.5f)),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = stringResource(R.string.hero_eyebrow),
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.2.sp),
                        color = SoftChampagne,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = stringResource(R.string.hero_title),
                        style = MaterialTheme.typography.headlineLarge,
                        color = PureWhite
                    )
                    Button(
                        onClick = onExploreClick,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PureWhite,
                            contentColor = ObsidianBlack
                        ),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                        modifier = Modifier.testTag("hero_explore_button")
                    ) {
                        Text(
                            text = stringResource(R.string.hero_cta),
                            style = MaterialTheme.typography.labelLarge
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoryPillCard(
    category: FashionCategoryInfo,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(88.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp)
            .testTag("home_category_${category.name}")
    ) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            color = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier.size(76.dp)
        ) {
            Image(
                painter = painterResource(id = ProductImageCatalog.drawableForKey(category.imageKey)),
                contentDescription = category.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = category.name,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun HorizontalProductStrip(
    products: List<ProductEntity>,
    wishlistIds: Set<Long>,
    horizontalPadding: androidx.compose.ui.unit.Dp,
    onProductClick: (Long) -> Unit,
    onToggleWishlist: (ProductEntity) -> Unit
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = horizontalPadding),
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        items(products, key = { it.id }) { product ->
            ProductCard(
                product = product,
                isWishlisted = product.id in wishlistIds,
                onOpenDetails = { onProductClick(product.id) },
                onToggleWishlist = { onToggleWishlist(product) },
                modifier = Modifier.width(184.dp)
            )
        }
    }
}

@Composable
fun ProductGridRow(
    products: List<ProductEntity>,
    columns: Int,
    wishlistIds: Set<Long>,
    onProductClick: (Long) -> Unit,
    onToggleWishlist: (ProductEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        products.forEach { product ->
            ProductCard(
                product = product,
                isWishlisted = product.id in wishlistIds,
                onOpenDetails = { onProductClick(product.id) },
                onToggleWishlist = { onToggleWishlist(product) },
                modifier = Modifier.weight(1f)
            )
        }
        repeat((columns - products.size).coerceAtLeast(0)) {
            Spacer(modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun SpecialOfferBannerCard(
    offerCount: Int,
    onShopOffers: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onShopOffers)
            .testTag("special_offer_banner"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.weight(1f)
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(46.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.LocalOffer,
                            contentDescription = null,
                            tint = SoftChampagne,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "FESTIVE PRIVILEGE • UP TO 25% OFF",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Text(
                        text = "$offerCount Curated Pieces on Offer",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = "View special offers",
                tint = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun WhatsAppConciergeCard(
    storeName: String,
    address: String,
    openingHours: String,
    onWhatsAppClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 720.dp),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = ObsidianBlack)
    ) {
        Column(
            modifier = Modifier.padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "BOUTIQUE CONCIERGE • ${storeName.uppercase()}",
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.3.sp),
                color = SoftChampagne
            )
            Text(
                text = stringResource(R.string.whatsapp_concierge_title),
                style = MaterialTheme.typography.headlineMedium,
                color = PureWhite
            )
            Text(
                text = stringResource(R.string.whatsapp_concierge_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = PureWhite.copy(alpha = 0.78f)
            )
            Text(
                text = "$address  •  $openingHours",
                style = MaterialTheme.typography.bodySmall,
                color = SoftChampagne.copy(alpha = 0.88f)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Button(
                onClick = onWhatsAppClick,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = HeritageEmerald,
                    contentColor = PureWhite
                ),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("home_whatsapp_enquiry_button")
            ) {
                Icon(
                    imageVector = Icons.Outlined.ChatBubbleOutline,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.whatsapp_enquiry_cta),
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}
