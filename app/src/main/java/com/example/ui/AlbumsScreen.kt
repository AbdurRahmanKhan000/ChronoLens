package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ThumbnailMemoryCache
import com.example.model.AlbumInfo
import com.example.model.DaySection
import com.example.model.Formatters
import com.example.model.MediaFilter
import com.example.model.MediaItem
import com.example.model.MediaType
import com.example.model.PeriodSummary

@Composable
fun AlbumsDestination(
  albums: List<AlbumInfo>,
  isAlbumsLoading: Boolean,
  selectedAlbum: AlbumInfo?,
  albumSummary: PeriodSummary,
  albumSections: List<DaySection>,
  albumFilter: MediaFilter,
  isAlbumDetailLoading: Boolean,
  onSelectAlbum: (AlbumInfo) -> Unit,
  onCloseAlbum: () -> Unit,
  onAlbumFilterChanged: (MediaFilter) -> Unit,
  onOpenMedia: (MediaItem) -> Unit,
  modifier: Modifier = Modifier,
) {
  BackHandler(enabled = selectedAlbum != null) {
    onCloseAlbum()
  }

  AnimatedContent(
    targetState = selectedAlbum,
    transitionSpec = {
      if (targetState != null) {
        (slideInHorizontally(tween(260)) { it / 4 } + fadeIn(tween(220))) togetherWith
          (slideOutHorizontally(tween(220)) { -it / 6 } + fadeOut(tween(180)))
      } else {
        (slideInHorizontally(tween(260)) { -it / 4 } + fadeIn(tween(220))) togetherWith
          (slideOutHorizontally(tween(220)) { it / 6 } + fadeOut(tween(180)))
      }
    },
    label = "albums_detail_transition",
    modifier = modifier.fillMaxSize(),
  ) { activeAlbum ->
    if (activeAlbum == null) {
      AlbumsGridContent(
        albums = albums,
        isLoading = isAlbumsLoading,
        onSelectAlbum = onSelectAlbum,
      )
    } else {
      AlbumDetailContent(
        album = activeAlbum,
        summary = albumSummary,
        sections = albumSections,
        activeFilter = albumFilter,
        isLoading = isAlbumDetailLoading,
        onBack = onCloseAlbum,
        onFilterChanged = onAlbumFilterChanged,
        onOpenMedia = onOpenMedia,
      )
    }
  }
}

@Composable
private fun AlbumsGridContent(
  albums: List<AlbumInfo>,
  isLoading: Boolean,
  onSelectAlbum: (AlbumInfo) -> Unit,
) {
  val totalItems = remember(albums) { albums.sumOf { it.itemCount } }
  val totalBytes = remember(albums) { albums.sumOf { it.totalSizeBytes } }

  LazyVerticalGrid(
    columns = GridCells.Adaptive(minSize = 158.dp),
    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 104.dp),
    horizontalArrangement = Arrangement.spacedBy(12.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
    modifier = Modifier.fillMaxSize().testTag("albums_grid"),
  ) {
    item(span = { GridItemSpan(maxLineSpan) }) {
      Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
        modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column {
            Text(
              text = "${albums.size} ${if (albums.size == 1) "album" else "albums"}",
              style = MaterialTheme.typography.titleLarge,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = "$totalItems items · ${Formatters.formatFileSize(totalBytes)}",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primaryContainer,
            modifier = Modifier.size(40.dp),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Icon(
                imageVector = Icons.Rounded.Folder,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.size(20.dp),
              )
            }
          }
        }
      }
    }

    if (isLoading && albums.isEmpty()) {
      item(span = { GridItemSpan(maxLineSpan) }) {
        LoadingShimmerGridItems()
      }
    } else if (!isLoading && albums.isEmpty()) {
      item(span = { GridItemSpan(maxLineSpan) }) {
        Surface(
          shape = RoundedCornerShape(24.dp),
          color = MaterialTheme.colorScheme.surfaceContainerLow,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.PhotoLibrary,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(34.dp),
            )
            Text(
              text = stringResource(R.string.empty_albums_title),
              style = MaterialTheme.typography.titleMedium,
            )
            Text(
              text = stringResource(R.string.empty_albums_subtitle),
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
    } else {
      items(
        items = albums,
        key = { it.bucketId },
      ) { album ->
        AlbumCard(
          album = album,
          onClick = { onSelectAlbum(album) },
        )
      }
    }
  }
}

