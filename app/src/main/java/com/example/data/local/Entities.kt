package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.data.model.CreditInvoiceStatus
import com.example.data.model.ExpenseCategory
import com.example.data.model.MilkAccountStatus
import com.example.data.model.PaymentMethod
import com.example.data.model.ProductCategory
import com.example.data.model.StockMovementType
import com.example.data.model.UserRole
import com.example.data.model.WhatsAppTemplateType

@Entity(tableName = "staff_members")
data class StaffMemberEntity(
    @PrimaryKey val id: String,
    val name: String,
    val email: String,
    val password: String,
    val role: UserRole,
    val phone: String,
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "shop_settings")
data class ShopSettingsEntity(
    @PrimaryKey val id: Int = 1,
    val shopName: String = "Nilkanth Dairy Farm",
    val branchName: String = "Main Bazaar Branch",
    val address: String = "Shop 4, Patel Complex, Station Road, Anand, Gujarat 388001",
    val phone: String = "+91 98250 12345",
    val gstin: String = "24AABCN1234F1Z5",
    val upiId: String = "nilkanthdairy@upi",
    val whatsappMode: String = "Demo / Manual Share (wa.me)",
    val allowEmployeeCreditApproval: Boolean = true,
    val isDarkMode: Boolean = false
)

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey val id: String,
    val name: String,
    val category: ProductCategory,
    val sellingPrice: Double,
    val purchasePrice: Double,
    val stockQuantity: Double,
    val unit: String,
    val sku: String,
    val lowStockThreshold: Double,
    val supplierName: String,
    val imageKey: String = "",
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "stock_movements")
data class StockMovementEntity(
    @PrimaryKey val id: String,
    val productId: String,
    val productName: String,
    val type: StockMovementType,
    val quantityChange: Double,
    val previousStock: Double,
    val newStock: Double,
    val supplierName: String,
    val notes: String,
    val recordedBy: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "pos_transactions")
data class PosTransactionEntity(
    @PrimaryKey val id: String,
    val invoiceNumber: String,
    val timestamp: Long,
    val subtotal: Double,
    val discount: Double,
    val grandTotal: Double,
    val paymentMethod: PaymentMethod,
    val amountPaid: Double,
    val remainingCredit: Double,
    val creditCustomerId: String? = null,
    val creditCustomerName: String? = null,
    val cashierName: String,
    val itemsSummary: String,
    val creditStatus: CreditInvoiceStatus
)

@Entity(tableName = "pos_transaction_items")
data class PosTransactionItemEntity(
    @PrimaryKey val id: String,
    val transactionId: String,
    val productId: String,
    val productName: String,
    val category: ProductCategory,
    val unit: String,
    val quantity: Double,
    val unitPrice: Double,
    val purchasePrice: Double,
    val lineTotal: Double
)

@Entity(tableName = "milk_customers")
data class MilkCustomerEntity(
    @PrimaryKey val id: String,
    val cardNumber: String,
    val name: String,
    val phone: String,
    val address: String = "",
    val status: MilkAccountStatus = MilkAccountStatus.ACTIVE,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "milk_purchases")
data class MilkPurchaseEntity(
    @PrimaryKey val id: String,
    val customerId: String,
    val customerName: String,
    val cardNumber: String,
    val productId: String,
    val productName: String,
    val quantity: Double,
    val unit: String,
    val unitPrice: Double,
    val totalAmount: Double,
    val monthKey: String,
    val timestamp: Long = System.currentTimeMillis(),
    val recordedBy: String
)

@Entity(tableName = "milk_payments")
data class MilkPaymentEntity(
    @PrimaryKey val id: String,
    val customerId: String,
    val customerName: String,
    val monthKey: String,
    val amount: Double,
    val paymentMethod: String,
    val notes: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val recordedBy: String
)

@Entity(tableName = "credit_customers")
data class CreditCustomerEntity(
    @PrimaryKey val id: String,
    val name: String,
    val phone: String,
    val address: String = "",
    val creditLimit: Double? = null,
    val isCreditEnabled: Boolean = true,
    val totalCreditPurchases: Double = 0.0,
    val totalPaid: Double = 0.0,
    val currentBalance: Double = 0.0,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "credit_payments")
data class CreditPaymentEntity(
    @PrimaryKey val id: String,
    val customerId: String,
    val customerName: String,
    val invoiceNumber: String? = null,
    val amount: Double,
    val paymentMethod: String,
    val notes: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val recordedBy: String
)

@Entity(tableName = "expenses")
data class ExpenseEntity(
    @PrimaryKey val id: String,
    val category: ExpenseCategory,
    val amount: Double,
    val paymentMethod: String,
    val vendorName: String,
    val notes: String,
    val timestamp: Long = System.currentTimeMillis(),
    val recordedBy: String
)

@Entity(tableName = "whatsapp_logs")
data class WhatsAppLogEntity(
    @PrimaryKey val id: String,
    val templateType: WhatsAppTemplateType,
    val recipientName: String,
    val recipientPhone: String,
    val messageBody: String,
    val mode: String,
    val timestamp: Long = System.currentTimeMillis()
)
