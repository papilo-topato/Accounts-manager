package com.example.accounts_manager.ui.viewmodel

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.accounts_manager.AccountsApplication

object AppViewModelProvider {
    val Factory: ViewModelProvider.Factory = viewModelFactory {
        initializer {
            DashboardViewModel(accountsApplication().container.accountsRepository)
        }
    }

    fun projectDetailFactory(projectId: Long): ViewModelProvider.Factory = viewModelFactory {
        initializer {
            ProjectDetailViewModel(
                projectId = projectId,
                repository = accountsApplication().container.accountsRepository
            )
        }
    }

    private fun CreationExtras.accountsApplication(): AccountsApplication =
        this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as AccountsApplication
}
