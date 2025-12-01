package com.dawid.frontend.macro.history.controller

import org.threeten.bp.LocalDate

data class MacroHistoryState(
    val start: LocalDate = LocalDate.now().minusDays(7),
    val end: LocalDate = LocalDate.now(),
    val showCalendarDialog: Boolean = false,
    val selectedTab: String = "list"
)
