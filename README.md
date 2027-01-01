# ULTRON Android starter project

A dark-purple Android assistant starter project featuring a Lord Murugan-inspired visual avatar.

Included starter functions:
- Speech input through Android speech recognition (Tamil or English)
- Spoken responses through Android TextToSpeech
- Web search hand-off to the browser/search app
- App launching by Android package name (or Play Store search fallback)
- Android Settings shortcut
- Alarm creation hand-off to the device's clock app
- Lord Murugan-inspired ULTRON avatar artwork

## Important limitations
This folder is Android source code, **not a compiled or installable APK**. The current build environment does not contain the Android SDK or Gradle build tools, so an APK cannot be compiled or tested here. The question-answer function is currently a starter response, not a connected live AI model. Live AI requires a secure backend/provider integration; do not embed a private API key in a distributed APK. Android system actions are limited to actions Android permits.

## Build an APK
1. Install Android Studio on a computer.
2. Open this project folder in Android Studio and allow Gradle sync.
3. Install Android SDK API 35 if prompted.
4. Select **Build > Build Bundle(s) / APK(s) > Build APK(s)**.
5. Test the APK on your phone and scan it with Play Protect.

Package: `com.ultron.assistant`

## Build the APK using GitHub Actions (no Android Studio required on your phone)
1. Upload this project folder to a new GitHub repository.
2. Open the repository's **Actions** tab.
3. Select **Build ULTRON APK** and press **Run workflow**.
4. When the run finishes, open it and download the **ULTRON-debug-APK** artifact.
5. Extract the downloaded ZIP on your Android phone and tap `app-debug.apk` to install.
6. If Android asks, allow your browser or file manager to install unknown apps. Only install APKs you built from source you trust.

This workflow builds a debug APK. It is suitable for personal testing, not Play Store release signing.
