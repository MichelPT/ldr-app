package com.ldrconnect.app.ui.prompts

import com.ldrconnect.app.domain.model.DailyPrompt

data class PromptsState(
    val todayPrompt: DailyPrompt? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
    val hasAnswered: Boolean = false,
    val partnerHasAnswered: Boolean = false
)
