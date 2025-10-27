package com.dawid.frontend.index.v2.controller

import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.serialization.*
import android.content.Context

enum class WidgetType {
    MACROS, STORAGE, ACTIONS, RECENT, RECIPES
}


data class WidgetConfig(
    val type: WidgetType,
    val title: String,
    val isVisible: Boolean = true,
    val order: Int = 0
)


val Context.dataStore by preferencesDataStore(name = "user_widgets")

@Serializable
data class WidgetConfigSerializable(
    val type: String,
    val title: String,
    val isVisible: Boolean,
    val order: Int
)
