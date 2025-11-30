package com.ldrconnect.app.ui.chat

import com.ldrconnect.app.domain.model.AffectionMessage
import com.ldrconnect.app.domain.model.Message

data class ChatState(
    val messages: List<Message> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val isUploading: Boolean = false,
    val affectionAnimation: AffectionMessage? = null
)
