package com.example.ui

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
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
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Collections
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.rounded.Collections
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.model.DayKey
import com.example.model.GalleryTab
import com.example.model.MediaFilter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GalleryExplorerScreen(
  viewModel: GalleryExplorerViewModel = viewModel(),
) {
  val state by viewModel.uiState.collectAsStateWithLifecycle()
  val context = LocalContext.current
  val lifecycleOwner = LocalLifecycleOwner.current
  val tactile = rememberTactileController(soundEnabled = state.isSoundEnabled)

  var showSingleDatePicker by remember { mutableStateOf(false) }
  var showDateRangePicker by remember { mutableStateOf(false) }

  val permissionLauncher =
    rememberLauncherForActivityResult(
      contract = ActivityResultContracts.RequestMultiplePermissions(),
      onResult = { viewModel.syncPermissionStatus(fromUserPrompt = true) },
    )

  DisposableEffect(lifecycleOwner) {
    val observer = LifecycleEventObserver { _, event ->
      if (event == Lifecycle.Event.ON_RESUME) {
        viewModel.syncPermissionStatus(fromUserPrompt = false)
      }
    }
    lifecycleOwner.lifecycle.addObserver(observer)
    onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
  }

  val infiniteTransition = rememberInfiniteTransition(label = "refresh_spin")
  val refreshRotation by
    infiniteTransition.animateFloat(
      initialValue = 0f,
      targetValue = 360f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(durationMillis = 850, easing = LinearEasing),
          repeatMode = RepeatMode.Restart,
        ),
      label = "refresh_angle",
    )
  val isSpinning = state.isLoading || state.isAlbumsLoading || state.isAlbumDetailLoading

  CompositionLocalProvider(LocalTactileController provides tactile) {
    Box(modifier = Modifier.fillMaxSize()) {
      Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
          TopAppBar(
            title = {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Image(
                  painter = painterResource(id = R.drawable.ic_chronolens_emblem),
                  contentDescription = null,
                  modifier = Modifier.size(30.dp).clip(RoundedCornerShape(9.dp)),
                )
                Text(
                  text = stringResource(R.string.app_name),
                  style = MaterialTheme.typography.headlineSmall,
                  fontWeight = FontWeight.SemiBold,
                )
              }
            },
            actions = {
              BouncyIconButton(
                onClick = {
                  val turningOn = !state.isSoundEnabled
                  viewModel.toggleSound()
                  if (turningOn) {
                    TactileSoundEngine.play(context, UiSoundType.SELECT, enabled = true)
                  }
                },
                modifier = Modifier.testTag("sound_toggle_button"),
              ) {
                Icon(
                  imageVector =
                    if (state.isSoundEnabled) Icons.Rounded.VolumeUp
                    else Icons.Rounded.VolumeOff,
                  contentDescription = stringResource(R.string.action_toggle_sound),
                )
              }
              if (state.permissionStatus != GalleryPermissionStatus.DENIED) {
                BouncyIconButton(
                  onClick = {
                    tactile.tap()
                    viewModel.refresh()
                  },
                  modifier = Modifier.testTag("refresh_gallery_button"),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = stringResource(R.string.action_refresh),
                    modifier =
                      Modifier.graphicsLayer {
                        rotationZ = if (isSpinning) refreshRotation else 0f
                      },
                  )
                }
              }
            },
            colors =
              TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.background,
              ),
          )
        },
      ) { innerPadding ->
        Box(
          modifier = Modifier.fillMaxSize().padding(innerPadding),
          contentAlignment = Alignment.TopCenter,
        ) {
          if (state.permissionStatus == GalleryPermissionStatus.DENIED) {
            PermissionGateCard(
              hasRequestedOnce = state.hasRequestedPermissionOnce,
              onRequestPermission = {
                tactile.open()
                permissionLauncher.launch(GalleryPermissionHelper.requiredPermissions())
              },
              onOpenSettings = {
                tactile.tap()
                val intent =
                  Intent(
                    Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                    Uri.fromParts("package", context.packageName, null),
                  )
                context.startActivity(intent)
              },
            )
          } else {
            Column(
              modifier = Modifier.fillMaxSize().widthIn(max = 960.dp),
            ) {
              if (state.permissionStatus == GalleryPermissionStatus.PARTIAL_ACCESS) {
                PartialAccessBanner(
                  onSelectMore = {
                    tactile.tap()
                    permissionLauncher.launch(GalleryPermissionHelper.requiredPermissions())
                  },
                  modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                )
              }

              AnimatedContent(
                targetState = state.activeTab,
                transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(150)) },
                label = "main_tab_transition",
                modifier = Modifier.weight(1f),
              ) { tab ->
                when (tab) {
                  GalleryTab.TIMELINE -> {
                    TimelineDestination(
                      state = state,
                      onSelectPreset = viewModel::selectPreset,
                      onOpenSingleDatePicker = {
                        tactile.tap()
                        showSingleDatePicker = true
                      },
                      onOpenDateRangePicker = {
                        tactile.tap()
                        showDateRangePicker = true
                      },
                      onStepPrevious = viewModel::stepPreviousPeriod,
                      onStepNext = viewModel::stepNextPeriod,
                      onFilterChanged = viewModel::setMediaFilter,
                      onJumpToLatest = {
                        tactile.select()
                        viewModel.jumpToLatestMedia()
                      },
                      onOpenMedia = { item -> viewModel.openViewer(item, fromAlbum = false) },
                    )
                  }

                  GalleryTab.ALBUMS -> {
                    AlbumsDestination(
                      albums = state.albums,
                      isAlbumsLoading = state.isAlbumsLoading,
                      selectedAlbum = state.selectedAlbum,
                      albumSummary = state.albumSummary,
                      albumSections = state.albumDaySections,
                      albumFilter = state.albumFilter,
                      isAlbumDetailLoading = state.isAlbumDetailLoading,
                      onSelectAlbum = viewModel::openAlbum,
                      onCloseAlbum = viewModel::closeAlbum,
                      onAlbumFilterChanged = viewModel::setAlbumFilter,
                      onOpenMedia = { item -> viewModel.openViewer(item, fromAlbum = true) },
                    )
                  }
                }
              }
            }
          }
        }
      }

      AnimatedVisibility(
        visible = state.permissionStatus != GalleryPermissionStatus.DENIED && state.viewerItemId == null,
        enter = fadeIn(tween(220)) + slideInVertically { it / 2 },
        exit = fadeOut(tween(150)) + slideOutVertically { it / 2 },
        modifier = Modifier.align(Alignment.BottomCenter),
      ) {
        FloatingGalleryDock(
          activeTab = state.activeTab,
          onSelectTab = { tab ->
            if (state.activeTab != tab) {
              tactile.select()
              viewModel.selectTab(tab)
            } else {
              tactile.tap()
            }
          },
          modifier =
            Modifier
              .windowInsetsPadding(WindowInsets.navigationBars)
              .padding(bottom = 14.dp),
        )
      }

      if (showSingleDatePicker) {
        val pickerInitial =
          if (state.dateSelection.isAllMedia()) DayKey.today()
          else state.dateSelection.startDate
        SingleDatePickerModal(
          initialDate = pickerInitial,
          onDismiss = { showSingleDatePicker = false },
          onConfirm = { pickedDate ->
            tactile.select()
            showSingleDatePicker = false
            viewModel.selectSingleDate(pickedDate)
          },
        )
      }

      if (showDateRangePicker) {
        val rangeStart =
          if (state.dateSelection.isAllMedia()) DayKey.today().minusDays(6)
          else state.dateSelection.startDate
        val rangeEnd =
          if (state.dateSelection.isAllMedia()) DayKey.today()
          else state.dateSelection.endDate
        DateRangePickerModal(
          initialStart = rangeStart,
          initialEnd = rangeEnd,
          onDismiss = { showDateRangePicker = false },
          onConfirm = { start, end ->
            tactile.select()
            showDateRangePicker = false
            viewModel.selectDateRange(start, end)
          },
        )
      }

      AnimatedVisibility(
        visible = state.viewerItemId != null,
        enter =
          fadeIn(tween(220)) +
            scaleIn(
              initialScale = 0.94f,
              animationSpec = spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessMediumLow),
            ),
        exit = fadeOut(tween(180)) + scaleOut(targetScale = 0.94f),
      ) {
        val viewerId = state.viewerItemId
        if (viewerId != null) {
          val viewerItems =
            if (state.viewerFromAlbum) state.filteredAlbumItems else state.filteredItems
          FullScreenMediaViewer(
            items = viewerItems,
            initialItemId = viewerId,
            exifDetails = state.exifDetails,
            isExifLoading = state.isExifLoading,
            onRequestDetails = viewModel::loadDetailsFor,
            onClose = viewModel::closeViewer,
          )
        }
      }
    }
  }
}

