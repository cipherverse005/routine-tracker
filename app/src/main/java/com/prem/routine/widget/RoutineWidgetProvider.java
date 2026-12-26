package com.prem.routine.widget;

import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.appwidget.AppWidgetProviderInfo;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;

import org.json.JSONObject;

/**
 * Shared base for the sixteen home-screen widgets. Each widget is its own
 * receiver (W_Rituals, W_Today, ...) so every one of the app's widgets shows up
 * separately in the launcher's widget list; this class works out which one it is
 * drawing from the provider's class name.
 */
public class RoutineWidgetProvider extends AppWidgetProvider {

    public static final String ACTION_ADD_WATER = "com.prem.routine.widget.ADD_WATER";

    @Override
    public void onUpdate(Context c, AppWidgetManager mgr, int[] ids) {
        if (ids == null) return;
        for (int id : ids) drawOne(c, mgr, id);
    }

    @Override
    public void onEnabled(Context c) {
        refreshAll(c);
    }

    @Override
    public void onAppWidgetOptionsChanged(Context c, AppWidgetManager mgr, int id, Bundle o) {
        drawOne(c, mgr, id);
    }

    @Override
    public void onReceive(Context c, Intent intent) {
        if (intent != null && ACTION_ADD_WATER.equals(intent.getAction())) {
            addWater(c, intent.getIntExtra("ml", 250));
            return;
        }
        super.onReceive(c, intent);
    }

    /** Redraw every placed widget of every type. */
    public static void refreshAll(Context c) {
        AppWidgetManager mgr = AppWidgetManager.getInstance(c);
        try {
            for (AppWidgetProviderInfo info : mgr.getInstalledProviders()) {
                if (info == null || info.provider == null) continue;
                if (!c.getPackageName().equals(info.provider.getPackageName())) continue;
                int[] ids = mgr.getAppWidgetIds(info.provider);
                if (ids == null) continue;
                for (int id : ids) Widgets.draw(c, mgr, id, info.provider.getClassName());
            }
        } catch (Throwable ignored) {
        }
    }

    static void drawOne(Context c, AppWidgetManager mgr, int id) {
        String cls = "";
        try {
            AppWidgetProviderInfo info = mgr.getAppWidgetInfo(id);
            if (info != null && info.provider != null) cls = info.provider.getClassName();
        } catch (Throwable ignored) {
        }
        Widgets.draw(c, mgr, id, cls);
    }

    static void addWater(Context c, int ml) {
        JSONObject d = WidgetData.snapshot(c);
        try {
            d.put("waterMl", d.optInt("waterMl", 0) + Math.max(50, ml));
        } catch (Exception ignored) {
        }
        WidgetData.saveSnapshot(c, d.toString());
        WidgetData.addPending(c);
        refreshAll(c);
    }
}
