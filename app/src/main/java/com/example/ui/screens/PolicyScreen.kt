package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.StoreFormat
import com.example.data.StoreSettings
import com.example.ui.components.openExternalUrl
import com.example.ui.theme.GgColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PolicyScreen(
    slug: String,
    settings: StoreSettings,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val title = when (slug) {
        "shipping" -> "Shipping policy"
        "returns" -> "Returns and refunds"
        "privacy" -> "Privacy policy"
        "terms" -> "Terms of service"
        "contact" -> "Contact us"
        else -> "Store information"
    }

    val sections: List<Pair<String, String>> = when (slug) {
        "shipping" -> listOf(
            "Overview" to "We ship across India through our courier and fulfilment partners. Your order is packed and dispatched from a partner warehouse.",
            "Delivery time" to "Most orders arrive in ${settings.deliveryEstimate} after the order is confirmed. Remote areas can take longer.",
            "Shipping charges" to "Shipping is ${if (settings.shippingFee > 0) StoreFormat.inr(settings.shippingFee) else "free"}" +
                (if (settings.freeShippingAbove > 0) " and free on orders of ${StoreFormat.inr(settings.freeShippingAbove)} or more." else ".") +
                (if (settings.codEnabled && settings.codFee > 0) " Cash on Delivery adds ${StoreFormat.inr(settings.codFee)}." else ""),
            "Tracking" to "Once your order ships, the courier name and tracking number appear on your order page.",
            "Cash on Delivery" to "We may call or message you to confirm a Cash on Delivery order before it ships. If we cannot reach you, we may cancel the order.",
            "Undeliverable areas" to "If a courier cannot reach your pincode, we will contact you and refund any amount you paid."
        )
        "returns" -> listOf(
            "Return window" to if (settings.returnWindowDays > 0) {
                "You can ask for a return or replacement within ${settings.returnWindowDays} days of delivery if your item is damaged, defective or not what you ordered."
            } else {
                "Please contact us as soon as you receive a damaged, defective or wrong item."
            },
            "How to ask for a return" to "• Contact us with your order number and a short description.\n• Share clear photos or an unboxing video showing the issue.\n• Keep the product, accessories and packaging until we reply.",
            "What we can accept" to "Items damaged on arrival, not working, or different from what you ordered. Items misused or damaged after delivery cannot be accepted.",
            "Refunds" to "After approval, we send a replacement or refund to your original payment method. For COD orders, we refund via UPI or bank transfer."
        )
        "privacy" -> listOf(
            "Data we collect" to "Your name, mobile number, email (if provided), delivery address, order details and payment status.",
            "How we use it" to "To confirm and deliver your order, show progress updates, and help you if something goes wrong.",
            "Payments" to "We do not see or store card details. For UPI payments, we store the transaction reference (UTR) you submit.",
            "On this device" to "This app stores your catalog, cart, account, orders, and last delivery details locally on your device."
        )
        "terms" -> listOf(
            "Orders and prices" to "By placing an order on ${settings.storeName} you agree to these terms. All prices are in Indian rupees (INR). An order is confirmed only after we accept it.",
            "Product information" to "Photos and descriptions are for guidance. Colours, packaging and minor details can differ slightly.",
            "Liability" to "Our liability for any order is limited to the amount you paid for it.",
            "Governing law" to "These terms are governed by the laws of India."
        )
        else -> listOf(
            "Get in touch" to "We're here to help with orders, deliveries and returns. Please keep your order number ready."
        )
    }

    Scaffold(
        containerColor = GgColors.Paper,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White),
                title = { Text(title) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { pad ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(pad),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            sections.forEach { (heading, body) ->
                item {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color.White,
                        border = BorderStroke(1.dp, GgColors.Line)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(heading, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = GgColors.Ink)
                            Text(body, style = MaterialTheme.typography.bodyMedium, color = GgColors.Ink)
                        }
                    }
                }
            }
            if (slug in listOf("contact", "returns", "privacy")) {
                item {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color.White,
                        border = BorderStroke(1.dp, GgColors.Line)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("Contact details", style = MaterialTheme.typography.titleMedium, color = GgColors.Ink)
                            if (settings.supportEmail.isNotBlank()) {
                                Text(
                                    "Email: ${settings.supportEmail}",
                                    color = GgColors.Blue,
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.clickable {
                                        openExternalUrl(context, "mailto:${settings.supportEmail}")
                                    }.padding(vertical = 4.dp)
                                )
                            }
                            if (settings.supportPhone.isNotBlank()) {
                                Text(
                                    "Phone: ${settings.supportPhone}",
                                    color = GgColors.Blue,
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.clickable {
                                        openExternalUrl(context, "tel:${settings.supportPhone}")
                                    }.padding(vertical = 4.dp)
                                )
                            }
                            if (settings.whatsapp.isNotBlank()) {
                                Text(
                                    "WhatsApp: +${settings.whatsapp}",
                                    color = GgColors.WhatsAppGreen,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                    modifier = Modifier.clickable {
                                        openExternalUrl(context, "https://wa.me/${settings.whatsapp}")
                                    }.padding(vertical = 4.dp)
                                )
                            }
                            if (settings.businessAddress.isNotBlank()) {
                                Text("Address: ${settings.businessAddress}", style = MaterialTheme.typography.bodyMedium)
                            }
                            if (settings.supportEmail.isBlank() && settings.supportPhone.isBlank() &&
                                settings.whatsapp.isBlank() && settings.businessAddress.isBlank()
                            ) {
                                Text("Contact details will be added soon.", style = MaterialTheme.typography.bodyMedium, color = GgColors.Muted)
                            }
                        }
                    }
                }
            }
        }
    }
}
