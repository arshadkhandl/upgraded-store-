package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

@Database(
    entities = [
        SettingEntity::class,
        AdminEntity::class,
        CustomerEntity::class,
        CategoryEntity::class,
        ProductEntity::class,
        OrderEntity::class,
        OrderItemEntity::class,
        CartItemEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class GadgetGullyDatabase : RoomDatabase() {
    abstract fun settingDao(): SettingDao
    abstract fun categoryDao(): CategoryDao
    abstract fun productDao(): ProductDao
    abstract fun cartDao(): CartDao
    abstract fun orderDao(): OrderDao
    abstract fun customerDao(): CustomerDao
    abstract fun adminDao(): AdminDao

    suspend fun ensureSeeded(context: Context) = withContext(Dispatchers.IO) {
        if (productDao().count() > 0 && categoryDao().count() > 0) return@withContext
        val raw = context.assets.open("catalog_seed.json").bufferedReader().use { it.readText() }
        val json = Json { ignoreUnknownKeys = true }
        val payload = json.decodeFromString<SeedPayload>(raw)
        if (settingDao().getAll().isEmpty()) {
            val defaults = StoreSettings().toMap().toMutableMap()
            payload.settings.forEach { defaults[it.key] = it.value }
            settingDao().upsertAll(defaults.map { (k, v) -> SettingEntity(k, v) })
        }
        if (categoryDao().count() == 0) {
            categoryDao().insertAll(
                payload.categories.map {
                    CategoryEntity(id = it.id, name = it.name, slug = it.slug, icon = it.icon)
                }
            )
        }
        if (productDao().count() == 0) {
            val now = System.currentTimeMillis()
            productDao().insertAll(
                payload.products.mapIndexed { idx, p ->
                    ProductEntity(
                        id = p.id,
                        name = p.name,
                        slug = p.slug,
                        description = p.description,
                        highlights = p.highlights,
                        categoryId = p.categoryId,
                        price = p.price,
                        mrp = p.mrp,
                        cost = p.cost,
                        stock = p.stock,
                        images = p.images,
                        icon = p.icon.ifBlank { "📦" },
                        supplierName = p.supplierName,
                        supplierUrl = p.supplierUrl,
                        featured = p.featured != 0,
                        active = p.active != 0,
                        createdAt = now - (payload.products.size - idx) * 60_000L
                    )
                }
            )
        }
    }

    companion object {
        @Volatile
        private var INSTANCE: GadgetGullyDatabase? = null

        fun getInstance(context: Context): GadgetGullyDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    GadgetGullyDatabase::class.java,
                    "gadgetgully.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
