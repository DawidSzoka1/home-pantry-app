package com.dawid.frontend.macro.history.controller

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import org.threeten.bp.LocalDate

class MacroHistoryViewModel: ViewModel() {
    private val _state = MutableStateFlow(MacroHistoryState())
    val state: StateFlow<MacroHistoryState> = _state

    fun onToggleCalendar(show: Boolean) {
        _state.value = _state.value.copy(showCalendarDialog = show)
    }

    fun onDateRangeSelected(start: LocalDate, end: LocalDate) {
        _state.value = _state.value.copy(
            start = start,
            end = end,
            showCalendarDialog = false
        )
    }

    fun selectTab(tab: String) {
        _state.value = _state.value.copy(selectedTab = tab)
    }
}