package com.example.hydrateme;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;

public class BootReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        if (Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())) {
            SharedPreferences preferences = context.getSharedPreferences(
                    "HydrateMePrefs", Context.MODE_PRIVATE);
            if (preferences.getBoolean("reminders_enabled", false)) {
                ReminderScheduler.scheduleNext(context);
            }
        }
    }
}
