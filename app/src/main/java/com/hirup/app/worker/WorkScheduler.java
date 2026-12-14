package com.hirup.app.worker;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.work.Constraints;
import androidx.work.Data;
import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.ExistingWorkPolicy;
import androidx.work.NetworkType;
import androidx.work.OneTimeWorkRequest;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;

import com.hirup.app.domain.model.ActiveReminder;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

public final class WorkScheduler {

    private static final String WORK_MORNING_SUMMARY = "hirup_morning_summary_daily";
    private static final String WORK_BEST_HOUR_REMINDER = "hirup_best_hour_reminder";

    private WorkScheduler() {
    }

    public static void updateMorningSummarySchedule(@NonNull Context context, boolean enabled) {
        WorkManager wm = WorkManager.getInstance(context.getApplicationContext());
        if (!enabled) {
            wm.cancelUniqueWork(WORK_MORNING_SUMMARY);
            return;
        }

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime nextFiveAm = now.withHour(5).withMinute(0).withSecond(0).withNano(0);
        if (!nextFiveAm.isAfter(now)) {
            nextFiveAm = nextFiveAm.plusDays(1);
        }
        long initialDelayMinutes = Math.max(1L, Duration.between(now, nextFiveAm).toMinutes());

        Constraints constraints = new Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build();

        PeriodicWorkRequest request = new PeriodicWorkRequest.Builder(
                MorningSummaryWorker.class,
                24, TimeUnit.HOURS
        )
                .setInitialDelay(initialDelayMinutes, TimeUnit.MINUTES)
                .setConstraints(constraints)
                .build();

        wm.enqueueUniquePeriodicWork(
                WORK_MORNING_SUMMARY,
                ExistingPeriodicWorkPolicy.UPDATE,
                request
        );
    }

    /**
     * Schedules a one-time notification 15 minutes before the given target hour (0..23).
     * Returns an ActiveReminder containing the formatted reminder time and trigger timestamp.
     */
    @NonNull
    public static ActiveReminder scheduleBestHourReminder(
            @NonNull Context context,
            int targetHour,
            @NonNull String activityVerb,
            @NonNull String locationName,
            int score
    ) {
        int clampedHour = Math.max(0, Math.min(23, targetHour));
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime targetTime = now.withHour(clampedHour)
                .withMinute(0)
                .withSecond(0)
                .withNano(0)
                .minusMinutes(15);

        if (!targetTime.isAfter(now)) {
            targetTime = targetTime.plusDays(1);
        }

        long delaySeconds = Math.max(5L, Duration.between(now, targetTime).getSeconds());
        long triggerAtMillis = targetTime.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();

        String formattedTarget = String.format(Locale.US, "%02d.00", clampedHour);
        String formattedReminder = String.format(Locale.US, "%02d.%02d", targetTime.getHour(), targetTime.getMinute());

        Data input = new Data.Builder()
                .putString(BestHourReminderWorker.KEY_TITLE, "15 menit lagi jam terbaik " + activityVerb)
                .putString(
                        BestHourReminderWorker.KEY_MESSAGE,
                        String.format(
                                Locale.US,
                                "Jam %s di %s punya skor %d. Siapkan perlengkapan olahragamu!",
                                formattedTarget, locationName, score
                        )
                )
                .build();

        OneTimeWorkRequest request = new OneTimeWorkRequest.Builder(BestHourReminderWorker.class)
                .setInitialDelay(delaySeconds, TimeUnit.SECONDS)
                .setInputData(input)
                .build();

        WorkManager.getInstance(context.getApplicationContext()).enqueueUniqueWork(
                WORK_BEST_HOUR_REMINDER,
                ExistingWorkPolicy.REPLACE,
                request
        );

        return new ActiveReminder(clampedHour, score, formattedReminder, locationName, triggerAtMillis);
    }

    public static void cancelBestHourReminder(@NonNull Context context) {
        WorkManager.getInstance(context.getApplicationContext())
                .cancelUniqueWork(WORK_BEST_HOUR_REMINDER);
    }
}
