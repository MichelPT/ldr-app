package com.ldrconnect.app.ui.moments

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ldrconnect.app.data.repository.MomentsRepository
import com.ldrconnect.app.data.repository.PairingRepository
import com.ldrconnect.app.utils.Result
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MomentsViewModel @Inject constructor(
    private val momentsRepository: MomentsRepository,
    private val pairingRepository: PairingRepository
) : ViewModel() {
    
    private val _momentsState = MutableStateFlow(MomentsState())
    val momentsState: StateFlow<MomentsState> = _momentsState.asStateFlow()
    
    private var pairId: String? = null
    
    init {
        viewModelScope.launch {
            pairId = pairingRepository.getCurrentPairId()
            pairId?.let { id ->
                momentsRepository.getMoments(id).collect { moments ->
                    _momentsState.update { it.copy(moments = moments, isLoading = false) }
                }
            }
        }
    }
    
    fun uploadMoment(imageUri: Uri, caption: String) {
        val currentPairId = pairId ?: return
        
        viewModelScope.launch {
            _momentsState.update { it.copy(isUploading = true) }
            
            when (momentsRepository.uploadMoment(currentPairId, imageUri, caption)) {
                is Result.Success -> {
                    _momentsState.update { it.copy(isUploading = false) }
                }
                is Result.Error -> {
                    _momentsState.update { 
                        it.copy(
                            isUploading = false,
                            error = "Failed to upload moment"
                        )
                    }
                }
                else -> {}
            }
        }
    }
    
    fun deleteMoment(momentId: String, imageUrl: String) {
        val currentPairId = pairId ?: return
        
        viewModelScope.launch {
            when (momentsRepository.deleteMoment(currentPairId, momentId, imageUrl)) {
                is Result.Error -> {
                    _momentsState.update { it.copy(error = "Failed to delete moment") }
                }
                else -> {}
            }
        }
    }
    
    fun clearError() {
        _momentsState.update { it.copy(error = null) }
    }
}
