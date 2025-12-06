package com.example.campusexpensemanager;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;

import java.util.Calendar;

public class ReminderScheduler {

    public static void scheduleDaily(Context context) {

        Calendar c = Calendar.getInstance();
        c.set(Calendar.HOUR_OF_DAY, 20); // NHẮC LÚC 20:00
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);

        Intent intent = new Intent(context, ReminderReceiver.class);

        PendingIntent pi = PendingIntent.getBroadcast(
                context,
                999,
                intent,
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT
        );

        AlarmManager am = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        am.setInexactRepeating(
                AlarmManager.RTC_WAKEUP,
                c.getTimeInMillis(),
                AlarmManager.INTERVAL_DAY,
                pi
        );
    }
}
