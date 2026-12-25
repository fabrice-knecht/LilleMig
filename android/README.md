# LilleMig for Android

One native Activity opens the packaged `lillemig.html` in the system WebView. JavaScript runs for touch interactions; the app requests no Android permissions and enables no network, file/content access, JS bridge or external navigation. Embedded images use data URLs. No server, account or runtime dependencies to download. A reasonably current Android System WebView is recommended.

## Build

From the repository root, confirm `lillemig.html` exists. Each variant copies that exact file into its generated assets at build time. Do not copy it into `android/src`.

Install JDK 17, [Gradle 8.9 binary distribution](https://gradle.org/releases/) and Android SDK command-line tools. Put `java`, `gradle` and `sdkmanager` on PATH; set `ANDROID_HOME` to your SDK directory. No wrapper executable or binary is vendored; the properties file records the Gradle version for packaging tools. First-time build-tool installation and Gradle dependency resolution require internet access; the APK does not.

```sh
sdkmanager --licenses
sdkmanager 'platforms;android-35' 'build-tools;35.0.0' 'platform-tools'
cd android
python tests/test_project.py
gradle --no-daemon clean assembleDebug assembleRelease
```

In Windows cmd use double quotes instead of single quotes for SDK package names. Find the installable debug APK in `android/build/outputs/apk/debug/` and the unsigned release APK under `android/build/outputs/apk/release/`. From `android/`, in Bash:

```sh
for apk in build/outputs/apk/{debug,release}/*.apk; do
  python tests/check_apk.py "$apk" || exit 1
  "$ANDROID_HOME/build-tools/35.0.0/aapt" dump permissions "$apk" || exit 1
done
adb install -r build/outputs/apk/debug/*.apk
adb shell am start -n app.lillemig.offline/.MainActivity
```

Permission output should show the package but no `uses-permission` lines. Turn on airplane mode, fully close and relaunch the app, then test each activity, embedded photos, touch controls and return navigation. Do not distribute a debug-signed APK as a production update.

**Without an SDK:** once publication rights are cleared and this workflow is in the GitHub default branch, open **Actions → Android debug APK → Run workflow** on the desired ref. The workflow builds both variants, verifies packaged source identity, checks permissions and the debug signature, and uploads only the debug APK as `LilleMig-debug`. This is a manual build, not a release or store submission.

## Why not F-Droid immediately?

A debug APK is not a store submission. F-Droid checks public source, free software licensing, asset redistribution rights and buildability.[1][2] Before submitting:

1. Have the rights holder select and add a FOSS license for the code. Review every embedded asset, especially the photograph whose HTML comment says local preview only. Record provenance, attribution, modifications and applicable license terms; replace anything without redistribution permission. No license is selected by this Android project.
2. Confirm permanent application ID `app.lillemig.offline` and initial version `1.0.0` (code `1`) before first distribution. Increase the code with each release. Publish the complete buildable sources and tag the tested revision; include the root HTML, not only the Android subdirectory.
3. Follow the packaging guide to prepare `fdroiddata/metadata/app.lillemig.offline.yml` with the actual public repository, chosen license and app description. For its build recipe use `subdir: android`, `gradle: [yes]` and the exact tested commit. Keep keystores, signed APKs and caches out of source control.[2]
4. From an `fdroiddata` checkout with `fdroidserver` installed, run `fdroid readmeta`, `fdroid lint app.lillemig.offline` and `fdroid build --verbose app.lillemig.offline:1` before sending a metadata merge request. Acceptance depends on F-Droid review.[1][2]

## Sources

[1] https://f-droid.org/docs/Inclusion_Policy
[2] https://f-droid.org/docs/Submitting_to_F-Droid_Quick_Start_Guide
