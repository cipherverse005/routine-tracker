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
public class ReminderReceiver extends BroadcastReceiver {
    private static final String CHANNEL = "routine-reminders";

    @Override // android.content.BroadcastReceiver
    public void onReceive(Context context, Intent intent) {
        String stringExtra = intent.getStringExtra("title");
        String stringExtra2 = intent.getStringExtra("body");
        int intExtra = intent.getIntExtra("slot", 0);
        if (stringExtra == null) {
            stringExtra = "Routine Tracker";
        }
        if (stringExtra2 == null) {
            stringExtra2 = "Time for your routines.";
        }
        post(context, stringExtra, stringExtra2, intExtra + 100);
        ReminderScheduler.apply(context);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static void post(Context context, String str, String str2, int i) {
        Notification.Builder builder;
        NotificationManager notificationManager = (NotificationManager) context.getSystemService("notification");
        if (notificationManager == null) {
            return;
        }
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel notificationChannel = new NotificationChannel(CHANNEL, "Routine reminders", 4);
            notificationChannel.setDescription("Daily reminders to tick your routines");
            notificationChannel.enableVibration(true);
            notificationChannel.setShowBadge(true);
            notificationManager.createNotificationChannel(notificationChannel);
        }
        Intent intent = new Intent(context, (Class<?>) MainActivity.class);
        intent.setFlags(335544320);
        PendingIntent activity = PendingIntent.getActivity(context, 1, intent, Build.VERSION.SDK_INT >= 23 ? 201326592 : 134217728);
        if (Build.VERSION.SDK_INT >= 26) {
            builder = new Notification.Builder(context, CHANNEL);
        } else {
            builder = new Notification.Builder(context);
        }
        builder.setSmallIcon(R.drawable.ic_stat_routine).setContentTitle(str).setContentText(str2).setStyle(new Notification.BigTextStyle().bigText(str2)).setContentIntent(activity).setAutoCancel(true).setPriority(2).setDefaults(-1);
        try {
            notificationManager.notify(i, builder.build());
        } catch (SecurityException e) {
        }
    }
}
