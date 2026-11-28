package com.example.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import com.example.data.model.CreditInvoiceStatus
import com.example.data.model.ExpenseCategory
import com.example.data.model.MilkAccountStatus
import com.example.data.model.PaymentMethod
import com.example.data.model.ProductCategory
import com.example.data.model.StockMovementType
import com.example.data.model.UserRole
import com.example.data.model.WhatsAppTemplateType

class EnumConverters {
    @TypeConverter fun fromUserRole(v: UserRole): String = v.name
    @TypeConverter fun toUserRole(v: String): UserRole = UserRole.valueOf(v)

    @TypeConverter fun fromProductCategory(v: ProductCategory): String = v.name
    @TypeConverter fun toProductCategory(v: String): ProductCategory = ProductCategory.valueOf(v)

    @TypeConverter fun fromPaymentMethod(v: PaymentMethod): String = v.name
    @TypeConverter fun toPaymentMethod(v: String): PaymentMethod = PaymentMethod.valueOf(v)

    @TypeConverter fun fromMilkStatus(v: MilkAccountStatus): String = v.name
    @TypeConverter fun toMilkStatus(v: String): MilkAccountStatus = MilkAccountStatus.valueOf(v)

    @TypeConverter fun fromCreditInvoiceStatus(v: CreditInvoiceStatus): String = v.name
    @TypeConverter fun toCreditInvoiceStatus(v: String): CreditInvoiceStatus = CreditInvoiceStatus.valueOf(v)

    @TypeConverter fun fromStockMovementType(v: StockMovementType): String = v.name
    @TypeConverter fun toStockMovementType(v: String): StockMovementType = StockMovementType.valueOf(v)

    @TypeConverter fun fromExpenseCategory(v: ExpenseCategory): String = v.name
    @TypeConverter fun toExpenseCategory(v: String): ExpenseCategory = ExpenseCategory.valueOf(v)

    @TypeConverter fun fromWhatsAppTemplate(v: WhatsAppTemplateType): String = v.name
    @TypeConverter fun toWhatsAppTemplate(v: String): WhatsAppTemplateType = WhatsAppTemplateType.valueOf(v)
}

@Database(
    entities = [
        StaffMemberEntity::class,
        ShopSettingsEntity::class,
        ProductEntity::class,
        StockMovementEntity::class,
        PosTransactionEntity::class,
        PosTransactionItemEntity::class,
        MilkCustomerEntity::class,
        MilkPurchaseEntity::class,
        MilkPaymentEntity::class,
        CreditCustomerEntity::class,
        CreditPaymentEntity::class,
        ExpenseEntity::class,
        WhatsAppLogEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(EnumConverters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun staffDao(): StaffDao
    abstract fun shopSettingsDao(): ShopSettingsDao
    abstract fun productDao(): ProductDao
    abstract fun stockMovementDao(): StockMovementDao
    abstract fun posTransactionDao(): PosTransactionDao
    abstract fun milkAccountDao(): MilkAccountDao
    abstract fun creditAccountDao(): CreditAccountDao
    abstract fun expenseDao(): ExpenseDao
    abstract fun whatsAppLogDao(): WhatsAppLogDao
}
