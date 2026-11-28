package com.example.data.model

enum class UserRole(val label: String) {
    OWNER("Owner"),
    EMPLOYEE("Employee / Cashier")
}

enum class ProductCategory(val label: String, val shortLabel: String) {
    MILK("Milk & Dairy", "Milk"),
    COLD_DRINKS("Cold Drinks", "Cold Drinks"),
    PACKAGED_SNACKS("Packaged Snacks", "Packaged"),
    UNBRANDED_SNACKS("Unbranded Snacks", "Unbranded"),
    MAGGI_INSTANT("Maggi & Instant Food", "Maggi & Instant"),
    OTHER("Other Products", "Other")
}

enum class PaymentMethod(val label: String) {
    CASH("Cash"),
    UPI("UPI"),
    CREDIT("Credit (Udhar)")
}

enum class MilkAccountStatus(val label: String) {
    ACTIVE("Active"),
    PAUSED("Paused"),
    CLOSED("Closed")
}

enum class CreditInvoiceStatus(val label: String) {
    PAID("Paid"),
    PARTIALLY_PAID("Partially Paid"),
    UNPAID("Unpaid")
}

enum class StockMovementType(val label: String) {
    STOCK_IN("Stock In"),
    STOCK_OUT("Stock Out"),
    ADJUSTMENT("Adjustment"),
    SALE("POS Sale")
}

enum class ExpenseCategory(val label: String) {
    ELECTRICITY("Electricity"),
    SHOP_RENT("Shop Rent"),
    TRANSPORTATION("Transportation"),
    SUPPLIER_PAYMENT("Supplier Payment"),
    OTHER("Other")
}

enum class WhatsAppTemplateType(val label: String) {
    RETAIL_RECEIPT("Retail Purchase Receipt"),
    MILK_DAILY_CONFIRM("Daily Milk Purchase Confirmation"),
    MILK_MONTHLY_BILL("Monthly Milk Bill Statement"),
    MILK_PAYMENT_CONFIRM("Milk Payment Confirmation"),
    CREDIT_PURCHASE_CONFIRM("New Retail Credit Purchase"),
    CREDIT_PAYMENT_CONFIRM("Credit Payment Received"),
    CREDIT_REMINDER("Outstanding Credit Reminder"),
    CREDIT_MONTHLY_STATEMENT("Monthly Credit Statement")
}
