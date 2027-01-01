package org.phabplus.datestamp;

import java.time.Instant;
import java.util.Random;
import java.util.TimeZone;

public final class HostTests {
    private static int checks;
    private static void ok(boolean value, String message) {
        checks++;
        if (!value) throw new AssertionError(message);
    }
    private static void near(float a, float b) { ok(Math.abs(a-b) < .02f, a+" != "+b); }
    private static void rejects(Runnable r) {
        try { r.run(); } catch (IllegalArgumentException ex) { checks++; return; }
        throw new AssertionError("Expected invalid input rejection");
    }
    public static void main(String[] args) {
        long captured = Instant.parse("2026-12-31T23:30:00Z").toEpochMilli();
        StampOptions off = StampOptions.builder().build();
        ok(!off.enabled, "Opt-in"); ok(new StampRequest(off, captured).text.isEmpty(), "Off");
        TimeZone utc = TimeZone.getTimeZone("UTC");
        StampOptions on = off.toBuilder().enabled(true).timeZone(utc).build();
        utc.setRawOffset(3600000);
        ok(new StampRequest(on, captured).text.equals("31-12-2026"), "UTC snapshot");
        on.getTimeZone().setRawOffset(3600000);
        ok(on.format(captured).equals("31-12-2026"), "Getter defensive copy");
        StampOptions local = on.toBuilder().timeZone(TimeZone.getTimeZone("Europe/Warsaw")).build();
        ok(new StampRequest(local, captured).text.equals("01-01-2027"), "Midnight");
        ok(local.toBuilder().pattern(StampOptions.DATE_AND_TIME).build().format(captured)
                .equals("01-01-2027 00:30"), "Date+time");
        ok(on.fillArgb == 0xffffff00 && on.bold && on.corner == StampOptions.Corner.BOTTOM_RIGHT,
                "Visual defaults");
        ok(!off.enabled && on.enabled, "Options immutable");
        rejects(() -> off.toBuilder().textSizeFraction(Float.NaN).build());
        rejects(() -> off.toBuilder().marginFraction(-.01f).build());
        rejects(() -> off.toBuilder().textScaleX(Float.POSITIVE_INFINITY).build());
        rejects(() -> off.toBuilder().pattern("invalid!").build());
        rejects(() -> off.toBuilder().pattern("").build());
        rejects(() -> StampLayout.fit(20,20,0,-10,10,0,1,10,on.corner));
        rejects(() -> StampLayout.fit(20,20,0,-10,0,0,1,2,on.corner));
        Random rng = new Random(559);
        for (int i=0; i<128; i++) {
            int w=32+rng.nextInt(4000), h=32+rng.nextInt(4000);
            float margin=Math.min(w,h)*.008f;
            float l=-rng.nextInt(50), t=-20-rng.nextInt(200);
            float r=10+rng.nextInt(8000), b=rng.nextInt(50);
            for (StampOptions.Corner c : StampOptions.Corner.values()) {
                StampLayout g=StampLayout.fit(w,h,l,t,r,b,4,margin,c);
                ok(g.scale>0 && g.scale<=1, "Scale");
                ok(g.left>=margin-.02f && g.top>=margin-.02f
                        && g.right<=w-margin+.02f && g.bottom<=h-margin+.02f, "Inside image");
                boolean right=c==StampOptions.Corner.BOTTOM_RIGHT || c==StampOptions.Corner.TOP_RIGHT;
                boolean bottom=c==StampOptions.Corner.BOTTOM_RIGHT || c==StampOptions.Corner.BOTTOM_LEFT;
                near(right ? g.right : g.left, right ? w-margin : margin);
                near(bottom ? g.bottom : g.top, bottom ? h-margin : margin);
                near((g.right-g.left), (r-l+4)*g.scale);
                near((g.bottom-g.top), (b-t+4)*g.scale);
            }
        }
        StampLayout fitting=StampLayout.fit(1000,800,-2,-50,200,5,2,10,on.corner);
        near(fitting.scale,1);
        near(fitting.right,990); near(fitting.bottom,790);
        System.out.println("PASS: "+checks+" host assertions (format, options, four-corner layout)");
    }
}
