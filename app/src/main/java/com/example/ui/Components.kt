package com.example.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.DateRange
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DateRangePicker
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberDateRangePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ThumbnailMemoryCache
import com.example.model.DateSelection
import com.example.model.DayKey
import com.example.model.Formatters
import com.example.model.MediaFilter
import com.example.model.MediaItem
import com.example.model.MediaType
import com.example.model.PeriodSummary
import com.example.model.QuickPreset

@Composable
fun PermissionGateCard(
  hasRequestedOnce: Boolean,
  onRequestPermission: () -> Unit,
  onOpenSettings: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var visible by remember { mutableStateOf(false) }
  LaunchedEffect(Unit) { visible = true }

  Box(
    modifier = modifier.fillMaxSize().padding(20.dp),
    contentAlignment = Alignment.Center,
  ) {
    AnimatedVisibility(
      visible = visible,
      enter =
        fadeIn(tween(380)) +
          slideInVertically(
            animationSpec = spring(dampingRatio = 0.82f, stiffness = Spring.StiffnessMediumLow),
            initialOffsetY = { it / 10 },
          ),
    ) {
      Surface(
        shape = RoundedCornerShape(30.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        tonalElevation = 2.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth().widthIn(max = 500.dp),
      ) {
        Column(
          modifier = Modifier.padding(24.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          Image(
            painter = painterResource(id = R.drawable.img_timeline_gallery),
            contentDescription = stringResource(R.string.permission_title),
            contentScale = ContentScale.Crop,
            modifier =
              Modifier
                .fillMaxWidth()
                .height(186.dp)
                .clip(RoundedCornerShape(22.dp)),
          )
          Spacer(modifier = Modifier.height(22.dp))
          Text(
            text = stringResource(R.string.permission_title),
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
          )
          Spacer(modifier = Modifier.height(10.dp))
          Text(
            text = stringResource(R.string.permission_body),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
          )
          Spacer(modifier = Modifier.height(16.dp))
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier =
              Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f))
                .padding(horizontal = 14.dp, vertical = 11.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.Lock,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(18.dp),
            )
            Text(
              text =
                if (hasRequestedOnce) stringResource(R.string.permission_denied_hint)
                else "On-device MediaStore lookup only · Zero cloud sync",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurface,
            )
          }
          Spacer(modifier = Modifier.height(22.dp))
          Button(
            onClick = onRequestPermission,
            shape = RoundedCornerShape(16.dp),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp),
            modifier =
              Modifier
                .fillMaxWidth()
                .height(54.dp)
                .testTag("grant_permission_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.PhotoLibrary,
              contentDescription = null,
              modifier = Modifier.size(19.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = stringResource(R.string.permission_grant),
              style = MaterialTheme.typography.labelLarge,
            )
          }
          if (hasRequestedOnce) {
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedButton(
              onClick = onOpenSettings,
              shape = RoundedCornerShape(16.dp),
              modifier =
                Modifier
                  .fillMaxWidth()
                  .height(48.dp)
                  .testTag("open_settings_button"),
            ) {
              Icon(
                imageVector = Icons.Rounded.Settings,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(text = stringResource(R.string.permission_open_settings))
            }
          }
        }
      }
    }
  }
}

@Composable
fun PartialAccessBanner(
  onSelectMore: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.85f),
    shape = RoundedCornerShape(16.dp),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.25f)),
    modifier = modifier.fillMaxWidth(),
  ) {
    Row(
      modifier = Modifier.padding(start = 14.dp, end = 8.dp, top = 6.dp, bottom = 6.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Text(
        text = stringResource(R.string.partial_access_banner),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSecondaryContainer,
        modifier = Modifier.weight(1f).padding(end = 6.dp),
      )
      TextButton(
        onClick = onSelectMore,
        modifier = Modifier.testTag("select_more_media_button"),
      ) {
        Text(
          text = stringResource(R.string.partial_access_action),
          fontWeight = FontWeight.SemiBold,
        )
      }
    }
  }
}

