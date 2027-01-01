package org.phabplus.datestamp.sample;

import android.app.Activity;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.Switch;
import android.widget.TextView;
import org.phabplus.datestamp.StampOptions;
import org.phabplus.datestamp.StampRequest;
import org.phabplus.datestamp.android.BitmapDateStamp;

public final class PreviewActivity extends Activity {
    private Bitmap base;
    private ImageView image;
    private TextView status;
    private Switch enable, time, white;
    private Spinner corner;
    private SeekBar size;
    private SharedPreferences prefs;
    private final long captureTime = System.currentTimeMillis();

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        prefs = getSharedPreferences("date_stamp", MODE_PRIVATE);
        ScrollView scroll = new ScrollView(this);
        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        int padding=(int)(16*getResources().getDisplayMetrics().density);
        panel.setPadding(padding,padding,padding,padding);
        scroll.addView(panel);
        TextView heading = new TextView(this);
        heading.setText("Date stamp — synthetic photo preview");
        heading.setTextSize(20);
        panel.addView(heading);
        image = new ImageView(this);
        image.setAdjustViewBounds(true);
        image.setScaleType(ImageView.ScaleType.FIT_CENTER);
        panel.addView(image, new LinearLayout.LayoutParams(-1,-2));
        enable = new Switch(this); enable.setText("Date stamp ON / OFF");
        enable.setChecked(prefs.getBoolean("datestamp_enabled", false)); panel.addView(enable);
        time = new Switch(this); time.setText("Include time"); panel.addView(time);
        white = new Switch(this); white.setText("White instead of yellow"); panel.addView(white);
        corner = new Spinner(this);
        ArrayAdapter<String> a = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item,
                new String[]{"Bottom right","Bottom left","Top right","Top left"});
        a.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        corner.setAdapter(a); panel.addView(corner);
        TextView caption = new TextView(this); caption.setText("Text size: 2–8% of short edge");
        panel.addView(caption);
        size = new SeekBar(this); size.setMax(60); size.setProgress(25); panel.addView(size);
        status = new TextView(this); panel.addView(status);
        setContentView(scroll);
        base = makeImage();
        enable.setOnCheckedChangeListener((b,v) -> {
            prefs.edit().putBoolean("datestamp_enabled",v).apply(); update();
        });
        time.setOnCheckedChangeListener((b,v) -> update());
        white.setOnCheckedChangeListener((b,v) -> update());
        corner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> p,View v,int i,long id) { update(); }
            @Override public void onNothingSelected(AdapterView<?> p) { }
        });
        size.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar s,int p,boolean fromUser) { update(); }
            @Override public void onStartTrackingTouch(SeekBar s) { }
            @Override public void onStopTrackingTouch(SeekBar s) { }
        });
        update();
    }
    private Bitmap makeImage() {
        Bitmap b = Bitmap.createBitmap(900,600,Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(b);
        Paint p = new Paint();
        // Entirely synthetic color tiles: check label contrast at every corner.
        int[] colors={0xff345a78,0xffc7d8dd,0xff829469,0xffddcf9f,0xff465d4a,0xff383a45};
        for(int y=0;y<2;y++) for(int x=0;x<3;x++) {
            p.setColor(colors[y*3+x]); c.drawRect(x*300,y*300,x*300+300,y*300+300,p);
        }
        return b;
    }
    private void update() {
        if (base==null) return;
        StampOptions o=StampOptions.builder().enabled(enable.isChecked())
            .pattern(time.isChecked()?StampOptions.DATE_AND_TIME:StampOptions.DATE_ONLY)
            .corner(StampOptions.Corner.values()[Math.max(0, corner.getSelectedItemPosition())])
            .textSizeFraction((20+size.getProgress())/1000f)
            .fillArgb(white.isChecked()?Color.WHITE:Color.YELLOW).build();
        StampRequest req=new StampRequest(o,captureTime);
        BitmapDateStamp.Result r=BitmapDateStamp.renderCopy(base,req);
        // Only a small synthetic preview; normal camera integrations render on their save worker.
        image.setImageBitmap(r.bitmap);
        status.setText(r.status + (req.text.isEmpty()?"":" — "+req.text));
    }
}
