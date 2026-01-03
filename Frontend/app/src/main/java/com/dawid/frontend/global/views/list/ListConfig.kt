package com.dawid.frontend.global.views.list

import androidx.annotation.StringRes

/**
 * Configuration for a sort option.
 *
 * @param key The API parameter value (e.g., "-created_at", "name")
 * @param labelResId String resource ID for the label
 * @param label Fallback label if no resource
 */
data class SortOption(
    val key: String,
    @StringRes val labelResId: Int? = null,
    val label: String = ""
) {
    companion object {
        fun none() = SortOption(key = "", label = "Domyślne")
    }
}

/**
 * Configuration for sorting in a list.
 *
 * @param options Available sort options
 * @param selectedKey Currently selected sort key
 */
data class SortConfig(
    val options: List<SortOption> = emptyList(),
    val selectedKey: String = ""
) {
    val selectedOption: SortOption?
        get() = options.find { it.key == selectedKey }

    fun withSelected(key: String) = copy(selectedKey = key)
}

/**
 * Types of filter inputs.
 */
enum class FilterType {
    TOGGLE,      // Boolean switch
    SINGLE_SELECT, // Radio buttons
    TEXT,        // Text input
    NUMBER       // Number input
}

/**
 * Configuration for a single filter.
 *
 * @param key The API parameter name
 * @param labelResId String resource ID for the label
 * @param label Fallback label
 * @param type Type of filter input
 * @param options For SINGLE_SELECT: available options
 * @param value Current filter value
 */
data class FilterItem(
    val key: String,
    @StringRes val labelResId: Int? = null,
    val label: String = "",
    val type: FilterType = FilterType.TOGGLE,
    val options: List<FilterSelectOption> = emptyList(),
    val value: Any? = null
) {
    val isActive: Boolean
        get() = when (type) {
            FilterType.TOGGLE -> value == true
            FilterType.SINGLE_SELECT -> value != null
            FilterType.TEXT -> (value as? String)?.isNotBlank() == true
            FilterType.NUMBER -> value != null
        }
}

/**
 * Option for SINGLE_SELECT filter.
 */
data class FilterSelectOption(
    val key: String,
    @StringRes val labelResId: Int? = null,
    val label: String = ""
)

/**
 * Configuration for all filters in a list.
 *
 * @param items List of filter configurations
 */
data class FilterConfig(
    val items: List<FilterItem> = emptyList()
) {
    val activeCount: Int
        get() = items.count { it.isActive }

    val hasActiveFilters: Boolean
        get() = activeCount > 0

    fun getValue(key: String): Any? = items.find { it.key == key }?.value

    fun withValue(key: String, value: Any?): FilterConfig {
        return copy(
            items = items.map {
                if (it.key == key) it.copy(value = value)
                else it
            }
        )
    }

    fun toQueryMap(): Map<String, Any?> {
        return items.filter { it.isActive }
            .associate { it.key to it.value }
    }

    fun clear(): FilterConfig = copy(
        items = items.map { it.copy(value = null) }
    )
}

/**
 * Combined list configuration for sort and filter.
 */
data class ListConfiguration(
    val sortConfig: SortConfig = SortConfig(),
    val filterConfig: FilterConfig = FilterConfig()
) {
    fun withSort(key: String) = copy(sortConfig = sortConfig.withSelected(key))

    fun withFilter(key: String, value: Any?) = copy(
        filterConfig = filterConfig.withValue(key, value)
    )

    fun clearFilters() = copy(filterConfig = filterConfig.clear())
}
