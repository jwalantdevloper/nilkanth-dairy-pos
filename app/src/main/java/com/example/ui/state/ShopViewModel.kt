package com.example.ui.state

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.Room
import com.example.data.local.AppDatabase
import com.example.data.local.CreditCustomerEntity
import com.example.data.local.CreditPaymentEntity
import com.example.data.local.ExpenseEntity
import com.example.data.local.MilkCustomerEntity
import com.example.data.local.MilkPaymentEntity
import com.example.data.local.MilkPurchaseEntity
import com.example.data.local.PosTransactionEntity
import com.example.data.local.PosTransactionItemEntity
import com.example.data.local.ProductEntity
import com.example.data.local.ShopSettingsEntity
import com.example.data.local.StaffMemberEntity
import com.example.data.local.StockMovementEntity
import com.example.data.local.WhatsAppLogEntity
import com.example.data.model.CreditInvoiceStatus
import com.example.data.model.ExpenseCategory
import com.example.data.model.MilkAccountStatus
import com.example.data.model.PaymentMethod
import com.example.data.model.ProductCategory
import com.example.data.model.StockMovementType
import com.example.data.model.UserRole
import com.example.data.model.WhatsAppTemplateType
import com.example.data.repository.CartItem
import com.example.data.repository.CheckoutResult
import com.example.data.repository.ShopRepository
import com.example.util.FormatUtils
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Calendar

enum class AppModule(val route: String, val label: String, val ownerOnly: Boolean = false) {
    DASHBOARD("dashboard", "Dashboard"),
    POS("pos", "POS Billing"),
    MILK("milk", "Milk Accounts"),
    CREDIT("credit", "Retail Credit"),
    PRODUCTS("products", "Products"),
    INVENTORY("inventory", "Inventory"),
    EXPENSES("expenses", "Expenses", ownerOnly = true),
    WHATSAPP("whatsapp", "WhatsApp"),
    REPORTS("reports", "Reports & Analytics", ownerOnly = true),
    SETTINGS("settings", "Staff & Settings", ownerOnly = true)
}

data class DailyChartPoint(
    val dayLabel: String,
    val retailSales: Double,
    val milkSales: Double
) {
    val total: Double get() = retailSales + milkSales
}

data class MilkCustomerSummary(
    val customer: MilkCustomerEntity,
    val monthlyLitres: Double,
    val monthlyBilled: Double,
    val monthlyPaid: Double,
    val pendingBalance: Double,
    val purchases: List<MilkPurchaseEntity>,
    val payments: List<MilkPaymentEntity>
)

data class DashboardMetrics(
    val todayRetailSales: Double = 0.0,
    val todayMilkSales: Double = 0.0,
    val todayTotalSales: Double = 0.0,
    val todayExpenses: Double = 0.0,
    val estimatedProfitToday: Double = 0.0,
    val totalProducts: Int = 0,
    val lowStockCount: Int = 0,
    val registeredMilkCustomers: Int = 0,
    val pendingMilkPaymentsTotal: Double = 0.0,
    val todayTransactionsCount: Int = 0,
    val monthlyMilkBilledTotal: Double = 0.0,
    val monthlyMilkCollectedTotal: Double = 0.0,
    val totalOutstandingCredit: Double = 0.0,
    val monthlyCreditGiven: Double = 0.0,
    val monthlyCreditCollected: Double = 0.0,
    val creditPendingCustomersCount: Int = 0,
    val unpaidAndPartialInvoicesCount: Int = 0,
    val weeklyChart: List<DailyChartPoint> = emptyList()
)

