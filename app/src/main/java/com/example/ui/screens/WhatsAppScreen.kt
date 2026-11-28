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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.WhatsAppTemplateType
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.SaaSCard
import com.example.ui.components.StatusPill
import com.example.ui.state.ShopDataState
import com.example.ui.theme.LocalExtendedColors
import com.example.util.FormatUtils

@Composable
fun WhatsAppScreen(
    data: ShopDataState,
    onLogWhatsApp: (WhatsAppTemplateType, String, String, String) -> Unit,
    onShowMessage: (String) -> Unit
) {
    var activeTab by remember { mutableIntStateOf(0) }
    var selectedTemplate by remember { mutableStateOf(WhatsAppTemplateType.CREDIT_REMINDER) }
    var recipientName by remember { mutableStateOf("") }
    var recipientPhone by remember { mutableStateOf("") }
    var messageBody by remember { mutableStateOf("") }

    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val ext = LocalExtendedColors.current

    fun populateTemplate(template: WhatsAppTemplateType, name: String, phone: String) {
        val shop = data.settings.shopName
        val milkSummary = data.milkSummaries.find { it.customer.name.equals(name, true) } ?: data.milkSummaries.firstOrNull()
        val creditCust = data.creditCustomers.find { it.name.equals(name, true) } ?: data.creditCustomers.firstOrNull()
        val latestTx = data.transactions.firstOrNull()

        val displayName = name.ifBlank {
            when (template) {
                WhatsAppTemplateType.MILK_DAILY_CONFIRM,
                WhatsAppTemplateType.MILK_MONTHLY_BILL,
                WhatsAppTemplateType.MILK_PAYMENT_CONFIRM -> milkSummary?.customer?.name ?: "Customer"
                WhatsAppTemplateType.CREDIT_PURCHASE_CONFIRM,
                WhatsAppTemplateType.CREDIT_PAYMENT_CONFIRM,
                WhatsAppTemplateType.CREDIT_REMINDER,
                WhatsAppTemplateType.CREDIT_MONTHLY_STATEMENT -> creditCust?.name ?: "Customer"
                WhatsAppTemplateType.RETAIL_RECEIPT -> "Valued Customer"
            }
        }
        val effectivePhone = phone.ifBlank {
            when (template) {
                WhatsAppTemplateType.MILK_DAILY_CONFIRM,
                WhatsAppTemplateType.MILK_MONTHLY_BILL,
                WhatsAppTemplateType.MILK_PAYMENT_CONFIRM -> milkSummary?.customer?.phone ?: ""
                WhatsAppTemplateType.CREDIT_PURCHASE_CONFIRM,
                WhatsAppTemplateType.CREDIT_PAYMENT_CONFIRM,
                WhatsAppTemplateType.CREDIT_REMINDER,
                WhatsAppTemplateType.CREDIT_MONTHLY_STATEMENT -> creditCust?.phone ?: ""
                WhatsAppTemplateType.RETAIL_RECEIPT -> ""
            }
        }
        recipientName = displayName
        recipientPhone = effectivePhone

        messageBody = when (template) {
            WhatsAppTemplateType.RETAIL_RECEIPT -> buildString {
                appendLine("*$shop - Digital Receipt*")
                appendLine("Namaste $displayName!")
                if (latestTx != null) {
                    appendLine("Bill ${latestTx.invoiceNumber}: ${latestTx.itemsSummary}")
                    appendLine("Total: ${FormatUtils.formatInrExact(latestTx.grandTotal)} (${latestTx.paymentMethod.label})")
                }
                append("Thank you for visiting $shop!")
            }
            WhatsAppTemplateType.MILK_DAILY_CONFIRM -> {
                val card = milkSummary?.customer?.cardNumber ?: "NDF-CARD-01"
                val lastMilk = milkSummary?.purchases?.firstOrNull()
                "Namaste $displayName! Your daily milk entry ($card) of ${lastMilk?.let { "${FormatUtils.formatQty(it.quantity)} x ${it.productName} (${FormatUtils.formatInrExact(it.totalAmount)})" } ?: "2L Fresh Milk"} has been recorded at $shop."
            }
            WhatsAppTemplateType.MILK_MONTHLY_BILL -> {
                val billed = milkSummary?.monthlyBilled ?: 0.0
                val paid = milkSummary?.monthlyPaid ?: 0.0
                val pending = milkSummary?.pendingBalance ?: 0.0
                "Namaste $displayName (${milkSummary?.customer?.cardNumber ?: ""}), your Milk Card statement for ${FormatUtils.currentMonthKey()} at $shop:\nBilled: ${FormatUtils.formatInrExact(billed)}\nPaid: ${FormatUtils.formatInrExact(paid)}\nPending Due: ${FormatUtils.formatInrExact(pending)}"
            }
            WhatsAppTemplateType.MILK_PAYMENT_CONFIRM -> {
                val pending = milkSummary?.pendingBalance ?: 0.0
                "Thank you $displayName! Milk card payment received at $shop. Remaining monthly milk balance: ${FormatUtils.formatInrExact(pending)}."
            }
            WhatsAppTemplateType.CREDIT_PURCHASE_CONFIRM -> {
                val bal = creditCust?.currentBalance ?: 0.0
                "Namaste $displayName! Your new retail credit (Udhar) purchase has been recorded at $shop. Updated total Udhar balance: ${FormatUtils.formatInrExact(bal)}."
            }
            WhatsAppTemplateType.CREDIT_PAYMENT_CONFIRM -> {
                val bal = creditCust?.currentBalance ?: 0.0
                "Thank you $displayName! We have received your Udhar payment at $shop. Current remaining balance: ${FormatUtils.formatInrExact(bal)}."
            }
            WhatsAppTemplateType.CREDIT_REMINDER -> {
                val bal = creditCust?.currentBalance ?: 0.0
                "Gentle reminder from $shop: Namaste $displayName, your pending Udhar balance is ${FormatUtils.formatInrExact(bal)}. Pay via Cash or UPI (${data.settings.upiId}). Thank you!"
            }
            WhatsAppTemplateType.CREDIT_MONTHLY_STATEMENT -> {
                val totalPur = creditCust?.totalCreditPurchases ?: 0.0
                val totalPaid = creditCust?.totalPaid ?: 0.0
                val bal = creditCust?.currentBalance ?: 0.0
                "*$shop - Monthly Udhar Statement*\nCustomer: $displayName\nTotal Credit Purchases: ${FormatUtils.formatInrExact(totalPur)}\nTotal Paid: ${FormatUtils.formatInrExact(totalPaid)}\nCurrent Balance Due: ${FormatUtils.formatInrExact(bal)}"
            }
        }
    }

    LaunchedEffect(Unit) {
        if (messageBody.isEmpty()) {
            populateTemplate(selectedTemplate, "", "")
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = activeTab) {
            Tab(selected = activeTab == 0, onClick = { activeTab = 0 }, text = { Text("Compose & Templates") })
            Tab(selected = activeTab == 1, onClick = { activeTab = 1 }, text = { Text("Message Log (${data.whatsAppLogs.size})") })
        }

        if (activeTab == 0) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Surface(
                        color = ext.infoContainer,
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Info, contentDescription = null, tint = ext.info)
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text("Mode: ${data.settings.whatsappMode}", style = MaterialTheme.typography.titleSmall, color = ext.onInfoContainer)
                                Text(
                                    "Opens WhatsApp (wa.me) or Android Share Sheet manually. No live WhatsApp Business Cloud API key configured.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ext.onInfoContainer
                                )
                            }
                        }
                    }
                }

                item {
                    Text("1. Select Message Template (8 Ready Templates)", style = MaterialTheme.typography.titleSmall)
                    Spacer(Modifier.height(6.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(WhatsAppTemplateType.entries) { tpl ->
                            FilterChip(
                                selected = selectedTemplate == tpl,
                                onClick = {
                                    selectedTemplate = tpl
                                    populateTemplate(tpl, "", "")
                                },
                                label = { Text(tpl.label) }
                            )
                        }
                    }
                }

                item {
                    Text("2. Quick Pick Customer", style = MaterialTheme.typography.titleSmall)
                    Spacer(Modifier.height(6.dp))
                    val quickRecipients = (data.creditCustomers.map { it.name to it.phone } +
                        data.milkCustomers.map { it.name to it.phone }).distinctBy { it.first }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(quickRecipients) { (name, phone) ->
                            FilterChip(
                                selected = recipientName == name,
                                onClick = { populateTemplate(selectedTemplate, name, phone) },
                                label = { Text(name) }
                            )
                        }
                    }
                }

                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = recipientName,
                            onValueChange = { recipientName = it },
                            label = { Text("Recipient Name") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = recipientPhone,
                            onValueChange = { recipientPhone = it },
                            label = { Text("Phone Number") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                item {
                    OutlinedTextField(
                        value = messageBody,
                        onValueChange = { messageBody = it },
                        label = { Text("WhatsApp Message Preview") },
                        minLines = 5,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("whatsapp_message_input")
                    )
                }

                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = {
                                clipboard.setText(AnnotatedString(messageBody))
                                onShowMessage("Message copied to clipboard")
                            },
                            modifier = Modifier.weight(1f).height(50.dp)
                        ) {
                            Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Copy Text")
                        }
                        Button(
                            onClick = {
                                onLogWhatsApp(selectedTemplate, recipientName.ifBlank { "Customer" }, recipientPhone, messageBody)
                                FormatUtils.openWhatsApp(context, recipientPhone, messageBody)
                            },
                            enabled = messageBody.isNotBlank(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.secondary,
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .weight(1.3f)
                                .height(50.dp)
                                .testTag("whatsapp_send_button")
                        ) {
                            Icon(Icons.Rounded.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Share on WhatsApp")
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
                if (data.whatsAppLogs.isEmpty()) {
                    item {
                        EmptyStateCard(
                            icon = Icons.Rounded.Chat,
                            title = "No WhatsApp messages logged",
                            subtitle = "Messages shared via POS, Milk Accounts, Credit, or Templates appear here."
                        )
                    }
                } else {
                    items(data.whatsAppLogs, key = { it.id }) { log ->
                        SaaSCard(modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Text(log.recipientName, style = MaterialTheme.typography.titleSmall)
                                    StatusPill(
                                        text = log.templateType.label,
                                        color = ext.success,
                                        containerColor = ext.successContainer
                                    )
                                }
                                Text(log.messageBody, style = MaterialTheme.typography.bodySmall)
                                Text(
                                    "${log.recipientPhone.ifBlank { "Manual Share" }} • ${FormatUtils.formatDateTime(log.timestamp)} • ${log.mode}",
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
}
