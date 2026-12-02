package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.DeviceMediaRepository
import com.example.model.AlbumInfo
import com.example.model.DateSelection
import com.example.model.DayKey
import com.example.model.DaySection
import com.example.model.GalleryTab
import com.example.model.MediaExifDetails
import com.example.model.MediaFilter
import com.example.model.MediaItem
import com.example.model.MediaType
import com.example.model.PeriodSummary
import com.example.model.QuickPreset
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class GalleryUiState(
  val permissionStatus: GalleryPermissionStatus = GalleryPermissionStatus.DENIED,
  val hasRequestedPermissionOnce: Boolean = false,
  val activeTab: GalleryTab = GalleryTab.TIMELINE,
  val isSoundEnabled: Boolean = true,
  val dateSelection: DateSelection = DateSelection.AllMedia,
  val mediaFilter: MediaFilter = MediaFilter.ALL,
  val isLoading: Boolean = false,
  val allPeriodItems: List<MediaItem> = emptyList(),
  val filteredItems: List<MediaItem> = emptyList(),
  val daySections: List<DaySection> = emptyList(),
  val periodSummary: PeriodSummary = DeviceMediaRepository.buildSummary(emptyList()),
  val latestMediaDay: DayKey? = null,
  val albums: List<AlbumInfo> = emptyList(),
  val isAlbumsLoading: Boolean = false,
  val selectedAlbum: AlbumInfo? = null,
  val albumItems: List<MediaItem> = emptyList(),
  val filteredAlbumItems: List<MediaItem> = emptyList(),
  val albumDaySections: List<DaySection> = emptyList(),
  val albumSummary: PeriodSummary = DeviceMediaRepository.buildSummary(emptyList()),
  val albumFilter: MediaFilter = MediaFilter.ALL,
  val isAlbumDetailLoading: Boolean = false,
  val viewerItemId: Long? = null,
  val viewerFromAlbum: Boolean = false,
  val exifDetails: MediaExifDetails? = null,
  val isExifLoading: Boolean = false,
)

class GalleryExplorerViewModel(application: Application) : AndroidViewModel(application) {
  private val repository = DeviceMediaRepository(application)

  private val _uiState =
    MutableStateFlow(
      GalleryUiState(
        permissionStatus = GalleryPermissionHelper.evaluateStatus(application),
      )
    )
  val uiState: StateFlow<GalleryUiState> = _uiState.asStateFlow()

  private var queryJob: Job? = null
  private var albumsJob: Job? = null
  private var albumDetailJob: Job? = null
  private var exifJob: Job? = null

  init {
    if (_uiState.value.permissionStatus != GalleryPermissionStatus.DENIED) {
      loadMediaForCurrentPeriod()
      loadAlbums()
    }
  }

  fun syncPermissionStatus(fromUserPrompt: Boolean = false) {
    val updatedStatus = GalleryPermissionHelper.evaluateStatus(getApplication())
    val previousStatus = _uiState.value.permissionStatus
    _uiState.update { state ->
      state.copy(
        permissionStatus = updatedStatus,
        hasRequestedPermissionOnce = state.hasRequestedPermissionOnce || fromUserPrompt,
      )
    }
    if (updatedStatus != GalleryPermissionStatus.DENIED &&
      (previousStatus == GalleryPermissionStatus.DENIED || fromUserPrompt)
    ) {
      loadMediaForCurrentPeriod()
      loadAlbums()
    }
  }

  fun selectTab(tab: GalleryTab) {
    _uiState.update { it.copy(activeTab = tab) }
    if (tab == GalleryTab.ALBUMS &&
      _uiState.value.albums.isEmpty() &&
      _uiState.value.permissionStatus != GalleryPermissionStatus.DENIED
    ) {
      loadAlbums()
    }
  }

  fun toggleSound() {
    _uiState.update { it.copy(isSoundEnabled = !it.isSoundEnabled) }
  }

  fun selectPreset(preset: QuickPreset) {
    updateDateSelection(DateSelection.fromPreset(preset))
  }

  fun selectSingleDate(date: DayKey) {
    updateDateSelection(DateSelection.SingleDate(date))
  }

  fun selectDateRange(startDate: DayKey, endDate: DayKey) {
    val orderedStart = minOf(startDate, endDate)
    val orderedEnd = maxOf(startDate, endDate)
    val selection =
      if (orderedStart == orderedEnd) {
        DateSelection.SingleDate(orderedStart)
      } else {
        DateSelection.DateRange(orderedStart, orderedEnd)
      }
    updateDateSelection(selection)
  }

  fun stepPreviousPeriod() {
    updateDateSelection(_uiState.value.dateSelection.stepBackward())
  }

  fun stepNextPeriod() {
    val candidate = _uiState.value.dateSelection.stepForward()
    if (candidate is DateSelection.AllMedia) return
    val today = DayKey.today()
    if (candidate.startDate > today) return
    val clamped =
      if (candidate.endDate > today) {
        if (candidate.isSingleDay()) DateSelection.SingleDate(today)
        else DateSelection.DateRange(candidate.startDate, today)
      } else {
        candidate
      }
    updateDateSelection(clamped)
  }

