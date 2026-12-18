package com.example.utsmobileaplikasion.model

data class TransactionItem(
    val id: String,
    val title: String,
    val amount: Double,
    val category: String,
    val date: String,
    val type: TransactionType // INCOME or EXPENSE
)

enum class TransactionType {
    INCOME, EXPENSE
}

data class BudgetItem(
    val id: String,
    val categoryName: String,
    val spent: Double,
    val limit: Double,
    val isLunas: Boolean = false,
    val warningMessage: String? = null
)

data class MateItem(
    val id: String,
    val name: String,
    val amount: Double,
    val isOwedByMe: Boolean, // true if user owes money, false if user is owed money
    val activityTitle: String,
    val date: String,
    val phone: String = "",
    val email: String = "",
    val accountNumber: String = "",
    val note: String = ""
)

data class RoutineBillItem(
    val id: String,
    val title: String,
    val amount: Double,
    val dueDate: String,
    val categoryType: String, // "Tagihan" or "Rutin"
    val isPaid: Boolean = false
)
