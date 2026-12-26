package com.prem.routine;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.media.AudioAttributes;
import android.media.MediaPlayer;
import android.os.Build;
import android.os.IBinder;
import android.os.PowerManager;
import android.os.Vibrator;
import android.provider.Settings;

/* loaded from: classes.dex */
public class AlarmService extends Service {
    static final String ACTION_SNOOZE = "com.prem.routine.ALARM_SNOOZE";
    static final String ACTION_START = "com.prem.routine.ALARM_START";
    static final String ACTION_STOP = "com.prem.routine.ALARM_STOP";
    private static final String CHANNEL = "routine-alarm";
    static final int NOTIF_ID = 778;
    private MediaPlayer player;
    private Vibrator vibrator;
    private PowerManager.WakeLock wakeLock;

    @Override // android.app.Service
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override // android.app.Service
    public int onStartCommand(Intent intent, int i, int i2) {
        String action = intent == null ? ACTION_START : intent.getAction();
        if (ACTION_STOP.equals(action)) {
            stopRinging();
            stopSelf();
            return 2;
        }
        if (ACTION_SNOOZE.equals(action)) {
            ReminderScheduler.snoozeAlarm(this, 5);
            stopRinging();
            stopSelf();
            return 2;
        }
        startForegroundNotice();
        startRinging();
        return 2;
    }

    private void startForegroundNotice() {
        Notification.Builder builder;
        NotificationManager notificationManager = (NotificationManager) getSystemService("notification");
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel notificationChannel = new NotificationChannel(CHANNEL, "Wake-up alarm", 4);
            notificationChannel.setDescription("The loud daily alarm");
            notificationChannel.enableVibration(true);
            notificationChannel.setLockscreenVisibility(1);
            notificationChannel.setSound(null, null);
            notificationManager.createNotificationChannel(notificationChannel);
        }
        Intent intent = new Intent(this, (Class<?>) AlarmActivity.class);
        intent.setFlags(335544320);
        int i = Build.VERSION.SDK_INT >= 23 ? 201326592 : 134217728;
        PendingIntent activity = PendingIntent.getActivity(this, 2, intent, i);
        Intent action = new Intent(this, (Class<?>) AlarmService.class).setAction(ACTION_STOP);
        Intent action2 = new Intent(this, (Class<?>) AlarmService.class).setAction(ACTION_SNOOZE);
        PendingIntent service = PendingIntent.getService(this, 21, action, i);
        PendingIntent service2 = PendingIntent.getService(this, 22, action2, i);
        if (Build.VERSION.SDK_INT >= 26) {
            builder = new Notification.Builder(this, CHANNEL);
        } else {
            builder = new Notification.Builder(this);
        }
        builder.setSmallIcon(R.drawable.ic_stat_routine).setContentTitle("Wake up").setContentText("Your alarm is ringing").setCategory("alarm").setPriority(2).setOngoing(true).setAutoCancel(false).setContentIntent(activity).addAction(new Notification.Action.Builder(android.R.drawable.ic_lock_idle_alarm, "Snooze", service2).build()).addAction(new Notification.Action.Builder(android.R.drawable.ic_menu_close_clear_cancel, "Stop", service).build());
        builder.setFullScreenIntent(activity, true);
        try {
            if (Build.VERSION.SDK_INT >= 29) {
                startForeground(NOTIF_ID, builder.build(), 2);
            } else {
                startForeground(NOTIF_ID, builder.build());
            }
        } catch (Exception e) {
            try {
                startForeground(NOTIF_ID, builder.build());
            } catch (Exception e2) {
            }
        }
    }

    private void startRinging() {
        if (this.player != null) {
            return;
        }
        try {
            PowerManager powerManager = (PowerManager) getSystemService("power");
            if (powerManager != null) {
                PowerManager.WakeLock newWakeLock = powerManager.newWakeLock(1, "routine:alarmsvc");
                this.wakeLock = newWakeLock;
                newWakeLock.acquire(900000L);
            }
        } catch (Exception e) {
        }
        try {
            MediaPlayer mediaPlayer = new MediaPlayer();
            this.player = mediaPlayer;
            mediaPlayer.setAudioAttributes(new AudioAttributes.Builder().setUsage(4).setContentType(4).build());
            this.player.setDataSource(this, AlarmSound.uri(this));
            this.player.setLooping(true);
            this.player.prepare();
            this.player.start();
        } catch (Exception e2) {
            try {
                MediaPlayer create = MediaPlayer.create(this, Settings.System.DEFAULT_ALARM_ALERT_URI);
                this.player = create;
                if (create != null) {
                    create.setLooping(true);
                    this.player.start();
                }
            } catch (Exception e3) {
            }
        }
        try {
            Vibrator vibrator = (Vibrator) getSystemService("vibrator");
            this.vibrator = vibrator;
            if (vibrator != null) {
                vibrator.vibrate(new long[]{0, 700, 450, 700, 450}, 0);
            }
        } catch (Exception e4) {
        }
    }

    private void stopRinging() {
        try {
            MediaPlayer mediaPlayer = this.player;
            if (mediaPlayer != null) {
                if (mediaPlayer.isPlaying()) {
                    this.player.stop();
                }
                this.player.release();
            }
        } catch (Exception e) {
        }
        this.player = null;
        try {
            Vibrator vibrator = this.vibrator;
            if (vibrator != null) {
                vibrator.cancel();
            }
        } catch (Exception e2) {
        }
        try {
            PowerManager.WakeLock wakeLock = this.wakeLock;
            if (wakeLock != null && wakeLock.isHeld()) {
                this.wakeLock.release();
            }
        } catch (Exception e3) {
        }
        try {
            stopForeground(true);
        } catch (Exception e4) {
        }
        try {
            NotificationManager notificationManager = (NotificationManager) getSystemService("notification");
            if (notificationManager != null) {
                notificationManager.cancel(NOTIF_ID);
            }
        } catch (Exception e5) {
        }
    }

    @Override // android.app.Service
    public void onDestroy() {
        stopRinging();
        super.onDestroy();
    }
}
