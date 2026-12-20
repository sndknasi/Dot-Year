package com.example.dotyear;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.os.Bundle;
import android.widget.RemoteViews;

import java.time.LocalDate;
import java.time.ZoneId;

/**
 * Widget kalender titik setahun.
 * Putih = hari yang sudah lewat, kuning = hari ini, abu = belum lewat.
 */
public class YearDotsWidget extends AppWidgetProvider {

    public static final String ACTION_REFRESH = "com.example.dotyear.ACTION_REFRESH";

    // ====== Ubah warna di sini kalau mau ======
    static final int COLOR_BG = 0x00000000;      // transparan. Contoh latar gelap: 0x99000000
    static final int COLOR_PAST = 0xFFE6EBE4;    // putih
    static final int COLOR_TODAY = 0xFFF2A93B;   // kuning
    static final int COLOR_FUTURE = 0x66C8C8C8;  // abu
    static final int COLOR_LABEL = 0xE6FFFFFF;   // nama bulan & persen
    // ==========================================

    private static final String[] MONTHS = {
            "Jan", "Feb", "Mar", "Apr", "May", "Jun",
            "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
    };

    @Override
    public void onUpdate(Context ctx, AppWidgetManager mgr, int[] ids) {
        for (int id : ids) {
            update(ctx, mgr, id);
        }
        scheduleNext(ctx);
    }

    @Override
    public void onAppWidgetOptionsChanged(Context ctx, AppWidgetManager mgr, int id, Bundle newOptions) {
        update(ctx, mgr, id);
    }

    @Override
    public void onEnabled(Context ctx) {
        scheduleNext(ctx);
    }

    @Override
    public void onDisabled(Context ctx) {
        AlarmManager am = (AlarmManager) ctx.getSystemService(Context.ALARM_SERVICE);
        if (am != null) {
            am.cancel(refreshIntent(ctx));
        }
    }

    @Override
    public void onReceive(Context ctx, Intent intent) {
        super.onReceive(ctx, intent);
        String a = intent.getAction();
        if (ACTION_REFRESH.equals(a)
                || Intent.ACTION_DATE_CHANGED.equals(a)
                || Intent.ACTION_TIME_CHANGED.equals(a)
                || Intent.ACTION_TIMEZONE_CHANGED.equals(a)) {
            updateAll(ctx);
            scheduleNext(ctx);
        }
    }

    // ---------------------------------------------------------------

    public static void updateAll(Context ctx) {
        AppWidgetManager mgr = AppWidgetManager.getInstance(ctx);
        int[] ids = mgr.getAppWidgetIds(new ComponentName(ctx, YearDotsWidget.class));
        for (int id : ids) {
            update(ctx, mgr, id);
        }
    }

