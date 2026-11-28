package com.example.data.local

import com.example.data.model.CreditInvoiceStatus
import com.example.data.model.ExpenseCategory
import com.example.data.model.MilkAccountStatus
import com.example.data.model.PaymentMethod
import com.example.data.model.ProductCategory
import com.example.data.model.StockMovementType
import com.example.data.model.UserRole
import com.example.data.model.WhatsAppTemplateType
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object SeedData {

    suspend fun populateIfEmpty(db: AppDatabase) {
        if (db.staffDao().count() > 0) return

        val now = System.currentTimeMillis()
        val hour = 3_600_000L
        val day = 86_400_000L
        val monthFormat = SimpleDateFormat("yyyy-MM", Locale.US)
        val currentMonthKey = monthFormat.format(Date(now))

        // 1. Staff
        db.staffDao().insertAll(
            listOf(
                StaffMemberEntity(
                    id = "staff_owner",
                    name = "Rajesh Patel",
                    email = "owner@nilkanthdairy.in",
                    password = "owner123",
                    role = UserRole.OWNER,
                    phone = "9825012345",
                    isActive = true,
                    createdAt = now - 60 * day
                ),
                StaffMemberEntity(
                    id = "staff_cashier",
                    name = "Amit Parmar",
                    email = "cashier@nilkanthdairy.in",
                    password = "staff123",
                    role = UserRole.EMPLOYEE,
                    phone = "9825054321",
                    isActive = true,
                    createdAt = now - 30 * day
                ),
                StaffMemberEntity(
                    id = "staff_helper",
                    name = "Kiran Solanki",
                    email = "kiran@nilkanthdairy.in",
                    password = "kiran123",
                    role = UserRole.EMPLOYEE,
                    phone = "9879011223",
                    isActive = true,
                    createdAt = now - 14 * day
                )
            )
        )

        // 2. Shop Settings
        db.shopSettingsDao().upsert(ShopSettingsEntity())

        // 3. Products (Realistic Indian Dairy & Retail Shop catalog)
        val products = listOf(
            // Milk & Dairy
            ProductEntity("p_milk_1", "Amul Gold Full Cream Milk", ProductCategory.MILK, 66.0, 61.0, 42.0, "1L Pouch", "NDF-MLK-01", 10.0, "Amul Dairy Anand", "milk", now),
            ProductEntity("p_milk_2", "Amul Taaza Toned Milk", ProductCategory.MILK, 27.0, 24.5, 65.0, "500ml Pouch", "NDF-MLK-02", 15.0, "Amul Dairy Anand", "milk", now),
            ProductEntity("p_milk_3", "Farm Fresh Buffalo Milk", ProductCategory.MILK, 74.0, 62.0, 38.0, "1 Litre", "NDF-MLK-03", 10.0, "Nilkanth Farm", "milk", now),
            ProductEntity("p_milk_4", "Farm Fresh Cow Milk", ProductCategory.MILK, 60.0, 50.0, 24.0, "1 Litre", "NDF-MLK-04", 8.0, "Nilkanth Farm", "milk", now),
            ProductEntity("p_milk_5", "Amul Masti Dahi Cup", ProductCategory.MILK, 35.0, 30.0, 18.0, "400g Cup", "NDF-MLK-05", 6.0, "Amul Dairy Anand", "milk", now),

            // Cold Drinks
            ProductEntity("p_cd_1", "Coca-Cola Bottle", ProductCategory.COLD_DRINKS, 40.0, 33.0, 28.0, "750ml", "NDF-CLD-01", 10.0, "Hindustan Beverages", "drink", now),
            ProductEntity("p_cd_2", "Thums Up Bottle", ProductCategory.COLD_DRINKS, 40.0, 33.0, 22.0, "750ml", "NDF-CLD-02", 10.0, "Hindustan Beverages", "drink", now),
            ProductEntity("p_cd_3", "Amul Kool Badam Shake", ProductCategory.COLD_DRINKS, 25.0, 21.0, 5.0, "180ml Bottle", "NDF-CLD-03", 12.0, "Amul Dairy Anand", "drink", now),
            ProductEntity("p_cd_4", "Sprite Family Pack", ProductCategory.COLD_DRINKS, 95.0, 81.0, 14.0, "2.25L", "NDF-CLD-04", 6.0, "Hindustan Beverages", "drink", now),
            ProductEntity("p_cd_5", "Amul Masala Chaas", ProductCategory.COLD_DRINKS, 18.0, 15.0, 34.0, "500ml", "NDF-CLD-05", 10.0, "Amul Dairy Anand", "drink", now),

            // Packaged Snacks
            ProductEntity("p_ps_1", "Balaji Simply Salted Wafers", ProductCategory.PACKAGED_SNACKS, 20.0, 16.5, 48.0, "Pack", "NDF-SNK-01", 12.0, "Balaji Wafers Rajkot", "snack", now),
            ProductEntity("p_ps_2", "Balaji Masala Masti Wafers", ProductCategory.PACKAGED_SNACKS, 20.0, 16.5, 52.0, "Pack", "NDF-SNK-02", 12.0, "Balaji Wafers Rajkot", "snack", now),
            ProductEntity("p_ps_3", "Balaji Chana Jor Garam", ProductCategory.PACKAGED_SNACKS, 10.0, 8.0, 40.0, "Pack", "NDF-SNK-03", 15.0, "Balaji Wafers Rajkot", "snack", now),
            ProductEntity("p_ps_4", "Parle-G Gold Biscuit", ProductCategory.PACKAGED_SNACKS, 10.0, 8.4, 36.0, "Pack", "NDF-SNK-04", 10.0, "Parle Distributors", "snack", now),
            ProductEntity("p_ps_5", "Kurkure Masala Munch", ProductCategory.PACKAGED_SNACKS, 20.0, 16.8, 25.0, "Pack", "NDF-SNK-05", 8.0, "PepsiCo Agency", "snack", now),

            // Unbranded Snacks
            ProductEntity("p_us_1", "Fresh Methi Chakri", ProductCategory.UNBRANDED_SNACKS, 65.0, 48.0, 14.0, "250g Pack", "NDF-UBS-01", 5.0, "Shreeji Gruh Udhyog", "farsan", now),
            ProductEntity("p_us_2", "Nylon Sev", ProductCategory.UNBRANDED_SNACKS, 60.0, 44.0, 16.0, "250g Pack", "NDF-UBS-02", 5.0, "Shreeji Gruh Udhyog", "farsan", now),
            ProductEntity("p_us_3", "Crispy Morning Fafda", ProductCategory.UNBRANDED_SNACKS, 80.0, 58.0, 4.0, "250g Pack", "NDF-UBS-03", 6.0, "In-house Farsan", "farsan", now),
            ProductEntity("p_us_4", "Ratlami Teekha Sev", ProductCategory.UNBRANDED_SNACKS, 70.0, 52.0, 12.0, "250g Pack", "NDF-UBS-04", 5.0, "Shreeji Gruh Udhyog", "farsan", now),
            ProductEntity("p_us_5", "Jeera Masala Khakhra", ProductCategory.UNBRANDED_SNACKS, 55.0, 40.0, 19.0, "200g Pack", "NDF-UBS-05", 6.0, "Ambika Gruh Udhyog", "farsan", now),

            // Maggi & Instant Food
            ProductEntity("p_mg_1", "Maggi 2-Min Masala Noodles", ProductCategory.MAGGI_INSTANT, 14.0, 12.0, 60.0, "70g Pack", "NDF-MGI-01", 15.0, "Nestle Wholesale", "maggi", now),
            ProductEntity("p_mg_2", "Maggi Family Pack (4-in-1)", ProductCategory.MAGGI_INSTANT, 56.0, 49.0, 18.0, "280g Pack", "NDF-MGI-02", 6.0, "Nestle Wholesale", "maggi", now),
            ProductEntity("p_mg_3", "Yippee Magic Masala", ProductCategory.MAGGI_INSTANT, 14.0, 11.8, 32.0, "70g Pack", "NDF-MGI-03", 10.0, "ITC Distributors", "maggi", now),
            ProductEntity("p_mg_4", "MTR Ready Poha Cup", ProductCategory.MAGGI_INSTANT, 35.0, 29.0, 11.0, "60g Cup", "NDF-MGI-04", 5.0, "MTR Agency", "maggi", now),

            // Other Products
            ProductEntity("p_ot_1", "Amul Pasteurised Butter", ProductCategory.OTHER, 58.0, 52.0, 22.0, "100g", "NDF-OTH-01", 8.0, "Amul Dairy Anand", "other", now),
            ProductEntity("p_ot_2", "Amul Malai Paneer", ProductCategory.OTHER, 92.0, 81.0, 3.0, "200g Pack", "NDF-OTH-02", 8.0, "Amul Dairy Anand", "other", now),
            ProductEntity("p_ot_3", "Whole Wheat Brown Bread", ProductCategory.OTHER, 45.0, 37.0, 9.0, "400g Loaf", "NDF-OTH-03", 5.0, "Modern Bakery", "other", now),
            ProductEntity("p_ot_4", "Tata Iodised Salt", ProductCategory.OTHER, 28.0, 23.0, 26.0, "1kg Pack", "NDF-OTH-04", 8.0, "Tata Consumer Supply", "other", now)
        )
        db.productDao().insertAll(products)

        // 4. Stock Movements
        db.stockMovementDao().insertAll(
            listOf(
                StockMovementEntity("sm_1", "p_milk_1", "Amul Gold Full Cream Milk", StockMovementType.STOCK_IN, 50.0, 0.0, 50.0, "Amul Dairy Anand", "Morning crate delivery", "Rajesh Patel", now - 2 * day),
                StockMovementEntity("sm_2", "p_ps_2", "Balaji Masala Masti Wafers", StockMovementType.STOCK_IN, 60.0, 0.0, 60.0, "Balaji Wafers Rajkot", "Weekly snack restock", "Rajesh Patel", now - 3 * day),
                StockMovementEntity("sm_3", "p_us_3", "Crispy Morning Fafda", StockMovementType.STOCK_OUT, -2.0, 6.0, 4.0, "In-house Farsan", "Damaged tray write-off", "Amit Parmar", now - 1 * day),
                StockMovementEntity("sm_4", "p_ot_2", "Amul Malai Paneer", StockMovementType.ADJUSTMENT, -1.0, 4.0, 3.0, "Amul Dairy Anand", "Cold storage expiry check", "Rajesh Patel", now - 5 * hour)
            )
        )

        // 5. Retail Credit Customers
        val creditCustomers = listOf(
            CreditCustomerEntity("RC-2001", "Maheshbhai Desai", "9825110022", "12, Shastri Nagar", 5000.0, true, 3420.0, 1500.0, 1920.0, now - 40 * day),
            CreditCustomerEntity("RC-2002", "Sonalben Shah", "9898223344", "B-402, Gokul Residency", 3000.0, true, 2850.0, 250.0, 2600.0, now - 28 * day),
            CreditCustomerEntity("RC-2003", "Rameshchandra Joshi", "9909445566", "Near Bus Stand", 2500.0, true, 1450.0, 1000.0, 450.0, now - 20 * day),
            CreditCustomerEntity("RC-2004", "Hitesh Trivedi", "9724667788", "7, Tulsi Society", 1500.0, false, 1620.0, 200.0, 1420.0, now - 18 * day),
            CreditCustomerEntity("RC-2005", "Bhavna Tailor", "9879551100", "Main Bazaar Lane 2", 4000.0, true, 980.0, 980.0, 0.0, now - 15 * day)
        )
        db.creditAccountDao().insertCustomers(creditCustomers)

        // 6. POS Transactions & Items (spanning today + last 6 days for realistic charts)
        val txs = listOf(
            PosTransactionEntity("tx_1", "INV-2026-1041", now - 2 * hour, 312.0, 12.0, 300.0, PaymentMethod.CASH, 300.0, 0.0, null, null, "Amit Parmar", "Amul Gold x2, Balaji Masala x4, Maggi x4, Brown Bread x1", CreditInvoiceStatus.PAID),
            PosTransactionEntity("tx_2", "INV-2026-1042", now - 3 * hour, 640.0, 0.0, 640.0, PaymentMethod.CREDIT, 100.0, 540.0, "RC-2001", "Maheshbhai Desai", "Rajesh Patel", "Buffalo Milk x4, Methi Chakri x2, Amul Butter x2, Fafda x1", CreditInvoiceStatus.PARTIALLY_PAID),
            PosTransactionEntity("tx_3", "INV-2026-1043", now - 4 * hour, 245.0, 5.0, 240.0, PaymentMethod.UPI, 240.0, 0.0, null, null, "Amit Parmar", "Sprite 2.25L x1, Kurkure x3, Nylon Sev x1, Chaas x2", CreditInvoiceStatus.PAID),
            PosTransactionEntity("tx_4", "INV-2026-1044", now - 5 * hour, 780.0, 0.0, 780.0, PaymentMethod.CREDIT, 0.0, 780.0, "RC-2002", "Sonalben Shah", "Amit Parmar", "Amul Paneer x3, Maggi Family x4, Amul Gold x2, Khakhra x2", CreditInvoiceStatus.UNPAID),
            PosTransactionEntity("tx_5", "INV-2026-1045", now - 1 * day - 2 * hour, 1120.0, 20.0, 1100.0, PaymentMethod.UPI, 1100.0, 0.0, null, null, "Rajesh Patel", "Amul Taaza x10, Coca-Cola x6, Balaji Salted x10, Butter x4", CreditInvoiceStatus.PAID),
            PosTransactionEntity("tx_6", "INV-2026-1046", now - 2 * day - 1 * hour, 960.0, 0.0, 960.0, PaymentMethod.CASH, 960.0, 0.0, null, null, "Amit Parmar", "Buffalo Milk x6, Ratlami Sev x4, Maggi x8, Thums Up x4", CreditInvoiceStatus.PAID),
            PosTransactionEntity("tx_7", "INV-2026-1047", now - 3 * day, 450.0, 0.0, 450.0, PaymentMethod.CREDIT, 0.0, 450.0, "RC-2003", "Rameshchandra Joshi", "Rajesh Patel", "Amul Gold x4, MTR Poha x3, Chana Jor x8", CreditInvoiceStatus.UNPAID),
            PosTransactionEntity("tx_8", "INV-2026-1048", now - 4 * day, 1480.0, 30.0, 1450.0, PaymentMethod.UPI, 1450.0, 0.0, null, null, "Amit Parmar", "Mixed Dairy & Snacks Bulk Order", CreditInvoiceStatus.PAID),
            PosTransactionEntity("tx_9", "INV-2026-1049", now - 5 * day, 890.0, 0.0, 890.0, PaymentMethod.CASH, 890.0, 0.0, null, null, "Rajesh Patel", "Morning Milk & Farsan Counter Sales", CreditInvoiceStatus.PAID),
            PosTransactionEntity("tx_10", "INV-2026-1050", now - 6 * day, 1320.0, 20.0, 1300.0, PaymentMethod.UPI, 1300.0, 0.0, null, null, "Amit Parmar", "Weekend Cold Drinks & Balaji Combo", CreditInvoiceStatus.PAID)
        )
        db.posTransactionDao().insertTransactions(txs)

        val txItems = listOf(
            PosTransactionItemEntity("ti_1", "tx_1", "p_milk_1", "Amul Gold Full Cream Milk", ProductCategory.MILK, "1L Pouch", 2.0, 66.0, 61.0, 132.0),
            PosTransactionItemEntity("ti_2", "tx_1", "p_ps_2", "Balaji Masala Masti Wafers", ProductCategory.PACKAGED_SNACKS, "Pack", 4.0, 20.0, 16.5, 80.0),
            PosTransactionItemEntity("ti_3", "tx_1", "p_mg_1", "Maggi 2-Min Masala Noodles", ProductCategory.MAGGI_INSTANT, "70g Pack", 4.0, 14.0, 12.0, 56.0),
            PosTransactionItemEntity("ti_4", "tx_1", "p_ot_3", "Whole Wheat Brown Bread", ProductCategory.OTHER, "400g Loaf", 1.0, 45.0, 37.0, 45.0),
            PosTransactionItemEntity("ti_5", "tx_2", "p_milk_3", "Farm Fresh Buffalo Milk", ProductCategory.MILK, "1 Litre", 4.0, 74.0, 62.0, 296.0),
            PosTransactionItemEntity("ti_6", "tx_2", "p_us_1", "Fresh Methi Chakri", ProductCategory.UNBRANDED_SNACKS, "250g Pack", 2.0, 65.0, 48.0, 130.0),
            PosTransactionItemEntity("ti_7", "tx_2", "p_ot_1", "Amul Pasteurised Butter", ProductCategory.OTHER, "100g", 2.0, 58.0, 52.0, 116.0),
            PosTransactionItemEntity("ti_8", "tx_2", "p_us_3", "Crispy Morning Fafda", ProductCategory.UNBRANDED_SNACKS, "250g Pack", 1.0, 80.0, 58.0, 80.0),
            PosTransactionItemEntity("ti_9", "tx_3", "p_cd_4", "Sprite Family Pack", ProductCategory.COLD_DRINKS, "2.25L", 1.0, 95.0, 81.0, 95.0),
            PosTransactionItemEntity("ti_10", "tx_3", "p_ps_5", "Kurkure Masala Munch", ProductCategory.PACKAGED_SNACKS, "Pack", 3.0, 20.0, 16.8, 60.0),
            PosTransactionItemEntity("ti_11", "tx_3", "p_us_2", "Nylon Sev", ProductCategory.UNBRANDED_SNACKS, "250g Pack", 1.0, 60.0, 44.0, 60.0),
            PosTransactionItemEntity("ti_12", "tx_3", "p_cd_5", "Amul Masala Chaas", ProductCategory.COLD_DRINKS, "500ml", 2.0, 18.0, 15.0, 36.0),
            PosTransactionItemEntity("ti_13", "tx_4", "p_ot_2", "Amul Malai Paneer", ProductCategory.OTHER, "200g Pack", 3.0, 92.0, 81.0, 276.0),
            PosTransactionItemEntity("ti_14", "tx_4", "p_mg_2", "Maggi Family Pack (4-in-1)", ProductCategory.MAGGI_INSTANT, "280g Pack", 4.0, 56.0, 49.0, 224.0),
            PosTransactionItemEntity("ti_15", "tx_4", "p_milk_1", "Amul Gold Full Cream Milk", ProductCategory.MILK, "1L Pouch", 2.0, 66.0, 61.0, 132.0),
            PosTransactionItemEntity("ti_16", "tx_4", "p_us_5", "Jeera Masala Khakhra", ProductCategory.UNBRANDED_SNACKS, "200g Pack", 2.0, 55.0, 40.0, 110.0)
        )
        db.posTransactionDao().insertItems(txItems)

        // 7. Credit Payments
        db.creditAccountDao().insertPayments(
            listOf(
                CreditPaymentEntity("cp_1", "RC-2001", "Maheshbhai Desai", "INV-2026-1035", 1000.0, "UPI", "Monthly partial settlement", now - 2 * day, "Rajesh Patel"),
                CreditPaymentEntity("cp_2", "RC-2005", "Bhavna Tailor", null, 980.0, "Cash", "Full balance cleared", now - 1 * day, "Amit Parmar"),
                CreditPaymentEntity("cp_3", "RC-2003", "Rameshchandra Joshi", null, 500.0, "Cash", "Cash deposit on account", now - 4 * hour, "Amit Parmar")
            )
        )

        // 8. Monthly Milk Customers, Purchases & Payments
        val milkCustomers = listOf(
            MilkCustomerEntity("MC-1001", "NDF-CARD-01", "Kantilal Prajapati", "9825300101", "A-12, Sardar Patel Park", MilkAccountStatus.ACTIVE, now - 90 * day),
            MilkCustomerEntity("MC-1002", "NDF-CARD-02", "Meenaben Vyas", "9898300202", "18, Krishna Nagar", MilkAccountStatus.ACTIVE, now - 75 * day),
            MilkCustomerEntity("MC-1003", "NDF-CARD-03", "Dineshbhai Rathod", "9909300303", "4, Ganesh Colony", MilkAccountStatus.ACTIVE, now - 60 * day),
            MilkCustomerEntity("MC-1004", "NDF-CARD-04", "Nisha Chokshi", "9724300404", "22, Lotus Flats", MilkAccountStatus.PAUSED, now - 45 * day),
            MilkCustomerEntity("MC-1005", "NDF-CARD-05", "Pravinbhai Gohil", "9879300505", "Station Road Behind Post", MilkAccountStatus.ACTIVE, now - 35 * day)
        )
        db.milkAccountDao().insertCustomers(milkCustomers)

        val milkPurchases = listOf(
            MilkPurchaseEntity("mp_1", "MC-1001", "Kantilal Prajapati", "NDF-CARD-01", "p_milk_3", "Farm Fresh Buffalo Milk", 2.0, "1 Litre", 74.0, 148.0, currentMonthKey, now - 1 * hour, "Amit Parmar"),
            MilkPurchaseEntity("mp_2", "MC-1001", "Kantilal Prajapati", "NDF-CARD-01", "p_milk_3", "Farm Fresh Buffalo Milk", 2.0, "1 Litre", 74.0, 148.0, currentMonthKey, now - 1 * day, "Amit Parmar"),
            MilkPurchaseEntity("mp_3", "MC-1001", "Kantilal Prajapati", "NDF-CARD-01", "p_milk_3", "Farm Fresh Buffalo Milk", 2.0, "1 Litre", 74.0, 148.0, currentMonthKey, now - 2 * day, "Rajesh Patel"),
            MilkPurchaseEntity("mp_4", "MC-1001", "Kantilal Prajapati", "NDF-CARD-01", "p_milk_3", "Farm Fresh Buffalo Milk", 2.0, "1 Litre", 74.0, 148.0, currentMonthKey, now - 3 * day, "Amit Parmar"),
            MilkPurchaseEntity("mp_5", "MC-1002", "Meenaben Vyas", "NDF-CARD-02", "p_milk_4", "Farm Fresh Cow Milk", 1.5, "1 Litre", 60.0, 90.0, currentMonthKey, now - 2 * hour, "Amit Parmar"),
            MilkPurchaseEntity("mp_6", "MC-1002", "Meenaben Vyas", "NDF-CARD-02", "p_milk_4", "Farm Fresh Cow Milk", 1.5, "1 Litre", 60.0, 90.0, currentMonthKey, now - 1 * day, "Amit Parmar"),
            MilkPurchaseEntity("mp_7", "MC-1002", "Meenaben Vyas", "NDF-CARD-02", "p_milk_4", "Farm Fresh Cow Milk", 1.5, "1 Litre", 60.0, 90.0, currentMonthKey, now - 2 * day, "Rajesh Patel"),
            MilkPurchaseEntity("mp_8", "MC-1003", "Dineshbhai Rathod", "NDF-CARD-03", "p_milk_1", "Amul Gold Full Cream Milk", 2.0, "1L Pouch", 66.0, 132.0, currentMonthKey, now - 3 * hour, "Amit Parmar"),
            MilkPurchaseEntity("mp_9", "MC-1003", "Dineshbhai Rathod", "NDF-CARD-03", "p_milk_1", "Amul Gold Full Cream Milk", 2.0, "1L Pouch", 66.0, 132.0, currentMonthKey, now - 1 * day, "Amit Parmar"),
            MilkPurchaseEntity("mp_10", "MC-1005", "Pravinbhai Gohil", "NDF-CARD-05", "p_milk_2", "Amul Taaza Toned Milk", 3.0, "500ml Pouch", 27.0, 81.0, currentMonthKey, now - 2 * hour, "Rajesh Patel"),
            MilkPurchaseEntity("mp_11", "MC-1005", "Pravinbhai Gohil", "NDF-CARD-05", "p_milk_2", "Amul Taaza Toned Milk", 3.0, "500ml Pouch", 27.0, 81.0, currentMonthKey, now - 1 * day, "Rajesh Patel")
        )
        db.milkAccountDao().insertPurchases(milkPurchases)

        db.milkAccountDao().insertPayments(
            listOf(
                MilkPaymentEntity("mpy_1", "MC-1001", "Kantilal Prajapati", currentMonthKey, 300.0, "UPI", "Advance mid-month payment", now - 1 * day, "Rajesh Patel"),
                MilkPaymentEntity("mpy_2", "MC-1005", "Pravinbhai Gohil", currentMonthKey, 162.0, "Cash", "Cleared card dues", now - 30 * 60_000L, "Amit Parmar")
            )
        )

        // 9. Expenses (Today + This Week)
        db.expenseDao().insertAll(
            listOf(
                ExpenseEntity("exp_1", ExpenseCategory.SUPPLIER_PAYMENT, 1450.0, "UPI", "Amul Dairy Distributor", "Morning milk crate invoice", now - 3 * hour, "Rajesh Patel"),
                ExpenseEntity("exp_2", ExpenseCategory.TRANSPORTATION, 280.0, "Cash", "Tempo Transport", "Farsan & snacks pickup", now - 5 * hour, "Rajesh Patel"),
                ExpenseEntity("exp_3", ExpenseCategory.ELECTRICITY, 1850.0, "Bank Transfer", "MGVCL Power", "Shop cold-storage chiller bill", now - 2 * day, "Rajesh Patel"),
                ExpenseEntity("exp_4", ExpenseCategory.SHOP_RENT, 8500.0, "Bank Transfer", "Patel Complex Trust", "Monthly shop rent", now - 4 * day, "Rajesh Patel")
            )
        )

        // 10. WhatsApp Logs
        db.whatsAppLogDao().insertAll(
            listOf(
                WhatsAppLogEntity(
                    id = "wa_1",
                    templateType = WhatsAppTemplateType.MILK_DAILY_CONFIRM,
                    recipientName = "Kantilal Prajapati",
                    recipientPhone = "9825300101",
                    messageBody = "Namaste Kantilal Prajapati! Your daily milk purchase (Card NDF-CARD-01) of 2.0 x Farm Fresh Buffalo Milk (Rs.148.00) has been recorded at Nilkanth Dairy Farm.",
                    mode = "Manual Share (wa.me)",
                    timestamp = now - 55 * 60_000L
                ),
                WhatsAppLogEntity(
                    id = "wa_2",
                    templateType = WhatsAppTemplateType.CREDIT_PAYMENT_CONFIRM,
                    recipientName = "Bhavna Tailor",
                    recipientPhone = "9879551100",
                    messageBody = "Thank you Bhavna Tailor! We received Rs.980.00 via Cash at Nilkanth Dairy Farm. Your current Udhar balance is Rs.0.00.",
                    mode = "Manual Share (wa.me)",
                    timestamp = now - 1 * day
                )
            )
        )
    }
}
