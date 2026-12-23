package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.security.MessageDigest
import java.security.SecureRandom
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

private val Context.appDataStore: DataStore<Preferences> by preferencesDataStore(name = "gg_prefs")

object PasswordHasher {
    private const val ITERATIONS = 10_000
    private const val KEY_LENGTH = 256

    fun hash(password: String): String {
        val salt = ByteArray(16)
        SecureRandom().nextBytes(salt)
        val derived = derive(password, salt)
        return "pbkdf2$${salt.toHex()}$${derived.toHex()}"
    }

    fun verify(password: String, stored: String): Boolean {
        val parts = stored.split('$')
        if (parts.size != 3 || parts[0] != "pbkdf2") return false
        return try {
            val salt = parts[1].hexToBytes()
            val expected = parts[2].hexToBytes()
            val actual = derive(password, salt)
            MessageDigest.isEqual(actual, expected)
        } catch (_: Throwable) {
            false
        }
    }

    private fun derive(password: String, salt: ByteArray): ByteArray {
        val spec = PBEKeySpec(password.toCharArray(), salt, ITERATIONS, KEY_LENGTH)
        val factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
        return factory.generateSecret(spec).encoded
    }

    private fun ByteArray.toHex(): String = joinToString("") { "%02x".format(it) }

    private fun String.hexToBytes(): ByteArray {
        check(length % 2 == 0)
        return ByteArray(length / 2) { i -> substring(i * 2, i * 2 + 2).toInt(16).toByte() }
    }
}

class SessionPreferences(private val context: Context) {
    private val keyCustomerId = intPreferencesKey("customer_id")
    private val keyAdminId = intPreferencesKey("admin_id")
    private val keyDraftName = stringPreferencesKey("draft_name")
    private val keyDraftPhone = stringPreferencesKey("draft_phone")
    private val keyDraftEmail = stringPreferencesKey("draft_email")
    private val keyDraftAddress = stringPreferencesKey("draft_address")
    private val keyDraftCity = stringPreferencesKey("draft_city")
    private val keyDraftState = stringPreferencesKey("draft_state")
    private val keyDraftPincode = stringPreferencesKey("draft_pincode")

    val customerId: Flow<Int?> = context.appDataStore.data.map { it[keyCustomerId] }
    val adminId: Flow<Int?> = context.appDataStore.data.map { it[keyAdminId] }

    val deliveryDraft: Flow<DeliveryDraft> = context.appDataStore.data.map { p ->
        DeliveryDraft(
            name = p[keyDraftName].orEmpty(),
            phone = p[keyDraftPhone].orEmpty(),
            email = p[keyDraftEmail].orEmpty(),
            address = p[keyDraftAddress].orEmpty(),
            city = p[keyDraftCity].orEmpty(),
            state = p[keyDraftState].orEmpty(),
            pincode = p[keyDraftPincode].orEmpty()
        )
    }

    suspend fun setCustomerId(id: Int?) {
        context.appDataStore.edit { prefs ->
            if (id == null) prefs.remove(keyCustomerId) else prefs[keyCustomerId] = id
        }
    }

    suspend fun setAdminId(id: Int?) {
        context.appDataStore.edit { prefs ->
            if (id == null) prefs.remove(keyAdminId) else prefs[keyAdminId] = id
        }
    }

    suspend fun saveDeliveryDraft(draft: DeliveryDraft) {
        context.appDataStore.edit { prefs ->
            prefs[keyDraftName] = draft.name
            prefs[keyDraftPhone] = draft.phone
            prefs[keyDraftEmail] = draft.email
            prefs[keyDraftAddress] = draft.address
            prefs[keyDraftCity] = draft.city
            prefs[keyDraftState] = draft.state
            prefs[keyDraftPincode] = draft.pincode
        }
    }
}

object StoreFormat {
    private val inrFormat: NumberFormat = NumberFormat.getNumberInstance(Locale("en", "IN")).apply {
        maximumFractionDigits = 0
    }

    fun inr(amount: Int): String = "₹${inrFormat.format(amount)}"

    fun formatDateTime(epochMillis: Long): String =
        SimpleDateFormat("d MMM yyyy, h:mm a", Locale("en", "IN")).format(Date(epochMillis))

