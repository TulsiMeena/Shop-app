package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.data.model.FashionCategories

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val category: String,
    val genderTag: String = "UNISEX",
    val priceInr: Int,
    val discountedPriceInr: Int? = null,
    val sizesCsv: String = "S,M,L,XL",
    val description: String,
    val imageKey: String,
    val fabricNote: String = "Signature Atelier Craft",
    val isTrending: Boolean = false,
    val isNewArrival: Boolean = false,
    val isBestSeller: Boolean = false,
    val isSpecialOffer: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
) {
    val hasDiscount: Boolean
        get() = discountedPriceInr != null && discountedPriceInr in 1 until priceInr

    val effectivePriceInr: Int
        get() = if (hasDiscount) discountedPriceInr!! else priceInr

    val discountPercent: Int
        get() = if (hasDiscount && priceInr > 0) {
            (((priceInr - discountedPriceInr!!) * 100.0) / priceInr).toInt().coerceIn(1, 95)
        } else 0

    val sizesList: List<String>
        get() = sizesCsv.split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .ifEmpty { listOf("Free Size") }

    fun matchesCategory(categoryName: String): Boolean {
        if (category.equals(categoryName, ignoreCase = true)) return true
        return when (categoryName) {
            FashionCategories.MENS_WEAR -> genderTag.equals("MEN", ignoreCase = true)
            FashionCategories.WOMENS_WEAR -> genderTag.equals("WOMEN", ignoreCase = true)
            else -> false
        }
    }
}

@Entity(tableName = "cart_items")
data class CartItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val productId: Long,
    val selectedSize: String,
    val quantity: Int,
    val addedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "wishlist_items")
data class WishlistItemEntity(
    @PrimaryKey val productId: Long,
    val addedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "store_info")
data class StoreInfoEntity(
    @PrimaryKey val id: Int = 1,
    val storeName: String,
    val tagline: String,
    val address: String,
    val openingHours: String,
    val phone: String,
    val instagram: String,
    val adminPin: String = "1234"
)
