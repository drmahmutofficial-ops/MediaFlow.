# MediaFlow — Android Studio project (v1.1)

## Included
- Arabic dark UI with Home and Downloads pages.
- Direct HTTP/HTTPS MP4 and MP3 file downloads using Android DownloadManager.
- Download progress, status, file size, open and share actions.
- Files saved to the public Downloads folder.
- Download IDs persisted locally.

## Important limitations
- This app accepts direct `.mp4` and `.mp3` file URLs only.
- It does not download from YouTube pages, bypass DRM, or evade platform restrictions.
- It does not extract MP3 audio from video in this version.
- The project source is provided; no compiled APK is included.

## Build
1. Open this folder in a recent Android Studio.
2. Use JDK 17 and install Android SDK Platform 35.
3. Sync Gradle.
4. Select Build > Build Bundle(s) / APK(s) > Build APK(s).
5. Debug APK output: `app/build/outputs/apk/debug/app-debug.apk`.

Application ID: `com.mediaflow.app`
Version: `1.1`
