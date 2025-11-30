package com.ldrconnect.app.domain.model

data class Task(
    val id: String = "",
    val text: String = "",
    val done: Boolean = false,
    val assignedTo: String? = null,
    val createdBy: String = "",
    val createdAt: Long = 0L
)
