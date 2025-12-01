package com.dawid.frontend.global.calendar

import org.threeten.bp.format.DateTimeFormatter

object TimeFormat {
    val dayMonthFormat: DateTimeFormatter? = DateTimeFormatter.ofPattern("dd, MMM")
    val fullDateFormat: DateTimeFormatter? = DateTimeFormatter.ofPattern("dd MMM yyyy")
}