data class ShopDataState(
    val isLoaded: Boolean = false,
    val settings: ShopSettingsEntity = ShopSettingsEntity(),
    val staff: List<StaffMemberEntity> = emptyList(),
    val products: List<ProductEntity> = emptyList(),
    val stockMovements: List<StockMovementEntity> = emptyList(),
    val transactions: List<PosTransactionEntity> = emptyList(),
    val transactionItems: List<PosTransactionItemEntity> = emptyList(),
    val milkCustomers: List<MilkCustomerEntity> = emptyList(),
    val milkPurchases: List<MilkPurchaseEntity> = emptyList(),
    val milkPayments: List<MilkPaymentEntity> = emptyList(),
    val milkSummaries: List<MilkCustomerSummary> = emptyList(),
    val creditCustomers: List<CreditCustomerEntity> = emptyList(),
    val creditPayments: List<CreditPaymentEntity> = emptyList(),
    val expenses: List<ExpenseEntity> = emptyList(),
    val whatsAppLogs: List<WhatsAppLogEntity> = emptyList(),
    val metrics: DashboardMetrics = DashboardMetrics()
)

data class PosCartState(
    val items: List<CartItem> = emptyList(),
    val discountText: String = "",
    val paymentMethod: PaymentMethod = PaymentMethod.CASH,
    val selectedCreditCustomerId: String? = null,
    val initialPartialPaidText: String = "",
    val lastReceipt: PosTransactionEntity? = null
) {
    val subtotal: Double get() = items.sumOf { it.lineTotal }
    val discount: Double get() = (discountText.toDoubleOrNull() ?: 0.0).coerceIn(0.0, subtotal)
    val grandTotal: Double get() = (subtotal - discount).coerceAtLeast(0.0)
    val itemCount: Double get() = items.sumOf { it.quantity }
}

class ShopViewModel(application: Application) : AndroidViewModel(application) {

    private val db: AppDatabase = Room.databaseBuilder(
        application,
        AppDatabase::class.java,
        "nilkanth_dairy_shop.db"
    ).fallbackToDestructiveMigration().build()

    private val repository = ShopRepository(db)

    private val _currentUser = MutableStateFlow<StaffMemberEntity?>(null)
    val currentUser: StateFlow<StaffMemberEntity?> = _currentUser.asStateFlow()

    private val _authError = MutableStateFlow<String?>(null)
    val authError: StateFlow<String?> = _authError.asStateFlow()

    private val _cartState = MutableStateFlow(PosCartState())
    val cartState: StateFlow<PosCartState> = _cartState.asStateFlow()

    private val _uiMessage = MutableSharedFlow<String>()
    val uiMessage = _uiMessage.asSharedFlow()

    private val coreFlow = combine(
        repository.settingsFlow,
        repository.staffFlow,
        repository.productsFlow,
        repository.stockMovementsFlow,
        repository.transactionsFlow
    ) { settings, staff, products, movements, txs ->
        CoreBundle(settings, staff, products, movements, txs)
    }

    private val milkFlow = combine(
        repository.milkCustomersFlow,
        repository.milkPurchasesFlow,
        repository.milkPaymentsFlow
    ) { customers, purchases, payments ->
        Triple(customers, purchases, payments)
    }

    private val financeFlow = combine(
        repository.transactionItemsFlow,
        repository.creditCustomersFlow,
        repository.creditPaymentsFlow,
        repository.expensesFlow,
        repository.whatsAppLogsFlow
    ) { txItems, creditCustomers, creditPayments, expenses, waLogs ->
        FinanceBundle(txItems, creditCustomers, creditPayments, expenses, waLogs)
    }

    val dataState: StateFlow<ShopDataState> = combine(
        coreFlow,
        milkFlow,
        financeFlow
    ) { core, milk, finance ->
        buildDataState(core, milk.first, milk.second, milk.third, finance)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ShopDataState()
    )

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    private data class CoreBundle(
        val settings: ShopSettingsEntity,
        val staff: List<StaffMemberEntity>,
        val products: List<ProductEntity>,
        val movements: List<StockMovementEntity>,
        val txs: List<PosTransactionEntity>
    )

    private data class FinanceBundle(
        val txItems: List<PosTransactionItemEntity>,
        val creditCustomers: List<CreditCustomerEntity>,
        val creditPayments: List<CreditPaymentEntity>,
        val expenses: List<ExpenseEntity>,
        val waLogs: List<WhatsAppLogEntity>
    )

