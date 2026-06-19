package com.dawid.frontend.global.views.list

import androidx.annotation.StringRes

data class SortOption(
    val key: String,
    @StringRes val labelResId: Int? = null,
    val label: String = ""
) {
    companion object {
        fun none() = SortOption(key = "", label = "Domyślne")
    }
}

data class SortConfig(
    val options: List<SortOption> = emptyList(),
    val selectedKey: String = ""
) {
    val selectedOption: SortOption?
        get() = options.find { it.key == selectedKey }

    fun withSelected(key: String) = copy(selectedKey = key)
}

enum class FilterType {
    TOGGLE,
    SINGLE_SELECT,
    TEXT,
    NUMBER
}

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

data class FilterSelectOption(
    val key: String,
    @StringRes val labelResId: Int? = null,
    val label: String = ""
)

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
