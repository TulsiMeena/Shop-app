package com.example.data.repository

import com.example.data.local.CartItemEntity
import com.example.data.local.FashionDao
import com.example.data.local.ProductEntity
import com.example.data.local.SeedData
import com.example.data.local.StoreInfoEntity
import com.example.data.local.WishlistItemEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

data class CartLineItem(
    val cartItemId: Long,
    val product: ProductEntity,
    val selectedSize: String,
    val quantity: Int
) {
    val lineMrpTotal: Int get() = product.priceInr * quantity
    val lineEffectiveTotal: Int get() = product.effectivePriceInr * quantity
    val lineSavings: Int get() = (lineMrpTotal - lineEffectiveTotal).coerceAtLeast(0)
}

data class CartSummary(
    val items: List<CartLineItem> = emptyList()
) {
    val totalItemCount: Int get() = items.sumOf { it.quantity }
    val mrpSubtotalInr: Int get() = items.sumOf { it.lineMrpTotal }
    val subtotalInr: Int get() = items.sumOf { it.lineEffectiveTotal }
    val totalSavingsInr: Int get() = items.sumOf { it.lineSavings }
    val totalInr: Int get() = subtotalInr
    val isEmpty: Boolean get() = items.isEmpty()
}

class FashionRepository(private val dao: FashionDao) {

    val products: Flow<List<ProductEntity>> = dao.observeAllProducts()

    val wishlistIds: Flow<Set<Long>> = dao.observeWishlistProductIds().map { it.toSet() }

    val wishlistProducts: Flow<List<ProductEntity>> = combine(
        dao.observeAllProducts(),
        dao.observeWishlistProductIds()
    ) { allProducts, wishIds ->
        val byId = allProducts.associateBy { it.id }
        wishIds.mapNotNull { byId[it] }
    }

    val cartSummary: Flow<CartSummary> = combine(
        dao.observeCartItems(),
        dao.observeAllProducts()
    ) { cartItems, allProducts ->
        val byId = allProducts.associateBy { it.id }
        val lines = cartItems.mapNotNull { item ->
            val product = byId[item.productId] ?: return@mapNotNull null
            CartLineItem(
                cartItemId = item.id,
                product = product,
                selectedSize = item.selectedSize,
                quantity = item.quantity
            )
        }
        CartSummary(lines)
    }

    val storeInfo: Flow<StoreInfoEntity> = dao.observeStoreInfo().map {
        it ?: SeedData.defaultStoreInfo()
    }

    fun observeProductById(productId: Long): Flow<ProductEntity?> = dao.observeProductById(productId)

    suspend fun ensureSeeded() {
        if (dao.getProductCount() == 0) {
            dao.insertProducts(SeedData.defaultProducts())
        }
        if (dao.getStoreInfo() == null) {
            dao.upsertStoreInfo(SeedData.defaultStoreInfo())
        }
    }

    suspend fun addToCart(productId: Long, selectedSize: String, quantity: Int = 1) {
        val safeQty = quantity.coerceAtLeast(1)
        val existing = dao.findCartItem(productId, selectedSize)
        if (existing != null) {
            dao.updateCartItemQuantity(existing.id, (existing.quantity + safeQty).coerceAtMost(20))
        } else {
            dao.insertCartItem(
                CartItemEntity(
                    productId = productId,
                    selectedSize = selectedSize,
                    quantity = safeQty.coerceAtMost(20)
                )
            )
        }
    }

    suspend fun updateCartQuantity(cartItemId: Long, newQuantity: Int) {
        if (newQuantity <= 0) {
            dao.deleteCartItemById(cartItemId)
        } else {
            dao.updateCartItemQuantity(cartItemId, newQuantity.coerceAtMost(20))
        }
    }

    suspend fun removeCartItem(cartItemId: Long) {
        dao.deleteCartItemById(cartItemId)
    }

    suspend fun clearCart() {
        dao.clearCart()
    }

    suspend fun toggleWishlist(productId: Long): Boolean {
        return if (dao.isInWishlist(productId)) {
            dao.deleteWishlistItem(productId)
            false
        } else {
            dao.insertWishlistItem(WishlistItemEntity(productId = productId))
            true
        }
    }

    suspend fun saveProduct(product: ProductEntity): Long {
        return if (product.id == 0L) {
            dao.insertProduct(product)
        } else {
            dao.updateProduct(product)
            product.id
        }
    }

    suspend fun deleteProduct(productId: Long) {
        dao.deleteCartItemsForProduct(productId)
        dao.deleteWishlistItem(productId)
        dao.deleteProductById(productId)
    }

    suspend fun updateStoreInfo(info: StoreInfoEntity) {
        dao.upsertStoreInfo(info.copy(id = 1))
    }

    suspend fun resetDemoData() {
        dao.clearCart()
        dao.clearWishlist()
        dao.deleteAllProducts()
        dao.insertProducts(SeedData.defaultProducts())
        dao.upsertStoreInfo(SeedData.defaultStoreInfo())
    }
}
