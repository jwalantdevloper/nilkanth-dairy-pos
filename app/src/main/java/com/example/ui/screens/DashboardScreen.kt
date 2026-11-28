package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AddShoppingCart
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.CurrencyRupee
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.PointOfSale
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.StaffMemberEntity
import com.example.data.model.CreditInvoiceStatus
import com.example.data.model.UserRole
import com.example.ui.components.KpiMetricCard
import com.example.ui.components.SaaSCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.WeeklySalesChart
import com.example.ui.state.AppModule
import com.example.ui.state.ShopDataState
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalExtendedColors
import com.example.util.FormatUtils

@Composable
fun DashboardScreen(
    data: ShopDataState,
    currentUser: StaffMemberEntity,
    onNavigate: (AppModule) -> Unit
) {
    val metrics = data.metrics
    val ext = LocalExtendedColors.current
    val lowStockProducts = data.products.filter { it.stockQuantity <= it.lowStockThreshold }
    val milkProgress = if (metrics.monthlyMilkBilledTotal > 0) {
        (metrics.monthlyMilkCollectedTotal / metrics.monthlyMilkBilledTotal).toFloat().coerceIn(0f, 1f)
    } else 0f

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWide = maxWidth >= 840.dp

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Quick Action Chips
            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        Button(
                            onClick = { onNavigate(AppModule.POS) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.secondary,
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("dash_quick_pos")
                        ) {
                            Icon(Icons.Rounded.AddShoppingCart, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("New POS Bill")
                        }
                    }
                    item {
                        FilledTonalButton(
                            onClick = { onNavigate(AppModule.MILK) },
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("dash_quick_milk")
                        ) {
                            Icon(Icons.Rounded.LocalCafe, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Daily Milk Entry")
                        }
                    }
                    item {
                        FilledTonalButton(
                            onClick = { onNavigate(AppModule.CREDIT) },
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("dash_quick_credit")
                        ) {
                            Icon(Icons.Rounded.CreditCard, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Collect Udhar")
                        }
                    }
                    item {
                        FilledTonalButton(
                            onClick = { onNavigate(AppModule.INVENTORY) },
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("dash_quick_inventory")
                        ) {
                            Icon(Icons.Rounded.Inventory2, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Stock Audit")
                        }
                    }
                }
            }

            // Primary KPI Grid
            item {
                SectionHeader(
                    title = "Today's Shop Pulse",
                    subtitle = "Live retail POS + daily milk card figures"
                )
                Spacer(Modifier.height(8.dp))

                val kpiPairs = listOf(
                    listOf(
                        Triple("Today's Total Sales", FormatUtils.formatInrExact(metrics.todayTotalSales), "POS ${FormatUtils.formatInr(metrics.todayRetailSales)} + Milk ${FormatUtils.formatInr(metrics.todayMilkSales)}"),
                        Triple("Today's Expenses", FormatUtils.formatInrExact(metrics.todayExpenses), if (currentUser.role == UserRole.OWNER) "Tap Expenses to log" else "Owner tracked")
                    ),
                    listOf(
                        Triple("Est. Profit Today", FormatUtils.formatInrExact(metrics.estimatedProfitToday), "After product cost & expenses"),
                        Triple("Today's Transactions", "${metrics.todayTransactionsCount}", "Retail + Milk entries")
                    ),
                    listOf(
                        Triple("Products & Low Stock", "${metrics.totalProducts} items", "${metrics.lowStockCount} need restock"),
                        Triple("Milk Card Accounts", "${metrics.registeredMilkCustomers} cards", "Pending ${FormatUtils.formatInr(metrics.pendingMilkPaymentsTotal)}")
                    )
                )

                val icons = listOf(
                    Pair(Icons.Rounded.CurrencyRupee, Pair(ext.success, ext.successContainer)),
                    Pair(Icons.Rounded.Payments, Pair(ext.warning, ext.warningContainer)),
                    Pair(Icons.Rounded.TrendingUp, Pair(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.primaryContainer)),
                    Pair(Icons.Rounded.ReceiptLong, Pair(ext.info, ext.infoContainer)),
                    Pair(Icons.Rounded.Inventory2, Pair(if (metrics.lowStockCount > 0) MaterialTheme.colorScheme.error else ext.success, if (metrics.lowStockCount > 0) MaterialTheme.colorScheme.errorContainer else ext.successContainer)),
                    Pair(Icons.Rounded.LocalCafe, Pair(ext.info, ext.infoContainer))
                )

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (isWide) {
                        val flat = kpiPairs.flatten()
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            flat.take(3).forEachIndexed { idx, item ->
                                KpiMetricCard(
                                    title = item.first,
                                    value = item.second,
                                    subtitle = item.third,
                                    icon = icons[idx].first,
                                    tint = icons[idx].second.first,
                                    containerTint = icons[idx].second.second,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            flat.drop(3).forEachIndexed { idx, item ->
                                KpiMetricCard(
                                    title = item.first,
                                    value = item.second,
                                    subtitle = item.third,
                                    icon = icons[idx + 3].first,
                                    tint = icons[idx + 3].second.first,
                                    containerTint = icons[idx + 3].second.second,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    } else {
                        kpiPairs.forEachIndexed { rowIdx, pair ->
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                pair.forEachIndexed { colIdx, item ->
                                    val iconMeta = icons[rowIdx * 2 + colIdx]
                                    KpiMetricCard(
                                        title = item.first,
                                        value = item.second,
                                        subtitle = item.third,
                                        icon = iconMeta.first,
                                        tint = iconMeta.second.first,
                                        containerTint = iconMeta.second.second,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 4-Card Milk vs Retail Credit Overview
            item {
                SectionHeader(
                    title = "Monthly Milk vs. Retail Credit (Udhar)",
                    subtitle = "Current month billing & collections"
                )
                Spacer(Modifier.height(8.dp))
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        KpiMetricCard(
                            title = "Milk Billed (Month)",
                            value = FormatUtils.formatInrExact(metrics.monthlyMilkBilledTotal),
                            subtitle = "Active & paused cards",
                            icon = Icons.Rounded.LocalCafe,
                            tint = ext.info,
                            containerTint = ext.infoContainer,
                            modifier = Modifier.weight(1f)
                        )
                        KpiMetricCard(
                            title = "Milk Collected",
                            value = FormatUtils.formatInrExact(metrics.monthlyMilkCollectedTotal),
                            subtitle = "Pending ${FormatUtils.formatInr(metrics.pendingMilkPaymentsTotal)}",
                            icon = Icons.Rounded.AccountBalanceWallet,
                            tint = ext.success,
                            containerTint = ext.successContainer,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        KpiMetricCard(
                            title = "Udhar Outstanding",
                            value = FormatUtils.formatInrExact(metrics.totalOutstandingCredit),
                            subtitle = "${metrics.creditPendingCustomersCount} customers • ${metrics.unpaidAndPartialInvoicesCount} bills",
                            icon = Icons.Rounded.CreditCard,
                            tint = MaterialTheme.colorScheme.error,
                            containerTint = MaterialTheme.colorScheme.errorContainer,
                            modifier = Modifier.weight(1f)
                        )
                        KpiMetricCard(
                            title = "Udhar Collected (Mo)",
                            value = FormatUtils.formatInrExact(metrics.monthlyCreditCollected),
                            subtitle = "Credit given: ${FormatUtils.formatInr(metrics.monthlyCreditGiven)}",
                            icon = Icons.Rounded.PointOfSale,
                            tint = ext.success,
                            containerTint = ext.successContainer,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Weekly Sales Chart + Milk Collection Overview
            item {
                if (isWide) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                        SaaSCard(modifier = Modifier.weight(1.4f)) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text("7-Day Sales Trend", style = MaterialTheme.typography.titleMedium)
                                Text("Daily Retail POS + Milk Card revenue", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Spacer(Modifier.height(14.dp))
                                WeeklySalesChart(points = metrics.weeklyChart)
                            }
                        }
                        SaaSCard(modifier = Modifier.weight(1f)) {
                            MilkCollectionOverviewContent(
                                billed = metrics.monthlyMilkBilledTotal,
                                collected = metrics.monthlyMilkCollectedTotal,
                                pending = metrics.pendingMilkPaymentsTotal,
                                progress = milkProgress,
                                onViewMilk = { onNavigate(AppModule.MILK) }
                            )
                        }
                    }
                } else {
                    SaaSCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("7-Day Sales Trend", style = MaterialTheme.typography.titleMedium)
                            Text("Daily Retail POS + Milk Card revenue", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(Modifier.height(14.dp))
                            WeeklySalesChart(points = metrics.weeklyChart)
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    SaaSCard(modifier = Modifier.fillMaxWidth()) {
                        MilkCollectionOverviewContent(
                            billed = metrics.monthlyMilkBilledTotal,
                            collected = metrics.monthlyMilkCollectedTotal,
                            pending = metrics.pendingMilkPaymentsTotal,
                            progress = milkProgress,
                            onViewMilk = { onNavigate(AppModule.MILK) }
                        )
                    }
                }
            }

            // Low-Stock Alerts
            if (lowStockProducts.isNotEmpty()) {
                item {
                    SectionHeader(
                        title = "Low-Stock Alerts (${lowStockProducts.size})",
                        subtitle = "Items at or below reorder threshold",
                        trailing = {
                            FilledTonalButton(onClick = { onNavigate(AppModule.INVENTORY) }) {
                                Text("Restock")
                            }
                        }
                    )
                    Spacer(Modifier.height(6.dp))
                    SaaSCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            lowStockProducts.take(5).forEach { prod ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                        Icon(
                                            Icons.Rounded.WarningAmber,
                                            contentDescription = "Low stock",
                                            tint = ext.warning,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(Modifier.width(10.dp))
                                        Column {
                                            Text(prod.name, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            Text("Supplier: ${prod.supplierName}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }
                                    StatusPill(
                                        text = "${FormatUtils.formatQty(prod.stockQuantity)} / ${FormatUtils.formatQty(prod.lowStockThreshold)} ${prod.unit}",
                                        color = ext.warning,
                                        containerColor = ext.warningContainer
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Recent Transactions
            item {
                SectionHeader(
                    title = "Recent POS Transactions",
                    subtitle = "Latest retail bills & credit invoices"
                )
            }
            items(data.transactions.take(6), key = { it.id }) { tx ->
                SaaSCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = tx.invoiceNumber,
                                    style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFamily)
                                )
                                StatusPill(
                                    text = tx.paymentMethod.label,
                                    color = MaterialTheme.colorScheme.primary,
                                    containerColor = MaterialTheme.colorScheme.primaryContainer
                                )
                                if (tx.creditStatus != CreditInvoiceStatus.PAID) {
                                    StatusPill(
                                        text = tx.creditStatus.label,
                                        color = if (tx.creditStatus == CreditInvoiceStatus.UNPAID) MaterialTheme.colorScheme.error else ext.warning,
                                        containerColor = if (tx.creditStatus == CreditInvoiceStatus.UNPAID) MaterialTheme.colorScheme.errorContainer else ext.warningContainer
                                    )
                                }
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = tx.itemsSummary,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${FormatUtils.formatDateTime(tx.timestamp)} • ${tx.cashierName}" + (tx.creditCustomerName?.let { " • $it" } ?: ""),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = FormatUtils.formatInrExact(tx.grandTotal),
                                style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.Bold)
                            )
                            if (tx.remainingCredit > 0.01) {
                                Text(
                                    text = "Due ${FormatUtils.formatInr(tx.remainingCredit)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MilkCollectionOverviewContent(
    billed: Double,
    collected: Double,
    pending: Double,
    progress: Float,
    onViewMilk: () -> Unit
) {
    val ext = LocalExtendedColors.current
    Column(modifier = Modifier.padding(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Milk Card Collection", style = MaterialTheme.typography.titleMedium)
            StatusPill(
                text = "${(progress * 100).toInt()}% Collected",
                color = ext.success,
                containerColor = ext.successContainer
            )
        }
        Spacer(Modifier.height(10.dp))
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp),
            color = ext.success,
            trackColor = MaterialTheme.colorScheme.surfaceVariant
        )
        Spacer(Modifier.height(12.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Column {
                Text("Billed", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(FormatUtils.formatInrExact(billed), style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFamily))
            }
            Column {
                Text("Collected", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(FormatUtils.formatInrExact(collected), style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFamily), color = ext.success)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("Pending", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(FormatUtils.formatInrExact(pending), style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFamily), color = MaterialTheme.colorScheme.error)
            }
        }
        Spacer(Modifier.height(12.dp))
        FilledTonalButton(
            onClick = onViewMilk,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Text("Open Monthly Milk Cards")
        }
    }
}
