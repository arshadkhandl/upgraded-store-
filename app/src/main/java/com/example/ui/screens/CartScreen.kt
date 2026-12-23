package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.CartLine
import com.example.data.ProductEntity
import com.example.data.StoreFormat
import com.example.data.StoreSettings
import com.example.data.firstImage
import com.example.ui.components.AlertBanner
import com.example.ui.components.AlertKind
import com.example.ui.components.ProductThumb
import com.example.ui.components.QtyStepper
import com.example.ui.components.SummaryBreakdown
import com.example.ui.theme.GgColors

@Composable
fun CartScreen(
    cartLines: List<CartLine>,
    settings: StoreSettings,
    onUpdateQty: (productId: Int, qty: Int) -> Unit,
    onOpenProduct: (ProductEntity) -> Unit,
    onStartShopping: () -> Unit,
    onCheckout: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (cartLines.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(GgColors.Paper)
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_empty_cart),
                    contentDescription = "Empty cart illustration",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .size(180.dp)
                        .clip(RoundedCornerShape(20.dp))
                )
                Text(
                    text = stringResource(R.string.empty_cart_title),
                    style = MaterialTheme.typography.headlineSmall,
                    color = GgColors.Ink
                )
                Text(
                    text = stringResource(R.string.empty_cart_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = GgColors.Muted,
                    textAlign = TextAlign.Center
                )
                Button(
                    onClick = onStartShopping,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = GgColors.Blue),
                    modifier = Modifier.testTag("cart_start_shopping_button")
                ) {
                    Text(stringResource(R.string.start_shopping))
                }
            }
        }
        return
    }

    val totals = StoreFormat.calcTotals(cartLines, settings, null)
    val need = settings.freeShippingAbove - totals.subtotal

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(GgColors.Paper),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "Your cart",
                style = MaterialTheme.typography.headlineMedium,
                color = GgColors.Ink
            )
        }

        items(cartLines, key = { it.product.id }) { line ->
            val p = line.product
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color.White,
                border = BorderStroke(1.5.dp, GgColors.Line)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    ProductThumb(
                        imageUrl = p.firstImage(),
                        icon = p.icon,
                        categoryId = p.categoryId,
                        emojiSize = 28.sp,
                        contentDescription = p.name,
                        modifier = Modifier
                            .size(72.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onOpenProduct(p) }
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = p.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = GgColors.Ink,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.clickable { onOpenProduct(p) }
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            QtyStepper(
                                qty = line.qty,
                                onDecrement = { onUpdateQty(p.id, line.qty - 1) },
                                onIncrement = { onUpdateQty(p.id, line.qty + 1) },
                                min = 0
                            )
                            Text(
                                text = StoreFormat.inr(p.price * line.qty),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = GgColors.Ink
                            )
                        }
                        TextButton(
                            onClick = { onUpdateQty(p.id, 0) },
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "Remove",
                                color = GgColors.Blue,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    textDecoration = TextDecoration.Underline
                                )
                            )
                        }
                    }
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
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Order summary",
                        style = MaterialTheme.typography.titleLarge,
                        color = GgColors.Ink
                    )
                    if (need > 0) {
                        AlertBanner(
                            text = "Add ${StoreFormat.inr(need)} more to get free shipping.",
                            kind = AlertKind.Info
                        )
                    } else {
                        AlertBanner(
                            text = "You get free shipping on this order.",
                            kind = AlertKind.Success
                        )
                    }
                    SummaryBreakdown(totals)
                    if (settings.codEnabled && settings.codFee > 0) {
                        Text(
                            text = "Cash on Delivery adds ${StoreFormat.inr(settings.codFee)}. Final total is shown at checkout.",
                            style = MaterialTheme.typography.bodySmall,
                            color = GgColors.Muted
                        )
                    }
                    Button(
                        onClick = onCheckout,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = GgColors.Blue),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("go_to_checkout_button")
                    ) {
                        Text(
                            text = stringResource(R.string.go_to_checkout),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
        item { Spacer(Modifier.height(16.dp)) }
    }
}
