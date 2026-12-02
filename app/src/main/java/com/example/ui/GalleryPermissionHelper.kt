package com.example.ui

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat

enum class GalleryPermissionStatus {
  FULL_ACCESS,
  PARTIAL_ACCESS,
  DENIED,
}

object GalleryPermissionHelper {
  fun requiredPermissions(): Array<String> {
    return when {
      Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE ->
        arrayOf(
          Manifest.permission.READ_MEDIA_IMAGES,
          Manifest.permission.READ_MEDIA_VIDEO,
          Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED,
        )
      Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU ->
        arrayOf(
          Manifest.permission.READ_MEDIA_IMAGES,
          Manifest.permission.READ_MEDIA_VIDEO,
        )
      else -> arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE)
    }
  }

  fun evaluateStatus(context: Context): GalleryPermissionStatus {
    return when {
      Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE -> {
        val hasImages = context.isGranted(Manifest.permission.READ_MEDIA_IMAGES)
        val hasVideo = context.isGranted(Manifest.permission.READ_MEDIA_VIDEO)
        val hasSelected = context.isGranted(Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED)
        when {
          hasImages || hasVideo -> GalleryPermissionStatus.FULL_ACCESS
          hasSelected -> GalleryPermissionStatus.PARTIAL_ACCESS
          else -> GalleryPermissionStatus.DENIED
        }
      }
      Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU -> {
        val hasImages = context.isGranted(Manifest.permission.READ_MEDIA_IMAGES)
        val hasVideo = context.isGranted(Manifest.permission.READ_MEDIA_VIDEO)
        if (hasImages || hasVideo) GalleryPermissionStatus.FULL_ACCESS else GalleryPermissionStatus.DENIED
      }
      else -> {
        if (context.isGranted(Manifest.permission.READ_EXTERNAL_STORAGE)) {
          GalleryPermissionStatus.FULL_ACCESS
        } else {
          GalleryPermissionStatus.DENIED
        }
      }
    }
  }

  private fun Context.isGranted(permission: String): Boolean {
    return ContextCompat.checkSelfPermission(this, permission) == PackageManager.PERMISSION_GRANTED
  }
}
