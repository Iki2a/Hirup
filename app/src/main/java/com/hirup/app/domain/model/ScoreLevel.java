package com.hirup.app.domain.model;

import androidx.annotation.NonNull;

public enum ScoreLevel {
    GREAT("Sangat enak"),
    GOOD("Oke"),
    FAIR("Kurang");

    private final String label;

    ScoreLevel(String label) {
        this.label = label;
    }

    @NonNull
    public String getLabel() {
        return label;
    }

    @NonNull
    public static ScoreLevel fromScore(int score) {
        if (score >= 80) return GREAT;
        if (score >= 60) return GOOD;
        return FAIR;
    }
}