    private fun buildDataState(
        core: CoreBundle,
        milkCustomers: List<MilkCustomerEntity>,
        milkPurchases: List<MilkPurchaseEntity>,
        milkPayments: List<MilkPaymentEntity>,
        finance: FinanceBundle
    ): ShopDataState {
        val todayStart = FormatUtils.startOfTodayMillis()
        val monthStart = FormatUtils.startOfMonthMillis()
        val currentMonthKey = FormatUtils.currentMonthKey()

        val todayTxs = core.txs.filter { it.timestamp >= todayStart }
        val todayMilkPurchases = milkPurchases.filter { it.timestamp >= todayStart }
        val todayRetailSales = todayTxs.sumOf { it.grandTotal }
        val todayMilkSales = todayMilkPurchases.sumOf { it.totalAmount }
        val todayTotalSales = todayRetailSales + todayMilkSales
        val todayExpenses = finance.expenses.filter { it.timestamp >= todayStart }.sumOf { it.amount }

        // Profit estimation: retail gross margin (or 18% fallback if historical item rows missing) + 15% dairy margin - today's expenses
        val todayTxIds = todayTxs.map { it.id }.toSet()
        val todayItems = finance.txItems.filter { it.transactionId in todayTxIds }
        val retailGrossMargin = if (todayItems.isNotEmpty()) {
            todayItems.sumOf { (it.unitPrice - it.purchasePrice) * it.quantity }
        } else {
            todayRetailSales * 0.18
        }
        val milkGrossMargin = todayMilkSales * 0.14
        val estimatedProfitToday = retailGrossMargin + milkGrossMargin - todayExpenses

        val lowStockCount = core.products.count { it.stockQuantity <= it.lowStockThreshold }

        val milkSummaries = milkCustomers.map { customer ->
            val custPurchases = milkPurchases.filter { it.customerId == customer.id && it.monthKey == currentMonthKey }
            val custPayments = milkPayments.filter { it.customerId == customer.id && it.monthKey == currentMonthKey }
            val billed = custPurchases.sumOf { it.totalAmount }
            val paid = custPayments.sumOf { it.amount }
            MilkCustomerSummary(
                customer = customer,
                monthlyLitres = custPurchases.sumOf { it.quantity },
                monthlyBilled = billed,
                monthlyPaid = paid,
                pendingBalance = (billed - paid).coerceAtLeast(0.0),
                purchases = milkPurchases.filter { it.customerId == customer.id },
                payments = milkPayments.filter { it.customerId == customer.id }
            )
        }

        val monthlyMilkBilled = milkSummaries.sumOf { it.monthlyBilled }
        val monthlyMilkCollected = milkSummaries.sumOf { it.monthlyPaid }
        val pendingMilkTotal = milkSummaries.sumOf { it.pendingBalance }

        val totalOutstandingCredit = finance.creditCustomers.sumOf { it.currentBalance }
        val monthlyCreditGiven = core.txs
            .filter { it.timestamp >= monthStart && it.paymentMethod == PaymentMethod.CREDIT }
            .sumOf { it.grandTotal - it.amountPaid }
        val monthlyCreditCollected = finance.creditPayments
            .filter { it.timestamp >= monthStart }
            .sumOf { it.amount }
        val pendingCreditCustomers = finance.creditCustomers.count { it.currentBalance > 0.01 }
        val unpaidOrPartialInvoices = core.txs.count {
            it.paymentMethod == PaymentMethod.CREDIT &&
                (it.creditStatus == CreditInvoiceStatus.UNPAID || it.creditStatus == CreditInvoiceStatus.PARTIALLY_PAID)
        }

        // Weekly chart (last 7 days)
        val cal = Calendar.getInstance()
        val weeklyChart = (6 downTo 0).map { daysAgo ->
            cal.timeInMillis = todayStart
            cal.add(Calendar.DAY_OF_YEAR, -daysAgo)
            val dayStart = cal.timeInMillis
            val dayEnd = dayStart + 86_400_000L
            val rSales = core.txs.filter { it.timestamp in dayStart until dayEnd }.sumOf { it.grandTotal }
            val mSales = milkPurchases.filter { it.timestamp in dayStart until dayEnd }.sumOf { it.totalAmount }
            DailyChartPoint(
                dayLabel = FormatUtils.formatShortDay(dayStart),
                retailSales = rSales,
                milkSales = mSales
            )
        }

        return ShopDataState(
            isLoaded = true,
            settings = core.settings,
            staff = core.staff,
            products = core.products,
            stockMovements = core.movements,
            transactions = core.txs,
            transactionItems = finance.txItems,
            milkCustomers = milkCustomers,
            milkPurchases = milkPurchases,
            milkPayments = milkPayments,
            milkSummaries = milkSummaries,
            creditCustomers = finance.creditCustomers,
            creditPayments = finance.creditPayments,
            expenses = finance.expenses,
            whatsAppLogs = finance.waLogs,
            metrics = DashboardMetrics(
                todayRetailSales = todayRetailSales,
                todayMilkSales = todayMilkSales,
                todayTotalSales = todayTotalSales,
                todayExpenses = todayExpenses,
                estimatedProfitToday = estimatedProfitToday,
                totalProducts = core.products.size,
                lowStockCount = lowStockCount,
                registeredMilkCustomers = milkCustomers.size,
                pendingMilkPaymentsTotal = pendingMilkTotal,
                todayTransactionsCount = todayTxs.size + todayMilkPurchases.size,
                monthlyMilkBilledTotal = monthlyMilkBilled,
                monthlyMilkCollectedTotal = monthlyMilkCollected,
                totalOutstandingCredit = totalOutstandingCredit,
                monthlyCreditGiven = monthlyCreditGiven,
                monthlyCreditCollected = monthlyCreditCollected,
                creditPendingCustomersCount = pendingCreditCustomers,
                unpaidAndPartialInvoicesCount = unpaidOrPartialInvoices,
                weeklyChart = weeklyChart
            )
        )
    }

