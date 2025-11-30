package com.ldrconnect.app.ui.tasks

import com.ldrconnect.app.domain.model.Task

data class TasksState(
    val tasks: List<Task> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)
