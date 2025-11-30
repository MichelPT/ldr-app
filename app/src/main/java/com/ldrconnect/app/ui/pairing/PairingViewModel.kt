package com.ldrconnect.app.ui.pairing

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ldrconnect.app.data.repository.PairingRepository
import com.ldrconnect.app.utils.Result
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PairingViewModel @Inject constructor(
    private val pairingRepository: PairingRepository
) : ViewModel() {
    
    private val _pairingState = MutableStateFlow<PairingState>(PairingState.Initial)
    val pairingState: StateFlow<PairingState> = _pairingState.asStateFlow()
    
    fun generateCode() {
        viewModelScope.launch {
            _pairingState.value = PairingState.Loading
            when (val result = pairingRepository.generatePairingCode()) {
                is Result.Success -> {
                    _pairingState.value = PairingState.CodeGenerated(result.data)
                }
                is Result.Error -> {
                    _pairingState.value = PairingState.Error(
                        result.exception.message ?: "Failed to generate code"
                    )
                }
                else -> {}
            }
        }
    }
    
    fun pairWithCode(code: String) {
        viewModelScope.launch {
            _pairingState.value = PairingState.Loading
            when (val result = pairingRepository.pairWithCode(code)) {
                is Result.Success -> {
                    _pairingState.value = PairingState.Paired
                }
                is Result.Error -> {
                    _pairingState.value = PairingState.Error(
                        result.exception.message ?: "Failed to pair"
                    )
                }
                else -> {}
            }
        }
    }
    
    fun resetState() {
        _pairingState.value = PairingState.Initial
    }
}
