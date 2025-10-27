package com.dawid.frontend.index.v2.controller

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.serialization.*
import kotlinx.serialization.json.Json


class WidgetRepository(private val context: Context) {

    private val WIDGETS_KEY = stringPreferencesKey("widgets_config")

    suspend fun saveConfig(widgets: List<WidgetConfig>) {
        val json = Json.encodeToString(
            widgets.map {
                WidgetConfigSerializable(it.type.name, it.title, it.isVisible, it.order)
            }
        )
        context.dataStore.edit { prefs ->
            prefs[WIDGETS_KEY] = json
        }
    }

    suspend fun loadConfig(): List<WidgetConfig> {
        val prefs = context.dataStore.data.firstOrNull() ?: return emptyList()
        val json = prefs[WIDGETS_KEY] ?: return emptyList()
        return Json.decodeFromString<List<WidgetConfigSerializable>>(json)
            .map { WidgetConfig(WidgetType.valueOf(it.type), it.title, it.isVisible, it.order) }
            .sortedBy { it.order }
    }

}