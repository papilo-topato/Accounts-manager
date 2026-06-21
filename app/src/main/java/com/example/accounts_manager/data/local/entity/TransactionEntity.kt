package com.example.accounts_manager.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "transactions",
    foreignKeys = [
        ForeignKey(
            entity = ProjectEntity::class,
            parentColumns = ["id"],
            childColumns = ["projectId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["projectId"]),
        Index(value = ["projectId", "dateMillis"]),
        Index(value = ["projectId", "title"])
    ]
)
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val projectId: Long,
    val title: String,
    val amount: Double,
    @ColumnInfo(defaultValue = "0")
    val type: Int,
    val dateMillis: Long,
    val notes: String? = null
)

object TransactionType {
    const val EXPENSE = 0
    const val INCOME = 1
}
