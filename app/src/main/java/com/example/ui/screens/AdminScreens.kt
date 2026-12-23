package com.example.ui.screens

import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.AdminStats
import com.example.data.CategoryEntity
import com.example.data.OrderWithItems
import com.example.data.ProductEntity
import com.example.data.StoreFormat
import com.example.data.StoreSettings
import com.example.ui.components.AlertBanner
import com.example.ui.components.AlertKind
import com.example.ui.components.LogoMark
import com.example.ui.components.SmallBadge
import com.example.ui.components.copyToClipboard
import com.example.ui.components.openExternalUrl
import com.example.ui.components.orderStatusColors
import com.example.ui.components.payStatusColors
import com.example.ui.components.shareText
import com.example.ui.theme.GgColors
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminScreen(
    hasAdminAccount: Boolean,
    adminUsername: String?,
    stats: AdminStats,
    orders: List<OrderWithItems>,
    products: List<ProductEntity>,
    categories: List<CategoryEntity>,
    settings: StoreSettings,
    onRefreshHasAdmin: suspend () -> Unit,
    onSetupFirstAdmin: suspend (username: String, password: String) -> Result<String>,
    onLoginAdmin: suspend (username: String, password: String) -> Result<String>,
    onLogoutAdmin: () -> Unit,
    onUpdateOrder: suspend (Int, String, String, Boolean, String, String, String) -> Result<OrderWithItems>,
    onSaveProduct: suspend (ProductEntity) -> Result<Unit>,
    onDeleteProduct: (Int) -> Unit,
    onAddCategory: suspend (name: String, icon: String) -> Result<Unit>,
    onDeleteCategory: (Int) -> Unit,
    onSaveSettings: suspend (StoreSettings) -> Result<Unit>,
    onChangePassword: suspend (current: String, next: String) -> Result<Unit>,
    onBuildCsv: (List<OrderWithItems>) -> String,
    onBack: () -> Unit
) {
    LaunchedEffect(Unit) { onRefreshHasAdmin() }

    if (adminUsername == null) {
        Scaffold(
            containerColor = GgColors.AdminBg,
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = GgColors.Ink,
                        titleContentColor = Color.White,
                        navigationIconContentColor = Color.White
                    ),
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            LogoMark(size = 24.dp, useGradient = false)
                            Text("Store admin")
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    }
                )
            }
        ) { pad ->
            AdminAuthView(
                isFirstRunSetup = !hasAdminAccount,
                onSetupFirstAdmin = onSetupFirstAdmin,
                onLoginAdmin = onLoginAdmin,
                modifier = Modifier.padding(pad)
            )
        }
        return
    }

    var selectedTab by remember { mutableIntStateOf(0) }
    var orderFilter by remember { mutableStateOf("all") }

    Scaffold(
        containerColor = GgColors.AdminBg,
        topBar = {
            Column(modifier = Modifier.background(GgColors.Ink)) {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = GgColors.Ink,
                        titleContentColor = Color.White,
                        navigationIconContentColor = Color.White,
                        actionIconContentColor = Color.White
                    ),
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            LogoMark(size = 24.dp, useGradient = false)
                            Text("Admin")
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to store")
                        }
                    },
                    actions = {
                        IconButton(onClick = onLogoutAdmin, modifier = Modifier.testTag("admin_logout_button")) {
                            Icon(Icons.Default.Logout, contentDescription = "Log out")
                        }
                    }
                )
                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = GgColors.Ink,
                    contentColor = Color.White,
                    indicator = { positions ->
                        TabRowDefaults.SecondaryIndicator(
                            modifier = Modifier.tabIndicatorOffset(positions[selectedTab]),
                            color = GgColors.TagYellow
                        )
                    }
                ) {
                    listOf("Dashboard", "Orders", "Products", "Settings").forEachIndexed { idx, label ->
                        Tab(
                            selected = selectedTab == idx,
                            onClick = { selectedTab = idx },
                            text = {
                                Text(
                                    label,
                                    color = if (selectedTab == idx) Color.White else GgColors.AdminNavText,
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                        )
                    }
                }
            }
        }
    ) { pad ->
        when (selectedTab) {
            0 -> AdminDashboardTab(
                stats = stats,
                onJumpOrders = { filter ->
                    orderFilter = filter
                    selectedTab = 1
                },
                modifier = Modifier.padding(pad)
            )
            1 -> AdminOrdersTab(
                orders = orders,
                settings = settings,
                activeFilter = orderFilter,
                onFilterChange = { orderFilter = it },
                onUpdateOrder = onUpdateOrder,
                onBuildCsv = onBuildCsv,
                modifier = Modifier.padding(pad)
            )
            2 -> AdminProductsTab(
                products = products,
                categories = categories,
                onSaveProduct = onSaveProduct,
                onDeleteProduct = onDeleteProduct,
                onAddCategory = onAddCategory,
                onDeleteCategory = onDeleteCategory,
                modifier = Modifier.padding(pad)
            )
            3 -> AdminSettingsTab(
                settings = settings,
                onSaveSettings = onSaveSettings,
                onChangePassword = onChangePassword,
                modifier = Modifier.padding(pad)
            )
        }
    }
}

