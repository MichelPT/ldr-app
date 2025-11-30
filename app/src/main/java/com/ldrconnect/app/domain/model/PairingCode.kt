package com.ldrconnect.app.domain.model

data class PairingCode(
    val code: String = "",
    val userId: String = "",
    val userName: String = "",
    val createdAt: Long = 0L,
    val expiresAt: Long = 0L
)
