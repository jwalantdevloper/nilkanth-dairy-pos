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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.MilkCustomerEntity
import com.example.data.local.ProductEntity
import com.example.data.model.MilkAccountStatus
import com.example.data.model.ProductCategory
import com.example.data.model.WhatsAppTemplateType
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.KpiMetricCard
import com.example.ui.components.SaaSCard
import com.example.ui.components.StatusPill
import com.example.ui.state.MilkCustomerSummary
import com.example.ui.state.ShopDataState
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalExtendedColors
import com.example.util.FormatUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MilkAccountsScreen(
    data: ShopDataState,
    onSaveCustomer: (String?, String, String, String, String, MilkAccountStatus) -> Unit,
    onRecordDailyMilk: (MilkCustomerEntity, ProductEntity, Double) -> Unit,
    onCollectMilkPayment: (MilkCustomerEntity, Double, Double, String, String) -> Unit,
    onLogWhatsApp: (WhatsAppTemplateType, String, String, String) -> Unit
) {
    var search by remember { mutableStateOf("") }
    var statusFilter by remember { mutableStateOf<MilkAccountStatus?>(null) }
    var editingCustomer by remember { mutableStateOf<MilkCustomerEntity?>(null) }
    var showAddCustomer by remember { mutableStateOf(false) }
    var quickPurchaseSummary by remember { mutableStateOf<MilkCustomerSummary?>(null) }
    var selectedDetailCustomerId by remember { mutableStateOf<String?>(null) }
    var payTargetSummary by remember { mutableStateOf<MilkCustomerSummary?>(null) }

    val ext = LocalExtendedColors.current
    val milkProducts = remember(data.products) { data.products.filter { it.category == ProductCategory.MILK } }
    val filtered = remember(data.milkSummaries, search, statusFilter) {
        data.milkSummaries.filter { s ->
            val matchStatus = statusFilter == null || s.customer.status == statusFilter
            val q = search.trim()
            val matchSearch = q.isEmpty() ||
                s.customer.name.contains(q, true) ||
                s.customer.phone.contains(q, true) ||
                s.customer.cardNumber.contains(q, true) ||
                s.customer.id.contains(q, true)
            matchStatus && matchSearch
        }
    }

    val selectedDetail = selectedDetailCustomerId?.let { id -> data.milkSummaries.find { it.customer.id == id } }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddCustomer = true },
                containerColor = MaterialTheme.colorScheme.secondary,
                contentColor = Color.White,
                modifier = Modifier.testTag("milk_add_customer_fab")
            ) {
                Icon(Icons.Rounded.PersonAdd, contentDescription = "Add Milk Card Customer")
            }
        }
    ) { inner ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(inner),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 88.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    KpiMetricCard(
                        title = "Monthly Milk Billed",
                        value = FormatUtils.formatInrExact(data.metrics.monthlyMilkBilledTotal),
                        subtitle = "${data.milkCustomers.size} card holders",
                        icon = Icons.Rounded.LocalCafe,
                        tint = ext.info,
                        containerTint = ext.infoContainer,
                        modifier = Modifier.weight(1f)
                    )
                    KpiMetricCard(
                        title = "Pending Dues",
                        value = FormatUtils.formatInrExact(data.metrics.pendingMilkPaymentsTotal),
                        subtitle = "Collected ${FormatUtils.formatInr(data.metrics.monthlyMilkCollectedTotal)}",
                        icon = Icons.Rounded.Payments,
                        tint = ext.warning,
                        containerTint = ext.warningContainer,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    placeholder = { Text("Search by name, phone, or card # (NDF-CARD-01)...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("milk_search_input")
                )
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = statusFilter == null,
                            onClick = { statusFilter = null },
                            label = { Text("All (${data.milkSummaries.size})") }
                        )
                    }
                    items(MilkAccountStatus.entries) { st ->
                        FilterChip(
                            selected = statusFilter == st,
                            onClick = { statusFilter = if (statusFilter == st) null else st },
                            label = { Text(st.label) }
                        )
                    }
                }
            }

            if (filtered.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Rounded.Badge,
                        title = "No milk card accounts found",
                        subtitle = "Register a monthly milk card customer using the + button."
                    )
                }
            } else {
                items(filtered, key = { it.customer.id }) { summary ->
                    val c = summary.customer
                    val (statusFg, statusBg) = when (c.status) {
                        MilkAccountStatus.ACTIVE -> ext.success to ext.successContainer
                        MilkAccountStatus.PAUSED -> ext.warning to ext.warningContainer
                        MilkAccountStatus.CLOSED -> MaterialTheme.colorScheme.error to MaterialTheme.colorScheme.errorContainer
                    }
                    SaaSCard(
                        onClick = { selectedDetailCustomerId = c.id },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("milk_customer_card_${c.id}")
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        StatusPill(
                                            text = c.cardNumber,
                                            color = MaterialTheme.colorScheme.primary,
                                            containerColor = MaterialTheme.colorScheme.primaryContainer
                                        )
                                        StatusPill(text = c.status.label, color = statusFg, containerColor = statusBg)
                                    }
                                    Spacer(Modifier.height(6.dp))
                                    Text(c.name, style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        text = "${c.id} • ${c.phone}" + (if (c.address.isNotBlank()) " • ${c.address}" else ""),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(onClick = { editingCustomer = c }) {
                                    Icon(Icons.Rounded.Edit, contentDescription = "Edit milk customer")
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text("Month Qty", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text("${FormatUtils.formatQty(summary.monthlyLitres)} units", style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFamily))
                                }
                                Column {
                                    Text("Billed", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(FormatUtils.formatInr(summary.monthlyBilled), style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFamily))
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text("Pending", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(
                                        FormatUtils.formatInrExact(summary.pendingBalance),
                                        style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.Bold),
                                        color = if (summary.pendingBalance > 0) MaterialTheme.colorScheme.error else ext.success
                                    )
                                }
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                Button(
                                    onClick = { quickPurchaseSummary = summary },
                                    enabled = c.status == MilkAccountStatus.ACTIVE && milkProducts.isNotEmpty(),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.secondary,
                                        contentColor = Color.White
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("milk_record_btn_${c.id}")
                                ) {
                                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Record Milk")
                                }
                                OutlinedButton(
                                    onClick = { payTargetSummary = summary },
                                    enabled = summary.pendingBalance > 0.01,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("milk_collect_btn_${c.id}")
                                ) {
                                    Icon(Icons.Rounded.Payments, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Collect Bill")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddCustomer || editingCustomer != null) {
        MilkCustomerFormDialog(
            existing = editingCustomer,
            nextCardHint = "NDF-CARD-0${data.milkCustomers.size + 1}",
            onDismiss = {
                showAddCustomer = false
                editingCustomer = null
            },
            onSave = { id, name, phone, card, address, status ->
                onSaveCustomer(id, name, phone, card, address, status)
                showAddCustomer = false
                editingCustomer = null
            }
        )
    }

    quickPurchaseSummary?.let { summary ->
        RecordDailyMilkDialog(
            customer = summary.customer,
            milkProducts = milkProducts,
            onDismiss = { quickPurchaseSummary = null },
            onRecord = { product, qty ->
                onRecordDailyMilk(summary.customer, product, qty)
                quickPurchaseSummary = null
            }
        )
    }

    payTargetSummary?.let { summary ->
        CollectMilkPaymentDialog(
            summary = summary,
            onDismiss = { payTargetSummary = null },
            onCollect = { amount, method, notes ->
                onCollectMilkPayment(summary.customer, amount, summary.pendingBalance, method, notes)
                payTargetSummary = null
            }
        )
    }

    selectedDetail?.let { detail ->
        val context = LocalContext.current
        ModalBottomSheet(
            onDismissRequest = { selectedDetailCustomerId = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text(detail.customer.name, style = MaterialTheme.typography.titleLarge)
                        Text("${detail.customer.cardNumber} • ${detail.customer.phone}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    OutlinedButton(onClick = {
                        val msg = buildString {
                            appendLine("*${data.settings.shopName} - Monthly Milk Statement*")
                            appendLine("Customer: ${detail.customer.name} (${detail.customer.cardNumber})")
                            appendLine("Month: ${FormatUtils.currentMonthKey()}")
                            appendLine("Total Qty: ${FormatUtils.formatQty(detail.monthlyLitres)} units")
                            appendLine("Total Billed: ${FormatUtils.formatInrExact(detail.monthlyBilled)}")
                            appendLine("Paid: ${FormatUtils.formatInrExact(detail.monthlyPaid)}")
                            appendLine("Pending Balance: ${FormatUtils.formatInrExact(detail.pendingBalance)}")
                        }
                        onLogWhatsApp(WhatsAppTemplateType.MILK_MONTHLY_BILL, detail.customer.name, detail.customer.phone, msg)
                        FormatUtils.openWhatsApp(context, detail.customer.phone, msg)
                    }) {
                        Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Share Statement")
                    }
                }

                SaaSCard(modifier = Modifier.fillMaxWidth()) {
                    Row(Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column {
                            Text("Billed", style = MaterialTheme.typography.labelSmall)
                            Text(FormatUtils.formatInrExact(detail.monthlyBilled), style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFamily))
                        }
                        Column {
                            Text("Paid", style = MaterialTheme.typography.labelSmall)
                            Text(FormatUtils.formatInrExact(detail.monthlyPaid), style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFamily), color = ext.success)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Pending", style = MaterialTheme.typography.labelSmall)
                            Text(FormatUtils.formatInrExact(detail.pendingBalance), style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFamily), color = MaterialTheme.colorScheme.error)
                        }
                    }
                }

                Text("Daily Milk Purchase Ledger (${detail.purchases.size})", style = MaterialTheme.typography.titleSmall)
                if (detail.purchases.isEmpty()) {
                    Text("No purchases recorded yet.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    detail.purchases.take(15).forEach { p ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column(Modifier.weight(1f)) {
                                Text("${p.productName} x${FormatUtils.formatQty(p.quantity)}", style = MaterialTheme.typography.bodyMedium)
                                Text("${FormatUtils.formatDateTime(p.timestamp)} • ${p.recordedBy}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text(FormatUtils.formatInrExact(p.totalAmount), style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFamily))
                        }
                        HorizontalDivider()
                    }
                }

                Text("Payments Received (${detail.payments.size})", style = MaterialTheme.typography.titleSmall)
                if (detail.payments.isEmpty()) {
                    Text("No payments recorded yet.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    detail.payments.forEach { pay ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column {
                                Text("${pay.paymentMethod} • ${pay.notes.ifBlank { "Milk payment" }}", style = MaterialTheme.typography.bodyMedium)
                                Text(FormatUtils.formatDateTime(pay.timestamp), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text("+ ${FormatUtils.formatInrExact(pay.amount)}", style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFamily), color = ext.success)
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun MilkCustomerFormDialog(
    existing: MilkCustomerEntity?,
    nextCardHint: String,
    onDismiss: () -> Unit,
    onSave: (String?, String, String, String, String, MilkAccountStatus) -> Unit
) {
    var name by remember { mutableStateOf(existing?.name ?: "") }
    var phone by remember { mutableStateOf(existing?.phone ?: "") }
    var cardNumber by remember { mutableStateOf(existing?.cardNumber ?: nextCardHint) }
    var address by remember { mutableStateOf(existing?.address ?: "") }
    var status by remember { mutableStateOf(existing?.status ?: MilkAccountStatus.ACTIVE) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (existing == null) "Register Milk Card Customer" else "Edit Milk Customer") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.verticalScroll(rememberScrollState())) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Customer Name *") }, singleLine = true)
                OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone *") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone))
                OutlinedTextField(value = cardNumber, onValueChange = { cardNumber = it }, label = { Text("Physical Card # *") }, singleLine = true)
                OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("Address (optional)") }, singleLine = true)
                Text("Account Status", style = MaterialTheme.typography.labelMedium)
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    MilkAccountStatus.entries.forEachIndexed { idx, st ->
                        SegmentedButton(
                            selected = status == st,
                            onClick = { status = st },
                            shape = SegmentedButtonDefaults.itemShape(idx, MilkAccountStatus.entries.size)
                        ) { Text(st.label, maxLines = 1) }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(existing?.id, name, phone, cardNumber, address, status) },
                enabled = name.isNotBlank() && phone.isNotBlank() && cardNumber.isNotBlank()
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun RecordDailyMilkDialog(
    customer: MilkCustomerEntity,
    milkProducts: List<ProductEntity>,
    onDismiss: () -> Unit,
    onRecord: (ProductEntity, Double) -> Unit
) {
    var selectedProduct by remember { mutableStateOf(milkProducts.first()) }
    var qtyText by remember { mutableStateOf("2") }
    val qty = qtyText.toDoubleOrNull() ?: 0.0

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Record Milk • ${customer.cardNumber}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("${customer.name} (${customer.phone})", style = MaterialTheme.typography.bodyMedium)
                Text("Select Milk Product", style = MaterialTheme.typography.labelMedium)
                milkProducts.forEach { prod ->
                    FilledTonalButton(
                        onClick = { selectedProduct = prod },
                        colors = if (selectedProduct.id == prod.id) {
                            ButtonDefaults.filledTonalButtonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            )
                        } else ButtonDefaults.filledTonalButtonColors(),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(prod.name, maxLines = 1)
                            Text("${FormatUtils.formatInr(prod.sellingPrice)}/${prod.unit}")
                        }
                    }
                }
                OutlinedTextField(
                    value = qtyText,
                    onValueChange = { qtyText = it },
                    label = { Text("Quantity (${selectedProduct.unit})") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = "Total Charge: ${FormatUtils.formatInrExact(selectedProduct.sellingPrice * qty)}",
                    style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.Bold)
                )
            }
        },
        confirmButton = {
            Button(onClick = { onRecord(selectedProduct, qty) }, enabled = qty > 0) {
                Text("Record Purchase")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun CollectMilkPaymentDialog(
    summary: MilkCustomerSummary,
    onDismiss: () -> Unit,
    onCollect: (Double, String, String) -> Unit
) {
    var amountText by remember { mutableStateOf(FormatUtils.formatQty(summary.pendingBalance)) }
    var method by remember { mutableStateOf("Cash") }
    var notes by remember { mutableStateOf("Monthly milk bill payment") }
    val methods = listOf("Cash", "UPI", "Bank Transfer")
    val amount = amountText.toDoubleOrNull() ?: 0.0

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Collect Milk Bill") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("${summary.customer.name} • Pending: ${FormatUtils.formatInrExact(summary.pendingBalance)}")
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it },
                    label = { Text("Amount (₹)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                )
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    methods.forEachIndexed { idx, m ->
                        SegmentedButton(
                            selected = method == m,
                            onClick = { method = m },
                            shape = SegmentedButtonDefaults.itemShape(idx, methods.size)
                        ) { Text(if (m == "Bank Transfer") "Bank" else m, maxLines = 1) }
                    }
                }
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notes") },
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onCollect(amount, method, notes) },
                enabled = amount > 0 && amount <= summary.pendingBalance + 0.01
            ) { Text("Confirm Payment") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
