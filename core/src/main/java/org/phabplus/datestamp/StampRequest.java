package org.phabplus.datestamp;

import java.util.Objects;

/** Snapshot one per shutter event; never read mutable UI settings from the save thread. */
public final class StampRequest {
    public final StampOptions options;
    public final long captureEpochMillis;
    public final String text;

    public StampRequest(StampOptions options, long captureEpochMillis) {
        this.options = Objects.requireNonNull(options, "options");
        this.captureEpochMillis = captureEpochMillis;
        // Eager formatting captures the configured time zone and event time before delayed save.
        text = options.enabled ? options.format(captureEpochMillis) : "";
        if (options.enabled && (text.isEmpty() || text.length() > 128
                || text.indexOf('\n') >= 0 || text.indexOf('\r') >= 0)) {
            throw new IllegalArgumentException("Invalid formatted date stamp");
        }
    }
}
