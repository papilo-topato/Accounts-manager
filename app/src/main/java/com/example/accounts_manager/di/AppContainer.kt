package com.example.accounts_manager.di

import android.content.Context
import androidx.room.Room
import com.example.accounts_manager.data.local.AppDatabase
import com.example.accounts_manager.data.repository.AccountsRepository
import com.example.accounts_manager.data.repository.AccountsRepositoryImpl

interface AppContainer {
    val accountsRepository: AccountsRepository
}

class DefaultAppContainer(
    context: Context
) : AppContainer {
    private val database: AppDatabase by lazy {
        Room.databaseBuilder(
            context.applicationContext,
            AppDatabase::class.java,
            DATABASE_NAME
        ).build()
    }

    override val accountsRepository: AccountsRepository by lazy {
        AccountsRepositoryImpl(
            projectDao = database.projectDao(),
            transactionDao = database.transactionDao()
        )
    }

    private companion object {
        const val DATABASE_NAME = "accounts_manager.db"
    }
}
