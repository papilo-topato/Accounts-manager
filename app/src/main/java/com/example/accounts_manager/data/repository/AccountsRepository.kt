package com.example.accounts_manager.data.repository

import com.example.accounts_manager.data.local.dao.ProjectDao
import com.example.accounts_manager.data.local.dao.TransactionDao
import com.example.accounts_manager.data.local.entity.ProjectEntity
import com.example.accounts_manager.data.local.entity.TransactionEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

data class ProjectTotals(
    val totalIncome: Double,
    val totalExpense: Double,
    val balance: Double
)

interface AccountsRepository {
    fun getAllProjects(): Flow<List<ProjectEntity>>
    suspend fun insertProject(project: ProjectEntity): Long
    suspend fun updateProject(project: ProjectEntity)
    suspend fun deleteProject(project: ProjectEntity)

    fun getTransactionsForProject(projectId: Long): Flow<List<TransactionEntity>>
    fun searchTransactionsByTitle(
        projectId: Long,
        query: String
    ): Flow<List<TransactionEntity>>

    fun getIncomeSum(projectId: Long): Flow<Double>
    fun getExpenseSum(projectId: Long): Flow<Double>
    fun getProjectTotals(projectId: Long): Flow<ProjectTotals>

    suspend fun insertTransaction(transaction: TransactionEntity): Long
    suspend fun updateTransaction(transaction: TransactionEntity)
    suspend fun deleteTransaction(transaction: TransactionEntity)
}

class AccountsRepositoryImpl(
    private val projectDao: ProjectDao,
    private val transactionDao: TransactionDao
) : AccountsRepository {
    override fun getAllProjects(): Flow<List<ProjectEntity>> = projectDao.getAllProjects()

    override suspend fun insertProject(project: ProjectEntity): Long = projectDao.insert(project)

    override suspend fun updateProject(project: ProjectEntity) = projectDao.update(project)

    override suspend fun deleteProject(project: ProjectEntity) = projectDao.delete(project)

    override fun getTransactionsForProject(projectId: Long): Flow<List<TransactionEntity>> =
        transactionDao.getTransactionsForProject(projectId)

    override fun searchTransactionsByTitle(
        projectId: Long,
        query: String
    ): Flow<List<TransactionEntity>> = transactionDao.searchTransactionsByTitle(projectId, query)

    override fun getIncomeSum(projectId: Long): Flow<Double> = transactionDao.getIncomeSum(projectId)

    override fun getExpenseSum(projectId: Long): Flow<Double> = transactionDao.getExpenseSum(projectId)

    override fun getProjectTotals(projectId: Long): Flow<ProjectTotals> =
        combine(
            getIncomeSum(projectId),
            getExpenseSum(projectId)
        ) { totalIncome, totalExpense ->
            ProjectTotals(
                totalIncome = totalIncome,
                totalExpense = totalExpense,
                balance = totalIncome - totalExpense
            )
        }

    override suspend fun insertTransaction(transaction: TransactionEntity): Long =
        transactionDao.insert(transaction)

    override suspend fun updateTransaction(transaction: TransactionEntity) =
        transactionDao.update(transaction)

    override suspend fun deleteTransaction(transaction: TransactionEntity) =
        transactionDao.delete(transaction)
}
