# Integration guide

## 1. Identify the host save pipeline
Use the actual open-source camera revision you maintain. Camera2 is an API rather
than a single standardized app. Find the still-photo shutter/capture request, the
preference UI, and the final full-resolution JPEG save worker. Do not patch random
DEX offsets or replace HALs. Existing JPEG EXIF metadata alone does not print a
visible date on the photograph.

## 2. Add the source
In a Gradle project, include the core and datestamp-android modules (adapt namespace
and build versions to the host) and add implementation project(':datestamp-android')
to the host module. Alternatively integrate the four Java source files into the
existing build with their package paths. No runtime external library is required
other than the Android platform and Java runtime. Minimum Android API 21 for this
renderer; test on the actual device. The example and demo do not request the camera.

## 3. Add a dedicated preference
Create a checkbox or switch labelled Date stamp. Persist the boolean in the host's
existing preferences (example key datestamp_enabled, default false). Its OFF state
must bypass the entire date-specific bitmap/encoding pipeline. Do not reuse the HDR
setting in a new host: leave HDR, flash and video logic unchanged. See
[CameraSaveIntegration.java](../../examples/CameraSaveIntegration.java).

## 4. Snapshot when the shutter is triggered
At each actual capture, snapshot immutable StampOptions and wall-clock capture time.
System.currentTimeMillis() at the host's shutter/capture event is a reasonable local
time source. If the host has a more accurate wall-clock capture timestamp, use it.
Do not pass Camera2 monotonic SENSOR_TIMESTAMP directly as Unix epoch milliseconds.
Keep the request attached to that frame through any queue, burst or delayed save.
The formatter takes a timezone snapshot; images captured across midnight use their
own event times.

~~~java
StampRequest request = new StampRequest(
        StampOptions.builder()
            .enabled(preferences.getBoolean("datestamp_enabled", false))
            .build(),
        shutterWallClockMs);
~~~

## 5. Integrate with full-size photo save
Keep the original encoded image and its metadata until the stamped output has been
successfully encoded and committed. If disabled, save via the original byte path,
without a new JPEG encode. For enabled normal SDR still JPEGs, use the app's established
pixel orientation/mirroring pipeline to obtain an upright bitmap in the final display
orientation. If the input cannot be safely normalized without losing HDR/RAW or other
data, skip stamping and report a status. On the save worker:

~~~java
BitmapDateStamp.Result result = BitmapDateStamp.renderCopy(uprightSdrBitmap, request);
if (result.hasStamp()) {
    // Host: encode result.bitmap with normal JPEG quality, transfer metadata,
    // ensure EXIF orientation matches the actual pixels, commit file atomically.
    // Recycle/release the new bitmap only when all downstream consumers are done.
} else {
    // Host: preserve original bytes/encoding; report result.status as appropriate.
}
~~~

Do NOT stamp the preview surface, the unrotated sensor buffer or the video frame.
Do not write a second orientation transform in EXIF. Use the same front-camera mirror
policy as the original app, then draw legible unmirrored text. Reapply EXIF dates, GPS
only according to the host's privacy policy, other intended metadata, and thumbnails
as appropriate. Do not claim preservation of all vendor-specific tags; verify it.
Raw, Ultra HDR/gainmap, wide color gamut and high-bit-depth paths are outside scope.
Never decode or encode the original on the main/UI thread just for stamping.

## 6. Tune style
| Setting | Default | Meaning |
|---|---|---|
| enabled | false | Explicit opt-in |
| pattern | dd-MM-yyyy | Java SimpleDateFormat, lowercase yyyy is calendar year |
| locale | Locale.US | Latin digits by default |
| timeZone | captured default zone | Set intended local zone at capture |
| corner | BOTTOM_RIGHT | Four corners |
| textSizeFraction | 0.045 | Paint text size / shorter image edge, not actual glyph height |
| marginFraction | 0.008 | Margin / shorter edge, at least one pixel |
| textScaleX | 0.88 | Compact horizontal spacing |
| fillArgb | 0xFFFFFF00 | Opaque yellow |
| outlineArgb | 0xFF191919 | Dark outline |
| outlineFraction | 0.035 | Outline stroke / text size; 0 disables |
| fontFamily | sans-serif | System font, no bundled font |
| bold | true | Bold typeface |

Use DATE_AND_TIME (dd-MM-yyyy HH:mm) if desired. Options builder validates ranges;
minimum/maximum values are in StampOptions.java. Font rendering varies by device.
The new Canvas design matches the intended style, not the exact old APK glyph pixels.

## 7. Fail safely and test
Result statuses: STAMPED creates a new caller-owned bitmap. DISABLED, TOO_LARGE,
TOO_SMALL, UNSUPPORTED_BITMAP, RENDER_FAILED and OUT_OF_MEMORY return the unchanged
original. Invalid programmer inputs (null, recycled original, nonpositive budget)
throw; invalid settings are rejected by the core. Catch integration errors in the host
before replacing the original photo. The default 16 million pixel budget is for the
copy only (~64 MB at maximum ARGB_8888), not JPEG decode, source memory or other buffers.
Lower it for older phones; measure memory. Don't silently omit a requested stamp:
the host should show a non-blocking warning if stamping failed.

Run the device and manual tests in [BUILD_AND_TEST.md](BUILD_AND_TEST.md).
