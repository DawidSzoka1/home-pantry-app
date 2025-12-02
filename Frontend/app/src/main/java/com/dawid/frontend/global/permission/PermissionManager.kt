package com.dawid.frontend.global.permission

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build

object PermissionManager {

    fun getCameraPermission(): String = Manifest.permission.CAMERA

    fun hasCameraPermission(context: Context): Boolean {
        val permission = getCameraPermission()
        return context.checkSelfPermission(permission) == PackageManager.PERMISSION_GRANTED
    }

    fun getImagePermission(): String {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Manifest.permission.READ_MEDIA_IMAGES
        }else {
            Manifest.permission.READ_EXTERNAL_STORAGE
        }
    }

    fun hasImagePermission(context: Context): Boolean {
        val permission = getImagePermission()
        return context.checkSelfPermission(permission) == PackageManager.PERMISSION_GRANTED
    }
}