@Composable
fun PresetAndDateBar(
  dateSelection: DateSelection,
  onSelectPreset: (QuickPreset) -> Unit,
  onOpenSingleDatePicker: () -> Unit,
  onOpenDateRangePicker: () -> Unit,
  onStepPrevious: () -> Unit,
  onStepNext: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val activePreset =
    when {
      dateSelection is DateSelection.AllMedia -> QuickPreset.ALL_MEDIA
      dateSelection is DateSelection.Preset -> dateSelection.preset
      else -> null
    }
  val isSingleCustom = dateSelection is DateSelection.SingleDate
  val isRangeCustom = dateSelection is DateSelection.DateRange
  val canStepForward = !dateSelection.isAllMedia() && dateSelection.endDate < DayKey.today()

  val tactile = LocalTactileController.current
  Column(
    modifier = modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    LazyRow(
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      contentPadding = PaddingValues(horizontal = 16.dp),
    ) {
      item {
        PresetChip(
          label = stringResource(R.string.preset_all_media),
          selected = activePreset == QuickPreset.ALL_MEDIA,
          onClick = { onSelectPreset(QuickPreset.ALL_MEDIA) },
          tag = "preset_all_chip",
        )
      }
      item {
        PresetChip(
          label = stringResource(R.string.preset_today),
          selected = activePreset == QuickPreset.TODAY,
          onClick = { onSelectPreset(QuickPreset.TODAY) },
          tag = "preset_today_chip",
        )
      }
      item {
        PresetChip(
          label = stringResource(R.string.preset_yesterday),
          selected = activePreset == QuickPreset.YESTERDAY,
          onClick = { onSelectPreset(QuickPreset.YESTERDAY) },
          tag = "preset_yesterday_chip",
        )
      }
      item {
        PresetChip(
          label = stringResource(R.string.preset_last_7_days),
          selected = activePreset == QuickPreset.LAST_7_DAYS,
          onClick = { onSelectPreset(QuickPreset.LAST_7_DAYS) },
          tag = "preset_last7_chip",
        )
      }
      item {
        PresetChip(
          label = stringResource(R.string.preset_this_month),
          selected = activePreset == QuickPreset.THIS_MONTH,
          onClick = { onSelectPreset(QuickPreset.THIS_MONTH) },
          tag = "preset_month_chip",
        )
      }
      item {
        FilterChip(
          selected = isSingleCustom,
          onClick = {
            tactile?.tap()
            onOpenSingleDatePicker()
          },
          shape = RoundedCornerShape(12.dp),
          colors =
            FilterChipDefaults.filterChipColors(
              selectedContainerColor = MaterialTheme.colorScheme.tertiaryContainer,
              selectedLabelColor = MaterialTheme.colorScheme.onTertiaryContainer,
              selectedLeadingIconColor = MaterialTheme.colorScheme.onTertiaryContainer,
            ),
          label = { Text(stringResource(R.string.action_pick_date)) },
          leadingIcon = {
            Icon(
              imageVector = Icons.Rounded.Event,
              contentDescription = null,
              modifier = Modifier.size(16.dp),
            )
          },
          modifier = Modifier.testTag("pick_date_chip"),
        )
      }
      item {
        FilterChip(
          selected = isRangeCustom,
          onClick = {
            tactile?.tap()
            onOpenDateRangePicker()
          },
          shape = RoundedCornerShape(12.dp),
          colors =
            FilterChipDefaults.filterChipColors(
              selectedContainerColor = MaterialTheme.colorScheme.tertiaryContainer,
              selectedLabelColor = MaterialTheme.colorScheme.onTertiaryContainer,
              selectedLeadingIconColor = MaterialTheme.colorScheme.onTertiaryContainer,
            ),
          label = { Text(stringResource(R.string.action_date_range)) },
          leadingIcon = {
            Icon(
              imageVector = Icons.Rounded.DateRange,
              contentDescription = null,
              modifier = Modifier.size(16.dp),
            )
          },
          modifier = Modifier.testTag("pick_range_chip"),
        )
      }
    }

    Surface(
      shape = RoundedCornerShape(20.dp),
      color = MaterialTheme.colorScheme.surfaceContainerHigh,
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
      modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        BouncyIconButton(
          onClick = {
            tactile?.step()
            onStepPrevious()
          },
          modifier = Modifier.testTag("prev_period_button"),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
            contentDescription = stringResource(R.string.action_previous_period),
          )
        }

        Box(
          modifier =
            Modifier
              .weight(1f)
              .clip(RoundedCornerShape(14.dp))
              .bouncyClickable(pressedScale = 0.97f) {
                tactile?.tap()
                if (dateSelection.isSingleDay()) onOpenSingleDatePicker()
                else onOpenDateRangePicker()
              }
              .padding(horizontal = 8.dp, vertical = 8.dp)
              .testTag("active_period_label"),
          contentAlignment = Alignment.Center,
        ) {
          AnimatedContent(
            targetState = dateSelection,
            transitionSpec = {
              val movingForward = targetState.startDate > initialState.startDate
              val inOffset: (Int) -> Int = { if (movingForward) it / 3 else -it / 3 }
              val outOffset: (Int) -> Int = { if (movingForward) -it / 3 else it / 3 }
              (slideInHorizontally(tween(240), inOffset) + fadeIn(tween(200))) togetherWith
                (slideOutHorizontally(tween(200), outOffset) + fadeOut(tween(150)))
            },
            label = "date_stepper_transition",
          ) { currentSelection ->
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.Center,
            ) {
              Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                modifier = Modifier.size(30.dp),
              ) {
                Box(contentAlignment = Alignment.Center) {
                  Icon(
                    imageVector = Icons.Rounded.CalendarMonth,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp),
                  )
                }
              }
              Spacer(modifier = Modifier.width(10.dp))
              Column(horizontalAlignment = Alignment.Start) {
                Text(
                  text = currentSelection.formattedLabel(),
                  style = MaterialTheme.typography.titleMedium,
                  color = MaterialTheme.colorScheme.onSurface,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
                Text(
                  text =
                    when {
                      currentSelection.isAllMedia() -> "Tap to filter by a specific date"
                      currentSelection.isSingleDay() -> "Tap to pick a different date"
                      else -> "Tap to adjust date period"
                    },
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  maxLines = 1,
                )
              }
            }
          }
        }

        BouncyIconButton(
          onClick = {
            tactile?.step()
            onStepNext()
          },
          enabled = canStepForward,
          modifier = Modifier.testTag("next_period_button"),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = stringResource(R.string.action_next_period),
          )
        }
      }
    }
  }
}

