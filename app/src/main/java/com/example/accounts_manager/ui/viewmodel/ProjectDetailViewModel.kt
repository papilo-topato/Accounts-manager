package com.example.accounts_manager.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.accounts_manager.data.local.entity.ProjectEntity
import com.example.accounts_manager.data.local.entity.TransactionEntity
import com.example.accounts_manager.data.local.entity.TransactionType
import com.example.accounts_manager.data.repository.AccountsRepository
import com.example.accounts_manager.ui.state.ProjectDetailState
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class ProjectDetailViewModel(
    private val projectId: Long,
    private val repository: AccountsRepository
) : ViewModel() {
    private val searchQuery = MutableStateFlow("")
    private val isSortedByDate = MutableStateFlow(true)

    private val transactions = searchQuery.flatMapLatest { query ->
        if (query.isBlank()) {
            repository.getTransactionsForProject(projectId)
        } else {
            repository.searchTransactionsByTitle(projectId, query.trim())
        }
    }

    val state: StateFlow<ProjectDetailState> = combine(
        transactions,
        repository.getProjectTotals(projectId),
        searchQuery,
        isSortedByDate
    ) { transactionsList, totals, query, sortedByDate ->
        val sortedList = if (sortedByDate) {
            transactionsList.sortedByDescending { it.dateMillis }
        } else {
            transactionsList.sortedByDescending { it.id }
        }
        ProjectDetailState(
            transactions = sortedList,
            totalIncome = totals.totalIncome,
            totalExpense = totals.totalExpense,
            balance = totals.balance,
            searchQuery = query,
            isSortedByDate = sortedByDate
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ProjectDetailState()
    )

    fun toggleSortOrder() {
        isSortedByDate.update { !it }
    }

    fun updateSearchQuery(query: String) {
        searchQuery.update { query }
    }

    fun addTransaction(
        title: String,
        amount: Double,
        type: Int,
        dateMillis: Long,
        notes: String?
    ) {
        val trimmedTitle = title.trim()
        if (trimmedTitle.isEmpty() || amount <= 0.0) return
        if (type != TransactionType.EXPENSE && type != TransactionType.INCOME) return

        viewModelScope.launch {
            repository.insertTransaction(
                TransactionEntity(
                    projectId = projectId,
                    title = trimmedTitle,
                    amount = amount,
                    type = type,
                    dateMillis = dateMillis,
                    notes = notes?.trim()?.takeIf { it.isNotEmpty() }
                )
            )
        }
    }

    fun updateTransaction(
        transaction: TransactionEntity,
        title: String,
        amount: Double,
        type: Int,
        dateMillis: Long,
        notes: String?
    ) {
        val trimmedTitle = title.trim()
        if (trimmedTitle.isEmpty() || amount <= 0.0) return
        if (type != TransactionType.EXPENSE && type != TransactionType.INCOME) return

        viewModelScope.launch {
            repository.updateTransaction(
                transaction.copy(
                    title = trimmedTitle,
                    amount = amount,
                    type = type,
                    dateMillis = dateMillis,
                    notes = notes?.trim()?.takeIf { it.isNotEmpty() }
                )
            )
        }
    }

    fun deleteTransaction(transaction: TransactionEntity) {
        viewModelScope.launch {
            repository.deleteTransaction(transaction)
        }
    }

    fun deleteCurrentProject() {
        viewModelScope.launch {
            repository.deleteProject(ProjectEntity(id = projectId, name = "", createdAt = 0L))
        }
    }
}
