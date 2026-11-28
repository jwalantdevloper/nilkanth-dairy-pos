package com.example.data.repository

import androidx.room.withTransaction
import com.example.data.local.*
import com.example.data.model.CreditInvoiceStatus
import com.example.data.model.ExpenseCategory
import com.example.data.model.MilkAccountStatus
import com.example.data.model.PaymentMethod
import com.example.data.model.ProductCategory
import com.example.data.model.StockMovementType
import com.example.data.model.UserRole
import com.example.data.model.WhatsAppTemplateType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

data class CartItem(
    val product: ProductEntity,
    val quantity: Double
) {
    val lineTotal: Double get() = product.sellingPrice * quantity
}

sealed class CheckoutResult {
    data class Success(val transaction: PosTransactionEntity) : CheckoutResult()
    data class Error(val message: String) : CheckoutResult()
}

class ShopRepository(private val db: AppDatabase) {

    val staffFlow: Flow<List<StaffMemberEntity>> = db.staffDao().observeAll()
    val settingsFlow: Flow<ShopSettingsEntity> = db.shopSettingsDao().observe().map { it ?: ShopSettingsEntity() }
    val productsFlow: Flow<List<ProductEntity>> = db.productDao().observeAll()
    val stockMovementsFlow: Flow<List<StockMovementEntity>> = db.stockMovementDao().observeAll()
    val transactionsFlow: Flow<List<PosTransactionEntity>> = db.posTransactionDao().observeAll()
    val transactionItemsFlow: Flow<List<PosTransactionItemEntity>> = db.posTransactionDao().observeAllItems()
    val milkCustomersFlow: Flow<List<MilkCustomerEntity>> = db.milkAccountDao().observeCustomers()
    val milkPurchasesFlow: Flow<List<MilkPurchaseEntity>> = db.milkAccountDao().observePurchases()
    val milkPaymentsFlow: Flow<List<MilkPaymentEntity>> = db.milkAccountDao().observePayments()
    val creditCustomersFlow: Flow<List<CreditCustomerEntity>> = db.creditAccountDao().observeCustomers()
    val creditPaymentsFlow: Flow<List<CreditPaymentEntity>> = db.creditAccountDao().observePayments()
    val expensesFlow: Flow<List<ExpenseEntity>> = db.expenseDao().observeAll()
    val whatsAppLogsFlow: Flow<List<WhatsAppLogEntity>> = db.whatsAppLogDao().observeAll()

    suspend fun ensureSeeded() {
        SeedData.populateIfEmpty(db)
    }

    suspend fun authenticate(email: String, password: String): Result<StaffMemberEntity> {
        val staff = db.staffDao().findByEmail(email.trim())
            ?: return Result.failure(IllegalArgumentException("No staff account found for $email"))
        if (!staff.isActive) {
            return Result.failure(IllegalStateException("This staff account is deactivated. Contact Owner."))
        }
        if (staff.password != password) {
            return Result.failure(IllegalArgumentException("Incorrect password. Please try again."))
        }
        return Result.success(staff)
    }

