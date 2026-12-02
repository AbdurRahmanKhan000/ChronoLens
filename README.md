# ChronoLens

A fast, offline-first Android gallery alternative built with **Kotlin** and **Jetpack Compose**. ChronoLens organizes your device photos and videos into a clean **Photos** timeline and **Albums** browser, with instant single-date and date-range filtering, rich capture summaries, EXIF metadata inspection, spring-physics animations, and subtle synthesized tactile UI sounds.

---

## Key Features

- **Complete Gallery & Albums Browser**
  - **Photos Timeline**: Displays your entire device gallery grouped by day with adaptive grid columns and smooth thumbnail caching.
  - **Albums View**: Automatically groups device folders (`Camera`, `Screenshots`, `Downloads`, etc.) with cover previews, item counts, and total storage sizes, plus an in-app album detail view.
- **Date & Time-Period Explorer**
  - Filter instantly using quick presets (**All**, **Today**, **Yesterday**, **Last 7 days**, **This month**) or pick any custom **Single Date** or **Date Range**.
  - Step backward and forward across days or multi-day spans with directional transitions, or jump straight to the most recent day with media when viewing an empty date.
- **Capture & Storage Summary**
  - Displays total item counts, photo vs. video breakdown with an animated proportion bar, combined file size, total video duration, earliest-to-latest capture window, and top folders.
  - Switch between **All**, **Photos**, and **Videos** using a sliding segmented filter bar.
- **Full-Screen Photo & Video Viewer**
  - Swipe horizontally across items in the selected period or album.
  - **Photos**: Pinch-to-zoom, double-tap animated zoom, pan support, and a floating bottom action dock.
  - **Videos**: Inline playback with play/pause controls, scrub slider, and elapsed/total duration.
  - **Inspector & Sharing**: View file dimensions, storage size, device folder path, and camera EXIF details (camera model, focal length, aperture, shutter speed, ISO, and GPS tag presence), or share directly via Android's share sheet.
- **Tactile Motion & Audio Feedback**
  - Spring-physics press animations on buttons, filter chips, album cards, and media tiles.
  - Lightweight PCM-synthesized tactile sounds and haptic feedback via `AudioTrack` (`USAGE_ASSISTANCE_SONIFICATION`), respecting the device ringer mode and an in-app sound toggle in the top bar.
- **Privacy-First & Minimal Stack**
  - Queries `MediaStore` directly on-device with zero cloud uploads, zero background tracking, and no heavy third-party image, video, or database libraries.
  - Supports Material You dynamic color on Android 12+ with adaptive light and dark themes.

---

## Tech Stack

- **Language**: Kotlin
- **UI Framework**: Jetpack Compose + Material Design 3 (`enableEdgeToEdge`, adaptive grids, `HorizontalPager`, `DatePicker`, `DateRangePicker`)
- **Architecture**: MVVM (`ViewModel`, `StateFlow`, `collectAsStateWithLifecycle`) + Repository pattern
- **Concurrency**: Kotlin Coroutines (`Dispatchers.IO` for `MediaStore` & EXIF queries)
- **Media & Graphics**: Native Android `MediaStore`, `ContentResolver.loadThumbnail`, `ImageDecoder`, `ExifInterface`, `VideoView`, and a bounded `LruCache`
- **Audio Feedback**: Native `AudioTrack` static PCM synthesizer
- **Typography**: `Outfit` and `Plus Jakarta Sans` bundled locally in `res/font/`

---

## Permissions

ChronoLens reads device media locally and handles scoped permissions across Android versions:

- **Android 14+ (API 34+)**: `READ_MEDIA_IMAGES`, `READ_MEDIA_VIDEO`, and `READ_MEDIA_VISUAL_USER_SELECTED` (with a banner to add more items if limited access is selected)
- **Android 13 (API 33)**: `READ_MEDIA_IMAGES`, `READ_MEDIA_VIDEO`
- **Android 7.0–12L (API 24–32)**: `READ_EXTERNAL_STORAGE` (`maxSdkVersion="32"`)

---

## Project Structure

```text
app/src/main/java/com/example/
├── MainActivity.kt                     # Edge-to-edge activity entry point
├── model/
│   └── MediaModels.kt                  # DayKey, DateSelection, MediaItem, AlbumInfo, PeriodSummary
├── data/
│   ├── DeviceMediaRepository.kt        # MediaStore queries, album grouping, EXIF & summary builders
│   └── ThumbnailMemoryCache.kt         # Bounded LruCache for thumbnails and oriented full-size photos
└── ui/
    ├── GalleryExplorerViewModel.kt     # Reactive UI state, filtering, album & viewer management
    ├── GalleryPermissionHelper.kt      # API-aware media permission evaluation
    ├── GalleryExplorerScreen.kt        # Main scaffold, floating capsule dock, timeline host
    ├── AlbumsScreen.kt                 # Album grid and day-grouped album detail screen
    ├── MediaViewerScreen.kt            # Swipeable full-screen viewer, VideoView player, EXIF sheet
    ├── Components.kt                   # Date bar, summary card, sliding filter bar, shimmer grid
    ├── TactileFeedback.kt              # Synthesized PCM sound engine, haptics, bouncy modifiers
    └── theme/
        ├── Color.kt                    # Light & dark fallback color schemes
        ├── Theme.kt                    # Material You dynamic & adaptive theme setup
        └── Type.kt                     # Outfit & Plus Jakarta Sans typography scale
```

---

## Getting Started

### Prerequisites

- **Android Studio** (Meerkat / Ladybug or newer) or **Gradle** with JDK 11+
- Android SDK **36** (minimum supported device: **Android 7.0 / API 24**)

### Build & Run

1. Clone the repository:
   ```bash
   git clone <your-repo-url>
   cd ChronoLens
   ```
2. Build the debug APK:
   ```bash
   gradle :app:assembleDebug
   ```
   The compiled APK will be generated at:
   ```text
   app/build/outputs/apk/debug/app-debug.apk
   ```
3. Run unit tests:
   ```bash
   gradle :app:testDebugUnitTest --tests com.example.GalleryLogicTest --tests com.example.ExampleUnitTest
   ```
4. Install on a connected Android device or open the project in Android Studio and click **Run**.

---

## License

This project is open source and available under the [MIT License](LICENSE).
