<div align="center">

# 📸 ChronoLens

### A clean, offline-first Android gallery alternative for browsing photos, videos, and albums by date or time period — running locally on your device with a minimal native stack.

![Kotlin](https://img.shields.io/badge/Kotlin-2.4-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white)
![Material 3](https://img.shields.io/badge/Design-Material%203-0F666E?style=for-the-badge)
![Android](https://img.shields.io/badge/Android-API%2024%2B-3DDC84?style=for-the-badge&logo=android&logoColor=white)
![Offline First](https://img.shields.io/badge/Storage-Local%20MediaStore-2ea44f?style=for-the-badge)

</div>

---

## 📋 Table of Contents

- [About The Project](#-about-the-project)
- [Key Features](#-key-features)
- [How It Works](#-how-it-works)
- [Tech Stack](#-tech-stack)
- [Project Structure](#-project-structure)
- [Getting Started](#-getting-started)
- [Permissions](#-permissions)
- [License](#-license)
- [Contact](#-contact)

---

## 🎯 About The Project

Default phone galleries make it tedious to answer a simple question: *"What photos and videos did I take on Nov 2, or between Nov 2 and Nov 6?"* Instead of scrolling past thousands of items, **ChronoLens** queries your device's `MediaStore` directly for any single date, custom range, or preset period and summarizes everything captured in that window.

Built as a complete gallery replacement with **Photos** and **Albums** views, it avoids cloud sync, background services, and heavy third-party media libraries—relying on native Android APIs for thumbnail caching, EXIF inspection, video playback, and subtle tactile UI feedback.

---

## ✨ Key Features

| Module | What It Does |
|---|---|
| 📅 **Date & Range Explorer** | Filter by **All**, **Today**, **Yesterday**, **Last 7 days**, **This month**, or any custom single date / date range with day-stepping controls |
| 📊 **Period Summary Card** | Shows photo/video counts, combined storage size, total video duration, earliest-to-latest capture times, top folders, and an **All / Photos / Videos** toggle |
| 🖼️ **Photos & Albums Views** | Switch via a floating capsule dock between a day-grouped timeline and an album grid organized by device folders (`Camera`, `Screenshots`, etc.) |
| 🔍 **Full-Screen Media Viewer** | Swipeable pager with pinch-to-zoom and double-tap zoom for photos, inline `VideoView` scrubbing for videos, native share, and an EXIF metadata sheet |
| 🔊 **Tactile Motion & Sound** | Spring-physics press animations paired with lightweight `AudioTrack` PCM UI sounds and haptics (respects ringer mode with a top-bar mute toggle) |
| 🎨 **Adaptive Material 3 UI** | Dynamic color on Android 12+ with light/dark fallback themes, edge-to-edge layout, and shimmer loading states |

---

## 🔬 How It Works

```mermaid
flowchart LR
    A["📅 Date / Album Selection"] --> B["🗄️ DeviceMediaRepository\nMediaStore IO Query"]
    B --> C["📊 PeriodSummary\n& Day Grouping"]
    B --> D["🖼️ ThumbnailMemoryCache\nBounded LruCache"]
    C --> E["📱 Photos / Albums\nAdaptive Grid"]
    D --> E
    E --> F["🔍 Full-Screen Viewer\nZoom · Video · EXIF"]
```

---

## 🛠️ Tech Stack

| Category | Technology | Role |
|---|---|---|
| **Language** | Kotlin | Application logic, models, and UI |
| **UI & Motion** | Jetpack Compose + Material 3 | Adaptive grids, `HorizontalPager`, date pickers, spring animations |
| **Architecture** | MVVM (`AndroidViewModel` + `StateFlow`) | Unidirectional UI state and lifecycle-aware collection |
| **Media & Cache** | `MediaStore`, `ImageDecoder`, `ExifInterface`, `VideoView`, `LruCache` | Zero-dependency media querying, decoding, EXIF reading, and playback |
| **Concurrency** | Kotlin Coroutines (`Dispatchers.IO`) | Off-main-thread gallery queries and bitmap loading |
| **Audio Feedback** | Android `AudioTrack` | Synthesized static PCM sonification without bundled audio assets |

---

## 📂 Project Structure

```text
ChronoLens/
├── app/src/main/
│   ├── AndroidManifest.xml                   # Scoped media read permissions (API 24–36)
│   ├── res/font/                             # Bundled Outfit & Plus Jakarta Sans fonts
│   └── java/com/example/
│       ├── MainActivity.kt                   # Edge-to-edge entry point
│       ├── model/MediaModels.kt              # DayKey, DateSelection, MediaItem, AlbumInfo, Summary
│       ├── data/
│       │   ├── DeviceMediaRepository.kt      # MediaStore queries, album grouping & EXIF reader
│       │   └── ThumbnailMemoryCache.kt       # Bounded LruCache & full-size image decoder
│       └── ui/
│           ├── GalleryExplorerViewModel.kt   # State management & date/album filtering
│           ├── GalleryPermissionHelper.kt    # API-aware media permission handling
│           ├── GalleryExplorerScreen.kt      # Scaffold, floating dock & timeline host
│           ├── AlbumsScreen.kt               # Albums grid & folder detail view
│           ├── MediaViewerScreen.kt          # Full-screen photo/video pager & EXIF sheet
│           ├── Components.kt                 # Date bar, summary card, sliding filter & shimmer
│           ├── TactileFeedback.kt            # PCM sound engine, haptics & bouncy modifiers
│           └── theme/                        # Material 3 Color, Theme & Typography
└── app/src/test/java/com/example/            # Unit tests for date math & summary formatting
```

---

## 🚀 Getting Started

### Prerequisites

- **Android Studio** (JDK 11+) and **Android SDK 36**
- An Android phone or emulator running **Android 7.0 (API 24) or higher**

### Build & Run

```bash
# 1. Clone the repository
git clone <your-repo-url>
cd ChronoLens

# 2. Build the debug APK
gradle :app:assembleDebug
# Output: app/build/outputs/apk/debug/app-debug.apk

# 3. Run unit tests
gradle :app:testDebugUnitTest --tests com.example.GalleryLogicTest --tests com.example.ExampleUnitTest
```

You can also open the project directly in **Android Studio** and click **Run** to deploy to a connected device.

---

## 🔐 Permissions

ChronoLens requests only the minimum local media-read permissions needed for your Android version:

- **Android 14+ (API 34+)**: `READ_MEDIA_IMAGES`, `READ_MEDIA_VIDEO`, and `READ_MEDIA_VISUAL_USER_SELECTED` (supports partial gallery access)
- **Android 13 (API 33)**: `READ_MEDIA_IMAGES`, `READ_MEDIA_VIDEO`
- **Android 7.0–12L (API 24–32)**: `READ_EXTERNAL_STORAGE` (`maxSdkVersion="32"`)

---

## 📄 License

No license has been specified yet for this repository. If you plan to make this public for open-source reuse, consider adding an [MIT License](https://choosealicense.com/licenses/mit/).

---

## 📬 Contact

<div align="center">

**Abdur Rahman Khan**
Computer Science Undergraduate — UET Peshawar

[![Gmail](https://img.shields.io/badge/Gmail-D14836?style=for-the-badge&logo=gmail&logoColor=white)](mailto:abdurrehman200khan@gmail.com)
[![LinkedIn](https://img.shields.io/badge/LinkedIn-0077B5?style=for-the-badge&logo=linkedin&logoColor=white)](https://www.linkedin.com/in/abdur-rahman-khan-a51ba33ab/)
[![GitHub](https://img.shields.io/badge/GitHub-100000?style=for-the-badge&logo=github&logoColor=white)](https://github.com/AbdurRahmanKhan000)

If this project is useful to you, consider giving it a ⭐ — it helps others find it too.

</div>
