package com.prem.routine;

import android.app.Activity;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/* loaded from: classes.dex */
public class AlarmActivity extends Activity {
    @Override // android.app.Activity
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        setContentView(R.layout.alarm);
        if (Build.VERSION.SDK_INT >= 27) {
            setShowWhenLocked(true);
            setTurnScreenOn(true);
        } else {
            getWindow().addFlags(6815744);
        }
        getWindow().addFlags(128);
        ((TextView) findViewById(R.id.alarmTime)).setText(new SimpleDateFormat("HH:mm", Locale.getDefault()).format(new Date()));
        ((Button) findViewById(R.id.stopBtn)).setOnClickListener(new View.OnClickListener() { // from class: com.prem.routine.AlarmActivity.1
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                AlarmActivity.this.send("com.prem.routine.ALARM_STOP");
                AlarmActivity.this.finish();
            }
        });
        ((Button) findViewById(R.id.snoozeBtn)).setOnClickListener(new View.OnClickListener() { // from class: com.prem.routine.AlarmActivity.2
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                AlarmActivity.this.send("com.prem.routine.ALARM_SNOOZE");
                AlarmActivity.this.finish();
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void send(String str) {
        try {
            startService(new Intent(this, (Class<?>) AlarmService.class).setAction(str));
        } catch (Exception e) {
        }
    }

    @Override // android.app.Activity
    public void onBackPressed() {
    }
}
