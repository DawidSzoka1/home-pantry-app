package com.dawid.frontend.macro.history.controller

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dawid.frontend.global.apiTools.ApiProvider
import com.dawid.frontend.global.apiTools.handleApiResponse
import com.dawid.frontend.global.cache.MacroGoalsCache
import com.dawid.frontend.macro.service.MacroService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.threeten.bp.LocalDate
import org.threeten.bp.format.DateTimeFormatter

class MacroHistoryViewModel : ViewModel() {

    lateinit var getString: ((Int) -> String)

    private val _state = MutableStateFlow(MacroHistoryState())
    val state: StateFlow<MacroHistoryState> = _state

    private val macroService = ApiProvider.create<MacroService>()
    private val dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")

    private var isDataLoaded = false

    init {
        viewModelScope.launch {
            MacroGoalsCache.goals.collect { goals ->
                _state.update { it.copy(goals = goals) }
            }
        }
    }

    fun loadData() {
        if (isDataLoaded) return
        isDataLoaded = true
        loadGoals()
        loadFullDayLogs()
    }

    fun onToggleCalendar(show: Boolean) {
        _state.update { it.copy(showCalendarDialog = show) }
    }

    fun onDateRangeSelected(start: LocalDate, end: LocalDate) {
        _state.update {
            it.copy(
                start = start,
                end = end,
                showCalendarDialog = false
            )
        }
        loadFullDayLogs()
    }

    fun selectTab(tab: String) {
        _state.update { it.copy(selectedTab = tab) }
    }

    private fun loadGoals() {
        viewModelScope.launch {
            MacroGoalsCache.loadIfNeeded(getString)
        }
    }

    private fun loadFullDayLogs() {
        val startStr = _state.value.start.format(dateFormatter)
        val endStr = _state.value.end.format(dateFormatter)

        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            handleApiResponse(
                call = {
                    macroService.getFullDayLogsByDateRange(
                        dateFrom = startStr,
                        dateTo = endStr
                    )
                },
                onSuccess = { wrapper ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            fullDayLogs = wrapper.data.sortedBy { log -> log.date }
                        )
                    }
                },
                getString = getString,
                onError = { error ->
                    _state.update { it.copy(isLoading = false, error = error) }
                },
                onNotFound = {
                    _state.update {
                        it.copy(isLoading = false, fullDayLogs = emptyList())
                    }
                }
            )
        }
    }
}
