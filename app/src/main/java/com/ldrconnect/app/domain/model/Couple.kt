package com.ldrconnect.app.domain.model

data class Couple(
    val id: String = "",
    val userA: String = "",
    val userB: String = "",
    val createdAt: Long = 0L,
    val latestPhoto: LatestPhoto? = null
)

data class LatestPhoto(
    val url: String = "",
    val sender: String = "",
    val timestamp: Long = 0L
)
