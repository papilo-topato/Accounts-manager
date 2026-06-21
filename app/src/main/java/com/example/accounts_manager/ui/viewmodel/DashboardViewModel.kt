package com.example.accounts_manager.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.accounts_manager.data.local.entity.ProjectEntity
import com.example.accounts_manager.data.repository.AccountsRepository
import com.example.accounts_manager.ui.state.DashboardState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class DashboardViewModel(
    private val repository: AccountsRepository
) : ViewModel() {
    private val searchQuery = MutableStateFlow("")

    val state: StateFlow<DashboardState> = combine(
        repository.getAllProjects(),
        searchQuery
    ) { projects, query ->
        val filteredProjects = if (query.isBlank()) {
            projects
        } else {
            projects.filter { it.name.contains(query, ignoreCase = true) }
        }
        DashboardState(projects = filteredProjects, searchQuery = query)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DashboardState()
    )

    fun updateSearchQuery(query: String) {
        searchQuery.update { query }
    }

    fun addProject(name: String) {
        val trimmedName = name.trim()
        if (trimmedName.isEmpty()) return

        viewModelScope.launch {
            repository.insertProject(
                ProjectEntity(
                    name = trimmedName,
                    createdAt = System.currentTimeMillis()
                )
            )
        }
    }

    fun updateProject(project: ProjectEntity, name: String) {
        val trimmedName = name.trim()
        if (trimmedName.isEmpty()) return

        viewModelScope.launch {
            repository.updateProject(project.copy(name = trimmedName))
        }
    }

    fun deleteProject(project: ProjectEntity) {
        viewModelScope.launch {
            repository.deleteProject(project)
        }
    }
}
