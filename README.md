# Nitte Radio 📻

> The official campus radio and student podcast Android app for **NMAMIT (Nitte)** students.

Built with **Jetpack Compose (Material 3)**, **Media3 ExoPlayer + MediaSessionService**, **Hilt**, **Room Database**, and **DataStore Preferences**, matching the Figma UI design system.

---

## 🌟 Key Features

1. **Persistent Campus Radio & Podcasts (Foreground Media Player)**:
   - Plays live campus radio and student-hosted podcasts seamlessly across all screens.
   - **Background Playback**: Continues uninterrupted when navigating screens, locking the phone, or minimizing the app.
   - **Persistent Mini-Player**: Located in an Activity-scoped Scaffold slot directly above the bottom navigation bar so it never re-creates on screen transitions.
   - **Full Player Sheet**: Dark purple gradient (`#3A1E66` → `#1E1033`), live broadcast indicator, ±15s skip buttons, scrubber for podcasts, quality switcher, sleep timer, and queue preview.
   - **Audio Focus**: Automatically ducks on notifications and pauses on incoming calls.
   - **Network Loss Handling**: Retries live streams with exponential backoff; automatically switches to offline local files for downloaded episodes.

2. **Student-Hosted Podcasts & Offline Downloads**:
   - Filter by categories: *All*, *Fests*, *Placements*, *Tech*, *Campus Stories*.
   - In-app offline downloading with `EpisodeDownloadManager` (internal app storage).
   - "Download on Wi-Fi only" preference toggle with network state detection.
   - Resume playback position automatically saved per episode.
   - Native Android Share Sheet integration to share podcast links.

3. **Tomorrow's Playlist Voting**:
   - Live countdown to 8:00 PM closing time.
   - Real-time vote count tracking and comparative progress bars.
   - Vote / Voted toggle with an enforced 3-vote limit per student.
   - Persistent vote storage in Room DB and DataStore.

4. **Library & Storage Management**:
   - Segmented tabs: *Saved* (bookmarks), *Downloads* (offline storage), and *Recent* (listening history).
   - Green `OFFLINE` badge on downloaded episodes.
   - Storage usage indicator bar and one-tap "Manage" dialog to clear offline downloads.

5. **Student Profile**:
   - Profile card (*Rohan Shetty, 3rd-year CSE · Day scholar*) with editable fields.
   - Live statistics: Votes cast, Saved episodes, Downloads.
   - Notification switches: *Going live alerts*, *New episodes*, *Daily playlist reminder*, *Fest & placement updates*.
   - Audio stream quality selector: *Low (64 kbps)*, *Normal (128 kbps)*, *High (256 kbps)*.

---

## 🛠️ Architecture & Package Structure

```
com.nitte.radio/
├── Config.kt                         # Station stream URLs, channels & constants
├── MainActivity.kt                   # Single-activity host with Activity-scoped Scaffold
├── NitteRadioApp.kt                  # @HiltAndroidApp application entrypoint
├── data/
│   ├── model/                        # Domain models (Episode, Song, LiveChannel, UserProfile, PlaybackItem)
│   ├── local/
│   │   ├── AppDatabase.kt            # Room database (bookmarks, downloads, recently played, votes)
│   │   ├── dao/                      # DAOs (BookmarkDao, DownloadDao, RecentlyPlayedDao, SongVoteDao)
│   │   └── entity/                   # Room Entities
│   ├── preferences/
│   │   └── SettingsDataStore.kt      # DataStore preferences (stream quality, wifi-only, notifications)
│   └── repository/
│       ├── RadioRepository.kt        # Clean interface for Firebase or local repository
│       └── FakeRadioRepository.kt    # In-memory + Room backed repository with seed campus data
├── player/
│   ├── PlaybackState.kt              # StateFlow model for mini-player and full-player
│   ├── PlayerViewModel.kt            # Shared ViewModel scoped to MainActivity
│   ├── service/
│   │   └── RadioMediaSessionService.kt # MediaSessionService (Foreground Service with lockscreen & notification controls)
│   └── download/
│       └── EpisodeDownloadManager.kt # Offline audio downloader & storage manager
├── di/
│   └── AppModule.kt                  # Hilt Dependency Injection module
└── ui/
    ├── components/                   # AppTopBar, AppBottomNavBar, MiniPlayerBar
    ├── navigation/                   # Screen routes & AppNavGraph
    ├── screens/                      # HomeScreen, LiveRadioScreen, PodcastsScreen, EpisodeDetailScreen,
    │                                 # PlaylistVotingScreen, LibraryScreen, FullPlayerSheet, ProfileScreen
    └── theme/                        # Design system colors (#49277D, #FF9B45, #F7F5FA), typography, theme
```

