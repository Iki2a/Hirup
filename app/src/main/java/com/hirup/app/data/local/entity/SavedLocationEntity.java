package com.hirup.app.data.local.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

@Entity(tableName = "saved_locations")
public class SavedLocationEntity {

    @PrimaryKey(autoGenerate = true)
    public long id;

    @NonNull
    public String name = "";

    @NonNull
    public String subtitle = "";

    public double latitude;

    public double longitude;

    public boolean isPrimary;

    public boolean isCurrentGps;

    public SavedLocationEntity() {
    }

    @Ignore
    public SavedLocationEntity(
            @NonNull String name,
            @NonNull String subtitle,
            double latitude,
            double longitude,
            boolean isPrimary,
            boolean isCurrentGps
    ) {
        this.name = name;
        this.subtitle = subtitle;
        this.latitude = latitude;
        this.longitude = longitude;
        this.isPrimary = isPrimary;
        this.isCurrentGps = isCurrentGps;
    }
}
