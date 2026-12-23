package com.example.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class SeedPayload(
    val settings: List<SeedSetting> = emptyList(),
    val categories: List<SeedCategory> = emptyList(),
    val products: List<SeedProduct> = emptyList()
)

@Serializable
data class SeedSetting(val key: String, val value: String)

@Serializable
data class SeedCategory(
    val id: Int,
    val name: String,
    val slug: String,
    val icon: String = "📦"
)

@Serializable
data class SeedProduct(
    val id: Int,
    val name: String,
    val slug: String,
    val description: String = "",
    val highlights: String = "",
    @SerialName("category_id") val categoryId: Int? = null,
    val price: Int,
    val mrp: Int? = null,
    val cost: Int? = null,
    val stock: Int? = null,
    val images: String = "",
    val icon: String = "📦",
    @SerialName("supplier_name") val supplierName: String = "",
    @SerialName("supplier_url") val supplierUrl: String = "",
    val featured: Int = 0,
    val active: Int = 1
)

data class StoreSettings(
    val storeName: String = "GadgetGully",
    val tagline: String = "Smart gadgets & accessories, delivered across India",
    val announcement: String = "Free shipping on orders above ₹999. Cash on Delivery available.",
    val upiId: String = "",
    val whatsapp: String = "",
    val supportEmail: String = "",
    val supportPhone: String = "",
    val businessAddress: String = "",
    val deliveryEstimate: String = "7-12 business days",
    val shippingFee: Int = 60,
    val freeShippingAbove: Int = 999,
    val codEnabled: Boolean = true,
    val codFee: Int = 40,
    val prepaidDiscountPct: Int = 0,
    val returnWindowDays: Int = 7
) {
    val upiEnabled: Boolean get() = upiId.isNotBlank()

    fun toMap(): Map<String, String> = mapOf(
        "store_name" to storeName,
        "tagline" to tagline,
        "announcement" to announcement,
        "upi_id" to upiId,
        "whatsapp" to whatsapp,
        "support_email" to supportEmail,
        "support_phone" to supportPhone,
        "business_address" to businessAddress,
        "delivery_estimate" to deliveryEstimate,
        "shipping_fee" to shippingFee.toString(),
        "free_shipping_above" to freeShippingAbove.toString(),
        "cod_enabled" to if (codEnabled) "1" else "0",
        "cod_fee" to codFee.toString(),
        "prepaid_discount_pct" to prepaidDiscountPct.toString(),
        "return_window_days" to returnWindowDays.toString()
    )

    companion object {
        fun fromMap(map: Map<String, String>): StoreSettings {
            val d = StoreSettings()
            return StoreSettings(
                storeName = map["store_name"]?.ifBlank { d.storeName } ?: d.storeName,
                tagline = map["tagline"] ?: d.tagline,
                announcement = map["announcement"] ?: d.announcement,
                upiId = map["upi_id"] ?: d.upiId,
                whatsapp = map["whatsapp"] ?: d.whatsapp,
                supportEmail = map["support_email"] ?: d.supportEmail,
                supportPhone = map["support_phone"] ?: d.supportPhone,
                businessAddress = map["business_address"] ?: d.businessAddress,
                deliveryEstimate = map["delivery_estimate"]?.ifBlank { d.deliveryEstimate } ?: d.deliveryEstimate,
                shippingFee = map["shipping_fee"]?.toIntOrNull() ?: d.shippingFee,
                freeShippingAbove = map["free_shipping_above"]?.toIntOrNull() ?: d.freeShippingAbove,
                codEnabled = (map["cod_enabled"] ?: "1") == "1",
                codFee = map["cod_fee"]?.toIntOrNull() ?: d.codFee,
                prepaidDiscountPct = map["prepaid_discount_pct"]?.toIntOrNull() ?: d.prepaidDiscountPct,
                returnWindowDays = map["return_window_days"]?.toIntOrNull() ?: d.returnWindowDays
            )
        }
    }
}

data class OrderWithItems(
    val order: OrderEntity,
    val items: List<OrderItemEntity>
) {
    val profit: Int get() = items.sumOf { i ->
        if (i.cost == null) 0 else (i.price - i.cost) * i.qty
    }
    val costKnown: Boolean get() = items.isNotEmpty() && items.all { it.cost != null }
}

data class CartLine(
    val product: ProductEntity,
    val qty: Int
)

data class CheckoutTotals(
    val subtotal: Int,
    val shipping: Int,
    val codFee: Int,
    val discount: Int,
    val total: Int
)

data class DeliveryDraft(
    val name: String = "",
    val phone: String = "",
    val email: String = "",
    val address: String = "",
    val city: String = "",
    val state: String = "",
    val pincode: String = ""
)

data class DaySales(
    val label: String,
    val dayKey: String,
    val orders: Int,
    val revenue: Int
)

data class TopSeller(
    val name: String,
    val qty: Int
)

data class AdminStats(
    val toOrder: Int = 0,
    val toVerify: Int = 0,
    val activeOrders: Int = 0,
    val totalOrders: Int = 0,
    val revenue: Int = 0,
    val estProfit: Int = 0,
    val days: List<DaySales> = emptyList(),
    val topSellers: List<TopSeller> = emptyList(),
    val lowStock: List<ProductEntity> = emptyList()
)

data class CustomerProfile(
    val id: Int,
    val fullName: String,
    val email: String,
    val phone: String
)

fun ProductEntity.imageList(): List<String> =
    images.split('\n').map { it.trim() }.filter { it.isNotBlank() }

fun ProductEntity.firstImage(): String = imageList().firstOrNull().orEmpty()

fun ProductEntity.highlightList(): List<String> =
    highlights.split('\n').map { it.trim() }.filter { it.isNotBlank() }

fun ProductEntity.discountPct(): Int {
    val m = mrp ?: return 0
    return if (m > price && m > 0) kotlin.math.round(((m - price).toFloat() / m) * 100f).toInt() else 0
}

fun ProductEntity.inStock(): Boolean = stock == null || stock > 0

fun ProductEntity.lowStockCount(): Int? = stock?.takeIf { it in 1..5 }
