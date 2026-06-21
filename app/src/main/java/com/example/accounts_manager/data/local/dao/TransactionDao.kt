package com.example.accounts_manager.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.accounts_manager.data.local.entity.TransactionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(transaction: TransactionEntity): Long

    @Update
    suspend fun update(transaction: TransactionEntity)

    @Delete
    suspend fun delete(transaction: TransactionEntity)

    @Query("SELECT * FROM transactions WHERE projectId = :projectId ORDER BY dateMillis DESC")
    fun getTransactionsForProject(projectId: Long): Flow<List<TransactionEntity>>

    @Query(
        "SELECT COALESCE(SUM(amount), 0.0) FROM transactions " +
            "WHERE projectId = :projectId AND type = 1"
    )
    fun getIncomeSum(projectId: Long): Flow<Double>

    @Query(
        "SELECT COALESCE(SUM(amount), 0.0) FROM transactions " +
            "WHERE projectId = :projectId AND type = 0"
    )
    fun getExpenseSum(projectId: Long): Flow<Double>

    @Query(
        "SELECT * FROM transactions " +
            "WHERE projectId = :projectId AND title LIKE '%' || :query || '%' " +
            "ORDER BY dateMillis DESC"
    )
    fun searchTransactionsByTitle(
        projectId: Long,
        query: String
    ): Flow<List<TransactionEntity>>
}
