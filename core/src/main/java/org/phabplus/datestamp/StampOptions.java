package org.phabplus.datestamp;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Objects;
import java.util.TimeZone;

/** Immutable configuration. Defaults use the compact PhabPlus-style date. */
public final class StampOptions {
    public static final String DATE_ONLY = "dd-MM-yyyy";
    public static final String DATE_AND_TIME = "dd-MM-yyyy HH:mm";

    public enum Corner { BOTTOM_RIGHT, BOTTOM_LEFT, TOP_RIGHT, TOP_LEFT }

    public final boolean enabled;
    public final String pattern;
    public final Locale locale;
    public final Corner corner;
    /** Paint text size (not ink height), as fraction of the shorter displayed edge. */
    public final float textSizeFraction;
    public final float marginFraction;
    /** Horizontal font compression; leaves the date readable at a modest width. */
    public final float textScaleX;
    public final int fillArgb;
    public final int outlineArgb;
    /** Stroke width as fraction of text size. Zero disables the outline. */
    public final float outlineFraction;
    public final String fontFamily;
    public final boolean bold;
    private final TimeZone timeZone;

    private StampOptions(Builder b) {
        enabled = b.enabled;
        pattern = Objects.requireNonNull(b.pattern, "pattern");
        if (pattern.isEmpty() || pattern.length() > 64) {
            throw new IllegalArgumentException("Date pattern must be 1..64 characters");
        }
        locale = Objects.requireNonNull(b.locale, "locale");
        timeZone = (TimeZone) Objects.requireNonNull(b.timeZone, "timeZone").clone();
        corner = Objects.requireNonNull(b.corner, "corner");
        textSizeFraction = range(b.textSizeFraction, 0.005f, 0.25f, "textSizeFraction");
        marginFraction = range(b.marginFraction, 0f, 0.2f, "marginFraction");
        textScaleX = range(b.textScaleX, 0.5f, 1.5f, "textScaleX");
        fillArgb = b.fillArgb;
        outlineArgb = b.outlineArgb;
        outlineFraction = range(b.outlineFraction, 0f, 0.2f, "outlineFraction");
        fontFamily = Objects.requireNonNull(b.fontFamily, "fontFamily");
        if (fontFamily.trim().isEmpty()) throw new IllegalArgumentException("Empty fontFamily");
        bold = b.bold;
        String example = format(0);
        if (example.isEmpty() || example.length() > 128 || hasLineBreak(example)) {
            throw new IllegalArgumentException("Date format must produce 1..128 single-line characters");
        }
    }

    private static boolean hasLineBreak(String s) {
        return s.indexOf('\n') >= 0 || s.indexOf('\r') >= 0;
    }

    private static float range(float value, float min, float max, String name) {
        if (Float.isNaN(value) || Float.isInfinite(value) || value < min || value > max) {
            throw new IllegalArgumentException(name + " must be in [" + min + ", " + max + "]");
        }
        return value;
    }

    /** Format wall-clock capture time, not asynchronous save time or sensor monotonic time. */
    public String format(long captureEpochMillis) {
        SimpleDateFormat f = new SimpleDateFormat(pattern, locale);
        f.setTimeZone(timeZone);
        return f.format(new Date(captureEpochMillis));
    }

    public TimeZone getTimeZone() { return (TimeZone) timeZone.clone(); }

    public static Builder builder() { return new Builder(); }
    public Builder toBuilder() { return new Builder(this); }

    public static final class Builder {
        private boolean enabled = false;  // Opt in. Never change existing photos by default.
        private String pattern = DATE_ONLY;
        private Locale locale = Locale.US;
        private TimeZone timeZone = TimeZone.getDefault();
        private Corner corner = Corner.BOTTOM_RIGHT;
        private float textSizeFraction = 0.045f;
        private float marginFraction = 0.008f;
        private float textScaleX = 0.88f;
        private int fillArgb = 0xffffff00;
        private int outlineArgb = 0xff191919;
        private float outlineFraction = 0.035f;
        private String fontFamily = "sans-serif";
        private boolean bold = true;

        private Builder() { }
        private Builder(StampOptions v) {
            enabled = v.enabled; pattern = v.pattern; locale = v.locale;
            timeZone = v.getTimeZone(); corner = v.corner;
            textSizeFraction = v.textSizeFraction; marginFraction = v.marginFraction;
            textScaleX = v.textScaleX; fillArgb = v.fillArgb; outlineArgb = v.outlineArgb;
            outlineFraction = v.outlineFraction; fontFamily = v.fontFamily; bold = v.bold;
        }
        public Builder enabled(boolean v) { enabled = v; return this; }
        public Builder pattern(String v) { pattern = v; return this; }
        public Builder locale(Locale v) { locale = v; return this; }
        public Builder timeZone(TimeZone v) {
            timeZone = (TimeZone) Objects.requireNonNull(v, "timeZone").clone(); return this;
        }
        public Builder corner(Corner v) { corner = v; return this; }
        public Builder textSizeFraction(float v) { textSizeFraction = v; return this; }
        public Builder marginFraction(float v) { marginFraction = v; return this; }
        public Builder textScaleX(float v) { textScaleX = v; return this; }
        public Builder fillArgb(int v) { fillArgb = v; return this; }
        public Builder outlineArgb(int v) { outlineArgb = v; return this; }
        public Builder outlineFraction(float v) { outlineFraction = v; return this; }
        public Builder fontFamily(String v) { fontFamily = v; return this; }
        public Builder bold(boolean v) { bold = v; return this; }
        public StampOptions build() { return new StampOptions(this); }
    }
}
