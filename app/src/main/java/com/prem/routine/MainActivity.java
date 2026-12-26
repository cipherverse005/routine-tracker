package com.prem.routine;

import android.app.Activity;
import android.app.NotificationManager;
import android.content.Intent;
import android.graphics.Color;
import android.media.AudioAttributes;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.PowerManager;
import android.view.Window;
import android.webkit.JavascriptInterface;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import com.prem.routine.widget.WidgetBridge;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import org.json.JSONArray;
import org.json.JSONObject;

/* loaded from: classes.dex */
public class MainActivity extends Activity {
    private static final String LOCAL = "file:///android_asset/index.html";
    private static final String ORIGIN = "https://routine.local/";
    private static final int REQ_NOTIF = 42;
    private static final int REQ_PICK = 55;
    private MediaPlayer previewPlayer;
    private WebView web;
    private boolean soundPicked = false;
    private boolean fellBack = false;

    @Override // android.app.Activity
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        Window window = getWindow();
        window.setStatusBarColor(Color.parseColor("#0a0e14"));
        window.setNavigationBarColor(Color.parseColor("#0a0e14"));
        WebView webView = new WebView(this);
        this.web = webView;
        webView.setBackgroundColor(Color.parseColor("#0a0e14"));
        this.web.setOverScrollMode(2);
        WebSettings settings = this.web.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setDatabaseEnabled(true);
        settings.setAllowFileAccess(true);
        settings.setAllowContentAccess(false);
        settings.setAllowFileAccessFromFileURLs(false);
        settings.setAllowUniversalAccessFromFileURLs(false);
        settings.setSupportZoom(false);
        settings.setBuiltInZoomControls(false);
        settings.setTextZoom(100);
        settings.setUseWideViewPort(true);
        settings.setLoadWithOverviewMode(true);
        settings.setMediaPlaybackRequiresUserGesture(false);
        this.web.setWebViewClient(new WebViewClient() { // from class: com.prem.routine.MainActivity.1
            @Override // android.webkit.WebViewClient
            public WebResourceResponse shouldInterceptRequest(WebView webView2, WebResourceRequest webResourceRequest) {
                String str;
                String path = webResourceRequest.getUrl().getPath();
                if (path == null || path.isEmpty() || path.equals("/")) {
                    path = "/index.html";
                }
                if (path.startsWith("/")) {
                    path = path.substring(1);
                }
                try {
                    InputStream open = MainActivity.this.getAssets().open(path);
                    String mimeOf = MainActivity.mimeOf(path);
                    if (!mimeOf.startsWith("text/") && !mimeOf.equals("application/json")) {
                        str = null;
                        return new WebResourceResponse(mimeOf, str, open);
                    }
                    str = "utf-8";
                    return new WebResourceResponse(mimeOf, str, open);
                } catch (IOException e) {
                    return new WebResourceResponse("text/plain", "utf-8", new ByteArrayInputStream("".getBytes()));
                }
            }

            @Override // android.webkit.WebViewClient
            public void onReceivedError(WebView webView2, WebResourceRequest webResourceRequest, WebResourceError webResourceError) {
                if (Build.VERSION.SDK_INT < 23 || !webResourceRequest.isForMainFrame()) {
                    return;
                }
                fallback(webView2);
            }

            @Override // android.webkit.WebViewClient
            public void onReceivedError(WebView webView2, int i, String str, String str2) {
                if (Build.VERSION.SDK_INT < 23) {
                    fallback(webView2);
                }
            }

            private void fallback(WebView webView2) {
                if (MainActivity.this.fellBack) {
                    return;
                }
                MainActivity.this.fellBack = true;
                webView2.loadUrl(MainActivity.LOCAL);
            }
        });
        this.web.addJavascriptInterface(new Bridge(), "AndroidBridge");
        this.web.addJavascriptInterface(new WidgetBridge(this), "RoutineWidget");
        setContentView(this.web);
        this.web.loadUrl("https://routine.local/index.html");
        askNotificationPermission();
        ReminderScheduler.apply(this);
    }

    /* loaded from: classes.dex */
    public class Bridge {
        public Bridge() {
        }

        @JavascriptInterface
        public void setReminders(String str) {
            ReminderScheduler.save(MainActivity.this, str);
        }

        @JavascriptInterface
        public void test() {
            MainActivity.this.runOnUiThread(new Runnable() { // from class: com.prem.routine.MainActivity.Bridge.1
                @Override // java.lang.Runnable
                public void run() {
                    MainActivity.this.askNotificationPermission();
                }
            });
            ReminderReceiver.post(MainActivity.this, "Routine Tracker", "This is what your reminder will look like.", 999);
        }

        @JavascriptInterface
        public void setAlarm(String str) {
            ReminderScheduler.saveAlarm(MainActivity.this, str);
        }

        @JavascriptInterface
        public void testAlarm() {
            MainActivity.this.runOnUiThread(new Runnable() { // from class: com.prem.routine.MainActivity.Bridge.2
                @Override // java.lang.Runnable
                public void run() {
                    AlarmReceiver.show(MainActivity.this);
                }
            });
        }

        @JavascriptInterface
        public String getSounds() {
            JSONArray jSONArray = new JSONArray();
            for (int i = 0; i < 50; i++) {
                JSONObject jSONObject = new JSONObject();
                try {
                    jSONObject.put("id", "tone:" + i);
                    jSONObject.put("name", ToneSynth.name(i));
                } catch (Exception e) {
                }
                jSONArray.put(jSONObject);
            }
            return jSONArray.toString();
        }

        @JavascriptInterface
        public void setSound(String str) {
            AlarmSound.set(MainActivity.this, str);
        }

        @JavascriptInterface
        public void preview(final String str) {
            MainActivity.this.runOnUiThread(new Runnable() { // from class: com.prem.routine.MainActivity.Bridge.3
                @Override // java.lang.Runnable
                public void run() {
                    MainActivity.this.playPreview(str);
                }
            });
        }

        @JavascriptInterface
        public void pickFile() {
            MainActivity.this.runOnUiThread(new Runnable() { // from class: com.prem.routine.MainActivity.Bridge.4
                @Override // java.lang.Runnable
                public void run() {
                    MainActivity.this.openPicker();
                }
            });
        }

        @JavascriptInterface
        public String setWallpaper(String str) {
            return WallpaperMaker.apply(MainActivity.this.getApplicationContext(), str);
        }

        @JavascriptInterface
        public String saveWallpaper(String str) {
            return WallpaperMaker.save(MainActivity.this.getApplicationContext(), str);
        }

        @JavascriptInterface
        public String shareWallpaper(String str) {
            return WallpaperMaker.share(MainActivity.this.getApplicationContext(), str);
        }

        @JavascriptInterface
        public String status() {
            return MainActivity.this.statusJson();
        }

        @JavascriptInterface
        public void fix() {
            MainActivity.this.runOnUiThread(new Runnable() { // from class: com.prem.routine.MainActivity.Bridge.5
                @Override // java.lang.Runnable
                public void run() {
                    MainActivity.this.fixPermissions();
                }
            });
        }

        @JavascriptInterface
        public void battery() {
            MainActivity.this.runOnUiThread(new Runnable() { // from class: com.prem.routine.MainActivity.Bridge.6
                @Override // java.lang.Runnable
                public void run() {
                    MainActivity.this.requestBatteryExemption();
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void playPreview(String str) {
        try {
            MediaPlayer mediaPlayer = this.previewPlayer;
            if (mediaPlayer != null) {
                mediaPlayer.release();
                this.previewPlayer = null;
            }
            MediaPlayer mediaPlayer2 = new MediaPlayer();
            this.previewPlayer = mediaPlayer2;
            mediaPlayer2.setAudioAttributes(new AudioAttributes.Builder().setUsage(4).setContentType(4).build());
            this.previewPlayer.setDataSource(this, AlarmSound.uri(this, str));
            this.previewPlayer.setOnCompletionListener(new MediaPlayer.OnCompletionListener() { // from class: com.prem.routine.MainActivity.2
                @Override // android.media.MediaPlayer.OnCompletionListener
                public void onCompletion(MediaPlayer mediaPlayer3) {
                    try {
                        mediaPlayer3.release();
                    } catch (Exception e) {
                    }
                    MainActivity.this.previewPlayer = null;
                }
            });
            this.previewPlayer.prepare();
            this.previewPlayer.start();
        } catch (Exception e) {
            try {
                MediaPlayer create = MediaPlayer.create(this, AlarmSound.uri(this));
                this.previewPlayer = create;
                if (create != null) {
                    create.start();
                }
            } catch (Exception e2) {
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void openPicker() {
        Intent intent = new Intent("android.intent.action.OPEN_DOCUMENT");
        intent.addCategory("android.intent.category.OPENABLE");
        intent.setType("audio/*");
        intent.addFlags(65);
        try {
            startActivityForResult(intent, REQ_PICK);
        } catch (Exception e) {
            try {
                startActivityForResult(new Intent("android.intent.action.GET_CONTENT").setType("audio/*"), REQ_PICK);
            } catch (Exception e2) {
            }
        }
    }

    @Override // android.app.Activity
    protected void onActivityResult(int i, int i2, Intent intent) {
        if (i == REQ_PICK && i2 == -1 && intent != null && intent.getData() != null) {
            Uri data = intent.getData();
            try {
                getContentResolver().takePersistableUriPermission(data, 1);
            } catch (Exception e) {
            }
            AlarmSound.set(this, "file:" + data.toString());
            this.soundPicked = true;
        }
        super.onActivityResult(i, i2, intent);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public String statusJson() {
        JSONObject jSONObject = new JSONObject();
        try {
            jSONObject.put("notif", notificationsAllowed());
            jSONObject.put("exact", ReminderScheduler.canExact(this));
            jSONObject.put("next", ReminderScheduler.nextLabel(this));
            jSONObject.put("battery", batteryUnrestricted());
            jSONObject.put("sound", AlarmSound.label(this));
            jSONObject.put("soundId", AlarmSound.id(this));
        } catch (Exception e) {
        }
        return jSONObject.toString();
    }

    private boolean notificationsAllowed() {
        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission("android.permission.POST_NOTIFICATIONS") != 0) {
            return false;
        }
        if (Build.VERSION.SDK_INT < 24) {
            return true;
        }
        NotificationManager notificationManager = (NotificationManager) getSystemService("notification");
        return notificationManager != null && notificationManager.areNotificationsEnabled();
    }

    private boolean batteryUnrestricted() {
        if (Build.VERSION.SDK_INT < 23) {
            return true;
        }
        PowerManager powerManager = (PowerManager) getSystemService("power");
        return powerManager != null && powerManager.isIgnoringBatteryOptimizations(getPackageName());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void fixPermissions() {
        if (!notificationsAllowed()) {
            if (Build.VERSION.SDK_INT >= 33) {
                requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, REQ_NOTIF);
                return;
            } else {
                openNotificationSettings();
                return;
            }
        }
        if (Build.VERSION.SDK_INT >= 31 && !ReminderScheduler.canExact(this)) {
            try {
                startActivity(new Intent("android.settings.REQUEST_SCHEDULE_EXACT_ALARM", Uri.parse("package:" + getPackageName())));
                return;
            } catch (Exception e) {
            }
        }
        openNotificationSettings();
    }

    private void openNotificationSettings() {
        try {
            if (Build.VERSION.SDK_INT >= 26) {
                Intent intent = new Intent("android.settings.APP_NOTIFICATION_SETTINGS");
                intent.putExtra("android.provider.extra.APP_PACKAGE", getPackageName());
                startActivity(intent);
            } else {
                startActivity(new Intent("android.settings.APPLICATION_DETAILS_SETTINGS", Uri.parse("package:" + getPackageName())));
            }
        } catch (Exception e) {
            try {
                startActivity(new Intent("android.settings.APPLICATION_DETAILS_SETTINGS", Uri.parse("package:" + getPackageName())));
            } catch (Exception e2) {
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void requestBatteryExemption() {
        if (Build.VERSION.SDK_INT < 23) {
            return;
        }
        try {
            startActivity(new Intent("android.settings.REQUEST_IGNORE_BATTERY_OPTIMIZATIONS", Uri.parse("package:" + getPackageName())));
        } catch (Exception e) {
            try {
                startActivity(new Intent("android.settings.IGNORE_BATTERY_OPTIMIZATION_SETTINGS"));
            } catch (Exception e2) {
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void askNotificationPermission() {
        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission("android.permission.POST_NOTIFICATIONS") != 0) {
            requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, REQ_NOTIF);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static String mimeOf(String str) {
        if (str.endsWith(".html") || str.endsWith(".htm")) {
            return "text/html";
        }
        if (str.endsWith(".js")) {
            return "text/javascript";
        }
        if (str.endsWith(".css")) {
            return "text/css";
        }
        if (str.endsWith(".png")) {
            return "image/png";
        }
        if (str.endsWith(".webmanifest") || str.endsWith(".json")) {
            return "application/json";
        }
        return "application/octet-stream";
    }

    @Override // android.app.Activity
    public void onBackPressed() {
        WebView webView = this.web;
        if (webView != null && webView.canGoBack()) {
            this.web.goBack();
        } else {
            super.onBackPressed();
        }
    }

    @Override // android.app.Activity
    protected void onPause() {
        super.onPause();
        WebView webView = this.web;
        if (webView != null) {
            webView.onPause();
        }
    }

    @Override // android.app.Activity
    protected void onResume() {
        WebView webView;
        super.onResume();
        WebView webView2 = this.web;
        if (webView2 != null) {
            webView2.onResume();
        }
        if (this.soundPicked && (webView = this.web) != null) {
            this.soundPicked = false;
            try {
                webView.evaluateJavascript("window.onSoundPicked && window.onSoundPicked()", null);
            } catch (Exception e) {
            }
        }
    }
}
