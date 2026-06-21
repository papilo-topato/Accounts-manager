package com.example.accounts_manager.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.accounts_manager.data.local.dao.ProjectDao
import com.example.accounts_manager.data.local.dao.TransactionDao
import com.example.accounts_manager.data.local.entity.ProjectEntity
import com.example.accounts_manager.data.local.entity.TransactionEntity

@Database(
    entities = [
        ProjectEntity::class,
        TransactionEntity::class
    ],
    version = 1,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun projectDao(): ProjectDao
    abstract fun transactionDao(): TransactionDao
}
