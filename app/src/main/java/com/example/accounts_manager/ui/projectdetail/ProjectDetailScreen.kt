package com.example.accounts_manager.ui.projectdetail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.accounts_manager.data.local.entity.TransactionEntity
import com.example.accounts_manager.data.local.entity.TransactionType
import com.example.accounts_manager.ui.state.ProjectDetailState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProjectDetailScreen(
    projectName: String,
    state: ProjectDetailState,
    onBack: () -> Unit,
    onAddTransaction: (title: String, amount: Double, type: Int, dateMillis: Long, notes: String?) -> Unit,
    onUpdateTransaction: (TransactionEntity, title: String, amount: Double, type: Int, dateMillis: Long, notes: String?) -> Unit,
    onDeleteTransaction: (TransactionEntity) -> Unit,
    onDeleteProject: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onSortToggle: () -> Unit,
    onExportClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isSearchExpanded by remember { mutableStateOf(false) }
    var showDialog by remember { mutableStateOf(false) }
    var editingTransaction by remember { mutableStateOf<TransactionEntity?>(null) }
    var transactionToDelete by remember { mutableStateOf<TransactionEntity?>(null) }
    var showProjectDeleteConfirmation by remember { mutableStateOf(false) }

    val configuration = LocalConfiguration.current
    val horizontalPadding = if (configuration.screenWidthDp < 600) 16.dp else 48.dp

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = projectName,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        softWrap = true
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Go Back"
                        )
                    }
                },
                actions = {
                    IconButton(onClick = {
                        isSearchExpanded = !isSearchExpanded
                        if (!isSearchExpanded) {
                            onSearchQueryChange("")
                        }
                    }) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search Transactions"
                        )
                    }
                    IconButton(onClick = onExportClick) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "Export"
                        )
                    }
                    IconButton(onClick = { showProjectDeleteConfirmation = true }) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Delete Project"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground,
                    actionIconContentColor = MaterialTheme.colorScheme.onBackground,
                    navigationIconContentColor = MaterialTheme.colorScheme.onBackground
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingTransaction = null
                    showDialog = true
                },
                shape = RoundedCornerShape(16.dp),
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add Transaction"
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = horizontalPadding)
        ) {
            if (isSearchExpanded) {
                OutlinedTextField(
                    value = state.searchQuery,
                    onValueChange = onSearchQueryChange,
                    placeholder = { Text("Search transactions...") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = null
                        )
                    },
                    trailingIcon = {
                        if (state.searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchQueryChange("") }) {
                                Icon(
                                    imageVector = Icons.Default.Clear,
                                    contentDescription = "Clear search"
                                )
                            }
                        }
                    },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                )
            }

            FinancialSummaryCard(
                totalCredit = state.totalIncome,
                totalDebit = state.totalExpense,
                balance = state.balance
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Transaction header with sort toggle
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Transactions",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                IconButton(onClick = onSortToggle) {
                    Icon(
                        imageVector = if (state.isSortedByDate) Icons.Default.CalendarToday else Icons.Default.History,
                        contentDescription = if (state.isSortedByDate) "Sorted by Date. Click to sort by Date Created." else "Sorted by Date Created. Click to sort by Date.",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }

            if (state.transactions.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (state.searchQuery.isEmpty()) {
                            "No transactions added yet. Press the '+' to begin."
                        } else {
                            "No transactions match your search query."
                        },
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(state.transactions, key = { it.id }) { transaction ->
                        TransactionItem(
                            transaction = transaction,
                            onDeleteClick = { transactionToDelete = transaction },
                            onLongClick = {
                                editingTransaction = transaction
                                showDialog = true
                            }
                        )
                    }
                }
            }
        }
    }

    if (showDialog) {
        val type = editingTransaction?.type ?: TransactionType.INCOME
        AddTransactionDialog(
            transactionType = type,
            initialTitle = editingTransaction?.title ?: "",
            initialAmount = editingTransaction?.amount ?: 0.0,
            initialDateMillis = editingTransaction?.dateMillis ?: System.currentTimeMillis(),
            initialNotes = editingTransaction?.notes,
            onDismiss = { showDialog = false },
            onSave = { title, amount, selectedType, dateMillis, notes ->
                val trans = editingTransaction
                if (trans != null) {
                    onUpdateTransaction(trans, title, amount, selectedType, dateMillis, notes)
                } else {
                    onAddTransaction(title, amount, selectedType, dateMillis, notes)
                }
                showDialog = false
            }
        )
    }

    val localTransactionToDelete = transactionToDelete
    if (localTransactionToDelete != null) {
        DeleteConfirmationDialog(
            title = "Delete Transaction",
            text = "Are you sure you want to delete this transaction? This cannot be undone.",
            onConfirm = {
                onDeleteTransaction(localTransactionToDelete)
                transactionToDelete = null
            },
            onDismiss = {
                transactionToDelete = null
            }
        )
    }

    if (showProjectDeleteConfirmation) {
        DeleteConfirmationDialog(
            title = "Delete Project",
            text = "Are you sure you want to delete this entire project and ALL of its transactions? This cannot be undone.",
            onConfirm = {
                showProjectDeleteConfirmation = false
                onDeleteProject()
                onBack()
            },
            onDismiss = {
                showProjectDeleteConfirmation = false
            }
        )
    }
}
