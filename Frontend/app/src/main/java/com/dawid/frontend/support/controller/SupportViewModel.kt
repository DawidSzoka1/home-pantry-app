package com.dawid.frontend.support.controller

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dawid.frontend.global.apiTools.ApiProvider
import com.dawid.frontend.global.apiTools.handleApiResponse
import com.dawid.frontend.support.service.QuestionRequest
import com.dawid.frontend.support.service.SupportService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel for the Support feature.
 * Handles form submission, questions list, and question details.
 */
class SupportViewModel : ViewModel() {

    lateinit var getString: ((Int) -> String)

    private val _state = MutableStateFlow(SupportState())
    val state: StateFlow<SupportState> = _state.asStateFlow()

    private val api = ApiProvider.create<SupportService>()

    // --- Form field updates ---

    fun onFirstNameChange(value: String) {
        _state.update { it.copy(firstName = value) }
    }

    fun onLastNameChange(value: String) {
        _state.update { it.copy(lastName = value) }
    }

    fun onEmailChange(value: String) {
        _state.update { it.copy(email = value) }
    }

    fun onMessageChange(value: String) {
        _state.update { it.copy(message = value) }
    }

    fun onTypeChange(type: String) {
        _state.update { it.copy(selectedType = type) }
    }

    fun clearError() {
        _state.update { it.copy(error = null) }
    }

    fun clearSendSuccess() {
        _state.update { it.copy(sendSuccess = false) }
    }

    /**
     * Submit a new support question via POST /questions/.
     */
    fun sendQuestion() {
        val s = _state.value
        if (s.firstName.isBlank() || s.lastName.isBlank() || s.email.isBlank() || s.message.isBlank()) {
            return
        }

        viewModelScope.launch {
            _state.update { it.copy(isSending = true, error = null) }
            handleApiResponse(
                call = {
                    api.createQuestion(
                        QuestionRequest(
                            firstName = s.firstName,
                            lastName = s.lastName,
                            email = s.email,
                            type = s.selectedType,
                            message = s.message
                        )
                    )
                },
                onSuccess = {
                    _state.update {
                        it.copy(
                            isSending = false,
                            sendSuccess = true,
                            firstName = "",
                            lastName = "",
                            email = "",
                            message = "",
                            selectedType = "GEN"
                        )
                    }
                },
                getString = getString,
                onError = { error ->
                    _state.update { it.copy(isSending = false, error = error) }
                }
            )
        }
    }

    /**
     * Load all user questions via GET /questions/.
     */
    fun loadQuestions() {
        viewModelScope.launch {
            _state.update { it.copy(isLoadingQuestions = true, error = null) }
            handleApiResponse(
                call = { api.getQuestions() },
                onSuccess = { paginated ->
                    _state.update {
                        it.copy(isLoadingQuestions = false, questions = paginated.results)
                    }
                },
                getString = getString,
                onError = { error ->
                    _state.update { it.copy(isLoadingQuestions = false, error = error) }
                }
            )
        }
    }

    /**
     * Load a single question with answers via GET /questions/{id}/.
     */
    fun loadQuestionDetail(questionId: Int) {
        viewModelScope.launch {
            _state.update { it.copy(isLoadingDetail = true, error = null, selectedQuestion = null) }
            handleApiResponse(
                call = { api.getQuestion(questionId) },
                onSuccess = { question ->
                    _state.update {
                        it.copy(isLoadingDetail = false, selectedQuestion = question)
                    }
                },
                getString = getString,
                onError = { error ->
                    _state.update { it.copy(isLoadingDetail = false, error = error) }
                }
            )
        }
    }
}
