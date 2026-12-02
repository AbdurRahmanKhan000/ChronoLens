package com.example.model

import android.net.Uri
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/**
 * API-24-compatible local calendar date representation (month is 1..12).
 */
data class DayKey(
  val year: Int,
  val month: Int,
  val dayOfMonth: Int,
) : Comparable<DayKey> {

  override fun compareTo(other: DayKey): Int {
    if (year != other.year) return year.compareTo(other.year)
    if (month != other.month) return month.compareTo(other.month)
    return dayOfMonth.compareTo(other.dayOfMonth)
  }

  fun startOfDayMs(): Long {
    val cal = Calendar.getInstance()
    cal.set(year, month - 1, dayOfMonth, 0, 0, 0)
    cal.set(Calendar.MILLISECOND, 0)
    return cal.timeInMillis
  }

  fun endOfDayExclusiveMs(): Long = plusDays(1).startOfDayMs()

  fun plusDays(days: Int): DayKey {
    val cal = Calendar.getInstance()
    cal.set(year, month - 1, dayOfMonth, 12, 0, 0)
    cal.set(Calendar.MILLISECOND, 0)
    cal.add(Calendar.DAY_OF_YEAR, days)
    return DayKey(
      year = cal.get(Calendar.YEAR),
      month = cal.get(Calendar.MONTH) + 1,
      dayOfMonth = cal.get(Calendar.DAY_OF_MONTH),
    )
  }

  fun minusDays(days: Int): DayKey = plusDays(-days)

  fun toUtcPickerMillis(): Long {
    val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
    cal.clear()
    cal.set(year, month - 1, dayOfMonth, 0, 0, 0)
    return cal.timeInMillis
  }

  fun formatShort(): String {
    val cal = Calendar.getInstance()
    cal.set(year, month - 1, dayOfMonth, 12, 0, 0)
    val pattern = if (year == today().year) "MMM d" else "MMM d, yyyy"
    return SimpleDateFormat(pattern, Locale.getDefault()).format(cal.time)
  }

  fun formatFull(): String {
    val cal = Calendar.getInstance()
    cal.set(year, month - 1, dayOfMonth, 12, 0, 0)
    return SimpleDateFormat("EEE, MMM d, yyyy", Locale.getDefault()).format(cal.time)
  }

  fun formatDaySectionHeader(): String {
    val todayKey = today()
    return when (this) {
      todayKey -> "Today · ${formatShort()}"
      todayKey.minusDays(1) -> "Yesterday · ${formatShort()}"
      else -> formatFull()
    }
  }

  companion object {
    fun today(): DayKey = fromLocalEpochMs(System.currentTimeMillis())

    fun startOfCurrentMonth(): DayKey {
      val cal = Calendar.getInstance()
      return DayKey(
        year = cal.get(Calendar.YEAR),
        month = cal.get(Calendar.MONTH) + 1,
        dayOfMonth = 1,
      )
    }

    fun fromLocalEpochMs(epochMs: Long): DayKey {
      val cal = Calendar.getInstance()
      cal.timeInMillis = epochMs
      return DayKey(
        year = cal.get(Calendar.YEAR),
        month = cal.get(Calendar.MONTH) + 1,
        dayOfMonth = cal.get(Calendar.DAY_OF_MONTH),
      )
    }

    fun fromUtcPickerMillis(utcMillis: Long): DayKey {
      val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
      cal.timeInMillis = utcMillis
      return DayKey(
        year = cal.get(Calendar.YEAR),
        month = cal.get(Calendar.MONTH) + 1,
        dayOfMonth = cal.get(Calendar.DAY_OF_MONTH),
      )
    }
  }
}

enum class GalleryTab {
  TIMELINE,
  ALBUMS,
}

enum class MediaType {
  PHOTO,
  VIDEO,
}

enum class MediaFilter {
  ALL,
  PHOTOS,
  VIDEOS,
}

enum class QuickPreset {
  ALL_MEDIA,
  TODAY,
  YESTERDAY,
  LAST_7_DAYS,
  THIS_MONTH,
}

sealed interface DateSelection {
  val startDate: DayKey
  val endDate: DayKey

  data object AllMedia : DateSelection {
    override val startDate: DayKey get() = DayKey(1970, 1, 1)
    override val endDate: DayKey get() = DayKey.today()
  }

  data class Preset(
    val preset: QuickPreset,
    override val startDate: DayKey,
    override val endDate: DayKey,
  ) : DateSelection

  data class SingleDate(
    val date: DayKey,
  ) : DateSelection {
    override val startDate: DayKey get() = date
    override val endDate: DayKey get() = date
  }

  data class DateRange(
    override val startDate: DayKey,
    override val endDate: DayKey,
  ) : DateSelection

  fun isAllMedia(): Boolean = this is AllMedia

  fun isSingleDay(): Boolean = this !is AllMedia && startDate == endDate

