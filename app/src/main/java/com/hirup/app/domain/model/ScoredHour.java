package com.hirup.app.domain.model;

import androidx.annotation.NonNull;

import java.util.Locale;

public class ScoredHour {

    public final String date;
    public final int hour;
    public final int totalScore;
    public final ScoreLevel level;

    public final int airSubScore;
    public final int heatSubScore;
    public final int rainSubScore;
    public final int uvSubScore;

    public final int usAqi;
    public final double pm25;
    public final double uvIndex;
    public final double apparentTemp;
    public final int humidity;
    public final int precipProb;
    public final double precipMm;

    public final String worstFactorName;
    public final String heroInsight;
    public final String shortSummary;
    public final String factorExplanation;
    public final String uvLabel;
    public final String uvAdvice;

    public ScoredHour(
            String date,
            int hour,
            int totalScore,
            ScoreLevel level,
            int airSubScore,
            int heatSubScore,
            int rainSubScore,
            int uvSubScore,
            int usAqi,
            double pm25,
            double uvIndex,
            double apparentTemp,
            int humidity,
            int precipProb,
            double precipMm,
            String worstFactorName,
            String heroInsight,
            String shortSummary,
            String factorExplanation,
            String uvLabel,
            String uvAdvice
    ) {
        this.date = date;
        this.hour = hour;
        this.totalScore = totalScore;
        this.level = level;
        this.airSubScore = airSubScore;
        this.heatSubScore = heatSubScore;
        this.rainSubScore = rainSubScore;
        this.uvSubScore = uvSubScore;
        this.usAqi = usAqi;
        this.pm25 = pm25;
        this.uvIndex = uvIndex;
        this.apparentTemp = apparentTemp;
        this.humidity = humidity;
        this.precipProb = precipProb;
        this.precipMm = precipMm;
        this.worstFactorName = worstFactorName;
        this.heroInsight = heroInsight;
        this.shortSummary = shortSummary;
        this.factorExplanation = factorExplanation;
        this.uvLabel = uvLabel;
        this.uvAdvice = uvAdvice;
    }

    @NonNull
    public String formattedHour() {
        return String.format(Locale.US, "%02d.00", hour);
    }

    @NonNull
    public String formattedHourShort() {
        return String.format(Locale.US, "%02d", hour);
    }

    @NonNull
    public String formattedReminderTime() {
        int reminderTotalMin = hour * 60 - 15;
        if (reminderTotalMin < 0) reminderTotalMin += 24 * 60;
        int rh = reminderTotalMin / 60;
        int rm = reminderTotalMin % 60;
        return String.format(Locale.US, "%02d.%02d", rh, rm);
    }
}
