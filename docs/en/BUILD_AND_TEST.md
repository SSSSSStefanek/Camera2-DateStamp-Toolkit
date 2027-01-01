# Build and test

## Host-side tests (no Android SDK)
Install Python 3.8+ and a JDK (17 recommended), put both on PATH, then run in REPO:
~~~bat
java -version
python --version
python tools\run_host_tests.py
~~~
On Linux/macOS use python3 tools/run_host_tests.py. The command compiles core Java
sources into a temporary directory, executes assertions, and removes only that
temporary directory. CI uses the same script. A full JDK is recommended.

## Android build (local or GitHub Actions)
Use JDK 17, Gradle 8.9, Android SDK Platform 35 and Build Tools 34.0.0,
Android Gradle Plugin 8.7.3. See the official compatibility table:
https://developer.android.com/build/releases/agp-8-7-0-release-notes
Install via Android Studio or SDK Manager. Set ANDROID_HOME to SDK location or
configure local.properties locally. No SDK, Gradle executable or wrapper JAR
is bundled. Download Gradle from https://gradle.org/releases/ and add its bin to PATH.
From REPO:
~~~bat
gradle --version
gradle :core:hostTest :datestamp-android:assembleDebug :sample:assembleDebug :datestamp-android:assembleDebugAndroidTest
~~~
Optional generate a wrapper with gradle wrapper --gradle-version 8.9.
The debug demo APK is expected at sample\build\outputs\apk\debug\sample-debug.apk.
The demo targets API 32 for legacy local testing; it is not prepared for Play Store.
No extracted APK or signing key is supplied. Android Gradle uses a local debug key.

## Build in GitHub Actions (no local SDK)
The manual workflow Build Android demo APK has passed on GitHub (first run, 1m35s).
On GitHub go to Actions → Build Android demo APK → Run workflow → main. Open the
successful run, download the Camera2-DateStamp-Demo artifact and extract it. It includes
the debug APK, SHA256SUMS.txt, APK_INFO.txt and BUILD_INFO.txt. On Windows use
certutil -hashfile Camera2-DateStamp-Demo-debug.apk SHA256 and compare to
SHA256SUMS.txt before installing. The debug APK is not a camera app and requires
no camera access. The workflow compiles the instrumentation tests but does not run them.

## Run on a test phone or emulator
Use an authorized device; back up important data first. These commands do not change
the system or existing camera app. The demo has its own package and no camera access.
~~~bat
adb devices -l
adb install -r sample\build\outputs\apk\debug\sample-debug.apk
adb shell am start -n org.phabplus.datestamp.sample/.PreviewActivity
gradle :datestamp-android:connectedDebugAndroidTest
~~~
If multiple devices are connected, select the device in ADB using -s SERIAL and use
one connected test device for Gradle. Check Android instrumentation reports under
datestamp-android/build/reports/androidTests. Uninstall only the demo when done:
~~~bat
adb uninstall org.phabplus.datestamp.sample
~~~

## Actual camera integration regression checklist
Record the host camera revision, Android version, dimensions, and renderer status.

| Test | Acceptance criterion |
|---|---|
| OFF | No stamp; original capture/save path, no new JPEG encode |
| ON, rear/front | Visible correct yellow date, readable and in chosen corner |
| Portrait, landscape, mirrored front | Upright text in displayed image, no extra EXIF rotate |
| Date across midnight / zone change | Capture date matches each shot, not save time |
| Long text/date+time | No clipping; scaled down if necessary |
| Multiple resolutions | Proportional font/margin; no excessive RAM use |
| Bright/dark background | Legible dark outline |
| Burst, repeated saves | Correct per-frame dates; no stale request or camera crash |
| Flash/torch, HDR, video | No regressions in original functions; no stamp on video |
| Unsupported HDR/RAW or memory failure | Original preserved; clear warning |
| Metadata, gallery, sharing | Correct EXIF orientation, intended metadata, thumbnail and photo |
| Restart | Switch state retained |
| Latency | Measure several captures, compare enabled/disabled |

Do not publish an APK as universal until host-specific integration has been validated.
The test APK and AAR are build outputs, not included in this package.
