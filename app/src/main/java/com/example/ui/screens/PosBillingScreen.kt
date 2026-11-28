package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.CreditCustomerEntity
import com.example.data.local.PosTransactionEntity
import com.example.data.local.ProductEntity
import com.example.data.local.StaffMemberEntity
import com.example.data.model.PaymentMethod
import com.example.data.model.ProductCategory
import com.example.data.model.UserRole
import com.example.data.model.WhatsAppTemplateType
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ProductCategoryAvatar
import com.example.ui.components.SaaSCard
import com.example.ui.components.StatusPill
import com.example.ui.components.UpiQrCodeView
import com.example.ui.state.PosCartState
import com.example.ui.state.ShopDataState
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalExtendedColors
import com.example.util.FormatUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PosBillingScreen(
    data: ShopDataState,
    cart: PosCartState,
    currentUser: StaffMemberEntity,
    onAddToCart: (ProductEntity) -> Unit,
    onUpdateQty: (String, Double) -> Unit,
    onRemoveItem: (String) -> Unit,
    onClearCart: () -> Unit,
    onDiscountChange: (String) -> Unit,
    onPaymentMethodChange: (PaymentMethod) -> Unit,
    onSelectCreditCustomer: (String?) -> Unit,
    onPartialPaidChange: (String) -> Unit,
    onCreateInlineCreditCustomer: (String, String, String, Double?) -> Unit,
    onCompleteCheckout: () -> Unit,
    onDismissReceipt: () -> Unit,
    onLogWhatsApp: (WhatsAppTemplateType, String, String, String) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<ProductCategory?>(null) }
    var showMobileCartSheet by remember { mutableStateOf(false) }
    var showNewCreditDialog by remember { mutableStateOf(false) }

    val filteredProducts = remember(data.products, searchQuery, selectedCategory) {
        data.products.filter { prod ->
            val matchesCat = selectedCategory == null || prod.category == selectedCategory
            val q = searchQuery.trim()
            val matchesQuery = q.isEmpty() ||
                prod.name.contains(q, ignoreCase = true) ||
                prod.sku.contains(q, ignoreCase = true)
            matchesCat && matchesQuery
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWide = maxWidth >= 860.dp

        if (isWide) {
            Row(modifier = Modifier.fillMaxSize()) {
                Column(
                    modifier = Modifier
                        .weight(1.35f)
                        .fillMaxHeight()
                ) {
                    PosCatalogPane(
                        searchQuery = searchQuery,
                        onSearchChange = { searchQuery = it },
                        selectedCategory = selectedCategory,
                        onCategorySelect = { selectedCategory = it },
                        products = filteredProducts,
                        cart = cart,
                        onAddToCart = onAddToCart
                    )
                }
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    tonalElevation = 1.dp,
                    border = BorderStroke(1.dp, LocalExtendedColors.current.cardBorder)
                ) {
                    PosCartCheckoutPane(
                        data = data,
                        cart = cart,
                        currentUser = currentUser,
                        onUpdateQty = onUpdateQty,
                        onRemoveItem = onRemoveItem,
                        onClearCart = onClearCart,
                        onDiscountChange = onDiscountChange,
                        onPaymentMethodChange = onPaymentMethodChange,
                        onSelectCreditCustomer = onSelectCreditCustomer,
                        onPartialPaidChange = onPartialPaidChange,
                        onOpenNewCustomer = { showNewCreditDialog = true },
                        onCheckout = onCompleteCheckout
                    )
                }
            }
        } else {
            Box(modifier = Modifier.fillMaxSize()) {
                PosCatalogPane(
                    searchQuery = searchQuery,
                    onSearchChange = { searchQuery = it },
                    selectedCategory = selectedCategory,
                    onCategorySelect = { selectedCategory = it },
                    products = filteredProducts,
                    cart = cart,
                    onAddToCart = onAddToCart,
                    bottomExtraPadding = if (cart.items.isNotEmpty()) 88.dp else 16.dp
                )

                if (cart.items.isNotEmpty()) {
                    Surface(
                        onClick = { showMobileCartSheet = true },
                        color = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        shape = MaterialTheme.shapes.large,
                        shadowElevation = 6.dp,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .padding(16.dp)
                            .height(58.dp)
                            .testTag("pos_open_cart_bar")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 18.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.ShoppingCart, contentDescription = null)
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    text = "${FormatUtils.formatQty(cart.itemCount)} items in cart",
                                    style = MaterialTheme.typography.titleSmall
                                )
                            }
                            Text(
                                text = "Checkout • ${FormatUtils.formatInrExact(cart.grandTotal)}",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontFamily = JetBrainsMonoFamily,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }
                }
            }

            if (showMobileCartSheet) {
                ModalBottomSheet(
                    onDismissRequest = { showMobileCartSheet = false },
                    sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
                ) {
                    PosCartCheckoutPane(
                        data = data,
                        cart = cart,
                        currentUser = currentUser,
                        onUpdateQty = onUpdateQty,
                        onRemoveItem = onRemoveItem,
                        onClearCart = {
                            onClearCart()
                            showMobileCartSheet = false
                        },
                        onDiscountChange = onDiscountChange,
                        onPaymentMethodChange = onPaymentMethodChange,
                        onSelectCreditCustomer = onSelectCreditCustomer,
                        onPartialPaidChange = onPartialPaidChange,
                        onOpenNewCustomer = { showNewCreditDialog = true },
                        onCheckout = {
                            onCompleteCheckout()
                            showMobileCartSheet = false
                        }
                    )
                }
            }
        }
    }

    if (showNewCreditDialog) {
        InlineNewCreditCustomerDialog(
            onDismiss = { showNewCreditDialog = false },
            onSave = { name, phone, address, limit ->
                onCreateInlineCreditCustomer(name, phone, address, limit)
                showNewCreditDialog = false
            }
        )
    }

    cart.lastReceipt?.let { receipt ->
        PosReceiptDialog(
            tx = receipt,
            shopName = data.settings.shopName,
            shopPhone = data.settings.phone,
            creditCustomer = data.creditCustomers.find { it.id == receipt.creditCustomerId },
            onDismiss = onDismissReceipt,
            onLogWhatsApp = onLogWhatsApp
        )
    }
}

