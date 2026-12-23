package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.CheckoutTotals
import com.example.data.ProductEntity
import com.example.data.StoreFormat
import com.example.data.discountPct
import com.example.data.firstImage
import com.example.data.inStock
import com.example.data.lowStockCount
import com.example.ui.theme.GgColors

/** GadgetGully's signature notched price-tag polygon shape. */
fun priceTagShape(notchFraction: Float = 0.16f): GenericShape = GenericShape { size, _ ->
    val notch = (size.height * 0.42f).coerceAtMost(size.width * notchFraction.coerceAtLeast(0.18f))
    moveTo(notch, 0f)
    lineTo(size.width, 0f)
    lineTo(size.width, size.height)
    lineTo(notch, size.height)
    lineTo(0f, size.height / 2f)
    close()
}

@Composable
fun LogoMark(size: Dp = 28.dp, useGradient: Boolean = true) {
    val bgBrush = if (useGradient) {
        Brush.linearGradient(listOf(Color(0xFF2563EB), Color(0xFF7C3AED)))
    } else {
        Brush.linearGradient(listOf(GgColors.TagYellow, GgColors.TagYellow))
    }
    Box(
        modifier = Modifier
            .size(size)
            .clip(priceTagShape(0.32f))
            .background(bgBrush)
    )
}

@Composable
fun PriceTag(
    amount: Int,
    large: Boolean = false,
    holeColor: Color = Color.White,
    modifier: Modifier = Modifier
) {
    val vPad = if (large) 6.dp else 4.dp
    val startPad = if (large) 26.dp else 18.dp
    val endPad = if (large) 14.dp else 9.dp
    val fontSize = if (large) 24.sp else 14.sp
    val holeSize = if (large) 7.dp else 5.dp

    Box(
        modifier = modifier
            .clip(priceTagShape(if (large) 0.16f else 0.2f))
            .background(GgColors.TagYellow)
            .padding(start = startPad, end = endPad, top = vPad, bottom = vPad),
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(start = 0.dp)
                .size(0.dp)
        )
        Text(
            text = StoreFormat.inr(amount),
            color = GgColors.Ink,
            fontWeight = FontWeight.ExtraBold,
            fontSize = fontSize,
            letterSpacing = (-0.3).sp
        )
        Box(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(end = 6.dp)
        )
    }
}

@Composable
fun PriceTagWithHole(
    amount: Int,
    large: Boolean = false,
    holeColor: Color = Color.White,
    modifier: Modifier = Modifier
) {
    val holeOffset = if (large) 12.dp else 8.dp
    val holeSize = if (large) 7.dp else 5.dp
    val startPad = if (large) 26.dp else 19.dp
    val endPad = if (large) 14.dp else 10.dp
    val vPad = if (large) 6.dp else 4.dp
    val fontSize = if (large) 24.sp else 14.sp

    Box(
        modifier = modifier
            .clip(priceTagShape(if (large) 0.14f else 0.22f))
            .background(GgColors.TagYellow),
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            modifier = Modifier
                .padding(start = holeOffset)
                .size(holeSize)
                .clip(CircleShape)
                .background(holeColor)
        )
        Text(
            text = StoreFormat.inr(amount),
            color = GgColors.Ink,
            fontWeight = FontWeight.ExtraBold,
            fontSize = fontSize,
            letterSpacing = (-0.3).sp,
            modifier = Modifier.padding(start = startPad, end = endPad, top = vPad, bottom = vPad)
        )
    }
}