    fun slugify(raw: String): String =
        raw.lowercase(Locale.US)
            .replace(Regex("[^a-z0-9]+"), "-")
            .trim('-')
            .take(80)
            .ifBlank { "item" }

    fun normalizeIndianPhone(raw: String): String? {
        var digits = raw.filter { it.isDigit() }
        if (digits.length == 12 && digits.startsWith("91")) digits = digits.drop(2)
        if (digits.length == 11 && digits.startsWith("0")) digits = digits.drop(1)
        return digits.takeIf { Regex("^[6-9]\\d{9}$").matches(it) }
    }

    fun isValidPincode(raw: String): Boolean = Regex("^[1-9]\\d{5}$").matches(raw.trim())

    fun isValidEmail(raw: String): Boolean =
        raw.isBlank() || (raw.length <= 120 && Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$").matches(raw.trim()))

    fun isValidUpiId(raw: String): Boolean =
        raw.isBlank() || Regex("^[\\w.-]{2,64}@[A-Za-z]{2,32}$").matches(raw.trim())

    val INDIAN_STATES = listOf(
        "Andhra Pradesh", "Arunachal Pradesh", "Assam", "Bihar", "Chhattisgarh", "Goa",
        "Gujarat", "Haryana", "Himachal Pradesh", "Jharkhand", "Karnataka", "Kerala",
        "Madhya Pradesh", "Maharashtra", "Manipur", "Meghalaya", "Mizoram", "Nagaland",
        "Odisha", "Punjab", "Rajasthan", "Sikkim", "Tamil Nadu", "Telangana", "Tripura",
        "Uttar Pradesh", "Uttarakhand", "West Bengal", "Andaman and Nicobar Islands",
        "Chandigarh", "Dadra and Nagar Haveli and Daman and Diu", "Delhi",
        "Jammu and Kashmir", "Ladakh", "Lakshadweep", "Puducherry"
    )

    val ORDER_STATUSES = listOf("new", "confirmed", "shipped", "delivered", "cancelled", "rto")
    val PAY_STATUSES = listOf("pending", "verifying", "paid", "failed", "refunded")

    fun orderStatusLabel(status: String): String = when (status) {
        "new" -> "Order received"
        "confirmed" -> "Confirmed"
        "shipped" -> "Shipped"
        "delivered" -> "Delivered"
        "cancelled" -> "Cancelled"
        "rto" -> "Returned to seller"
        else -> status.replaceFirstChar { it.uppercase() }
    }

    fun orderStatusShort(status: String): String = when (status) {
        "new" -> "New"
        "confirmed" -> "Confirmed"
        "shipped" -> "Shipped"
        "delivered" -> "Delivered"
        "cancelled" -> "Cancelled"
        "rto" -> "Returned (RTO)"
        else -> status
    }

    fun payStatusLabel(status: String): String = when (status) {
        "pending" -> "Pending"
        "verifying" -> "Verify payment"
        "paid" -> "Paid"
        "failed" -> "Failed"
        "refunded" -> "Refunded"
        else -> status
    }

    fun paymentMethodLabel(method: String): String = when (method) {
        "cod" -> "Cash on Delivery"
        "upi" -> "UPI"
        "online" -> "Online (Razorpay)"
        else -> method
    }

    fun calcTotals(lines: List<CartLine>, settings: StoreSettings, method: String?): CheckoutTotals {
        val subtotal = lines.sumOf { it.product.price * it.qty }
        val shipping = if (subtotal >= settings.freeShippingAbove) 0 else settings.shippingFee
        val cod = if (method == "cod") settings.codFee else 0
        val discount = if (method != null && method != "cod") {
            kotlin.math.round((subtotal * settings.prepaidDiscountPct) / 100f).toInt()
        } else 0
        return CheckoutTotals(
            subtotal = subtotal,
            shipping = shipping,
            codFee = cod,
            discount = discount,
            total = subtotal + shipping + cod - discount
        )
    }

    fun csvCell(value: String?): String {
        var s = value.orEmpty()
        if (s.isNotEmpty() && s[0] in charArrayOf('=', '+', '-', '@', '\t', '\r')) {
            s = "'$s"
        }
        return "\"${s.replace("\"", "\"\"")}\""
    }
}
