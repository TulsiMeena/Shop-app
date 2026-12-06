package com.example

import android.content.Context
import android.content.Intent
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.ProductEntity
import com.example.data.local.RoyalFashionDatabase
import com.example.data.model.FashionCategories
import com.example.data.repository.FashionRepository
import com.example.ui.RoyalFashionApp
import com.example.ui.theme.RoyalFashionTheme
import com.example.ui.viewmodel.RoyalFashionViewModel
import com.example.util.ExternalActionHelper
import com.example.util.WhatsAppEnquiryBuilder
import com.example.util.WhatsAppLaunchResult
import com.example.util.formatInr
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private lateinit var context: Context
    private lateinit var database: RoyalFashionDatabase
    private lateinit var repository: FashionRepository

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        database = RoyalFashionDatabase.createInMemory(context)
        repository = FashionRepository(database.fashionDao())
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun appNameAndSeedCatalogue_areProperlyConfigured() = runTest {
        assertEquals("Royal Fashion", context.getString(R.string.app_name))

        repository.ensureSeeded()
        val products = repository.products.first()
        val store = repository.storeInfo.first()

        // 20 realistic sample products, each with its own unique image
        assertEquals(20, products.size)
        assertEquals(20, products.map { it.imageKey }.toSet().size)

        // All 8 required categories have matching products
        FashionCategories.names.forEach { categoryName ->
            val matching = products.filter { it.matchesCategory(categoryName) }
            assertTrue("Expected products in category $categoryName", matching.isNotEmpty())
        }

        // Default demo store information
        assertEquals("ROYAL FASHION", store.storeName)
        assertEquals("Main Market, Jaipur, Rajasthan", store.address)
        assertEquals("10 AM – 9 PM", store.openingHours)
        assertEquals("+91 9000000000", store.phone)
        assertEquals("@royalfashion_demo", store.instagram)
    }

    @Test
    fun cartCalculationsAndWishlistPersistence_workAccurately() = runTest {
        repository.ensureSeeded()
        val products = repository.products.first()
        val first = products[0]  // MRP 9499, discounted 7499
        val second = products[2] // MRP 3199, discounted 2499

        // Cart add, increment, subtotal, savings, and removal
        repository.addToCart(first.id, "L", 2)
        repository.addToCart(second.id, "M", 1)

        var summary = repository.cartSummary.first()
        assertEquals(3, summary.totalItemCount)
        assertEquals(first.effectivePriceInr * 2 + second.effectivePriceInr, summary.subtotalInr)
        assertEquals(summary.subtotalInr, summary.totalInr)
        assertEquals(
            (first.priceInr - first.effectivePriceInr) * 2 + (second.priceInr - second.effectivePriceInr),
            summary.totalSavingsInr
        )

        // Update quantity and remove
        val firstCartItemId = summary.items.first { it.product.id == first.id }.cartItemId
        repository.updateCartQuantity(firstCartItemId, 1)
        summary = repository.cartSummary.first()
        assertEquals(2, summary.totalItemCount)

        repository.clearCart()
        assertTrue(repository.cartSummary.first().isEmpty)

        // Wishlist toggle persistence
        val added = repository.toggleWishlist(first.id)
        assertTrue(added)
        assertTrue(first.id in repository.wishlistIds.first())

        val removed = repository.toggleWishlist(first.id)
        assertFalse(removed)
        assertFalse(first.id in repository.wishlistIds.first())
    }

    @Test
    fun adminCrudAndStoreEditing_persistInLocalRoomDb() = runTest {
        repository.ensureSeeded()

        // Edit store info
        val updatedStore = repository.storeInfo.first().copy(
            storeName = "JAIPUR ROYAL COUTURE",
            phone = "+91 9829012345",
            address = "MI Road, Jaipur, Rajasthan",
            instagram = "@jaipurroyal",
            openingHours = "11 AM – 10 PM"
        )
        repository.updateStoreInfo(updatedStore)
        val loadedStore = repository.storeInfo.first()
        assertEquals("JAIPUR ROYAL COUTURE", loadedStore.storeName)
        assertEquals("MI Road, Jaipur, Rajasthan", loadedStore.address)

        // Add new product
        val insertedId = repository.saveProduct(
            ProductEntity(
                name = "Jaipur Emerald Silk Kurta",
                category = FashionCategories.ETHNIC_WEAR,
                genderTag = "MEN",
                priceInr = 4999,
                discountedPriceInr = 3999,
                sizesCsv = "M,L,XL",
                description = "Limited edition festive kurta.",
                imageKey = "img_prod_13"
            )
        )
        assertEquals(21, repository.products.first().size)

        // Edit product
        val addedProduct = repository.products.first().first { it.id == insertedId }
        repository.saveProduct(addedProduct.copy(name = "Jaipur Royal Silk Kurta", priceInr = 5499))
        assertEquals("Jaipur Royal Silk Kurta", repository.products.first().first { it.id == insertedId }.name)

        // Delete product cascades from cart & wishlist
        repository.addToCart(insertedId, "L", 1)
        repository.toggleWishlist(insertedId)
        repository.deleteProduct(insertedId)

        assertEquals(20, repository.products.first().size)
        assertTrue(repository.cartSummary.first().isEmpty)
        assertFalse(insertedId in repository.wishlistIds.first())
    }

    @Test
    fun whatsAppAndGoogleMapsIntents_formatCorrectlyAndHandleFallbacks() = runTest {
        repository.ensureSeeded()
        val product = repository.products.first().first()

        val message = WhatsAppEnquiryBuilder.buildProductEnquiry(
            storeName = "ROYAL FASHION",
            product = product,
            selectedSize = "L",
            quantity = 2
        )
        assertTrue(message.contains(product.name))
        assertTrue(message.contains(formatInr(product.effectivePriceInr)))
        assertTrue(message.contains("Selected Size: L"))
        assertTrue(message.contains("Quantity: 2"))

        val waIntent = ExternalActionHelper.createWhatsAppIntent("+91 9000000000", message)
        assertEquals(Intent.ACTION_VIEW, waIntent.action)
        assertTrue(waIntent.data.toString().startsWith("https://wa.me/919000000000?text="))

        // In Robolectric default environment with no WhatsApp or browser installed, fallback is returned gracefully
        val launchResult = ExternalActionHelper.launchWhatsApp(context, "+91 9000000000", message)
        assertTrue(launchResult is WhatsAppLaunchResult.FallbackRequired)

        // Google Maps intents
        val mapsGeoIntent = ExternalActionHelper.createMapsIntent("Main Market, Jaipur, Rajasthan")
        assertEquals(Intent.ACTION_VIEW, mapsGeoIntent.action)
        assertTrue(mapsGeoIntent.data.toString().startsWith("geo:0,0?q="))

        val mapsWebIntent = ExternalActionHelper.createMapsWebIntent("Main Market, Jaipur, Rajasthan")
        assertTrue(mapsWebIntent.data.toString().contains("google.com/maps/search"))
    }

    @Test
    fun composeNavigationAndEndToEndShoppingJourney_workAcrossAllTabs() {
        val viewModel = RoyalFashionViewModel(repository)

        composeTestRule.setContent {
            RoyalFashionTheme {
                RoyalFashionApp(
                    viewModel = viewModel,
                    showLaunchSplash = false
                )
            }
        }
        composeTestRule.waitForIdle()

        // Home screen renders brand and hero banner
        composeTestRule.onNodeWithTag("home_search_input").assertIsDisplayed()
        composeTestRule.onNodeWithTag("home_hero_banner").assertIsDisplayed()

        // Navigate to Categories tab and verify Men's Wear card
        composeTestRule.onNodeWithTag("nav_categories").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("category_card_Men's Wear").assertIsDisplayed()

        // Navigate to Wishlist tab (initially empty)
        composeTestRule.onNodeWithTag("nav_wishlist").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("wishlist_empty_state").assertIsDisplayed()

        // Navigate to Cart tab (initially empty)
        composeTestRule.onNodeWithTag("nav_cart").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("cart_empty_state").assertIsDisplayed()

        // Navigate to Profile / Store Info tab and verify store details + Admin PIN unlock
        composeTestRule.onNodeWithTag("nav_profile").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("store_info_name").assertIsDisplayed()
        composeTestRule.onNodeWithTag("open_store_location_button").performScrollTo().assertIsDisplayed()

        composeTestRule.onNodeWithTag("open_admin_panel_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("admin_pin_input").performTextInput("1234")
        composeTestRule.onNodeWithTag("admin_unlock_button").performClick()
        composeTestRule.waitForIdle()

        // Admin panel is unlocked and displays Store Details & Catalogue tabs
        composeTestRule.onNodeWithTag("admin_tab_store").assertIsDisplayed()
        composeTestRule.onNodeWithTag("admin_tab_products").assertIsDisplayed()
        composeTestRule.onNodeWithTag("admin_store_name_input").assertIsDisplayed()

        // Navigate back, open Men's Wear category -> open Product Details -> Add to Cart -> Verify Cart
        composeTestRule.onNodeWithTag("admin_back_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("nav_categories").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("category_card_Men's Wear").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("category_products_grid").assertIsDisplayed()
        composeTestRule.onNodeWithText("Maharaja Noir Bandhgala Blazer").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("detail_product_name").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("detail_add_to_cart_button").performClick()
        composeTestRule.waitUntil(timeoutMillis = 5000) {
            viewModel.uiState.value.cartSummary.totalItemCount > 0
        }

        composeTestRule.onNodeWithTag("detail_back_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("category_back_button").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("nav_cart").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("cart_items_list").assertIsDisplayed()
        composeTestRule.onNodeWithText("Maharaja Noir Bandhgala Blazer").assertIsDisplayed()
    }
}
