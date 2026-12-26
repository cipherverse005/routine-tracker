package com.prem.routine;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

/* loaded from: classes.dex */
public class AlarmReceiver extends BroadcastReceiver {
    static final String CHANNEL = "routine-alarm";
    static final int ID = 777;

    @Override // android.content.BroadcastReceiver
    public void onReceive(Context context, Intent intent) {
        ReminderScheduler.applyAlarm(context);
        start(context);
    }

    static void start(Context context) {
        Intent action = new Intent(context, (Class<?>) AlarmService.class).setAction("com.prem.routine.ALARM_START");
        boolean z = true;
        try {
            if (Build.VERSION.SDK_INT >= 26) {
                context.startForegroundService(action);
            } else {
                context.startService(action);
            }
        } catch (Exception e) {
            try {
                context.startService(action);
            } catch (Exception e2) {
                z = false;
            }
        }
        try {
            Intent intent = new Intent(context, (Class<?>) AlarmActivity.class);
            intent.setFlags(335544320);
            context.startActivity(intent);
        } catch (Exception e3) {
        }
        if (!z) {
            show(context);
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static void show(Context context) {
        Notification.Builder builder;
        NotificationManager notificationManager = (NotificationManager) context.getSystemService("notification");
        if (notificationManager == null) {
            return;
        }
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel notificationChannel = new NotificationChannel(CHANNEL, "Wake-up alarm", 4);
            notificationChannel.setDescription("The loud daily alarm");
            notificationChannel.enableVibration(true);
            notificationChannel.setLockscreenVisibility(1);
            notificationManager.createNotificationChannel(notificationChannel);
        }
        Intent intent = new Intent(context, (Class<?>) AlarmActivity.class);
        intent.setFlags(335544320);
        PendingIntent activity = PendingIntent.getActivity(context, 2, intent, Build.VERSION.SDK_INT >= 23 ? 201326592 : 134217728);
        if (Build.VERSION.SDK_INT >= 26) {
            builder = new Notification.Builder(context, CHANNEL);
        } else {
            builder = new Notification.Builder(context);
        }
        builder.setSmallIcon(R.drawable.ic_stat_routine).setContentTitle("Wake up").setContentText("Your alarm is ringing").setCategory("alarm").setPriority(2).setOngoing(true).setAutoCancel(false).setContentIntent(activity);
        builder.setFullScreenIntent(activity, true);
        try {
            notificationManager.notify(ID, builder.build());
        } catch (SecurityException e) {
        }
    }
}