@Composable
fun ProductThumb(
    imageUrl: String,
    icon: String,
    categoryId: Int?,
    modifier: Modifier = Modifier,
    emojiSize: TextUnit = 42.sp,
    contentDescription: String? = null
) {
    var failed by remember(imageUrl) { mutableStateOf(false) }
    val showImage = imageUrl.isNotBlank() && !failed
    Box(
        modifier = modifier.background(if (showImage) Color.White else GgColors.tileColor(categoryId)),
        contentAlignment = Alignment.Center
    ) {
        if (showImage) {
            AsyncImage(
                model = imageUrl,
                contentDescription = contentDescription,
                contentScale = ContentScale.Fit,
                onError = { failed = true },
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.White)
            )
        } else {
            Text(
                text = icon.ifBlank { "📦" },
                fontSize = emojiSize,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun ProductCard(
    product: ProductEntity,
    categoryName: String,
    onClick: () -> Unit,
    onAddToCart: () -> Unit,
    modifier: Modifier = Modifier
) {
    val off = product.discountPct()
    val low = product.lowStockCount()
    val inStock = product.inStock()

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("product_card_${product.id}")
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = GgColors.Card,
        border = BorderStroke(1.dp, GgColors.Line),
        shadowElevation = 2.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            ProductThumb(
                imageUrl = product.firstImage(),
                icon = product.icon,
                categoryId = product.categoryId,
                contentDescription = product.name,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
            )

            if (off > 0 || product.featured) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 10.dp, end = 10.dp, top = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    if (off > 0) {
                        SmallBadge(
                            text = "-$off% OFF",
                            bg = GgColors.SaleBadgeBg,
                            fg = GgColors.SaleBadgeText
                        )
                    }
                    if (product.featured) {
                        SmallBadge(
                            text = "Featured",
                            bg = GgColors.FeaturedBadgeBg,
                            fg = GgColors.FeaturedBadgeText
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp)
            ) {
                if (categoryName.isNotBlank()) {
                    Text(
                        text = categoryName,
                        style = MaterialTheme.typography.bodySmall,
                        color = GgColors.Muted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(2.dp))
                }
                Text(
                    text = product.name,
                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 14.sp),
                    color = GgColors.Ink,
                    maxLines = 2,
                    minLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    PriceTagWithHole(amount = product.price)
                    val mrp = product.mrp
                    if (mrp != null && mrp > product.price) {
                        Text(
                            text = StoreFormat.inr(mrp),
                            style = MaterialTheme.typography.bodySmall.copy(
                                textDecoration = TextDecoration.LineThrough
                            ),
                            color = GgColors.Muted,
                            maxLines = 1
                        )
                    }
                }
                if (off > 0 && product.mrp != null) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Save ${StoreFormat.inr(product.mrp - product.price)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = GgColors.Green
                    )
                }
                if (inStock && low != null) {
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "Only $low left",
                        style = MaterialTheme.typography.labelSmall,
                        color = GgColors.LowStockText
                    )
                }
            }

            Box(modifier = Modifier.padding(start = 10.dp, end = 10.dp, bottom = 10.dp)) {
                if (inStock) {
                    Button(
                        onClick = onAddToCart,
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(vertical = 10.dp, horizontal = 8.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = GgColors.Blue,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("add_to_cart_${product.id}")
                    ) {
                        Text(
                            text = "Add to cart",
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1
                        )
                    }
                } else {
                    Text(
                        text = "Out of stock",
                        style = MaterialTheme.typography.labelMedium,
                        color = GgColors.Red,
                        modifier = Modifier.padding(vertical = 10.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun SmallBadge(text: String, bg: Color, fg: Color, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(bg)
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Text(
            text = text,
            color = fg,
            style = MaterialTheme.typography.labelSmall,
            maxLines = 1
        )
    }
}

@Composable
fun AnnouncementBar(text: String) {
    if (text.isBlank()) return
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(GgColors.Ink)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = Color.White,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
            textAlign = TextAlign.Center,
            maxLines = 2
        )
    }
}

@Composable
fun QtyStepper(
    qty: Int,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    modifier: Modifier = Modifier,
    min: Int = 1,
    max: Int = 10
) {
    Row(
        modifier = modifier
            .border(1.5.dp, GgColors.InputBorder, RoundedCornerShape(10.dp))
            .clip(RoundedCornerShape(10.dp))
            .background(Color.White),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = onDecrement,
            enabled = qty > min,
            modifier = Modifier.minimumInteractiveComponentSize()
        ) {
            Icon(
                imageVector = Icons.Default.Remove,
                contentDescription = "Decrease quantity",
                modifier = Modifier.size(18.dp),
                tint = if (qty > min) GgColors.Ink else GgColors.Muted.copy(alpha = 0.4f)
            )
        }
        Text(
            text = qty.toString(),
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = GgColors.Ink,
            modifier = Modifier.width(28.dp),
            textAlign = TextAlign.Center
        )
        IconButton(
            onClick = onIncrement,
            enabled = qty < max,
            modifier = Modifier.minimumInteractiveComponentSize()
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "Increase quantity",
                modifier = Modifier.size(18.dp),
                tint = if (qty < max) GgColors.Ink else GgColors.Muted.copy(alpha = 0.4f)
            )
        }
    }
}

@Composable
fun AlertBanner(
    text: String,
    kind: AlertKind = AlertKind.Info,
    modifier: Modifier = Modifier
) {
    if (text.isBlank()) return
    val (bg, fg) = when (kind) {
        AlertKind.Error -> GgColors.RedBg to GgColors.RedText
        AlertKind.Success -> GgColors.GreenBg to GgColors.GreenText
        AlertKind.Info -> GgColors.AmberBg to GgColors.AmberText
    }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(bg)
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Text(
            text = text,
            color = fg,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
        )
    }
}