    // --- Auth ---
    fun login(email: String, password: String) {
        viewModelScope.launch {
            _authError.value = null
            val res = repository.authenticate(email, password)
            res.onSuccess { staff ->
                _currentUser.value = staff
            }.onFailure { err ->
                _authError.value = err.message ?: "Login failed"
            }
        }
    }

    fun clearAuthError() {
        _authError.value = null
    }

    fun logout() {
        _currentUser.value = null
        _cartState.value = PosCartState()
    }

    // --- POS Cart Actions ---
    fun addToCart(product: ProductEntity) {
        if (product.stockQuantity <= 0.0) {
            emitMessage("${product.name} is out of stock!")
            return
        }
        _cartState.update { state ->
            val existing = state.items.find { it.product.id == product.id }
            val updated = if (existing != null) {
                if (existing.quantity + 1.0 > product.stockQuantity) {
                    emitMessage("Max available stock (${FormatUtils.formatQty(product.stockQuantity)}) reached for ${product.name}")
                    state.items
                } else {
                    state.items.map {
                        if (it.product.id == product.id) it.copy(quantity = it.quantity + 1.0) else it
                    }
                }
            } else {
                state.items + CartItem(product, 1.0)
            }
            state.copy(items = updated)
        }
    }

    fun updateCartQuantity(productId: String, delta: Double) {
        _cartState.update { state ->
            val updated = state.items.mapNotNull { item ->
                if (item.product.id != productId) return@mapNotNull item
                val next = item.quantity + delta
                when {
                    next <= 0.0 -> null
                    next > item.product.stockQuantity -> {
                        emitMessage("Only ${FormatUtils.formatQty(item.product.stockQuantity)} in stock")
                        item
                    }
                    else -> item.copy(quantity = next)
                }
            }
            state.copy(items = updated)
        }
    }

