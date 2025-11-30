package com.ldrconnect.app.ui.prompts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ldrconnect.app.data.repository.PairingRepository
import com.ldrconnect.app.data.repository.PromptsRepository
import com.ldrconnect.app.utils.Result
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PromptsViewModel @Inject constructor(
    private val promptsRepository: PromptsRepository,
    private val pairingRepository: PairingRepository,
    private val auth: FirebaseAuth
) : ViewModel() {
    
    private val _promptsState = MutableStateFlow(PromptsState())
    val promptsState: StateFlow<PromptsState> = _promptsState.asStateFlow()
    
    private var pairId: String? = null
    private var userIsA: Boolean = false
    
    init {
        viewModelScope.launch {
            pairId = pairingRepository.getCurrentPairId()
            val currentUserId = auth.currentUser?.uid
            
            pairId?.let { id ->
                // Determine if user is A or B
                // This would require fetching the couple document
                
                promptsRepository.getTodayPrompt(id).collect { prompt ->
                    val hasAnswered = if (userIsA) {
                        prompt?.userAAnswer != null
                    } else {
                        prompt?.userBAnswer != null
                    }
                    
                    val partnerHasAnswered = if (userIsA) {
                        prompt?.userBAnswer != null
                    } else {
                        prompt?.userAAnswer != null
                    }
                    
                    _promptsState.update {
                        it.copy(
                            todayPrompt = prompt,
                            isLoading = false,
                            hasAnswered = hasAnswered,
                            partnerHasAnswered = partnerHasAnswered
                        )
                    }
                }
            }
        }
    }
    
    fun submitAnswer(answer: String) {
        val currentPairId = pairId ?: return
        
        viewModelScope.launch {
            when (promptsRepository.answerPrompt(currentPairId, answer)) {
                is Result.Error -> {
                    _promptsState.update { it.copy(error = "Failed to submit answer") }
                }
                else -> {}
            }
        }
    }
    
    fun clearError() {
        _promptsState.update { it.copy(error = null) }
    }
}
