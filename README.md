<p align="center">
  <img src="fastlane/metadata/android/en-US/images/icon.png" width="120" alt="Chat Notes icon">
</p>

<h1 align="center">Chat Notes</h1>

<p align="center">
  Offline, chat-style notes to yourself: notes, checklists and tables.<br>
  No account, no internet access, no tracking.
</p>

> **Status:** early beta (`v0.1.0-beta`). Expect rough edges, and please report
> bugs on the [issue tracker](https://github.com/LudovicoWan29/ChatNotes/issues).

## Screenshots

<p align="center">
  <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/1.png" width="23%" alt="Screenshot 1">
  <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/2.png" width="23%" alt="Screenshot 2">
  <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/3.png" width="23%" alt="Screenshot 3">
  <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/4.png" width="23%" alt="Screenshot 4">
</p>

<p align="center">
  <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/5.png" width="23%" alt="Screenshot 5">
  <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/6.png" width="23%" alt="Screenshot 6">
  <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/7.png" width="23%" alt="Screenshot 7">
  <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/8.png" width="23%" alt="Screenshot 8">
</p>

The screenshots are generated automatically, see [tools/screenshots](tools/screenshots).

## Features

- **Chat-style notes:** type a message and it is saved in the thread. Messages can
  have their own threads, and a message (with its thread) can be moved into
  another message's thread.
- **Three note types:** free notes, **checklists** (nested thread view with
  collapsible parents, parent entries are checked when all their sub-entries are)
  and **tables** (typed columns including stars, sorting by column).
  A note can be converted to a checklist from the menu.
- **Folders and tags:** folders can hold any note type; custom tags with a color
  picker and a manage page.
- **Links:** paste a URL to name a thread; markdown links are rendered.
- **Multi-selection:** archive, export or delete several chats at once; copy or
  delete several messages at once.
- **Archive, import and export:** export/import a single chat, or back up and
  restore everything (merge or replace) from a JSON file.
- **Light and dark theme**, and a guided hands-on demo for first-time users.

## Privacy

- 100% offline: the app has no internet permission and no analytics or ads.
- All data stays on the device, in a local database.
- Cloud backup is disabled on purpose. Local device-to-device transfer and the
  in-app export remain available as the backup paths.

## Install

The app is not published yet. Once accepted, it will be available on
[F-Droid](https://f-droid.org/). Until then you can build it yourself (see below).

## Build

Requirements: JDK 17 and the Android SDK (platform 35). Point Gradle to the SDK
with `sdk.dir` in `local.properties` (Android Studio does this for you).

```sh
# debug build, installable straight away
./gradlew assembleDebug
# -> app/build/outputs/apk/debug/app-debug.apk

# release build (minified)
./gradlew assembleRelease
# -> app/build/outputs/apk/release/
```

Without a keystore the release APK is **unsigned** (this is what F-Droid builds,
it signs the APK with its own key). To get a signed, installable release APK
locally, create a keystore (for example with `keytool -genkeypair`) outside the
repository and add these lines to `local.properties` (which is git-ignored):

```properties
release.storeFile=/path/to/your-release.jks
release.storePassword=...
release.keyAlias=...
release.keyPassword=...
```

Never commit a keystore or its passwords.

## Tech

Kotlin, Jetpack Compose (Material 3), Room, Navigation Compose, kotlinx
serialization. The list of open-source libraries and their licenses is also shown
in the app (About, Open-source libraries).

## Contributing

Bug reports and ideas are welcome on the
[issue tracker](https://github.com/LudovicoWan29/ChatNotes/issues).

## License

Chat Notes is free software, licensed under the
[GNU General Public License v3.0 only](LICENSE).
