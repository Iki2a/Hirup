package com.hirup.app.domain.model;

import androidx.annotation.Nullable;

public class DailyChartBar {

    public final String dayLabel;      // Sen, Sel, Rab, Kam, Jum, Sab, Min
    public final String isoDate;
    @Nullable
    public final Integer bestScore;    // 0..100, or null when no real data/forecast exists
    @Nullable
    public final Integer sessionScore; // null if user did not work out that day
    public final boolean isToday;
    public final boolean isForecast;

    public DailyChartBar(
            String dayLabel,
            String isoDate,
            @Nullable Integer bestScore,
            @Nullable Integer sessionScore,
            boolean isToday,
            boolean isForecast
    ) {
        this.dayLabel = dayLabel;
        this.isoDate = isoDate;
        this.bestScore = bestScore;
        this.sessionScore = sessionScore;
        this.isToday = isToday;
        this.isForecast = isForecast;
    }
}
