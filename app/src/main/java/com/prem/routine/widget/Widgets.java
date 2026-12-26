package com.prem.routine.widget;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.View;
import android.widget.RemoteViews;

import com.prem.routine.MainActivity;
import com.prem.routine.R;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.Locale;

/** Draws one of the app's widgets onto a home-screen widget. */
final class Widgets {

    private static final int[] ROWS = {R.id.r1, R.id.r2, R.id.r3, R.id.r4, R.id.r5, R.id.r6};
    private static final int[] GLASS = {R.id.g1, R.id.g2, R.id.g3, R.id.g4,
            R.id.g5, R.id.g6, R.id.g7, R.id.g8};
    private static final int[] LEVEL = {R.drawable.wglass_0, R.drawable.wglass_1,
            R.drawable.wglass_2, R.drawable.wglass_3, R.drawable.wglass_4};

    private static final int INK = 0xFFEAF6F0;
    private static final int DIM = 0xFF9DB3A9;
    private static final int ACCENT = 0xFF2EE59D;
    private static final int WATER = 0xFF38BDF8;
    private static final int TRACK = 0x22FFFFFF;

    private Widgets() {
    }

    static String typeOf(String className) {
        if (className == null) return "";
        int i = className.lastIndexOf("W_");
        if (i < 0) return "";
        return className.substring(i + 2).toLowerCase(Locale.US);
    }

