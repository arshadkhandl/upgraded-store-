package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.data.OrderWithItems
import com.example.data.ProductEntity
import com.example.ui.StoreViewModel
import com.example.ui.screens.AccountScreen
import com.example.ui.screens.AdminScreen
import com.example.ui.screens.CartScreen
import com.example.ui.screens.CheckoutScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MyOrdersScreen
import com.example.ui.screens.OrderDetailScreen
import com.example.ui.screens.PolicyScreen
import com.example.ui.screens.ProductDetailScreen
import com.example.ui.screens.ShopScreen
import com.example.ui.screens.TrackOrderScreen
import com.example.ui.theme.GadgetGullyTheme
import com.example.ui.theme.GgColors
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable

@Serializable data object RouteHome
@Serializable data object RouteShop
@Serializable data object RouteCart
@Serializable data object RouteTrack
@Serializable data object RouteAccount
@Serializable data class RouteProduct(val slug: String)
@Serializable data object RouteCheckout
@Serializable data class RouteOrder(val orderNo: String, val isFresh: Boolean = false)
@Serializable data object RouteMyOrders
@Serializable data object RouteAdmin
@Serializable data class RoutePolicy(val slug: String)

private data class BottomDest(
    val route: Any,
    val qualifiedName: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as GadgetGullyApp
        setContent {
            GadgetGullyTheme {
                val vm: StoreViewModel = viewModel(factory = StoreViewModel.Factory(app.repository))
                GadgetGullyNavHost(vm)
            }
        }
    }
}

