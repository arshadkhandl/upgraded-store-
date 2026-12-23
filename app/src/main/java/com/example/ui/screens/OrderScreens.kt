package com.example.ui.screens

import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CheckoutTotals
import com.example.data.OrderWithItems
import com.example.data.StoreFormat
import com.example.data.StoreSettings
import com.example.ui.components.AlertBanner
import com.example.ui.components.AlertKind
import com.example.ui.components.SmallBadge
import com.example.ui.components.SummaryBreakdown
import com.example.ui.components.copyToClipboard
import com.example.ui.components.openExternalUrl
import com.example.ui.components.orderStatusColors
import com.example.ui.theme.GgColors
import kotlinx.coroutines.launch

@Composable
fun TrackOrderScreen(
    initialOrderNo: String = "",
    onLookup: suspend (orderNo: String, phone: String) -> Result<OrderWithItems>,
    onOrderFound: (OrderWithItems) -> Unit,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    var orderNo by remember { mutableStateOf(initialOrderNo) }
    var phone by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(GgColors.Paper),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = stringResource(R.string.track_order_title),
                style = MaterialTheme.typography.headlineMedium,
                color = GgColors.Ink
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.track_order_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = GgColors.Muted
            )
        }
        item {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color.White,
                border = BorderStroke(1.dp, GgColors.Line)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (errorMsg.isNotBlank()) AlertBanner(errorMsg, AlertKind.Error)
                    OutlinedTextField(
                        value = orderNo,
                        onValueChange = { orderNo = it.uppercase().take(20) },
                        label = { Text("Order number") },
                        placeholder = { Text("GG-XXXXXX") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                        modifier = Modifier.fillMaxWidth().testTag("track_order_no_input")
                    )
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it.filter { c -> c.isDigit() }.take(14) },
                        label = { Text("Mobile number") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        modifier = Modifier.fillMaxWidth().testTag("track_phone_input")
                    )
                    Button(
                        onClick = {
                            if (loading) return@Button
                            errorMsg = ""
                            loading = true
                            scope.launch {
                                val res = onLookup(orderNo, phone)
                                loading = false
                                res.onSuccess { onOrderFound(it) }
                                    .onFailure { errorMsg = it.message ?: "No order found with these details." }
                            }
                        },
                        enabled = !loading && orderNo.isNotBlank() && phone.isNotBlank(),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = GgColors.Blue),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("track_submit_button")
                    ) {
                        Text(if (loading) "Checking..." else "Track order")
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrderDetailScreen(
    orderWithItems: OrderWithItems?,
    settings: StoreSettings,
    isFresh: Boolean,
    onBack: () -> Unit,
    onSubmitUpiRef: suspend (orderNo: String, phone: String, utr: String) -> Result<OrderWithItems>,
    onOrderUpdated: (OrderWithItems) -> Unit,
    onContinueShopping: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var utr by remember { mutableStateOf("") }
    var utrError by remember { mutableStateOf("") }
    var utrBusy by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = GgColors.Paper,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White),
                title = { Text(if (isFresh) "Order placed" else "Your order") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { pad ->
        if (orderWithItems == null) {
            Box(Modifier.fillMaxSize().padding(pad), contentAlignment = Alignment.Center) {
                Text("Order not found.", color = GgColors.Muted)
            }
            return@Scaffold
        }

        val o = orderWithItems.order
        val steps = listOf("new" to "Placed", "confirmed" to "Confirmed", "shipped" to "Shipped", "delivered" to "Delivered")
        val stepIdx = steps.indexOfFirst { it.first == o.status }
        val isDead = o.status in listOf("cancelled", "rto")
        val (pillBg, pillFg) = orderStatusColors(o.status)

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(pad),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    text = if (isFresh) "Thank you, your order is placed" else "Your order",
                    style = MaterialTheme.typography.headlineMedium,
                    color = GgColors.Ink
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(GgColors.TagYellow)
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = o.orderNo,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = GgColors.Ink
                        )
                    }
                    IconButton(onClick = {
                        copyToClipboard(context, "Order Number", o.orderNo)
                        Toast.makeText(context, "Copied", Toast.LENGTH_SHORT).show()
                    }) {
                        Icon(Icons.Default.ContentCopy, contentDescription = "Copy order number", modifier = Modifier.padding(2.dp))
                    }
                    SmallBadge(StoreFormat.orderStatusLabel(o.status), pillBg, pillFg)
                }
                if (isFresh) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Keep this order number. You need it with your mobile number to track your order.",
                        style = MaterialTheme.typography.bodySmall,
                        color = GgColors.Muted
                    )
                }
            }

            if (!isDead) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        steps.forEachIndexed { idx, (_, label) ->
                            val done = idx <= stepIdx
                            Column(
                                modifier = Modifier.weight(1f),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(5.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(if (done) GgColors.Blue else GgColors.Line)
                                )
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (done) GgColors.Ink else GgColors.Muted,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }

            // Payment card
            item {
                when {
                    o.paymentStatus == "paid" -> AlertBanner("Payment received. Thank you.", AlertKind.Success)
                    o.paymentStatus == "refunded" -> AlertBanner("This order was refunded.", AlertKind.Info)
                    isDead -> Unit
                    o.paymentMethod == "cod" -> AlertBanner(
                        "Pay ${StoreFormat.inr(o.total)} in cash when your order arrives. We may call or message you to confirm the order before it ships.",
                        AlertKind.Info
                    )
                    o.paymentMethod == "upi" && o.paymentStatus == "verifying" -> AlertBanner(
                        "We received your payment reference (${o.paymentRef}). We'll confirm your order once the payment shows in our account.",
                        AlertKind.Info
                    )
                    o.paymentMethod == "upi" -> {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Color.White,
                            border = BorderStroke(1.dp, GgColors.Line)
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    "Pay ${StoreFormat.inr(o.total)} with UPI",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = GgColors.Ink
                                )
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = GgColors.SoftBlueBg,
                                    border = BorderStroke(1.dp, GgColors.SoftBlueBorder)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text("UPI ID", style = MaterialTheme.typography.bodySmall, color = GgColors.Muted)
                                            Text(
                                                settings.upiId.ifBlank { "Not configured" },
                                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                                color = GgColors.Ink
                                            )
                                        }
                                        OutlinedButton(onClick = {
                                            copyToClipboard(context, "UPI ID", settings.upiId)
                                            Toast.makeText(context, "UPI ID copied", Toast.LENGTH_SHORT).show()
                                        }) {
                                            Text("Copy")
                                        }
                                    }
                                }
                                Button(
                                    onClick = {
                                        val link = "upi://pay?pa=${Uri.encode(settings.upiId)}" +
                                            "&pn=${Uri.encode(settings.storeName)}" +
                                            "&am=${"%.2f".format(o.total.toDouble())}&cu=INR" +
                                            "&tn=${Uri.encode(o.orderNo)}"
                                        if (!openExternalUrl(context, link)) {
                                            Toast.makeText(context, "No UPI app found. Copy the UPI ID and pay manually.", Toast.LENGTH_LONG).show()
                                        }
                                    },
                                    enabled = settings.upiId.isNotBlank(),
                                    colors = ButtonDefaults.buttonColors(containerColor = GgColors.Blue),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text("Open UPI app")
                                }
                                if (utrError.isNotBlank()) AlertBanner(utrError, AlertKind.Error)
                                OutlinedTextField(
                                    value = utr,
                                    onValueChange = { utr = it.uppercase().take(22) },
                                    label = { Text("After paying, enter the UTR or transaction ID") },
                                    placeholder = { Text("12-digit UTR from your UPI app") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth().testTag("upi_utr_input")
                                )
                                Button(
                                    onClick = {
                                        if (utrBusy) return@Button
                                        utrError = ""
                                        utrBusy = true
                                        scope.launch {
                                            val res = onSubmitUpiRef(o.orderNo, o.phone, utr)
                                            utrBusy = false
                                            res.onSuccess {
                                                onOrderUpdated(it)
                                                Toast.makeText(context, "Payment reference received.", Toast.LENGTH_SHORT).show()
                                            }.onFailure {
                                                utrError = it.message ?: "Invalid UTR."
                                            }
                                        }
                                    },
                                    enabled = !utrBusy && utr.isNotBlank(),
                                    colors = ButtonDefaults.buttonColors(containerColor = GgColors.Ink),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.testTag("submit_utr_button")
                                ) {
                                    Text("Submit payment reference")
                                }
                            }
                        }
                    }
                }
            }

            if (o.trackingNo.isNotBlank()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color.White,
                        border = BorderStroke(1.dp, GgColors.Line)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text("Shipment", style = MaterialTheme.typography.titleLarge, color = GgColors.Ink)
                            Text("Courier: ${o.courier.ifBlank { "Courier partner" }}", style = MaterialTheme.typography.bodyMedium)
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text("Tracking: ${o.trackingNo}", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold))
                                IconButton(onClick = {
                                    copyToClipboard(context, "Tracking Number", o.trackingNo)
                                    Toast.makeText(context, "Copied", Toast.LENGTH_SHORT).show()
                                }) {
                                    Icon(Icons.Default.ContentCopy, contentDescription = "Copy tracking number")
                                }
                            }
                        }
                    }
                }
            }

            // Items & totals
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
                        Text("Items", style = MaterialTheme.typography.titleLarge, color = GgColors.Ink)
                        orderWithItems.items.forEach { item ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    "${item.icon} ${item.name} × ${item.qty}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.weight(1f).padding(end = 8.dp)
                                )
                                Text(
                                    StoreFormat.inr(item.price * item.qty),
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
                                )
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                        SummaryBreakdown(
                            CheckoutTotals(o.subtotal, o.shipping, o.codFee, o.discount, o.total)
                        )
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
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text("Delivering to", style = MaterialTheme.typography.titleLarge, color = GgColors.Ink)
                        Text("${o.name}, ${o.city}, ${o.state} - ${o.pincode}", style = MaterialTheme.typography.bodyMedium)
                        Text(
                            "Expected delivery: ${settings.deliveryEstimate} after your order is confirmed.",
                            style = MaterialTheme.typography.bodySmall,
                            color = GgColors.Muted
                        )
                    }
                }
            }

            if (settings.whatsapp.isNotBlank()) {
                item {
                    OutlinedButton(
                        onClick = {
                            val msg = Uri.encode("Hi, I need help with order ${o.orderNo}")
                            openExternalUrl(context, "https://wa.me/${settings.whatsapp}?text=$msg")
                        },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Ask about this order on WhatsApp", color = GgColors.WhatsAppGreen)
                    }
                }
            }

            item {
                Button(
                    onClick = onContinueShopping,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = GgColors.Blue),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text(stringResource(R.string.continue_shopping))
                }
            }
        }
    }
}