  fun formattedLabel(): String {
    if (this is AllMedia) return "Complete Gallery"
    return if (startDate == endDate) {
      startDate.formatFull()
    } else if (startDate.year == endDate.year && startDate.month == endDate.month) {
      val cal = Calendar.getInstance()
      cal.set(startDate.year, startDate.month - 1, startDate.dayOfMonth, 12, 0, 0)
      val monthShort = SimpleDateFormat("MMM", Locale.getDefault()).format(cal.time)
      val yearSuffix = if (startDate.year == DayKey.today().year) "" else ", ${startDate.year}"
      "$monthShort ${startDate.dayOfMonth} – ${endDate.dayOfMonth}$yearSuffix"
    } else {
      "${startDate.formatShort()} – ${endDate.formatShort()}"
    }
  }

  fun stepBackward(): DateSelection {
    if (this is AllMedia) return fromPreset(QuickPreset.TODAY)
    val spanDays = daySpanCount()
    return if (isSingleDay()) {
      SingleDate(startDate.minusDays(1))
    } else {
      DateRange(startDate.minusDays(spanDays), endDate.minusDays(spanDays))
    }
  }

  fun stepForward(): DateSelection {
    if (this is AllMedia) return this
    val spanDays = daySpanCount()
    return if (isSingleDay()) {
      SingleDate(startDate.plusDays(1))
    } else {
      DateRange(startDate.plusDays(spanDays), endDate.plusDays(spanDays))
    }
  }

  private fun daySpanCount(): Int {
    val diffMs = endDate.startOfDayMs() - startDate.startOfDayMs()
    val days = (diffMs / (24L * 60L * 60L * 1000L)).toInt() + 1
    return days.coerceAtLeast(1)
  }

  companion object {
    fun fromPreset(preset: QuickPreset): DateSelection {
      val today = DayKey.today()
      return when (preset) {
        QuickPreset.ALL_MEDIA -> AllMedia
        QuickPreset.TODAY -> Preset(preset, today, today)
        QuickPreset.YESTERDAY -> {
          val y = today.minusDays(1)
          Preset(preset, y, y)
        }
        QuickPreset.LAST_7_DAYS -> Preset(preset, today.minusDays(6), today)
        QuickPreset.THIS_MONTH -> Preset(preset, DayKey.startOfCurrentMonth(), today)
      }
    }
  }
}

data class MediaItem(
  val id: Long,
  val contentUri: Uri,
  val mediaType: MediaType,
  val displayName: String,
  val timestampMs: Long,
  val dayKey: DayKey,
  val sizeBytes: Long,
  val durationMs: Long,
  val width: Int,
  val height: Int,
  val bucketId: String,
  val bucketName: String,
  val mimeType: String,
)

data class AlbumInfo(
  val bucketId: String,
  val name: String,
  val itemCount: Int,
  val photoCount: Int,
  val videoCount: Int,
  val totalSizeBytes: Long,
  val coverItem: MediaItem,
)

data class DaySection(
  val day: DayKey,
  val items: List<MediaItem>,
  val photoCount: Int,
  val videoCount: Int,
)

data class PeriodSummary(
  val totalCount: Int,
  val photoCount: Int,
  val videoCount: Int,
  val totalSizeBytes: Long,
  val totalVideoDurationMs: Long,
  val earliestTimeMs: Long?,
  val latestTimeMs: Long?,
  val topFolders: List<Pair<String, Int>>,
)

data class MediaExifDetails(
  val cameraMakeModel: String?,
  val aperture: String?,
  val shutterSpeed: String?,
  val iso: String?,
  val focalLength: String?,
  val hasLocation: Boolean,
  val relativePath: String?,
)

object Formatters {
  fun formatFileSize(bytes: Long): String {
    if (bytes <= 0L) return "0 B"
    val kb = bytes / 1024.0
    val mb = kb / 1024.0
    val gb = mb / 1024.0
    return when {
      gb >= 1.0 -> String.format(Locale.getDefault(), "%.2f GB", gb)
      mb >= 1.0 -> String.format(Locale.getDefault(), "%.1f MB", mb)
      kb >= 1.0 -> String.format(Locale.getDefault(), "%.0f KB", kb)
      else -> "$bytes B"
    }
  }

  fun formatDuration(durationMs: Long): String {
    if (durationMs <= 0L) return "0:00"
    val totalSeconds = (durationMs / 1000L).coerceAtLeast(1L)
    val hours = totalSeconds / 3600L
    val minutes = (totalSeconds % 3600L) / 60L
    val seconds = totalSeconds % 60L
    return if (hours > 0) {
      String.format(Locale.getDefault(), "%d:%02d:%02d", hours, minutes, seconds)
    } else {
      String.format(Locale.getDefault(), "%d:%02d", minutes, seconds)
    }
  }

  fun formatTotalDuration(durationMs: Long): String {
    if (durationMs <= 0L) return "0s"
    val totalSeconds = (durationMs / 1000L).coerceAtLeast(1L)
    val hours = totalSeconds / 3600L
    val minutes = (totalSeconds % 3600L) / 60L
    val seconds = totalSeconds % 60L
    return when {
      hours > 0 -> "${hours}h ${minutes}m"
      minutes > 0 -> "${minutes}m ${seconds}s"
      else -> "${seconds}s"
    }
  }

  fun formatTimeOfDay(timestampMs: Long): String {
    return SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date(timestampMs))
  }

  fun formatFullDateTime(timestampMs: Long): String {
    return SimpleDateFormat("EEE, MMM d, yyyy · h:mm a", Locale.getDefault()).format(Date(timestampMs))
  }
}