@Composable
private fun AlbumCard(
  album: AlbumInfo,
  onClick: () -> Unit,
) {
  val context = LocalContext.current
  val coverBitmap: ImageBitmap? by
    produceState<ImageBitmap?>(initialValue = null, key1 = album.coverItem.id, key2 = album.bucketId) {
      value = ThumbnailMemoryCache.loadThumbnail(context, album.coverItem, sizePx = 440)
    }

  val tactile = LocalTactileController.current
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  val scale by
    animateFloatAsState(
      targetValue = if (isPressed) 0.94f else 1f,
      animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
      label = "album_press_scale",
    )
  val alpha by
    animateFloatAsState(
      targetValue = if (coverBitmap != null) 1f else 0f,
      animationSpec = tween(220),
      label = "album_cover_alpha",
    )

  Column(
    modifier =
      Modifier
        .fillMaxWidth()
        .graphicsLayer {
          scaleX = scale
          scaleY = scale
        }
        .clip(RoundedCornerShape(20.dp))
        .clickable(
          interactionSource = interactionSource,
          indication = androidx.compose.material3.ripple(),
          onClick = {
            tactile?.open()
            onClick()
          },
        )
        .testTag("album_card_${album.bucketId}"),
  ) {
    Box(
      modifier =
        Modifier
          .fillMaxWidth()
          .aspectRatio(1.05f)
          .clip(RoundedCornerShape(20.dp))
          .background(MaterialTheme.colorScheme.surfaceContainerHighest),
    ) {
      Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector =
            if (album.coverItem.mediaType == MediaType.VIDEO) Icons.Rounded.Videocam
            else Icons.Rounded.Image,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f),
          modifier = Modifier.size(32.dp),
        )
      }

      val bmp = coverBitmap
      if (bmp != null) {
        Image(
          bitmap = bmp,
          contentDescription = album.name,
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxSize().alpha(alpha),
        )
      }

      Box(
        modifier =
          Modifier
            .fillMaxWidth()
            .align(Alignment.BottomCenter)
            .background(
              Brush.verticalGradient(
                colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.62f))
              )
            )
            .padding(horizontal = 10.dp, vertical = 8.dp),
      ) {
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = Color.Black.copy(alpha = 0.55f),
          modifier = Modifier.align(Alignment.BottomEnd),
        ) {
          Text(
            text = "${album.itemCount}",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = Color.White,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
          )
        }
      }
    }

    Spacer(modifier = Modifier.height(8.dp))

    Text(
      text = album.name,
      style = MaterialTheme.typography.titleSmall,
      fontWeight = FontWeight.SemiBold,
      color = MaterialTheme.colorScheme.onSurface,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
      modifier = Modifier.padding(horizontal = 4.dp),
    )
    Text(
      text =
        buildString {
          if (album.photoCount > 0) append("${album.photoCount}p")
          if (album.photoCount > 0 && album.videoCount > 0) append(" · ")
          if (album.videoCount > 0) append("${album.videoCount}v")
          append(" · ${Formatters.formatFileSize(album.totalSizeBytes)}")
        },
      style = MaterialTheme.typography.labelSmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
      modifier = Modifier.padding(horizontal = 4.dp),
    )
  }
}

@Composable
private fun AlbumDetailContent(
  album: AlbumInfo,
  summary: PeriodSummary,
  sections: List<DaySection>,
  activeFilter: MediaFilter,
  isLoading: Boolean,
  onBack: () -> Unit,
  onFilterChanged: (MediaFilter) -> Unit,
  onOpenMedia: (MediaItem) -> Unit,
) {
  val tactile = LocalTactileController.current
  Column(modifier = Modifier.fillMaxSize()) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      BouncyIconButton(
        onClick = {
          tactile?.step()
          onBack()
        },
        modifier = Modifier.testTag("album_back_button"),
      ) {
        Icon(
          imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
          contentDescription = stringResource(R.string.action_back),
        )
      }
      Spacer(modifier = Modifier.width(4.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = album.name,
          style = MaterialTheme.typography.titleLarge,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = "${album.itemCount} items · ${Formatters.formatFileSize(album.totalSizeBytes)}",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }

    LazyVerticalGrid(
      columns = GridCells.Adaptive(minSize = 112.dp),
      contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 104.dp),
      horizontalArrangement = Arrangement.spacedBy(6.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
      modifier = Modifier.fillMaxSize().testTag("album_detail_grid"),
    ) {
      if (summary.totalCount > 0) {
        item(span = { GridItemSpan(maxLineSpan) }) {
          Box(modifier = Modifier.padding(bottom = 8.dp)) {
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

      if (isLoading && sections.isEmpty()) {
        item(span = { GridItemSpan(maxLineSpan) }) {
          LoadingShimmerGridItems()
        }
      } else {
        sections.forEach { section ->
          item(
            key = "album_header_${section.day}",
            span = { GridItemSpan(maxLineSpan) },
          ) {
            DaySectionHeaderRow(section = section)
          }
          items(
            items = section.items,
            key = { "album_${it.mediaType}_${it.id}" },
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