@Composable
private fun PresetChip(
  label: String,
  selected: Boolean,
  onClick: () -> Unit,
  tag: String,
) {
  val tactile = LocalTactileController.current
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  val chipScale by
    animateFloatAsState(
      targetValue = if (isPressed) 0.92f else 1f,
      animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
      label = "preset_chip_scale",
    )

  FilterChip(
    selected = selected,
    onClick = {
      tactile?.select()
      onClick()
    },
    interactionSource = interactionSource,
    shape = RoundedCornerShape(12.dp),
    label = {
      Text(
        text = label,
        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
      )
    },
    colors =
      FilterChipDefaults.filterChipColors(
        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
      ),
    modifier =
      Modifier
        .graphicsLayer {
          scaleX = chipScale
          scaleY = chipScale
        }
        .testTag(tag),
  )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PeriodSummaryCard(
  summary: PeriodSummary,
  dateSelection: DateSelection,
  activeFilter: MediaFilter,
  onFilterChanged: (MediaFilter) -> Unit,
  modifier: Modifier = Modifier,
) {
  val cardGradient =
    Brush.linearGradient(
      colors =
        listOf(
          MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.42f),
          MaterialTheme.colorScheme.surfaceContainerLow,
          MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.25f),
        )
    )

  Surface(
    shape = RoundedCornerShape(26.dp),
    color = MaterialTheme.colorScheme.surfaceContainerLow,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
    modifier =
      modifier
        .fillMaxWidth()
        .animateContentSize(
          spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessMediumLow)
        ),
  ) {
    Column(
      modifier = Modifier.background(cardGradient).padding(18.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text =
              if (summary.totalCount == 0) "No captures"
              else "${summary.totalCount} ${if (summary.totalCount == 1) "item" else "items"}",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Spacer(modifier = Modifier.height(2.dp))
          val breakdownText =
            if (summary.totalCount == 0) {
              "Nothing taken on ${dateSelection.formattedLabel()}"
            } else {
              buildString {
                if (summary.photoCount > 0) {
                  append("${summary.photoCount} ${if (summary.photoCount == 1) "photo" else "photos"}")
                }
                if (summary.photoCount > 0 && summary.videoCount > 0) append(" · ")
                if (summary.videoCount > 0) {
                  append("${summary.videoCount} ${if (summary.videoCount == 1) "video" else "videos"}")
                }
              }
            }
          Text(
            text = breakdownText,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }

        if (summary.totalCount > 0) {
          Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.78f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.Storage,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(16.dp),
              )
              Text(
                text = Formatters.formatFileSize(summary.totalSizeBytes),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
              )
            }
          }
        }
      }

      if (summary.totalCount > 0) {
        val targetPhotoRatio =
          (summary.photoCount.toFloat() / summary.totalCount.toFloat()).coerceIn(0f, 1f)
        val animatedPhotoRatio by
          animateFloatAsState(
            targetValue = targetPhotoRatio,
            animationSpec = spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessLow),
            label = "photo_ratio_bar",
          )

        Row(
          modifier =
            Modifier
              .fillMaxWidth()
              .height(7.dp)
              .clip(CircleShape)
              .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)),
          horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
          if (animatedPhotoRatio > 0.005f) {
            Box(
              modifier =
                Modifier
                  .weight(animatedPhotoRatio)
                  .fillMaxHeight()
                  .clip(CircleShape)
                  .background(MaterialTheme.colorScheme.primary)
            )
          }
          val videoRatio = (1f - animatedPhotoRatio).coerceAtLeast(0f)
          if (videoRatio > 0.005f) {
            Box(
              modifier =
                Modifier
                  .weight(videoRatio)
                  .fillMaxHeight()
                  .clip(CircleShape)
                  .background(MaterialTheme.colorScheme.secondary)
            )
          }
        }

        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          if (summary.earliestTimeMs != null && summary.latestTimeMs != null) {
            val earliest = Formatters.formatTimeOfDay(summary.earliestTimeMs)
            val latest = Formatters.formatTimeOfDay(summary.latestTimeMs)
            val timeSpan = if (earliest == latest) earliest else "$earliest – $latest"
            SummaryMetricPill(
              icon = Icons.Rounded.Schedule,
              label = timeSpan,
              tint = MaterialTheme.colorScheme.primary,
            )
          }
          if (summary.totalVideoDurationMs > 0L) {
            SummaryMetricPill(
              icon = Icons.Rounded.Videocam,
              label = "${Formatters.formatTotalDuration(summary.totalVideoDurationMs)} total video",
              tint = MaterialTheme.colorScheme.secondary,
            )
          }
          if (summary.topFolders.isNotEmpty()) {
            val folderText =
              summary.topFolders.joinToString(" · ") { (name, count) -> "$name ($count)" }
            SummaryMetricPill(
              icon = Icons.Rounded.Folder,
              label = folderText,
              tint = MaterialTheme.colorScheme.tertiary,
            )
          }
        }

        SlidingMediaFilterBar(
          activeFilter = activeFilter,
          totalCount = summary.totalCount,
          photoCount = summary.photoCount,
          videoCount = summary.videoCount,
          onFilterChanged = onFilterChanged,
        )
      }
    }
  }
}