@Composable
private fun GadgetGullyNavHost(vm: StoreViewModel) {
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val settings by vm.settings.collectAsStateWithLifecycle()
    val categories by vm.categories.collectAsStateWithLifecycle()
    val activeProducts by vm.activeProducts.collectAsStateWithLifecycle()
    val allProducts by vm.allProducts.collectAsStateWithLifecycle()
    val cartLines by vm.cartLines.collectAsStateWithLifecycle()
    val cartCount by vm.cartCount.collectAsStateWithLifecycle()
    val deliveryDraft by vm.deliveryDraft.collectAsStateWithLifecycle()
    val customer by vm.customer.collectAsStateWithLifecycle()
    val customerOrders by vm.customerOrders.collectAsStateWithLifecycle()
    val allOrders by vm.allOrders.collectAsStateWithLifecycle()
    val adminStats by vm.adminStats.collectAsStateWithLifecycle()
    val hasAdminAccount by vm.hasAdminAccount.collectAsStateWithLifecycle()
    val adminUsername by vm.adminUsername.collectAsStateWithLifecycle()
    val shopCategory by vm.shopCategorySlug.collectAsStateWithLifecycle()
    val shopQuery by vm.shopQuery.collectAsStateWithLifecycle()
    val shopSort by vm.shopSort.collectAsStateWithLifecycle()

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route.orEmpty()

    val topDestinations = remember {
        listOf(
            BottomDest(RouteHome, RouteHome::class.qualifiedName!!, "Home", Icons.Filled.Home, Icons.Outlined.Home, "nav_home"),
            BottomDest(RouteShop, RouteShop::class.qualifiedName!!, "Shop", Icons.Filled.Storefront, Icons.Outlined.Storefront, "nav_shop"),
            BottomDest(RouteCart, RouteCart::class.qualifiedName!!, "Cart", Icons.Filled.ShoppingCart, Icons.Outlined.ShoppingCart, "nav_cart"),
            BottomDest(RouteTrack, RouteTrack::class.qualifiedName!!, "Track", Icons.Filled.LocalShipping, Icons.Outlined.LocalShipping, "nav_track"),
            BottomDest(RouteAccount, RouteAccount::class.qualifiedName!!, "Account", Icons.Filled.Person, Icons.Outlined.Person, "nav_account")
        )
    }

    val showBottomBar = topDestinations.any { currentRoute.startsWith(it.qualifiedName) }

    fun navigateTop(dest: Any) {
        navController.navigate(dest) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    fun showAddedSnack() {
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            val res = snackbarHostState.showSnackbar(
                message = "Added to cart",
                actionLabel = "View cart"
            )
            if (res == SnackbarResult.ActionPerformed) {
                navigateTop(RouteCart)
            }
        }
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing),
        containerColor = GgColors.Paper,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = Color.White,
                    contentColor = GgColors.Ink
                ) {
                    topDestinations.forEach { dest ->
                        val selected = currentRoute.startsWith(dest.qualifiedName)
                        NavigationBarItem(
                            selected = selected,
                            onClick = { navigateTop(dest.route) },
                            modifier = Modifier.testTag(dest.testTag),
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = GgColors.Blue,
                                selectedTextColor = GgColors.Blue,
                                unselectedIconColor = GgColors.Muted,
                                unselectedTextColor = GgColors.Muted,
                                indicatorColor = GgColors.SoftBlueBg
                            ),
                            icon = {
                                if (dest.route == RouteCart && cartCount > 0) {
                                    BadgedBox(
                                        badge = {
                                            Badge(
                                                containerColor = GgColors.TagYellow,
                                                contentColor = GgColors.Ink
                                            ) {
                                                Text(cartCount.toString())
                                            }
                                        }
                                    ) {
                                        Icon(
                                            if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = dest.label
                                        )
                                    }
                                } else {
                                    Icon(
                                        if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label
                                    )
                                }
                            },
                            label = { Text(dest.label) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            NavHost(
                navController = navController,
                startDestination = RouteHome
            ) {
                composable<RouteHome> {
                    HomeScreen(
                        settings = settings,
                        categories = categories,
                        products = activeProducts,
                        onSearch = { q ->
                            vm.setShopFilter(categorySlug = null, query = q, sort = "featured")
                            navigateTop(RouteShop)
                        },
                        onOpenCategory = { slug ->
                            vm.setShopFilter(categorySlug = slug, query = "", sort = "featured")
                            navigateTop(RouteShop)
                        },
                        onOpenShop = { sort ->
                            vm.setShopFilter(categorySlug = null, query = "", sort = sort)
                            navigateTop(RouteShop)
                        },
                        onOpenProduct = { p -> navController.navigate(RouteProduct(p.slug)) },
                        onAddToCart = { p ->
                            vm.addToCart(p.id, 1)
                            showAddedSnack()
                        },
                        onOpenTrack = { navigateTop(RouteTrack) },
                        onOpenPolicy = { slug -> navController.navigate(RoutePolicy(slug)) }
                    )
                }

                composable<RouteShop> {
                    ShopScreen(
                        categories = categories,
                        products = activeProducts,
                        selectedCategorySlug = shopCategory,
                        query = shopQuery,
                        sort = shopSort,
                        onCategoryChange = { slug -> vm.setShopFilter(categorySlug = slug) },
                        onQueryChange = { q -> vm.setShopFilter(query = q) },
                        onSortChange = { s -> vm.setShopFilter(sort = s) },
                        onOpenProduct = { p -> navController.navigate(RouteProduct(p.slug)) },
                        onAddToCart = { p ->
                            vm.addToCart(p.id, 1)
                            showAddedSnack()
                        }
                    )
                }

                composable<RouteProduct> { entry ->
                    val route = entry.toRoute<RouteProduct>()
                    var product by remember(route.slug) {
                        mutableStateOf<ProductEntity?>(activeProducts.find { it.slug == route.slug })
                    }
                    LaunchedEffect(route.slug, activeProducts) {
                        product = activeProducts.find { it.slug == route.slug }
                            ?: vm.getProductBySlug(route.slug)
                    }
                    val related = remember(product, activeProducts) {
                        val p = product
                        if (p == null) emptyList()
                        else activeProducts.filter { it.id != p.id && it.categoryId == p.categoryId }.take(4)
                    }
                    ProductDetailScreen(
                        product = product,
                        categories = categories,
                        relatedProducts = related,
                        settings = settings,
                        onBack = { navController.popBackStack() },
                        onAddToCart = { p, qty ->
                            vm.addToCart(p.id, qty)
                            showAddedSnack()
                        },
                        onBuyNow = { p, qty ->
                            vm.addToCart(p.id, qty)
                            navController.navigate(RouteCheckout)
                        },
                        onOpenProduct = { p -> navController.navigate(RouteProduct(p.slug)) },
                        onOpenReturnsPolicy = { navController.navigate(RoutePolicy("returns")) }
                    )
                }

                composable<RouteCart> {
                    CartScreen(
                        cartLines = cartLines,
                        settings = settings,
                        onUpdateQty = { pid, qty -> vm.setCartQty(pid, qty) },
                        onOpenProduct = { p -> navController.navigate(RouteProduct(p.slug)) },
                        onStartShopping = { navigateTop(RouteShop) },
                        onCheckout = { navController.navigate(RouteCheckout) }
                    )
                }

                composable<RouteCheckout> {
                    CheckoutScreen(
                        cartLines = cartLines,
                        settings = settings,
                        initialDraft = deliveryDraft,
                        onBack = { navController.popBackStack() },
                        onPlaceOrder = { draft, method -> vm.placeOrder(draft, method) },
                        onOrderPlaced = { order ->
                            navController.navigate(RouteOrder(order.orderNo, isFresh = true)) {
                                popUpTo(RouteCart)
                            }
                        },
                        onOpenPolicy = { slug -> navController.navigate(RoutePolicy(slug)) }
                    )
                }

                composable<RouteTrack> {
                    TrackOrderScreen(
                        onLookup = { orderNo, phone -> vm.trackOrder(orderNo, phone) },
                        onOrderFound = { ow -> navController.navigate(RouteOrder(ow.order.orderNo, isFresh = false)) }
                    )
                }

                composable<RouteOrder> { entry ->
                    val route = entry.toRoute<RouteOrder>()
                    var orderWithItems by remember(route.orderNo) { mutableStateOf<OrderWithItems?>(null) }
                    LaunchedEffect(route.orderNo) {
                        orderWithItems = vm.loadOrderByNo(route.orderNo)
                    }
                    OrderDetailScreen(
                        orderWithItems = orderWithItems,
                        settings = settings,
                        isFresh = route.isFresh,
                        onBack = { navController.popBackStack() },
                        onSubmitUpiRef = { no, phone, utr -> vm.submitUpiReference(no, phone, utr) },
                        onOrderUpdated = { updated -> orderWithItems = updated },
                        onContinueShopping = { navigateTop(RouteHome) }
                    )
                }

                composable<RouteAccount> {
                    AccountScreen(
                        customer = customer,
                        onLogin = { email, pw -> vm.loginCustomer(email, pw) },
                        onRegister = { name, email, phone, pw -> vm.registerCustomer(name, email, phone, pw) },
                        onLogout = { vm.logoutCustomer() },
                        onOpenMyOrders = { navController.navigate(RouteMyOrders) },
                        onOpenAdmin = { navController.navigate(RouteAdmin) },
                        onOpenPolicy = { slug -> navController.navigate(RoutePolicy(slug)) }
                    )
                }

                composable<RouteMyOrders> {
                    MyOrdersScreen(
                        orders = customerOrders,
                        onBack = { navController.popBackStack() },
                        onOpenOrder = { ow -> navController.navigate(RouteOrder(ow.order.orderNo, isFresh = false)) }
                    )
                }

                composable<RouteAdmin> {
                    AdminScreen(
                        hasAdminAccount = hasAdminAccount,
                        adminUsername = adminUsername,
                        stats = adminStats,
                        orders = allOrders,
                        products = allProducts,
                        categories = categories,
                        settings = settings,
                        onRefreshHasAdmin = { vm.refreshHasAdmin() },
                        onSetupFirstAdmin = { u, p -> vm.setupFirstAdmin(u, p) },
                        onLoginAdmin = { u, p -> vm.loginAdmin(u, p) },
                        onLogoutAdmin = { vm.logoutAdmin() },
                        onUpdateOrder = { id, status, pay, sup, courier, track, notes ->
                            vm.updateOrder(id, status, pay, sup, courier, track, notes)
                        },
                        onSaveProduct = { p -> vm.saveProduct(p) },
                        onDeleteProduct = { id -> vm.deleteProduct(id) },
                        onAddCategory = { n, i -> vm.addCategory(n, i) },
                        onDeleteCategory = { id -> vm.deleteCategory(id) },
                        onSaveSettings = { s -> vm.saveSettings(s) },
                        onChangePassword = { c, n -> vm.changeAdminPassword(c, n) },
                        onBuildCsv = { list -> vm.buildOrdersCsv(list) },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable<RoutePolicy> { entry ->
                    val route = entry.toRoute<RoutePolicy>()
                    PolicyScreen(
                        slug = route.slug,
                        settings = settings,
                        onBack = { navController.popBackStack() }
                    )
                }
            }
        }
    }
}
