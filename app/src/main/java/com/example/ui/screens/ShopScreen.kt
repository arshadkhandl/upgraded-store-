package com.example.ui.screens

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Sort
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.CategoryEntity
import com.example.data.ProductEntity
import com.example.ui.theme.GgColors

@Composable
fun ShopScreen(
    categories: List<CategoryEntity>,
    products: List<ProductEntity>,
    selectedCategorySlug: String?,
    query: String,
    sort: String,
    onCategoryChange: (String?) -> Unit,
    onQueryChange: (String) -> Unit,
    onSortChange: (String) -> Unit,
    onOpenProduct: (ProductEntity) -> Unit,
    onAddToCart: (ProductEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val categoryMap = remember(categories) { categories.associate { it.id to it.name } }
    val selectedCategory = remember(categories, selectedCategorySlug) {
        categories.find { it.slug == selectedCategorySlug }
    }
    var sortMenuExpanded by remember { mutableStateOf(false) }

    val sortOptions = listOf(
        "featured" to "Featured first",
        "new" to "Newest",
        "price_asc" to "Price: low to high",
        "price_desc" to "Price: high to low"
    )

    val filtered = remember(products, selectedCategory, query, sort) {
        val q = query.trim().lowercase()
        val base = products.filter { p ->
            val catOk = selectedCategory == null || p.categoryId == selectedCategory.id
            val qOk = q.isEmpty() || p.name.lowercase().contains(q) || p.description.lowercase().contains(q)
            catOk && qOk
        }
        when (sort) {
            "price_asc" -> base.sortedBy { it.price }
            "price_desc" -> base.sortedByDescending { it.price }
            "new" -> base.sortedByDescending { it.id }
            else -> base.sortedWith(compareByDescending<ProductEntity> { it.featured }.thenByDescending { it.id })
        }
    }

    val title = when {
        query.isNotBlank() -> "Results for \"${query.trim()}\""
        selectedCategory != null -> selectedCategory.name
        else -> "All gadgets"
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(GgColors.Paper)
    ) {
        Surface(color = Color.White, shadowElevation = 1.dp) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 14.dp, bottom = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = GgColors.Ink,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )

                OutlinedTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    placeholder = { Text("Search gadgets...") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = GgColors.Muted) },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(onClick = { onQueryChange("") }) {
                                Icon(Icons.Default.Close, contentDescription = "Clear search")
                            }
                        }
                    },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = {}),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color(0xFFF8FAFC),
                        unfocusedContainerColor = Color(0xFFF8FAFC),
                        focusedBorderColor = GgColors.Blue,
                        unfocusedBorderColor = GgColors.Line
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .testTag("shop_search_input")
                )

                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        FilterChip(
                            selected = selectedCategorySlug == null,
                            onClick = { onCategoryChange(null) },
                            label = { Text("All") },
                            shape = RoundedCornerShape(50),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = GgColors.Ink,
                                selectedLabelColor = Color.White,
                                containerColor = Color.White,
                                labelColor = GgColors.Ink
                            ),
                            modifier = Modifier.testTag("shop_chip_all")
                        )
                    }
                    items(categories, key = { it.id }) { cat ->
                        FilterChip(
                            selected = selectedCategorySlug == cat.slug,
                            onClick = { onCategoryChange(cat.slug) },
                            label = { Text("${cat.icon} ${cat.name}") },
                            shape = RoundedCornerShape(50),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = GgColors.Ink,
                                selectedLabelColor = Color.White,
                                containerColor = Color.White,
                                labelColor = GgColors.Ink
                            ),
                            modifier = Modifier.testTag("shop_chip_${cat.slug}")
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${filtered.size} ${if (filtered.size == 1) "product" else "products"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = GgColors.Muted
                    )
                    Box {
                        OutlinedButton(
                            onClick = { sortMenuExpanded = true },
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, GgColors.InputBorder),
                            modifier = Modifier.testTag("shop_sort_button")
                        ) {
                            Icon(Icons.Default.Sort, contentDescription = null, modifier = Modifier.padding(end = 6.dp))
                            Text(
                                text = sortOptions.find { it.first == sort }?.second ?: "Featured first",
                                color = GgColors.Ink,
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                        DropdownMenu(
                            expanded = sortMenuExpanded,
                            onDismissRequest = { sortMenuExpanded = false }
                        ) {
                            sortOptions.forEach { (value, label) ->
                                DropdownMenuItem(
                                    text = { Text(label) },
                                    onClick = {
                                        onSortChange(value)
                                        sortMenuExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        if (filtered.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color.White,
                    border = BorderStroke(1.5.dp, GgColors.InputBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("Nothing found", style = MaterialTheme.typography.headlineSmall, color = GgColors.Ink)
                        Text(
                            "Try a shorter search or pick another category.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = GgColors.Muted,
                            textAlign = TextAlign.Center
                        )
                        Button(
                            onClick = {
                                onQueryChange("")
                                onCategoryChange(null)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = GgColors.Blue)
                        ) {
                            Text("Show all gadgets")
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(top = 10.dp, bottom = 24.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(filtered.chunked(2), key = { row -> row.joinToString { it.id.toString() } }) { pair ->
                    ProductGridRow(
                        products = pair,
                        categoryMap = categoryMap,
                        onOpenProduct = onOpenProduct,
                        onAddToCart = onAddToCart
                    )
                }
                item { Spacer(Modifier.height(12.dp)) }
            }
        }
    }
}
