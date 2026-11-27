# Automatic screenshots

`take_screenshots.py` produces the store/README screenshots on an **emulator** with
invented data (dark theme, 8 screens: list, note, swipe gesture, thread,
checklist, table, folders, a folder's content), so no personal notes ever end up in them.

1. `make_mock_backup.py` builds a mock backup (notes, checklists with nested entries,
   tables, folders, tags). Timestamps are relative to "now".
2. `take_screenshots.py` installs the debug APK on a clean emulator, imports that backup
   through the app's own *Backup > Import from Backup* flow, and drives the UI with
   `adb` + `uiautomator`, saving PNGs into
   `fastlane/metadata/android/en-US/images/phoneScreenshots/`.

```sh
./gradlew assembleDebug
emulator -avd Pixel_7 -no-snapshot &      # wait until it has booted
tools/screenshots/take_screenshots.py     # dark theme by default, --light for light,
                                          # --out DIR to write somewhere else
```

It only runs on serials starting with `emulator-` (so a connected phone is never touched).
The UI is found by visible labels, so if you rename a label in the app, adjust the steps in
`main()`. Edit `make_mock_backup.py` to change the demo content.

## Feature graphic

`make_feature_graphic.sh` builds the 1024x500 banner
(`fastlane/.../images/featureGraphic.png`) from screenshots 3 and 4 (the swipe, then the
thread it opens). It needs ImageMagick 7 and the Noto Sans font; re-run it after
`take_screenshots.py` so the banner follows the app's look.
