package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Checkroom
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.ProductEntity
import com.example.ui.components.EmptyStateView
import com.example.ui.components.ProductCard
import com.example.ui.viewmodel.RoyalFashionUiState

private enum class ProductSortOption(val label: String) {
    FEATURED("Featured"),
    PRICE_LOW_HIGH("Price: Low to High"),
    PRICE_HIGH_LOW("Price: High to Low"),
    BIGGEST_SAVINGS("Best Offers")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryProductsScreen(
    collectionTitle: String,
    uiState: RoyalFashionUiState,
    onBack: () -> Unit,
    onProductClick: (Long) -> Unit,
    onToggleWishlist: (ProductEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    var sortOption by remember { mutableStateOf(ProductSortOption.FEATURED) }

    val baseProducts = remember(collectionTitle, uiState.products) {
        when (collectionTitle) {
            "All Catalogue" -> uiState.products
            "Trending Now" -> uiState.trendingProducts
            "New Arrivals" -> uiState.newArrivalProducts
            "Best Sellers" -> uiState.bestSellerProducts
            "Special Offers" -> uiState.specialOfferProducts
            else -> uiState.productsForCategory(collectionTitle)
        }
    }

    val sortedProducts = remember(baseProducts, sortOption) {
        when (sortOption) {
            ProductSortOption.FEATURED -> baseProducts
            ProductSortOption.PRICE_LOW_HIGH -> baseProducts.sortedBy { it.effectivePriceInr }
            ProductSortOption.PRICE_HIGH_LOW -> baseProducts.sortedByDescending { it.effectivePriceInr }
            ProductSortOption.BIGGEST_SAVINGS -> baseProducts.sortedByDescending { it.discountPercent }
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = collectionTitle,
                            style = MaterialTheme.typography.headlineSmall
                        )
                        Text(
                            text = "${sortedProducts.size} pieces available",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("category_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Navigate back"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            val columns = when {
                maxWidth >= 900.dp -> 4
                maxWidth >= 600.dp -> 3
                else -> 2
            }
            val horizontalPadding = if (maxWidth >= 600.dp) 24.dp else 16.dp

            Column(modifier = Modifier.fillMaxSize()) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = horizontalPadding, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(ProductSortOption.entries) { option ->
                        FilterChip(
                            selected = sortOption == option,
                            onClick = { sortOption = option },
                            label = { Text(option.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            modifier = Modifier.testTag("sort_chip_${option.name}")
                        )
                    }
                }

                if (sortedProducts.isEmpty()) {
                    EmptyStateView(
                        icon = Icons.Outlined.Checkroom,
                        title = "No pieces in $collectionTitle yet",
                        subtitle = "Explore other collections or add new pieces in Demo Management.",
                        actionLabel = "Go Back",
                        onAction = onBack,
                        modifier = Modifier.weight(1f)
                    )
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(columns),
                        contentPadding = PaddingValues(
                            start = horizontalPadding,
                            end = horizontalPadding,
                            top = 8.dp,
                            bottom = 28.dp
                        ),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .testTag("category_products_grid")
                    ) {
                        items(sortedProducts, key = { it.id }) { product ->
                            ProductCard(
                                product = product,
                                isWishlisted = product.id in uiState.wishlistIds,
                                onOpenDetails = { onProductClick(product.id) },
                                onToggleWishlist = { onToggleWishlist(product) }
                            )
                        }
                    }
                }
            }
        }
    }
}
