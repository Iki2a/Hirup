package com.hirup.app.worker;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.hirup.app.data.local.entity.HourlyForecastEntity;
import com.hirup.app.data.local.entity.SavedLocationEntity;
import com.hirup.app.data.local.entity.UserPreferencesEntity;
import com.hirup.app.data.repository.HirupRepository;
import com.hirup.app.domain.SportScoreCalculator;
import com.hirup.app.domain.model.ActivityType;
import com.hirup.app.domain.model.ScoredHour;
import com.hirup.app.notification.NotificationHelper;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MorningSummaryWorker extends Worker {

    public MorningSummaryWorker(@NonNull Context context, @NonNull WorkerParameters workerParams) {
        super(context, workerParams);
    }

    @NonNull
    @Override
    public Result doWork() {
        Context context = getApplicationContext();
        HirupRepository repository = new HirupRepository(context);
        repository.ensureSeedDataSync();

        UserPreferencesEntity prefs = repository.getPreferencesSync();
        if (!prefs.morningSummaryEnabled) {
            return Result.success();
        }

        SavedLocationEntity primary = repository.getPrimaryLocationSync();
        if (primary == null) {
            return Result.success();
        }

        repository.fetchAndCacheForecastSync(primary);

        String today = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE);
        List<HourlyForecastEntity> all = repository.getCachedForecastsSync(primary.id);
        List<HourlyForecastEntity> todayForecasts = new ArrayList<>();
        for (HourlyForecastEntity f : all) {
            if (today.equals(f.date)) {
                todayForecasts.add(f);
            }
        }

        if (todayForecasts.isEmpty()) {
            return Result.success();
        }

        List<ScoredHour> scored = SportScoreCalculator.scoreDayFiltered(todayForecasts, prefs);
        ScoredHour best = SportScoreCalculator.findBestHour(scored);
        if (best != null) {
            ActivityType activity = ActivityType.fromCode(prefs.primaryActivity);
            String msg = String.format(
                    Locale.US,
                    "Pagi! Hari ini paling enak %s jam %s (skor %d) di %s.",
                    activity.getVerb(),
                    best.formattedHour(),
                    best.totalScore,
                    primary.name
            );
            NotificationHelper.sendNotification(
                    context,
                    NotificationHelper.CHANNEL_MORNING,
                    1001,
                    "Ringkasan Pagi Hirup",
                    msg,
                    "MORNING_SUMMARY"
            );
        }

        return Result.success();
    }
}