  fun setMediaFilter(filter: MediaFilter) {
    _uiState.update { state ->
      val filtered = applyFilter(state.allPeriodItems, filter)
      state.copy(
        mediaFilter = filter,
        filteredItems = filtered,
        daySections = DeviceMediaRepository.groupByDay(filtered),
      )
    }
  }

  fun setAlbumFilter(filter: MediaFilter) {
    _uiState.update { state ->
      val filtered = applyFilter(state.albumItems, filter)
      state.copy(
        albumFilter = filter,
        filteredAlbumItems = filtered,
        albumDaySections = DeviceMediaRepository.groupByDay(filtered),
      )
    }
  }

  fun openAlbum(album: AlbumInfo) {
    _uiState.update {
      it.copy(
        selectedAlbum = album,
        albumFilter = MediaFilter.ALL,
        albumItems = emptyList(),
        filteredAlbumItems = emptyList(),
        albumDaySections = emptyList(),
        albumSummary = DeviceMediaRepository.buildSummary(emptyList()),
        isAlbumDetailLoading = true,
      )
    }
    albumDetailJob?.cancel()
    albumDetailJob =
      viewModelScope.launch {
        val items = repository.queryMediaForAlbum(album.bucketId)
        _uiState.update { state ->
          val filtered = applyFilter(items, state.albumFilter)
          state.copy(
            isAlbumDetailLoading = false,
            albumItems = items,
            filteredAlbumItems = filtered,
            albumDaySections = DeviceMediaRepository.groupByDay(filtered),
            albumSummary = DeviceMediaRepository.buildSummary(items),
          )
        }
      }
  }

  fun closeAlbum() {
    albumDetailJob?.cancel()
    _uiState.update {
      it.copy(
        selectedAlbum = null,
        albumItems = emptyList(),
        filteredAlbumItems = emptyList(),
        albumDaySections = emptyList(),
        isAlbumDetailLoading = false,
      )
    }
  }

  fun jumpToLatestMedia() {
    val latestDay = _uiState.value.latestMediaDay ?: return
    val today = DayKey.today()
    val selection =
      if (latestDay == today) DateSelection.fromPreset(QuickPreset.TODAY)
      else DateSelection.SingleDate(latestDay)
    updateDateSelection(selection)
  }

  fun refresh() {
    if (_uiState.value.permissionStatus == GalleryPermissionStatus.DENIED) return
    val state = _uiState.value
    if (state.activeTab == GalleryTab.TIMELINE) {
      loadMediaForCurrentPeriod()
    } else if (state.selectedAlbum != null) {
      openAlbum(state.selectedAlbum)
    } else {
      loadAlbums()
    }
  }

  fun openViewer(item: MediaItem, fromAlbum: Boolean = false) {
    _uiState.update {
      it.copy(viewerItemId = item.id, viewerFromAlbum = fromAlbum, exifDetails = null)
    }
  }

  fun closeViewer() {
    exifJob?.cancel()
    _uiState.update { it.copy(viewerItemId = null, exifDetails = null, isExifLoading = false) }
  }

  fun loadDetailsFor(item: MediaItem) {
    exifJob?.cancel()
    _uiState.update { it.copy(isExifLoading = true, exifDetails = null) }
    exifJob =
      viewModelScope.launch {
        val details = repository.loadExifDetails(item)
        _uiState.update { it.copy(isExifLoading = false, exifDetails = details) }
      }
  }

  private fun updateDateSelection(selection: DateSelection) {
    _uiState.update { it.copy(dateSelection = selection) }
    if (_uiState.value.permissionStatus != GalleryPermissionStatus.DENIED) {
      loadMediaForCurrentPeriod()
    }
  }

  private fun loadMediaForCurrentPeriod() {
    val selection = _uiState.value.dateSelection
    queryJob?.cancel()
    queryJob =
      viewModelScope.launch {
        _uiState.update { it.copy(isLoading = true) }
        val items =
          if (selection is DateSelection.AllMedia) {
            repository.queryAllMedia()
          } else {
            repository.queryMediaForPeriod(selection.startDate, selection.endDate)
          }
        val latestDay = if (items.isEmpty()) repository.findLatestMediaDay() else null
        _uiState.update { state ->
          val filtered = applyFilter(items, state.mediaFilter)
          state.copy(
            isLoading = false,
            allPeriodItems = items,
            filteredItems = filtered,
            daySections = DeviceMediaRepository.groupByDay(filtered),
            periodSummary = DeviceMediaRepository.buildSummary(items),
            latestMediaDay = latestDay,
          )
        }
      }
  }

  private fun loadAlbums() {
    albumsJob?.cancel()
    albumsJob =
      viewModelScope.launch {
        _uiState.update { it.copy(isAlbumsLoading = true) }
        val albums = repository.queryAlbums()
        _uiState.update { it.copy(isAlbumsLoading = false, albums = albums) }
      }
  }

  private fun applyFilter(items: List<MediaItem>, filter: MediaFilter): List<MediaItem> {
    return when (filter) {
      MediaFilter.ALL -> items
      MediaFilter.PHOTOS -> items.filter { it.mediaType == MediaType.PHOTO }
      MediaFilter.VIDEOS -> items.filter { it.mediaType == MediaType.VIDEO }
    }
  }
}
