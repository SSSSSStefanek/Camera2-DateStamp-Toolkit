package org.phabplus.datestamp.example;

import android.content.SharedPreferences;
import android.graphics.Bitmap;
import org.phabplus.datestamp.StampOptions;
import org.phabplus.datestamp.StampRequest;
import org.phabplus.datestamp.android.BitmapDateStamp;

/** Adapt these methods at the host camera's shutter and SDR JPEG save boundaries. */
public final class CameraSaveIntegration {
    private static final String ENABLED = "datestamp_enabled";
    private CameraSaveIntegration() {}
    public static void setDateStampEnabled(SharedPreferences preferences, boolean enabled) {
        preferences.edit().putBoolean(ENABLED, enabled).apply();
    }
    // Call once for each capture, at the shutter event, not at asynchronous file save.
    public static StampRequest snapshot(SharedPreferences preferences, long shutterWallClockMs) {
        return new StampRequest(StampOptions.builder()
                .enabled(preferences.getBoolean(ENABLED, false)).build(), shutterWallClockMs);
    }
    // Host must normalize orientation/mirror policy first and handle metadata/encoding.
    // If disabled, the host skips decode and saves its original JPEG path instead.
    public static BitmapDateStamp.Result renderOnSaveWorker(Bitmap uprightSdr, StampRequest request) {
        return BitmapDateStamp.renderCopy(uprightSdr, request);
    }
}
