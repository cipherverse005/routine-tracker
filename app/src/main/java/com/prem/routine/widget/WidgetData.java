package com.prem.routine.widget;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONObject;

/** Snapshot pushed by the web UI + the queue of glass taps made on the widget. */
public final class WidgetData {

    private static final String PREFS = "routine_widget";
    private static final String K_SNAP = "snapshot";
    private static final String K_PENDING = "pending";

    private WidgetData() {
    }

    private static SharedPreferences prefs(Context c) {
        return c.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public static void saveSnapshot(Context c, String json) {
        prefs(c).edit().putString(K_SNAP, json).apply();
    }

    public static JSONObject snapshot(Context c) {
        String raw = prefs(c).getString(K_SNAP, null);
        if (raw == null) return new JSONObject();
        try {
            return new JSONObject(raw);
        } catch (Exception e) {
            return new JSONObject();
        }
    }

    public static int pending(Context c) {
        return prefs(c).getInt(K_PENDING, 0);
    }

    public static int takePending(Context c) {
        int n = pending(c);
        if (n > 0) prefs(c).edit().putInt(K_PENDING, 0).apply();
        return n;
    }

    public static void addPending(Context c) {
        prefs(c).edit().putInt(K_PENDING, pending(c) + 1).apply();
    }
}
