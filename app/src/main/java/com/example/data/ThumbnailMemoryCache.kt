package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.graphics.Matrix
import android.media.ExifInterface
import android.os.Build
import android.os.CancellationSignal
import android.provider.MediaStore
import android.util.LruCache
import android.util.Size
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.example.model.MediaItem
import com.example.model.MediaType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object ThumbnailMemoryCache {
  private val maxMemoryKb = (Runtime.getRuntime().maxMemory() / 1024L).toInt()
  private val cacheSizeKb = (maxMemoryKb / 8).coerceIn(8 * 1024, 32 * 1024)

  private val cache =
    object : LruCache<String, ImageBitmap>(cacheSizeKb) {
      override fun sizeOf(key: String, value: ImageBitmap): Int {
        val bytes = value.width.toLong() * value.height.toLong() * 4L
        return (bytes / 1024L).toInt().coerceAtLeast(1)
      }
    }

  suspend fun loadThumbnail(
    context: Context,
    item: MediaItem,
    sizePx: Int = 360,
  ): ImageBitmap? {
    val key = "${item.mediaType}_${item.id}_$sizePx"
    cache.get(key)?.let { return it }

    return withContext(Dispatchers.IO) {
      cache.get(key)?.let { return@withContext it }

      val bitmap: Bitmap? =
        runCatching {
          if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val signal = CancellationSignal()
            context.contentResolver.loadThumbnail(item.contentUri, Size(sizePx, sizePx), signal)
          } else {
            @Suppress("DEPRECATION")
            when (item.mediaType) {
              MediaType.PHOTO ->
                MediaStore.Images.Thumbnails.getThumbnail(
                  context.contentResolver,
                  item.id,
                  MediaStore.Images.Thumbnails.MINI_KIND,
                  null,
                )
              MediaType.VIDEO ->
                MediaStore.Video.Thumbnails.getThumbnail(
                  context.contentResolver,
                  item.id,
                  MediaStore.Video.Thumbnails.MINI_KIND,
                  null,
                )
            }
          }
        }.getOrNull()

      bitmap?.asImageBitmap()?.also { imageBitmap ->
        cache.put(key, imageBitmap)
      }
    }
  }

  suspend fun loadFullPhoto(
    context: Context,
    item: MediaItem,
    maxEdgePx: Int = 2048,
  ): ImageBitmap? =
    withContext(Dispatchers.IO) {
      runCatching {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
          val source = ImageDecoder.createSource(context.contentResolver, item.contentUri)
          ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
            val srcWidth = info.size.width
            val srcHeight = info.size.height
            val maxDim = maxOf(srcWidth, srcHeight)
            if (maxDim > maxEdgePx && maxDim > 0) {
              val ratio = maxEdgePx.toFloat() / maxDim.toFloat()
              decoder.setTargetSize(
                (srcWidth * ratio).toInt().coerceAtLeast(1),
                (srcHeight * ratio).toInt().coerceAtLeast(1),
              )
            }
            decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
          }.asImageBitmap()
        } else {
          decodeLegacyOrientedBitmap(context, item, maxEdgePx)?.asImageBitmap()
        }
      }.getOrNull()
    }

  private fun decodeLegacyOrientedBitmap(
    context: Context,
    item: MediaItem,
    maxEdgePx: Int,
  ): Bitmap? {
    val resolver = context.contentResolver
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    resolver.openInputStream(item.contentUri)?.use { BitmapFactory.decodeStream(it, null, bounds) }

    var inSampleSize = 1
    val maxDim = maxOf(bounds.outWidth, bounds.outHeight)
    while (maxDim / inSampleSize > maxEdgePx) {
      inSampleSize *= 2
    }

    val decodeOpts = BitmapFactory.Options().apply { this.inSampleSize = inSampleSize }
    val rawBitmap =
      resolver.openInputStream(item.contentUri)?.use { BitmapFactory.decodeStream(it, null, decodeOpts) }
        ?: return null

    val orientation =
      resolver.openInputStream(item.contentUri)?.use { stream ->
        ExifInterface(stream).getAttributeInt(
          ExifInterface.TAG_ORIENTATION,
          ExifInterface.ORIENTATION_NORMAL,
        )
      } ?: ExifInterface.ORIENTATION_NORMAL

    val matrix = Matrix()
    when (orientation) {
      ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
      ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
      ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
      ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.postScale(-1f, 1f)
      ExifInterface.ORIENTATION_FLIP_VERTICAL -> matrix.postScale(1f, -1f)
      else -> return rawBitmap
    }
    return Bitmap.createBitmap(rawBitmap, 0, 0, rawBitmap.width, rawBitmap.height, matrix, true)
  }
}