enum class AlertKind { Error, Success, Info }

@Composable
fun SummaryBreakdown(totals: CheckoutTotals) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        SummaryRow("Items", StoreFormat.inr(totals.subtotal))
        SummaryRow("Shipping", if (totals.shipping > 0) StoreFormat.inr(totals.shipping) else "Free")
        if (totals.codFee > 0) {
            SummaryRow("Cash on Delivery fee", StoreFormat.inr(totals.codFee))
        }
        if (totals.discount > 0) {
            SummaryRow("Online payment discount", "- ${StoreFormat.inr(totals.discount)}", GgColors.Green)
        }
        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp), color = GgColors.InputBorder)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Total",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                color = GgColors.Ink
            )
            Text(
                text = StoreFormat.inr(totals.total),
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                color = GgColors.Ink
            )
        }
    }
}

@Composable
private fun SummaryRow(label: String, value: String, valueColor: Color = GgColors.Ink) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = GgColors.Muted)
        Text(
            value,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
            color = valueColor
        )
    }
}

@Composable
fun orderStatusColors(status: String): Pair<Color, Color> = when (status) {
    "delivered" -> GgColors.GreenBg to GgColors.GreenText
    "cancelled", "rto" -> GgColors.RedBg to GgColors.RedText
    "new" -> GgColors.AmberBg to GgColors.AmberText
    else -> Color(0xFFE7EAF6) to GgColors.Ink
}

@Composable
fun payStatusColors(status: String): Pair<Color, Color> = when (status) {
    "paid" -> GgColors.GreenBg to GgColors.GreenText
    "verifying" -> GgColors.Ink to Color.White
    "failed", "refunded" -> GgColors.RedBg to GgColors.RedText
    else -> GgColors.AmberBg to GgColors.AmberText
}

fun copyToClipboard(context: Context, label: String, text: String) {
    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    cm.setPrimaryClip(ClipData.newPlainText(label, text))
}

fun openExternalUrl(context: Context, url: String): Boolean = try {
    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    true
} catch (_: Throwable) {
    false
}

fun shareText(context: Context, title: String, text: String, mimeType: String = "text/plain") {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = mimeType
        putExtra(Intent.EXTRA_SUBJECT, title)
        putExtra(Intent.EXTRA_TEXT, text)
    }
    context.startActivity(Intent.createChooser(intent, title))
}
