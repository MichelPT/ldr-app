package com.ldrconnect.app.domain.model

data class Event(
    val id: String = "",
    val title: String = "",
    val date: Long = 0L,
    val timezone: String = "",
    val createdBy: String = "",
    val description: String = ""
)
