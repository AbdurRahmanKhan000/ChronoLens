package com.example.data

import android.content.ContentResolver
import android.content.ContentUris
import android.content.Context
import android.database.Cursor
import android.media.ExifInterface
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import com.example.model.AlbumInfo
import com.example.model.DayKey
import com.example.model.DaySection
import com.example.model.MediaExifDetails
import com.example.model.MediaItem
import com.example.model.MediaType
import com.example.model.PeriodSummary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class DeviceMediaRepository(context: Context) {
  private val contentResolver: ContentResolver = context.applicationContext.contentResolver

  suspend fun queryAllMedia(): List<MediaItem> =
    withContext(Dispatchers.IO) {
      val images =
        queryCollection(
          collectionUri = MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
          mediaType = MediaType.PHOTO,
          dateTakenColumn = MediaStore.Images.ImageColumns.DATE_TAKEN,
          bucketIdColumn = MediaStore.Images.ImageColumns.BUCKET_ID,
          bucketColumn = MediaStore.Images.ImageColumns.BUCKET_DISPLAY_NAME,
          includeDuration = false,
          selection = null,
          selectionArgs = null,
          startMs = null,
          endMs = null,
        )
      val videos =
        queryCollection(
          collectionUri = MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
          mediaType = MediaType.VIDEO,
          dateTakenColumn = MediaStore.Video.VideoColumns.DATE_TAKEN,
          bucketIdColumn = MediaStore.Video.VideoColumns.BUCKET_ID,
          bucketColumn = MediaStore.Video.VideoColumns.BUCKET_DISPLAY_NAME,
          includeDuration = true,
          selection = null,
          selectionArgs = null,
          startMs = null,
          endMs = null,
        )
      (images + videos).sortedByDescending { it.timestampMs }
    }

  suspend fun queryMediaForPeriod(startDate: DayKey, endDate: DayKey): List<MediaItem> =
    withContext(Dispatchers.IO) {
      val startMs = startDate.startOfDayMs()
      val endMs = endDate.endOfDayExclusiveMs()
      val startSec = startMs / 1000L
      val endSec = (endMs + 999L) / 1000L

      val images =
        queryCollectionForRange(
          collectionUri = MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
          mediaType = MediaType.PHOTO,
          dateTakenColumn = MediaStore.Images.ImageColumns.DATE_TAKEN,
          bucketIdColumn = MediaStore.Images.ImageColumns.BUCKET_ID,
          bucketColumn = MediaStore.Images.ImageColumns.BUCKET_DISPLAY_NAME,
          includeDuration = false,
          startMs = startMs,
          endMs = endMs,
          startSec = startSec,
          endSec = endSec,
        )

      val videos =
        queryCollectionForRange(
          collectionUri = MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
          mediaType = MediaType.VIDEO,
          dateTakenColumn = MediaStore.Video.VideoColumns.DATE_TAKEN,
          bucketIdColumn = MediaStore.Video.VideoColumns.BUCKET_ID,
          bucketColumn = MediaStore.Video.VideoColumns.BUCKET_DISPLAY_NAME,
          includeDuration = true,
          startMs = startMs,
          endMs = endMs,
          startSec = startSec,
          endSec = endSec,
        )

      (images + videos).sortedByDescending { it.timestampMs }
    }

  suspend fun queryMediaForAlbum(bucketId: String): List<MediaItem> =
    withContext(Dispatchers.IO) {
      val images =
        queryCollection(
          collectionUri = MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
          mediaType = MediaType.PHOTO,
          dateTakenColumn = MediaStore.Images.ImageColumns.DATE_TAKEN,
          bucketIdColumn = MediaStore.Images.ImageColumns.BUCKET_ID,
          bucketColumn = MediaStore.Images.ImageColumns.BUCKET_DISPLAY_NAME,
          includeDuration = false,
          selection = "${MediaStore.Images.ImageColumns.BUCKET_ID} = ?",
          selectionArgs = arrayOf(bucketId),
          startMs = null,
          endMs = null,
        )
      val videos =
        queryCollection(
          collectionUri = MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
          mediaType = MediaType.VIDEO,
          dateTakenColumn = MediaStore.Video.VideoColumns.DATE_TAKEN,
          bucketIdColumn = MediaStore.Video.VideoColumns.BUCKET_ID,
          bucketColumn = MediaStore.Video.VideoColumns.BUCKET_DISPLAY_NAME,
          includeDuration = true,
          selection = "${MediaStore.Video.VideoColumns.BUCKET_ID} = ?",
          selectionArgs = arrayOf(bucketId),
          startMs = null,
          endMs = null,
        )
      (images + videos).sortedByDescending { it.timestampMs }
    }

  suspend fun queryAlbums(): List<AlbumInfo> =
    withContext(Dispatchers.IO) {
      val allItems = queryAllMedia()
      allItems
        .groupBy { it.bucketId }
        .mapNotNull { (bucketId, items) ->
          val sorted = items.sortedByDescending { it.timestampMs }
          val cover = sorted.firstOrNull() ?: return@mapNotNull null
          val photos = sorted.count { it.mediaType == MediaType.PHOTO }
          val videos = sorted.size - photos
          AlbumInfo(
            bucketId = bucketId,
            name = cover.bucketName,
            itemCount = sorted.size,
            photoCount = photos,
            videoCount = videos,
            totalSizeBytes = sorted.sumOf { it.sizeBytes },
            coverItem = cover,
          )
        }
        .sortedByDescending { it.coverItem.timestampMs }
    }

  suspend fun findLatestMediaDay(): DayKey? =
    withContext(Dispatchers.IO) {
      val latestImageMs =
        queryLatestTimestamp(
          collectionUri = MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
          dateTakenColumn = MediaStore.Images.ImageColumns.DATE_TAKEN,
        )
      val latestVideoMs =
        queryLatestTimestamp(
          collectionUri = MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
          dateTakenColumn = MediaStore.Video.VideoColumns.DATE_TAKEN,
        )
      val bestMs = listOfNotNull(latestImageMs, latestVideoMs).maxOrNull() ?: return@withContext null
      DayKey.fromLocalEpochMs(bestMs)
    }

  suspend fun loadExifDetails(item: MediaItem): MediaExifDetails =
    withContext(Dispatchers.IO) {
      val relativePath = queryRelativePath(item.contentUri)
      if (item.mediaType != MediaType.PHOTO) {
        return@withContext MediaExifDetails(
          cameraMakeModel = null,
          aperture = null,
          shutterSpeed = null,
          iso = null,
          focalLength = null,
          hasLocation = false,
          relativePath = relativePath,
        )
      }

      runCatching {
        contentResolver.openInputStream(item.contentUri)?.use { stream ->
          val exif = ExifInterface(stream)
          val make = exif.getAttribute(ExifInterface.TAG_MAKE)?.trim()?.takeIf { it.isNotEmpty() }
          val model = exif.getAttribute(ExifInterface.TAG_MODEL)?.trim()?.takeIf { it.isNotEmpty() }
          val camera =
            when {
              make != null && model != null ->
                if (model.startsWith(make, ignoreCase = true)) model else "$make $model"
              model != null -> model
              else -> make
            }

          val fNumber = exif.getAttribute(ExifInterface.TAG_F_NUMBER)?.toDoubleOrNull()
          val aperture = fNumber?.let { String.format(java.util.Locale.US, "f/%.1f", it) }

          val exposureRaw = exif.getAttribute(ExifInterface.TAG_EXPOSURE_TIME)?.toDoubleOrNull()
          val shutterSpeed = exposureRaw?.let(::formatShutterSpeed)

          @Suppress("DEPRECATION")
          val iso =
            (exif.getAttribute(ExifInterface.TAG_ISO_SPEED_RATINGS)
              ?: exif.getAttribute("PhotographicSensitivity"))
              ?.trim()
              ?.takeIf { it.isNotEmpty() }
              ?.let { "ISO $it" }

          val focalRaw = exif.getAttribute(ExifInterface.TAG_FOCAL_LENGTH)
          val focalLength = parseRationalDouble(focalRaw)?.let {
            if (it % 1.0 == 0.0) "${it.toInt()} mm"
            else String.format(java.util.Locale.US, "%.1f mm", it)
          }

          val hasLocation =
            !exif.getAttribute(ExifInterface.TAG_GPS_LATITUDE).isNullOrBlank() &&
              !exif.getAttribute(ExifInterface.TAG_GPS_LONGITUDE).isNullOrBlank()

          MediaExifDetails(
            cameraMakeModel = camera,
            aperture = aperture,
            shutterSpeed = shutterSpeed,
            iso = iso,
            focalLength = focalLength,
            hasLocation = hasLocation,
            relativePath = relativePath,
          )
        }
      }.getOrNull()
        ?: MediaExifDetails(
          cameraMakeModel = null,
          aperture = null,
          shutterSpeed = null,
          iso = null,
          focalLength = null,
          hasLocation = false,
          relativePath = relativePath,
        )
    }

  private fun queryCollectionForRange(
    collectionUri: Uri,
    mediaType: MediaType,
    dateTakenColumn: String,
    bucketIdColumn: String,
    bucketColumn: String,
    includeDuration: Boolean,
    startMs: Long,
    endMs: Long,
    startSec: Long,
    endSec: Long,
  ): List<MediaItem> {
    val selection =
      "($dateTakenColumn >= ? AND $dateTakenColumn < ?) OR " +
        "(($dateTakenColumn IS NULL OR $dateTakenColumn <= 0) AND " +
        "((${MediaStore.MediaColumns.DATE_MODIFIED} >= ? AND ${MediaStore.MediaColumns.DATE_MODIFIED} < ?) OR " +
        "(${MediaStore.MediaColumns.DATE_MODIFIED} <= 0 AND ${MediaStore.MediaColumns.DATE_ADDED} >= ? AND ${MediaStore.MediaColumns.DATE_ADDED} < ?)))"

    val selectionArgs =
      arrayOf(
        startMs.toString(),
        endMs.toString(),
        startSec.toString(),
        endSec.toString(),
        startSec.toString(),
        endSec.toString(),
      )

    return queryCollection(
      collectionUri = collectionUri,
      mediaType = mediaType,
      dateTakenColumn = dateTakenColumn,
      bucketIdColumn = bucketIdColumn,
      bucketColumn = bucketColumn,
      includeDuration = includeDuration,
      selection = selection,
      selectionArgs = selectionArgs,
      startMs = startMs,
      endMs = endMs,
    )
  }

  private fun queryCollection(
    collectionUri: Uri,
    mediaType: MediaType,
    dateTakenColumn: String,
    bucketIdColumn: String,
    bucketColumn: String,
    includeDuration: Boolean,
    selection: String?,
    selectionArgs: Array<String>?,
    startMs: Long?,
    endMs: Long?,
  ): List<MediaItem> {
    val projection = buildList {
      add(MediaStore.MediaColumns._ID)
      add(MediaStore.MediaColumns.DISPLAY_NAME)
      add(dateTakenColumn)
      add(MediaStore.MediaColumns.DATE_MODIFIED)
      add(MediaStore.MediaColumns.DATE_ADDED)
      add(MediaStore.MediaColumns.SIZE)
      add(MediaStore.MediaColumns.WIDTH)
      add(MediaStore.MediaColumns.HEIGHT)
      add(MediaStore.MediaColumns.MIME_TYPE)
      add(bucketIdColumn)
      add(bucketColumn)
      if (includeDuration) {
        add(MediaStore.Video.VideoColumns.DURATION)
      }
    }.toTypedArray()

    val sortOrder = "$dateTakenColumn DESC, ${MediaStore.MediaColumns.DATE_MODIFIED} DESC"
    val results = mutableListOf<MediaItem>()

    runCatching {
      contentResolver.query(collectionUri, projection, selection, selectionArgs, sortOrder)?.use { cursor ->
        val idCol = cursor.getColumnIndexOrThrow(MediaStore.MediaColumns._ID)
        val nameCol = cursor.getColumnIndex(MediaStore.MediaColumns.DISPLAY_NAME)
        val takenCol = cursor.getColumnIndex(dateTakenColumn)
        val modifiedCol = cursor.getColumnIndex(MediaStore.MediaColumns.DATE_MODIFIED)
        val addedCol = cursor.getColumnIndex(MediaStore.MediaColumns.DATE_ADDED)
        val sizeCol = cursor.getColumnIndex(MediaStore.MediaColumns.SIZE)
        val widthCol = cursor.getColumnIndex(MediaStore.MediaColumns.WIDTH)
        val heightCol = cursor.getColumnIndex(MediaStore.MediaColumns.HEIGHT)
        val mimeCol = cursor.getColumnIndex(MediaStore.MediaColumns.MIME_TYPE)
        val bucketIdCol = cursor.getColumnIndex(bucketIdColumn)
        val bucketCol = cursor.getColumnIndex(bucketColumn)
        val durationCol =
          if (includeDuration) cursor.getColumnIndex(MediaStore.Video.VideoColumns.DURATION) else -1

        while (cursor.moveToNext()) {
          val id = cursor.getLong(idCol)
          val effectiveMs = resolveEffectiveTimestampMs(cursor, takenCol, modifiedCol, addedCol)
          if (startMs != null && endMs != null && effectiveMs !in startMs until endMs) continue

          val uri = ContentUris.withAppendedId(collectionUri, id)
          val displayName =
            cursor.safeString(nameCol)?.takeIf { it.isNotBlank() }
              ?: if (mediaType == MediaType.PHOTO) "Photo $id" else "Video $id"
          val bucketName =
            cursor.safeString(bucketCol)?.takeIf { it.isNotBlank() } ?: "Gallery"
          val bucketId =
            cursor.safeString(bucketIdCol)?.takeIf { it.isNotBlank() } ?: bucketName
          val mimeType =
            cursor.safeString(mimeCol)?.takeIf { it.isNotBlank() }
              ?: if (mediaType == MediaType.PHOTO) "image/*" else "video/*"

          results.add(
            MediaItem(
              id = id,
              contentUri = uri,
              mediaType = mediaType,
              displayName = displayName,
              timestampMs = effectiveMs,
              dayKey = DayKey.fromLocalEpochMs(effectiveMs),
              sizeBytes = cursor.safeLong(sizeCol).coerceAtLeast(0L),
              durationMs = if (durationCol >= 0) cursor.safeLong(durationCol).coerceAtLeast(0L) else 0L,
              width = cursor.safeInt(widthCol).coerceAtLeast(0),
              height = cursor.safeInt(heightCol).coerceAtLeast(0),
              bucketId = bucketId,
              bucketName = bucketName,
              mimeType = mimeType,
            )
          )
        }
      }
    }
    return results
  }

  private fun queryLatestTimestamp(collectionUri: Uri, dateTakenColumn: String): Long? {
    val projection =
      arrayOf(
        dateTakenColumn,
        MediaStore.MediaColumns.DATE_MODIFIED,
        MediaStore.MediaColumns.DATE_ADDED,
      )
    val sortOrder = "${MediaStore.MediaColumns.DATE_MODIFIED} DESC"
    return runCatching {
      contentResolver.query(collectionUri, projection, null, null, sortOrder)?.use { cursor ->
        if (cursor.moveToFirst()) {
          val takenCol = cursor.getColumnIndex(dateTakenColumn)
          val modifiedCol = cursor.getColumnIndex(MediaStore.MediaColumns.DATE_MODIFIED)
          val addedCol = cursor.getColumnIndex(MediaStore.MediaColumns.DATE_ADDED)
          resolveEffectiveTimestampMs(cursor, takenCol, modifiedCol, addedCol).takeIf { it > 0L }
        } else {
          null
        }
      }
    }.getOrNull()
  }

  private fun queryRelativePath(uri: Uri): String? {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return null
    return runCatching {
      contentResolver.query(
        uri,
        arrayOf(MediaStore.MediaColumns.RELATIVE_PATH),
        null,
        null,
        null,
      )?.use { cursor ->
        if (cursor.moveToFirst()) {
          val col = cursor.getColumnIndex(MediaStore.MediaColumns.RELATIVE_PATH)
          cursor.safeString(col)?.trimEnd('/')
        } else {
          null
        }
      }
    }.getOrNull()
  }

  private fun resolveEffectiveTimestampMs(
    cursor: Cursor,
    takenCol: Int,
    modifiedCol: Int,
    addedCol: Int,
  ): Long {
    val taken = cursor.safeLong(takenCol)
    if (taken > 0L) return taken
    val modified = cursor.safeLong(modifiedCol)
    if (modified > 0L) return modified * 1000L
    val added = cursor.safeLong(addedCol)
    if (added > 0L) return added * 1000L
    return 0L
  }

  private fun Cursor.safeLong(columnIndex: Int): Long =
    if (columnIndex >= 0 && !isNull(columnIndex)) getLong(columnIndex) else 0L

  private fun Cursor.safeInt(columnIndex: Int): Int =
    if (columnIndex >= 0 && !isNull(columnIndex)) getInt(columnIndex) else 0

  private fun Cursor.safeString(columnIndex: Int): String? =
    if (columnIndex >= 0 && !isNull(columnIndex)) getString(columnIndex) else null

  private fun parseRationalDouble(raw: String?): Double? {
    if (raw.isNullOrBlank()) return null
    val parts = raw.split("/")
    return if (parts.size == 2) {
      val num = parts[0].toDoubleOrNull() ?: return null
      val den = parts[1].toDoubleOrNull() ?: return null
      if (den == 0.0) null else num / den
    } else {
      raw.toDoubleOrNull()
    }
  }

  private fun formatShutterSpeed(seconds: Double): String {
    if (seconds <= 0.0) return ""
    return if (seconds < 1.0) {
      val denominator = kotlin.math.round(1.0 / seconds).toInt().coerceAtLeast(1)
      "1/${denominator} s"
    } else {
      String.format(java.util.Locale.US, "%.1f s", seconds)
    }
  }

  companion object {
    fun buildSummary(items: List<MediaItem>): PeriodSummary {
      if (items.isEmpty()) {
        return PeriodSummary(
          totalCount = 0,
          photoCount = 0,
          videoCount = 0,
          totalSizeBytes = 0L,
          totalVideoDurationMs = 0L,
          earliestTimeMs = null,
          latestTimeMs = null,
          topFolders = emptyList(),
        )
      }
      var photos = 0
      var videos = 0
      var totalSize = 0L
      var totalDuration = 0L
      var minTime = Long.MAX_VALUE
      var maxTime = Long.MIN_VALUE
      val folderCounts = mutableMapOf<String, Int>()

      for (item in items) {
        if (item.mediaType == MediaType.PHOTO) photos++ else videos++
        totalSize += item.sizeBytes
        totalDuration += item.durationMs
        if (item.timestampMs < minTime) minTime = item.timestampMs
        if (item.timestampMs > maxTime) maxTime = item.timestampMs
        folderCounts[item.bucketName] = (folderCounts[item.bucketName] ?: 0) + 1
      }

      val topFolders =
        folderCounts.entries
          .sortedByDescending { it.value }
          .take(3)
          .map { it.key to it.value }

      return PeriodSummary(
        totalCount = items.size,
        photoCount = photos,
        videoCount = videos,
        totalSizeBytes = totalSize,
        totalVideoDurationMs = totalDuration,
        earliestTimeMs = minTime,
        latestTimeMs = maxTime,
        topFolders = topFolders,
      )
    }

    fun groupByDay(items: List<MediaItem>): List<DaySection> {
      if (items.isEmpty()) return emptyList()
      return items
        .groupBy { it.dayKey }
        .entries
        .sortedByDescending { it.key }
        .map { (day, dayItems) ->
          val photos = dayItems.count { it.mediaType == MediaType.PHOTO }
          val videos = dayItems.size - photos
          DaySection(
            day = day,
            items = dayItems.sortedByDescending { it.timestampMs },
            photoCount = photos,
            videoCount = videos,
          )
        }
    }
  }
}