@Composable
private fun AdminAuthView(
    isFirstRunSetup: Boolean,
    onSetupFirstAdmin: suspend (String, String) -> Result<String>,
    onLoginAdmin: suspend (String, String) -> Result<String>,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    var username by remember { mutableStateOf(if (isFirstRunSetup) "admin" else "") }
    var password by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = Color.White,
            border = BorderStroke(1.5.dp, GgColors.Ink),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = if (isFirstRunSetup) "Create admin account" else "Store admin",
                    style = MaterialTheme.typography.headlineSmall,
                    color = GgColors.Ink
                )
                if (isFirstRunSetup) {
                    Text(
                        text = "Set up your store owner username and a password (10+ characters) to unlock the admin panel.",
                        style = MaterialTheme.typography.bodySmall,
                        color = GgColors.Muted
                    )
                }
                if (errorMsg.isNotBlank()) AlertBanner(errorMsg, AlertKind.Error)
                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it },
                    label = { Text("Username") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("admin_username_input")
                )
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text(if (isFirstRunSetup) "New password (10+ characters)" else "Password") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    modifier = Modifier.fillMaxWidth().testTag("admin_password_input")
                )
                Button(
                    onClick = {
                        if (busy) return@Button
                        errorMsg = ""
                        busy = true
                        scope.launch {
                            val res = if (isFirstRunSetup) {
                                onSetupFirstAdmin(username, password)
                            } else {
                                onLoginAdmin(username, password)
                            }
                            busy = false
                            res.onFailure { errorMsg = it.message ?: "Authentication failed." }
                        }
                    },
                    enabled = !busy,
                    colors = ButtonDefaults.buttonColors(containerColor = GgColors.Blue),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("admin_login_submit")
                ) {
                    Text(if (isFirstRunSetup) "Create & enter admin" else "Log in")
                }
            }
        }
    }
}

