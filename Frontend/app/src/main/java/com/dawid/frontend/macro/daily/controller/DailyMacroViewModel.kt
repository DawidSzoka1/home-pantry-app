package com.dawid.frontend.macro.daily.controller

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class DailyMacroViewModel : ViewModel() {
    private val _dailyMacroState = MutableStateFlow(DailyMacroState())

    val dailyMacroState: StateFlow<DailyMacroState> = _dailyMacroState.asStateFlow()

    fun updateState(update: DailyMacroState.() -> DailyMacroState) {
        _dailyMacroState.value = _dailyMacroState.value.update()
    }

}