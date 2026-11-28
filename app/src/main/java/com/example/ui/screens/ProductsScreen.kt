package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.ProductEntity
import com.example.data.model.ProductCategory
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ProductCategoryAvatar
import com.example.ui.components.SaaSCard
import com.example.ui.components.StatusPill
import com.example.ui.state.ShopDataState
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalExtendedColors
import com.example.util.FormatUtils

@Composable
fun ProductsScreen(
    data: ShopDataState,
    onSaveProduct: (String?, String, ProductCategory, Double, Double, Double, String, String, Double, String) -> Unit,
    onDeleteProduct: (String) -> Unit
) {
    var search by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<ProductCategory?>(null) }
    var showForm by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<ProductEntity?>(null) }

    val ext = LocalExtendedColors.current
    val filtered = remember(data.products, search, selectedCategory) {
        val q = search.trim()
        data.products.filter { p ->
            (selectedCategory == null || p.category == selectedCategory) &&
                (q.isEmpty() || p.name.contains(q, true) || p.sku.contains(q, true) || p.supplierName.contains(q, true))
        }
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editing = null
                    showForm = true
                },
                containerColor = MaterialTheme.colorScheme.secondary,
                contentColor = Color.White,
                modifier = Modifier.testTag("products_add_fab")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Add Product")
            }
        }
    ) { inner ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(inner),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 88.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    placeholder = { Text("Search product name, SKU, supplier...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = selectedCategory == null,
                            onClick = { selectedCategory = null },
                            label = { Text("All (${data.products.size})") }
                        )
                    }
                    items(ProductCategory.entries) { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = if (selectedCategory == cat) null else cat },
                            label = { Text(cat.shortLabel) }
                        )
                    }
                }
            }

            if (filtered.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Rounded.Inventory2,
                        title = "No products found",
                        subtitle = "Add a dairy, snack, beverage, or retail item with the + button."
                    )
                }
            } else {
                items(filtered, key = { it.id }) { prod ->
                    val isLow = prod.stockQuantity <= prod.lowStockThreshold
                    SaaSCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ProductCategoryAvatar(category = prod.category)
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(prod.name, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    text = "${prod.sku} • ${prod.category.shortLabel} • ${prod.supplierName}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(Modifier.height(4.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "Sell ${FormatUtils.formatInr(prod.sellingPrice)} / ${prod.unit}",
                                        style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = "Cost ${FormatUtils.formatInr(prod.purchasePrice)}",
                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Spacer(Modifier.height(4.dp))
                                StatusPill(
                                    text = "Stock: ${FormatUtils.formatQty(prod.stockQuantity)} ${prod.unit}",
                                    color = if (isLow) ext.warning else ext.success,
                                    containerColor = if (isLow) ext.warningContainer else ext.successContainer
                                )
                            }
                            Column {
                                IconButton(onClick = {
                                    editing = prod
                                    showForm = true
                                }) {
                                    Icon(Icons.Rounded.Edit, contentDescription = "Edit product")
                                }
                                IconButton(onClick = { onDeleteProduct(prod.id) }) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete product", tint = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showForm) {
        ProductFormDialog(
            existing = editing,
            onDismiss = { showForm = false },
            onSave = { id, name, cat, sell, cost, stock, unit, sku, threshold, supplier ->
                onSaveProduct(id, name, cat, sell, cost, stock, unit, sku, threshold, supplier)
                showForm = false
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProductFormDialog(
    existing: ProductEntity?,
    onDismiss: () -> Unit,
    onSave: (String?, String, ProductCategory, Double, Double, Double, String, String, Double, String) -> Unit
) {
    var name by remember { mutableStateOf(existing?.name ?: "") }
    var category by remember { mutableStateOf(existing?.category ?: ProductCategory.MILK) }
    var catExpanded by remember { mutableStateOf(false) }
    var sellText by remember { mutableStateOf(existing?.sellingPrice?.let { FormatUtils.formatQty(it) } ?: "") }
    var costText by remember { mutableStateOf(existing?.purchasePrice?.let { FormatUtils.formatQty(it) } ?: "") }
    var stockText by remember { mutableStateOf(existing?.stockQuantity?.let { FormatUtils.formatQty(it) } ?: "0") }
    var unit by remember { mutableStateOf(existing?.unit ?: "Pack") }
    var sku by remember { mutableStateOf(existing?.sku ?: "NDF-${(100..999).random()}") }
    var thresholdText by remember { mutableStateOf(existing?.lowStockThreshold?.let { FormatUtils.formatQty(it) } ?: "8") }
    var supplier by remember { mutableStateOf(existing?.supplierName ?: "") }

    val sell = sellText.toDoubleOrNull() ?: 0.0
    val cost = costText.toDoubleOrNull() ?: 0.0
    val stock = stockText.toDoubleOrNull() ?: 0.0
    val threshold = thresholdText.toDoubleOrNull() ?: 5.0

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (existing == null) "Add Product" else "Edit Product") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Product Name *") }, singleLine = true)
                ExposedDropdownMenuBox(expanded = catExpanded, onExpandedChange = { catExpanded = it }) {
                    OutlinedTextField(
                        value = category.label,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Category") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = catExpanded) },
                        modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable).fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = catExpanded, onDismissRequest = { catExpanded = false }) {
                        ProductCategory.entries.forEach { cat ->
                            DropdownMenuItem(
                                text = { Text(cat.label) },
                                onClick = {
                                    category = cat
                                    catExpanded = false
                                }
                            )
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = sellText, onValueChange = { sellText = it }, label = { Text("Sell ₹ *") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                    OutlinedTextField(value = costText, onValueChange = { costText = it }, label = { Text("Cost ₹ *") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = stockText, onValueChange = { stockText = it }, label = { Text("Stock Qty") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                    OutlinedTextField(value = unit, onValueChange = { unit = it }, label = { Text("Unit") }, singleLine = true, modifier = Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = sku, onValueChange = { sku = it }, label = { Text("SKU") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = thresholdText, onValueChange = { thresholdText = it }, label = { Text("Low Alert") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                }
                OutlinedTextField(value = supplier, onValueChange = { supplier = it }, label = { Text("Supplier Name") }, singleLine = true)
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(existing?.id, name, category, sell, cost, stock, unit, sku, threshold, supplier) },
                enabled = name.isNotBlank() && sell > 0
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
