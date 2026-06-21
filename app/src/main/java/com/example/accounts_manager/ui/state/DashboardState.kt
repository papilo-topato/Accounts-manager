package com.example.accounts_manager.ui.state

import com.example.accounts_manager.data.local.entity.ProjectEntity

data class DashboardState(
    val projects: List<ProjectEntity> = emptyList(),
    val searchQuery: String = ""
)
