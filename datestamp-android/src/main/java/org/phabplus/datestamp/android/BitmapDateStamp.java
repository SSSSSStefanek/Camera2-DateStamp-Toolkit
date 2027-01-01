package org.phabplus.datestamp.android;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.os.Build;

import org.phabplus.datestamp.StampLayout;
import org.phabplus.datestamp.StampOptions;
import org.phabplus.datestamp.StampRequest;

import java.util.Objects;

/** Original, camera-independent renderer. Input must be an upright, SDR bitmap. */
public final class BitmapDateStamp {
    private BitmapDateStamp() {}
    public static final long DEFAULT_MAX_COPY_PIXELS = 16_000_000L;

    public enum Status {
        STAMPED, DISABLED, TOO_LARGE, TOO_SMALL, UNSUPPORTED_BITMAP, RENDER_FAILED, OUT_OF_MEMORY
    }

    /** On any non-STAMPED result, bitmap is the unchanged caller-owned original. */
    public static final class Result {
        public final Bitmap bitmap;
        public final Status status;
        private Result(Bitmap bitmap, Status status) { this.bitmap = bitmap; this.status = status; }
        public boolean hasStamp() { return status == Status.STAMPED; }
    }

    public static Result renderCopy(Bitmap original, StampRequest request) {
        return renderCopy(original, request, DEFAULT_MAX_COPY_PIXELS);
    }

    /**
     * Safe integration point: prepares a separate copy when enabled, never modifies/recycles original.
     * Caller owns the new bitmap only when status is STAMPED. Call on the save worker.
     * On failure keep the original encoding/bytes, if available, and report status to the host app.
     * Memory limit is pixels for the extra copy, not a guarantee of available heap.
     */
    public static Result renderCopy(Bitmap original, StampRequest request, long maxCopyPixels) {
        Objects.requireNonNull(original, "original");
        Objects.requireNonNull(request, "request");
        if (original.isRecycled()) throw new IllegalArgumentException("Recycled bitmap");
        if (maxCopyPixels <= 0) throw new IllegalArgumentException("maxCopyPixels must be positive");
        if (!request.options.enabled) return new Result(original, Status.DISABLED);
        int w = original.getWidth(), h = original.getHeight();
        if (Math.min(w, h) < 32) return new Result(original, Status.TOO_SMALL);
        if ((long) w * h > maxCopyPixels) return new Result(original, Status.TOO_LARGE);
        Bitmap copy = null;
        try {
            // Do not silently flatten hardware, wide-gamut, F16, gained HDR or unknown-config images.
            if (original.getConfig() != Bitmap.Config.ARGB_8888
                    && original.getConfig() != Bitmap.Config.RGB_565) {
                return new Result(original, Status.UNSUPPORTED_BITMAP);
            }
            if (Build.VERSION.SDK_INT >= 26 && !Api26.isSrgb(original)) {
                return new Result(original, Status.UNSUPPORTED_BITMAP);
            }
            if (Build.VERSION.SDK_INT >= 34 && Api34.hasGainmap(original)) {
                return new Result(original, Status.UNSUPPORTED_BITMAP);
            }
            copy = original.copy(Bitmap.Config.ARGB_8888, true);
            if (copy == null) return new Result(original, Status.RENDER_FAILED);
            if (copy == original) return new Result(original, Status.RENDER_FAILED);
            drawOnPreparedBitmap(copy, request);
            return new Result(copy, Status.STAMPED);
        } catch (OutOfMemoryError oom) {
            recycleOwned(copy, original);
            return new Result(original, Status.OUT_OF_MEMORY);
        } catch (RuntimeException error) {
            recycleOwned(copy, original);
            return new Result(original, Status.RENDER_FAILED);
        }
    }

    private static void recycleOwned(Bitmap copy, Bitmap original) {
        if (copy != null && copy != original && !copy.isRecycled()) copy.recycle();
    }

    // Isolate references to newer platform APIs from code loaded on older Android versions.
    private static final class Api26 {
        static boolean isSrgb(Bitmap image) {
            android.graphics.ColorSpace color = image.getColorSpace();
            return color != null && color.isSrgb();
        }
    }
    private static final class Api34 {
        static boolean hasGainmap(Bitmap image) { return image.hasGainmap(); }
    }

    private static void drawOnPreparedBitmap(Bitmap target, StampRequest request) {
        StampOptions o = request.options;
        int w = target.getWidth(), h = target.getHeight(), shortEdge = Math.min(w, h);
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.SUBPIXEL_TEXT_FLAG);
        paint.setTextAlign(Paint.Align.LEFT);
        paint.setTypeface(Typeface.create(o.fontFamily, o.bold ? Typeface.BOLD : Typeface.NORMAL));
        paint.setTextSize(shortEdge * o.textSizeFraction);
        paint.setTextScaleX(o.textScaleX);
        paint.setStrokeJoin(Paint.Join.ROUND);
        paint.setStrokeCap(Paint.Cap.ROUND);

        float stroke = paint.getTextSize() * o.outlineFraction;
        if ((o.outlineArgb >>> 24) == 0) stroke = 0f;
        Rect ink = new Rect();
        paint.getTextBounds(request.text, 0, request.text.length(), ink);
        if (ink.isEmpty()) throw new IllegalArgumentException("Empty text ink");
        // Reserve a small pixel guard for rasterized anti-aliasing; account for outline.
        float margin = Math.max(1f, shortEdge * o.marginFraction);
        StampLayout placement = StampLayout.fit(w, h, ink.left, ink.top, ink.right, ink.bottom,
                stroke, margin, o.corner);

        Canvas canvas = new Canvas(target);
        int checkpoint = canvas.save();
        try {
            canvas.translate(placement.baselineX, placement.baselineY);
            canvas.scale(placement.scale, placement.scale);
            if (stroke > 0f) {
                paint.setColor(o.outlineArgb);
                paint.setStrokeWidth(stroke);
                paint.setStyle(Paint.Style.STROKE);
                canvas.drawText(request.text, 0f, 0f, paint);
            }
            paint.setColor(o.fillArgb);
            paint.setStyle(Paint.Style.FILL);
            canvas.drawText(request.text, 0f, 0f, paint);
        } finally {
            canvas.restoreToCount(checkpoint);
        }
    }
}
