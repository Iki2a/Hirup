package com.hirup.app.data.local;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.hirup.app.domain.model.ActiveReminder;

public final class ActiveReminderStore {

    private static final String PREFS_NAME = "hirup_active_reminder";
    private static final String KEY_TARGET_HOUR = "target_hour";
    private static final String KEY_SCORE = "score";
    private static final String KEY_REMINDER_TIME = "reminder_time";
    private static final String KEY_LOCATION_NAME = "location_name";
    private static final String KEY_TRIGGER_AT = "trigger_at_millis";

    private ActiveReminderStore() {
    }

    public static void save(@NonNull Context context, @NonNull ActiveReminder reminder) {
        SharedPreferences prefs = context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit()
                .putInt(KEY_TARGET_HOUR, reminder.targetHour)
                .putInt(KEY_SCORE, reminder.score)
                .putString(KEY_REMINDER_TIME, reminder.reminderTime)
                .putString(KEY_LOCATION_NAME, reminder.locationName)
                .putLong(KEY_TRIGGER_AT, reminder.triggerAtMillis)
                .apply();
    }

    @Nullable
    public static ActiveReminder get(@NonNull Context context) {
        SharedPreferences prefs = context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        long triggerAt = prefs.getLong(KEY_TRIGGER_AT, 0L);
        if (triggerAt <= 0L) {
            return null;
        }
        if (triggerAt <= System.currentTimeMillis()) {
            clear(context);
            return null;
        }
        String reminderTime = prefs.getString(KEY_REMINDER_TIME, null);
        if (reminderTime == null || reminderTime.isEmpty()) {
            clear(context);
            return null;
        }
        int targetHour = prefs.getInt(KEY_TARGET_HOUR, 6);
        int score = prefs.getInt(KEY_SCORE, 0);
        String locationName = prefs.getString(KEY_LOCATION_NAME, "lokasimu");
        return new ActiveReminder(
                targetHour,
                score,
                reminderTime,
                locationName != null ? locationName : "lokasimu",
                triggerAt
        );
    }

    public static void clear(@NonNull Context context) {
        SharedPreferences prefs = context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit().clear().apply();
    }
}