    // --- POS Billing ---
    suspend fun completePosSale(
        cartItems: List<CartItem>,
        discount: Double,
        paymentMethod: PaymentMethod,
        creditCustomerId: String?,
        initialPartialPayment: Double,
        cashier: StaffMemberEntity
    ): CheckoutResult {
        if (cartItems.isEmpty()) return CheckoutResult.Error("Cart is empty.")
        val subtotal = cartItems.sumOf { it.lineTotal }
        val safeDiscount = discount.coerceIn(0.0, subtotal)
        val grandTotal = (subtotal - safeDiscount).coerceAtLeast(0.0)

        val settings = db.shopSettingsDao().get() ?: ShopSettingsEntity()

        if (paymentMethod == PaymentMethod.CREDIT) {
            if (cashier.role == UserRole.EMPLOYEE && !settings.allowEmployeeCreditApproval) {
                return CheckoutResult.Error("Owner has restricted employee credit (Udhar) approvals.")
            }
            if (creditCustomerId.isNullOrBlank()) {
                return CheckoutResult.Error("Select or register a credit customer for Udhar billing.")
            }
            val customer = db.creditAccountDao().getCustomer(creditCustomerId)
                ?: return CheckoutResult.Error("Selected credit customer not found.")
            if (!customer.isCreditEnabled) {
                return CheckoutResult.Error("Credit is disabled for ${customer.name}. Ask Owner to enable.")
            }
            val paid = initialPartialPayment.coerceIn(0.0, grandTotal)
            val newCreditNeeded = grandTotal - paid
            val limit = customer.creditLimit
            if (limit != null && (customer.currentBalance + newCreditNeeded) > limit + 0.001) {
                val available = (limit - customer.currentBalance).coerceAtLeast(0.0)
                return CheckoutResult.Error(
                    "Credit limit exceeded for ${customer.name}! Available credit: ₹${formatAmount(available)}, needed: ₹${formatAmount(newCreditNeeded)}."
                )
            }
        }

        // Verify stock availability
        for (item in cartItems) {
            val latest = db.productDao().getById(item.product.id)
                ?: return CheckoutResult.Error("Product ${item.product.name} no longer exists.")
            if (latest.stockQuantity + 0.0001 < item.quantity) {
                return CheckoutResult.Error("Insufficient stock for ${latest.name} (Available: ${formatQty(latest.stockQuantity)} ${latest.unit}).")
            }
        }

        val txId = "tx_${UUID.randomUUID().toString().take(8)}"
        val invNum = "INV-${SimpleDateFormat("yyMMdd-HHmm", Locale.US).format(Date())}-${(10..99).random()}"
        val now = System.currentTimeMillis()

        val amountPaid: Double
        val remainingCredit: Double
        val creditStatus: CreditInvoiceStatus
        var creditCustomerName: String? = null

        if (paymentMethod == PaymentMethod.CREDIT) {
            val customer = db.creditAccountDao().getCustomer(creditCustomerId!!)!!
            creditCustomerName = customer.name
            amountPaid = initialPartialPayment.coerceIn(0.0, grandTotal)
            remainingCredit = (grandTotal - amountPaid).coerceAtLeast(0.0)
            creditStatus = when {
                remainingCredit <= 0.001 -> CreditInvoiceStatus.PAID
                amountPaid > 0.001 -> CreditInvoiceStatus.PARTIALLY_PAID
                else -> CreditInvoiceStatus.UNPAID
            }
        } else {
            amountPaid = grandTotal
            remainingCredit = 0.0
            creditStatus = CreditInvoiceStatus.PAID
        }

        val summary = cartItems.joinToString(", ") { "${it.product.name} x${formatQty(it.quantity)}" }
        val tx = PosTransactionEntity(
            id = txId,
            invoiceNumber = invNum,
            timestamp = now,
            subtotal = subtotal,
            discount = safeDiscount,
            grandTotal = grandTotal,
            paymentMethod = paymentMethod,
            amountPaid = amountPaid,
            remainingCredit = remainingCredit,
            creditCustomerId = creditCustomerId,
            creditCustomerName = creditCustomerName,
            cashierName = cashier.name,
            itemsSummary = summary,
            creditStatus = creditStatus
        )

        db.withTransaction {
            db.posTransactionDao().insertTransaction(tx)
            val txItems = cartItems.mapIndexed { idx, item ->
                PosTransactionItemEntity(
                    id = "${txId}_$idx",
                    transactionId = txId,
                    productId = item.product.id,
                    productName = item.product.name,
                    category = item.product.category,
                    unit = item.product.unit,
                    quantity = item.quantity,
                    unitPrice = item.product.sellingPrice,
                    purchasePrice = item.product.purchasePrice,
                    lineTotal = item.lineTotal
                )
            }
            db.posTransactionDao().insertItems(txItems)

            for (item in cartItems) {
                val latest = db.productDao().getById(item.product.id)!!
                val newStock = (latest.stockQuantity - item.quantity).coerceAtLeast(0.0)
                db.productDao().upsert(latest.copy(stockQuantity = newStock, updatedAt = now))
                db.stockMovementDao().insert(
                    StockMovementEntity(
                        id = "sm_${UUID.randomUUID().toString().take(8)}",
                        productId = latest.id,
                        productName = latest.name,
                        type = StockMovementType.SALE,
                        quantityChange = -item.quantity,
                        previousStock = latest.stockQuantity,
                        newStock = newStock,
                        supplierName = latest.supplierName,
                        notes = "POS $invNum",
                        recordedBy = cashier.name,
                        timestamp = now
                    )
                )
            }

            if (paymentMethod == PaymentMethod.CREDIT && creditCustomerId != null) {
                val cust = db.creditAccountDao().getCustomer(creditCustomerId)!!
                db.creditAccountDao().upsertCustomer(
                    cust.copy(
                        totalCreditPurchases = cust.totalCreditPurchases + grandTotal,
                        totalPaid = cust.totalPaid + amountPaid,
                        currentBalance = (cust.currentBalance + remainingCredit).coerceAtLeast(0.0)
                    )
                )
                if (amountPaid > 0.001) {
                    db.creditAccountDao().insertPayment(
                        CreditPaymentEntity(
                            id = "cp_${UUID.randomUUID().toString().take(8)}",
                            customerId = cust.id,
                            customerName = cust.name,
                            invoiceNumber = invNum,
                            amount = amountPaid,
                            paymentMethod = "Cash",
                            notes = "Initial partial payment on $invNum",
                            timestamp = now,
                            recordedBy = cashier.name
                        )
                    )
                }
            }
        }

        return CheckoutResult.Success(tx)
    }

