package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface SettingDao {
    @Query("SELECT * FROM settings")
    fun observeAll(): Flow<List<SettingEntity>>

    @Query("SELECT * FROM settings")
    suspend fun getAll(): List<SettingEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<SettingEntity>)
}

@Dao
interface CategoryDao {
    @Query("SELECT * FROM categories ORDER BY name ASC")
    fun observeAll(): Flow<List<CategoryEntity>>

    @Query("SELECT * FROM categories ORDER BY name ASC")
    suspend fun getAll(): List<CategoryEntity>

    @Query("SELECT COUNT(*) FROM categories")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(categories: List<CategoryEntity>)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(category: CategoryEntity): Long

    @Query("DELETE FROM categories WHERE id = :id")
    suspend fun deleteById(id: Int)

    @Query("SELECT id FROM categories WHERE slug = :slug AND id != :ignoreId LIMIT 1")
    suspend fun findBySlug(slug: String, ignoreId: Int = 0): Int?
}

@Dao
interface ProductDao {
    @Query("SELECT * FROM products WHERE active = 1 ORDER BY featured DESC, id DESC")
    fun observeActive(): Flow<List<ProductEntity>>

    @Query("SELECT * FROM products ORDER BY id DESC")
    fun observeAll(): Flow<List<ProductEntity>>

    @Query("SELECT * FROM products WHERE id = :id LIMIT 1")
    suspend fun getById(id: Int): ProductEntity?

    @Query("SELECT * FROM products WHERE slug = :slug LIMIT 1")
    suspend fun getBySlug(slug: String): ProductEntity?

    @Query("SELECT COUNT(*) FROM products")
    suspend fun count(): Int

    @Query("SELECT id FROM products WHERE slug = :slug AND id != :ignoreId LIMIT 1")
    suspend fun findBySlug(slug: String, ignoreId: Int = 0): Int?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(products: List<ProductEntity>)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(product: ProductEntity): Long

    @Update
    suspend fun update(product: ProductEntity)

    @Query("DELETE FROM products WHERE id = :id")
    suspend fun deleteById(id: Int)

    @Query("UPDATE products SET stock = stock - :qty WHERE id = :id AND stock IS NOT NULL")
    suspend fun decrementStock(id: Int, qty: Int)

    @Query("UPDATE products SET stock = stock + :qty WHERE id = :id AND stock IS NOT NULL")
    suspend fun incrementStock(id: Int, qty: Int)

    @Query("UPDATE products SET category_id = NULL WHERE category_id = :categoryId")
    suspend fun clearCategory(categoryId: Int)
}

@Dao
interface CartDao {
    @Query("SELECT * FROM cart_items")
    fun observeAll(): Flow<List<CartItemEntity>>

    @Query("SELECT * FROM cart_items WHERE productId = :productId LIMIT 1")
    suspend fun get(productId: Int): CartItemEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: CartItemEntity)

    @Query("DELETE FROM cart_items WHERE productId = :productId")
    suspend fun delete(productId: Int)

    @Query("DELETE FROM cart_items")
    suspend fun clear()
}

@Dao
interface OrderDao {
    @Query("SELECT * FROM orders ORDER BY id DESC")
    fun observeAllOrders(): Flow<List<OrderEntity>>

    @Query("SELECT * FROM order_items ORDER BY id ASC")
    fun observeAllOrderItems(): Flow<List<OrderItemEntity>>

    @Query("SELECT * FROM orders WHERE customer_id = :customerId ORDER BY id DESC")
    fun observeByCustomer(customerId: Int): Flow<List<OrderEntity>>

    @Query("SELECT * FROM orders WHERE id = :id LIMIT 1")
    suspend fun getOrderById(id: Int): OrderEntity?

    @Query("SELECT * FROM orders WHERE UPPER(order_no) = UPPER(:orderNo) LIMIT 1")
    suspend fun getOrderByNo(orderNo: String): OrderEntity?

    @Query("SELECT * FROM order_items WHERE order_id = :orderId ORDER BY id ASC")
    suspend fun getItemsForOrder(orderId: Int): List<OrderItemEntity>

    @Query(
        "SELECT id FROM orders WHERE payment_method = 'upi' " +
            "AND UPPER(TRIM(payment_ref)) = UPPER(TRIM(:utr)) AND id != :excludeOrderId LIMIT 1"
    )
    suspend fun findDuplicateUtr(utr: String, excludeOrderId: Int): Int?

    @Insert
    suspend fun insertOrder(order: OrderEntity): Long

    @Insert
    suspend fun insertItems(items: List<OrderItemEntity>)

    @Update
    suspend fun updateOrder(order: OrderEntity)
}

@Dao
interface CustomerDao {
    @Query("SELECT * FROM customers WHERE LOWER(email) = LOWER(:email) LIMIT 1")
    suspend fun findByEmail(email: String): CustomerEntity?

    @Query("SELECT * FROM customers WHERE LOWER(email) = LOWER(:email) OR phone = :phone LIMIT 1")
    suspend fun findByEmailOrPhone(email: String, phone: String): CustomerEntity?

    @Query("SELECT * FROM customers WHERE id = :id LIMIT 1")
    suspend fun getById(id: Int): CustomerEntity?

    @Insert
    suspend fun insert(customer: CustomerEntity): Long
}

@Dao
interface AdminDao {
    @Query("SELECT COUNT(*) FROM admins")
    suspend fun count(): Int

    @Query("SELECT * FROM admins WHERE username = :username LIMIT 1")
    suspend fun findByUsername(username: String): AdminEntity?

    @Query("SELECT * FROM admins WHERE id = :id LIMIT 1")
    suspend fun getById(id: Int): AdminEntity?

    @Insert
    suspend fun insert(admin: AdminEntity): Long

    @Update
    suspend fun update(admin: AdminEntity)
}
