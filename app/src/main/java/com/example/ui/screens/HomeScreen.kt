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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.CategoryEntity
import com.example.data.ProductEntity
import com.example.data.StoreFormat
import com.example.data.StoreSettings
import com.example.ui.components.AnnouncementBar
import com.example.ui.components.LogoMark
import com.example.ui.components.PriceTagWithHole
import com.example.ui.components.ProductCard
import com.example.ui.theme.GgColors

@Composable
fun HomeScreen(
    settings: StoreSettings,
    categories: List<CategoryEntity>,
    products: List<ProductEntity>,
    onSearch: (String) -> Unit,
    onOpenCategory: (String?) -> Unit,
    onOpenShop: (sort: String) -> Unit,
    onOpenProduct: (ProductEntity) -> Unit,
    onAddToCart: (ProductEntity) -> Unit,
    onOpenTrack: () -> Unit,
    onOpenPolicy: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val categoryMap = remember(categories) { categories.associate { it.id to it.name } }
    val featured = remember(products) { products.filter { it.featured }.take(8) }
    val latest = remember(products) { products.sortedByDescending { it.id }.take(8) }
    var searchText by remember { mutableStateOf("") }

    val payLine = remember(settings) {
        val parts = buildList {
            if (settings.codEnabled) add("cash on delivery")
            if (settings.upiEnabled) add("UPI")
            add("card or net banking")
        }
        if (parts.size == 1) "Pay by ${parts[0]}."
        else "Pay by ${parts.dropLast(1).joinToString(", ")} or ${parts.last()}."
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(GgColors.Paper),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item {
            AnnouncementBar(settings.announcement)
        }

        // Brand Header + Search
        item {
            Surface(
                color = Color.White,
                shadowElevation = 2.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            LogoMark(size = 28.dp)
                            Text(
                                text = settings.storeName,
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = (-0.6).sp
                                ),
                                color = GgColors.Ink
                            )
                        }
                        TextButton(
                            onClick = onOpenTrack,
                            modifier = Modifier.testTag("home_track_button")
                        ) {
                            Text(
                                text = "Track order",
                                color = GgColors.Blue,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = searchText,
                            onValueChange = { searchText = it },
                            placeholder = {
                                Text(
                                    text = stringResource(R.string.search_placeholder),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            leadingIcon = {
                                Icon(
                                    Icons.Default.Search,
                                    contentDescription = null,
                                    tint = GgColors.Muted
                                )
                            },
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(onSearch = { onSearch(searchText.trim()) }),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = Color(0xFFF8FAFC),
                                unfocusedContainerColor = Color(0xFFF8FAFC),
                                focusedBorderColor = GgColors.Blue,
                                unfocusedBorderColor = GgColors.Line
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("home_search_input")
                        )
                        Button(
                            onClick = { onSearch(searchText.trim()) },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = GgColors.Blue),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                            modifier = Modifier.testTag("home_search_button")
                        ) {
                            Text("Search", maxLines = 1)
                        }
                    }
                }
            }
        }

        // Hero Section
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = stringResource(R.string.hero_headline),
                    style = MaterialTheme.typography.displaySmall,
                    color = GgColors.Ink
                )
                Text(
                    text = "Earbuds, smartwatches, chargers and smart-home basics, shipped across India. $payLine",
                    style = MaterialTheme.typography.bodyLarge,
                    color = GgColors.Muted
                )
                if (featured.isNotEmpty()) {
                    Spacer(Modifier.height(4.dp))
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(vertical = 4.dp)
                    ) {
                        items(featured.take(3), key = { "hero_${it.id}" }) { p ->
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = Color.White,
                                border = BorderStroke(1.5.dp, GgColors.Ink),
                                modifier = Modifier
                                    .width(235.dp)
                                    .clickable { onOpenProduct(p) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(50.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(GgColors.tileColor(p.categoryId)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(p.icon, fontSize = 26.sp)
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = p.name,
                                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                                            color = GgColors.Ink,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Spacer(Modifier.height(4.dp))
                                        PriceTagWithHole(amount = p.price)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Dark Promo Banner (GadgetGully Picks)
        item {
            Box(
                modifier = Modifier
                    .padding(horizontal = 16.dp, vertical = 4.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(Brush.linearGradient(listOf(GgColors.PromoStart, GgColors.PromoEnd)))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1.25f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.promo_label),
                            color = Color.White.copy(alpha = 0.72f),
                            style = MaterialTheme.typography.labelSmall.copy(
                                letterSpacing = 1.6.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        )
                        Text(
                            text = stringResource(R.string.promo_title),
                            color = Color.White,
                            style = MaterialTheme.typography.headlineMedium
                        )
                        Text(
                            text = stringResource(R.string.promo_subtitle),
                            color = Color.White.copy(alpha = 0.78f),
                            style = MaterialTheme.typography.bodySmall
                        )
                        Spacer(Modifier.height(4.dp))
                        Button(
                            onClick = { onOpenShop("featured") },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.White,
                                contentColor = GgColors.PromoStart
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.testTag("promo_explore_button")
                        ) {
                            Text(
                                text = stringResource(R.string.promo_cta),
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    Image(
                        painter = painterResource(id = R.drawable.img_promo_headphones),
                        contentDescription = "Wireless headphones showcase",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(120.dp)
                            .clip(RoundedCornerShape(18.dp))
                    )
                }
            }
        }

        // Categories Shelf
        if (categories.isNotEmpty()) {
            item {
                SectionHeader(
                    title = stringResource(R.string.section_categories),
                    actionLabel = stringResource(R.string.section_see_all),
                    onAction = { onOpenCategory(null) }
                )
            }
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(categories, key = { it.id }) { cat ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = Color.White,
                            border = BorderStroke(1.dp, GgColors.Line),
                            modifier = Modifier
                                .width(106.dp)
                                .testTag("cat_tile_${cat.slug}")
                                .clickable { onOpenCategory(cat.slug) }
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 14.dp, horizontal = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(50.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(GgColors.tileColor(cat.id)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(cat.icon, fontSize = 24.sp)
                                }
                                Text(
                                    text = cat.name,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = GgColors.Ink,
                                    textAlign = TextAlign.Center,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        // Popular right now
        if (featured.isNotEmpty()) {
            item {
                SectionHeader(
                    title = stringResource(R.string.section_popular),
                    actionLabel = stringResource(R.string.section_see_all),
                    onAction = { onOpenShop("featured") }
                )
            }
            items(featured.chunked(2), key = { row -> "feat_${row.joinToString { it.id.toString() }}" }) { pair ->
                ProductGridRow(
                    products = pair,
                    categoryMap = categoryMap,
                    onOpenProduct = onOpenProduct,
                    onAddToCart = onAddToCart
                )
            }
        }

        // New in the store
        if (latest.isNotEmpty()) {
            item {
                SectionHeader(
                    title = stringResource(R.string.section_new),
                    actionLabel = stringResource(R.string.section_browse_all),
                    onAction = { onOpenShop("new") }
                )
            }
            items(latest.chunked(2), key = { row -> "new_${row.joinToString { it.id.toString() }}" }) { pair ->
                ProductGridRow(
                    products = pair,
                    categoryMap = categoryMap,
                    onOpenProduct = onOpenProduct,
                    onAddToCart = onAddToCart
                )
            }
        }

        // Trust Strip
        item {
            Spacer(Modifier.height(14.dp))
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (settings.codEnabled) {
                        TrustCard(
                            title = "Pay on delivery",
                            subtitle = if (settings.codFee > 0) "COD for ${StoreFormat.inr(settings.codFee)} extra." else "No extra fee.",
                            modifier = Modifier.weight(1f)
                        )
                    }
                    TrustCard(
                        title = "Delivery in ${settings.deliveryEstimate}",
                        subtitle = "Tracking appears on your order page.",
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (settings.returnWindowDays > 0) {
                        TrustCard(
                            title = "${settings.returnWindowDays}-day returns",
                            subtitle = "For damaged or wrong items.",
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (settings.whatsapp.isNotBlank() || settings.supportEmail.isNotBlank()) {
                        TrustCard(
                            title = "Help when you need it",
                            subtitle = if (settings.whatsapp.isNotBlank()) "Message us on WhatsApp." else "Email our support team.",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Footer
        item {
            Spacer(Modifier.height(20.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(GgColors.Ink)
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = settings.storeName,
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White
                )
                Text(
                    text = settings.tagline,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFFDFE3FF)
                )
                if (settings.businessAddress.isNotBlank()) {
                    Text(
                        text = settings.businessAddress,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFDFE3FF)
                    )
                }
                HorizontalDivider(color = Color.White.copy(alpha = 0.15f))
                Text(
                    text = "Help & Policies",
                    style = MaterialTheme.typography.titleSmall,
                    color = Color.White
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    FooterLink("Shipping") { onOpenPolicy("shipping") }
                    FooterLink("Returns") { onOpenPolicy("returns") }
                    FooterLink("Privacy") { onOpenPolicy("privacy") }
                    FooterLink("Terms") { onOpenPolicy("terms") }
                    FooterLink("Contact") { onOpenPolicy("contact") }
                }
                Text(
                    text = "© ${java.util.Calendar.getInstance().get(java.util.Calendar.YEAR)} ${settings.storeName}. All prices in INR.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFDFE3FF).copy(alpha = 0.75f)
                )
            }
        }
    }
}

@Composable
private fun SectionHeader(title: String, actionLabel: String, onAction: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 8.dp, top = 20.dp, bottom = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            color = GgColors.Ink
        )
        TextButton(onClick = onAction) {
            Text(
                text = actionLabel,
                style = MaterialTheme.typography.labelLarge,
                color = GgColors.Blue
            )
        }
    }
}

@Composable
fun ProductGridRow(
    products: List<ProductEntity>,
    categoryMap: Map<Int, String>,
    onOpenProduct: (ProductEntity) -> Unit,
    onAddToCart: (ProductEntity) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 5.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        products.forEach { p ->
            ProductCard(
                product = p,
                categoryName = categoryMap[p.categoryId].orEmpty(),
                onClick = { onOpenProduct(p) },
                onAddToCart = { onAddToCart(p) },
                modifier = Modifier.weight(1f)
            )
        }
        if (products.size == 1) {
            Spacer(modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun TrustCard(title: String, subtitle: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = Color.White,
        border = BorderStroke(1.dp, GgColors.Line)
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = GgColors.Ink)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = GgColors.Muted)
        }
    }
}

@Composable
private fun FooterLink(label: String, onClick: () -> Unit) {
    Text(
        text = label,
        color = Color.White,
        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
        modifier = Modifier
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp)
    )
}
