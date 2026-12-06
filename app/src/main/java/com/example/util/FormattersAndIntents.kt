package com.example.util

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import com.example.data.local.ProductEntity
import com.example.data.repository.CartSummary
import java.text.NumberFormat
import java.util.Locale

fun formatInr(amount: Int): String {
    val formatter = NumberFormat.getNumberInstance(Locale("en", "IN"))
    return "₹${formatter.format(amount)}"
}

object WhatsAppEnquiryBuilder {

    fun cleanPhoneDigits(phone: String): String {
        val digits = phone.filter { it.isDigit() }
        return if (digits.length == 10) "91$digits" else digits
    }

    fun buildProductEnquiry(
        storeName: String,
        product: ProductEntity,
        selectedSize: String,
        quantity: Int = 1
    ): String {
        val priceText = formatInr(product.effectivePriceInr)
        val mrpNote = if (product.hasDiscount) " (MRP ${formatInr(product.priceInr)})" else ""
        return buildString {
            append("Hello $storeName,\n")
            append("I would like to enquire about the following piece:\n\n")
            append("• Product: ${product.name}\n")
            append("• Price: $priceText$mrpNote\n")
            append("• Selected Size: $selectedSize\n")
            append("• Quantity: $quantity\n\n")
            append("Could you please share availability and boutique styling / delivery details?")
        }
    }

    fun buildCartEnquiry(
        storeName: String,
        cartSummary: CartSummary
    ): String {
        return buildString {
            append("Hello $storeName,\n")
            append("I would like to place a store enquiry for my shopping bag:\n\n")
            cartSummary.items.forEachIndexed { index, item ->
                append("${index + 1}. ${item.product.name} — Size ${item.selectedSize} × ${item.quantity} (${formatInr(item.lineEffectiveTotal)})\n")
            }
            append("\nEstimated Total: ${formatInr(cartSummary.totalInr)}\n")
            if (cartSummary.totalSavingsInr > 0) {
                append("Total Savings: ${formatInr(cartSummary.totalSavingsInr)}\n")
            }
            append("\nPlease confirm availability and next steps.")
        }
    }

    fun buildGeneralEnquiry(storeName: String): String {
        return "Hello $storeName, I am browsing your catalogue app and would love assistance with sizing, new arrivals, or visiting your boutique."
    }

    fun buildWhatsAppUri(phone: String, message: String): Uri {
        val cleanPhone = cleanPhoneDigits(phone)
        val encoded = Uri.encode(message)
        return Uri.parse("https://wa.me/$cleanPhone?text=$encoded")
    }
}

sealed interface WhatsAppLaunchResult {
    data object Launched : WhatsAppLaunchResult
    data class FallbackRequired(val message: String, val phone: String) : WhatsAppLaunchResult
}

object ExternalActionHelper {

    fun createWhatsAppIntent(phone: String, message: String, packageName: String? = null): Intent {
        val uri = WhatsAppEnquiryBuilder.buildWhatsAppUri(phone, message)
        return Intent(Intent.ACTION_VIEW, uri).apply {
            if (!packageName.isNullOrBlank()) {
                setPackage(packageName)
            }
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }

    fun launchWhatsApp(context: Context, phone: String, message: String): WhatsAppLaunchResult {
        val pm = context.packageManager
        val candidates = listOf("com.whatsapp", "com.whatsapp.w4b")
        for (pkg in candidates) {
            val intent = createWhatsAppIntent(phone, message, pkg)
            if (intent.resolveActivity(pm) != null) {
                return try {
                    context.startActivity(intent)
                    WhatsAppLaunchResult.Launched
                } catch (_: ActivityNotFoundException) {
                    continue
                }
            }
        }
        // Fallback: try generic browser wa.me link if available, otherwise return in-app preview fallback
        val webIntent = createWhatsAppIntent(phone, message, null)
        if (webIntent.resolveActivity(pm) != null) {
            return try {
                context.startActivity(webIntent)
                WhatsAppLaunchResult.Launched
            } catch (_: ActivityNotFoundException) {
                WhatsAppLaunchResult.FallbackRequired(message = message, phone = phone)
            }
        }
        return WhatsAppLaunchResult.FallbackRequired(message = message, phone = phone)
    }

    fun createMapsIntent(address: String, preferGoogleMapsPackage: Boolean = true): Intent {
        val encoded = Uri.encode(address)
        val uri = Uri.parse("geo:0,0?q=$encoded")
        return Intent(Intent.ACTION_VIEW, uri).apply {
            if (preferGoogleMapsPackage) {
                setPackage("com.google.android.apps.maps")
            }
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }

    fun createMapsWebIntent(address: String): Intent {
        val encoded = Uri.encode(address)
        val uri = Uri.parse("https://www.google.com/maps/search/?api=1&query=$encoded")
        return Intent(Intent.ACTION_VIEW, uri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }

    fun launchMaps(context: Context, address: String): Boolean {
        val pm = context.packageManager
        val intents = listOf(
            createMapsIntent(address, preferGoogleMapsPackage = true),
            createMapsIntent(address, preferGoogleMapsPackage = false),
            createMapsWebIntent(address)
        )
        for (intent in intents) {
            if (intent.resolveActivity(pm) != null) {
                try {
                    context.startActivity(intent)
                    return true
                } catch (_: ActivityNotFoundException) {
                    continue
                }
            }
        }
        return false
    }

    fun launchDialer(context: Context, phone: String): Boolean {
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${phone.trim()}")).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return try {
            context.startActivity(intent)
            true
        } catch (_: ActivityNotFoundException) {
            false
        }
    }

    fun launchInstagram(context: Context, handle: String): Boolean {
        val username = handle.trim().removePrefix("@")
        val uri = Uri.parse("https://www.instagram.com/$username/")
        val intent = Intent(Intent.ACTION_VIEW, uri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return try {
            context.startActivity(intent)
            true
        } catch (_: ActivityNotFoundException) {
            false
        }
    }
}
