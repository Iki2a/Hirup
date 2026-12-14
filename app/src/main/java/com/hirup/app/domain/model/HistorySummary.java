package com.hirup.app.domain.model;

import com.hirup.app.data.local.entity.WorkoutSessionEntity;

import java.util.List;

public class HistorySummary {

    public final int totalSessions;
    public final int averageScore;
    public final int healthySessions;
    public final int healthyStreak;
    public final String streakSubtitle;
    public final List<DailyChartBar> weeklyBars;
    public final HabitInsight habitInsight;
    public final List<WorkoutSessionEntity> filteredSessions;

    public HistorySummary(
            int totalSessions,
            int averageScore,
            int healthySessions,
            int healthyStreak,
            String streakSubtitle,
            List<DailyChartBar> weeklyBars,
            HabitInsight habitInsight,
            List<WorkoutSessionEntity> filteredSessions
    ) {
        this.totalSessions = totalSessions;
        this.averageScore = averageScore;
        this.healthySessions = healthySessions;
        this.healthyStreak = healthyStreak;
        this.streakSubtitle = streakSubtitle;
        this.weeklyBars = weeklyBars;
        this.habitInsight = habitInsight;
        this.filteredSessions = filteredSessions;
    }
}
