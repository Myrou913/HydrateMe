package com.example.hydrateme;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.text.InputType;
import android.view.View;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

import androidx.core.content.ContextCompat;

public class MainActivity extends AppCompatActivity {

    private static final String PREFS_NAME = "HydrateMePrefs";
    private static final String KEY_INTAKE = "intake_ml";
    private static final String KEY_GOAL = "daily_goal_ml";
    private static final String KEY_DATE = "last_recorded_date";
    private static final String KEY_HISTORY_PREFIX = "history_";
    private static final String KEY_REMINDERS_ENABLED = "reminders_enabled";
    private static final int REQUEST_POST_NOTIFICATIONS = 101;

    private SharedPreferences preferences;
    private String lastRecordedDate;
    private int dailyGoalMl = 2000;
    private int intakeMl = 0;
    private TextView todayDateText;
    private TextView intakeText;
    private TextView goalText;
    private TextView goalValueText;
    private TextView remainingText;
    private TextView progressText;
    private ProgressBar intakeProgress;
    private View welcomeScreen;
    private View trackingScreen;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        welcomeScreen = findViewById(R.id.welcomeScreen);
        trackingScreen = findViewById(R.id.trackingScreen);

        preferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (view, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            view.setPadding(systemBars.left + 24, systemBars.top + 24,
                    systemBars.right + 24, systemBars.bottom + 24);
            return insets;
        });

        todayDateText = findViewById(R.id.todayDate);
        updateDateLabel();
        loadSavedData();

        intakeText = findViewById(R.id.intakeText);
        goalText = findViewById(R.id.goalText);
        goalValueText = findViewById(R.id.goalValueText);
        remainingText = findViewById(R.id.remainingText);
        progressText = findViewById(R.id.progressText);
        intakeProgress = findViewById(R.id.intakeProgress);

        findViewById(R.id.openTrackerButton).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                showTrackerScreen();
            }
        });

        findViewById(R.id.add150Button).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                addWater(150);
            }
        });

        findViewById(R.id.add250Button).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                addWater(250);
            }
        });

        findViewById(R.id.add500Button).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                addWater(500);
            }
        });

        EditText customAmountInput = findViewById(R.id.customAmountInput);
        findViewById(R.id.addCustomButton).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String amountText = customAmountInput.getText().toString().trim();

                if (amountText.isEmpty()) {
                    customAmountInput.setError("Enter an amount in ml");
                    Toast.makeText(MainActivity.this, "Please enter an amount",
                            Toast.LENGTH_SHORT).show();
                    return;
                }

                int amountMl;
                try {
                    amountMl = Integer.parseInt(amountText);
                } catch (NumberFormatException exception) {
                    customAmountInput.setError("Enter a whole number");
                    Toast.makeText(MainActivity.this, "Enter a valid amount",
                            Toast.LENGTH_SHORT).show();
                    return;
                }

                if (amountMl <= 0) {
                    customAmountInput.setError("Amount must be greater than 0");
                    Toast.makeText(MainActivity.this, "Amount must be greater than 0",
                            Toast.LENGTH_SHORT).show();
                    return;
                }

                customAmountInput.setError(null);
                addWater(amountMl);
                customAmountInput.setText("");
            }
        });

        findViewById(R.id.changeGoalButton).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                showGoalDialog();
            }
        });

        findViewById(R.id.resetIntakeButton).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                showResetConfirmation();
            }
        });

        findViewById(R.id.historyButton).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                showHistoryDialog();
            }
        });

        findViewById(R.id.reminderButton).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                toggleReminders();
            }
        });

        updateReminderButton();
        updateScreen();

        if (getIntent().getBooleanExtra("open_tracker", false)) {
            showTrackerScreen();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        resetIntakeIfDateChanged();
        updateReminderButton();
    }

    @Override
    public void onBackPressed() {
        if (trackingScreen.getVisibility() == View.VISIBLE) {
            showWelcomeScreen();
        } else {
            super.onBackPressed();
        }
    }

    private void showTrackerScreen() {
        welcomeScreen.setVisibility(View.GONE);
        trackingScreen.setVisibility(View.VISIBLE);
        trackingScreen.scrollTo(0, 0);
    }

    private void showWelcomeScreen() {
        trackingScreen.setVisibility(View.GONE);
        welcomeScreen.setVisibility(View.VISIBLE);
    }

    private void addWater(int amountMl) {
        intakeMl += amountMl;
        saveData();
        updateScreen();
        Toast.makeText(this, "Added " + amountMl + " ml", Toast.LENGTH_SHORT).show();
    }

    private void showGoalDialog() {
        EditText goalInput = new EditText(this);
        goalInput.setInputType(InputType.TYPE_CLASS_NUMBER);
        goalInput.setHint("Goal in ml");
        goalInput.setText(String.valueOf(dailyGoalMl));

        new AlertDialog.Builder(this)
                .setTitle("Change daily goal")
                .setMessage("Enter a positive amount in ml")
                .setView(goalInput)
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Save", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        String goalTextValue = goalInput.getText().toString().trim();

                        if (goalTextValue.isEmpty()) {
                            Toast.makeText(MainActivity.this, "Enter a daily goal",
                                    Toast.LENGTH_SHORT).show();
                            return;
                        }

                        int newGoalMl;
                        try {
                            newGoalMl = Integer.parseInt(goalTextValue);
                        } catch (NumberFormatException exception) {
                            Toast.makeText(MainActivity.this, "Enter a valid whole number",
                                    Toast.LENGTH_SHORT).show();
                            return;
                        }

                        if (newGoalMl <= 0) {
                            Toast.makeText(MainActivity.this, "Goal must be greater than 0",
                                    Toast.LENGTH_SHORT).show();
                            return;
                        }

                        dailyGoalMl = newGoalMl;
                        saveData();
                        updateScreen();
                        Toast.makeText(MainActivity.this, "Daily goal updated",
                                Toast.LENGTH_SHORT).show();
                    }
                })
                .show();
    }

    private void showResetConfirmation() {
        new AlertDialog.Builder(this)
                .setTitle("Reset today's intake?")
                .setMessage("Your water intake will be set to 0 ml. Your daily goal will stay the same.")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Reset", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        intakeMl = 0;
                        saveData();
                        updateScreen();
                        Toast.makeText(MainActivity.this, "Today's intake was reset",
                                Toast.LENGTH_SHORT).show();
                    }
                })
                .show();
    }

    private void showHistoryDialog() {
        StringBuilder historyText = new StringBuilder();
        Calendar historyDay = Calendar.getInstance();
        historyDay.add(Calendar.DAY_OF_YEAR, -1);

        SimpleDateFormat dateKeyFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        SimpleDateFormat dateLabelFormat = new SimpleDateFormat("EEEE, d MMMM", Locale.getDefault());

        for (int i = 0; i < 7; i++) {
            String dateKey = dateKeyFormat.format(historyDay.getTime());
            String preferenceKey = KEY_HISTORY_PREFIX + dateKey;

            if (preferences.contains(preferenceKey)) {
                if (historyText.length() > 0) {
                    historyText.append("\n");
                }
                historyText.append(dateLabelFormat.format(historyDay.getTime()))
                        .append(": ")
                        .append(preferences.getInt(preferenceKey, 0))
                        .append(" ml");
            }

            historyDay.add(Calendar.DAY_OF_YEAR, -1);
        }

        if (historyText.length() == 0) {
            historyText.append("No previous-day records yet. Your daily totals will appear here.");
        }

        new AlertDialog.Builder(this)
                .setTitle("Last 7 days")
                .setMessage(historyText.toString())
                .setPositiveButton("Close", null)
                .show();
    }

    private void toggleReminders() {
        boolean remindersEnabled = preferences.getBoolean(KEY_REMINDERS_ENABLED, false);

        if (remindersEnabled) {
            ReminderScheduler.cancel(this);
            preferences.edit().putBoolean(KEY_REMINDERS_ENABLED, false).apply();
            updateReminderButton();
            Toast.makeText(this, "Hydration reminders turned off", Toast.LENGTH_SHORT).show();
            return;
        }

        if (Build.VERSION.SDK_INT >= 33
                && ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS},
                    REQUEST_POST_NOTIFICATIONS);
            return;
        }

        enableReminders();
    }

    private void enableReminders() {
        preferences.edit().putBoolean(KEY_REMINDERS_ENABLED, true).apply();
        ReminderScheduler.scheduleNext(this);
        updateReminderButton();
        Toast.makeText(this, "Reminders are on (about every 2 hours, 9 AM–9 PM)",
                Toast.LENGTH_LONG).show();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == REQUEST_POST_NOTIFICATIONS) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                enableReminders();
            } else {
                Toast.makeText(this, "Allow notifications to turn reminders on",
                        Toast.LENGTH_LONG).show();
            }
        }
    }

    private void updateReminderButton() {
        boolean remindersEnabled = preferences.getBoolean(KEY_REMINDERS_ENABLED, false);
        com.google.android.material.button.MaterialButton reminderButton =
                findViewById(R.id.reminderButton);
        reminderButton.setText(remindersEnabled ? "Turn reminders off" : "Enable reminders");
    }

    private void updateScreen() {
        int remainingMl = Math.max(dailyGoalMl - intakeMl, 0);
        double percentage = (intakeMl * 100.0) / dailyGoalMl;

        intakeText.setText(intakeMl + " ml");
        goalText.setText("of " + dailyGoalMl + " ml daily goal");
        goalValueText.setText(dailyGoalMl + " ml");
        remainingText.setText(remainingMl + " ml");
        progressText.setText(String.format(Locale.getDefault(),
                "%.1f%% of your daily goal", percentage));
        intakeProgress.setProgress(Math.min((int) Math.round(percentage), 100));
    }

    private void loadSavedData() {
        dailyGoalMl = preferences.getInt(KEY_GOAL, 2000);
        if (dailyGoalMl <= 0) {
            dailyGoalMl = 2000;
        }

        String today = getDateKey();
        lastRecordedDate = preferences.getString(KEY_DATE, "");

        if (today.equals(lastRecordedDate)) {
            intakeMl = Math.max(preferences.getInt(KEY_INTAKE, 0), 0);
        } else {
            if (!lastRecordedDate.isEmpty()) {
                saveHistoryForDate(lastRecordedDate, Math.max(preferences.getInt(KEY_INTAKE, 0), 0));
            }
            intakeMl = 0;
        }

        lastRecordedDate = today;
        saveData();
    }

    private void resetIntakeIfDateChanged() {
        String today = getDateKey();
        if (!today.equals(lastRecordedDate)) {
            if (lastRecordedDate != null && !lastRecordedDate.isEmpty()) {
                saveHistoryForDate(lastRecordedDate, intakeMl);
            }
            intakeMl = 0;
            lastRecordedDate = today;
            updateDateLabel();
            saveData();

            if (intakeText != null) {
                updateScreen();
            }
        }
    }

    private String getDateKey() {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
    }

    private void updateDateLabel() {
        String formattedDate = new SimpleDateFormat("EEEE, d MMMM", Locale.getDefault())
                .format(new Date());
        todayDateText.setText(formattedDate);
    }

    private void saveData() {
        preferences.edit()
                .putInt(KEY_INTAKE, intakeMl)
                .putInt(KEY_GOAL, dailyGoalMl)
                .putString(KEY_DATE, lastRecordedDate)
                .apply();
    }

    private void saveHistoryForDate(String dateKey, int amountMl) {
        preferences.edit()
                .putInt(KEY_HISTORY_PREFIX + dateKey, amountMl)
                .apply();
    }
}