    fun removeFromCart(productId: String) {
        _cartState.update { it.copy(items = it.items.filterNot { item -> item.product.id == productId }) }
    }

    fun clearCart() {
        _cartState.value = PosCartState()
    }

    fun setDiscount(text: String) {
        _cartState.update { it.copy(discountText = text) }
    }

    fun setPaymentMethod(method: PaymentMethod) {
        _cartState.update { it.copy(paymentMethod = method) }
    }

    fun selectCreditCustomer(customerId: String?) {
        _cartState.update { it.copy(selectedCreditCustomerId = customerId) }
    }

    fun setInitialPartialPaid(text: String) {
        _cartState.update { it.copy(initialPartialPaidText = text) }
    }

    fun dismissLastReceipt() {
        _cartState.update { it.copy(lastReceipt = null) }
    }

    fun completeCheckout() {
        val user = _currentUser.value ?: return
        val cart = _cartState.value
        val partialPaid = cart.initialPartialPaidText.toDoubleOrNull() ?: 0.0
        viewModelScope.launch {
            when (val result = repository.completePosSale(
                cartItems = cart.items,
                discount = cart.discount,
                paymentMethod = cart.paymentMethod,
                creditCustomerId = cart.selectedCreditCustomerId,
                initialPartialPayment = partialPaid,
                cashier = user
            )) {
                is CheckoutResult.Success -> {
                    _cartState.value = PosCartState(lastReceipt = result.transaction)
                    emitMessage("Bill ${result.transaction.invoiceNumber} completed!")
                }
                is CheckoutResult.Error -> {
                    emitMessage(result.message)
                }
            }
        }
    }

    // --- Milk Account Actions ---
    fun saveMilkCustomer(
        id: String?,
        name: String,
        phone: String,
        cardNumber: String,
        address: String,
        status: MilkAccountStatus
    ) {
        viewModelScope.launch {
            repository.addOrUpdateMilkCustomer(id, name, phone, cardNumber, address, status)
            emitMessage("Milk card account saved for $name")
        }
    }

    fun recordDailyMilk(customer: MilkCustomerEntity, product: ProductEntity, quantity: Double) {
        val user = _currentUser.value ?: return
        viewModelScope.launch {
            repository.recordDailyMilkPurchase(customer, product, quantity, user.name)
                .onSuccess { emitMessage("Recorded ${FormatUtils.formatQty(quantity)} x ${product.name} for ${customer.name}") }
                .onFailure { emitMessage(it.message ?: "Failed to record milk purchase") }
        }
    }

    fun collectMilkPayment(
        customer: MilkCustomerEntity,
        amount: Double,
        pendingAmount: Double,
        method: String,
        notes: String
    ) {
        val user = _currentUser.value ?: return
        viewModelScope.launch {
            repository.collectMilkPayment(customer, amount, pendingAmount, method, notes, user.name)
                .onSuccess { emitMessage("Collected ${FormatUtils.formatInrExact(amount)} from ${customer.name}") }
                .onFailure { emitMessage(it.message ?: "Payment failed") }
        }
    }

    // --- Retail Credit (Udhar) Actions ---
    fun saveCreditCustomer(
        id: String?,
        name: String,
        phone: String,
        address: String,
        creditLimit: Double?,
        isCreditEnabled: Boolean,
        selectInPos: Boolean = false
    ) {
        viewModelScope.launch {
            val saved = repository.addOrUpdateCreditCustomer(id, name, phone, address, creditLimit, isCreditEnabled)
            if (selectInPos) {
                _cartState.update { it.copy(selectedCreditCustomerId = saved.id) }
            }
            emitMessage("Credit account saved for ${saved.name}")
        }
    }

    fun toggleCreditEnabled(customer: CreditCustomerEntity) {
        viewModelScope.launch {
            repository.toggleCustomerCreditEnabled(customer)
            val status = if (!customer.isCreditEnabled) "enabled" else "disabled"
            emitMessage("Credit $status for ${customer.name}")
        }
    }