    // --- Milk Accounts ---
    suspend fun addOrUpdateMilkCustomer(
        id: String?,
        name: String,
        phone: String,
        cardNumber: String,
        address: String,
        status: MilkAccountStatus
    ) {
        val customerId = id ?: "MC-${(1006..9999).random()}"
        db.milkAccountDao().upsertCustomer(
            MilkCustomerEntity(
                id = customerId,
                cardNumber = cardNumber.trim().uppercase(),
                name = name.trim(),
                phone = phone.trim(),
                address = address.trim(),
                status = status
            )
        )
    }

    suspend fun recordDailyMilkPurchase(
        customer: MilkCustomerEntity,
        product: ProductEntity,
        quantity: Double,
        recordedBy: String
    ): Result<MilkPurchaseEntity> {
        if (customer.status != MilkAccountStatus.ACTIVE) {
            return Result.failure(IllegalStateException("Account ${customer.name} is ${customer.status.label}. Reactivate to record milk."))
        }
        if (quantity <= 0.0) {
            return Result.failure(IllegalArgumentException("Quantity must be greater than 0."))
        }
        val now = System.currentTimeMillis()
        val monthKey = SimpleDateFormat("yyyy-MM", Locale.US).format(Date(now))
        val purchase = MilkPurchaseEntity(
            id = "mp_${UUID.randomUUID().toString().take(8)}",
            customerId = customer.id,
            customerName = customer.name,
            cardNumber = customer.cardNumber,
            productId = product.id,
            productName = product.name,
            quantity = quantity,
            unit = product.unit,
            unitPrice = product.sellingPrice,
            totalAmount = product.sellingPrice * quantity,
            monthKey = monthKey,
            timestamp = now,
            recordedBy = recordedBy
        )
        db.withTransaction {
            db.milkAccountDao().insertPurchase(purchase)
            val latest = db.productDao().getById(product.id)
            if (latest != null && latest.stockQuantity >= quantity) {
                val newStock = (latest.stockQuantity - quantity).coerceAtLeast(0.0)
                db.productDao().upsert(latest.copy(stockQuantity = newStock, updatedAt = now))
                db.stockMovementDao().insert(
                    StockMovementEntity(
                        id = "sm_${UUID.randomUUID().toString().take(8)}",
                        productId = latest.id,
                        productName = latest.name,
                        type = StockMovementType.SALE,
                        quantityChange = -quantity,
                        previousStock = latest.stockQuantity,
                        newStock = newStock,
                        supplierName = latest.supplierName,
                        notes = "Milk Card ${customer.cardNumber}",
                        recordedBy = recordedBy,
                        timestamp = now
                    )
                )
            }
        }
        return Result.success(purchase)
    }

    suspend fun collectMilkPayment(
        customer: MilkCustomerEntity,
        amount: Double,
        pendingAmount: Double,
        paymentMethod: String,
        notes: String,
        recordedBy: String
    ): Result<MilkPaymentEntity> {
        if (amount <= 0.0) return Result.failure(IllegalArgumentException("Amount must be greater than zero."))
        if (amount > pendingAmount + 0.01) {
            return Result.failure(IllegalArgumentException("Amount exceeds pending balance of ₹${formatAmount(pendingAmount)}."))
        }
        val now = System.currentTimeMillis()
        val monthKey = SimpleDateFormat("yyyy-MM", Locale.US).format(Date(now))
        val payment = MilkPaymentEntity(
            id = "mpy_${UUID.randomUUID().toString().take(8)}",
            customerId = customer.id,
            customerName = customer.name,
            monthKey = monthKey,
            amount = amount,
            paymentMethod = paymentMethod,
            notes = notes.trim(),
            timestamp = now,
            recordedBy = recordedBy
        )
        db.milkAccountDao().insertPayment(payment)
        return Result.success(payment)
    }

