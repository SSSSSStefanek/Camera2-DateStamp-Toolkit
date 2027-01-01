# Camera2-DateStamp-Toolkit

[Polska wersja](README_PL.md) · [Integration](docs/en/INTEGRATION.md) · [Build and test](docs/en/BUILD_AND_TEST.md)

**A small, opt-in date stamp for the camera app you already use.**

The missing ability to permanently print the capture date on a photograph is a good
reason why many users, including the author of the PHAB Plus maintenance project,
look for alternative camera applications. A built-in date switch is a simpler idea:
keep the existing camera and add a single useful, optional feature.
This project invites camera and custom-ROM maintainers to adapt the source to their own
save pipeline rather than install another camera application.

Default style when enabled: **01-01-2027** in compact bold yellow lettering,
bottom-right, with a thin dark outline. Time, location, size, colors, font family, and
horizontal scaling are configurable. The switch is OFF by default. It affects
new photographs only; it is not an EXIF editor or a video overlay.

## What is included

- [Platform-neutral core](core/src/main/java/org/phabplus/datestamp): immutable options,
  capture-time snapshot, locale/time-zone date formatting and ink-bound fitting.
- [Android renderer](datestamp-android/src/main/java/org/phabplus/datestamp/android):
  Canvas drawing onto a copy of an already-upright SDR Bitmap. Original untouched.
- [Sample](sample): interactive preview on an original synthetic image; no camera,
  gallery access or network permissions. Not a complete camera application.
- [Integration example](examples/CameraSaveIntegration.java): a standalone switch and
  save-worker adapter for an existing camera. Not an installable ROM patch.
- [Host and instrumentation tests](docs/TEST_RESULTS.md), reproducible build instructions,
  [attribution and proposed licensing](ATTRIBUTION_AND_LICENSING.md).

## Quick integration

~~~java
StampOptions options = StampOptions.builder()
    .enabled(preferences.getBoolean("datestamp_enabled", false))
    .build();
StampRequest request = new StampRequest(options, shutterWallClockMs);
// On the host camera's photo save worker, only when enabled and supported:
BitmapDateStamp.Result result = BitmapDateStamp.renderCopy(uprightSdrBitmap, request);
~~~

The host app owns the orientation normalization, JPEG encoding, EXIF preservation,
file saving and error handling. On a disabled or unsuccessful result keep the original
photo bytes if available. See the [complete integration guide](docs/en/INTEGRATION.md).
No camera HAL, kernel, flash, HDR, video or Android system settings are modified.

## Status

Independent experimental source preview (**v0.1.0-alpha.1**).
The underlying user experience was successfully tested on Lenovo PHAB Plus PB1-770M
running a community LineageOS 19.1 variant; that was a different, device-specific
implementation. The present code has passed host-side tests, but its Android build,
pixel rendering and camera integration have not been tested on hardware yet.
It is intended for adaptation, not claimed as universal drop-in compatibility.

No proprietary ROM binaries or extracted APKs, signing keys, fonts or device backups
are distributed. See [provenance](docs/PHABPLUS_PROVENANCE.md) and [license](LICENSE).
