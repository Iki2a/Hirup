package com.hirup.app.domain.model;

import androidx.annotation.NonNull;

public class TimeSlotRecommendation {

    @NonNull
    public final String slotLabel;
    @NonNull
    public final ScoredHour bestHour;

    public TimeSlotRecommendation(@NonNull String slotLabel, @NonNull ScoredHour bestHour) {
        this.slotLabel = slotLabel;
        this.bestHour = bestHour;
    }
}