    fun collectCreditPayment(customer: CreditCustomerEntity, amount: Double, method: String, notes: String) {
        val user = _currentUser.value ?: return
        viewModelScope.launch {
            repository.collectCreditPayment(customer, amount, method, notes, user.name)
                .onSuccess { emitMessage("Payment ${FormatUtils.formatInrExact(amount)} received from ${customer.name}") }
                .onFailure { emitMessage(it.message ?: "Unable to record payment") }
        }
    }

    // --- Product & Inventory Actions ---
    fun saveProduct(
        id: String?,
        name: String,
        category: ProductCategory,
        sellingPrice: Double,
        purchasePrice: Double,
        stockQuantity: Double,
        unit: String,
        sku: String,
        lowStockThreshold: Double,
        supplierName: String
    ) {
        val user = _currentUser.value ?: return
        viewModelScope.launch {
            repository.upsertProduct(
                id, name, category, sellingPrice, purchasePrice,
                stockQuantity, unit, sku, lowStockThreshold, supplierName, user.name
            )
            emitMessage("Product \"$name\" saved")
        }
    }

    fun deleteProduct(id: String) {
        viewModelScope.launch {
            repository.deleteProduct(id)
            emitMessage("Product removed")
        }
    }

    fun recordStockAdjustment(
        product: ProductEntity,
        type: StockMovementType,
        quantity: Double,
        supplierName: String,
        notes: String
    ) {
        val user = _currentUser.value ?: return
        viewModelScope.launch {
            repository.recordStockMovement(product, type, quantity, supplierName, notes, user.name)
                .onSuccess { emitMessage("Updated stock for ${product.name}") }
                .onFailure { emitMessage(it.message ?: "Stock update failed") }
        }
    }

    // --- Expenses ---
    fun addExpense(category: ExpenseCategory, amount: Double, paymentMethod: String, vendorName: String, notes: String) {
        val user = _currentUser.value ?: return
        viewModelScope.launch {
            repository.addExpense(category, amount, paymentMethod, vendorName, notes, user.name)
            emitMessage("Expense ${FormatUtils.formatInrExact(amount)} recorded")
        }
    }

    fun deleteExpense(id: String) {
        viewModelScope.launch {
            repository.deleteExpense(id)
            emitMessage("Expense deleted")
        }
    }

    // --- WhatsApp ---
    fun logWhatsAppShare(
        templateType: WhatsAppTemplateType,
        recipientName: String,
        recipientPhone: String,
        messageBody: String
    ) {
        val mode = dataState.value.settings.whatsappMode
        viewModelScope.launch {
            repository.logWhatsAppMessage(templateType, recipientName, recipientPhone, messageBody, mode)
            emitMessage("WhatsApp message logged for $recipientName")
        }
    }

    // --- Settings & Staff ---
    fun toggleDarkMode() {
        viewModelScope.launch { repository.toggleDarkMode() }
    }

    fun updateShopSettings(settings: ShopSettingsEntity) {
        viewModelScope.launch {
            repository.updateSettings(settings)
            emitMessage("Shop settings updated")
        }
    }

    fun saveStaffMember(
        id: String?,
        name: String,
        email: String,
        password: String,
        role: UserRole,
        phone: String,
        isActive: Boolean
    ) {
        viewModelScope.launch {
            repository.upsertStaff(id, name, email, password, role, phone, isActive)
            emitMessage("Staff account saved for $name")
        }
    }

    fun toggleStaffActive(staff: StaffMemberEntity) {
        if (staff.id == _currentUser.value?.id) {
            emitMessage("You cannot deactivate the currently logged-in account.")
            return
        }
        viewModelScope.launch {
            repository.toggleStaffActive(staff)
            emitMessage("Updated status for ${staff.name}")
        }
    }

    fun emitMessage(message: String) {
        viewModelScope.launch { _uiMessage.emit(message) }
    }
}
