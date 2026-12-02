package com.example.ui

import android.content.Intent
import android.widget.VideoView
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateCentroid
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material.icons.rounded.ZoomOutMap
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.R
import com.example.data.ThumbnailMemoryCache
import com.example.model.Formatters
import com.example.model.MediaExifDetails
import com.example.model.MediaItem
import com.example.model.MediaType
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FullScreenMediaViewer(
  items: List<MediaItem>,
  initialItemId: Long,
  exifDetails: MediaExifDetails?,
  isExifLoading: Boolean,
  onRequestDetails: (MediaItem) -> Unit,
  onClose: () -> Unit,
) {
  if (items.isEmpty()) {
    onClose()
    return
  }

  val initialIndex = remember(initialItemId, items) {
    items.indexOfFirst { it.id == initialItemId }.coerceAtLeast(0)
  }
  val pagerState = rememberPagerState(initialPage = initialIndex, pageCount = { items.size })
  var showChrome by remember { mutableStateOf(true) }
  var showInfoSheet by remember { mutableStateOf(false) }

  val currentItem = items[pagerState.currentPage.coerceIn(0, items.lastIndex)]
  val context = LocalContext.current

  BackHandler(enabled = true) {
    if (showInfoSheet) {
      showInfoSheet = false
    } else {
      onClose()
    }
  }

  val shareCurrentItem: () -> Unit = {
    val shareIntent =
      Intent(Intent.ACTION_SEND).apply {
        type = currentItem.mimeType
        putExtra(Intent.EXTRA_STREAM, currentItem.contentUri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
      }
    context.startActivity(
      Intent.createChooser(shareIntent, context.getString(R.string.action_share))
    )
  }

  val openInfoSheet: () -> Unit = {
    onRequestDetails(currentItem)
    showInfoSheet = true
  }

  Box(
    modifier =
      Modifier
        .fillMaxSize()
        .background(Color(0xFF090C0D))
  ) {
    HorizontalPager(
      state = pagerState,
      key = { page -> items[page].id },
      modifier = Modifier.fillMaxSize(),
    ) { page ->
      val pageItem = items[page]
      val isCurrentPage = pagerState.currentPage == page
      if (pageItem.mediaType == MediaType.PHOTO) {
        ZoomablePhotoPage(
          item = pageItem,
          showChrome = showChrome,
          onToggleChrome = { showChrome = !showChrome },
          onShare = shareCurrentItem,
          onOpenInfo = openInfoSheet,
        )
      } else {
        InlineVideoPage(
          item = pageItem,
          isActivePage = isCurrentPage,
          showChrome = showChrome,
          onToggleChrome = { showChrome = !showChrome },
        )
      }
    }

    AnimatedVisibility(
      visible = showChrome,
      enter = fadeIn() + slideInVertically { -it / 2 },
      exit = fadeOut() + slideOutVertically { -it / 2 },
      modifier = Modifier.align(Alignment.TopCenter),
    ) {
      Box(
        modifier =
          Modifier
            .fillMaxWidth()
            .background(
              Brush.verticalGradient(
                colors = listOf(Color.Black.copy(alpha = 0.78f), Color.Transparent)
              )
            )
            .windowInsetsPadding(WindowInsets.statusBars)
            .padding(horizontal = 8.dp, vertical = 8.dp)
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          val tactile = LocalTactileController.current
          BouncyIconButton(
            onClick = {
              tactile?.step()
              onClose()
            },
            contentColor = Color.White,
            modifier = Modifier.testTag("viewer_close_button"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
              contentDescription = stringResource(R.string.action_close),
            )
          }

          Column(modifier = Modifier.weight(1f).padding(horizontal = 6.dp)) {
            Text(
              text = Formatters.formatFullDateTime(currentItem.timestampMs),
              style = MaterialTheme.typography.titleSmall,
              color = Color.White,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Text(
              text = "${pagerState.currentPage + 1} / ${items.size} · ${currentItem.bucketName}",
              style = MaterialTheme.typography.bodySmall,
              color = Color.White.copy(alpha = 0.75f),
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }

          BouncyIconButton(
            onClick = {
              tactile?.tap()
              shareCurrentItem()
            },
            contentColor = Color.White,
            modifier = Modifier.testTag("viewer_share_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Share,
              contentDescription = stringResource(R.string.action_share),
            )
          }

          BouncyIconButton(
            onClick = {
              tactile?.select()
              openInfoSheet()
            },
            contentColor = Color.White,
            modifier = Modifier.testTag("viewer_info_button"),
          ) {
            Icon(
              imageVector = Icons.Outlined.Info,
              contentDescription = stringResource(R.string.action_info),
            )
          }
        }
      }
    }

    if (showInfoSheet) {
      ModalBottomSheet(
        onDismissRequest = { showInfoSheet = false },
      ) {
        MediaDetailsSheetContent(
          item = currentItem,
          exifDetails = exifDetails,
          isLoading = isExifLoading,
        )
      }
    }
  }
}

@Composable
private fun ZoomablePhotoPage(
  item: MediaItem,
  showChrome: Boolean,
  onToggleChrome: () -> Unit,
  onShare: () -> Unit,
  onOpenInfo: () -> Unit,
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()

  val previewThumb: ImageBitmap? by
    produceState<ImageBitmap?>(initialValue = null, key1 = item.id) {
      value = ThumbnailMemoryCache.loadThumbnail(context, item, sizePx = 360)
    }
  val fullBitmap: ImageBitmap? by
    produceState<ImageBitmap?>(initialValue = null, key1 = item.id) {
      value = ThumbnailMemoryCache.loadFullPhoto(context, item, maxEdgePx = 2048)
    }

  val scaleAnim = remember(item.id) { Animatable(1f) }
  val offsetAnim = remember(item.id) { Animatable(Offset.Zero, Offset.VectorConverter) }

  val tactile = LocalTactileController.current
  Box(
    modifier =
      Modifier
        .fillMaxSize()
        .pointerInput(item.id) {
          detectTapGestures(
            onTap = { onToggleChrome() },
            onDoubleTap = {
              tactile?.tap()
              scope.launch {
                if (scaleAnim.value > 1.2f) {
                  launch {
                    scaleAnim.animateTo(1f, spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessMedium))
                  }
                  launch {
                    offsetAnim.animateTo(Offset.Zero, spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessMedium))
                  }
                } else {
                  scaleAnim.animateTo(2.5f, spring(dampingRatio = 0.82f, stiffness = Spring.StiffnessMediumLow))
                }
              }
            },
          )
        }
        .pointerInput(item.id) {
          awaitEachGesture {
            awaitFirstDown(requireUnconsumed = false)
            do {
              val event = awaitPointerEvent()
              val pointerCount = event.changes.count { it.pressed }
              if (pointerCount >= 2 || scaleAnim.value > 1.02f) {
                val zoomChange = event.calculateZoom()
                val panChange = event.calculatePan()
                val newScale = (scaleAnim.value * zoomChange).coerceIn(1f, 4.5f)
                scope.launch {
                  if (newScale <= 1.02f) {
                    scaleAnim.snapTo(1f)
                    offsetAnim.snapTo(Offset.Zero)
                  } else {
                    scaleAnim.snapTo(newScale)
                    val maxX = (size.width * (newScale - 1f)) / 2f
                    val maxY = (size.height * (newScale - 1f)) / 2f
                    offsetAnim.snapTo(
                      Offset(
                        x = (offsetAnim.value.x + panChange.x).coerceIn(-maxX, maxX),
                        y = (offsetAnim.value.y + panChange.y).coerceIn(-maxY, maxY),
                      )
                    )
                  }
                }
                if (pointerCount >= 2 || scaleAnim.value > 1.02f) {
                  val centroid = event.calculateCentroid(useCurrent = false)
                  if (centroid != Offset.Unspecified) {
                    event.changes.forEach { it.consume() }
                  }
                }
              }
            } while (event.changes.any { it.pressed })
          }
        },
    contentAlignment = Alignment.Center,
  ) {
    val activeBitmap = fullBitmap ?: previewThumb
    if (activeBitmap != null) {
      Image(
        bitmap = activeBitmap,
        contentDescription = item.displayName,
        contentScale = ContentScale.Fit,
        modifier =
          Modifier
            .fillMaxSize()
            .graphicsLayer {
              scaleX = scaleAnim.value
              scaleY = scaleAnim.value
              translationX = offsetAnim.value.x
              translationY = offsetAnim.value.y
            },
      )
    } else {
      CircularProgressIndicator(color = Color.White)
    }

    AnimatedVisibility(
      visible = showChrome,
      enter = fadeIn() + slideInVertically { it / 2 },
      exit = fadeOut() + slideOutVertically { it / 2 },
      modifier = Modifier.align(Alignment.BottomCenter),
    ) {
      Surface(
        shape = RoundedCornerShape(24.dp),
        color = Color.Black.copy(alpha = 0.62f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
        modifier =
          Modifier
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(bottom = 18.dp),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          ViewerActionPill(
            icon = Icons.Rounded.Share,
            label = stringResource(R.string.action_share),
            onClick = onShare,
          )
          ViewerActionPill(
            icon = Icons.Outlined.Info,
            label = "Details",
            onClick = onOpenInfo,
          )
          if (scaleAnim.value > 1.08f) {
            ViewerActionPill(
              icon = Icons.Rounded.ZoomOutMap,
              label = "Reset",
              onClick = {
                scope.launch {
                  launch { scaleAnim.animateTo(1f, spring()) }
                  launch { offsetAnim.animateTo(Offset.Zero, spring()) }
                }
              },
            )
          }
        }
      }
    }
  }
}