@Composable
fun SlidingMediaFilterBar(
  activeFilter: MediaFilter,
  totalCount: Int,
  photoCount: Int,
  videoCount: Int,
  onFilterChanged: (MediaFilter) -> Unit,
) {
  val selectedIndex =
    when (activeFilter) {
      MediaFilter.ALL -> 0
      MediaFilter.PHOTOS -> 1
      MediaFilter.VIDEOS -> 2
    }

  Surface(
    shape = RoundedCornerShape(16.dp),
    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
    modifier = Modifier.fillMaxWidth().height(46.dp),
  ) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize().padding(4.dp)) {
      val tabWidth = maxWidth / 3f
      val indicatorOffset by
        animateDpAsState(
          targetValue = tabWidth * selectedIndex,
          animationSpec = spring(dampingRatio = 0.82f, stiffness = Spring.StiffnessMedium),
          label = "filter_pill_offset",
        )

      Box(
        modifier =
          Modifier
            .offset(x = indicatorOffset)
            .width(tabWidth)
            .fillMaxHeight()
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.primaryContainer)
      )

      Row(modifier = Modifier.fillMaxSize()) {
        FilterTabItem(
          label = "All ($totalCount)",
          selected = activeFilter == MediaFilter.ALL,
          onClick = { onFilterChanged(MediaFilter.ALL) },
          tag = "filter_all_chip",
          modifier = Modifier.weight(1f).fillMaxHeight(),
        )
        FilterTabItem(
          label = "Photos ($photoCount)",
          selected = activeFilter == MediaFilter.PHOTOS,
          onClick = { onFilterChanged(MediaFilter.PHOTOS) },
          tag = "filter_photos_chip",
          modifier = Modifier.weight(1f).fillMaxHeight(),
        )
        FilterTabItem(
          label = "Videos ($videoCount)",
          selected = activeFilter == MediaFilter.VIDEOS,
          onClick = { onFilterChanged(MediaFilter.VIDEOS) },
          tag = "filter_videos_chip",
          modifier = Modifier.weight(1f).fillMaxHeight(),
        )
      }
    }
  }
}

