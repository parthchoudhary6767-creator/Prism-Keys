# Prism Keys — Android keyboard starter

A native Android Input Method Editor (IME) project with a dark translucent/glass-inspired surface, animated key taps, an in-keyboard toolbox/settings page, emoji grid, and 20 font-family preview presets.

## Important scope notes
- This is a working starter project, not a finished Gboard replacement. It currently implements basic English character entry, backspace, enter, emoji insertion, a settings page, and animated key feedback.
- The 20 font choices are Android system font-family presets. They preview immediately; they are **not 20 separately bundled font files**. Actual font files can be added later with their licenses.
- Emoji use the device's Unicode emoji renderer, so appearance depends on Android's emoji font/version. The included grid is the starter emoji pack.
- Android limits keyboard access to an IME service. The keyboard does not need internet access and this project requests no network permission.
- Android 12+ uses a subtle blur pulse on taps. Older Android versions get translucent glass-like surfaces and scale/opacity animation.

## Build entirely from your phone (easiest: GitHub Actions)
1. Extract this ZIP on your phone.
2. In your browser, create a GitHub account if needed and create a **public or private empty repository**.
3. Upload the extracted project files/folders to the repository (keep the folder structure; upload the contents of `PrismKeys`, not the outer folder).
4. Open the repository's **Actions** tab. The workflow named **Build Prism Keys APK** runs automatically after the workflow file is uploaded. If it does not, open the workflow and tap **Run workflow**.
5. Wait for the green check mark, open that run, and download the `PrismKeys-debug-apk` artifact.
6. Extract the downloaded artifact and install the APK. Android may ask you to allow installation from your browser/files app.
7. Open Prism Keys, tap **Enable Prism Keys**, enable it in Android settings, then tap **Choose Prism Keys** and select it.

This uses GitHub's cloud build machine, so you do not need Android Studio or a large local SDK download. You do need internet and a GitHub account.

## Build locally on Android (alternative)
An Android IDE app such as AndroidIDE may build this Gradle project on-device, but it may need to download the Android SDK, Gradle, and Android Gradle Plugin. That is a larger setup than the cloud workflow. App availability and compatibility vary by device.

## Customize
- Keyboard UI and key handling: `app/src/main/java/com/prismkeys/PrismImeService.kt`
- Launcher/setup screen: `MainActivity.kt`
- App identity and SDK versions: `app/build.gradle.kts`
- Emoji starter list: `emoji` in `PrismImeService.kt`
- Font presets: `fonts` in `PrismImeService.kt`

## Privacy
This starter has no internet permission and does not transmit typed text. Treat any keyboard you install as highly sensitive: only install builds from source you trust. Review code before using it for passwords or private messages.
