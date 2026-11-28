package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface StaffDao {
    @Query("SELECT * FROM staff_members ORDER BY createdAt ASC")
    fun observeAll(): Flow<List<StaffMemberEntity>>

    @Query("SELECT * FROM staff_members WHERE LOWER(email) = LOWER(:email) LIMIT 1")
    suspend fun findByEmail(email: String): StaffMemberEntity?

    @Query("SELECT COUNT(*) FROM staff_members")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<StaffMemberEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: StaffMemberEntity)
}

@Dao
interface ShopSettingsDao {
    @Query("SELECT * FROM shop_settings WHERE id = 1 LIMIT 1")
    fun observe(): Flow<ShopSettingsEntity?>

    @Query("SELECT * FROM shop_settings WHERE id = 1 LIMIT 1")
    suspend fun get(): ShopSettingsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(settings: ShopSettingsEntity)
}

@Dao
interface ProductDao {
    @Query("SELECT * FROM products ORDER BY category ASC, name ASC")
    fun observeAll(): Flow<List<ProductEntity>>

    @Query("SELECT * FROM products WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): ProductEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<ProductEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: ProductEntity)

    @Delete
    suspend fun delete(item: ProductEntity)

    @Query("DELETE FROM products WHERE id = :id")
    suspend fun deleteById(id: String)
}

@Dao
interface StockMovementDao {
    @Query("SELECT * FROM stock_movements ORDER BY timestamp DESC")
    fun observeAll(): Flow<List<StockMovementEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: StockMovementEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<StockMovementEntity>)
}

@Dao
interface PosTransactionDao {
    @Query("SELECT * FROM pos_transactions ORDER BY timestamp DESC")
    fun observeAll(): Flow<List<PosTransactionEntity>>

    @Query("SELECT * FROM pos_transaction_items ORDER BY id ASC")
    fun observeAllItems(): Flow<List<PosTransactionItemEntity>>

    @Query("SELECT * FROM pos_transactions WHERE creditCustomerId = :customerId ORDER BY timestamp DESC")
    fun observeByCreditCustomer(customerId: String): Flow<List<PosTransactionEntity>>

    @Query("SELECT * FROM pos_transactions WHERE creditCustomerId = :customerId AND remainingCredit > 0 ORDER BY timestamp ASC")
    suspend fun getUnpaidForCustomer(customerId: String): List<PosTransactionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(tx: PosTransactionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransactions(txs: List<PosTransactionEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItems(items: List<PosTransactionItemEntity>)

    @Update
    suspend fun updateTransaction(tx: PosTransactionEntity)
}

@Dao
interface MilkAccountDao {
    @Query("SELECT * FROM milk_customers ORDER BY cardNumber ASC")
    fun observeCustomers(): Flow<List<MilkCustomerEntity>>

    @Query("SELECT * FROM milk_purchases ORDER BY timestamp DESC")
    fun observePurchases(): Flow<List<MilkPurchaseEntity>>

    @Query("SELECT * FROM milk_payments ORDER BY timestamp DESC")
    fun observePayments(): Flow<List<MilkPaymentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomers(items: List<MilkCustomerEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCustomer(item: MilkCustomerEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPurchases(items: List<MilkPurchaseEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPurchase(item: MilkPurchaseEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPayments(items: List<MilkPaymentEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPayment(item: MilkPaymentEntity)
}

@Dao
interface CreditAccountDao {
    @Query("SELECT * FROM credit_customers ORDER BY currentBalance DESC, name ASC")
    fun observeCustomers(): Flow<List<CreditCustomerEntity>>

    @Query("SELECT * FROM credit_customers WHERE id = :id LIMIT 1")
    suspend fun getCustomer(id: String): CreditCustomerEntity?

    @Query("SELECT * FROM credit_payments ORDER BY timestamp DESC")
    fun observePayments(): Flow<List<CreditPaymentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomers(items: List<CreditCustomerEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCustomer(item: CreditCustomerEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPayments(items: List<CreditPaymentEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPayment(item: CreditPaymentEntity)
}

@Dao
interface ExpenseDao {
    @Query("SELECT * FROM expenses ORDER BY timestamp DESC")
    fun observeAll(): Flow<List<ExpenseEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<ExpenseEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: ExpenseEntity)

    @Query("DELETE FROM expenses WHERE id = :id")
    suspend fun deleteById(id: String)
}

@Dao
interface WhatsAppLogDao {
    @Query("SELECT * FROM whatsapp_logs ORDER BY timestamp DESC")
    fun observeAll(): Flow<List<WhatsAppLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<WhatsAppLogEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: WhatsAppLogEntity)
}
