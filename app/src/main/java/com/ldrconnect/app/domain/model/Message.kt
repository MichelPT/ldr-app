package com.ldrconnect.app.domain.model

data class Message(
    val id: String = "",
    val senderId: String = "",
    val text: String = "",
    val imageUrl: String? = null,
    val voiceUrl: String? = null,
    val timestamp: Long = 0L,
    val type: MessageType = MessageType.TEXT
)

enum class MessageType {
    TEXT,
    IMAGE,
    VOICE,
    AFFECTION
}

data class AffectionMessage(
    val type: AffectionType,
    val senderId: String,
    val timestamp: Long = System.currentTimeMillis()
)

enum class AffectionType {
    HEART,
    HUG,
    KISS
}