    static void update(Context ctx, AppWidgetManager mgr, int id) {
        Bundle o = mgr.getAppWidgetOptions(id);
        float density = ctx.getResources().getDisplayMetrics().density;
        int wDp = o.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 0);
        int hDp = o.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, 0);
        if (wDp <= 0) wDp = 280;
        if (hDp <= 0) hDp = 340;

        int w = Math.round(wDp * density);
        int h = Math.round(hDp * density);

        // Batasi ukuran bitmap supaya aman untuk RemoteViews
        double px = (double) w * h;
        double max = 1_500_000d;
        if (px > max) {
            double s = Math.sqrt(max / px);
            w = (int) Math.round(w * s);
            h = (int) Math.round(h * s);
        }

        Bitmap bmp = render(w, h, LocalDate.now());
        RemoteViews rv = new RemoteViews(ctx.getPackageName(), R.layout.widget_dots);
        rv.setImageViewBitmap(R.id.dots, bmp);
        mgr.updateAppWidget(id, rv);
    }

    /** Menggambar kalender setahun ke Bitmap. Dipakai juga oleh MainActivity untuk preview. */
    public static Bitmap render(int w, int h, LocalDate today) {
        Bitmap bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(bmp);
        c.drawColor(COLOR_BG);

        int year = today.getYear();
        int yearLen = today.lengthOfYear();
        int dayOfYear = today.getDayOfYear();
        int daysLeft = yearLen - dayOfYear;
        int percent = Math.round(dayOfYear * 100f / yearLen);

        float pad = w * 0.04f;
        float footerH = h * 0.09f;
        float colW = (w - 2 * pad) / 3f;
        float rowH = (h - 2 * pad - footerH) / 4f;

        // Tinggi blok bulan = label (1.7 pitch) + jarak (0.5 pitch) + 6 baris titik
        float pitchByW = colW * 0.88f / 7f;
        float pitchByH = (rowH * 0.96f) / (6f + 2.2f);
        float pitch = Math.min(pitchByW, pitchByH);
        float radius = pitch * 0.30f;
        float labelH = pitch * 1.7f;
        float labelGap = pitch * 0.5f;
        float blockW = 7 * pitch;
        float blockH = labelH + labelGap + 6 * pitch;

        Paint dot = new Paint(Paint.ANTI_ALIAS_FLAG);
        Paint label = new Paint(Paint.ANTI_ALIAS_FLAG);
        label.setColor(COLOR_LABEL);
        label.setTextSize(pitch * 1.35f);

        for (int m = 1; m <= 12; m++) {
            int col = (m - 1) % 3;
            int row = (m - 1) / 3;
            float bx = pad + col * colW + (colW - blockW) / 2f;
            float by = pad + row * rowH + (rowH - blockH) / 2f;

            c.drawText(MONTHS[m - 1], bx, by + pitch * 1.35f * 0.85f, label);

            LocalDate first = LocalDate.of(year, m, 1);
            int offset = first.getDayOfWeek().getValue() % 7; // minggu = 0
            int len = first.lengthOfMonth();
            float gridTop = by + labelH + labelGap;

            for (int d = 1; d <= len; d++) {
                int idx = offset + d - 1;
                int gc = idx % 7;
                int gr = idx / 7;
                float cx = bx + (gc + 0.5f) * pitch;
                float cy = gridTop + (gr + 0.5f) * pitch;

                LocalDate date = LocalDate.of(year, m, d);
                float r = radius;
                if (date.isBefore(today)) {
                    dot.setColor(COLOR_PAST);
                } else if (date.isEqual(today)) {
                    dot.setColor(COLOR_TODAY);
                    r = radius * 1.12f;
                } else {
                    dot.setColor(COLOR_FUTURE);
                }
                c.drawCircle(cx, cy, r, dot);
            }
        }

        // Footer: "13d left · 96%"
        Paint foot = new Paint(Paint.ANTI_ALIAS_FLAG);
        foot.setTextSize(pitch * 1.6f);
        foot.setTypeface(Typeface.DEFAULT);
        String left = daysLeft + "d left";
        String rest = "  ·  " + percent + "%";
        float total = foot.measureText(left) + foot.measureText(rest);
        float fx = (w - total) / 2f;
        float footerTop = h - pad - footerH;
        float baseline = footerTop + footerH / 2f + foot.getTextSize() * 0.35f;

        foot.setColor(COLOR_TODAY);
        c.drawText(left, fx, baseline, foot);
        foot.setColor(COLOR_LABEL);
        c.drawText(rest, fx + foot.measureText(left), baseline, foot);

        return bmp;
    }

    private static PendingIntent refreshIntent(Context ctx) {
        Intent i = new Intent(ctx, YearDotsWidget.class).setAction(ACTION_REFRESH);
        return PendingIntent.getBroadcast(ctx, 0, i,
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
    }

    /** Jadwalkan refresh sesaat setelah tengah malam berikutnya. */
    static void scheduleNext(Context ctx) {
        AlarmManager am = (AlarmManager) ctx.getSystemService(Context.ALARM_SERVICE);
        if (am == null) return;
        long t = LocalDate.now().plusDays(1)
                .atStartOfDay(ZoneId.systemDefault())
                .toInstant().toEpochMilli() + 5000;
        am.set(AlarmManager.RTC_WAKEUP, t, refreshIntent(ctx));
    }
}