@Composable
private fun FloatingGalleryDock(
  activeTab: GalleryTab,
  onSelectTab: (GalleryTab) -> Unit,
  modifier: Modifier = Modifier,
) {
  val selectedIndex = if (activeTab == GalleryTab.TIMELINE) 0 else 1

  Surface(
    shape = CircleShape,
    color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.94f),
    tonalElevation = 6.dp,
    shadowElevation = 10.dp,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
    modifier = modifier.width(264.dp).height(60.dp),
  ) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize().padding(5.dp)) {
      val itemWidth = maxWidth / 2f
      val pillOffset by
        animateDpAsState(
          targetValue = itemWidth * selectedIndex,
          animationSpec =
            spring(
              dampingRatio = Spring.DampingRatioLowBouncy,
              stiffness = Spring.StiffnessMedium,
            ),
          label = "dock_pill_offset",
        )

      Box(
        modifier =
          Modifier
            .offset(x = pillOffset)
            .width(itemWidth)
            .fillMaxHeight()
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primaryContainer)
      )

      Row(modifier = Modifier.fillMaxSize()) {
        DockTabItem(
          label = stringResource(R.string.tab_timeline),
          activeIcon = Icons.Rounded.PhotoLibrary,
          inactiveIcon = Icons.Outlined.PhotoLibrary,
          selected = activeTab == GalleryTab.TIMELINE,
          onClick = { onSelectTab(GalleryTab.TIMELINE) },
          tag = "nav_photos_tab",
          modifier = Modifier.weight(1f).fillMaxHeight(),
        )
        DockTabItem(
          label = stringResource(R.string.tab_albums),
          activeIcon = Icons.Rounded.Collections,
          inactiveIcon = Icons.Outlined.Collections,
          selected = activeTab == GalleryTab.ALBUMS,
          onClick = { onSelectTab(GalleryTab.ALBUMS) },
          tag = "nav_albums_tab",
          modifier = Modifier.weight(1f).fillMaxHeight(),
        )
      }
    }
  }
}

