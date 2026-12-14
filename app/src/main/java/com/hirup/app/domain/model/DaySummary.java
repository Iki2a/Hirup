package com.hirup.app.domain.model;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.Collections;
import java.util.List;

public class DaySummary {

    public final String date;
    public final List<ScoredHour> hours;
    public final ScoredHour bestHour;
    @Nullable
    public final ScoredHour upcomingBestHour;
    public final ScoredHour currentHour;
    @NonNull
    public final List<TimeSlotRecommendation> sessionAlternatives;

    public DaySummary(
            String date,
            List<ScoredHour> hours,
            ScoredHour bestHour,
            @Nullable ScoredHour upcomingBestHour,
            ScoredHour currentHour,
            @NonNull List<TimeSlotRecommendation> sessionAlternatives
    ) {
        this.date = date;
        this.hours = hours;
        this.bestHour = bestHour;
        this.upcomingBestHour = upcomingBestHour;
        this.currentHour = currentHour;
        this.sessionAlternatives = sessionAlternatives;
    }

    public DaySummary(String date, List<ScoredHour> hours, ScoredHour bestHour, ScoredHour currentHour) {
        this(date, hours, bestHour, bestHour, currentHour, Collections.emptyList());
    }

    @Nullable
    public ScoredHour getRecommendedHour() {
        return upcomingBestHour != null ? upcomingBestHour : bestHour;
    }

    public boolean isAllHoursPassed() {
        return upcomingBestHour == null;
    }
}
