package com.example.hydrateme;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;

public class ReminderReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        SharedPreferences preferences = context.getSharedPreferences("HydrateMePrefs", Context.MODE_PRIVATE);
        boolean remindersEnabled = preferences.getBoolean("reminders_enabled", false);

        if (remindersEnabled && ReminderScheduler.ACTION_REMINDER.equals(intent.getAction())) {
            ReminderScheduler.showNotification(context);
            ReminderScheduler.scheduleNext(context);
        }
    }
}
