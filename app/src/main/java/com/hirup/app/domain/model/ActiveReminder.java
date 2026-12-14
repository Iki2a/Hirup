package com.hirup.app.domain.model;

import androidx.annotation.NonNull;

import java.util.Locale;

public class ActiveReminder {

    public final int targetHour;
    public final int score;
    @NonNull
    public final String reminderTime;
    @NonNull
    public final String locationName;
    public final long triggerAtMillis;

    public ActiveReminder(
            int targetHour,
            int score,
            @NonNull String reminderTime,
            @NonNull String locationName,
            long triggerAtMillis
    ) {
        this.targetHour = targetHour;
        this.score = score;
        this.reminderTime = reminderTime;
        this.locationName = locationName;
        this.triggerAtMillis = triggerAtMillis;
    }

    @NonNull
    public String formattedTargetHour() {
        return String.format(Locale.US, "%02d.00", targetHour);
    }

    public boolean isExpired(long nowMillis) {
        return triggerAtMillis <= nowMillis;
    }
}