@Composable
private fun AdminDashboardTab(
    stats: AdminStats,
    onJumpOrders: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val maxOrders = (stats.days.maxOfOrNull { it.orders } ?: 0).coerceAtLeast(1)

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Dashboard", style = MaterialTheme.typography.headlineMedium, color = GgColors.Ink)
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatCard(
                    value = stats.toOrder.toString(),
                    label = "Orders to place with supplier",
                    alert = stats.toOrder > 0,
                    onClick = { onJumpOrders("todo:supplier") },
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    value = stats.toVerify.toString(),
                    label = "UPI payments to verify",
                    alert = stats.toVerify > 0,
                    onClick = { onJumpOrders("todo:verify") },
                    modifier = Modifier.weight(1f)
                )
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatCard(
                    value = stats.activeOrders.toString(),
                    label = "Active orders (of ${stats.totalOrders})",
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    value = StoreFormat.inr(stats.revenue),
                    label = "Order value, excl. cancelled",
                    modifier = Modifier.weight(1f)
                )
            }
        }
        item {
            StatCard(
                value = StoreFormat.inr(stats.estProfit),
                label = "Product margin (est.)",
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(4.dp))
            Text(
                "Margin is selling price minus supplier cost. It excludes ads, fees, shipping you pay the supplier, and returns.",
                style = MaterialTheme.typography.bodySmall,
                color = GgColors.Muted
            )
        }

        // 7-day Orders Bar Chart
        item {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color.White,
                border = BorderStroke(1.dp, GgColors.Line)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Orders, last 7 days", style = MaterialTheme.typography.titleLarge, color = GgColors.Ink)
                    Row(
                        modifier = Modifier.fillMaxWidth().height(140.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.Bottom
                    ) {
                        stats.days.forEach { d ->
                            val frac = (d.orders.toFloat() / maxOrders).coerceIn(0f, 1f)
                            Column(
                                modifier = Modifier.weight(1f),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Bottom
                            ) {
                                Text(d.orders.toString(), style = MaterialTheme.typography.labelSmall, color = GgColors.Ink)
                                Spacer(Modifier.height(4.dp))
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height((90f * frac).dp.coerceAtLeast(4.dp))
                                        .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                                        .background(if (d.orders > 0) GgColors.Blue else GgColors.Line)
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(d.label, style = MaterialTheme.typography.labelSmall, color = GgColors.Muted, textAlign = TextAlign.Center)
                            }
                        }
                    }
                }
            }
        }

        // Best sellers
        item {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color.White,
                border = BorderStroke(1.dp, GgColors.Line)
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Best sellers", style = MaterialTheme.typography.titleLarge, color = GgColors.Ink)
                    if (stats.topSellers.isEmpty()) {
                        Text("No sales yet.", style = MaterialTheme.typography.bodyMedium, color = GgColors.Muted)
                    } else {
                        stats.topSellers.forEachIndexed { idx, s ->
                            if (idx > 0) HorizontalDivider(color = GgColors.Line)
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(s.name, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f).padding(end = 8.dp))
                                Text("${s.qty} sold", style = MaterialTheme.typography.labelLarge, color = GgColors.Ink)
                            }
                        }
                    }
                }
            }
        }

        // Low stock
        item {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color.White,
                border = BorderStroke(1.dp, GgColors.Line)
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Low stock", style = MaterialTheme.typography.titleLarge, color = GgColors.Ink)
                    if (stats.lowStock.isEmpty()) {
                        Text(
                            "Nothing is running low. Products with blank stock are not tracked.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = GgColors.Muted
                        )
                    } else {
                        stats.lowStock.forEachIndexed { idx, p ->
                            if (idx > 0) HorizontalDivider(color = GgColors.Line)
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(p.name, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f).padding(end = 8.dp))
                                Text("${p.stock} left", style = MaterialTheme.typography.labelLarge, color = GgColors.Red)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatCard(
    value: String,
    label: String,
    alert: Boolean = false,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = if (onClick != null) modifier.clickable(onClick = onClick) else modifier,
        shape = RoundedCornerShape(14.dp),
        color = if (alert) GgColors.AmberStatBg else Color.White,
        border = BorderStroke(1.5.dp, if (alert) GgColors.AmberBorder else GgColors.Line)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                color = GgColors.Ink
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = GgColors.Muted
            )
        }
    }
}

