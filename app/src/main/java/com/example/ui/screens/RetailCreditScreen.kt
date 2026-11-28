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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.example.data.local.CreditCustomerEntity
import com.example.data.local.StaffMemberEntity
import com.example.data.model.CreditInvoiceStatus
import com.example.data.model.PaymentMethod
import com.example.data.model.UserRole
import com.example.data.model.WhatsAppTemplateType
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.KpiMetricCard
import com.example.ui.components.SaaSCard
import com.example.ui.components.StatusPill
import com.example.ui.state.ShopDataState
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalExtendedColors
import com.example.util.FormatUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RetailCreditScreen(
    data: ShopDataState,
    currentUser: StaffMemberEntity,
    onSaveCreditCustomer: (String?, String, String, String, Double?, Boolean) -> Unit,
    onToggleCreditEnabled: (CreditCustomerEntity) -> Unit,
    onCollectPayment: (CreditCustomerEntity, Double, String, String) -> Unit,
    onLogWhatsApp: (WhatsAppTemplateType, String, String, String) -> Unit
) {
    var activeTab by remember { mutableIntStateOf(0) }
    var search by remember { mutableStateOf("") }
    var showAddOrEdit by remember { mutableStateOf<CreditCustomerEntity?>(null) }
    var isNewCustomer by remember { mutableStateOf(false) }
    var ledgerCustomerId by remember { mutableStateOf<String?>(null) }
    var collectTarget by remember { mutableStateOf<CreditCustomerEntity?>(null) }

    val ext = LocalExtendedColors.current
    val filteredCustomers = remember(data.creditCustomers, search) {
        val q = search.trim()
        data.creditCustomers.filter {
            q.isEmpty() || it.name.contains(q, true) || it.phone.contains(q, true) || it.id.contains(q, true)
        }
    }
    val ledgerCustomer = ledgerCustomerId?.let { id -> data.creditCustomers.find { it.id == id } }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    isNewCustomer = true
                    showAddOrEdit = null
                },
                containerColor = MaterialTheme.colorScheme.secondary,
                contentColor = Color.White,
                modifier = Modifier.testTag("credit_add_customer_fab")
            ) {
                Icon(Icons.Rounded.PersonAdd, contentDescription = "Add Credit Customer")
            }
        }
    ) { inner ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(inner)
        ) {
            TabRow(selectedTabIndex = activeTab) {
                Tab(selected = activeTab == 0, onClick = { activeTab = 0 }, text = { Text("Udhar Accounts") })
                Tab(selected = activeTab == 1, onClick = { activeTab = 1 }, text = { Text("Collections (${data.creditPayments.size})") })
            }

            if (activeTab == 0) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 88.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                KpiMetricCard(
                                    title = "Outstanding Udhar",
                                    value = FormatUtils.formatInrExact(data.metrics.totalOutstandingCredit),
                                    subtitle = "${data.metrics.creditPendingCustomersCount} pending customers",
                                    icon = Icons.Rounded.CreditCard,
                                    tint = MaterialTheme.colorScheme.error,
                                    containerTint = MaterialTheme.colorScheme.errorContainer,
                                    modifier = Modifier.weight(1f)
                                )
                                KpiMetricCard(
                                    title = "Collected (Month)",
                                    value = FormatUtils.formatInrExact(data.metrics.monthlyCreditCollected),
                                    subtitle = "Given: ${FormatUtils.formatInr(data.metrics.monthlyCreditGiven)}",
                                    icon = Icons.Rounded.AccountBalanceWallet,
                                    tint = ext.success,
                                    containerTint = ext.successContainer,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            SaaSCard(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Unpaid & Partially Paid Invoices", style = MaterialTheme.typography.bodyMedium)
                                    StatusPill(
                                        text = "${data.metrics.unpaidAndPartialInvoicesCount} open bills",
                                        color = ext.warning,
                                        containerColor = ext.warningContainer
                                    )
                                }
                            }
                        }
                    }

                    item {
                        OutlinedTextField(
                            value = search,
                            onValueChange = { search = it },
                            placeholder = { Text("Search Udhar customer by name, phone, ID...") },
                            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    if (filteredCustomers.isEmpty()) {
                        item {
                            EmptyStateCard(
                                icon = Icons.Rounded.CreditCard,
                                title = "No credit customers",
                                subtitle = "Add a retail credit (Udhar) customer to track bills & collections."
                            )
                        }
                    } else {
                        items(filteredCustomers, key = { it.id }) { cust ->
                            val limit = cust.creditLimit
                            val remainingAvail = limit?.let { (it - cust.currentBalance).coerceAtLeast(0.0) }
                            val nearLimit = limit != null && cust.currentBalance >= limit * 0.85

                            SaaSCard(
                                onClick = { ledgerCustomerId = cust.id },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("credit_customer_card_${cust.id}")
                            ) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                                        Column(Modifier.weight(1f)) {
                                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                Text(cust.name, style = MaterialTheme.typography.titleMedium)
                                                StatusPill(
                                                    text = cust.id,
                                                    color = MaterialTheme.colorScheme.primary,
                                                    containerColor = MaterialTheme.colorScheme.primaryContainer
                                                )
                                            }
                                            Text(
                                                text = "${cust.phone}" + (if (cust.address.isNotBlank()) " • ${cust.address}" else ""),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            if (currentUser.role == UserRole.OWNER) {
                                                IconButton(onClick = {
                                                    isNewCustomer = false
                                                    showAddOrEdit = cust
                                                }) {
                                                    Icon(Icons.Rounded.Edit, contentDescription = "Edit credit customer")
                                                }
                                            }
                                            StatusPill(
                                                text = if (cust.isCreditEnabled) "Enabled" else "Blocked",
                                                color = if (cust.isCreditEnabled) ext.success else MaterialTheme.colorScheme.error,
                                                containerColor = if (cust.isCreditEnabled) ext.successContainer else MaterialTheme.colorScheme.errorContainer
                                            )
                                        }
                                    }

                                    if (nearLimit && cust.currentBalance > 0) {
                                        Surface(color = ext.warningContainer, shape = MaterialTheme.shapes.small, modifier = Modifier.fillMaxWidth()) {
                                            Row(Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                                Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = ext.warning, modifier = Modifier.size(16.dp))
                                                Spacer(Modifier.width(6.dp))
                                                Text(
                                                    text = "Approaching/Reached limit (${FormatUtils.formatInr(limit!!)})",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = ext.onWarningContainer
                                                )
                                            }
                                        }
                                    }

                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Column {
                                            Text("Total Udhar", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            Text(FormatUtils.formatInr(cust.totalCreditPurchases), style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFamily))
                                        }
                                        Column {
                                            Text("Available", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            Text(
                                                remainingAvail?.let { FormatUtils.formatInr(it) } ?: "Unlimited",
                                                style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFamily)
                                            )
                                        }
                                        Column(horizontalAlignment = Alignment.End) {
                                            Text("Outstanding", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            Text(
                                                FormatUtils.formatInrExact(cust.currentBalance),
                                                style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.Bold),
                                                color = if (cust.currentBalance > 0) MaterialTheme.colorScheme.error else ext.success
                                            )
                                        }
                                    }

                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                        Button(
                                            onClick = { collectTarget = cust },
                                            enabled = cust.currentBalance > 0.01,
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = MaterialTheme.colorScheme.secondary,
                                                contentColor = Color.White
                                            ),
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(48.dp)
                                                .testTag("credit_collect_btn_${cust.id}")
                                        ) {
                                            Icon(Icons.Rounded.Payments, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("Collect Payment")
                                        }
                                        OutlinedButton(
                                            onClick = { ledgerCustomerId = cust.id },
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(48.dp)
                                        ) {
                                            Icon(Icons.Rounded.ReceiptLong, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("View Ledger")
                                        }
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
                    if (data.creditPayments.isEmpty()) {
                        item {
                            EmptyStateCard(
                                icon = Icons.Rounded.Payments,
                                title = "No credit collections yet",
                                subtitle = "Collected Udhar payments will appear here."
                            )
                        }
                    } else {
                        items(data.creditPayments, key = { it.id }) { pay ->
                            SaaSCard(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(Modifier.weight(1f)) {
                                        Text(pay.customerName, style = MaterialTheme.typography.titleSmall)
                                        Text(
                                            text = "${pay.paymentMethod} • ${pay.notes.ifBlank { "Payment" }}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = "${FormatUtils.formatDateTime(pay.timestamp)} • By ${pay.recordedBy}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Text(
                                        text = "+ ${FormatUtils.formatInrExact(pay.amount)}",
                                        style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.Bold),
                                        color = ext.success
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (isNewCustomer || showAddOrEdit != null) {
        CreditCustomerFormDialog(
            existing = showAddOrEdit,
            onDismiss = {
                isNewCustomer = false
                showAddOrEdit = null
            },
            onSave = { id, name, phone, address, limit, enabled ->
                onSaveCreditCustomer(id, name, phone, address, limit, enabled)
                isNewCustomer = false
                showAddOrEdit = null
            }
        )
    }

    collectTarget?.let { cust ->
        CollectCreditPaymentDialog(
            customer = cust,
            onDismiss = { collectTarget = null },
            onCollect = { amount, method, notes ->
                onCollectPayment(cust, amount, method, notes)
                collectTarget = null
            }
        )
    }

    ledgerCustomer?.let { cust ->
        val context = LocalContext.current
        val custTxs = data.transactions.filter { it.creditCustomerId == cust.id && it.paymentMethod == PaymentMethod.CREDIT }
        val custPays = data.creditPayments.filter { it.customerId == cust.id }

        ModalBottomSheet(
            onDismissRequest = { ledgerCustomerId = null },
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
                        Text(cust.name, style = MaterialTheme.typography.titleLarge)
                        Text("${cust.id} • ${cust.phone}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    OutlinedButton(onClick = {
                        val msg = "Namaste ${cust.name}, your current pending Udhar balance at ${data.settings.shopName} is ${FormatUtils.formatInrExact(cust.currentBalance)}. Thank you!"
                        onLogWhatsApp(WhatsAppTemplateType.CREDIT_REMINDER, cust.name, cust.phone, msg)
                        FormatUtils.openWhatsApp(context, cust.phone, msg)
                    }) {
                        Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Remind")
                    }
                }

                if (currentUser.role == UserRole.OWNER) {
                    SaaSCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            Modifier.fillMaxWidth().padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Credit Approval Status", style = MaterialTheme.typography.titleSmall)
                                Text("Allow new Udhar purchases for this customer", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Switch(
                                checked = cust.isCreditEnabled,
                                onCheckedChange = { onToggleCreditEnabled(cust) }
                            )
                        }
                    }
                }

                SaaSCard(modifier = Modifier.fillMaxWidth()) {
                    Row(Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column {
                            Text("Purchased", style = MaterialTheme.typography.labelSmall)
                            Text(FormatUtils.formatInrExact(cust.totalCreditPurchases), style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFamily))
                        }
                        Column {
                            Text("Paid", style = MaterialTheme.typography.labelSmall)
                            Text(FormatUtils.formatInrExact(cust.totalPaid), style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFamily), color = ext.success)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Balance Due", style = MaterialTheme.typography.labelSmall)
                            Text(FormatUtils.formatInrExact(cust.currentBalance), style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFamily), color = MaterialTheme.colorScheme.error)
                        }
                    }
                }

                Text("Credit Invoice Ledger (${custTxs.size})", style = MaterialTheme.typography.titleSmall)
                if (custTxs.isEmpty()) {
                    Text("No credit invoices yet.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    custTxs.forEach { tx ->
                        val (stColor, stBg) = when (tx.creditStatus) {
                            CreditInvoiceStatus.PAID -> ext.success to ext.successContainer
                            CreditInvoiceStatus.PARTIALLY_PAID -> ext.warning to ext.warningContainer
                            CreditInvoiceStatus.UNPAID -> MaterialTheme.colorScheme.error to MaterialTheme.colorScheme.errorContainer
                        }
                        SaaSCard(modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(tx.invoiceNumber, style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFamily))
                                    StatusPill(tx.creditStatus.label, stColor, stBg)
                                }
                                Text(tx.itemsSummary, style = MaterialTheme.typography.bodySmall)
                                Text(FormatUtils.formatDateTime(tx.timestamp), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                HorizontalDivider()
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Bill: ${FormatUtils.formatInr(tx.grandTotal)}", style = MaterialTheme.typography.labelSmall)
                                    Text("Paid: ${FormatUtils.formatInr(tx.amountPaid)}", style = MaterialTheme.typography.labelSmall, color = ext.success)
                                    Text("Due: ${FormatUtils.formatInr(tx.remainingCredit)}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                }

                Text("Payment History (${custPays.size})", style = MaterialTheme.typography.titleSmall)
                custPays.forEach { p ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column {
                            Text("${p.paymentMethod} • ${p.notes}", style = MaterialTheme.typography.bodySmall)
                            Text(FormatUtils.formatDateTime(p.timestamp), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text("+ ${FormatUtils.formatInrExact(p.amount)}", style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFamily), color = ext.success)
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun CreditCustomerFormDialog(
    existing: CreditCustomerEntity?,
    onDismiss: () -> Unit,
    onSave: (String?, String, String, String, Double?, Boolean) -> Unit
) {
    var name by remember { mutableStateOf(existing?.name ?: "") }
    var phone by remember { mutableStateOf(existing?.phone ?: "") }
    var address by remember { mutableStateOf(existing?.address ?: "") }
    var limitText by remember { mutableStateOf(existing?.creditLimit?.let { FormatUtils.formatQty(it) } ?: "5000") }
    var enabled by remember { mutableStateOf(existing?.isCreditEnabled ?: true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (existing == null) "New Credit Customer" else "Edit Credit Customer") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Full Name *") }, singleLine = true)
                OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone *") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone))
                OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("Address") }, singleLine = true)
                OutlinedTextField(value = limitText, onValueChange = { limitText = it }, label = { Text("Credit Limit ₹ (blank = unlimited)") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Credit Enabled")
                    Switch(checked = enabled, onCheckedChange = { enabled = it })
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(existing?.id, name, phone, address, limitText.toDoubleOrNull(), enabled) },
                enabled = name.isNotBlank() && phone.isNotBlank()
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun CollectCreditPaymentDialog(
    customer: CreditCustomerEntity,
    onDismiss: () -> Unit,
    onCollect: (Double, String, String) -> Unit
) {
    var amountText by remember { mutableStateOf(FormatUtils.formatQty(customer.currentBalance)) }
    var method by remember { mutableStateOf("Cash") }
    var notes by remember { mutableStateOf("Udhar payment received") }
    val methods = listOf("Cash", "UPI")
    val amount = amountText.toDoubleOrNull() ?: 0.0

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Collect Udhar Payment") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("${customer.name} • Balance: ${FormatUtils.formatInrExact(customer.currentBalance)}")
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
                        ) { Text(m) }
                    }
                }
                OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Notes") }, singleLine = true)
            }
        },
        confirmButton = {
            Button(
                onClick = { onCollect(amount, method, notes) },
                enabled = amount > 0 && amount <= customer.currentBalance + 0.01
            ) { Text("Record Payment") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
