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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CartLine
import com.example.data.DeliveryDraft
import com.example.data.OrderEntity
import com.example.data.StoreFormat
import com.example.data.StoreSettings
import com.example.ui.components.AlertBanner
import com.example.ui.components.AlertKind
import com.example.ui.components.SummaryBreakdown
import com.example.ui.theme.GgColors
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CheckoutScreen(
    cartLines: List<CartLine>,
    settings: StoreSettings,
    initialDraft: DeliveryDraft,
    onBack: () -> Unit,
    onPlaceOrder: suspend (DeliveryDraft, String) -> Result<OrderEntity>,
    onOrderPlaced: (OrderEntity) -> Unit,
    onOpenPolicy: (String) -> Unit
) {
    val scope = rememberCoroutineScope()
    var name by remember { mutableStateOf(initialDraft.name) }
    var phone by remember { mutableStateOf(initialDraft.phone) }
    var email by remember { mutableStateOf(initialDraft.email) }
    var address by remember { mutableStateOf(initialDraft.address) }
    var city by remember { mutableStateOf(initialDraft.city) }
    var state by remember { mutableStateOf(initialDraft.state) }
    var pincode by remember { mutableStateOf(initialDraft.pincode) }
    var stateMenuOpen by remember { mutableStateOf(false) }

    LaunchedEffect(initialDraft) {
        if (name.isBlank() && initialDraft.name.isNotBlank()) name = initialDraft.name
        if (phone.isBlank() && initialDraft.phone.isNotBlank()) phone = initialDraft.phone
        if (email.isBlank() && initialDraft.email.isNotBlank()) email = initialDraft.email
        if (address.isBlank() && initialDraft.address.isNotBlank()) address = initialDraft.address
        if (city.isBlank() && initialDraft.city.isNotBlank()) city = initialDraft.city
        if (state.isBlank() && initialDraft.state.isNotBlank()) state = initialDraft.state
        if (pincode.isBlank() && initialDraft.pincode.isNotBlank()) pincode = initialDraft.pincode
    }

    val methods = remember(settings) {
        buildList {
            if (settings.codEnabled) {
                val feeText = if (settings.codFee > 0) " ${StoreFormat.inr(settings.codFee)} extra." else ""
                add(Triple("cod", "Cash on Delivery", "Pay in cash when the order arrives.$feeText We may confirm your order by phone or WhatsApp first."))
            }
            if (settings.upiEnabled) {
                val disc = if (settings.prepaidDiscountPct > 0) " Save ${settings.prepaidDiscountPct}%." else ""
                add(Triple("upi", "UPI", "Pay with any UPI app after placing the order.$disc"))
            }
        }
    }

    var selectedMethod by remember(methods) { mutableStateOf(methods.firstOrNull()?.first ?: "") }
    var errorMsg by remember { mutableStateOf("") }
    var submitting by remember { mutableStateOf(false) }

    val totals = StoreFormat.calcTotals(cartLines, settings, selectedMethod.ifBlank { null })

    Scaffold(
        containerColor = GgColors.Paper,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White),
                title = { Text("Checkout", style = MaterialTheme.typography.titleLarge) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (errorMsg.isNotBlank()) {
                item { AlertBanner(errorMsg, AlertKind.Error) }
            }

            if (methods.isEmpty()) {
                item {
                    AlertBanner(
                        "The store has no payment method turned on. Turn on Cash on Delivery or add a UPI ID in Store Admin Settings.",
                        AlertKind.Info
                    )
                }
            }

            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, GgColors.Line)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("Delivery details", style = MaterialTheme.typography.titleLarge, color = GgColors.Ink)
                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it },
                            label = { Text("Full name") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("checkout_name")
                        )
                        OutlinedTextField(
                            value = phone,
                            onValueChange = { phone = it.filter { c -> c.isDigit() || c == '+' || c == ' ' }.take(14) },
                            label = { Text("Mobile number") },
                            supportingText = { Text("We call or message this number about your delivery.") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            modifier = Modifier.fillMaxWidth().testTag("checkout_phone")
                        )
                        OutlinedTextField(
                            value = email,
                            onValueChange = { email = it },
                            label = { Text("Email (optional)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            modifier = Modifier.fillMaxWidth().testTag("checkout_email")
                        )
                        OutlinedTextField(
                            value = address,
                            onValueChange = { address = it.take(300) },
                            label = { Text("Full address") },
                            supportingText = { Text("House or flat number, street, landmark.") },
                            minLines = 2,
                            maxLines = 4,
                            modifier = Modifier.fillMaxWidth().testTag("checkout_address")
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = city,
                                onValueChange = { city = it.take(60) },
                                label = { Text("City") },
                                singleLine = true,
                                modifier = Modifier.weight(1f).testTag("checkout_city")
                            )
                            OutlinedTextField(
                                value = pincode,
                                onValueChange = { pincode = it.filter { c -> c.isDigit() }.take(6) },
                                label = { Text("Pincode") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(0.85f).testTag("checkout_pincode")
                            )
                        }
                        ExposedDropdownMenuBox(
                            expanded = stateMenuOpen,
                            onExpandedChange = { stateMenuOpen = it }
                        ) {
                            OutlinedTextField(
                                value = state,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("State") },
                                placeholder = { Text("Select state") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = stateMenuOpen) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                    .testTag("checkout_state")
                            )
                            ExposedDropdownMenu(
                                expanded = stateMenuOpen,
                                onDismissRequest = { stateMenuOpen = false }
                            ) {
                                StoreFormat.INDIAN_STATES.forEach { st ->
                                    DropdownMenuItem(
                                        text = { Text(st) },
                                        onClick = {
                                            state = st
                                            stateMenuOpen = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, GgColors.Line)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("Payment", style = MaterialTheme.typography.titleLarge, color = GgColors.Ink)
                        methods.forEach { (code, title, desc) ->
                            val selected = selectedMethod == code
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) GgColors.SoftBlueBg else Color.White,
                                border = BorderStroke(1.5.dp, if (selected) GgColors.Blue else GgColors.Line),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { selectedMethod = code }
                                    .testTag("pay_option_$code")
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    RadioButton(
                                        selected = selected,
                                        onClick = { selectedMethod = code },
                                        colors = RadioButtonDefaults.colors(selectedColor = GgColors.Blue)
                                    )
                                    Column(modifier = Modifier.padding(top = 10.dp, end = 8.dp)) {
                                        Text(title, style = MaterialTheme.typography.titleSmall, color = GgColors.Ink)
                                        Text(desc, style = MaterialTheme.typography.bodySmall, color = GgColors.Muted)
                                    }
                                }
                            }
                        }
                        // Honest Razorpay TODO note mirroring server requirement
                        AlertBanner(
                            text = stringResource(R.string.razorpay_todo_notice),
                            kind = AlertKind.Info
                        )
                    }
                }
            }

            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color.White,
                    border = BorderStroke(1.5.dp, GgColors.Ink)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("Your order", style = MaterialTheme.typography.titleLarge, color = GgColors.Ink)
                        cartLines.forEach { line ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "${line.product.name} × ${line.qty}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = GgColors.Ink,
                                    modifier = Modifier.weight(1f).padding(end = 8.dp)
                                )
                                Text(
                                    text = StoreFormat.inr(line.product.price * line.qty),
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = GgColors.Ink
                                )
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                        SummaryBreakdown(totals)
                        Spacer(Modifier.height(6.dp))
                        Button(
                            onClick = {
                                if (methods.isEmpty() || submitting) return@Button
                                submitting = true
                                errorMsg = ""
                                scope.launch {
                                    val draft = DeliveryDraft(name, phone, email, address, city, state, pincode)
                                    val res = onPlaceOrder(draft, selectedMethod)
                                    submitting = false
                                    res.onSuccess { onOrderPlaced(it) }
                                        .onFailure { errorMsg = it.message ?: "Could not place order." }
                                }
                            },
                            enabled = !submitting && methods.isNotEmpty() && cartLines.isNotEmpty(),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = GgColors.Blue),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("place_order_button")
                        ) {
                            Text(if (submitting) "Placing your order..." else stringResource(R.string.place_order))
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("By placing this order you agree to our", style = MaterialTheme.typography.bodySmall, color = GgColors.Muted)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text(
                                "Terms",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                color = GgColors.Blue,
                                modifier = Modifier.clickable { onOpenPolicy("terms") }.padding(vertical = 4.dp)
                            )
                            Text(
                                "Return policy",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                color = GgColors.Blue,
                                modifier = Modifier.clickable { onOpenPolicy("returns") }.padding(vertical = 4.dp)
                            )
                            Text(
                                "Privacy",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                color = GgColors.Blue,
                                modifier = Modifier.clickable { onOpenPolicy("privacy") }.padding(vertical = 4.dp)
                            )
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}
