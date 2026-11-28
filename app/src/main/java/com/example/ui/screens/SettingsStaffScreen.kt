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
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Switch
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.ShopSettingsEntity
import com.example.data.local.StaffMemberEntity
import com.example.data.model.UserRole
import com.example.ui.components.SaaSCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.state.ShopDataState
import com.example.ui.theme.LocalExtendedColors

@Composable
fun SettingsStaffScreen(
    data: ShopDataState,
    currentUser: StaffMemberEntity,
    onUpdateSettings: (ShopSettingsEntity) -> Unit,
    onToggleDarkMode: () -> Unit,
    onSaveStaff: (String?, String, String, String, UserRole, String, Boolean) -> Unit,
    onToggleStaffActive: (StaffMemberEntity) -> Unit
) {
    var shopName by remember(data.settings) { mutableStateOf(data.settings.shopName) }
    var branchName by remember(data.settings) { mutableStateOf(data.settings.branchName) }
    var address by remember(data.settings) { mutableStateOf(data.settings.address) }
    var phone by remember(data.settings) { mutableStateOf(data.settings.phone) }
    var gstin by remember(data.settings) { mutableStateOf(data.settings.gstin) }
    var upiId by remember(data.settings) { mutableStateOf(data.settings.upiId) }
    var whatsappMode by remember(data.settings) { mutableStateOf(data.settings.whatsappMode) }

    var showStaffDialog by remember { mutableStateOf(false) }
    var editingStaff by remember { mutableStateOf<StaffMemberEntity?>(null) }
    val ext = LocalExtendedColors.current

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SectionHeader(title = "Shop Profile & Billing Info")
            Spacer(Modifier.height(6.dp))
            SaaSCard(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = shopName, onValueChange = { shopName = it }, label = { Text("Shop Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = branchName, onValueChange = { branchName = it }, label = { Text("Branch Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("Shop Address") }, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone") }, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = gstin, onValueChange = { gstin = it }, label = { Text("GSTIN") }, singleLine = true, modifier = Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = upiId, onValueChange = { upiId = it }, label = { Text("UPI ID for QR") }, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = whatsappMode, onValueChange = { whatsappMode = it }, label = { Text("WhatsApp Mode") }, singleLine = true, modifier = Modifier.weight(1f))
                    }
                    Button(
                        onClick = {
                            onUpdateSettings(
                                data.settings.copy(
                                    shopName = shopName,
                                    branchName = branchName,
                                    address = address,
                                    phone = phone,
                                    gstin = gstin,
                                    upiId = upiId,
                                    whatsappMode = whatsappMode
                                )
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary, contentColor = Color.White),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Save Shop Details")
                    }
                }
            }
        }

        item {
            SectionHeader(title = "Controls & Appearance")
            Spacer(Modifier.height(6.dp))
            SaaSCard(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text("Allow Employee Credit (Udhar) Approvals", style = MaterialTheme.typography.titleSmall)
                            Text(
                                "When off, only Owner can complete Credit sales in POS",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = data.settings.allowEmployeeCreditApproval,
                            onCheckedChange = { checked ->
                                onUpdateSettings(data.settings.copy(allowEmployeeCreditApproval = checked))
                            },
                            modifier = Modifier.testTag("settings_employee_credit_switch")
                        )
                    }

                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text("Dark Theme", style = MaterialTheme.typography.titleSmall)
                            Text("Switch between clean light cards and dark mode", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(
                            checked = data.settings.isDarkMode,
                            onCheckedChange = { onToggleDarkMode() },
                            modifier = Modifier.testTag("settings_dark_mode_switch")
                        )
                    }
                }
            }
        }

        item {
            SectionHeader(
                title = "Staff & Cashier Accounts (${data.staff.size})",
                trailing = {
                    OutlinedButton(
                        onClick = {
                            editingStaff = null
                            showStaffDialog = true
                        },
                        modifier = Modifier.testTag("settings_add_staff_btn")
                    ) {
                        Icon(Icons.Rounded.PersonAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Add Staff")
                    }
                }
            )
        }

        items(data.staff, key = { it.id }) { member ->
            SaaSCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(member.name, style = MaterialTheme.typography.titleSmall)
                            StatusPill(
                                text = member.role.label,
                                color = if (member.role == UserRole.OWNER) MaterialTheme.colorScheme.primary else ext.info,
                                containerColor = if (member.role == UserRole.OWNER) MaterialTheme.colorScheme.primaryContainer else ext.infoContainer
                            )
                        }
                        Text("${member.email} • ${member.phone}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = {
                            editingStaff = member
                            showStaffDialog = true
                        }) {
                            Icon(Icons.Rounded.Edit, contentDescription = "Edit staff")
                        }
                        Switch(
                            checked = member.isActive,
                            enabled = member.id != currentUser.id,
                            onCheckedChange = { onToggleStaffActive(member) }
                        )
                    }
                }
            }
        }
    }

    if (showStaffDialog) {
        StaffFormDialog(
            existing = editingStaff,
            onDismiss = { showStaffDialog = false },
            onSave = { id, name, email, pass, role, phoneStr, active ->
                onSaveStaff(id, name, email, pass, role, phoneStr, active)
                showStaffDialog = false
            }
        )
    }
}

@Composable
private fun StaffFormDialog(
    existing: StaffMemberEntity?,
    onDismiss: () -> Unit,
    onSave: (String?, String, String, String, UserRole, String, Boolean) -> Unit
) {
    var name by remember { mutableStateOf(existing?.name ?: "") }
    var email by remember { mutableStateOf(existing?.email ?: "") }
    var password by remember { mutableStateOf(existing?.password ?: "staff123") }
    var phone by remember { mutableStateOf(existing?.phone ?: "") }
    var role by remember { mutableStateOf(existing?.role ?: UserRole.EMPLOYEE) }
    var active by remember { mutableStateOf(existing?.isActive ?: true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (existing == null) "Add Staff Account" else "Edit Staff Account") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Full Name *") }, singleLine = true)
                OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email *") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email))
                OutlinedTextField(value = password, onValueChange = { password = it }, label = { Text("Password *") }, singleLine = true)
                OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone))
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    UserRole.entries.forEachIndexed { idx, r ->
                        SegmentedButton(
                            selected = role == r,
                            onClick = { role = r },
                            shape = SegmentedButtonDefaults.itemShape(idx, UserRole.entries.size)
                        ) { Text(if (r == UserRole.OWNER) "Owner" else "Cashier") }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(existing?.id, name, email, password, role, phone, active) },
                enabled = name.isNotBlank() && email.isNotBlank() && password.isNotBlank()
            ) { Text("Save Staff") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
