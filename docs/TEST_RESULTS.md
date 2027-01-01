# Validation status — 2027-01-01

| Layer | Result |
|---|---|
| Pure Java core, host Windows | PASS — 3090 assertions |
| Date options, capture snapshot, midnight UTC/Warsaw | PASS — host |
| Ink position, proportional fit, bounds across four corners | PASS — 128 deterministic random geometries per corner (host) |
| Host invalid input cases | PASS |
| Android build / SDK / Gradle | PASS — GitHub Actions, 1m35s |
| Android instrumentation | Compiled in CI; NOT RUN on device |
| Preview app on phone | PASS — installation/opening and interactive demo smoke test |
| Visible yellow stamp / selected bottom-left corner | PASS — screenshot |
| Device clock consistency | PASS — screenshot 14-07-2023; adb shell date confirmed Fri Jul 14 20:01:25 CEST 2023 |
| Exhaustive manual controls and persistence | NOT FULLY RECORDED |
| Integration into a real camera save pipeline | NOT RUN |
| Device-specific PHAB Plus Camera DATE TEST12 | Owner confirmed earlier separate implementation; not evidence for the new host integration |

## Build provenance
- Source commit: 15e58bf (initial source commit).
- Workflow: Build Android demo APK, first successful manual run, GitHub Actions.
- Debug APK size: 22,024 bytes.
- APK SHA-256 from the workflow artifact:
  41ef01970c4937b3044d5a5032698008e1549a46216164112a95a1dca6cc9713.
- Workflow compiled the Android library, demo and Android instrumentation sources,
  verified the APK signature and generated a checksum. The debug APK is a synthetic
  preview, not a camera or a patch for LineageOS.

## Device smoke test

Lenovo PHAB Plus PB1-770M, community LineageOS 19.1 / Android 12.1.
User confirmed the demo installed and its interactive menu worked. Screenshot shows
the enabled yellow stamp with compact date, selected bottom-left corner and adjustable
size. The phone's local date was set to 14 July 2023, independently confirmed by ADB;
the 2023 date in the screenshot is not the date of the test itself.

<img src="DEMO_SCREENSHOT.png" alt="Actual demo screen on the PHAB Plus test device" width="380">

Host test checks run during preparation and on Windows. The synthetic preview confirms
a real Android rendering path on this device. It does not verify capture permissions,
JPEG encoding/EXIF, front-camera mirroring or a real camera's save-thread behavior.
Android instrumentation, camera integration regressions and broader device compatibility
must be tested separately. Publication is a source alpha inviting independent adaptation.