    // --- Retail Credit (Udhar) ---
    suspend fun addOrUpdateCreditCustomer(
        id: String?,
        name: String,
        phone: String,
        address: String,
        creditLimit: Double?,
        isCreditEnabled: Boolean
    ): CreditCustomerEntity {
        val existing = id?.let { db.creditAccountDao().getCustomer(it) }
        val entity = existing?.copy(
            name = name.trim(),
            phone = phone.trim(),
            address = address.trim(),
            creditLimit = creditLimit,
            isCreditEnabled = isCreditEnabled
        ) ?: CreditCustomerEntity(
            id = "RC-${(2006..9999).random()}",
            name = name.trim(),
            phone = phone.trim(),
            address = address.trim(),
            creditLimit = creditLimit,
            isCreditEnabled = isCreditEnabled
        )
        db.creditAccountDao().upsertCustomer(entity)
        return entity
    }

    suspend fun toggleCustomerCreditEnabled(customer: CreditCustomerEntity) {
        db.creditAccountDao().upsertCustomer(customer.copy(isCreditEnabled = !customer.isCreditEnabled))
    }

    suspend fun collectCreditPayment(
        customer: CreditCustomerEntity,
        amount: Double,
        paymentMethod: String,
        notes: String,
        recordedBy: String
    ): Result<CreditPaymentEntity> {
        if (amount <= 0.0) return Result.failure(IllegalArgumentException("Payment amount must be greater than 0."))
        if (amount > customer.currentBalance + 0.01) {
            return Result.failure(IllegalArgumentException("Payment cannot exceed outstanding balance of ₹${formatAmount(customer.currentBalance)}."))
        }

        val now = System.currentTimeMillis()
        val payment = CreditPaymentEntity(
            id = "cp_${UUID.randomUUID().toString().take(8)}",
            customerId = customer.id,
            customerName = customer.name,
            invoiceNumber = null,
            amount = amount,
            paymentMethod = paymentMethod,
            notes = notes.trim().ifEmpty { "Udhar payment collection" },
            timestamp = now,
            recordedBy = recordedBy
        )

        db.withTransaction {
            db.creditAccountDao().insertPayment(payment)
            val newBal = (customer.currentBalance - amount).coerceAtLeast(0.0)
            db.creditAccountDao().upsertCustomer(
                customer.copy(
                    totalPaid = customer.totalPaid + amount,
                    currentBalance = newBal
                )
            )

            // Allocate payment across unpaid/partially paid invoices FIFO
            var remainingToAllocate = amount
            val unpaidInvoices = db.posTransactionDao().getUnpaidForCustomer(customer.id)
            for (inv in unpaidInvoices) {
                if (remainingToAllocate <= 0.001) break
                val apply = minOf(remainingToAllocate, inv.remainingCredit)
                val newRem = (inv.remainingCredit - apply).coerceAtLeast(0.0)
                val newPaid = inv.amountPaid + apply
                val status = if (newRem <= 0.001) CreditInvoiceStatus.PAID else CreditInvoiceStatus.PARTIALLY_PAID
                db.posTransactionDao().updateTransaction(
                    inv.copy(
                        amountPaid = newPaid,
                        remainingCredit = newRem,
                        creditStatus = status
                    )
                )
                remainingToAllocate -= apply
            }
        }
        return Result.success(payment)
    }

    // --- Products & Inventory ---
    suspend fun upsertProduct(
        id: String?,
        name: String,
        category: ProductCategory,
        sellingPrice: Double,
        purchasePrice: Double,
        stockQuantity: Double,
        unit: String,
        sku: String,
        lowStockThreshold: Double,
        supplierName: String,
        recordedBy: String
    ) {
        val now = System.currentTimeMillis()
        val existing = id?.let { db.productDao().getById(it) }
        val pid = id ?: "p_${UUID.randomUUID().toString().take(8)}"
        val product = ProductEntity(
            id = pid,
            name = name.trim(),
            category = category,
            sellingPrice = sellingPrice,
            purchasePrice = purchasePrice,
            stockQuantity = stockQuantity,
            unit = unit.trim(),
            sku = sku.trim().uppercase(),
            lowStockThreshold = lowStockThreshold,
            supplierName = supplierName.trim(),
            imageKey = existing?.imageKey ?: category.name.lowercase(),
            updatedAt = now
        )
        db.withTransaction {
            db.productDao().upsert(product)
            if (existing == null && stockQuantity > 0) {
                db.stockMovementDao().insert(
                    StockMovementEntity(
                        id = "sm_${UUID.randomUUID().toString().take(8)}",
                        productId = pid,
                        productName = product.name,
                        type = StockMovementType.STOCK_IN,
                        quantityChange = stockQuantity,
                        previousStock = 0.0,
                        newStock = stockQuantity,
                        supplierName = product.supplierName,
                        notes = "Initial product stock",
                        recordedBy = recordedBy,
                        timestamp = now
                    )
                )
            }
        }
    }