@Composable
private fun DockTabItem(
  label: String,
  activeIcon: ImageVector,
  inactiveIcon: ImageVector,
  selected: Boolean,
  onClick: () -> Unit,
  tag: String,
  modifier: Modifier = Modifier,
) {
  val contentColor by
    animateColorAsState(
      targetValue =
        if (selected) MaterialTheme.colorScheme.onPrimaryContainer
        else MaterialTheme.colorScheme.onSurfaceVariant,
      animationSpec = tween(200),
      label = "dock_tab_color",
    )
  val iconScale by
    animateFloatAsState(
      targetValue = if (selected) 1.08f else 0.96f,
      animationSpec =
        spring(
          dampingRatio = Spring.DampingRatioMediumBouncy,
          stiffness = Spring.StiffnessMedium,
        ),
      label = "dock_icon_scale",
    )

  Row(
    modifier =
      modifier
        .clip(CircleShape)
        .bouncyClickable(pressedScale = 0.92f, onClick = onClick)
        .testTag(tag),
    horizontalArrangement = Arrangement.Center,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Icon(
      imageVector = if (selected) activeIcon else inactiveIcon,
      contentDescription = null,
      tint = contentColor,
      modifier =
        Modifier
          .size(20.dp)
          .graphicsLayer {
            scaleX = iconScale
            scaleY = iconScale
          },
    )
    Spacer(modifier = Modifier.width(6.dp))
    Text(
      text = label,
      style = MaterialTheme.typography.labelLarge,
      fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
      color = contentColor,
    )
  }
}

@Composable
private fun TimelineDestination(
  state: GalleryUiState,
  onSelectPreset: (com.example.model.QuickPreset) -> Unit,
  onOpenSingleDatePicker: () -> Unit,
  onOpenDateRangePicker: () -> Unit,
  onStepPrevious: () -> Unit,
  onStepNext: () -> Unit,
  onFilterChanged: (MediaFilter) -> Unit,
  onJumpToLatest: () -> Unit,
  onOpenMedia: (com.example.model.MediaItem) -> Unit,
) {
  Column(modifier = Modifier.fillMaxSize()) {
    PresetAndDateBar(
      dateSelection = state.dateSelection,
      onSelectPreset = onSelectPreset,
      onOpenSingleDatePicker = onOpenSingleDatePicker,
      onOpenDateRangePicker = onOpenDateRangePicker,
      onStepPrevious = onStepPrevious,
      onStepNext = onStepNext,
    )

    Spacer(modifier = Modifier.height(10.dp))

    LazyVerticalGrid(
      columns = GridCells.Adaptive(minSize = 112.dp),
      contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 104.dp),
      horizontalArrangement = Arrangement.spacedBy(6.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
      modifier = Modifier.fillMaxSize().testTag("media_grid"),
    ) {
      item(span = { GridItemSpan(maxLineSpan) }) {
        PeriodSummaryCard(
          summary = state.periodSummary,
          dateSelection = state.dateSelection,
          activeFilter = state.mediaFilter,
          onFilterChanged = onFilterChanged,
          modifier = Modifier.padding(bottom = 8.dp),
        )
      }

      if (state.isLoading && state.filteredItems.isEmpty()) {
        item(span = { GridItemSpan(maxLineSpan) }) {
          LoadingShimmerGridItems(modifier = Modifier.padding(top = 6.dp))
        }
      } else if (!state.isLoading && state.filteredItems.isEmpty()) {
        item(span = { GridItemSpan(maxLineSpan) }) {
          EmptyPeriodCard(
            hasItemsInOtherFilter = state.allPeriodItems.isNotEmpty(),
            latestMediaDay = state.latestMediaDay,
            onResetFilter = { onFilterChanged(MediaFilter.ALL) },
            onJumpToLatest = onJumpToLatest,
          )
        }
      } else {
        state.daySections.forEach { section ->
          item(
            key = "header_${section.day}",
            span = { GridItemSpan(maxLineSpan) },
          ) {
            DaySectionHeaderRow(section = section)
          }

          items(
            items = section.items,
            key = { "${it.mediaType}_${it.id}" },
          ) { mediaItem ->
            MediaThumbnailTile(
              item = mediaItem,
              onClick = { onOpenMedia(mediaItem) },
            )
          }
        }
      }
    }
  }
}
