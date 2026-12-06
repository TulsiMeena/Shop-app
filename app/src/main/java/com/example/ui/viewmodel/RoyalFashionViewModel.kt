package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.ProductEntity
import com.example.data.local.SeedData
import com.example.data.local.StoreInfoEntity
import com.example.data.repository.CartSummary
import com.example.data.repository.FashionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class WhatsAppFallbackState(
    val message: String,
    val phone: String
)

data class RoyalFashionUiState(
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val products: List<ProductEntity> = emptyList(),
    val wishlistIds: Set<Long> = emptySet(),
    val wishlistProducts: List<ProductEntity> = emptyList(),
    val cartSummary: CartSummary = CartSummary(),
    val storeInfo: StoreInfoEntity = SeedData.defaultStoreInfo(),
    val searchQuery: String = "",
    val adminUnlocked: Boolean = false,
    val whatsappFallback: WhatsAppFallbackState? = null,
    val snackbarMessage: String? = null
) {
    val trendingProducts: List<ProductEntity>
        get() = products.filter { it.isTrending }

    val newArrivalProducts: List<ProductEntity>
        get() = products.filter { it.isNewArrival }

    val bestSellerProducts: List<ProductEntity>
        get() = products.filter { it.isBestSeller }

    val specialOfferProducts: List<ProductEntity>
        get() = products.filter { it.isSpecialOffer || it.hasDiscount }

    val searchResults: List<ProductEntity>
        get() {
            val q = searchQuery.trim()
            if (q.isEmpty()) return emptyList()
            return products.filter {
                it.name.contains(q, ignoreCase = true) ||
                    it.category.contains(q, ignoreCase = true) ||
                    it.description.contains(q, ignoreCase = true) ||
                    it.fabricNote.contains(q, ignoreCase = true)
            }
        }

    fun productsForCategory(categoryName: String): List<ProductEntity> =
        products.filter { it.matchesCategory(categoryName) }
}

private data class LocalTransientState(
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val searchQuery: String = "",
    val adminUnlocked: Boolean = false,
    val whatsappFallback: WhatsAppFallbackState? = null,
    val snackbarMessage: String? = null
)

class RoyalFashionViewModel(
    private val repository: FashionRepository
) : ViewModel() {

    private val transientState = MutableStateFlow(LocalTransientState())

    val uiState: StateFlow<RoyalFashionUiState> = combine(
        repository.products,
        repository.wishlistIds,
        repository.wishlistProducts,
        repository.cartSummary,
        repository.storeInfo,
        transientState
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val products = values[0] as List<ProductEntity>
        @Suppress("UNCHECKED_CAST")
        val wishlistIds = values[1] as Set<Long>
        @Suppress("UNCHECKED_CAST")
        val wishlistProducts = values[2] as List<ProductEntity>
        val cartSummary = values[3] as CartSummary
        val storeInfo = values[4] as StoreInfoEntity
        val local = values[5] as LocalTransientState

        RoyalFashionUiState(
            isLoading = local.isLoading && products.isEmpty(),
            errorMessage = local.errorMessage,
            products = products,
            wishlistIds = wishlistIds,
            wishlistProducts = wishlistProducts,
            cartSummary = cartSummary,
            storeInfo = storeInfo,
            searchQuery = local.searchQuery,
            adminUnlocked = local.adminUnlocked,
            whatsappFallback = local.whatsappFallback,
            snackbarMessage = local.snackbarMessage
        )
    }.catch { error ->
        transientState.update {
            it.copy(
                isLoading = false,
                errorMessage = error.message ?: "Unable to load boutique catalogue."
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = RoyalFashionUiState()
    )

    init {
        loadInitialData()
    }

    fun loadInitialData() {
        viewModelScope.launch {
            transientState.update { it.copy(isLoading = true, errorMessage = null) }
            runCatching {
                repository.ensureSeeded()
            }.onSuccess {
                transientState.update { it.copy(isLoading = false) }
            }.onFailure { error ->
                transientState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = error.message ?: "Failed to initialize local store database."
                    )
                }
            }
        }
    }

    fun updateSearchQuery(query: String) {
        transientState.update { it.copy(searchQuery = query) }
    }

    fun clearSearch() {
        transientState.update { it.copy(searchQuery = "") }
    }

    fun toggleWishlist(product: ProductEntity) {
        viewModelScope.launch {
            val added = repository.toggleWishlist(product.id)
            showSnackbar(
                if (added) "Saved \"${product.name}\" to Wishlist"
                else "Removed \"${product.name}\" from Wishlist"
            )
        }
    }

    fun addToCart(product: ProductEntity, selectedSize: String, quantity: Int = 1) {
        viewModelScope.launch {
            repository.addToCart(product.id, selectedSize, quantity)
            showSnackbar("Added ${product.name} ($selectedSize) to Bag")
        }
    }

    fun updateCartQuantity(cartItemId: Long, newQuantity: Int) {
        viewModelScope.launch {
            repository.updateCartQuantity(cartItemId, newQuantity)
        }
    }

    fun removeCartItem(cartItemId: Long) {
        viewModelScope.launch {
            repository.removeCartItem(cartItemId)
            showSnackbar("Removed item from Shopping Bag")
        }
    }

    fun clearCart() {
        viewModelScope.launch {
            repository.clearCart()
            showSnackbar("Shopping Bag cleared")
        }
    }

    fun verifyAdminPin(pinInput: String): Boolean {
        val expected = uiState.value.storeInfo.adminPin
        val matched = pinInput.trim() == expected
        if (matched) {
            transientState.update { it.copy(adminUnlocked = true) }
        }
        return matched
    }

    fun lockAdminPanel() {
        transientState.update { it.copy(adminUnlocked = false) }
    }

    fun saveStoreInfo(info: StoreInfoEntity) {
        viewModelScope.launch {
            repository.updateStoreInfo(info)
            showSnackbar("Store details saved locally")
        }
    }

    fun saveProduct(product: ProductEntity) {
        viewModelScope.launch {
            val isNew = product.id == 0L
            repository.saveProduct(product)
            showSnackbar(if (isNew) "Added \"${product.name}\" to catalogue" else "Updated \"${product.name}\"")
        }
    }

    fun deleteProduct(product: ProductEntity) {
        viewModelScope.launch {
            repository.deleteProduct(product.id)
            showSnackbar("Deleted \"${product.name}\" from catalogue")
        }
    }

    fun resetDemoData() {
        viewModelScope.launch {
            repository.resetDemoData()
            showSnackbar("Demo catalogue and store details restored")
        }
    }

    fun showWhatsAppFallback(message: String, phone: String) {
        transientState.update {
            it.copy(whatsappFallback = WhatsAppFallbackState(message = message, phone = phone))
        }
    }

    fun dismissWhatsAppFallback() {
        transientState.update { it.copy(whatsappFallback = null) }
    }

    fun showSnackbar(message: String) {
        transientState.update { it.copy(snackbarMessage = message) }
    }

    fun consumeSnackbar() {
        transientState.update { it.copy(snackbarMessage = null) }
    }

    class Factory(private val repository: FashionRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return RoyalFashionViewModel(repository) as T
        }
    }
}
