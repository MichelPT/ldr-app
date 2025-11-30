package com.ldrconnect.app.ui.chat

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ldrconnect.app.data.repository.ChatRepository
import com.ldrconnect.app.data.repository.PairingRepository
import com.ldrconnect.app.domain.model.AffectionMessage
import com.ldrconnect.app.domain.model.AffectionType
import com.ldrconnect.app.utils.Result
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ChatViewModel @Inject constructor(
    private val chatRepository: ChatRepository,
    private val pairingRepository: PairingRepository
) : ViewModel() {
    
    private val _chatState = MutableStateFlow(ChatState())
    val chatState: StateFlow<ChatState> = _chatState.asStateFlow()
    
    private var pairId: String? = null
    
    init {
        viewModelScope.launch {
            pairId = pairingRepository.getCurrentPairId()
            pairId?.let { id ->
                chatRepository.getMessages(id).collect { messages ->
                    _chatState.update { it.copy(messages = messages, isLoading = false) }
                }
            }
        }
    }
    
    fun sendMessage(text: String) {
        val currentPairId = pairId ?: return
        
        viewModelScope.launch {
            when (chatRepository.sendTextMessage(currentPairId, text)) {
                is Result.Error -> {
                    _chatState.update { it.copy(error = "Failed to send message") }
                }
                else -> {}
            }
        }
    }
    
    fun sendImage(imageUri: Uri) {
        val currentPairId = pairId ?: return
        
        viewModelScope.launch {
            _chatState.update { it.copy(isUploading = true) }
            
            when (chatRepository.sendImageMessage(currentPairId, imageUri)) {
                is Result.Error -> {
                    _chatState.update { 
                        it.copy(
                            isUploading = false,
                            error = "Failed to send image"
                        )
                    }
                }
                else -> {
                    _chatState.update { it.copy(isUploading = false) }
                }
            }
        }
    }
    
    fun sendAffection(type: AffectionType, senderId: String) {
        val currentPairId = pairId ?: return
        
        viewModelScope.launch {
            val affection = AffectionMessage(
                type = type,
                senderId = senderId,
                timestamp = System.currentTimeMillis()
            )
            
            // Show local animation
            _chatState.update { it.copy(affectionAnimation = affection) }
            
            // Send to Firestore
            chatRepository.sendAffectionMessage(currentPairId, affection)
            
            // Clear animation after delay
            kotlinx.coroutines.delay(2000)
            _chatState.update { it.copy(affectionAnimation = null) }
        }
    }
    
    fun clearError() {
        _chatState.update { it.copy(error = null) }
    }
}
