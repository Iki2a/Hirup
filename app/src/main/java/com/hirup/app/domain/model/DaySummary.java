package com.hirup.app.domain.model;

import java.util.List;

public class DaySummary {

    public final String date;
    public final List<ScoredHour> hours;
    public final ScoredHour bestHour;
    public final ScoredHour currentHour;

    public DaySummary(String date, List<ScoredHour> hours, ScoredHour bestHour, ScoredHour currentHour) {
        this.date = date;
        this.hours = hours;
        this.bestHour = bestHour;
        this.currentHour = currentHour;
    }
}
