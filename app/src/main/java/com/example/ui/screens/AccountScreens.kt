package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.CustomerProfile
import com.example.data.OrderWithItems
import com.example.data.StoreFormat
import com.example.ui.components.AlertBanner
import com.example.ui.components.AlertKind
import com.example.ui.components.SmallBadge
import com.example.ui.components.orderStatusColors
import com.example.ui.theme.GgColors
import kotlinx.coroutines.launch

@Composable
fun AccountScreen(
    customer: CustomerProfile?,
    onLogin: suspend (email: String, password: String) -> Result<CustomerProfile>,
    onRegister: suspend (fullName: String, email: String, phone: String, password: String) -> Result<CustomerProfile>,
    onLogout: () -> Unit,
    onOpenMyOrders: () -> Unit,
    onOpenAdmin: () -> Unit,
    onOpenPolicy: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(GgColors.Paper),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = if (customer != null) "My Account" else "Account",
                style = MaterialTheme.typography.headlineMedium,
                color = GgColors.Ink
            )
        }

        if (customer != null) {
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, GgColors.Line)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            customer.fullName,
                            style = MaterialTheme.typography.headlineSmall,
                            color = GgColors.Ink
                        )
                        Text(customer.email, style = MaterialTheme.typography.bodyMedium, color = GgColors.Muted)
                        Text(customer.phone, style = MaterialTheme.typography.bodyMedium, color = GgColors.Muted)
                        Spacer(Modifier.height(6.dp))
                        OutlinedButton(
                            onClick = onLogout,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.testTag("customer_logout_button")
                        ) {
                            Icon(Icons.Default.Logout, contentDescription = null, modifier = Modifier.padding(end = 6.dp))
                            Text("Logout")
                        }
                    }
                }
            }
            item {
                AccountMenuCard(
                    icon = Icons.Default.ReceiptLong,
                    title = "My Orders",
                    subtitle = "View order history and tracking numbers",
                    onClick = onOpenMyOrders,
                    testTag = "open_my_orders_button"
                )
            }
        } else {
            item {
                AuthFormCard(
                    onLogin = { email, pw -> scope.launch { onLogin(email, pw) } },
                    onLoginSuspend = onLogin,
                    onRegisterSuspend = onRegister
                )
            }
        }

        item {
            AccountMenuCard(
                icon = Icons.Default.AdminPanelSettings,
                title = "Store admin",
                subtitle = "Manage orders, products, categories and settings",
                onClick = onOpenAdmin,
                testTag = "open_admin_button"
            )
        }

        item {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color.White,
                border = BorderStroke(1.dp, GgColors.Line)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        "Help & Policies",
                        style = MaterialTheme.typography.titleMedium,
                        color = GgColors.Ink,
                        modifier = Modifier.padding(start = 16.dp, top = 14.dp, bottom = 6.dp)
                    )
                    listOf(
                        "shipping" to "Shipping policy",
                        "returns" to "Returns and refunds",
                        "privacy" to "Privacy policy",
                        "terms" to "Terms of service",
                        "contact" to "Contact us"
                    ).forEachIndexed { idx, (slug, label) ->
                        if (idx > 0) HorizontalDivider(color = GgColors.Line)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onOpenPolicy(slug) }
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(Icons.Default.Description, contentDescription = null, tint = GgColors.Muted)
                                Text(label, style = MaterialTheme.typography.bodyMedium, color = GgColors.Ink)
                            }
                            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = GgColors.Muted)
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun AuthFormCard(
    onLogin: (String, String) -> Unit,
    onLoginSuspend: suspend (String, String) -> Result<CustomerProfile>,
    onRegisterSuspend: suspend (String, String, String, String) -> Result<CustomerProfile>
) {
    val scope = rememberCoroutineScope()
    var tab by remember { mutableIntStateOf(0) }
    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var isError by remember { mutableStateOf(true) }
    var busy by remember { mutableStateOf(false) }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color.White,
        border = BorderStroke(1.dp, GgColors.Line)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            TabRow(selectedTabIndex = tab, containerColor = Color.White) {
                Tab(
                    selected = tab == 0,
                    onClick = { tab = 0; message = "" },
                    text = { Text("Login") }
                )
                Tab(
                    selected = tab == 1,
                    onClick = { tab = 1; message = "" },
                    text = { Text("Create Account") }
                )
            }
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (message.isNotBlank()) {
                    AlertBanner(message, if (isError) AlertKind.Error else AlertKind.Success)
                }
                if (tab == 1) {
                    OutlinedTextField(
                        value = fullName,
                        onValueChange = { fullName = it },
                        label = { Text("Full name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("register_name_input")
                    )
                }
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    modifier = Modifier.fillMaxWidth().testTag("auth_email_input")
                )
                if (tab == 1) {
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it.filter { c -> c.isDigit() }.take(14) },
                        label = { Text("Mobile number") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        modifier = Modifier.fillMaxWidth().testTag("register_phone_input")
                    )
                }
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Password") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    modifier = Modifier.fillMaxWidth().testTag("auth_password_input")
                )
                if (tab == 1) {
                    OutlinedTextField(
                        value = confirmPassword,
                        onValueChange = { confirmPassword = it },
                        label = { Text("Confirm password") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        modifier = Modifier.fillMaxWidth().testTag("register_confirm_input")
                    )
                }
                Button(
                    onClick = {
                        if (busy) return@Button
                        message = ""
                        if (tab == 1 && password != confirmPassword) {
                            isError = true
                            message = "Passwords do not match."
                            return@Button
                        }
                        busy = true
                        scope.launch {
                            val res = if (tab == 0) {
                                onLoginSuspend(email, password)
                            } else {
                                onRegisterSuspend(fullName, email, phone, password)
                            }
                            busy = false
                            res.onFailure {
                                isError = true
                                message = it.message ?: "Authentication failed."
                            }
                        }
                    },
                    enabled = !busy,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = GgColors.Blue),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("auth_submit_button")
                ) {
                    Text(
                        when {
                            busy && tab == 0 -> "Logging in..."
                            busy && tab == 1 -> "Creating Account..."
                            tab == 0 -> "Login"
                            else -> "Create Account"
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun AccountMenuCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color.White,
        border = BorderStroke(1.dp, GgColors.Line),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(icon, contentDescription = null, tint = GgColors.Blue)
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = GgColors.Ink)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = GgColors.Muted)
            }
            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = GgColors.Muted)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyOrdersScreen(
    orders: List<OrderWithItems>,
    onBack: () -> Unit,
    onOpenOrder: (OrderWithItems) -> Unit
) {
    Scaffold(
        containerColor = GgColors.Paper,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White),
                title = { Text("My Orders") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { pad ->
        if (orders.isEmpty()) {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(pad),
                contentPadding = PaddingValues(16.dp)
            ) {
                item {
                    AlertBanner("You have not placed any orders yet.", AlertKind.Info)
                }
            }
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(pad),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(orders, key = { it.order.id }) { ow ->
                val o = ow.order
                val (bg, fg) = orderStatusColors(o.status)
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, GgColors.Line),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenOrder(ow) }
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Order Number", style = MaterialTheme.typography.bodySmall, color = GgColors.Muted)
                                Text(o.orderNo, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold))
                            }
                            SmallBadge(StoreFormat.orderStatusLabel(o.status), bg, fg)
                        }
                        HorizontalDivider(color = GgColors.Line)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(StoreFormat.formatDateTime(o.createdAt), style = MaterialTheme.typography.bodySmall, color = GgColors.Muted)
                            Text(
                                StoreFormat.inr(o.total),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = GgColors.Ink
                            )
                        }
                        Text(
                            "${StoreFormat.paymentMethodLabel(o.paymentMethod)} • ${StoreFormat.payStatusLabel(o.paymentStatus)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = GgColors.Muted
                        )
                        ow.items.forEach { item ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(item.name, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                                Text("Qty: ${item.qty}", style = MaterialTheme.typography.bodySmall, color = GgColors.Muted)
                            }
                        }
                        if (o.trackingNo.isNotBlank()) {
                            Text(
                                "Tracking: ${o.courier.ifBlank { "Courier" }} — ${o.trackingNo}",
                                style = MaterialTheme.typography.labelMedium,
                                color = GgColors.Blue
                            )
                        }
                    }
                }
            }
        }
    }
}
