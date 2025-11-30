package com.ldrconnect.app.ui.pairing

sealed class PairingState {
    object Initial : PairingState()
    object Loading : PairingState()
    data class CodeGenerated(val code: String) : PairingState()
    object Paired : PairingState()
    data class Error(val message: String) : PairingState()
}
