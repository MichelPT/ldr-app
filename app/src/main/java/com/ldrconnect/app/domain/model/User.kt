package com.ldrconnect.app.domain.model

data class User(
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val photoUrl: String? = null,
    val timezone: String = "",
    val pairedWith: String? = null
)
