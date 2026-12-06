package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.local.ProductEntity
import com.example.data.local.StoreInfoEntity
import com.example.data.model.FashionCategories
import com.example.data.model.ProductImageCatalog
import com.example.ui.theme.SoftChampagne
import com.example.ui.viewmodel.RoyalFashionUiState
import com.example.util.formatInr

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminScreen(
    uiState: RoyalFashionUiState,
    onBack: () -> Unit,
    onVerifyPin: (String) -> Boolean,
    onLockPanel: () -> Unit,
    onSaveStoreInfo: (StoreInfoEntity) -> Unit,
    onSaveProduct: (ProductEntity) -> Unit,
    onDeleteProduct: (ProductEntity) -> Unit,
    onResetDemoData: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var editingProduct by remember { mutableStateOf<ProductEntity?>(null) }
    var isCreatingNewProduct by remember { mutableStateOf(false) }
    var productPendingDelete by remember { mutableStateOf<ProductEntity?>(null) }
    var showResetConfirm by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Demo Management",
                            style = MaterialTheme.typography.headlineSmall
                        )
                        Text(
                            text = if (uiState.adminUnlocked) "Changes persist locally" else "PIN Protected",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("admin_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Navigate back"
                        )
                    }
                },
                actions = {
                    if (uiState.adminUnlocked) {
                        IconButton(
                            onClick = onLockPanel,
                            modifier = Modifier.testTag("admin_lock_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Lock,
                                contentDescription = "Lock admin panel"
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        if (!uiState.adminUnlocked) {
            AdminPinGate(
                onVerifyPin = onVerifyPin,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            )
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = MaterialTheme.colorScheme.background
                ) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = { Text(stringResource(R.string.admin_tab_store)) },
                        modifier = Modifier.testTag("admin_tab_store")
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = { Text("${stringResource(R.string.admin_tab_products)} (${uiState.products.size})") },
                        modifier = Modifier.testTag("admin_tab_products")
                    )
                }

                if (selectedTab == 0) {
                    AdminStoreInfoEditor(
                        storeInfo = uiState.storeInfo,
                        onSave = onSaveStoreInfo,
                        onRequestReset = { showResetConfirm = true },
                        modifier = Modifier.weight(1f)
                    )
                } else {
                    AdminProductsManager(
                        products = uiState.products,
                        onAddProduct = {
                            isCreatingNewProduct = true
                            editingProduct = ProductEntity(
                                id = 0L,
                                name = "",
                                category = FashionCategories.MENS_WEAR,
                                genderTag = "MEN",
                                priceInr = 2999,
                                discountedPriceInr = null,
                                sizesCsv = "S,M,L,XL",
                                description = "",
                                imageKey = "img_prod_01",
                                fabricNote = "Signature Atelier Craft",
                                isTrending = true,
                                isNewArrival = true
                            )
                        },
                        onEditProduct = { product ->
                            isCreatingNewProduct = false
                            editingProduct = product
                        },
                        onDeleteProduct = { product ->
                            productPendingDelete = product
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }

    // Add / Edit Product Modal Dialog
    editingProduct?.let { productToEdit ->
        ProductEditorDialog(
            initialProduct = productToEdit,
            isNew = isCreatingNewProduct,
            onDismiss = { editingProduct = null },
            onSave = { updated ->
                onSaveProduct(updated)
                editingProduct = null
            }
        )
    }

    // Confirm Delete Product
    productPendingDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { productPendingDelete = null },
            title = { Text("Delete Product?") },
            text = { Text("Remove \"${target.name}\" from the local demo catalogue? This also removes it from the bag and wishlist.") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteProduct(target)
                        productPendingDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.testTag("confirm_delete_product_button")
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { productPendingDelete = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Confirm Reset Demo Data
    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = { Text("Reset Demo Data?") },
            text = { Text("This restores the original 20 Royal Fashion products and Jaipur flagship demo store details.") },
            confirmButton = {
                Button(
                    onClick = {
                        onResetDemoData()
                        showResetConfirm = false
                    },
                    modifier = Modifier.testTag("confirm_reset_demo_button")
                ) {
                    Text("Reset")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun AdminPinGate(
    onVerifyPin: (String) -> Boolean,
    modifier: Modifier = Modifier
) {
    var pin by remember { mutableStateOf("") }
    var showError by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 440.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(60.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.Lock,
                            contentDescription = null,
                            tint = SoftChampagne,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }

                Text(
                    text = stringResource(R.string.admin_pin_title),
                    style = MaterialTheme.typography.headlineSmall
                )
                Text(
                    text = stringResource(R.string.admin_pin_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Text(
                        text = stringResource(R.string.admin_pin_hint),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }

                OutlinedTextField(
                    value = pin,
                    onValueChange = { value ->
                        if (value.length <= 6 && value.all { it.isDigit() }) {
                            pin = value
                            showError = false
                        }
                    },
                    label = { Text("Enter Demo PIN") },
                    singleLine = true,
                    isError = showError,
                    supportingText = if (showError) {
                        { Text(stringResource(R.string.admin_pin_error)) }
                    } else null,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_pin_input")
                )

                Button(
                    onClick = {
                        val ok = onVerifyPin(pin)
                        showError = !ok
                    },
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(vertical = 14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_unlock_button")
                ) {
                    Text(
                        text = stringResource(R.string.admin_unlock),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

@Composable
private fun AdminStoreInfoEditor(
    storeInfo: StoreInfoEntity,
    onSave: (StoreInfoEntity) -> Unit,
    onRequestReset: () -> Unit,
    modifier: Modifier = Modifier
) {
    var storeName by remember(storeInfo) { mutableStateOf(storeInfo.storeName) }
    var tagline by remember(storeInfo) { mutableStateOf(storeInfo.tagline) }
    var phone by remember(storeInfo) { mutableStateOf(storeInfo.phone) }
    var address by remember(storeInfo) { mutableStateOf(storeInfo.address) }
    var instagram by remember(storeInfo) { mutableStateOf(storeInfo.instagram) }
    var openingHours by remember(storeInfo) { mutableStateOf(storeInfo.openingHours) }
    var validationError by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 640.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            OutlinedTextField(
                value = storeName,
                onValueChange = { storeName = it; validationError = null },
                label = { Text("Store Name") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admin_store_name_input")
            )
            OutlinedTextField(
                value = tagline,
                onValueChange = { tagline = it },
                label = { Text("Tagline") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admin_store_tagline_input")
            )
            OutlinedTextField(
                value = phone,
                onValueChange = { phone = it; validationError = null },
                label = { Text("Phone / WhatsApp Number") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admin_store_phone_input")
            )
            OutlinedTextField(
                value = address,
                onValueChange = { address = it; validationError = null },
                label = { Text("Store Address (used for Google Maps)") },
                minLines = 2,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admin_store_address_input")
            )
            OutlinedTextField(
                value = instagram,
                onValueChange = { instagram = it },
                label = { Text("Instagram Username") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admin_store_instagram_input")
            )
            OutlinedTextField(
                value = openingHours,
                onValueChange = { openingHours = it },
                label = { Text("Opening Hours") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admin_store_hours_input")
            )

            if (validationError != null) {
                Text(
                    text = validationError!!,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Button(
                onClick = {
                    if (storeName.isBlank() || phone.isBlank() || address.isBlank()) {
                        validationError = "Store name, phone number, and address are required."
                    } else {
                        onSave(
                            storeInfo.copy(
                                storeName = storeName.trim(),
                                tagline = tagline.trim().ifBlank { "Your Style, Your Identity" },
                                phone = phone.trim(),
                                address = address.trim(),
                                instagram = instagram.trim(),
                                openingHours = openingHours.trim().ifBlank { "10 AM – 9 PM" }
                            )
                        )
                    }
                },
                shape = RoundedCornerShape(14.dp),
                contentPadding = PaddingValues(vertical = 15.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admin_save_store_button")
            ) {
                Text(
                    text = stringResource(R.string.admin_save_changes),
                    style = MaterialTheme.typography.labelLarge
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            OutlinedButton(
                onClick = onRequestReset,
                shape = RoundedCornerShape(14.dp),
                contentPadding = PaddingValues(vertical = 14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admin_reset_demo_button")
            ) {
                Icon(
                    imageVector = Icons.Outlined.RestartAlt,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = stringResource(R.string.admin_reset_demo))
            }
        }
    }
}

@Composable
private fun AdminProductsManager(
    products: List<ProductEntity>,
    onAddProduct: () -> Unit,
    onEditProduct: (ProductEntity) -> Unit,
    onDeleteProduct: (ProductEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxWidth()
            .testTag("admin_products_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Button(
                onClick = onAddProduct,
                shape = RoundedCornerShape(14.dp),
                contentPadding = PaddingValues(vertical = 14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp)
                    .testTag("admin_add_product_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.admin_add_product),
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }

        items(products, key = { it.id }) { product ->
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp)
                    .testTag("admin_product_row_${product.id}")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Image(
                        painter = painterResource(id = ProductImageCatalog.drawableForKey(product.imageKey)),
                        contentDescription = product.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(64.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                    )

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = product.category.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Text(
                            text = product.name,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (product.hasDiscount) {
                                "${formatInr(product.effectivePriceInr)}  (MRP ${formatInr(product.priceInr)})"
                            } else {
                                formatInr(product.priceInr)
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    IconButton(
                        onClick = { onEditProduct(product) },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("admin_edit_product_${product.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Edit,
                            contentDescription = "Edit ${product.name}",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    IconButton(
                        onClick = { onDeleteProduct(product) },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("admin_delete_product_${product.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.DeleteOutline,
                            contentDescription = "Delete ${product.name}",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ProductEditorDialog(
    initialProduct: ProductEntity,
    isNew: Boolean,
    onDismiss: () -> Unit,
    onSave: (ProductEntity) -> Unit
) {
    var name by remember(initialProduct) { mutableStateOf(initialProduct.name) }
    var category by remember(initialProduct) { mutableStateOf(initialProduct.category) }
    var priceText by remember(initialProduct) { mutableStateOf(initialProduct.priceInr.toString()) }
    var discountText by remember(initialProduct) {
        mutableStateOf(initialProduct.discountedPriceInr?.toString() ?: "")
    }
    var sizesCsv by remember(initialProduct) { mutableStateOf(initialProduct.sizesCsv) }
    var description by remember(initialProduct) { mutableStateOf(initialProduct.description) }
    var imageKey by remember(initialProduct) { mutableStateOf(initialProduct.imageKey) }
    var isTrending by remember(initialProduct) { mutableStateOf(initialProduct.isTrending) }
    var isNewArrival by remember(initialProduct) { mutableStateOf(initialProduct.isNewArrival) }
    var isBestSeller by remember(initialProduct) { mutableStateOf(initialProduct.isBestSeller) }
    var isSpecialOffer by remember(initialProduct) { mutableStateOf(initialProduct.isSpecialOffer) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .widthIn(max = 560.dp)
                .padding(vertical = 24.dp)
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = if (isNew) "Add Demo Product" else "Edit Product",
                    style = MaterialTheme.typography.headlineSmall
                )

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it; errorMsg = null },
                    label = { Text("Product Name") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("editor_product_name")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = priceText,
                        onValueChange = { v -> if (v.all { it.isDigit() }) priceText = v; errorMsg = null },
                        label = { Text("Price (INR)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("editor_product_price")
                    )
                    OutlinedTextField(
                        value = discountText,
                        onValueChange = { v -> if (v.all { it.isDigit() }) discountText = v; errorMsg = null },
                        label = { Text("Offer Price (Optional)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("editor_product_discount")
                    )
                }

                Text(
                    text = "Category",
                    style = MaterialTheme.typography.labelLarge
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FashionCategories.names.forEach { catName ->
                        FilterChip(
                            selected = category == catName,
                            onClick = { category = catName },
                            label = { Text(catName) },
                            modifier = Modifier.testTag("editor_category_$catName")
                        )
                    }
                }

                OutlinedTextField(
                    value = sizesCsv,
                    onValueChange = { sizesCsv = it },
                    label = { Text("Available Sizes (comma separated)") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("editor_product_sizes")
                )

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it; errorMsg = null },
                    label = { Text("Product Description") },
                    minLines = 3,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("editor_product_description")
                )

                Text(
                    text = "Select Studio Photograph",
                    style = MaterialTheme.typography.labelLarge
                )
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(ProductImageCatalog.options, key = { it.key }) { option ->
                        val isSelected = option.key == imageKey
                        Image(
                            painter = painterResource(id = option.resId),
                            contentDescription = option.label,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(64.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .border(
                                    width = if (isSelected) 3.dp else 1.dp,
                                    color = if (isSelected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outlineVariant,
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable { imageKey = option.key }
                        )
                    }
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FlagCheckbox("Trending", isTrending) { isTrending = it }
                    FlagCheckbox("New Arrival", isNewArrival) { isNewArrival = it }
                    FlagCheckbox("Best Seller", isBestSeller) { isBestSeller = it }
                    FlagCheckbox("Special Offer", isSpecialOffer) { isSpecialOffer = it }
                }

                if (errorMsg != null) {
                    Text(
                        text = errorMsg!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            val parsedPrice = priceText.toIntOrNull()
                            val parsedDiscount = discountText.toIntOrNull()
                            when {
                                name.isBlank() -> errorMsg = "Please enter a product name."
                                parsedPrice == null || parsedPrice <= 0 -> errorMsg = "Please enter a valid INR price."
                                parsedDiscount != null && (parsedDiscount <= 0 || parsedDiscount >= parsedPrice) ->
                                    errorMsg = "Offer price must be less than the MRP price."
                                description.isBlank() -> errorMsg = "Please add a short product description."
                                else -> {
                                    val inferredGender = when (category) {
                                        FashionCategories.MENS_WEAR, FashionCategories.SHIRTS, FashionCategories.TSHIRTS, FashionCategories.JEANS -> "MEN"
                                        FashionCategories.WOMENS_WEAR, FashionCategories.DRESSES -> "WOMEN"
                                        else -> initialProduct.genderTag
                                    }
                                    onSave(
                                        initialProduct.copy(
                                            name = name.trim(),
                                            category = category,
                                            genderTag = inferredGender,
                                            priceInr = parsedPrice,
                                            discountedPriceInr = parsedDiscount,
                                            sizesCsv = sizesCsv.trim().ifBlank { "S,M,L,XL" },
                                            description = description.trim(),
                                            imageKey = imageKey,
                                            isTrending = isTrending,
                                            isNewArrival = isNewArrival,
                                            isBestSeller = isBestSeller,
                                            isSpecialOffer = isSpecialOffer || parsedDiscount != null
                                        )
                                    )
                                }
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("editor_save_product_button")
                    ) {
                        Text(if (isNew) "Add Product" else "Save Product")
                    }
                }
            }
        }
    }
}

@Composable
private fun FlagCheckbox(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable { onCheckedChange(!checked) }
            .padding(end = 6.dp)
    ) {
        Checkbox(checked = checked, onCheckedChange = onCheckedChange)
        Text(text = label, style = MaterialTheme.typography.bodySmall)
    }
}
