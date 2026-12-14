package com.hirup.app.domain.model;

public class DailyChartBar {

    public final String dayLabel;      // Sen, Sel, Rab, Kam, Jum, Sab, Min
    public final String isoDate;
    public final int bestScore;        // 0..100
    public final Integer sessionScore; // null if user did not work out that day
    public final boolean isToday;
    public final boolean isForecast;

    public DailyChartBar(
            String dayLabel,
            String isoDate,
            int bestScore,
            Integer sessionScore,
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
