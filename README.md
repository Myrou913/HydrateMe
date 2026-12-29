# HydrateMe

HydrateMe is a simple Android water-intake tracker. Log drinks throughout the day, follow your daily hydration goal, and optionally receive reminders to drink water.

## Features

- Track water intake with 150 ml, 250 ml, 500 ml, or custom entries.
- Set a personal daily goal (the default is 2,000 ml).
- See today's intake, remaining amount, and progress toward the goal.
- Review recorded totals from previous days (up to the last seven days).
- Reset today's intake without changing your goal.
- Enable optional reminders, scheduled about every two hours between 9 AM and 9 PM.
- Keep daily totals saved locally on the device; a new day's intake starts at zero.

## Requirements

- Android Studio with Android Gradle Plugin 9.3.3 support.
- Android SDK 37 for compilation.
- Android 7.0 (API 24) or later to install and run.

## Build and run

1. Clone this repository and open the project in Android Studio.
2. Let Android Studio sync the Gradle project and install the required Android SDK components.
3. Select an emulator or connected Android device and run the `app` configuration.

To build a debug APK from the command line:

```bash
./gradlew assembleDebug
```

On Windows, use `gradlew.bat assembleDebug`. The APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

## Reminders

Reminders are off by default. Enable them in the app and allow notifications when Android asks. On Android 13 (API 33) and later, notification permission is required. The app re-schedules reminders after the device restarts.

## Tech stack

- Java
- Android Views and Material Components
- Gradle Kotlin DSL
- SharedPreferences for on-device tracking data
- Android AlarmManager and notifications for reminders
