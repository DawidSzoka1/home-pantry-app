package com.dawid.frontend.global.permission

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.launch

@Composable
fun PermissionRequester(permissionDataStore: PermissionDataStore) {
    val context = LocalContext.current
    val permission = PermissionManager.getImagePermission()
    val scope = rememberCoroutineScope()
    val permissionGranted by permissionDataStore.imagePermissionGranted.collectAsState(initial = false)
    val imagePermissionAsked by permissionDataStore.imagePermissionAskedOnce.collectAsState(initial = false)

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        scope.launch {
            permissionDataStore.setImagePermissionGranted(isGranted)
            permissionDataStore.setImagePermissionAskedOnce(true)
        }
    }

    LaunchedEffect(Unit) {
        val hasSystemPermission = PermissionManager.hasImagePermission(context)
        if (hasSystemPermission && !permissionGranted) {
            permissionDataStore.setImagePermissionGranted(true)
        }
        if (!imagePermissionAsked && !hasSystemPermission) {
            launcher.launch(permission)
        }
    }
}