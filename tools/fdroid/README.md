# F-Droid submission

`io.github.ludovicowan29.chatnotes.yml` is the build recipe, ready to copy as-is (it is already in
the canonical format `fdroid rewritemeta` produces), to submit to
[fdroiddata](https://gitlab.com/fdroid/fdroiddata). It only points F-Droid at a git tag;
the texts and images come from `fastlane/metadata/android/en-US/`.

## Before tagging

- [ ] Bug fixes done, working tree clean, `./gradlew assembleRelease` passes.
- [ ] `versionName` / `versionCode` in `app/build.gradle.kts` are the ones for this release.
      (`versionCode` must go up for every later release.)
- [ ] `fastlane/metadata/android/en-US/changelogs/<versionCode>.txt` exists (max 500 chars).
- [ ] Screenshots / feature graphic regenerated if the UI changed
      (`tools/screenshots/take_screenshots.py`, `make_feature_graphic.sh`).
- [ ] Release APK tested, including an *update* over the previous release.
- [ ] If the version changed, update `versionName`, `versionCode`, `commit`,
      `CurrentVersion` and `CurrentVersionCode` in the recipe.

## Tag and publish the source

```sh
git push origin main
git tag -a v0.1.0-beta -m "First beta"
git push origin v0.1.0-beta
```

The tag name must match `commit:` in the recipe.

## Submit to F-Droid

1. Create a GitLab account and fork `fdroid/fdroiddata`.
2. Copy the recipe to `metadata/io.github.ludovicowan29.chatnotes.yml` in the fork, on a new
   branch.
3. Install the tools (Arch: `yay -S fdroidserver`; or use the
   `registry.gitlab.com/fdroid/fdroidserver:buildserver` Docker image) and check the recipe:
   ```sh
   fdroid lint io.github.ludovicowan29.chatnotes
   fdroid rewritemeta io.github.ludovicowan29.chatnotes
   fdroid build -v -l io.github.ludovicowan29.chatnotes
   ```
   Lint can only judge the category (`Writing`) inside the fork, which carries the list of valid
   categories; and it warns about a missing `apksigner` unless the Android build-tools are on
   the PATH (harmless for lint).
4. Open a merge request using the template; tick the checklist honestly. Expect review
   comments; reviewers mostly look at licensing, the scanner output and the build.
5. After the merge, the first build appears in the F-Droid repo within a few days. Later
   releases are picked up automatically from new `v*` tags (`UpdateCheckMode: Tags`).

## Things the reviewers may ask about

- No proprietary dependencies (checked: only AndroidX, Kotlin, JetBrains Compose artifacts and
  three Apache-2.0/MIT libraries).
- No network permission, no tracking, no Google services.
- `gradlePluginPortal()` is used for build plugins only (AboutLibraries, KSP, Kotlin).
- Release signing is read from `local.properties`; without it the APK is unsigned and
  F-Droid signs it with its own key.
