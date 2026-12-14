package com.hirup.app.data.local.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

@Entity(tableName = "workout_sessions")
public class WorkoutSessionEntity {

    @PrimaryKey(autoGenerate = true)
    public long id;

    @NonNull
    public String date = "";

    public int startHour;

    public int startMinute;

    public int endHour;

    public int endMinute;

    public int durationMinutes;

    @NonNull
    public String activityType = "JOGGING";

    @NonNull
    public String locationName = "";

    public int sessionScore;

    public int bestHourScore;

    public int percentageOfBest;

    public WorkoutSessionEntity() {
    }

    @Ignore
    public WorkoutSessionEntity(
            @NonNull String date,
            int startHour,
            int startMinute,
            int endHour,
            int endMinute,
            int durationMinutes,
            @NonNull String activityType,
            @NonNull String locationName,
            int sessionScore,
            int bestHourScore,
            int percentageOfBest
    ) {
        this.date = date;
        this.startHour = startHour;
        this.startMinute = startMinute;
        this.endHour = endHour;
        this.endMinute = endMinute;
        this.durationMinutes = durationMinutes;
        this.activityType = activityType;
        this.locationName = locationName;
        this.sessionScore = sessionScore;
        this.bestHourScore = bestHourScore;
        this.percentageOfBest = percentageOfBest;
    }
}
