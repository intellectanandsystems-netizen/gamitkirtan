package com.example.personalexpensetracker

data class AccountItem(
    val id: Int,
    val userId: Int,
    val name: String,
    val createdAt: Long
)

data class CashBookEntry(
    val id: Int,
    val userId: Int,
    val accountId: Int,
    val accountName: String,
    val title: String,
    val amount: Double,
    val category: String,
    val type: String, // "IN" or "OUT"
    val date: String, // yyyy-MM-dd
    val time: String, // hh:mm a
    val note: String,
    val timestamp: Long,
    val billUri: String,
    val itemsJson: String,
    val isDeleted: Boolean
)

data class AccountSummary(
    val account: AccountItem,
    val totalIn: Double,
    val totalOut: Double
) {
    val balance: Double get() = totalIn - totalOut
}

data class NoteItem(
    val id: Int,
    val userId: Int,
    val title: String,
    val content: String,
    val updatedAt: Long
)

data class TransactionNameItem(
    val id: Int,
    val userId: Int,
    val name: String,
    val type: String // "IN" or "OUT"
)

data class LineItem(
    val name: String,
    val qty: Double,
    val price: Double
) {
    val total: Double get() = qty * price
}
