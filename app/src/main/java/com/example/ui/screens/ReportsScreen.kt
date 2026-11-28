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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.PaymentMethod
import com.example.data.model.ProductCategory
import com.example.ui.components.KpiMetricCard
import com.example.ui.components.SaaSCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.WeeklySalesChart
import com.example.ui.state.ShopDataState
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalExtendedColors
import com.example.util.FormatUtils

@Composable
fun ReportsScreen(data: ShopDataState) {
    val ext = LocalExtendedColors.current
    val todayStart = FormatUtils.startOfTodayMillis()
    val monthStart = FormatUtils.startOfMonthMillis()

    val monthRetailSales = data.transactions.filter { it.timestamp >= monthStart }.sumOf { it.grandTotal }
    val monthMilkSales = data.milkPurchases.filter { it.timestamp >= monthStart }.sumOf { it.totalAmount }
    val monthExpenses = data.expenses.filter { it.timestamp >= monthStart }.sumOf { it.amount }
    val monthTotalRevenue = monthRetailSales + monthMilkSales
    val estMonthGrossProfit = monthRetailSales * 0.19 + monthMilkSales * 0.14
    val estMonthNetProfit = estMonthGrossProfit - monthExpenses

    val dailyCreditSales = data.transactions
        .filter { it.timestamp >= todayStart && it.paymentMethod == PaymentMethod.CREDIT }
        .sumOf { it.grandTotal }

    val categoryTotals = ProductCategory.entries.map { cat ->
        val amount = data.transactionItems
            .filter { it.category == cat }
            .sumOf { it.lineTotal }
        cat to amount
    }.sortedByDescending { it.second }
    val maxCatAmount = (categoryTotals.maxOfOrNull { it.second } ?: 1.0).coerceAtLeast(1.0)

    val topOutstandingCredit = data.creditCustomers.filter { it.currentBalance > 0.01 }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SectionHeader(
                title = "Monthly Financial Summary",
                subtitle = "Combined Retail POS + Monthly Milk Cards"
            )
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                KpiMetricCard(
                    title = "Monthly Revenue",
                    value = FormatUtils.formatInrExact(monthTotalRevenue),
                    subtitle = "POS ${FormatUtils.formatInr(monthRetailSales)} + Milk ${FormatUtils.formatInr(monthMilkSales)}",
                    icon = Icons.Rounded.TrendingUp,
                    tint = ext.success,
                    containerTint = ext.successContainer,
                    modifier = Modifier.weight(1f)
                )
                KpiMetricCard(
                    title = "Monthly Expenses",
                    value = FormatUtils.formatInrExact(monthExpenses),
                    subtitle = "Est. Net Profit ${FormatUtils.formatInr(estMonthNetProfit)}",
                    icon = Icons.Rounded.Payments,
                    tint = ext.warning,
                    containerTint = ext.warningContainer,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            SaaSCard(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Text("7-Day Revenue Breakdown", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(10.dp))
                    WeeklySalesChart(points = data.metrics.weeklyChart)
                }
            }
        }

        item {
            SectionHeader(title = "Category-Wise POS Breakdown")
            Spacer(Modifier.height(6.dp))
            SaaSCard(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    categoryTotals.forEach { (cat, total) ->
                        Column {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(cat.label, style = MaterialTheme.typography.bodyMedium)
                                Text(
                                    FormatUtils.formatInrExact(total),
                                    style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFamily)
                                )
                            }
                            Spacer(Modifier.height(4.dp))
                            LinearProgressIndicator(
                                progress = { (total / maxCatAmount).toFloat().coerceIn(0f, 1f) },
                                modifier = Modifier.fillMaxWidth().height(7.dp),
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }
                }
            }
        }

        item {
            SectionHeader(title = "Milk Sales & Collection Report")
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                KpiMetricCard(
                    title = "Milk Billed (Mo)",
                    value = FormatUtils.formatInrExact(data.metrics.monthlyMilkBilledTotal),
                    subtitle = "${data.milkPurchases.size} daily entries",
                    icon = Icons.Rounded.LocalCafe,
                    tint = ext.info,
                    containerTint = ext.infoContainer,
                    modifier = Modifier.weight(1f)
                )
                KpiMetricCard(
                    title = "Milk Collected (Mo)",
                    value = FormatUtils.formatInrExact(data.metrics.monthlyMilkCollectedTotal),
                    subtitle = "Pending ${FormatUtils.formatInr(data.metrics.pendingMilkPaymentsTotal)}",
                    icon = Icons.Rounded.Payments,
                    tint = ext.success,
                    containerTint = ext.successContainer,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            SectionHeader(
                title = "Retail Credit (Udhar) Report",
                subtitle = "Daily credit sales, monthly credit, and outstanding ranking"
            )
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                KpiMetricCard(
                    title = "Daily Credit Sales",
                    value = FormatUtils.formatInrExact(dailyCreditSales),
                    subtitle = "Monthly credit: ${FormatUtils.formatInr(data.metrics.monthlyCreditGiven)}",
                    icon = Icons.Rounded.CreditCard,
                    tint = ext.warning,
                    containerTint = ext.warningContainer,
                    modifier = Modifier.weight(1f)
                )
                KpiMetricCard(
                    title = "Credit Collected (Mo)",
                    value = FormatUtils.formatInrExact(data.metrics.monthlyCreditCollected),
                    subtitle = "Total Due: ${FormatUtils.formatInr(data.metrics.totalOutstandingCredit)}",
                    icon = Icons.Rounded.TrendingUp,
                    tint = ext.success,
                    containerTint = ext.successContainer,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Text("Customer-Wise Outstanding Udhar", style = MaterialTheme.typography.titleSmall)
        }
        items(topOutstandingCredit, key = { it.id }) { cust ->
            SaaSCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(cust.name, style = MaterialTheme.typography.titleSmall)
                        Text("${cust.id} • ${cust.phone}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        if (!cust.isCreditEnabled) {
                            StatusPill("Blocked", MaterialTheme.colorScheme.error, MaterialTheme.colorScheme.errorContainer)
                        }
                        Text(
                            FormatUtils.formatInrExact(cust.currentBalance),
                            style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
    }
}
