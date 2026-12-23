package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.CategoryEntity
import com.example.data.ProductEntity
import com.example.data.StoreFormat
import com.example.data.StoreSettings
import com.example.data.firstImage
import com.example.ui.components.AlertBanner
import com.example.ui.components.AlertKind
import com.example.ui.components.ProductThumb
import com.example.ui.components.SmallBadge
import com.example.ui.theme.GgColors
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun AdminProductsTab(
    products: List<ProductEntity>,
    categories: List<CategoryEntity>,
    onSaveProduct: suspend (ProductEntity) -> Result<Unit>,
    onDeleteProduct: (Int) -> Unit,
    onAddCategory: suspend (name: String, icon: String) -> Result<Unit>,
    onDeleteCategory: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val categoryMap = remember(categories) { categories.associate { it.id to it.name } }
    var editingProduct by remember { mutableStateOf<ProductEntity?>(null) }
    var newCatName by remember { mutableStateOf("") }
    var newCatIcon by remember { mutableStateOf("") }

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
                Text("Products (${products.size})", style = MaterialTheme.typography.headlineMedium, color = GgColors.Ink)
                Button(
                    onClick = {
                        editingProduct = ProductEntity(id = 0, name = "", slug = "", price = 0, active = true)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = GgColors.Blue),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.padding(end = 4.dp))
                    Text("Add")
                }
            }
        }

        items(products, key = { it.id }) { p ->
            val margin = p.cost?.let { p.price - it }
            val marginPct = if (margin != null && p.price > 0) ((margin.toFloat() / p.price) * 100f).roundToInt() else null
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color.White,
                border = BorderStroke(1.dp, GgColors.Line),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { editingProduct = p }
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ProductThumb(
                        imageUrl = p.firstImage(),
                        icon = p.icon,
                        categoryId = p.categoryId,
                        emojiSize = 22.sp,
                        modifier = Modifier.size(48.dp).clip(RoundedCornerShape(8.dp))
                    )
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            p.name,
                            style = MaterialTheme.typography.titleSmall,
                            color = GgColors.Ink,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            "${categoryMap[p.categoryId] ?: "No category"}${if (p.featured) " · featured" else ""}",
                            style = MaterialTheme.typography.bodySmall,
                            color = GgColors.Muted
                        )
                        Text(
                            "Price ${StoreFormat.inr(p.price)}" +
                                (if (margin != null && marginPct != null) " · Margin ${StoreFormat.inr(margin)} ($marginPct%)" else "") +
                                (if (p.stock != null) " · Stock ${p.stock}" else ""),
                            style = MaterialTheme.typography.labelSmall,
                            color = GgColors.Ink
                        )
                    }
                    SmallBadge(
                        text = if (p.active) "Live" else "Hidden",
                        bg = if (p.active) GgColors.GreenBg else Color(0xFFE7EAF6),
                        fg = if (p.active) GgColors.GreenText else GgColors.Ink
                    )
                }
            }
        }

        // Categories Manager
        item {
            Spacer(Modifier.height(8.dp))
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color.White,
                border = BorderStroke(1.dp, GgColors.Line)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Categories (${categories.size})", style = MaterialTheme.typography.titleLarge, color = GgColors.Ink)
                    categories.forEachIndexed { idx, c ->
                        if (idx > 0) HorizontalDivider(color = GgColors.Line)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("${c.icon} ${c.name}", style = MaterialTheme.typography.bodyMedium)
                            IconButton(onClick = { onDeleteCategory(c.id) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete category", tint = GgColors.Red)
                            }
                        }
                    }
                    HorizontalDivider(color = GgColors.Line)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = newCatName,
                            onValueChange = { newCatName = it },
                            label = { Text("New category") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = newCatIcon,
                            onValueChange = { newCatIcon = it.take(4) },
                            label = { Text("Icon") },
                            placeholder = { Text("📦") },
                            singleLine = true,
                            modifier = Modifier.weight(0.45f)
                        )
                    }
                    Button(
                        onClick = {
                            scope.launch {
                                onAddCategory(newCatName, newCatIcon)
                                    .onSuccess {
                                        newCatName = ""
                                        newCatIcon = ""
                                        Toast.makeText(context, "Category added", Toast.LENGTH_SHORT).show()
                                    }
                                    .onFailure {
                                        Toast.makeText(context, it.message ?: "Error", Toast.LENGTH_SHORT).show()
                                    }
                            }
                        },
                        enabled = newCatName.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(containerColor = GgColors.Blue)
                    ) {
                        Text("Add category")
                    }
                }
            }
        }
        item { Spacer(Modifier.height(16.dp)) }
    }

    editingProduct?.let { target ->
        ProductEditorDialog(
            initial = target,
            categories = categories,
            onDismiss = { editingProduct = null },
            onSave = { updated ->
                scope.launch {
                    onSaveProduct(updated)
                        .onSuccess {
                            editingProduct = null
                            Toast.makeText(context, "Product saved", Toast.LENGTH_SHORT).show()
                        }
                        .onFailure {
                            Toast.makeText(context, it.message ?: "Invalid product", Toast.LENGTH_LONG).show()
                        }
                }
            },
            onDelete = if (target.id != 0) {
                {
                    onDeleteProduct(target.id)
                    editingProduct = null
                    Toast.makeText(context, "Product deleted", Toast.LENGTH_SHORT).show()
                }
            } else null
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProductEditorDialog(
    initial: ProductEntity,
    categories: List<CategoryEntity>,
    onDismiss: () -> Unit,
    onSave: (ProductEntity) -> Unit,
    onDelete: (() -> Unit)?
) {
    var name by remember { mutableStateOf(initial.name) }
    var categoryId by remember { mutableStateOf(initial.categoryId) }
    var icon by remember { mutableStateOf(initial.icon) }
    var price by remember { mutableStateOf(if (initial.price > 0) initial.price.toString() else "") }
    var mrp by remember { mutableStateOf(initial.mrp?.toString().orEmpty()) }
    var cost by remember { mutableStateOf(initial.cost?.toString().orEmpty()) }
    var stock by remember { mutableStateOf(initial.stock?.toString().orEmpty()) }
    var images by remember { mutableStateOf(initial.images) }
    var highlights by remember { mutableStateOf(initial.highlights) }
    var description by remember { mutableStateOf(initial.description) }
    var supplierName by remember { mutableStateOf(initial.supplierName) }
    var supplierUrl by remember { mutableStateOf(initial.supplierUrl) }
    var featured by remember { mutableStateOf(initial.featured) }
    var active by remember { mutableStateOf(initial.active) }
    var catMenu by remember { mutableStateOf(false) }

    val pNum = price.toIntOrNull()
    val cNum = cost.toIntOrNull()
    val marginHint = if (pNum != null && pNum > 0 && cNum != null) {
        val m = pNum - cNum
        val pct = ((m.toFloat() / pNum) * 100f).roundToInt()
        "Margin per sale: ${StoreFormat.inr(m)} ($pct%)" to (m > 0)
    } else null

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial.id == 0) "Add product" else "Edit product") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Product name") }, modifier = Modifier.fillMaxWidth())
                ExposedDropdownMenuBox(expanded = catMenu, onExpandedChange = { catMenu = it }) {
                    OutlinedTextField(
                        value = categories.find { it.id == categoryId }?.name ?: "No category",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Category") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(catMenu) },
                        modifier = Modifier.fillMaxWidth().menuAnchor(MenuAnchorType.PrimaryNotEditable)
                    )
                    ExposedDropdownMenu(expanded = catMenu, onDismissRequest = { catMenu = false }) {
                        DropdownMenuItem(text = { Text("No category") }, onClick = { categoryId = null; catMenu = false })
                        categories.forEach { c ->
                            DropdownMenuItem(text = { Text(c.name) }, onClick = { categoryId = c.id; catMenu = false })
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = price,
                        onValueChange = { price = it.filter(Char::isDigit) },
                        label = { Text("Price (₹)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = mrp,
                        onValueChange = { mrp = it.filter(Char::isDigit) },
                        label = { Text("MRP (₹)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = cost,
                        onValueChange = { cost = it.filter(Char::isDigit) },
                        label = { Text("Cost (₹)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = stock,
                        onValueChange = { stock = it.filter(Char::isDigit) },
                        label = { Text("Stock") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                }
                marginHint?.let { (txt, positive) ->
                    Text(
                        txt,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (positive) GgColors.Green else GgColors.Red
                    )
                }
                OutlinedTextField(value = icon, onValueChange = { icon = it.take(4) }, label = { Text("Fallback icon (emoji)") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = images, onValueChange = { images = it }, label = { Text("Image links (one per line)") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = highlights, onValueChange = { highlights = it }, label = { Text("Highlights (one per line)") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Description") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = supplierName, onValueChange = { supplierName = it }, label = { Text("Supplier name (private)") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = supplierUrl, onValueChange = { supplierUrl = it }, label = { Text("Supplier link (private)") }, modifier = Modifier.fillMaxWidth())
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = featured, onCheckedChange = { featured = it })
                    Text("Featured on home page")
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = active, onCheckedChange = { active = it })
                    Text("Live on store")
                }
                if (onDelete != null) {
                    TextButton(onClick = onDelete) {
                        Text("Delete product", color = GgColors.Red)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        initial.copy(
                            name = name,
                            categoryId = categoryId,
                            icon = icon,
                            price = price.toIntOrNull() ?: 0,
                            mrp = mrp.toIntOrNull(),
                            cost = cost.toIntOrNull(),
                            stock = stock.toIntOrNull(),
                            images = images,
                            highlights = highlights,
                            description = description,
                            supplierName = supplierName,
                            supplierUrl = supplierUrl,
                            featured = featured,
                            active = active
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = GgColors.Blue)
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun AdminSettingsTab(
    settings: StoreSettings,
    onSaveSettings: suspend (StoreSettings) -> Result<Unit>,
    onChangePassword: suspend (current: String, next: String) -> Result<Unit>,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var storeName by remember(settings) { mutableStateOf(settings.storeName) }
    var tagline by remember(settings) { mutableStateOf(settings.tagline) }
    var announcement by remember(settings) { mutableStateOf(settings.announcement) }
    var supportEmail by remember(settings) { mutableStateOf(settings.supportEmail) }
    var supportPhone by remember(settings) { mutableStateOf(settings.supportPhone) }
    var whatsapp by remember(settings) { mutableStateOf(settings.whatsapp) }
    var businessAddress by remember(settings) { mutableStateOf(settings.businessAddress) }
    var deliveryEstimate by remember(settings) { mutableStateOf(settings.deliveryEstimate) }
    var shippingFee by remember(settings) { mutableStateOf(settings.shippingFee.toString()) }
    var freeShippingAbove by remember(settings) { mutableStateOf(settings.freeShippingAbove.toString()) }
    var returnWindowDays by remember(settings) { mutableStateOf(settings.returnWindowDays.toString()) }
    var codEnabled by remember(settings) { mutableStateOf(settings.codEnabled) }
    var codFee by remember(settings) { mutableStateOf(settings.codFee.toString()) }
    var prepaidDiscount by remember(settings) { mutableStateOf(settings.prepaidDiscountPct.toString()) }
    var upiId by remember(settings) { mutableStateOf(settings.upiId) }

    var curPw by remember { mutableStateOf("") }
    var nextPw by remember { mutableStateOf("") }
    var pwErr by remember { mutableStateOf("") }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Settings", style = MaterialTheme.typography.headlineMedium, color = GgColors.Ink)
        }
        item {
            SettingsCard("Store") {
                OutlinedTextField(value = storeName, onValueChange = { storeName = it }, label = { Text("Store name") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = tagline, onValueChange = { tagline = it }, label = { Text("Tagline") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = announcement, onValueChange = { announcement = it }, label = { Text("Top banner text") }, modifier = Modifier.fillMaxWidth())
            }
        }
        item {
            SettingsCard("Contact") {
                OutlinedTextField(value = supportEmail, onValueChange = { supportEmail = it }, label = { Text("Support email") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = supportPhone, onValueChange = { supportPhone = it }, label = { Text("Support phone") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = whatsapp, onValueChange = { whatsapp = it.filter(Char::isDigit) }, label = { Text("WhatsApp with country code") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = businessAddress, onValueChange = { businessAddress = it }, label = { Text("Business address") }, modifier = Modifier.fillMaxWidth())
            }
        }
        item {
            SettingsCard("Delivery and returns") {
                OutlinedTextField(value = deliveryEstimate, onValueChange = { deliveryEstimate = it }, label = { Text("Delivery time") }, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = shippingFee, onValueChange = { shippingFee = it.filter(Char::isDigit) }, label = { Text("Shipping (₹)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                    OutlinedTextField(value = freeShippingAbove, onValueChange = { freeShippingAbove = it.filter(Char::isDigit) }, label = { Text("Free above") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                }
                OutlinedTextField(value = returnWindowDays, onValueChange = { returnWindowDays = it.filter(Char::isDigit) }, label = { Text("Return window (days)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth())
            }
        }
        item {
            SettingsCard("Payments") {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = codEnabled, onCheckedChange = { codEnabled = it })
                    Text("Accept Cash on Delivery")
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = codFee, onValueChange = { codFee = it.filter(Char::isDigit) }, label = { Text("COD fee (₹)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                    OutlinedTextField(value = prepaidDiscount, onValueChange = { prepaidDiscount = it.filter(Char::isDigit) }, label = { Text("Prepaid % off") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                }
                OutlinedTextField(value = upiId, onValueChange = { upiId = it }, label = { Text("Your UPI ID") }, placeholder = { Text("name@okbank") }, modifier = Modifier.fillMaxWidth())
                AlertBanner(stringResource(R.string.razorpay_todo_notice), AlertKind.Info)
            }
        }
        item {
            Button(
                onClick = {
                    scope.launch {
                        val updated = StoreSettings(
                            storeName = storeName,
                            tagline = tagline,
                            announcement = announcement,
                            supportEmail = supportEmail,
                            supportPhone = supportPhone,
                            whatsapp = whatsapp,
                            businessAddress = businessAddress,
                            deliveryEstimate = deliveryEstimate,
                            shippingFee = shippingFee.toIntOrNull() ?: 60,
                            freeShippingAbove = freeShippingAbove.toIntOrNull() ?: 999,
                            returnWindowDays = returnWindowDays.toIntOrNull() ?: 7,
                            codEnabled = codEnabled,
                            codFee = codFee.toIntOrNull() ?: 40,
                            prepaidDiscountPct = prepaidDiscount.toIntOrNull() ?: 0,
                            upiId = upiId
                        )
                        onSaveSettings(updated)
                            .onSuccess { Toast.makeText(context, "Settings saved", Toast.LENGTH_SHORT).show() }
                            .onFailure { Toast.makeText(context, it.message ?: "Error", Toast.LENGTH_LONG).show() }
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = GgColors.Blue),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Text("Save settings")
            }
        }
        item {
            SettingsCard("Change admin password") {
                if (pwErr.isNotBlank()) AlertBanner(pwErr, AlertKind.Error)
                OutlinedTextField(value = curPw, onValueChange = { curPw = it }, label = { Text("Current password") }, visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = nextPw, onValueChange = { nextPw = it }, label = { Text("New password (10+ characters)") }, visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth())
                Button(
                    onClick = {
                        pwErr = ""
                        scope.launch {
                            onChangePassword(curPw, nextPw)
                                .onSuccess {
                                    curPw = ""
                                    nextPw = ""
                                    Toast.makeText(context, "Password changed", Toast.LENGTH_SHORT).show()
                                }
                                .onFailure { pwErr = it.message ?: "Could not change password." }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = GgColors.Ink),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Change password")
                }
            }
        }
        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun SettingsCard(title: String, content: @Composable () -> Unit) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color.White,
        border = BorderStroke(1.dp, GgColors.Line)
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(title, style = MaterialTheme.typography.titleLarge, color = GgColors.Ink)
            content()
        }
    }
}