    suspend fun deleteProduct(id: String) {
        db.productDao().deleteById(id)
    }

    suspend fun recordStockMovement(
        product: ProductEntity,
        type: StockMovementType,
        quantity: Double,
        supplierName: String,
        notes: String,
        recordedBy: String
    ): Result<Unit> {
        if (quantity <= 0 && type != StockMovementType.ADJUSTMENT) {
            return Result.failure(IllegalArgumentException("Quantity must be positive."))
        }
        val now = System.currentTimeMillis()
        val change = when (type) {
            StockMovementType.STOCK_IN -> quantity
            StockMovementType.STOCK_OUT, StockMovementType.SALE -> -quantity
            StockMovementType.ADJUSTMENT -> quantity - product.stockQuantity
        }
        val newStock = (product.stockQuantity + change).coerceAtLeast(0.0)
        db.withTransaction {
            db.productDao().upsert(product.copy(stockQuantity = newStock, supplierName = supplierName.ifBlank { product.supplierName }, updatedAt = now))
            db.stockMovementDao().insert(
                StockMovementEntity(
                    id = "sm_${UUID.randomUUID().toString().take(8)}",
                    productId = product.id,
                    productName = product.name,
                    type = type,
                    quantityChange = change,
                    previousStock = product.stockQuantity,
                    newStock = newStock,
                    supplierName = supplierName.ifBlank { product.supplierName },
                    notes = notes.trim().ifEmpty { type.label },
                    recordedBy = recordedBy,
                    timestamp = now
                )
            )
        }
        return Result.success(Unit)
    }

    // --- Expenses ---
    suspend fun addExpense(
        category: ExpenseCategory,
        amount: Double,
        paymentMethod: String,
        vendorName: String,
        notes: String,
        recordedBy: String
    ) {
        db.expenseDao().upsert(
            ExpenseEntity(
                id = "exp_${UUID.randomUUID().toString().take(8)}",
                category = category,
                amount = amount,
                paymentMethod = paymentMethod,
                vendorName = vendorName.trim(),
                notes = notes.trim(),
                timestamp = System.currentTimeMillis(),
                recordedBy = recordedBy
            )
        )
    }

    suspend fun deleteExpense(id: String) {
        db.expenseDao().deleteById(id)
    }

    // --- WhatsApp ---
    suspend fun logWhatsAppMessage(
        templateType: WhatsAppTemplateType,
        recipientName: String,
        recipientPhone: String,
        messageBody: String,
        mode: String
    ) {
        db.whatsAppLogDao().insert(
            WhatsAppLogEntity(
                id = "wa_${UUID.randomUUID().toString().take(8)}",
                templateType = templateType,
                recipientName = recipientName.trim(),
                recipientPhone = recipientPhone.trim(),
                messageBody = messageBody.trim(),
                mode = mode,
                timestamp = System.currentTimeMillis()
            )
        )
    }

    // --- Staff & Settings ---
    suspend fun updateSettings(settings: ShopSettingsEntity) {
        db.shopSettingsDao().upsert(settings)
    }

    suspend fun toggleDarkMode() {
        val current = db.shopSettingsDao().get() ?: ShopSettingsEntity()
        db.shopSettingsDao().upsert(current.copy(isDarkMode = !current.isDarkMode))
    }

    suspend fun upsertStaff(
        id: String?,
        name: String,
        email: String,
        password: String,
        role: UserRole,
        phone: String,
        isActive: Boolean
    ) {
        db.staffDao().upsert(
            StaffMemberEntity(
                id = id ?: "staff_${UUID.randomUUID().toString().take(8)}",
                name = name.trim(),
                email = email.trim(),
                password = password,
                role = role,
                phone = phone.trim(),
                isActive = isActive
            )
        )
    }

    suspend fun toggleStaffActive(staff: StaffMemberEntity) {
        db.staffDao().upsert(staff.copy(isActive = !staff.isActive))
    }

    companion object {
        fun formatAmount(amount: Double): String = String.format(Locale.US, "%.2f", amount)
        fun formatQty(qty: Double): String = if (qty % 1.0 == 0.0) qty.toInt().toString() else String.format(Locale.US, "%.1f", qty)
    }
}