@Composable
private fun AdminOrdersTab(
    orders: List<OrderWithItems>,
    settings: StoreSettings,
    activeFilter: String,
    onFilterChange: (String) -> Unit,
    onUpdateOrder: suspend (Int, String, String, Boolean, String, String, String) -> Result<OrderWithItems>,
    onBuildCsv: (List<OrderWithItems>) -> String,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var search by remember { mutableStateOf("") }

    val filters = listOf(
        "all" to "All",
        "todo:supplier" to "To order",
        "todo:verify" to "Verify UPI",
        "status:new" to "New",
        "status:confirmed" to "Confirmed",
        "status:shipped" to "Shipped",
        "status:delivered" to "Delivered",
        "status:cancelled" to "Cancelled",
        "status:rto" to "RTO"
    )

    val filtered = remember(orders, activeFilter, search) {
        val q = search.trim().lowercase()
        orders.filter { ow ->
            val o = ow.order
            val fOk = when {
                activeFilter == "todo:supplier" -> !o.supplierOrdered && o.status in listOf("new", "confirmed")
                activeFilter == "todo:verify" -> o.paymentStatus == "verifying"
                activeFilter.startsWith("status:") -> o.status == activeFilter.removePrefix("status:")
                else -> true
            }
            val qOk = q.isEmpty() || o.orderNo.lowercase().contains(q) || o.name.lowercase().contains(q) || o.phone.contains(q)
            fOk && qOk
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Orders", style = MaterialTheme.typography.headlineMedium, color = GgColors.Ink)
                OutlinedButton(
                    onClick = {
                        val csv = onBuildCsv(filtered)
                        shareText(context, "Export orders CSV", csv, "text/csv")
                    },
                    enabled = filtered.isNotEmpty(),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.padding(end = 6.dp))
                    Text("CSV")
                }
            }
        }
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(filters) { (key, label) ->
                    FilterChip(
                        selected = activeFilter == key,
                        onClick = { onFilterChange(key) },
                        label = { Text(label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = GgColors.Ink,
                            selectedLabelColor = Color.White,
                            containerColor = Color.White
                        )
                    )
                }
            }
        }
        item {
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                placeholder = { Text("Search order no, name or phone") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }
        if (filtered.isEmpty()) {
            item {
                AlertBanner("No orders here. Orders appear as soon as a customer checks out.", AlertKind.Info)
            }
        } else {
            items(filtered, key = { it.order.id }) { ow ->
                AdminOrderCard(
                    orderWithItems = ow,
                    storeName = settings.storeName,
                    onUpdateOrder = onUpdateOrder
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AdminOrderCard(
    orderWithItems: OrderWithItems,
    storeName: String,
    onUpdateOrder: suspend (Int, String, String, Boolean, String, String, String) -> Result<OrderWithItems>
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val o = orderWithItems.order
    var expanded by remember { mutableStateOf(false) }

    var status by remember(o.id, o.status) { mutableStateOf(o.status) }
    var payStatus by remember(o.id, o.paymentStatus) { mutableStateOf(o.paymentStatus) }
    var supplierOrdered by remember(o.id, o.supplierOrdered) { mutableStateOf(o.supplierOrdered) }
    var courier by remember(o.id, o.courier) { mutableStateOf(o.courier) }
    var trackingNo by remember(o.id, o.trackingNo) { mutableStateOf(o.trackingNo) }
    var notes by remember(o.id, o.notes) { mutableStateOf(o.notes) }
    var statusMenu by remember { mutableStateOf(false) }
    var payMenu by remember { mutableStateOf(false) }
    var saving by remember { mutableStateOf(false) }

    val needsSupplier = !o.supplierOrdered && o.status in listOf("new", "confirmed")
    val locked = o.status == "cancelled"
    val (sBg, sFg) = orderStatusColors(o.status)
    val (pBg, pFg) = payStatusColors(o.paymentStatus)

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color.White,
        border = BorderStroke(if (expanded) 1.5.dp else 1.dp, if (expanded) GgColors.Ink else GgColors.Line)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded }
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(o.orderNo, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold))
                        Text(StoreFormat.inr(o.total), style = MaterialTheme.typography.titleSmall, color = GgColors.Ink)
                    }
                    Text("${o.name}, ${o.city}", style = MaterialTheme.typography.bodySmall, color = GgColors.Muted)
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        SmallBadge(StoreFormat.orderStatusShort(o.status), sBg, sFg)
                        SmallBadge(StoreFormat.payStatusLabel(o.paymentStatus), pBg, pFg)
                        if (needsSupplier) SmallBadge("Order from supplier", GgColors.Ink, Color.White)
                    }
                }
                Icon(
                    if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = if (expanded) "Collapse" else "Expand"
                )
            }

            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 14.dp, end = 14.dp, bottom = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HorizontalDivider(color = GgColors.Line)
                    Text("Customer", style = MaterialTheme.typography.titleSmall)
                    Text(
                        "${o.name}\n${o.phone}${if (o.email.isNotBlank()) "\n${o.email}" else ""}\n${o.address}\n${o.city}, ${o.state} - ${o.pincode}",
                        style = MaterialTheme.typography.bodySmall,
                        color = GgColors.Ink
                    )
                    if (o.paymentRef.isNotBlank()) {
                        Text("Payment ref: ${o.paymentRef}", style = MaterialTheme.typography.labelMedium, color = GgColors.Blue)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                val itemsStr = orderWithItems.items.joinToString(", ") { "${it.name} x${it.qty}" }
                                val msg = if (o.status == "shipped" && o.trackingNo.isNotBlank()) {
                                    "Hi ${o.name}, your order ${o.orderNo} from $storeName has shipped via ${o.courier.ifBlank { "our courier" }}. Tracking number: ${o.trackingNo}."
                                } else {
                                    val payLine = if (o.paymentMethod == "cod") " Please keep ${StoreFormat.inr(o.total)} ready as cash on delivery." else ""
                                    "Hi ${o.name}, this is $storeName. We received your order ${o.orderNo} ($itemsStr) for ${StoreFormat.inr(o.total)}. Delivery to ${o.city} - ${o.pincode}.$payLine Please reply YES to confirm your order."
                                }
                                openExternalUrl(context, "https://wa.me/91${o.phone}?text=${Uri.encode(msg)}")
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = GgColors.WhatsAppGreen),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("WhatsApp")
                        }
                        OutlinedButton(
                            onClick = {
                                val block = buildString {
                                    appendLine(o.name)
                                    appendLine(o.phone)
                                    appendLine(o.address)
                                    appendLine("${o.city}, ${o.state} - ${o.pincode}")
                                    appendLine()
                                    orderWithItems.items.forEach { appendLine("${it.name} x ${it.qty}") }
                                    appendLine("Order ref: ${o.orderNo}")
                                    append(if (o.paymentMethod == "cod") "COD amount to collect: ${o.total}" else "Prepaid: no cash to collect")
                                }
                                copyToClipboard(context, "Supplier details", block)
                                Toast.makeText(context, "Supplier details copied", Toast.LENGTH_SHORT).show()
                            },
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Copy supplier")
                        }
                    }

                    Text("Items", style = MaterialTheme.typography.titleSmall)
                    orderWithItems.items.forEach { item ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("${item.name} × ${item.qty}", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                            Text(StoreFormat.inr(item.price), style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold))
                        }
                    }
                    Text(
                        if (orderWithItems.costKnown) "Product margin: ${StoreFormat.inr(orderWithItems.profit)}" else "Add supplier cost to products to see margin.",
                        style = MaterialTheme.typography.bodySmall,
                        color = GgColors.Muted
                    )

                    HorizontalDivider(color = GgColors.Line)
                    if (locked) {
                        AlertBanner("This order is cancelled and stock was returned. It cannot be reopened.", AlertKind.Info)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = supplierOrdered, onCheckedChange = { supplierOrdered = it })
                        Text("Ordered from supplier", style = MaterialTheme.typography.bodyMedium)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ExposedDropdownMenuBox(
                            expanded = statusMenu,
                            onExpandedChange = { if (!locked) statusMenu = it },
                            modifier = Modifier.weight(1f)
                        ) {
                            OutlinedTextField(
                                value = StoreFormat.orderStatusShort(status),
                                onValueChange = {},
                                readOnly = true,
                                enabled = !locked,
                                label = { Text("Status") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(statusMenu) },
                                modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable)
                            )
                            ExposedDropdownMenu(expanded = statusMenu, onDismissRequest = { statusMenu = false }) {
                                StoreFormat.ORDER_STATUSES.forEach { st ->
                                    DropdownMenuItem(
                                        text = { Text(StoreFormat.orderStatusShort(st)) },
                                        onClick = { status = st; statusMenu = false }
                                    )
                                }
                            }
                        }
                        ExposedDropdownMenuBox(
                            expanded = payMenu,
                            onExpandedChange = { payMenu = it },
                            modifier = Modifier.weight(1f)
                        ) {
                            OutlinedTextField(
                                value = StoreFormat.payStatusLabel(payStatus),
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Payment") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(payMenu) },
                                modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable)
                            )
                            ExposedDropdownMenu(expanded = payMenu, onDismissRequest = { payMenu = false }) {
                                StoreFormat.PAY_STATUSES.forEach { ps ->
                                    DropdownMenuItem(
                                        text = { Text(StoreFormat.payStatusLabel(ps)) },
                                        onClick = { payStatus = ps; payMenu = false }
                                    )
                                }
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = courier,
                            onValueChange = { courier = it },
                            label = { Text("Courier") },
                            placeholder = { Text("Delhivery") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = trackingNo,
                            onValueChange = { trackingNo = it },
                            label = { Text("Tracking no.") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("Private notes") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = {
                            if (saving) return@Button
                            saving = true
                            scope.launch {
                                val res = onUpdateOrder(o.id, status, payStatus, supplierOrdered, courier, trackingNo, notes)
                                saving = false
                                res.onSuccess { Toast.makeText(context, "Order saved", Toast.LENGTH_SHORT).show() }
                                    .onFailure { Toast.makeText(context, it.message ?: "Error", Toast.LENGTH_LONG).show() }
                            }
                        },
                        enabled = !saving,
                        colors = ButtonDefaults.buttonColors(containerColor = GgColors.Blue),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(if (saving) "Saving..." else "Save changes")
                    }
                }
            }
        }
    }
}