    static void draw(Context c, AppWidgetManager mgr, int id, String className) {
        RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.widget_card);
        String type = typeOf(className);
        try {
            render(c, mgr, id, v, type);
        } catch (Throwable t) {
            try {
                v.setTextViewText(R.id.w_title, "ROUTINE");
                v.setViewVisibility(R.id.w_title, View.VISIBLE);
            } catch (Throwable ignored) {
            }
        }
        try {
            Intent open = new Intent(c, MainActivity.class);
            open.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
            v.setOnClickPendingIntent(R.id.w_root, PendingIntent.getActivity(c, 0, open,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE));
        } catch (Throwable ignored) {
        }
        mgr.updateAppWidget(id, v);
    }

    // ------------------------------------------------------------------ types

    private static void render(Context c, AppWidgetManager mgr, int id, RemoteViews v, String type) throws Exception {
        JSONObject d = WidgetData.snapshot(c);
        int total = d.optInt("total", 0);
        int done = d.optInt("done", 0);
        int pct = d.optInt("pct", 0);
        int waterMl = d.optInt("waterMl", 0);
        int goalMl = Math.max(1, d.optInt("goalMl", 3000));
        int stepMl = Math.max(50, d.optInt("stepMl", 250));
        int waterPct = Math.min(100, Math.round(waterMl * 100f / goalMl));
        JSONArray habits = d.optJSONArray("habits");

        Bundle o = mgr.getAppWidgetOptions(id);
        int wDp = o.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 200);
        int hDp = o.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 110);
        int cw = Math.min(px(c, Math.max(120, wDp - 26)), 640);
        int ch = Math.min(px(c, Math.max(48, hDp - 62)), 220);

        if ("rituals".equals(type)) {
            title(v, "TODAY'S RITUALS");
            rows(v, habits, true, 6);
            sub(v, done + " of " + total + " done");
            bar(v, pct);
        } else if ("today".equals(type)) {
            title(v, "TODAY");
            big(v, pct + "%");
            sub(v, done + " of " + total + " done");
            bar(v, pct);
        } else if ("water".equals(type)) {
            title(v, "WATER");
            big(v, fmt(waterMl));
            sub(v, "of " + fmt(goalMl));
            bar(v, waterPct);
            v.setTextViewText(R.id.w_water, "+ " + stepMl + " ml");
            v.setViewVisibility(R.id.w_glasses, View.VISIBLE);
            v.setViewVisibility(R.id.w_water, View.VISIBLE);
            v.setOnClickPendingIntent(R.id.w_water, addWaterIntent(c, stepMl));
        } else if ("glasses".equals(type)) {
            title(v, "WATER GLASSES");
            glasses(v, d, c, waterMl, goalMl, stepMl);
            bar(v, waterPct);
        } else if ("streak".equals(type)) {
            int streak = d.optInt("streak", 0);
            int best = Math.max(d.optInt("best", 0), streak);
            title(v, "STREAK");
            big(v, streak + (streak == 1 ? " day" : " days"));
            sub(v, "Best " + best);
            bar(v, best > 0 ? Math.round(streak * 100f / best) : 0);
        } else if ("month".equals(type)) {
            JSONObject m = d.optJSONObject("month");
            title(v, "MONTH PROGRESS");
            big(v, (m == null ? 0 : m.optInt("pct", 0)) + "%");
            sub(v, (m == null ? 0 : m.optInt("ticks", 0)) + " ticks \u00b7 " + (m == null ? "" : m.optString("name")));
            bar(v, m == null ? 0 : m.optInt("pct", 0));
        } else if ("dots".equals(type)) {
            JSONObject m = d.optJSONObject("month");
            title(v, "MONTH DOTS");
            chart(v, dotsBmp(d.optJSONArray("dots"), d.optInt("dotsFirst", 0), cw, ch));
            sub(v, m == null ? "" : m.optString("name"));
        } else if ("donut".equals(type)) {
            title(v, "TODAY BY HABIT");
            chart(v, donutBmp(d.optJSONArray("donut"), done, total, cw, ch));
            sub(v, done + " of " + total + " done");
        } else if ("week".equals(type)) {
            title(v, "THIS WEEK");
            chart(v, barsBmp(d.optJSONArray("week"), d.optJSONArray("weekLabels"), 100, ACCENT, cw, ch));
            sub(v, "Average " + d.optInt("weekAvg", 0) + "%");
        } else if ("heat".equals(type)) {
            title(v, "12-WEEK HEATMAP");
            chart(v, gridBmp(d.optJSONArray("heat"), 12, cw, ch));
        } else if ("trend".equals(type)) {
            title(v, "30-DAY TREND");
            chart(v, lineBmp(d.optJSONArray("trend"), cw, ch));
        } else if ("bars".equals(type)) {
            title(v, "HABIT BARS");
            chart(v, habitBarsBmp(d.optJSONArray("bars"), cw, ch));
        } else if ("missed".equals(type)) {
            JSONArray ms = d.optJSONArray("missed");
            title(v, "MISSED");
            if (ms == null || ms.length() == 0) {
                sub(v, "Nothing missed in the last 6 days \u2014 nice.");
            } else {
                for (int i = 0; i < ROWS.length; i++) {
                    if (i >= ms.length()) {
                        v.setViewVisibility(ROWS[i], View.GONE);
                        continue;
                    }
                    JSONObject x = ms.optJSONObject(i);
                    v.setTextViewText(ROWS[i], "\u25cb  " + (x == null ? "" : x.optString("n"))
                            + "   \u00b7   " + (x == null ? "" : x.optString("d")));
                    v.setViewVisibility(ROWS[i], View.VISIBLE);
                }
                sub(v, ms.length() + " to recover");
            }
        } else if ("stats".equals(type)) {
            JSONObject s = d.optJSONObject("stats");
            title(v, "QUICK STATS");
            big(v, String.valueOf(s == null ? 0 : s.optInt("perfect", 0)));
            sub(v, "perfect days \u00b7 " + (s == null ? 0 : s.optInt("ticks", 0)) + " ticks \u00b7 "
                    + (s == null ? 0 : s.optInt("perDay", 0)) + "/day");
        } else if ("waterweek".equals(type)) {
            title(v, "WATER \u2014 7 DAYS");
            chart(v, waterWeekBmp(d.optJSONArray("water7"), goalMl, cw, ch));
            sub(v, fmt(waterMl) + " today");
        } else if ("quote".equals(type)) {
            title(v, "FOCUS");
            sub(v, "\u201c" + d.optString("quote", "Show up today.") + "\u201d");
        } else {
            title(v, "ROUTINE");
            big(v, pct + "%");
            bar(v, pct);
        }

        if (hDp < 70) {
            v.setViewVisibility(R.id.w_big, View.GONE);
            v.setViewVisibility(R.id.w_bar, View.GONE);
        }
    }

    // -------------------------------------------------------------- small bits

    private static void title(RemoteViews v, String s) {
        v.setTextViewText(R.id.w_title, s);
        v.setViewVisibility(R.id.w_title, View.VISIBLE);
    }

    private static void big(RemoteViews v, String s) {
        v.setTextViewText(R.id.w_big, s);
        v.setViewVisibility(R.id.w_big, View.VISIBLE);
    }

    private static void sub(RemoteViews v, String s) {
        if (s == null || s.length() == 0) return;
        v.setTextViewText(R.id.w_sub, s);
        v.setViewVisibility(R.id.w_sub, View.VISIBLE);
    }

    private static void bar(RemoteViews v, int pct) {
        v.setProgressBar(R.id.w_bar, 100, Math.max(0, Math.min(100, pct)), false);
        v.setViewVisibility(R.id.w_bar, View.VISIBLE);
    }

    private static void chart(RemoteViews v, Bitmap b) {
        if (b == null) return;
        v.setImageViewBitmap(R.id.w_chart, b);
        v.setViewVisibility(R.id.w_chart, View.VISIBLE);
    }

    private static void rows(RemoteViews v, JSONArray habits, boolean tick, int max) {
        int n = habits == null ? 0 : habits.length();
        for (int i = 0; i < ROWS.length; i++) {
            if (i >= max || i >= n) {
                v.setViewVisibility(ROWS[i], View.GONE);
                continue;
            }
            JSONObject h = habits.optJSONObject(i);
            boolean on = h != null && h.optBoolean("d", false);
            String name = h == null ? "" : h.optString("n", "");
            v.setTextViewText(ROWS[i], tick ? ((on ? "\u2713  " : "\u25cb  ") + name) : name);
            v.setViewVisibility(ROWS[i], View.VISIBLE);
        }
    }

    private static void glasses(RemoteViews v, JSONObject d, Context c, int waterMl, int goalMl, int stepMl) {
        int slots = Math.max(1, Math.min(GLASS.length, (int) Math.ceil(goalMl / (double) stepMl)));
        double per = goalMl / (double) slots;
        for (int i = 0; i < GLASS.length; i++) {
            if (i >= slots) {
                v.setViewVisibility(GLASS[i], View.GONE);
                continue;
            }
            double f = (waterMl - i * per) / per;
            int lvl = f <= 0 ? 0 : (f >= 1 ? 4 : (int) Math.round(f * 4));
            v.setViewVisibility(GLASS[i], View.VISIBLE);
            v.setImageViewResource(GLASS[i], LEVEL[lvl]);
            v.setOnClickPendingIntent(GLASS[i], addWaterIntent(c, stepMl));
        }
        v.setTextViewText(R.id.w_water, fmt(waterMl) + " / " + fmt(goalMl));
        v.setViewVisibility(R.id.w_glasses, View.VISIBLE);
        v.setViewVisibility(R.id.w_water, View.VISIBLE);
    }

    private static PendingIntent addWaterIntent(Context c, int ml) {
        Intent t = new Intent(c, RoutineWidgetProvider.class);
        t.setAction(RoutineWidgetProvider.ACTION_ADD_WATER);
        t.putExtra("ml", ml);
        return PendingIntent.getBroadcast(c, 100 + (ml % 97), t,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    static String fmt(int ml) {
        if (ml >= 1000) {
            double l = ml / 1000.0;
            String s = (l == Math.floor(l)) ? String.valueOf((int) l)
                    : String.valueOf(Math.round(l * 10) / 10.0);
            return s + " L";
        }
        return ml + " ml";
    }

    private static int px(Context c, int dp) {
        return (int) (dp * c.getResources().getDisplayMetrics().density);
    }

    // ----------------------------------------------------------------- charts

    private static Bitmap blank(int w, int h) {
        Bitmap b = Bitmap.createBitmap(Math.max(8, w), Math.max(8, h), Bitmap.Config.ARGB_8888);
        new Canvas(b).drawColor(Color.TRANSPARENT);
        return b;
    }

    private static Paint fill(int color) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(color);
        p.setStyle(Paint.Style.FILL);
        return p;
    }

    private static Paint text(int color, float size, boolean bold) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(color);
        p.setTextSize(size);
        p.setTypeface(bold ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
        return p;
    }

    private static int color(String hex, int fallback) {
        try {
            return hex == null || hex.length() == 0 ? fallback : Color.parseColor(hex);
        } catch (Exception e) {
            return fallback;
        }
    }

    /** vertical bars with weekday letters under them */
    private static Bitmap barsBmp(JSONArray vals, JSONArray labels, int max, int color, int w, int h) {
        Bitmap b = blank(w, h);
        Canvas cv = new Canvas(b);
        if (vals == null || vals.length() == 0) return b;
        int n = vals.length();
        float labelH = h * 0.18f;
        float plotH = h - labelH - 2;
        float slot = w / (float) n;
        float bw = Math.max(3f, slot * 0.62f);
        Paint p = fill(color);
        Paint tp = text(DIM, Math.max(7f, labelH * 0.72f), false);
        tp.setTextAlign(Paint.Align.CENTER);
        for (int i = 0; i < n; i++) {
            float val = (float) vals.optDouble(i, 0);
            if (val < 0) continue;
            float bh = Math.max(2f, plotH * Math.min(max, val) / max);
            float l = i * slot + (slot - bw) / 2f;
            p.setAlpha(val <= 0 ? 60 : 255);
            cv.drawRoundRect(new RectF(l, plotH - bh, l + bw, plotH), bw * 0.3f, bw * 0.3f, p);
            p.setAlpha(255);
            if (labels != null && i < labels.length()) {
                cv.drawText(labels.optString(i, ""), l + bw / 2f, h - 2, tp);
            }
        }
        return b;
    }

    /** 84 cells laid out 12 across */
    private static Bitmap gridBmp(JSONArray vals, int cols, int w, int h) {
        Bitmap b = blank(w, h);
        Canvas cv = new Canvas(b);
        if (vals == null) return b;
        int n = vals.length();
        int rows = Math.max(1, (int) Math.ceil(n / (double) cols));
        float gap = 2f;
        float cw = (w - gap * (cols - 1)) / cols;
        float chh = (h - gap * (rows - 1)) / rows;
        Paint p = fill(ACCENT);
        for (int i = 0; i < n; i++) {
            int r = i / cols, col = i % cols;
            float val = (float) vals.optDouble(i, -1);
            float x = col * (cw + gap), y = r * (chh + gap);
            int alpha = val < 0 ? 28 : (val <= 0 ? 46 : (int) (70 + Math.min(1, val / 100f) * 185));
            p.setAlpha(alpha);
            cv.drawRoundRect(new RectF(x, y, x + cw, y + chh), 2.5f, 2.5f, p);
        }
        return b;
    }

    /** filled area line */
    private static Bitmap lineBmp(JSONArray vals, int w, int h) {
        Bitmap b = blank(w, h);
        Canvas cv = new Canvas(b);
        if (vals == null || vals.length() < 2) return b;
        int n = vals.length();
        Path line = new Path();
        for (int i = 0; i < n; i++) {
            float x = i * (w - 1) / (float) (n - 1);
            float y = h - 3 - (h - 8) * (float) vals.optDouble(i, 0) / 100f;
            if (i == 0) line.moveTo(x, y); else line.lineTo(x, y);
        }
        Path area = new Path(line);
        area.lineTo(w - 1, h);
        area.lineTo(0, h);
        area.close();
        Paint ap = fill(ACCENT);
        ap.setAlpha(70);
        cv.drawPath(area, ap);
        Paint lp = new Paint(Paint.ANTI_ALIAS_FLAG);
        lp.setColor(ACCENT);
        lp.setStyle(Paint.Style.STROKE);
        lp.setStrokeWidth(Math.max(2f, h * 0.035f));
        lp.setStrokeCap(Paint.Cap.ROUND);
        cv.drawPath(line, lp);
        return b;
    }

    /** name + bar + % per habit */
    private static Bitmap habitBarsBmp(JSONArray bars, int w, int h) {
        Bitmap b = blank(w, h);
        Canvas cv = new Canvas(b);
        if (bars == null || bars.length() == 0) return b;
        int n = Math.min(6, bars.length());
        float rowH = h / (float) n;
        float nameW = w * 0.30f, pctW = w * 0.13f;
        Paint tp = text(INK, Math.max(8f, rowH * 0.42f), true);
        Paint pp = text(DIM, Math.max(8f, rowH * 0.40f), false);
        pp.setTextAlign(Paint.Align.RIGHT);
        for (int i = 0; i < n; i++) {
            JSONObject o = bars.optJSONObject(i);
            if (o == null) continue;
            float y = i * rowH + rowH / 2f;
            String name = o.optString("n", "");
            int pct = o.optInt("pct", 0);
            int col = color(o.optString("c"), ACCENT);
            cv.drawText(name, 0, y + rowH * 0.15f, tp);
            float bx = nameW, bw = w - nameW - pctW - 6;
            Paint tr = fill(TRACK);
            cv.drawRoundRect(new RectF(bx, y - rowH * 0.16f, bx + bw, y + rowH * 0.16f), rowH * 0.16f, rowH * 0.16f, tr);
            Paint fp = fill(col);
            float fw = Math.max(2f, bw * Math.min(100, pct) / 100f);
            cv.drawRoundRect(new RectF(bx, y - rowH * 0.16f, bx + fw, y + rowH * 0.16f), rowH * 0.16f, rowH * 0.16f, fp);
            cv.drawText(pct + "%", w, y + rowH * 0.14f, pp);
        }
        return b;
    }

    /** month calendar dots */
    private static Bitmap dotsBmp(JSONArray dots, int firstWd, int w, int h) {
        Bitmap b = blank(w, h);
        Canvas cv = new Canvas(b);
        if (dots == null) return b;
        int n = dots.length();
        int cols = 7;
        int rows = Math.max(1, (int) Math.ceil(n / (double) cols));
        float gap = 3f;
        float cw = (w - gap * (cols - 1)) / cols;
        float chh = (h - gap * (rows - 1)) / rows;
        float rad = Math.min(cw, chh) / 2f;
        for (int i = 0; i < n; i++) {
            int r = i / cols, col = i % cols;
            int v = dots.optInt(i, -1);
            int c;
            if (v == 3) c = ACCENT;
            else if (v == 2) c = 0xAA2EE59D;
            else if (v == 1) c = 0x33FB7185;
            else c = 0x14FFFFFF;
            float cx = col * (cw + gap) + cw / 2f, cy = r * (chh + gap) + chh / 2f;
            cv.drawCircle(cx, cy, rad * 0.72f, fill(c));
        }
        return b;
    }

    /** ring split per habit + count in the middle */
    private static Bitmap donutBmp(JSONArray donut, int done, int total, int w, int h) {
        Bitmap b = blank(w, h);
        Canvas cv = new Canvas(b);
        if (donut == null || donut.length() == 0) return b;
        int n = donut.length();
        float size = Math.min(w, h);
        float cx = w / 2f, cy = h / 2f;
        float stroke = Math.max(8f, size * 0.14f);
        float rad = size / 2f - stroke;
        RectF box = new RectF(cx - rad, cy - rad, cx + rad, cy + rad);
        float seg = 360f / n;
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(stroke);
        for (int i = 0; i < n; i++) {
            JSONObject o = donut.optJSONObject(i);
            boolean on = o != null && o.optBoolean("on", false);
            p.setColor(on ? color(o == null ? null : o.optString("c"), ACCENT) : 0x33808080);
            cv.drawArc(box, -90f + i * seg + 2f, seg - 4f, false, p);
        }
        Paint tp = text(INK, Math.max(11f, size * 0.20f), true);
        tp.setTextAlign(Paint.Align.CENTER);
        cv.drawText(done + "/" + total, cx, cy + size * 0.07f, tp);
        return b;
    }

    /** 7 water bars, full ones bright */
    private static Bitmap waterWeekBmp(JSONArray vals, int goalMl, int w, int h) {
        Bitmap b = blank(w, h);
        Canvas cv = new Canvas(b);
        if (vals == null || vals.length() == 0) return b;
        int n = vals.length();
        float slot = w / (float) n;
        float bw = Math.max(4f, slot * 0.6f);
        for (int i = 0; i < n; i++) {
            int ml = vals.optInt(i, 0);
            float frac = Math.min(1f, ml / (float) goalMl);
            float bh = Math.max(3f, (h - 4) * frac);
            float l = i * slot + (slot - bw) / 2f;
            Paint p = fill(ml >= goalMl ? WATER : 0x8838BDF8);
            cv.drawRoundRect(new RectF(l, h - bh, l + bw, h), bw * 0.3f, bw * 0.3f, p);
        }
        return b;
    }
}
