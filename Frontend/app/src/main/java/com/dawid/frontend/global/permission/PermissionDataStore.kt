package com.dawid.frontend.global.permission

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.permissionStore by preferencesDataStore(name = "permissions")

class PermissionDataStore(private val context: Context) {
    companion object {
        private val IMAGE_PERMISSION_GRANTED = booleanPreferencesKey("image_permission_granted")
        private val IMAGE_PERMISSION_ASKED_ONCE =
            booleanPreferencesKey("image_permission_asked_once")
    }

    val imagePermissionGranted: Flow<Boolean> = context.permissionStore.data
        .map { preferences -> preferences[IMAGE_PERMISSION_GRANTED] ?: false }


    val imagePermissionAskedOnce: Flow<Boolean> = context.permissionStore.data
        .map { preferences -> preferences[IMAGE_PERMISSION_ASKED_ONCE] ?: false }

    suspend fun setImagePermissionGranted(granted: Boolean) {
        context.permissionStore.edit { prefs ->
            prefs[IMAGE_PERMISSION_GRANTED] = granted
        }
    }

    suspend fun setImagePermissionAskedOnce(asked: Boolean) {
        context.permissionStore.edit { prefs ->
            prefs[IMAGE_PERMISSION_ASKED_ONCE] = asked
        }
    }
}