package com.prem.routine;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import org.json.JSONArray;
import org.json.JSONObject;

/* loaded from: classes.dex */
public final class ReminderScheduler {
    private static final int ALARM_REQ = 3000;
    private static final int BASE = 2000;
    static final String KEY = "reminders";
    static final String KEY_ALARM = "alarm";
    static final String KEY_NEXT = "nextAt";
    private static final int MAX = 6;
    static final String PREFS = "routine";

    private ReminderScheduler() {
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(PREFS, 0);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static void save(Context context, String str) {
        SharedPreferences.Editor edit = prefs(context).edit();
        if (str == null) {
            str = "[]";
        }
        edit.putString(KEY, str).apply();
        apply(context);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static void saveAlarm(Context context, String str) {
        SharedPreferences.Editor edit = prefs(context).edit();
        if (str == null) {
            str = "{}";
        }
        edit.putString(KEY_ALARM, str).apply();
        applyAlarm(context);
    }

    private static int flags() {
        return Build.VERSION.SDK_INT >= 23 ? 201326592 : 134217728;
    }

    private static PendingIntent slot(Context context, int i) {
        return PendingIntent.getBroadcast(context, i + BASE, new Intent(context, (Class<?>) ReminderReceiver.class), flags());
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static boolean canExact(Context context) {
        if (Build.VERSION.SDK_INT < 31) {
            return true;
        }
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(KEY_ALARM);
        return alarmManager != null && alarmManager.canScheduleExactAlarms();
    }

    static boolean[] parseDays(JSONArray jSONArray) {
        boolean[] zArr = new boolean[7];
        int i = 0;
        if (jSONArray == null || jSONArray.length() == 0) {
            while (i < 7) {
                zArr[i] = true;
                i++;
            }
            return zArr;
        }
        while (i < jSONArray.length()) {
            int optInt = jSONArray.optInt(i, -1);
            if (optInt >= 0 && optInt < 7) {
                zArr[optInt] = true;
            }
            i++;
        }
        return zArr;
    }

    static long nextFor(int i, int i2, boolean[] zArr) {
        for (int i3 = 0; i3 < 8; i3++) {
            Calendar calendar = Calendar.getInstance();
            calendar.add(MAX, i3);
            calendar.set(11, i);
            calendar.set(12, i2);
            calendar.set(13, 0);
            calendar.set(14, 0);
            if (calendar.getTimeInMillis() > System.currentTimeMillis() && (zArr == null || zArr[calendar.get(7) - 1])) {
                return calendar.getTimeInMillis();
            }
        }
        return System.currentTimeMillis() + 86400000;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static void apply(Context context) {
        int i;
        JSONArray jSONArray;
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(KEY_ALARM);
        if (alarmManager == null) {
            return;
        }
        int i2 = 0;
        int i3 = 0;
        while (i3 < MAX) {
            alarmManager.cancel(slot(context, i3));
            i3++;
        }
        try {
            jSONArray = new JSONArray(prefs(context).getString(KEY, "[]"));
        } catch (Exception e) {
            jSONArray = new JSONArray();
        }
        long j = 0;
        int i4 = 0;
        for (i = MAX; i4 < jSONArray.length() && i4 < i; i = MAX) {
            JSONObject optJSONObject = jSONArray.optJSONObject(i4);
            if (optJSONObject != null) {
                int optInt = optJSONObject.optInt("h", 7);
                int optInt2 = optJSONObject.optInt("m", i2);
                boolean[] parseDays = parseDays(optJSONObject.optJSONArray("days"));
                String optString = optJSONObject.optString("title", "Routine Tracker");
                String optString2 = optJSONObject.optString("body", "Time for your routines.");
                long nextFor = nextFor(optInt, optInt2, parseDays);
                if (j == 0 || nextFor < j) {
                    j = nextFor;
                }
                Intent intent = new Intent(context, (Class<?>) ReminderReceiver.class);
                intent.putExtra("title", optString);
                intent.putExtra("body", optString2);
                intent.putExtra("slot", i4);
                PendingIntent broadcast = PendingIntent.getBroadcast(context, i4 + BASE, intent, flags());
                try {
                    if (Build.VERSION.SDK_INT >= 31) {
                        if (alarmManager.canScheduleExactAlarms()) {
                            alarmManager.setExactAndAllowWhileIdle(0, nextFor, broadcast);
                        } else {
                            alarmManager.setAndAllowWhileIdle(0, nextFor, broadcast);
                        }
                    } else if (Build.VERSION.SDK_INT >= 23) {
                        alarmManager.setExactAndAllowWhileIdle(0, nextFor, broadcast);
                    } else {
                        alarmManager.setExact(0, nextFor, broadcast);
                    }
                } catch (SecurityException e2) {
                    alarmManager.setAndAllowWhileIdle(0, nextFor, broadcast);
                }
            }
            i4++;
            i2 = 0;
        }
        prefs(context).edit().putLong(KEY_NEXT, j).apply();
    }

    private static PendingIntent alarmIntent(Context context) {
        return PendingIntent.getBroadcast(context, ALARM_REQ, new Intent(context, (Class<?>) AlarmReceiver.class), flags());
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static void applyAlarm(Context context) {
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(KEY_ALARM);
        if (alarmManager == null) {
            return;
        }
        alarmManager.cancel(alarmIntent(context));
        try {
            JSONObject jSONObject = new JSONObject(prefs(context).getString(KEY_ALARM, "{}"));
            if (jSONObject.optBoolean("on", false)) {
                long nextFor = nextFor(jSONObject.optInt("h", MAX), jSONObject.optInt("m", 30), parseDays(jSONObject.optJSONArray("days")));
                try {
                    alarmManager.setAlarmClock(new AlarmManager.AlarmClockInfo(nextFor, PendingIntent.getActivity(context, 1, new Intent(context, (Class<?>) MainActivity.class), flags())), alarmIntent(context));
                } catch (Exception e) {
                    alarmManager.set(0, nextFor, alarmIntent(context));
                }
            }
        } catch (Exception e2) {
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static void snoozeAlarm(Context context, int i) {
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(KEY_ALARM);
        if (alarmManager == null) {
            return;
        }
        long currentTimeMillis = System.currentTimeMillis() + (i * 60000);
        try {
            alarmManager.setAlarmClock(new AlarmManager.AlarmClockInfo(currentTimeMillis, PendingIntent.getActivity(context, 1, new Intent(context, (Class<?>) MainActivity.class), flags())), alarmIntent(context));
        } catch (Exception e) {
            alarmManager.set(0, currentTimeMillis, alarmIntent(context));
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static String nextLabel(Context context) {
        long j = prefs(context).getLong(KEY_NEXT, 0L);
        if (j <= System.currentTimeMillis()) {
            return "";
        }
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(j);
        Calendar calendar2 = Calendar.getInstance();
        return (calendar.get(1) == calendar2.get(1) && calendar.get(MAX) == calendar2.get(MAX) ? "today " : "tomorrow ") + new SimpleDateFormat("HH:mm", Locale.getDefault()).format(new Date(j));
    }
}
