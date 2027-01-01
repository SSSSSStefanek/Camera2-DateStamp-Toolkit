package org.phabplus.datestamp;

import java.util.Objects;

/** Platform-neutral layout for measured ink bounds relative to a text baseline. */
public final class StampLayout {
    public final float baselineX;
    public final float baselineY;
    public final float scale;
    public final float left;
    public final float top;
    public final float right;
    public final float bottom;

    private StampLayout(float x, float y, float s, float l, float t, float r, float b) {
        baselineX = x; baselineY = y; scale = s;
        left = x + s * l; top = y + s * t;
        right = x + s * r; bottom = y + s * b;
    }

    private static boolean finite(float f) { return !Float.isNaN(f) && !Float.isInfinite(f); }

    /**
     * Fit visible text and outline within an already-upright image. Coordinates are pixels.
     * Bounds include any negative overhang; strokeWidth refers to the unscaled paint stroke.
     * The entire label scales down proportionally only if necessary. Caller measures text.
     */
    public static StampLayout fit(int width, int height,
                                  float inkLeft, float inkTop, float inkRight, float inkBottom,
                                  float strokeWidth, float margin, StampOptions.Corner corner) {
        Objects.requireNonNull(corner, "corner");
        if (width <= 0 || height <= 0
                || !finite(inkLeft) || !finite(inkTop) || !finite(inkRight) || !finite(inkBottom)
                || !finite(strokeWidth) || !finite(margin)
                || inkRight <= inkLeft || inkBottom <= inkTop
                || strokeWidth < 0 || margin < 0 || 2d * margin >= Math.min(width, height)) {
            throw new IllegalArgumentException("Invalid image, ink bounds, stroke or margin");
        }
        float half = strokeWidth / 2f;
        float l = inkLeft - half, t = inkTop - half, r = inkRight + half, b = inkBottom + half;
        float inkWidth = r - l, inkHeight = b - t;
        if (!finite(inkWidth) || !finite(inkHeight)) throw new IllegalArgumentException("Bounds overflow");
        float s = Math.min(1f, Math.min((width - 2f * margin) / inkWidth,
                                       (height - 2f * margin) / inkHeight));
        if (!finite(s) || s <= 0f) throw new IllegalArgumentException("Empty fitted label");
        boolean atRight = corner == StampOptions.Corner.BOTTOM_RIGHT || corner == StampOptions.Corner.TOP_RIGHT;
        boolean atBottom = corner == StampOptions.Corner.BOTTOM_RIGHT || corner == StampOptions.Corner.BOTTOM_LEFT;
        float x = atRight ? width - margin - s * r : margin - s * l;
        float y = atBottom ? height - margin - s * b : margin - s * t;
        return new StampLayout(x, y, s, l, t, r, b);
    }
}