@Composable
private fun FilterTabItem(
  label: String,
  selected: Boolean,
  onClick: () -> Unit,
  tag: String,
  modifier: Modifier = Modifier,
) {
  val textColor by
    animateColorAsState(
      targetValue =
        if (selected) MaterialTheme.colorScheme.onPrimaryContainer
        else MaterialTheme.colorScheme.onSurfaceVariant,
      animationSpec = tween(180),
      label = "filter_tab_color",
    )

  val tactile = LocalTactileController.current
  Box(
    modifier =
      modifier
        .clip(RoundedCornerShape(12.dp))
        .bouncyClickable(pressedScale = 0.95f) {
          tactile?.select()
          onClick()
        }
        .testTag(tag),
    contentAlignment = Alignment.Center,
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelLarge,
      fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
      color = textColor,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

@Composable
private fun SummaryMetricPill(
  icon: ImageVector,
  label: String,
  tint: Color,
) {
  Surface(
    shape = RoundedCornerShape(12.dp),
    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.78f),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = tint,
        modifier = Modifier.size(14.dp),
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
fun MediaThumbnailTile(
  item: MediaItem,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val thumbnail: ImageBitmap? by
    produceState<ImageBitmap?>(initialValue = null, key1 = item.id, key2 = item.mediaType) {
      value = ThumbnailMemoryCache.loadThumbnail(context, item, sizePx = 360)
    }

  val tactile = LocalTactileController.current
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  val pressScale by
    animateFloatAsState(
      targetValue = if (isPressed) 0.93f else 1f,
      animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
      label = "tile_press_scale",
    )
  val imageAlpha by
    animateFloatAsState(
      targetValue = if (thumbnail != null) 1f else 0f,
      animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
      label = "tile_fade_in",
    )

  val description =
    if (item.mediaType == MediaType.VIDEO) {
      "Video ${item.displayName}, ${Formatters.formatDuration(item.durationMs)}, taken ${Formatters.formatTimeOfDay(item.timestampMs)}"
    } else {
      "Photo ${item.displayName}, taken ${Formatters.formatTimeOfDay(item.timestampMs)}"
    }

  Box(
    modifier =
      modifier
        .aspectRatio(1f)
        .graphicsLayer {
          scaleX = pressScale
          scaleY = pressScale
        }
        .clip(RoundedCornerShape(16.dp))
        .background(MaterialTheme.colorScheme.surfaceContainerHighest)
        .border(
          width = 0.5.dp,
          color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f),
          shape = RoundedCornerShape(16.dp),
        )
        .clickable(
          interactionSource = interactionSource,
          indication = androidx.compose.material3.ripple(),
          onClick = {
            tactile?.open()
            onClick()
          },
        )
        .semantics { contentDescription = description }
        .testTag("media_item_${item.id}"),
  ) {
    Box(
      modifier = Modifier.fillMaxSize(),
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        imageVector =
          if (item.mediaType == MediaType.VIDEO) Icons.Rounded.Videocam
          else Icons.Rounded.Image,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f),
        modifier = Modifier.size(26.dp),
      )
    }

    val loadedBitmap = thumbnail
    if (loadedBitmap != null) {
      Image(
        bitmap = loadedBitmap,
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxSize().alpha(imageAlpha),
      )
    }

    if (item.mediaType == MediaType.VIDEO) {
      Box(
        modifier =
          Modifier
            .fillMaxWidth()
            .align(Alignment.BottomCenter)
            .background(
              Brush.verticalGradient(
                colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.65f))
              )
            )
            .padding(6.dp)
      ) {
        Surface(
          shape = RoundedCornerShape(8.dp),
          color = Color.Black.copy(alpha = 0.58f),
          modifier = Modifier.align(Alignment.BottomEnd),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.PlayArrow,
              contentDescription = null,
              tint = Color.White,
              modifier = Modifier.size(12.dp),
            )
            Text(
              text = Formatters.formatDuration(item.durationMs),
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.SemiBold,
              color = Color.White,
            )
          }
        }
      }
    }
  }
}

