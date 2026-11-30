# JARVIS AI — Android starter project

This is a starter Android Studio project for a Hindi/English voice assistant.

## Included
- Futuristic dark interface
- Tap-to-talk speech recognition
- Hindi/English text-to-speech replies (voice availability depends on the phone's installed TTS engines)
- Basic commands: time, open YouTube, WhatsApp, camera, Settings, and Google search

## Build
1. Install Android Studio.
2. Open this `JarvisAndroid` folder.
3. Allow Gradle sync and install Android SDK 36 if prompted.
4. Connect your Android phone with USB debugging enabled, or use an emulator.
5. Press Run.

## Important limitations
- This is source code, not a prebuilt APK.
- It listens only after you tap the microphone. Always-on wake-word listening is not included.
- Speech recognition language switching depends on the Android speech-recognition provider. This prototype requests Hindi (India); some providers may recognize English too, but results vary.
- The lower-pitched TTS settings do not guarantee a male voice. Available voices depend on the phone's installed speech engine.
- The assistant currently has basic local commands, not a connected general-purpose AI brain. Add a secure backend for AI responses; never put a private API key directly in an APK.
- Android only permits sensitive actions through user-approved permissions and system interfaces. This app does not bypass device security.

## Build an APK without installing Android Studio (GitHub Actions)
1. Create a new GitHub repository and upload the contents of this folder.
2. Open the repository's **Actions** tab.
3. Select **Build JARVIS APK** and press **Run workflow** (or push to `main`).
4. When the workflow finishes, open its run and download the `jarvis-debug-apk` artifact.
5. Extract the ZIP on your phone and install `app-debug.apk`. Android may ask you to allow installation from that file app.

The workflow creates a debug APK for testing. A Play Store release needs a separately signed release build.
