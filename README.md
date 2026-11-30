# Muse — iOS-inspired Android music player

This is a native Android project (Kotlin + Jetpack Compose + Media3). It includes a GitHub Actions workflow that builds a debug APK in the cloud. You do **not** need Android Studio or a computer.

## Build the APK from your Android phone (GitHub cloud build)

### 1) Create a GitHub repository
1. Open https://github.com in Chrome and sign in (create a free account if needed).
2. Tap **+** → **New repository**.
3. Name it `muse-music-player`, choose **Public** or **Private**, and tap **Create repository**.

### 2) Upload the project files (not the ZIP itself)
1. On the new repository page, choose **Add file** → **Upload files**.
2. On your phone, extract `IosStyleMusic-AndroidProject.zip` first.
3. Open the extracted `IosStyleMusic` folder and select/upload its contents, including the hidden `.github` folder and `.github/workflows/build-apk.yml`.
   - Important: the repository root must contain `app`, `.github`, `build.gradle.kts`, `settings.gradle.kts`, and `gradle.properties`.
   - Do not upload only the ZIP file. GitHub must see the workflow file at `.github/workflows/build-apk.yml`.
4. Tap **Commit changes**.

### 3) Download the APK
1. In the repository, open the **Actions** tab.
2. Select **Build APK** → the latest successful run.
3. Scroll to **Artifacts** and tap **Muse-debug-apk** to download it.
4. Extract the downloaded artifact ZIP. Inside is `app-debug.apk`.
5. Tap `app-debug.apk` to install it. If Android asks, allow Chrome or Files to install unknown apps for this installation.

If the build fails, open the failed run and share the error log so it can be fixed.

## Included starter features
- iOS-inspired dark player screen
- Select audio files using Android's system file picker
- Playback controls and seek bar
- Favorites and library filter
- Local playback with ExoPlayer

## Current limitations
This starter focuses on in-app local playback. Background playback, notification/lock-screen controls, automatic media-library scanning, full playlist management, and a refined foldable two-pane layout are not yet implemented. The cloud workflow creates a **debug APK**, suitable for personal testing and installation, not a Play Store release.
