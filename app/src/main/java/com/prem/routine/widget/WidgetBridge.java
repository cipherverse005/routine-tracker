package com.prem.routine.widget;

import android.content.Context;
import android.webkit.JavascriptInterface;

/** Exposed to the web UI as window.RoutineWidget. */
public class WidgetBridge {

    private final Context ctx;

    public WidgetBridge(Context c) {
        this.ctx = c.getApplicationContext();
    }

    @JavascriptInterface
    public void update(String json) {
        if (json == null) return;
        WidgetData.saveSnapshot(ctx, json);
        RoutineWidgetProvider.refreshAll(ctx);
    }

    /** How many glasses were tapped on the widget since the app last asked. */
    @JavascriptInterface
    public int takePending() {
        return WidgetData.takePending(ctx);
    }

    @JavascriptInterface
    public void refresh() {
        RoutineWidgetProvider.refreshAll(ctx);
    }
}
