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

import java.time.Duration;
import java.time.LocalDateTime;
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
     * Returns the formatted reminder time string (e.g. "16.45").
     */
    @NonNull
    public static String scheduleBestHourReminder(
            @NonNull Context context,
            int targetHour,
            @NonNull String activityVerb,
            @NonNull String locationName,
            int score
    ) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime targetTime = now.withHour(Math.max(0, Math.min(23, targetHour)))
                .withMinute(0)
                .withSecond(0)
                .withNano(0)
                .minusMinutes(15);

        if (!targetTime.isAfter(now)) {
            targetTime = targetTime.plusDays(1);
        }

        long delaySeconds = Math.max(5L, Duration.between(now, targetTime).getSeconds());

        String formattedTarget = String.format(Locale.US, "%02d.00", targetHour);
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

        return formattedReminder;
    }
}
