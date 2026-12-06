package com.example.data.model

import androidx.annotation.DrawableRes
import com.example.R

data class FashionCategoryInfo(
    val name: String,
    val subtitle: String,
    val imageKey: String,
    val accentLabel: String
)

object FashionCategories {
    const val MENS_WEAR = "Men's Wear"
    const val WOMENS_WEAR = "Women's Wear"
    const val SHIRTS = "Shirts"
    const val TSHIRTS = "T-Shirts"
    const val JEANS = "Jeans"
    const val DRESSES = "Dresses"
    const val ETHNIC_WEAR = "Ethnic Wear"
    const val ACCESSORIES = "Accessories"

    val all: List<FashionCategoryInfo> = listOf(
        FashionCategoryInfo(
            name = MENS_WEAR,
            subtitle = "Tailored Bandhgalas, shirts & smart layers",
            imageKey = "img_prod_01",
            accentLabel = "ATELIER MEN"
        ),
        FashionCategoryInfo(
            name = WOMENS_WEAR,
            subtitle = "Refined coats, silk co-ords & evening pieces",
            imageKey = "img_prod_11",
            accentLabel = "ATELIER WOMEN"
        ),
        FashionCategoryInfo(
            name = SHIRTS,
            subtitle = "Crisp pure linen & fine Oxford weaves",
            imageKey = "img_prod_03",
            accentLabel = "SHIRTING"
        ),
        FashionCategoryInfo(
            name = TSHIRTS,
            subtitle = "Heavyweight Supima cotton & knit polos",
            imageKey = "img_prod_05",
            accentLabel = "ESSENTIALS"
        ),
        FashionCategoryInfo(
            name = JEANS,
            subtitle = "Selvedge indigo & tapered charcoal denim",
            imageKey = "img_prod_07",
            accentLabel = "DENIM LAB"
        ),
        FashionCategoryInfo(
            name = DRESSES,
            subtitle = "Pleated champagne silk & evening silhouettes",
            imageKey = "img_prod_09",
            accentLabel = "OCCASION"
        ),
        FashionCategoryInfo(
            name = ETHNIC_WEAR,
            subtitle = "Jaipur Banarasi silk, Chikankari & Sherwanis",
            imageKey = "img_prod_14",
            accentLabel = "HERITAGE"
        ),
        FashionCategoryInfo(
            name = ACCESSORIES,
            subtitle = "Italian leather totes, Pashmina & Kundan",
            imageKey = "img_prod_17",
            accentLabel = "FINISHING"
        )
    )

    val names: List<String> = all.map { it.name }
}

data class ProductImageOption(
    val key: String,
    val label: String,
    @DrawableRes val resId: Int
)

object ProductImageCatalog {
    val options: List<ProductImageOption> = listOf(
        ProductImageOption("img_prod_01", "Black Bandhgala Blazer", R.drawable.img_prod_01),
        ProductImageOption("img_prod_02", "Olive Sand Linen Overshirt", R.drawable.img_prod_02),
        ProductImageOption("img_prod_03", "Ivory Pure Linen Shirt", R.drawable.img_prod_03),
        ProductImageOption("img_prod_04", "Midnight Oxford Shirt", R.drawable.img_prod_04),
        ProductImageOption("img_prod_05", "Sand Supima Crew Tee", R.drawable.img_prod_05),
        ProductImageOption("img_prod_06", "Noir Knit Polo Tee", R.drawable.img_prod_06),
        ProductImageOption("img_prod_07", "Indigo Selvedge Jeans", R.drawable.img_prod_07),
        ProductImageOption("img_prod_08", "Charcoal Tapered Jeans", R.drawable.img_prod_08),
        ProductImageOption("img_prod_09", "Champagne Pleated Midi", R.drawable.img_prod_09),
        ProductImageOption("img_prod_10", "Velvet Noir Wrap Dress", R.drawable.img_prod_10),
        ProductImageOption("img_prod_11", "Camel Tailored Wool Coat", R.drawable.img_prod_11),
        ProductImageOption("img_prod_12", "Ivory Satin Co-ord Set", R.drawable.img_prod_12),
        ProductImageOption("img_prod_13", "Ivory Raw-Silk Nehru Set", R.drawable.img_prod_13),
        ProductImageOption("img_prod_14", "Gold Banarasi Silk Saree", R.drawable.img_prod_14),
        ProductImageOption("img_prod_15", "Pearl Chikankari Anarkali", R.drawable.img_prod_15),
        ProductImageOption("img_prod_16", "Beige Zari Sherwani", R.drawable.img_prod_16),
        ProductImageOption("img_prod_17", "Saddle Tan Leather Tote", R.drawable.img_prod_17),
        ProductImageOption("img_prod_18", "Beige Cashmere Pashmina", R.drawable.img_prod_18),
        ProductImageOption("img_prod_19", "Kundan Gold Jhumka Set", R.drawable.img_prod_19),
        ProductImageOption("img_prod_20", "Leather Belt & Watch", R.drawable.img_prod_20)
    )

    private val mapByKey: Map<String, Int> = options.associate { it.key to it.resId }

    @DrawableRes
    fun drawableForKey(key: String): Int = mapByKey[key] ?: R.drawable.img_prod_01
}
