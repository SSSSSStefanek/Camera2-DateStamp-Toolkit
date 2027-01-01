package org.phabplus.datestamp.android;

import android.graphics.Bitmap;
import android.graphics.Color;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.phabplus.datestamp.StampOptions;
import org.phabplus.datestamp.StampRequest;
import java.util.TimeZone;
import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public final class BitmapDateStampTest {
    private static StampRequest request(boolean enabled, StampOptions.Corner corner) {
        return new StampRequest(StampOptions.builder().enabled(enabled).corner(corner)
                .timeZone(TimeZone.getTimeZone("UTC")).build(), 1798761600000L);
    }
    @Test public void disabledAndBudgetKeepOriginal() {
        Bitmap b=Bitmap.createBitmap(640,480,Bitmap.Config.ARGB_8888);
        b.eraseColor(Color.GRAY);
        assertSame(b,BitmapDateStamp.renderCopy(b,request(false,StampOptions.Corner.BOTTOM_RIGHT)).bitmap);
        BitmapDateStamp.Result r=BitmapDateStamp.renderCopy(b,request(true,StampOptions.Corner.BOTTOM_RIGHT),10);
        assertSame(b,r.bitmap); assertEquals(BitmapDateStamp.Status.TOO_LARGE,r.status);
        Bitmap small=Bitmap.createBitmap(16,16,Bitmap.Config.ARGB_8888);
        assertEquals(BitmapDateStamp.Status.TOO_SMALL,BitmapDateStamp.renderCopy(small,
                request(true,StampOptions.Corner.BOTTOM_RIGHT)).status);
        small.recycle(); b.recycle();
    }
    @Test public void allCornersInBothOrientations() {
        for(int[] dimensions:new int[][]{{800,500},{500,800}}) {
            int w=dimensions[0],h=dimensions[1];
            Bitmap original=Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888);
            original.eraseColor(Color.GRAY);
            for(StampOptions.Corner corner:StampOptions.Corner.values()) {
                BitmapDateStamp.Result r=BitmapDateStamp.renderCopy(original,request(true,corner));
                assertEquals(BitmapDateStamp.Status.STAMPED,r.status);
                assertNotSame(original,r.bitmap);
                assertEquals(w,r.bitmap.getWidth()); assertEquals(h,r.bitmap.getHeight());
                int[] out=new int[w*h],in=new int[w*h];
                original.getPixels(in,0,w,0,0,w,h); r.bitmap.getPixels(out,0,w,0,0,w,h);
                int changed=0,yellow=0;
                boolean right=corner==StampOptions.Corner.BOTTOM_RIGHT||corner==StampOptions.Corner.TOP_RIGHT;
                boolean bottom=corner==StampOptions.Corner.BOTTOM_RIGHT||corner==StampOptions.Corner.BOTTOM_LEFT;
                for(int i=0;i<in.length;i++) {
                    if(in[i]!=Color.GRAY) fail("Original was modified");
                    if(out[i]==in[i]) continue;
                    changed++;
                    if(Color.red(out[i])>230&&Color.green(out[i])>230&&Color.blue(out[i])<30) yellow++;
                    int x=i%w,y=i/w;
                    if((x>=w/2)!=right || (y>=h/2)!=bottom) fail("Ink outside selected corner");
                }
                assertTrue(changed>0); assertTrue(yellow>0);
                r.bitmap.recycle();
            }
            original.recycle();
        }
    }
}
