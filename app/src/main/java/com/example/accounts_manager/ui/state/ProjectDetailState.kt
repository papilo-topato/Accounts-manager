package com.example.accounts_manager.ui.state

import com.example.accounts_manager.data.local.entity.TransactionEntity

data class ProjectDetailState(
    val transactions: List<TransactionEntity> = emptyList(),
    val totalIncome: Double = 0.0,
    val totalExpense: Double = 0.0,
    val balance: Double = 0.0,
    val searchQuery: String = "",
    val isSortedByDate: Boolean = true
)
