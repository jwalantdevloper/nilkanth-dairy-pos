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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.example.data.model.StockMovementType
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ProductCategoryAvatar
import com.example.ui.components.SaaSCard
import com.example.ui.components.StatusPill
import com.example.ui.state.ShopDataState
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalExtendedColors
import com.example.util.FormatUtils

@Composable
fun InventoryScreen(
    data: ShopDataState,
    onRecordStockMovement: (ProductEntity, StockMovementType, Double, String, String) -> Unit
) {
    var activeTab by remember { mutableIntStateOf(0) }
    var lowStockOnly by remember { mutableStateOf(false) }
    var adjustTarget by remember { mutableStateOf<ProductEntity?>(null) }

    val ext = LocalExtendedColors.current
    val itemsList = remember(data.products, lowStockOnly) {
        if (lowStockOnly) data.products.filter { it.stockQuantity <= it.lowStockThreshold }
        else data.products
    }

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = activeTab) {
            Tab(selected = activeTab == 0, onClick = { activeTab = 0 }, text = { Text("Stock Levels") })
            Tab(selected = activeTab == 1, onClick = { activeTab = 1 }, text = { Text("Audit Log (${data.stockMovements.size})") })
        }

        if (activeTab == 0) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = !lowStockOnly,
                            onClick = { lowStockOnly = false },
                            label = { Text("All Items (${data.products.size})") }
                        )
                        FilterChip(
                            selected = lowStockOnly,
                            onClick = { lowStockOnly = true },
                            leadingIcon = {
                                Icon(Icons.Rounded.WarningAmber, contentDescription = null, modifier = Modifier.size(16.dp))
                            },
                            label = { Text("Low Stock (${data.metrics.lowStockCount})") }
                        )
                    }
                }

                if (itemsList.isEmpty()) {
                    item {
                        EmptyStateCard(
                            icon = Icons.Rounded.Inventory2,
                            title = "All stock levels healthy",
                            subtitle = "No products are below their reorder threshold."
                        )
                    }
                } else {
                    items(itemsList, key = { it.id }) { prod ->
                        val isLow = prod.stockQuantity <= prod.lowStockThreshold
                        SaaSCard(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                ProductCategoryAvatar(category = prod.category)
                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(prod.name, style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        "Supplier: ${prod.supplierName} • Alert <= ${FormatUtils.formatQty(prod.lowStockThreshold)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    StatusPill(
                                        text = "${FormatUtils.formatQty(prod.stockQuantity)} ${prod.unit}",
                                        color = if (isLow) ext.warning else ext.success,
                                        containerColor = if (isLow) ext.warningContainer else ext.successContainer
                                    )
                                }
                                OutlinedButton(
                                    onClick = { adjustTarget = prod },
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("inventory_adjust_${prod.id}")
                                ) {
                                    Icon(Icons.Rounded.SwapVert, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Adjust")
                                }
                            }
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(data.stockMovements, key = { it.id }) { mov ->
                    val isPositive = mov.quantityChange >= 0
                    SaaSCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Icon(
                                    imageVector = if (isPositive) Icons.Rounded.ArrowUpward else Icons.Rounded.ArrowDownward,
                                    contentDescription = mov.type.label,
                                    tint = if (isPositive) ext.success else MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(Modifier.width(10.dp))
                                Column {
                                    Text(mov.productName, style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        "${mov.type.label} • ${mov.notes} • ${mov.supplierName}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        "${FormatUtils.formatDateTime(mov.timestamp)} • ${mov.recordedBy}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                val sign = if (mov.quantityChange > 0) "+" else ""
                                Text(
                                    "$sign${FormatUtils.formatQty(mov.quantityChange)}",
                                    style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.Bold),
                                    color = if (isPositive) ext.success else MaterialTheme.colorScheme.error
                                )
                                Text(
                                    "Now ${FormatUtils.formatQty(mov.newStock)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    adjustTarget?.let { prod ->
        StockAdjustmentDialog(
            product = prod,
            onDismiss = { adjustTarget = null },
            onSave = { type, qty, supplier, notes ->
                onRecordStockMovement(prod, type, qty, supplier, notes)
                adjustTarget = null
            }
        )
    }
}

@Composable
private fun StockAdjustmentDialog(
    product: ProductEntity,
    onDismiss: () -> Unit,
    onSave: (StockMovementType, Double, String, String) -> Unit
) {
    val options = listOf(StockMovementType.STOCK_IN, StockMovementType.STOCK_OUT, StockMovementType.ADJUSTMENT)
    var selectedType by remember { mutableStateOf(StockMovementType.STOCK_IN) }
    var qtyText by remember { mutableStateOf("10") }
    var supplier by remember { mutableStateOf(product.supplierName) }
    var notes by remember { mutableStateOf("") }
    val qty = qtyText.toDoubleOrNull() ?: 0.0

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Adjust Stock • ${product.name}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Current Stock: ${FormatUtils.formatQty(product.stockQuantity)} ${product.unit}")
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    options.forEachIndexed { idx, t ->
                        SegmentedButton(
                            selected = selectedType == t,
                            onClick = { selectedType = t },
                            shape = SegmentedButtonDefaults.itemShape(idx, options.size)
                        ) { Text(t.label, maxLines = 1) }
                    }
                }
                OutlinedTextField(
                    value = qtyText,
                    onValueChange = { qtyText = it },
                    label = {
                        Text(if (selectedType == StockMovementType.ADJUSTMENT) "New Exact Stock (${product.unit})" else "Quantity (${product.unit})")
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                )
                OutlinedTextField(value = supplier, onValueChange = { supplier = it }, label = { Text("Supplier") }, singleLine = true)
                OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Reason / Invoice #") }, singleLine = true)
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(selectedType, qty, supplier, notes) },
                enabled = qty >= 0 && (selectedType == StockMovementType.ADJUSTMENT || qty > 0),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.secondary,
                    contentColor = Color.White
                )
            ) { Text("Update Stock") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
