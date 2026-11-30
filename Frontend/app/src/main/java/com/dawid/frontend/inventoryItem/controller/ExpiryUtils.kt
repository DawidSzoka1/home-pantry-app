package com.dawid.frontend.inventoryItem.controller

import org.threeten.bp.LocalDate
import org.threeten.bp.temporal.ChronoUnit

enum class ExpiryStatus { OK, EXPIRING_SOON, EXPIRED }

fun getExpiryStatus(dateStr: String?): ExpiryStatus {
    if (dateStr == null) return ExpiryStatus.OK
    return try {
        val expiry = LocalDate.parse(dateStr)
        val daysUntil = ChronoUnit.DAYS.between(LocalDate.now(), expiry)
        when {
            daysUntil < 0 -> ExpiryStatus.EXPIRED
            daysUntil <= 3 -> ExpiryStatus.EXPIRING_SOON
            else -> ExpiryStatus.OK
        }
    } catch (e: Exception) {
        ExpiryStatus.OK
    }
}
