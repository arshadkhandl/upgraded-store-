package com.example.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "settings")
data class SettingEntity(
    @PrimaryKey val key: String,
    val value: String
)

@Entity(tableName = "admins", indices = [Index(value = ["username"], unique = true)])
data class AdminEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val username: String,
    @ColumnInfo(name = "password_hash") val passwordHash: String
)

@Entity(
    tableName = "customers",
    indices = [
        Index(value = ["email"], unique = true),
        Index(value = ["phone"], unique = true)
    ]
)
data class CustomerEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    @ColumnInfo(name = "full_name") val fullName: String,
    val email: String,
    val phone: String,
    @ColumnInfo(name = "password_hash") val passwordHash: String,
    @ColumnInfo(name = "created_at") val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "categories", indices = [Index(value = ["slug"], unique = true)])
data class CategoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val slug: String,
    val icon: String = ""
)

@Entity(
    tableName = "products",
    indices = [
        Index(value = ["slug"], unique = true),
        Index(value = ["category_id"])
    ]
)
data class ProductEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val slug: String,
    val description: String = "",
    val highlights: String = "",
    @ColumnInfo(name = "category_id") val categoryId: Int? = null,
    val price: Int,
    val mrp: Int? = null,
    val cost: Int? = null,
    val stock: Int? = null,
    val images: String = "",
    val icon: String = "📦",
    @ColumnInfo(name = "supplier_name") val supplierName: String = "",
    @ColumnInfo(name = "supplier_url") val supplierUrl: String = "",
    val featured: Boolean = false,
    val active: Boolean = true,
    @ColumnInfo(name = "created_at") val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "orders",
    indices = [
        Index(value = ["order_no"], unique = true),
        Index(value = ["status"]),
        Index(value = ["customer_id"])
    ]
)
data class OrderEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    @ColumnInfo(name = "customer_id") val customerId: Int? = null,
    @ColumnInfo(name = "order_no") val orderNo: String,
    val name: String,
    val phone: String,
    val email: String = "",
    val address: String,
    val city: String,
    val state: String,
    val pincode: String,
    val subtotal: Int,
    val shipping: Int,
    @ColumnInfo(name = "cod_fee") val codFee: Int = 0,
    val discount: Int = 0,
    val total: Int,
    @ColumnInfo(name = "payment_method") val paymentMethod: String,
    @ColumnInfo(name = "payment_status") val paymentStatus: String = "pending",
    @ColumnInfo(name = "payment_ref") val paymentRef: String = "",
    val status: String = "new",
    @ColumnInfo(name = "supplier_ordered") val supplierOrdered: Boolean = false,
    val courier: String = "",
    @ColumnInfo(name = "tracking_no") val trackingNo: String = "",
    val notes: String = "",
    val restocked: Boolean = false,
    @ColumnInfo(name = "created_at") val createdAt: Long = System.currentTimeMillis(),
    @ColumnInfo(name = "updated_at") val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "order_items", indices = [Index(value = ["order_id"])])
data class OrderItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    @ColumnInfo(name = "order_id") val orderId: Int,
    @ColumnInfo(name = "product_id") val productId: Int? = null,
    val name: String,
    val icon: String = "📦",
    val image: String = "",
    val price: Int,
    val cost: Int? = null,
    val qty: Int
)

@Entity(tableName = "cart_items")
data class CartItemEntity(
    @PrimaryKey val productId: Int,
    val qty: Int
)