@Composable
fun LoadingShimmerGridItems(
  modifier: Modifier = Modifier,
) {
  val transition = rememberInfiniteTransition(label = "shimmer_transition")
  val shift by
    transition.animateFloat(
      initialValue = 0f,
      targetValue = 1000f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(durationMillis = 1100, easing = FastOutSlowInEasing),
          repeatMode = RepeatMode.Restart,
        ),
      label = "shimmer_shift",
    )
  val baseColor = MaterialTheme.colorScheme.surfaceContainerHigh
  val highlightColor = MaterialTheme.colorScheme.surfaceContainerHighest
  val shimmerBrush =
    Brush.linearGradient(
      colors = listOf(baseColor, highlightColor, baseColor),
      start = Offset(shift - 300f, shift - 300f),
      end = Offset(shift, shift),
    )

  Column(
    modifier = modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    repeat(3) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        repeat(3) {
          Box(
            modifier =
              Modifier
                .weight(1f)
                .aspectRatio(1f)
                .clip(RoundedCornerShape(16.dp))
                .background(shimmerBrush)
          )
        }
      }
    }
  }
}

@Composable
fun EmptyPeriodCard(
  hasItemsInOtherFilter: Boolean,
  latestMediaDay: DayKey?,
  onResetFilter: () -> Unit,
  onJumpToLatest: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = RoundedCornerShape(26.dp),
    color = MaterialTheme.colorScheme.surfaceContainerLow,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
    modifier = modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 24.dp, vertical = 34.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
        modifier = Modifier.size(62.dp),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = Icons.Rounded.PhotoLibrary,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(30.dp),
          )
        }
      }
      Text(
        text = stringResource(R.string.empty_title),
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onSurface,
        textAlign = TextAlign.Center,
      )
      Text(
        text =
          if (hasItemsInOtherFilter) {
            "This period has media in another category. Switch back to All to view everything."
          } else {
            stringResource(R.string.empty_subtitle)
          },
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
      )
      Spacer(modifier = Modifier.height(8.dp))
      if (hasItemsInOtherFilter) {
        Button(
          onClick = onResetFilter,
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.height(48.dp).testTag("reset_filter_button"),
        ) {
          Text("Show all media")
        }
      } else if (latestMediaDay != null) {
        Button(
          onClick = onJumpToLatest,
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.height(48.dp).testTag("jump_latest_button"),
        ) {
          Text("${stringResource(R.string.empty_jump_latest)} (${latestMediaDay.formatShort()})")
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SingleDatePickerModal(
  initialDate: DayKey,
  onDismiss: () -> Unit,
  onConfirm: (DayKey) -> Unit,
) {
  val todayUtc = DayKey.today().toUtcPickerMillis()
  val pickerState =
    rememberDatePickerState(
      initialSelectedDateMillis = initialDate.toUtcPickerMillis(),
      selectableDates =
        object : SelectableDates {
          override fun isSelectableDate(utcTimeMillis: Long): Boolean = utcTimeMillis <= todayUtc
        },
    )

  DatePickerDialog(
    onDismissRequest = onDismiss,
    confirmButton = {
      TextButton(
        onClick = {
          val selected = pickerState.selectedDateMillis
          if (selected != null) {
            onConfirm(DayKey.fromUtcPickerMillis(selected))
          } else {
            onDismiss()
          }
        },
        modifier = Modifier.testTag("confirm_single_date_button"),
      ) {
        Text("Show media")
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) {
        Text("Cancel")
      }
    },
  ) {
    DatePicker(state = pickerState)
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DateRangePickerModal(
  initialStart: DayKey,
  initialEnd: DayKey,
  onDismiss: () -> Unit,
  onConfirm: (DayKey, DayKey) -> Unit,
) {
  val todayUtc = DayKey.today().toUtcPickerMillis()
  val pickerState =
    rememberDateRangePickerState(
      initialSelectedStartDateMillis = initialStart.toUtcPickerMillis(),
      initialSelectedEndDateMillis = initialEnd.toUtcPickerMillis(),
      selectableDates =
        object : SelectableDates {
          override fun isSelectableDate(utcTimeMillis: Long): Boolean = utcTimeMillis <= todayUtc
        },
    )

  DatePickerDialog(
    onDismissRequest = onDismiss,
    confirmButton = {
      val startMs = pickerState.selectedStartDateMillis
      val endMs = pickerState.selectedEndDateMillis ?: startMs
      TextButton(
        enabled = startMs != null,
        onClick = {
          if (startMs != null && endMs != null) {
            onConfirm(
              DayKey.fromUtcPickerMillis(startMs),
              DayKey.fromUtcPickerMillis(endMs),
            )
          }
        },
        modifier = Modifier.testTag("confirm_date_range_button"),
      ) {
        Text("Apply range")
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) {
        Text("Cancel")
      }
    },
  ) {
    DateRangePicker(
      state = pickerState,
      modifier = Modifier.height(480.dp),
      title = {
      Text(
        text = "Select date period",
        style = MaterialTheme.typography.titleMedium,
        modifier = Modifier.padding(start = 24.dp, top = 16.dp),
      )
    },
  )
}
}

@Composable
fun DaySectionHeaderRow(
  section: com.example.model.DaySection,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier =
      modifier
        .fillMaxWidth()
        .padding(top = 12.dp, bottom = 6.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Box(
        modifier =
          Modifier
            .size(8.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primary)
      )
      Text(
        text = section.day.formatDaySectionHeader(),
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurface,
      )
    }
    val countText = buildString {
      if (section.photoCount > 0) {
        append("${section.photoCount} ${if (section.photoCount == 1) "photo" else "photos"}")
      }
      if (section.photoCount > 0 && section.videoCount > 0) append(" · ")
      if (section.videoCount > 0) {
        append("${section.videoCount} ${if (section.videoCount == 1) "video" else "videos"}")
      }
    }
    Surface(
      shape = CircleShape,
      color = MaterialTheme.colorScheme.surfaceContainerHigh,
    ) {
      Text(
        text = countText,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
      )
    }
  }
}
