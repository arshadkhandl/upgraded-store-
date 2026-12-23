package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.AdminStats
import com.example.data.CartLine
import com.example.data.CategoryEntity
import com.example.data.CustomerProfile
import com.example.data.DeliveryDraft
import com.example.data.OrderEntity
import com.example.data.OrderWithItems
import com.example.data.ProductEntity
import com.example.data.StoreRepository
import com.example.data.StoreSettings
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class StoreViewModel(private val repo: StoreRepository) : ViewModel() {

    val settings: StateFlow<StoreSettings> = repo.settings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), StoreSettings())

    val categories: StateFlow<List<CategoryEntity>> = repo.categories
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeProducts: StateFlow<List<ProductEntity>> = repo.activeProducts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allProducts: StateFlow<List<ProductEntity>> = repo.allProducts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val cartLines: StateFlow<List<CartLine>> = repo.cartLines
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val cartCount: StateFlow<Int> = cartLines
        .map { list -> list.sumOf { it.qty } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val deliveryDraft: StateFlow<DeliveryDraft> = repo.deliveryDraft
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DeliveryDraft())

    val allOrders: StateFlow<List<OrderWithItems>> = repo.allOrdersWithItems
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val adminStats: StateFlow<AdminStats> = repo.adminStats
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AdminStats())

    private val _customer = MutableStateFlow<CustomerProfile?>(null)
    val customer: StateFlow<CustomerProfile?> = _customer.asStateFlow()

    val customerOrders: StateFlow<List<OrderWithItems>> = repo.currentCustomerId
        .flatMapLatest { cid ->
            if (cid == null) flowOf(emptyList()) else repo.observeCustomerOrders(cid)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _adminUsername = MutableStateFlow<String?>(null)
    val adminUsername: StateFlow<String?> = _adminUsername.asStateFlow()

    private val _adminId = MutableStateFlow<Int?>(null)
    val adminId: StateFlow<Int?> = _adminId.asStateFlow()

    private val _hasAdminAccount = MutableStateFlow(true)
    val hasAdminAccount: StateFlow<Boolean> = _hasAdminAccount.asStateFlow()

    private val _shopCategorySlug = MutableStateFlow<String?>(null)
    val shopCategorySlug: StateFlow<String?> = _shopCategorySlug.asStateFlow()

    private val _shopQuery = MutableStateFlow("")
    val shopQuery: StateFlow<String> = _shopQuery.asStateFlow()

    private val _shopSort = MutableStateFlow("featured")
    val shopSort: StateFlow<String> = _shopSort.asStateFlow()

    // In-memory map of orderNo -> phone unlocked in the current session
    private val unlockedOrderPhones = mutableMapOf<String, String>()

    init {
        viewModelScope.launch {
            repo.currentCustomerId.collect { cid ->
                _customer.value = cid?.let { repo.getCustomerById(it) }
            }
        }
        viewModelScope.launch {
            _hasAdminAccount.value = repo.hasAdminAccount()
            repo.currentAdminId.collect { aid ->
                _adminId.value = aid
                _adminUsername.value = aid?.let { repo.getAdminUsername(it) }
            }
        }
    }

    fun setShopFilter(categorySlug: String? = _shopCategorySlug.value, query: String = _shopQuery.value, sort: String = _shopSort.value) {
        _shopCategorySlug.value = categorySlug
        _shopQuery.value = query
        _shopSort.value = sort
    }

    fun addToCart(productId: Int, qty: Int = 1) {
        viewModelScope.launch { repo.addToCart(productId, qty) }
    }

    fun setCartQty(productId: Int, qty: Int) {
        viewModelScope.launch { repo.setCartQty(productId, qty) }
    }

    fun rememberUnlockedOrder(orderNo: String, phone: String) {
        unlockedOrderPhones[orderNo.uppercase()] = phone
    }

    fun getUnlockedPhone(orderNo: String): String? = unlockedOrderPhones[orderNo.uppercase()]

    suspend fun getProductBySlug(slug: String): ProductEntity? = repo.getProductBySlug(slug)

    suspend fun placeOrder(
        draft: DeliveryDraft,
        paymentMethod: String
    ): Result<OrderEntity> {
        val result = repo.placeOrder(
            customerId = _customer.value?.id,
            draft = draft,
            paymentMethod = paymentMethod,
            items = cartLines.value,
            settings = settings.value
        )
        result.onSuccess { rememberUnlockedOrder(it.orderNo, it.phone) }
        return result
    }

    suspend fun trackOrder(orderNo: String, phone: String): Result<OrderWithItems> {
        val res = repo.findOrderForCustomer(orderNo, phone)
        res.onSuccess { rememberUnlockedOrder(it.order.orderNo, it.order.phone) }
        return res
    }

    suspend fun loadOrderByNo(orderNo: String): OrderWithItems? = repo.getOrderWithItemsByNo(orderNo)

    suspend fun submitUpiReference(orderNo: String, phone: String, utr: String): Result<OrderWithItems> =
        repo.submitUpiReference(orderNo, phone, utr)

    suspend fun registerCustomer(fullName: String, email: String, phone: String, password: String): Result<CustomerProfile> =
        repo.registerCustomer(fullName, email, phone, password)

    suspend fun loginCustomer(email: String, password: String): Result<CustomerProfile> =
        repo.loginCustomer(email, password)

    fun logoutCustomer() {
        viewModelScope.launch { repo.logoutCustomer() }
    }

    suspend fun refreshHasAdmin() {
        _hasAdminAccount.value = repo.hasAdminAccount()
    }

    suspend fun setupFirstAdmin(username: String, password: String): Result<String> {
        val res = repo.setupFirstAdmin(username, password)
        res.onSuccess { _hasAdminAccount.value = true }
        return res
    }

    suspend fun loginAdmin(username: String, password: String): Result<String> =
        repo.loginAdmin(username, password)

    fun logoutAdmin() {
        viewModelScope.launch { repo.logoutAdmin() }
    }

    suspend fun changeAdminPassword(current: String, next: String): Result<Unit> {
        val id = _adminId.value ?: return Result.failure(IllegalStateException("Not logged in."))
        return repo.changeAdminPassword(id, current, next)
    }

    suspend fun updateOrder(
        orderId: Int,
        status: String,
        paymentStatus: String,
        supplierOrdered: Boolean,
        courier: String,
        trackingNo: String,
        notes: String
    ): Result<OrderWithItems> = repo.updateOrder(orderId, status, paymentStatus, supplierOrdered, courier, trackingNo, notes)

    suspend fun saveProduct(product: ProductEntity): Result<Unit> = repo.saveProduct(product)

    fun deleteProduct(id: Int) {
        viewModelScope.launch { repo.deleteProduct(id) }
    }

    suspend fun addCategory(name: String, icon: String): Result<Unit> = repo.addCategory(name, icon)

    fun deleteCategory(id: Int) {
        viewModelScope.launch { repo.deleteCategory(id) }
    }

    suspend fun saveSettings(s: StoreSettings): Result<Unit> = repo.saveSettings(s)

    fun buildOrdersCsv(orders: List<OrderWithItems>): String = repo.buildOrdersCsv(orders)

    class Factory(private val repo: StoreRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return StoreViewModel(repo) as T
        }
    }
}
