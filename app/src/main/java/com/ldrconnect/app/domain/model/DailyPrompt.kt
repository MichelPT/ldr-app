package com.ldrconnect.app.domain.model

data class DailyPrompt(
    val id: String = "",
    val question: String = "",
    val date: String = "", // YYYY-MM-DD format
    val userAAnswer: String? = null,
    val userBAnswer: String? = null,
    val userAAnsweredAt: Long? = null,
    val userBAnsweredAt: Long? = null
)
