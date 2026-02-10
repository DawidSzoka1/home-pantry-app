package com.dawid.frontend.support.controller

import com.dawid.frontend.support.service.Question

/**
 * UI state for the Support form screen.
 */
data class SupportState(
    val error: String? = null,
    val firstName: String = "",
    val lastName: String = "",
    val email: String = "",
    val message: String = "",
    val selectedType: String = "GEN",
    val isSending: Boolean = false,
    val sendSuccess: Boolean = false,
    val isLoadingQuestions: Boolean = false,
    val questions: List<Question> = emptyList(),
    val selectedQuestion: Question? = null,
    val isLoadingDetail: Boolean = false
)
