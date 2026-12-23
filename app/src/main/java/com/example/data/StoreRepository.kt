package com.example.data

import androidx.room.withTransaction
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import java.security.SecureRandom
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class StoreRepository(
    private val db: GadgetGullyDatabase,
    private val prefs: SessionPreferences
) {
    private val settingDao = db.settingDao()
    private val categoryDao = db.categoryDao()
    private val productDao = db.productDao()
    private val cartDao = db.cartDao()
    private val orderDao = db.orderDao()
    private val customerDao = db.customerDao()
    private val adminDao = db.adminDao()

    val settings: Flow<StoreSettings> = settingDao.observeAll().map { rows ->
        StoreSettings.fromMap(rows.associate { it.key to it.value })
    }

    val categories: Flow<List<CategoryEntity>> = categoryDao.observeAll()
    val activeProducts: Flow<List<ProductEntity>> = productDao.observeActive()
    val allProducts: Flow<List<ProductEntity>> = productDao.observeAll()
    val deliveryDraft: Flow<DeliveryDraft> = prefs.deliveryDraft
    val currentCustomerId: Flow<Int?> = prefs.customerId
    val currentAdminId: Flow<Int?> = prefs.adminId

    val cartLines: Flow<List<CartLine>> = combine(
        cartDao.observeAll(),
        productDao.observeActive()
    ) { items, products ->
        val map = products.associateBy { it.id }
        items.mapNotNull { item ->
            val p = map[item.productId]
            if (p != null && p.inStock()) CartLine(p, item.qty) else null
        }
    }

    val allOrdersWithItems: Flow<List<OrderWithItems>> = combine(
        orderDao.observeAllOrders(),
        orderDao.observeAllOrderItems()
    ) { orders, items ->
        val grouped = items.groupBy { it.orderId }
        orders.map { OrderWithItems(it, grouped[it.id].orEmpty()) }
    }

    val adminStats: Flow<AdminStats> = combine(
        allOrdersWithItems,
        productDao.observeActive()
    ) { orders, products ->
        val liveOrders = orders.filter { it.order.status !in listOf("cancelled", "rto") }
        val toOrder = orders.count { !it.order.supplierOrdered && it.order.status in listOf("new", "confirmed") }
        val toVerify = orders.count { it.order.paymentStatus == "verifying" }
        val revenue = liveOrders.sumOf { it.order.total }
        val estProfit = liveOrders.sumOf { ow ->
            ow.items.sumOf { i -> (i.price - (i.cost ?: i.price)) * i.qty }
        }

        val dayFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val weekdayFmt = SimpleDateFormat("EEE", Locale("en", "IN"))
        val cal = Calendar.getInstance()
        val days = (6 downTo 0).map { offset ->
            cal.time = Date()
            cal.add(Calendar.DAY_OF_YEAR, -offset)
            val key = dayFmt.format(cal.time)
            val hits = liveOrders.filter { dayFmt.format(Date(it.order.createdAt)) == key }
            DaySales(
                label = weekdayFmt.format(cal.time),
                dayKey = key,
                orders = hits.size,
                revenue = hits.sumOf { it.order.total }
            )
        }

        val topSellers = liveOrders
            .flatMap { it.items }
            .groupBy { it.name }
            .map { (name, items) -> TopSeller(name, items.sumOf { it.qty }) }
            .sortedByDescending { it.qty }
            .take(5)

        val lowStock = products
            .filter { it.stock != null && it.stock <= 5 }
            .sortedBy { it.stock }
            .take(10)

        AdminStats(
            toOrder = toOrder,
            toVerify = toVerify,
            activeOrders = liveOrders.size,
            totalOrders = orders.size,
            revenue = revenue,
            estProfit = estProfit,
            days = days,
            topSellers = topSellers,
            lowStock = lowStock
        )
    }

    suspend fun getProductBySlug(slug: String): ProductEntity? = productDao.getBySlug(slug)

    suspend fun addToCart(productId: Int, qtyDelta: Int = 1) {
        val current = cartDao.get(productId)?.qty ?: 0
        val next = (current + qtyDelta).coerceIn(1, 10)
        cartDao.upsert(CartItemEntity(productId, next))
    }

    suspend fun setCartQty(productId: Int, qty: Int) {
        if (qty < 1) {
            cartDao.delete(productId)
        } else {
            cartDao.upsert(CartItemEntity(productId, qty.coerceAtMost(10)))
        }
    }

    suspend fun placeOrder(
        customerId: Int?,
        draft: DeliveryDraft,
        paymentMethod: String,
        items: List<CartLine>,
        settings: StoreSettings
    ): Result<OrderEntity> = runCatching {
        val name = draft.name.trim()
        require(name.length in 2..80) { "Please enter your full name." }
        val phone = StoreFormat.normalizeIndianPhone(draft.phone)
            ?: throw IllegalArgumentException("Enter a valid 10-digit Indian mobile number.")
        val email = draft.email.trim()
        require(StoreFormat.isValidEmail(email)) { "Enter a valid email address." }
        val address = draft.address.trim()
        require(address.length in 8..300) { "Please enter your full address (at least 8 characters)." }
        val city = draft.city.trim()
        require(city.length in 2..60) { "Please enter your city." }
        val state = draft.state.trim()
        require(state.length in 2..60) { "Please select your state." }
        val pincode = draft.pincode.trim()
        require(StoreFormat.isValidPincode(pincode)) { "Enter a valid 6-digit pincode." }
        require(paymentMethod in listOf("cod", "upi", "online")) { "Choose a payment method." }
        if (paymentMethod == "cod" && !settings.codEnabled) {
            throw IllegalArgumentException("Cash on Delivery is not available.")
        }
        if (paymentMethod == "upi" && !settings.upiEnabled) {
            throw IllegalArgumentException("UPI payment is not available.")
        }
        require(items.isNotEmpty()) { "Your cart is empty." }

        val savedOrder = db.withTransaction {
            val verifiedLines = items.map { line ->
                val p = productDao.getById(line.product.id)
                    ?: throw IllegalArgumentException("A product in your cart is no longer available.")
                if (!p.active) {
                    throw IllegalArgumentException("\"${p.name}\" is no longer available.")
                }
                if (p.stock != null && p.stock < line.qty) {
                    throw IllegalArgumentException("Only ${p.stock} left of \"${p.name}\".")
                }
                CartLine(p, line.qty)
            }
            val totals = StoreFormat.calcTotals(verifiedLines, settings, paymentMethod)
            val orderNo = allocateOrderNo()
            val now = System.currentTimeMillis()
            val entity = OrderEntity(
                customerId = customerId,
                orderNo = orderNo,
                name = name,
                phone = phone,
                email = email,
                address = address,
                city = city,
                state = state,
                pincode = pincode,
                subtotal = totals.subtotal,
                shipping = totals.shipping,
                codFee = totals.codFee,
                discount = totals.discount,
                total = totals.total,
                paymentMethod = paymentMethod,
                paymentStatus = "pending",
                status = "new",
                createdAt = now,
                updatedAt = now
            )
            val orderId = orderDao.insertOrder(entity).toInt()
            orderDao.insertItems(
                verifiedLines.map { line ->
                    OrderItemEntity(
                        orderId = orderId,
                        productId = line.product.id,
                        name = line.product.name,
                        icon = line.product.icon,
                        image = line.product.firstImage(),
                        price = line.product.price,
                        cost = line.product.cost,
                        qty = line.qty
                    )
                }
            )
            verifiedLines.forEach { line ->
                if (line.product.stock != null) {
                    productDao.decrementStock(line.product.id, line.qty)
                }
            }
            cartDao.clear()
            entity.copy(id = orderId)
        }
        prefs.saveDeliveryDraft(draft.copy(phone = phone, email = email, pincode = pincode))
        savedOrder
    }

    private suspend fun allocateOrderNo(): String {
        val alphabet = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        val rng = SecureRandom()
        repeat(15) {
            val code = buildString {
                append("GG-")
                repeat(6) { append(alphabet[rng.nextInt(alphabet.length)]) }
            }
            if (orderDao.getOrderByNo(code) == null) return code
        }
        throw IllegalStateException("Could not allocate order number")
    }

    suspend fun findOrderForCustomer(orderNo: String, phone: String): Result<OrderWithItems> = runCatching {
        val normalizedPhone = StoreFormat.normalizeIndianPhone(phone)
            ?: throw IllegalArgumentException("No order found with these details.")
        val order = orderDao.getOrderByNo(orderNo.trim().uppercase(Locale.US))
            ?: throw IllegalArgumentException("No order found with these details.")
        if (order.phone != normalizedPhone) {
            throw IllegalArgumentException("No order found with these details.")
        }
        OrderWithItems(order, orderDao.getItemsForOrder(order.id))
    }

    suspend fun getOrderWithItemsByNo(orderNo: String): OrderWithItems? {
        val order = orderDao.getOrderByNo(orderNo.trim().uppercase(Locale.US)) ?: return null
        return OrderWithItems(order, orderDao.getItemsForOrder(order.id))
    }

    suspend fun submitUpiReference(orderNo: String, phone: String, rawUtr: String): Result<OrderWithItems> = runCatching {
        val found = findOrderForCustomer(orderNo, phone).getOrThrow()
        val o = found.order
        require(o.paymentMethod == "upi") { "This order does not use UPI payment." }
        require(o.paymentStatus in listOf("pending", "verifying", "failed")) {
            "This order does not need a UPI reference."
        }
        val utr = rawUtr.trim().uppercase(Locale.US)
        require(utr.length in 8..22 && Regex("^[A-Z0-9]+$").matches(utr)) {
            "UTR / transaction ID must be 8 to 22 letters or digits."
        }
        val dup = orderDao.findDuplicateUtr(utr, o.id)
        require(dup == null) { "This UTR has already been used for another order." }
        if (o.paymentStatus == "verifying" && o.paymentRef.equals(utr, ignoreCase = true)) {
            return@runCatching found
        }
        require(!(o.paymentStatus == "verifying" && o.paymentRef.isNotBlank())) {
            "Your UPI reference is already under verification."
        }
        val updated = o.copy(
            paymentRef = utr,
            paymentStatus = "verifying",
            updatedAt = System.currentTimeMillis()
        )
        orderDao.updateOrder(updated)
        OrderWithItems(updated, found.items)
    }

    /* ---------- customer auth ---------- */

    suspend fun getCustomerById(id: Int): CustomerProfile? {
        val c = customerDao.getById(id) ?: return null
        return CustomerProfile(c.id, c.fullName, c.email, c.phone)
    }

    suspend fun registerCustomer(
        fullName: String,
        email: String,
        phone: String,
        password: String
    ): Result<CustomerProfile> = runCatching {
        val name = fullName.trim()
        val cleanEmail = email.trim().lowercase(Locale.US)
        require(name.length in 2..80) { "Name must be between 2 and 80 characters." }
        require(cleanEmail.isNotBlank() && StoreFormat.isValidEmail(cleanEmail)) {
            "Enter a valid email address."
        }
        val normPhone = StoreFormat.normalizeIndianPhone(phone)
            ?: throw IllegalArgumentException("Enter a valid 10-digit Indian mobile number.")
        require(password.length in 8..128) { "Password must be 8 to 128 characters." }
        require(customerDao.findByEmailOrPhone(cleanEmail, normPhone) == null) {
            "Email or mobile number is already registered."
        }
        val id = customerDao.insert(
            CustomerEntity(
                fullName = name,
                email = cleanEmail,
                phone = normPhone,
                passwordHash = PasswordHasher.hash(password)
            )
        ).toInt()
        prefs.setCustomerId(id)
        CustomerProfile(id, name, cleanEmail, normPhone)
    }

    suspend fun loginCustomer(email: String, password: String): Result<CustomerProfile> = runCatching {
        val row = customerDao.findByEmail(email.trim().lowercase(Locale.US))
        require(row != null && PasswordHasher.verify(password, row.passwordHash)) {
            "Wrong email or password."
        }
        prefs.setCustomerId(row.id)
        CustomerProfile(row.id, row.fullName, row.email, row.phone)
    }

    suspend fun logoutCustomer() {
        prefs.setCustomerId(null)
    }

    fun observeCustomerOrders(customerId: Int): Flow<List<OrderWithItems>> = combine(
        orderDao.observeByCustomer(customerId),
        orderDao.observeAllOrderItems()
    ) { orders, items ->
        val grouped = items.groupBy { it.orderId }
        orders.map { OrderWithItems(it, grouped[it.id].orEmpty()) }
    }

    /* ---------- admin auth & management ---------- */

    suspend fun hasAdminAccount(): Boolean = adminDao.count() > 0

    suspend fun getAdminUsername(id: Int): String? = adminDao.getById(id)?.username

    suspend fun setupFirstAdmin(username: String, password: String): Result<String> = runCatching {
        require(adminDao.count() == 0) { "Admin account already exists." }
        val user = username.trim()
        require(user.length in 3..40) { "Username must be 3 to 40 characters." }
        require(password.length >= 10) { "Password must be at least 10 characters." }
        val id = adminDao.insert(AdminEntity(username = user, passwordHash = PasswordHasher.hash(password))).toInt()
        prefs.setAdminId(id)
        user
    }

    suspend fun loginAdmin(username: String, password: String): Result<String> = runCatching {
        val row = adminDao.findByUsername(username.trim())
        require(row != null && PasswordHasher.verify(password, row.passwordHash)) {
            "Wrong username or password."
        }
        prefs.setAdminId(row.id)
        row.username
    }

    suspend fun logoutAdmin() {
        prefs.setAdminId(null)
    }

    suspend fun changeAdminPassword(adminId: Int, current: String, next: String): Result<Unit> = runCatching {
        val row = adminDao.getById(adminId) ?: throw IllegalStateException("Admin not found.")
        require(PasswordHasher.verify(current, row.passwordHash)) { "Current password is wrong." }
        require(next.length >= 10) { "New password must be at least 10 characters." }
        adminDao.update(row.copy(passwordHash = PasswordHasher.hash(next)))
    }

    suspend fun updateOrder(
        orderId: Int,
        status: String,
        paymentStatus: String,
        supplierOrdered: Boolean,
        courier: String,
        trackingNo: String,
        notes: String
    ): Result<OrderWithItems> = runCatching {
        db.withTransaction {
            val o = orderDao.getOrderById(orderId) ?: throw IllegalArgumentException("Order not found.")
            require(status in StoreFormat.ORDER_STATUSES) { "Invalid order status." }
            if (o.status == "cancelled" && status != "cancelled") {
                throw IllegalArgumentException("Cancelled orders cannot be reopened.")
            }
            require(paymentStatus in StoreFormat.PAY_STATUSES) { "Invalid payment status." }
            val finalPay = if (status == "delivered" && o.paymentMethod == "cod" && paymentStatus == "pending") {
                "paid"
            } else {
                paymentStatus
            }
            val items = orderDao.getItemsForOrder(orderId)
            var restocked = o.restocked
            if (status == "cancelled" && !o.restocked) {
                items.forEach { it.productId?.let { pid -> productDao.incrementStock(pid, it.qty) } }
                restocked = true
            }
            val updated = o.copy(
                status = status,
                paymentStatus = finalPay,
                supplierOrdered = supplierOrdered,
                courier = courier.trim().take(60),
                trackingNo = trackingNo.trim().take(60),
                notes = notes.trim().take(1000),
                restocked = restocked,
                updatedAt = System.currentTimeMillis()
            )
            orderDao.updateOrder(updated)
            OrderWithItems(updated, items)
        }
    }

    suspend fun saveProduct(product: ProductEntity): Result<Unit> = runCatching {
        val name = product.name.trim()
        require(name.length in 2..150) { "Product name must be 2 to 150 characters." }
        require(product.price >= 1) { "Selling price must be at least ₹1." }
        if (product.mrp != null && product.mrp < product.price) {
            throw IllegalArgumentException("MRP cannot be lower than selling price.")
        }
        if (product.stock != null && product.stock < 0) {
            throw IllegalArgumentException("Stock cannot be negative.")
        }
        if (product.cost != null && product.cost < 0) {
            throw IllegalArgumentException("Supplier cost cannot be negative.")
        }
        val cleanImgs = product.images.lines().map { it.trim() }.filter { it.isNotBlank() }
        require(cleanImgs.size <= 8) { "Maximum 8 images per product." }
        cleanImgs.forEach { u ->
            require(u.startsWith("http://") || u.startsWith("https://")) {
                "Image links must start with http:// or https://"
            }
        }
        val supplierUrl = product.supplierUrl.trim()
        require(supplierUrl.isBlank() || supplierUrl.startsWith("http://") || supplierUrl.startsWith("https://")) {
            "Supplier link must start with http:// or https://"
        }
        val slug = uniqueProductSlug(name, product.id)
        val clean = product.copy(
            name = name,
            slug = slug,
            description = product.description.trim().take(4000),
            highlights = product.highlights.trim().take(1500),
            images = cleanImgs.joinToString("\n"),
            icon = product.icon.trim().take(8).ifBlank { "📦" },
            supplierName = product.supplierName.trim().take(120),
            supplierUrl = supplierUrl.take(500)
        )
        if (clean.id == 0) {
            productDao.insert(clean)
        } else {
            productDao.update(clean)
        }
    }

    private suspend fun uniqueProductSlug(name: String, ignoreId: Int): String {
        val base = StoreFormat.slugify(name)
        var candidate = base
        var idx = 1
        while (productDao.findBySlug(candidate, ignoreId) != null) {
            candidate = "$base-${++idx}"
        }
        return candidate
    }

    suspend fun deleteProduct(id: Int) {
        productDao.deleteById(id)
    }

    suspend fun addCategory(name: String, icon: String): Result<Unit> = runCatching {
        val cleanName = name.trim()
        require(cleanName.length in 2..40) { "Category name must be 2 to 40 characters." }
        val base = StoreFormat.slugify(cleanName)
        var slug = base
        var idx = 1
        while (categoryDao.findBySlug(slug) != null) {
            slug = "$base-${++idx}"
        }
        categoryDao.insert(
            CategoryEntity(name = cleanName, slug = slug, icon = icon.trim().take(8).ifBlank { "📦" })
        )
    }

    suspend fun deleteCategory(id: Int) {
        db.withTransaction {
            productDao.clearCategory(id)
            categoryDao.deleteById(id)
        }
    }

    suspend fun saveSettings(s: StoreSettings): Result<Unit> = runCatching {
        require(s.storeName.trim().length in 1..60) { "Store name is required." }
        require(s.shippingFee in 0..100000) { "Shipping fee must be between 0 and 100000." }
        require(s.freeShippingAbove in 0..100000) { "Free shipping threshold must be valid." }
        require(s.codFee in 0..100000) { "COD fee must be between 0 and 100000." }
        require(s.prepaidDiscountPct in 0..50) { "Prepaid discount must be between 0 and 50%." }
        require(s.returnWindowDays in 0..60) { "Return window must be between 0 and 60 days." }
        val waDigits = s.whatsapp.filter { it.isDigit() }
        require(waDigits.isEmpty() || waDigits.length in 11..14) {
            "WhatsApp number needs country code, e.g. 919876543210."
        }
        require(StoreFormat.isValidUpiId(s.upiId)) {
            "UPI ID looks invalid (example: name@okbank)."
        }
        val clean = s.copy(
            storeName = s.storeName.trim(),
            whatsapp = waDigits,
            upiId = s.upiId.trim()
        )
        settingDao.upsertAll(clean.toMap().map { (k, v) -> SettingEntity(k, v) })
    }

    fun buildOrdersCsv(orders: List<OrderWithItems>): String {
        val head = listOf(
            "Order", "Date", "Status", "Payment", "Pay status", "Total",
            "Name", "Phone", "Address", "City", "State", "Pincode",
            "Items", "Courier", "Tracking"
        )
        val lines = mutableListOf(head.joinToString(",") { StoreFormat.csvCell(it) })
        orders.forEach { ow ->
            val o = ow.order
            val itemsText = ow.items.joinToString("; ") { "${it.name} x${it.qty}" }
            lines.add(
                listOf(
                    o.orderNo,
                    StoreFormat.formatDateTime(o.createdAt),
                    o.status,
                    o.paymentMethod,
                    o.paymentStatus,
                    o.total.toString(),
                    o.name,
                    o.phone,
                    o.address,
                    o.city,
                    o.state,
                    o.pincode,
                    itemsText,
                    o.courier,
                    o.trackingNo
                ).joinToString(",") { StoreFormat.csvCell(it) }
            )
        }
        return lines.joinToString("\r\n")
    }
}
