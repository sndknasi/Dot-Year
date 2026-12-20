package com.example.dotyear;

import android.app.Activity;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.time.LocalDate;

public class MainActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        float d = getResources().getDisplayMetrics().density;
        int pad = Math.round(20 * d);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        root.setBackgroundColor(Color.parseColor("#1B241F"));
        root.setPadding(pad, pad * 2, pad, pad);

        TextView info = new TextView(this);
        info.setTextColor(Color.WHITE);
        info.setTextSize(15);
        info.setText("Dot Year\n\nCara pakai: tekan lama di Home Screen → Widget → "
                + "Dot Year → Kalender Titik Setahun.\n\n"
                + "Putih = hari yang sudah lewat, kuning = hari ini, abu = belum lewat.");
        root.addView(info);

        int pw = Math.round(300 * d);
        int ph = Math.round(380 * d);
        Bitmap preview = YearDotsWidget.render(pw, ph, LocalDate.now());
        ImageView iv = new ImageView(this);
        iv.setImageBitmap(preview);
        iv.setAdjustViewBounds(true);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(pw, ph);
        lp.topMargin = pad;
        root.addView(iv, lp);

        Button refresh = new Button(this);
        refresh.setText("Perbarui widget");
        refresh.setOnClickListener(v -> {
            YearDotsWidget.updateAll(this);
            Toast.makeText(this, "Widget diperbarui", Toast.LENGTH_SHORT).show();
        });
        root.addView(refresh);

        setContentView(root);
    }
}
