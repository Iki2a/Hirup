package com.hirup.app.data.local.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "user_preferences")
public class UserPreferencesEntity {

    @PrimaryKey
    public int id = 1;

    @NonNull
    public String userName = "Raka Pratama";

    @NonNull
    public String primaryActivity = "JOGGING";

    public boolean sensitiveMode = false;

    public int activeStartHour = 5;

    public int activeEndHour = 21;

    public boolean daylightOnly = false;

    public boolean morningSummaryEnabled = true;

    public boolean badAirAlertEnabled = true;

    public boolean tropicalClimateMode = false;

    public boolean onboardingCompleted = false;

    public UserPreferencesEntity() {
    }

    public static UserPreferencesEntity createDefault() {
        UserPreferencesEntity prefs = new UserPreferencesEntity();
        prefs.id = 1;
        prefs.userName = "Raka Pratama";
        prefs.primaryActivity = "JOGGING";
        prefs.sensitiveMode = false;
        prefs.activeStartHour = 5;
        prefs.activeEndHour = 21;
        prefs.daylightOnly = false;
        prefs.morningSummaryEnabled = true;
        prefs.badAirAlertEnabled = true;
        prefs.tropicalClimateMode = false;
        prefs.onboardingCompleted = false;
        return prefs;
    }

    public UserPreferencesEntity copy() {
        UserPreferencesEntity c = new UserPreferencesEntity();
        c.id = this.id;
        c.userName = this.userName;
        c.primaryActivity = this.primaryActivity;
        c.sensitiveMode = this.sensitiveMode;
        c.activeStartHour = this.activeStartHour;
        c.activeEndHour = this.activeEndHour;
        c.daylightOnly = this.daylightOnly;
        c.morningSummaryEnabled = this.morningSummaryEnabled;
        c.badAirAlertEnabled = this.badAirAlertEnabled;
        c.tropicalClimateMode = this.tropicalClimateMode;
        c.onboardingCompleted = this.onboardingCompleted;
        return c;
    }

    @NonNull
    public String getInitials() {
        String trimmed = userName.trim();
        if (trimmed.isEmpty()) {
            return "HP";
        }
        String[] parts = trimmed.split("\\s+");
        if (parts.length == 1) {
            return parts[0].substring(0, Math.min(2, parts[0].length())).toUpperCase();
        }
        return ("" + parts[0].charAt(0) + parts[parts.length - 1].charAt(0)).toUpperCase();
    }

    @NonNull
    public String getFirstName() {
        String trimmed = userName.trim();
        if (trimmed.isEmpty()) {
            return "Teman";
        }
        String[] parts = trimmed.split("\\s+");
        return parts[0];
    }
}