@Composable
private fun PosCatalogPane(
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    selectedCategory: ProductCategory?,
    onCategorySelect: (ProductCategory?) -> Unit,
    products: List<ProductEntity>,
    cart: PosCartState,
    onAddToCart: (ProductEntity) -> Unit,
    bottomExtraPadding: androidx.compose.ui.unit.Dp = 16.dp
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                placeholder = { Text("Search milk, Balaji, Maggi, SKU...") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchChange("") }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("pos_search_input")
            )
            Spacer(Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = selectedCategory == null,
                        onClick = { onCategorySelect(null) },
                        label = { Text("All") }
                    )
                }
                items(ProductCategory.entries) { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { onCategorySelect(if (selectedCategory == cat) null else cat) },
                        label = { Text(cat.shortLabel) }
                    )
                }
            }
        }

        if (products.isEmpty()) {
            Box(modifier = Modifier.padding(16.dp)) {
                EmptyStateCard(
                    icon = Icons.Rounded.Search,
                    title = "No matching products",
                    subtitle = "Try clearing filters or add a new product in Products."
                )
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 168.dp),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = bottomExtraPadding),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(products, key = { it.id }) { prod ->
                    val inCartQty = cart.items.find { it.product.id == prod.id }?.quantity ?: 0.0
                    val ext = LocalExtendedColors.current
                    val outOfStock = prod.stockQuantity <= 0.0
                    SaaSCard(
                        onClick = if (!outOfStock) { { onAddToCart(prod) } } else null,
                        modifier = Modifier.testTag("pos_product_${prod.id}")
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                ProductCategoryAvatar(category = prod.category, size = 38.dp)
                                if (inCartQty > 0) {
                                    StatusPill(
                                        text = "${FormatUtils.formatQty(inCartQty)} in cart",
                                        color = ext.success,
                                        containerColor = ext.successContainer
                                    )
                                } else if (outOfStock) {
                                    StatusPill(
                                        text = "Out",
                                        color = MaterialTheme.colorScheme.error,
                                        containerColor = MaterialTheme.colorScheme.errorContainer
                                    )
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = prod.name,
                                style = MaterialTheme.typography.titleSmall,
                                maxLines = 2,
                                minLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${prod.unit} • Stock ${FormatUtils.formatQty(prod.stockQuantity)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (prod.stockQuantity <= prod.lowStockThreshold) ext.warning else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                            Spacer(Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = FormatUtils.formatInr(prod.sellingPrice),
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontFamily = JetBrainsMonoFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Surface(
                                    color = if (outOfStock) MaterialTheme.colorScheme.surfaceVariant else ext.successContainer,
                                    shape = MaterialTheme.shapes.small
                                ) {
                                    Icon(
                                        Icons.Rounded.Add,
                                        contentDescription = "Add ${prod.name}",
                                        tint = if (outOfStock) MaterialTheme.colorScheme.onSurfaceVariant else ext.success,
                                        modifier = Modifier.padding(6.dp).size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PosCartCheckoutPane(
    data: ShopDataState,
    cart: PosCartState,
    currentUser: StaffMemberEntity,
    onUpdateQty: (String, Double) -> Unit,
    onRemoveItem: (String) -> Unit,
    onClearCart: () -> Unit,
    onDiscountChange: (String) -> Unit,
    onPaymentMethodChange: (PaymentMethod) -> Unit,
    onSelectCreditCustomer: (String?) -> Unit,
    onPartialPaidChange: (String) -> Unit,
    onOpenNewCustomer: () -> Unit,
    onCheckout: () -> Unit
) {
    val ext = LocalExtendedColors.current
    var creditSearch by remember { mutableStateOf("") }
    val selectedCreditCust = data.creditCustomers.find { it.id == cart.selectedCreditCustomerId }
    val partialPaid = (cart.initialPartialPaidText.toDoubleOrNull() ?: 0.0).coerceIn(0.0, cart.grandTotal)
    val remainingCredit = (cart.grandTotal - partialPaid).coerceAtLeast(0.0)

    val employeeBlocked = cart.paymentMethod == PaymentMethod.CREDIT &&
        currentUser.role == UserRole.EMPLOYEE &&
        !data.settings.allowEmployeeCreditApproval

    val creditDisabledBlocked = cart.paymentMethod == PaymentMethod.CREDIT &&
        selectedCreditCust != null && !selectedCreditCust.isCreditEnabled

    val limitExceeded = cart.paymentMethod == PaymentMethod.CREDIT &&
        selectedCreditCust?.creditLimit != null &&
        (selectedCreditCust.currentBalance + remainingCredit) > selectedCreditCust.creditLimit + 0.001

    val canCheckout = cart.items.isNotEmpty() && !employeeBlocked && !creditDisabledBlocked && !limitExceeded &&
        (cart.paymentMethod != PaymentMethod.CREDIT || selectedCreditCust != null)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Current Bill (${FormatUtils.formatQty(cart.itemCount)})", style = MaterialTheme.typography.titleLarge)
            if (cart.items.isNotEmpty()) {
                TextButton(onClick = onClearCart) {
                    Text("Clear", color = MaterialTheme.colorScheme.error)
                }
            }
        }

        if (cart.items.isEmpty()) {
            EmptyStateCard(
                icon = Icons.Rounded.ShoppingCart,
                title = "Cart is empty",
                subtitle = "Tap any product from the catalog to start billing."
            )
        } else {
            cart.items.forEach { item ->
                SaaSCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.product.name, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(
                                text = "${FormatUtils.formatInr(item.product.sellingPrice)} / ${item.product.unit}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { onUpdateQty(item.product.id, -1.0) },
                                modifier = Modifier.size(40.dp)
                            ) {
                                Icon(Icons.Rounded.Remove, contentDescription = "Decrease quantity")
                            }
                            Text(
                                text = FormatUtils.formatQty(item.quantity),
                                style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFamily),
                                modifier = Modifier.padding(horizontal = 4.dp)
                            )
                            IconButton(
                                onClick = { onUpdateQty(item.product.id, 1.0) },
                                modifier = Modifier.size(40.dp)
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = "Increase quantity")
                            }
                            IconButton(
                                onClick = { onRemoveItem(item.product.id) },
                                modifier = Modifier.size(40.dp)
                            ) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Remove item", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                        Text(
                            text = FormatUtils.formatInr(item.lineTotal),
                            style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFamily),
                            modifier = Modifier.width(68.dp),
                            maxLines = 1
                        )
                    }
                }
            }
        }

        OutlinedTextField(
            value = cart.discountText,
            onValueChange = onDiscountChange,
            label = { Text("Discount (₹)") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.fillMaxWidth()
        )

        SaaSCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Subtotal", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(FormatUtils.formatInrExact(cart.subtotal), style = MaterialTheme.typography.bodyMedium.copy(fontFamily = JetBrainsMonoFamily))
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Discount", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("- ${FormatUtils.formatInrExact(cart.discount)}", style = MaterialTheme.typography.bodyMedium.copy(fontFamily = JetBrainsMonoFamily), color = ext.success)
                }
                HorizontalDivider()
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Grand Total", style = MaterialTheme.typography.titleMedium)
                    Text(
                        FormatUtils.formatInrExact(cart.grandTotal),
                        style = MaterialTheme.typography.titleLarge.copy(fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        Text("Payment Method", style = MaterialTheme.typography.titleSmall)
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            PaymentMethod.entries.forEachIndexed { idx, method ->
                SegmentedButton(
                    selected = cart.paymentMethod == method,
                    onClick = { onPaymentMethodChange(method) },
                    shape = SegmentedButtonDefaults.itemShape(idx, PaymentMethod.entries.size),
                    modifier = Modifier.testTag("pos_pay_${method.name.lowercase()}")
                ) {
                    Text(if (method == PaymentMethod.CREDIT) "Credit" else method.label, maxLines = 1)
                }
            }
        }

        if (cart.paymentMethod == PaymentMethod.UPI && cart.grandTotal > 0) {
            SaaSCard(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    UpiQrCodeView(
                        upiId = data.settings.upiId,
                        payeeName = data.settings.shopName,
                        amount = cart.grandTotal
                    )
                }
            }
        }

        if (cart.paymentMethod == PaymentMethod.CREDIT) {
            if (employeeBlocked) {
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "Owner has disabled employee credit (Udhar) approvals in Settings.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Select Credit Customer", style = MaterialTheme.typography.titleSmall)
                TextButton(onClick = onOpenNewCustomer) {
                    Icon(Icons.Rounded.PersonAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("New Customer")
                }
            }

            OutlinedTextField(
                value = creditSearch,
                onValueChange = { creditSearch = it },
                placeholder = { Text("Search Udhar customer by name or phone...") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            val matchingCredit = data.creditCustomers.filter {
                creditSearch.isBlank() || it.name.contains(creditSearch, true) || it.phone.contains(creditSearch, true)
            }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(matchingCredit, key = { it.id }) { cust ->
                    FilterChip(
                        selected = cust.id == cart.selectedCreditCustomerId,
                        onClick = { onSelectCreditCustomer(cust.id) },
                        label = { Text("${cust.name} (${FormatUtils.formatInr(cust.currentBalance)})") }
                    )
                }
            }

            if (selectedCreditCust != null) {
                val available = selectedCreditCust.creditLimit?.let { (it - selectedCreditCust.currentBalance).coerceAtLeast(0.0) }
                SaaSCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(selectedCreditCust.name, style = MaterialTheme.typography.titleSmall)
                            StatusPill(
                                text = if (selectedCreditCust.isCreditEnabled) "Credit Active" else "Disabled",
                                color = if (selectedCreditCust.isCreditEnabled) ext.success else MaterialTheme.colorScheme.error,
                                containerColor = if (selectedCreditCust.isCreditEnabled) ext.successContainer else MaterialTheme.colorScheme.errorContainer
                            )
                        }
                        Text(
                            text = "Current Due: ${FormatUtils.formatInrExact(selectedCreditCust.currentBalance)}" +
                                (available?.let { " • Available Limit: ${FormatUtils.formatInrExact(it)}" } ?: " • Unlimited"),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                OutlinedTextField(
                    value = cart.initialPartialPaidText,
                    onValueChange = onPartialPaidChange,
                    label = { Text("Initial Partial Payment Received (₹, optional)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )

                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Remaining Added to Udhar:", style = MaterialTheme.typography.bodyMedium)
                    Text(
                        FormatUtils.formatInrExact(remainingCredit),
                        style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.error
                    )
                }

                if (creditDisabledBlocked) {
                    Text(
                        "Credit is disabled for ${selectedCreditCust.name}. Enable it in Retail Credit first.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                } else if (limitExceeded) {
                    Text(
                        "Purchase exceeds ${selectedCreditCust.name}'s credit limit! Collect a higher partial payment or increase limit.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }

        Button(
            onClick = onCheckout,
            enabled = canCheckout,
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.secondary,
                contentColor = Color.White
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("pos_complete_sale_button")
        ) {
            Icon(Icons.Rounded.CheckCircle, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Complete Sale • ${FormatUtils.formatInrExact(cart.grandTotal)}")
        }
    }
}

@Composable
private fun InlineNewCreditCustomerDialog(
    onDismiss: () -> Unit,
    onSave: (String, String, String, Double?) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var limitText by remember { mutableStateOf("3000") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Register Credit Customer") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Full Name *") }, singleLine = true)
                OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone Number *") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone))
                OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("Address (optional)") }, singleLine = true)
                OutlinedTextField(value = limitText, onValueChange = { limitText = it }, label = { Text("Credit Limit ₹ (blank = no limit)") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(name, phone, address, limitText.toDoubleOrNull()) },
                enabled = name.isNotBlank() && phone.isNotBlank()
            ) { Text("Save & Select") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun PosReceiptDialog(
    tx: PosTransactionEntity,
    shopName: String,
    shopPhone: String,
    creditCustomer: CreditCustomerEntity?,
    onDismiss: () -> Unit,
    onLogWhatsApp: (WhatsAppTemplateType, String, String, String) -> Unit
) {
    val context = LocalContext.current
    val receiptText = buildString {
        appendLine("*$shopName*")
        appendLine("Tel: $shopPhone")
        appendLine("Invoice: ${tx.invoiceNumber}")
        appendLine("Date: ${FormatUtils.formatDateTime(tx.timestamp)}")
        appendLine("Cashier: ${tx.cashierName}")
        appendLine("Items: ${tx.itemsSummary}")
        appendLine("Subtotal: ${FormatUtils.formatInrExact(tx.subtotal)}")
        if (tx.discount > 0) appendLine("Discount: -${FormatUtils.formatInrExact(tx.discount)}")
        appendLine("Grand Total: ${FormatUtils.formatInrExact(tx.grandTotal)}")
        appendLine("Payment: ${tx.paymentMethod.label}")
        appendLine("Paid: ${FormatUtils.formatInrExact(tx.amountPaid)}")
        if (tx.remainingCredit > 0) {
            appendLine("Remaining Credit Due: ${FormatUtils.formatInrExact(tx.remainingCredit)}")
        }
        appendLine("Thank you for shopping with us!")
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = LocalExtendedColors.current.success)
                Spacer(Modifier.width(8.dp))
                Text("Digital Receipt")
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(tx.invoiceNumber, style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFamily))
                Text(FormatUtils.formatDateTime(tx.timestamp), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                HorizontalDivider()
                Text(tx.itemsSummary, style = MaterialTheme.typography.bodyMedium)
                HorizontalDivider()
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Grand Total")
                    Text(FormatUtils.formatInrExact(tx.grandTotal), style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.Bold))
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Amount Paid (${tx.paymentMethod.label})")
                    Text(FormatUtils.formatInrExact(tx.amountPaid), style = MaterialTheme.typography.bodyMedium.copy(fontFamily = JetBrainsMonoFamily))
                }
                if (tx.remainingCredit > 0.01) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Credit Due (${tx.creditCustomerName ?: ""})", color = MaterialTheme.colorScheme.error)
                        Text(FormatUtils.formatInrExact(tx.remainingCredit), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFamily))
                    }
                }
            }
        },
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = {
                        FormatUtils.shareText(context, "Receipt ${tx.invoiceNumber}", receiptText)
                    }
                ) {
                    Icon(Icons.Rounded.Print, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Print/Share")
                }
                Button(
                    onClick = {
                        val name = creditCustomer?.name ?: "Walk-in Customer"
                        val phone = creditCustomer?.phone ?: ""
                        val type = if (tx.paymentMethod == PaymentMethod.CREDIT) WhatsAppTemplateType.CREDIT_PURCHASE_CONFIRM else WhatsAppTemplateType.RETAIL_RECEIPT
                        onLogWhatsApp(type, name, phone, receiptText)
                        FormatUtils.openWhatsApp(context, phone, receiptText)
                        onDismiss()
                    }
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("WhatsApp")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Done") }
        }
    )
}
