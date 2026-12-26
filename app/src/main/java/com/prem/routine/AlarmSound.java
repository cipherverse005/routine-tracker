package com.prem.routine;

import android.content.Context;
import android.media.RingtoneManager;
import android.net.Uri;
import java.io.File;

/* loaded from: classes.dex */
public final class AlarmSound {
    static final String DEFAULT = "tone:0";
    static final String KEY = "sound";

    private AlarmSound() {
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static String id(Context context) {
        return ReminderScheduler.prefs(context).getString(KEY, DEFAULT);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static void set(Context context, String str) {
        ReminderScheduler.prefs(context).edit().putString(KEY, str).apply();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static String label(Context context) {
        String id = id(context);
        if (!id.startsWith("tone:")) {
            return id.startsWith("file:") ? "My song" : "Default alarm";
        }
        try {
            return ToneSynth.name(Integer.parseInt(id.substring(5)));
        } catch (Exception e) {
            return "Tone";
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static Uri uri(Context context, String str) {
        if (str != null) {
            if (str.startsWith("tone:")) {
                File file = ToneSynth.file(context, Integer.parseInt(str.substring(5)));
                if (file != null) {
                    return Uri.fromFile(file);
                }
                return RingtoneManager.getDefaultUri(4);
            }
        }
        if (str != null && str.startsWith("file:")) {
            return Uri.parse(str.substring(5));
        }
        return RingtoneManager.getDefaultUri(4);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static Uri uri(Context context) {
        return uri(context, id(context));
    }
}