---

## 📡 Where to Put Real Campus Radio Stream URLs

All live broadcast station URLs are configured in `app/src/main/java/com/nitte/radio/Config.kt`:

```kotlin
object Config {
    // Replace these URLs with your campus Icecast / Shoutcast / HLS server URLs:
    const val LIVE_STREAM_MAIN = "https://your-icecast-server.nmamit.in:8000/main.mp3"
    const val LIVE_STREAM_EVENTS = "https://your-icecast-server.nmamit.in:8000/events.mp3"
    const val LIVE_STREAM_MUSIC = "https://your-icecast-server.nmamit.in:8000/music.mp3"
    
    // ...
}
```

The app also contains bundled local audio files in `app/src/main/res/raw/` (`sample_radio.wav` and `sample_podcast.wav`) so that testing works immediately even without an active internet connection.

---

## 🔥 How to Connect Firebase

The app is built following the Clean Architecture Repository pattern behind `RadioRepository`. To connect Firebase:

1. **Add Firebase SDKs** to `app/build.gradle.kts`:
   ```kotlin
   implementation(platform("com.google.firebase:firebase-bom:33.2.0"))
   implementation("com.google.firebase:firebase-firestore-ktx")
   implementation("com.google.firebase:firebase-storage-ktx")
   implementation("com.google.firebase:firebase-messaging-ktx")
   ```
2. **Add `google-services.json`** into the `app/` directory and apply the `com.google.gms.google-services` plugin.
3. **Implement `FirebaseRadioRepository`**:
   - **Firestore Collections**:
     - `live_channels`: real-time stream status, current RJ, listener count.
     - `episodes`: podcast metadata, audio Storage URLs, categories.
     - `songs`: playlist voting tallies (using `FieldValue.increment(1)`).
     - `users/{uid}/votes`: user vote records (enforcing max 3 votes).
   - **Firebase Storage**:
     - Host high-quality podcast episode audio files (`.mp3` / `.aac`).
   - **Firebase Cloud Messaging (FCM)**:
     - Subscribe students to topics (`going_live`, `new_episodes`, `daily_playlist`) corresponding to their notification toggles in `ProfileScreen`.
4. **Update `AppModule.kt`**:
   Change the binding in `RepositoryModule`:
   ```kotlin
   @Binds
   @Singleton
   abstract fun bindRadioRepository(impl: FirebaseRadioRepository): RadioRepository
   ```

---

## 🎧 Key Components Explained

### 1. `RadioMediaSessionService` (Media3 Foreground Service)
- Extends `androidx.media3.session.MediaSessionService`.
- Instantiates an `ExoPlayer` configured with `AudioAttributes.Builder().setContentType(C.AUDIO_CONTENT_TYPE_MUSIC).setUsage(C.USAGE_MEDIA).build()`. Audio focus ducking and pausing are handled automatically by ExoPlayer.
- Registers `setHandleAudioBecomingNoisy(true)` to automatically pause playback when earphones are unplugged.
- Emits lock-screen and notification controls (`play/pause`, `skip +15s`, `skip -15s`, and `stop`) using `DefaultMediaNotificationProvider` on Android 8.0+.
- Employs an exponential backoff retry mechanism when a network stream drops, falling back gracefully to the local sound buffer if the connection remains unavailable.

### 2. `PlayerViewModel` (Shared Activity-Scoped Audio Controller)
- Scoped to `MainActivity` via `@HiltViewModel`.
- Binds to `RadioMediaSessionService` via `MediaController.Builder`.
- Exposes a unified `StateFlow<PlaybackState>` observed simultaneously by both `MiniPlayerBar` (on every screen) and `FullPlayerSheet`.
- Seamlessly saves the resume position for student podcasts and restores it upon playback.
- Coordinates sleep timer countdowns and queue transitions.

### 3. `EpisodeDownloadManager`
- Manages downloading podcast audio files to the app's internal private storage (`context.filesDir/downloads`).
- Checks network conditions against `SettingsDataStore.wifiOnlyDownloadsFlow` to protect student mobile data.
- Stores download metadata in Room's `DownloadEntity` and updates `RadioRepository`.

---

## 🚀 Building & Running

### Prerequisites
- **JDK 17 or 21**
- **Android Studio Ladybug / Iguana or later**
- **Android SDK Platform 35** (minSdk 26, targetSdk 35)

### Build via Gradle
```bash
# Debug build
./gradlew assembleDebug

# Run unit tests
./gradlew test
```

### Run on Emulator / Physical Device
```bash
./gradlew installDebug
```
The app will be installed with the launcher name **Nitte Radio**.
