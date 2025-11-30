package com.ldrconnect.app.ui.calendar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ldrconnect.app.data.repository.CalendarRepository
import com.ldrconnect.app.data.repository.PairingRepository
import com.ldrconnect.app.data.repository.UserRepository
import com.ldrconnect.app.utils.Result
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CalendarViewModel @Inject constructor(
    private val calendarRepository: CalendarRepository,
    private val pairingRepository: PairingRepository,
    private val userRepository: UserRepository,
    private val auth: FirebaseAuth
) : ViewModel() {
    
    private val _calendarState = MutableStateFlow(CalendarState())
    val calendarState: StateFlow<CalendarState> = _calendarState.asStateFlow()
    
    private var pairId: String? = null
    
    init {
        viewModelScope.launch {
            pairId = pairingRepository.getCurrentPairId()
            pairId?.let { id ->
                calendarRepository.getEvents(id).collect { events ->
                    _calendarState.update { it.copy(events = events, isLoading = false) }
                }
            }
            
            // Load timezones
            loadTimezones()
        }
    }
    
    private suspend fun loadTimezones() {
        val currentUserId = auth.currentUser?.uid ?: return
        
        when (val userResult = userRepository.getUser(currentUserId)) {
            is Result.Success -> {
                val userTimezone = userResult.data.timezone
                
                when (val partnerResult = userRepository.getPartner(currentUserId)) {
                    is Result.Success -> {
                        val partnerTimezone = partnerResult.data?.timezone ?: ""
                        _calendarState.update {
                            it.copy(
                                userTimezone = userTimezone,
                                partnerTimezone = partnerTimezone
                            )
                        }
                    }
                    else -> {}
                }
            }
            else -> {}
        }
    }
    
    fun addEvent(title: String, date: Long, description: String) {
        val currentPairId = pairId ?: return
        
        viewModelScope.launch {
            when (calendarRepository.addEvent(currentPairId, title, date, description)) {
                is Result.Error -> {
                    _calendarState.update { it.copy(error = "Failed to add event") }
                }
                else -> {}
            }
        }
    }
    
    fun deleteEvent(eventId: String) {
        val currentPairId = pairId ?: return
        
        viewModelScope.launch {
            calendarRepository.deleteEvent(currentPairId, eventId)
        }
    }
    
    fun clearError() {
        _calendarState.update { it.copy(error = null) }
    }
}
