package com.hirup.app.domain.model;

public class HabitInsight {

    public final String title;
    public final String body;
    public final int recommendedHour;
    public final String ctaLabel;

    public HabitInsight(String title, String body, int recommendedHour, String ctaLabel) {
        this.title = title;
        this.body = body;
        this.recommendedHour = recommendedHour;
        this.ctaLabel = ctaLabel;
    }
}
