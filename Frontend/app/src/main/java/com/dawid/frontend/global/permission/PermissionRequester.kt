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
    val cameraPermissionGranted by permissionDataStore.cameraPermissionGranted.collectAsState(initial = false)
    val cameraPermissionAsked by permissionDataStore.cameraPermissionAskedOnce.collectAsState(initial = false)

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        scope.launch {
            permissionDataStore.setImagePermissionGranted(isGranted)
            permissionDataStore.setImagePermissionAskedOnce(true)
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        scope.launch {
            permissionDataStore.setCameraPermissionGranted(granted)
            permissionDataStore.setCameraPermissionAskedOnce(true)
        }
    }

    LaunchedEffect(Unit) {
        // IMAGE
        val hasImage = PermissionManager.hasImagePermission(context)
        if (hasImage && !permissionGranted) {
            permissionDataStore.setImagePermissionGranted(true)
        }
        if (!imagePermissionAsked && !hasImage) {
            launcher.launch(PermissionManager.getImagePermission())
        }

        // CAMERA
        val hasCamera = PermissionManager.hasCameraPermission(context)
        if (hasCamera && !cameraPermissionGranted) {
            permissionDataStore.setCameraPermissionGranted(true)
        }
        if (!cameraPermissionAsked && !hasCamera) {
            cameraLauncher.launch(PermissionManager.getCameraPermission())
        }
    }
}