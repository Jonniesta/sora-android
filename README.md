# Sora — Android app

This is an **Android APK project** embedding the Sora Great Wave fitness experience (v25). It is a native Android WebView shell, not a rewritten native Android UI.

## Build without Android Studio (GitHub Actions)

1. Create a **private** GitHub repository (recommended because your personal project should remain private).
2. Upload the **contents** of this archive, retaining `.github/workflows/build-android.yml` and directory structure.
3. Open **Actions** > **Build Sora Android APK** > **Run workflow** (or wait for the push build).
4. When the workflow finishes successfully, open its page, and download **Sora-Android-APK** from Artifacts.
5. Unzip the artifact, transfer `app-debug.apk` to your Android phone and open it to install. Android might ask you to allow installs from that file manager/browser.
6. Open **Sora** from your app drawer.

## Migrate data

The APK has separate local storage from Chrome and GitHub Pages. On the previous Sora website: **Progress > Export backup**, then in the Android app: **Progress > Import backup** and choose that JSON file. Confirm your history appears before deleting anything.

## What works

- Fully packaged local app screens, custom routines, workout logs, calendar and progress, offline app shell
- Internet lookup for exercise demos and foods when network access and source APIs allow
- Import JSON backup through Android file picker
- Export JSON backup through Android system Save dialog

## Limitations

- The APK has not been compiled or tested here: this environment lacks the Android SDK/Gradle and internet build access. The GitHub workflow handles compilation.
- This is a **debug APK** for personal sideloading, not a Play Store release. A production release needs your own signing key, an AAB, policy review, and extensive testing.
- The app stores records on-device. Uninstalling or clearing application storage may erase them; export backups regularly.
- Online media / food search depend on third-party services and network availability.
- Apps installed from this debug APK must be reinstalled with compatible signing to preserve data; different GitHub build runners may use different debug signing keys. For stable updates use a persistent release signing key.
- Some browser-only exports (e.g. CSV or print-to-PDF) might not work in the native container; JSON backup export is supported.

## Build with Android Studio

Open the folder in Android Studio. Let it sync Gradle (Android plugin 8.9.2, Gradle 8.11.1, Java 17, Android API 35). Use **Build > Build APK(s)**.
