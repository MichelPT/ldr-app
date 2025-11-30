package com.ldrconnect.app.ui.calendar

import com.ldrconnect.app.domain.model.Event

data class CalendarState(
    val events: List<Event> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val userTimezone: String = "",
    val partnerTimezone: String = ""
)
