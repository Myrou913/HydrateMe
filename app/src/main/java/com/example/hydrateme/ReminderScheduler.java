package com.example.hydrateme;

import android.Manifest;
import android.app.AlarmManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;

import java.util.Calendar;

public final class ReminderScheduler {

    public static final String ACTION_REMINDER = "com.example.hydrateme.WATER_REMINDER";
    private static final String CHANNEL_ID = "hydration_reminders";
    private static final int REMINDER_ID = 2001;

    private ReminderScheduler() {
    }

    public static void scheduleNext(Context context) {
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarmManager == null) {
            return;
        }

        PendingIntent reminderIntent = getReminderPendingIntent(context);
        alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                getNextReminderTime(),
                reminderIntent);
    }

    public static void cancel(Context context) {
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarmManager != null) {
            alarmManager.cancel(getReminderPendingIntent(context));
        }
    }

    public static void showNotification(Context context) {
        if (Build.VERSION.SDK_INT >= 33
                && ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        createNotificationChannel(context);

        Intent openAppIntent = new Intent(context, MainActivity.class);
        openAppIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        openAppIntent.putExtra("open_tracker", true);
        PendingIntent contentIntent = PendingIntent.getActivity(
                context,
                2002,
                openAppIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        NotificationCompat.Builder notification = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle("HydrateMe reminder")
                .setContentText("Take a moment to drink some water.")
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setAutoCancel(true)
                .setContentIntent(contentIntent);

        NotificationManagerCompat.from(context).notify(REMINDER_ID, notification.build());
    }

    private static PendingIntent getReminderPendingIntent(Context context) {
        Intent reminder = new Intent(context, ReminderReceiver.class);
        reminder.setAction(ACTION_REMINDER);
        return PendingIntent.getBroadcast(
                context,
                2001,
                reminder,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    private static long getNextReminderTime() {
        Calendar reminderTime = Calendar.getInstance();
        reminderTime.set(Calendar.HOUR_OF_DAY, 9);
        reminderTime.set(Calendar.MINUTE, 0);
        reminderTime.set(Calendar.SECOND, 0);
        reminderTime.set(Calendar.MILLISECOND, 0);

        long now = System.currentTimeMillis();
        while (reminderTime.getTimeInMillis() <= now
                && reminderTime.get(Calendar.HOUR_OF_DAY) <= 21) {
            reminderTime.add(Calendar.HOUR_OF_DAY, 2);
        }

        if (reminderTime.get(Calendar.HOUR_OF_DAY) > 21) {
            reminderTime.add(Calendar.DAY_OF_YEAR, 1);
            reminderTime.set(Calendar.HOUR_OF_DAY, 9);
            reminderTime.set(Calendar.MINUTE, 0);
            reminderTime.set(Calendar.SECOND, 0);
            reminderTime.set(Calendar.MILLISECOND, 0);
        }

        return reminderTime.getTimeInMillis();
    }

    private static void createNotificationChannel(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            CharSequence name = "Hydration reminders";
            String description = "Optional reminders to drink water";
            int importance = NotificationManager.IMPORTANCE_DEFAULT;
            NotificationChannel channel = new NotificationChannel(CHANNEL_ID, name, importance);
            channel.setDescription(description);

            NotificationManager manager = context.getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }
    }
}