@Composable
private fun ViewerActionPill(
  icon: ImageVector,
  label: String,
  onClick: () -> Unit,
) {
  val tactile = LocalTactileController.current
  Row(
    modifier =
      Modifier
        .clip(RoundedCornerShape(18.dp))
        .bouncyClickable(pressedScale = 0.91f) {
          tactile?.tap()
          onClick()
        }
        .padding(horizontal = 14.dp, vertical = 10.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    Icon(
      imageVector = icon,
      contentDescription = null,
      tint = Color.White,
      modifier = Modifier.size(18.dp),
    )
    Text(
      text = label,
      style = MaterialTheme.typography.labelLarge,
      color = Color.White,
    )
  }
}

@Composable
private fun InlineVideoPage(
  item: MediaItem,
  isActivePage: Boolean,
  showChrome: Boolean,
  onToggleChrome: () -> Unit,
) {
  var isPlaying by remember(item.id) { mutableStateOf(false) }
  var isPrepared by remember(item.id) { mutableStateOf(false) }
  var currentPositionMs by remember(item.id) { mutableIntStateOf(0) }
  var durationMs by remember(item.id) {
    mutableIntStateOf(item.durationMs.toInt().coerceAtLeast(1))
  }
  var videoViewRef by remember(item.id) { mutableStateOf<VideoView?>(null) }

  LaunchedEffect(isActivePage) {
    val view = videoViewRef
    if (isActivePage && view != null && isPrepared) {
      view.start()
      isPlaying = true
    } else if (!isActivePage && view != null && view.isPlaying) {
      view.pause()
      isPlaying = false
    }
  }

  LaunchedEffect(isPlaying, isActivePage) {
    while (isPlaying && isActivePage) {
      videoViewRef?.let { view ->
        currentPositionMs = view.currentPosition
      }
      delay(250L)
    }
  }

  DisposableEffect(item.id) {
    onDispose {
      videoViewRef?.stopPlayback()
    }
  }

  Box(
    modifier =
      Modifier
        .fillMaxSize()
        .pointerInput(item.id) {
          detectTapGestures(onTap = { onToggleChrome() })
        },
    contentAlignment = Alignment.Center,
  ) {
    AndroidView(
      factory = { ctx ->
        VideoView(ctx).apply {
          setVideoURI(item.contentUri)
          setOnPreparedListener { mp ->
            isPrepared = true
            durationMs = mp.duration.coerceAtLeast(1)
            mp.isLooping = true
            if (isActivePage) {
              start()
              isPlaying = true
            }
          }
          videoViewRef = this
        }
      },
      modifier = Modifier.fillMaxSize(),
    )

    AnimatedVisibility(
      visible = showChrome,
      enter = fadeIn(),
      exit = fadeOut(),
      modifier = Modifier.align(Alignment.Center),
    ) {
      Surface(
        shape = CircleShape,
        color = Color.Black.copy(alpha = 0.58f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f)),
        modifier = Modifier.size(68.dp),
      ) {
        val tactile = LocalTactileController.current
        BouncyIconButton(
          onClick = {
            tactile?.tap()
            val view = videoViewRef ?: return@BouncyIconButton
            if (view.isPlaying) {
              view.pause()
              isPlaying = false
            } else {
              view.start()
              isPlaying = true
            }
          },
          contentColor = Color.White,
          modifier = Modifier.fillMaxSize().testTag("video_play_pause_button"),
        ) {
          Icon(
            imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
            contentDescription = if (isPlaying) "Pause" else "Play",
            modifier = Modifier.size(36.dp),
          )
        }
      }
    }

    AnimatedVisibility(
      visible = showChrome,
      enter = fadeIn() + slideInVertically { it / 2 },
      exit = fadeOut() + slideOutVertically { it / 2 },
      modifier = Modifier.align(Alignment.BottomCenter),
    ) {
      Row(
        modifier =
          Modifier
            .fillMaxWidth()
            .background(
              Brush.verticalGradient(
                colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.82f))
              )
            )
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Text(
          text = Formatters.formatDuration(currentPositionMs.toLong()),
          style = MaterialTheme.typography.labelMedium,
          color = Color.White,
        )
        Slider(
          value = currentPositionMs.toFloat().coerceIn(0f, durationMs.toFloat()),
          onValueChange = { newPos ->
            currentPositionMs = newPos.toInt()
            videoViewRef?.seekTo(newPos.toInt())
          },
          valueRange = 0f..durationMs.toFloat().coerceAtLeast(1f),
          colors =
            SliderDefaults.colors(
              thumbColor = Color.White,
              activeTrackColor = Color.White,
              inactiveTrackColor = Color.White.copy(alpha = 0.35f),
            ),
          modifier = Modifier.weight(1f),
        )
        Text(
          text = Formatters.formatDuration(durationMs.toLong()),
          style = MaterialTheme.typography.labelMedium,
          color = Color.White,
        )
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MediaDetailsSheetContent(
  item: MediaItem,
  exifDetails: MediaExifDetails?,
  isLoading: Boolean,
) {
  Column(
    modifier =
      Modifier
        .fillMaxWidth()
        .verticalScroll(rememberScrollState())
        .windowInsetsPadding(WindowInsets.navigationBars)
        .padding(horizontal = 24.dp, vertical = 8.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    Text(
      text = item.displayName,
      style = MaterialTheme.typography.titleLarge,
      color = MaterialTheme.colorScheme.onSurface,
    )

    Surface(
      shape = RoundedCornerShape(18.dp),
      color = MaterialTheme.colorScheme.surfaceContainerLow,
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(
        modifier = Modifier.padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        DetailRow(
          icon = Icons.Rounded.Schedule,
          label = "Captured",
          value = Formatters.formatFullDateTime(item.timestampMs),
        )
        DetailRow(
          icon = if (item.mediaType == MediaType.VIDEO) Icons.Rounded.Videocam else Icons.Rounded.Image,
          label = "Format & Dimensions",
          value =
            buildString {
              append(item.mimeType.uppercase())
              if (item.width > 0 && item.height > 0) {
                append(" · ${item.width} × ${item.height}")
              }
              if (item.mediaType == MediaType.VIDEO && item.durationMs > 0) {
                append(" · ${Formatters.formatDuration(item.durationMs)}")
              }
            },
        )
        DetailRow(
          icon = Icons.Rounded.Storage,
          label = "File Size",
          value = Formatters.formatFileSize(item.sizeBytes),
        )
        DetailRow(
          icon = Icons.Rounded.Folder,
          label = "Location on Device",
          value = exifDetails?.relativePath ?: item.bucketName,
        )
      }
    }

    if (isLoading) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
        Text(
          text = "Reading camera metadata…",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    } else if (exifDetails != null) {
      val cameraSpecs =
        listOfNotNull(
          exifDetails.focalLength,
          exifDetails.aperture,
          exifDetails.shutterSpeed,
          exifDetails.iso,
        )
      if (exifDetails.cameraMakeModel != null || cameraSpecs.isNotEmpty() || exifDetails.hasLocation) {
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
        if (exifDetails.cameraMakeModel != null) {
          DetailRow(
            icon = Icons.Rounded.CameraAlt,
            label = "Camera",
            value = exifDetails.cameraMakeModel,
          )
        }
        if (cameraSpecs.isNotEmpty()) {
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            cameraSpecs.forEach { spec ->
              Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f),
              ) {
                Text(
                  text = spec,
                  style = MaterialTheme.typography.labelMedium,
                  fontWeight = FontWeight.SemiBold,
                  color = MaterialTheme.colorScheme.onSecondaryContainer,
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                )
              }
            }
          }
        }
        if (exifDetails.hasLocation) {
          DetailRow(
            icon = Icons.Rounded.LocationOn,
            label = "GPS Tag",
            value = "Location coordinates embedded in photo",
          )
        }
      }
    }

    Spacer(modifier = Modifier.height(16.dp))
  }
}

@Composable
private fun DetailRow(
  icon: ImageVector,
  label: String,
  value: String,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    verticalAlignment = Alignment.Top,
    horizontalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    Surface(
      shape = RoundedCornerShape(10.dp),
      color = MaterialTheme.colorScheme.surfaceContainerHigh,
      modifier = Modifier.size(38.dp),
    ) {
      Box(contentAlignment = Alignment.Center) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(20.dp),
        )
      }
    }
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = label,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Spacer(modifier = Modifier.height(2.dp))
      Text(
        text = value,
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurface,
      )
    }
  }
}
