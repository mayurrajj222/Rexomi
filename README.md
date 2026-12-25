# CineNova — Android TV Streaming & Discovery App

**CineNova** is a dark-mode-only Android TV application built with **Kotlin** and **Jetpack Compose for TV** (`androidx.tv:tv-material`). It provides local multi-profile management, full TMDB catalog discovery, and native MP4 video playback powered by **AndroidX Media3 (ExoPlayer)**.

---

## Key Features
go go
- **Original Branding & Animated Splash Screen**
  - Custom vector aperture-play logo (`CineNovaLogoMark`), dark obsidian visual identity (`#0A0B10` with `#FF3D57` crimson & `#F59E0B` amber accents), and animated scale/alpha/glow splash screen.
- **Local Multi-Profile Support (No Accounts Required)**
  - Profile selection screen shown on every launch.
  - Create profiles with custom names, avatar colors, icons, and Kids profile toggle; delete profiles in Manage mode.
  - Separate Room-backed **My List** watchlists and **Continue Watching** playback progress per profile.
- **TMDB Integration**
  - Out-of-the-box TMDB v3 integration via Retrofit + OkHttp + Kotlinx Serialization.
  - Graceful loading, error-with-retry, and empty states.
- **Home Screen**
  - Auto-advancing **Featured Hero Banner**
  - **Continue Watching** (profile-specific with progress bars)
  - **My List** (profile-specific)
  - **Trending Today** & **Trending This Week**
  - **Latest Movies**, **Popular Movies**, **Popular TV Shows**
  - **Ongoing Shows**, **Airing Today**, **Upcoming Movies**, **Top Rated**
  - **Browse by Genre** (navigates to pre-filtered discovery)
  - **Recommendations For You**
- **Discovery & Details**
  - Search & filter by Media Type (All / Movies / TV Shows), Genre, Sort Order (Most Popular / Top Rated / Release Date), and Release Year.
  - Movie & TV Show details with ratings, release date, runtime, genres, synopsis, **Cast** row, **Seasons & Episodes** selector/list for TV shows, and **More Like This** recommendations.
- **Native Video Playback (Media3 ExoPlayer)**
  - Plays `https://samplelib.com/mp4/sample-30s.mp4` natively without any `WebView`.
  - D-pad & media-key controls: Play/Pause, Seek bar, 10s Rewind/Forward, Aspect Ratio toggle (`Fit` / `Zoom` / `Fill`), **Resume** from saved position, and **Audio Track** selector overlay.

---

## Application Screens

> **Note:** Live emulator screenshots could not be captured on the build machine due to local disk space constraints preventing Android TV system-image installation. The application can be launched on any Android TV emulator or physical Android TV device using the build instructions below.

| Screen | Description |
| :--- | :--- |
| **Splash** | Animated CineNova logo and tagline transitioning to Profile Selection. |
| **Profile Selection** | Local profile cards, "Add Profile" modal, and "Manage Profiles" deletion mode. |
| **Home** | Featured hero carousel + all 12 TMDB & profile-specific content shelves. |
| **Discovery / Search** | Search input + Type, Sort, Year, and Genre filters with adaptive TV grid. |
| **Media Details** | Backdrop, poster, metadata, Play/Resume, My List toggle, Cast, Seasons/Episodes, Recommendations. |
| **Video Player** | Fullscreen Media3 ExoPlayer with D-pad overlay, seek, resize mode, audio track selector, and resume persistence. |

---

## Technology Stack & Dependencies

- **Language:** Kotlin 2.0.21
- **UI:** Jetpack Compose BOM `2024.12.01`, `androidx.tv:tv-material:1.0.0`, Material Icons Extended
- **Navigation:** `androidx.navigation:navigation-compose:2.8.5`
- **Local Persistence:** Room `2.6.1` (KSP)
- **Networking & JSON:** Retrofit `2.11.0`, OkHttp `4.12.0`, Kotlinx Serialization `1.7.3`
- **Image Loading:** Coil Compose `2.7.0`
- **Media Playback:** AndroidX Media3 (`media3-exoplayer`, `media3-ui`, `media3-common`) `1.5.1`
- **Testing:** JUnit 4, Kotlinx Coroutines Test

---

## Prerequisites & Setup Instructions

1. **Android Studio** (Ladybug or newer recommended) with **JDK 17**.
2. **Android SDK** with Platform API 35 (`compileSdk = 35`, `minSdk = 24`).
3. Clone the repository:
   ```bash
   git clone https://github.com/mayurrajj222/Rexomi.git
   cd Rexomi
   ```

---

## TMDB API Key Configuration (For Developers)

The project is pre-configured in `app/build.gradle.kts` so it **works out of the box** immediately after cloning and building—end users do not need to enter an API key.

To override with your own TMDB credentials during development, add the following to `local.properties` (ignored by Git):

```properties
TMDB_API_KEY=your_tmdb_v3_api_key
TMDB_READ_ACCESS_TOKEN=your_tmdb_v4_read_access_token
```

---

## Build & Installation Instructions

### Build Debug APK & Run Unit Tests
```bash
./gradlew testDebugUnitTest assembleDebug
```
The generated APK will be at:
`app/build/outputs/apk/debug/app-debug.apk`

### Install on an Android TV Emulator or Device
```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb shell am start -n com.cinenova.tv/.MainActivity
```

---

## Known Limitations & Unverified Features

- **Reference Media Source:** TMDB provides metadata and trailers, not full-length video streams. Native playback uses the configured reference MP4 URL (`https://samplelib.com/mp4/sample-30s.mp4`) for all titles.
- **Audio Track Switching:** The player enumerates and switches `C.TRACK_TYPE_AUDIO` tracks via Media3 `TrackSelectionParameters`. Because `sample-30s.mp4` contains a single audio stream, multi-language audio switching can only be exercised with a multi-audio stream.
- **Emulator / Physical Device Runtime Verification:** The project compiles cleanly (`./gradlew assembleDebug`) and passes unit tests (`./gradlew testDebugUnitTest`), but live Android TV emulator/device runtime testing and screenshot capture were not executed due to local disk space constraints.
