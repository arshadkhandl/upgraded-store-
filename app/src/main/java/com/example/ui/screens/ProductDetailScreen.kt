package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CategoryEntity
import com.example.data.ProductEntity
import com.example.data.StoreFormat
import com.example.data.StoreSettings
import com.example.data.discountPct
import com.example.data.highlightList
import com.example.data.imageList
import com.example.data.inStock
import com.example.data.lowStockCount
import com.example.ui.components.PriceTagWithHole
import com.example.ui.components.ProductThumb
import com.example.ui.components.QtyStepper
import com.example.ui.theme.GgColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductDetailScreen(
    product: ProductEntity?,
    categories: List<CategoryEntity>,
    relatedProducts: List<ProductEntity>,
    settings: StoreSettings,
    onBack: () -> Unit,
    onAddToCart: (ProductEntity, Int) -> Unit,
    onBuyNow: (ProductEntity, Int) -> Unit,
    onOpenProduct: (ProductEntity) -> Unit,
    onOpenReturnsPolicy: () -> Unit
) {
    if (product == null) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Product") },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    }
                )
            }
        ) { pad ->
            Box(Modifier.fillMaxSize().padding(pad), contentAlignment = Alignment.Center) {
                Text("Product not found.", color = GgColors.Muted)
            }
        }
        return
    }

    val categoryMap = remember(categories) { categories.associate { it.id to it.name } }
    val categoryName = categoryMap[product.categoryId].orEmpty()
    val images = remember(product) { product.imageList() }
    val highlights = remember(product) { product.highlightList() }
    var selectedImageIdx by remember(product.id) { mutableIntStateOf(0) }
    var qty by remember(product.id) { mutableIntStateOf(1) }
    val inStock = product.inStock()
    val off = product.discountPct()
    val low = product.lowStockCount()

    Scaffold(
        containerColor = GgColors.Paper,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White),
                title = {
                    Text(
                        text = categoryName.ifBlank { "Product" },
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("pdp_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        bottomBar = {
            if (inStock) {
                Surface(color = Color.White, shadowElevation = 8.dp) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        PriceTagWithHole(amount = product.price)
                        Button(
                            onClick = { onAddToCart(product, qty) },
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = GgColors.Blue),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("pdp_sticky_add_button")
                        ) {
                            Text("Add to cart")
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ProductThumb(
                        imageUrl = images.getOrNull(selectedImageIdx).orEmpty(),
                        icon = product.icon,
                        categoryId = product.categoryId,
                        emojiSize = 86.sp,
                        contentDescription = product.name,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(18.dp))
                            .border(1.5.dp, GgColors.Line, RoundedCornerShape(18.dp))
                    )

                    if (images.size > 1) {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            itemsIndexed(images) { idx, url ->
                                ProductThumb(
                                    imageUrl = url,
                                    icon = product.icon,
                                    categoryId = product.categoryId,
                                    emojiSize = 24.sp,
                                    contentDescription = "Image ${idx + 1}",
                                    modifier = Modifier
                                        .size(64.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .border(
                                            width = if (idx == selectedImageIdx) 2.dp else 1.dp,
                                            color = if (idx == selectedImageIdx) GgColors.Ink else GgColors.Line,
                                            shape = RoundedCornerShape(10.dp)
                                        )
                                        .clickable { selectedImageIdx = idx }
                                )
                            }
                        }
                    }

                    Text(
                        text = product.name,
                        style = MaterialTheme.typography.headlineMedium,
                        color = GgColors.Ink
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        PriceTagWithHole(amount = product.price, large = true, holeColor = GgColors.Paper)
                        val mrp = product.mrp
                        if (mrp != null && mrp > product.price) {
                            Text(
                                text = StoreFormat.inr(mrp),
                                style = MaterialTheme.typography.titleMedium.copy(
                                    textDecoration = TextDecoration.LineThrough
                                ),
                                color = GgColors.Muted
                            )
                            Text(
                                text = "$off% off",
                                style = MaterialTheme.typography.titleSmall,
                                color = GgColors.Green
                            )
                        }
                    }

                    if (inStock && low != null) {
                        Text(
                            text = "Only $low left in stock",
                            style = MaterialTheme.typography.labelLarge,
                            color = GgColors.LowStockText
                        )
                    }

                    if (highlights.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            highlights.forEach { item ->
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        tint = GgColors.Green,
                                        modifier = Modifier
                                            .padding(top = 2.dp)
                                            .size(16.dp)
                                    )
                                    Text(
                                        text = item,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = GgColors.Ink
                                    )
                                }
                            }
                        }
                    }

                    if (inStock) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            QtyStepper(
                                qty = qty,
                                onDecrement = { qty = (qty - 1).coerceAtLeast(1) },
                                onIncrement = { qty = (qty + 1).coerceAtMost(product.stock ?: 10) }
                            )
                            OutlinedButton(
                                onClick = { onAddToCart(product, qty) },
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.5.dp, GgColors.Blue),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("pdp_add_button")
                            ) {
                                Text("Add to cart", color = GgColors.Blue, maxLines = 1)
                            }
                            Button(
                                onClick = { onBuyNow(product, qty) },
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = GgColors.Blue),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("pdp_buy_now_button")
                            ) {
                                Text("Buy now", maxLines = 1)
                            }
                        }
                    } else {
                        Text(
                            text = "This product is out of stock right now.",
                            style = MaterialTheme.typography.titleSmall,
                            color = GgColors.Red
                        )
                    }

                    // Assurances box
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color.White,
                        border = BorderStroke(1.dp, GgColors.Line)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            AssureRow(
                                icon = Icons.Default.LocalShipping,
                                text = "Delivery in ${settings.deliveryEstimate}. Shipping " +
                                    (if (settings.shippingFee > 0) StoreFormat.inr(settings.shippingFee) else "free") +
                                    (if (settings.freeShippingAbove > 0) ", free above ${StoreFormat.inr(settings.freeShippingAbove)}." else ".")
                            )
                            if (settings.codEnabled) {
                                AssureRow(
                                    icon = Icons.Default.Payments,
                                    text = "Cash on Delivery available" +
                                        (if (settings.codFee > 0) " (${StoreFormat.inr(settings.codFee)} fee)." else ".")
                                )
                            }
                            if (settings.returnWindowDays > 0) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.Top,
                                    modifier = Modifier.clickable(onClick = onOpenReturnsPolicy)
                                ) {
                                    Icon(
                                        Icons.Default.Replay,
                                        contentDescription = null,
                                        tint = GgColors.Blue,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        text = "${settings.returnWindowDays}-day return for damaged, defective or wrong items. View return policy",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = GgColors.Ink
                                    )
                                }
                            }
                        }
                    }

                    if (product.description.isNotBlank()) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "About this product",
                            style = MaterialTheme.typography.headlineSmall,
                            color = GgColors.Ink
                        )
                        Text(
                            text = product.description,
                            style = MaterialTheme.typography.bodyLarge,
                            color = GgColors.Ink
                        )
                    }
                }
            }

            if (relatedProducts.isNotEmpty()) {
                item {
                    Text(
                        text = "You may also like",
                        style = MaterialTheme.typography.headlineSmall,
                        color = GgColors.Ink,
                        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 6.dp)
                    )
                }
                items(relatedProducts.chunked(2), key = { r -> "rel_${r.joinToString { it.id.toString() }}" }) { pair ->
                    ProductGridRow(
                        products = pair,
                        categoryMap = categoryMap,
                        onOpenProduct = onOpenProduct,
                        onAddToCart = { onAddToCart(it, 1) }
                    )
                }
            }
        }
    }
}

@Composable
private fun AssureRow(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String) {
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.Top) {
        Icon(icon, contentDescription = null, tint = GgColors.Blue, modifier = Modifier.size(20.dp))
        Text(text, style = MaterialTheme.typography.bodyMedium, color = GgColors.Ink)
    }
}
