package com.hirup.app.data.local.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

@Entity(tableName = "app_notifications")
public class AppNotificationEntity {

    @PrimaryKey(autoGenerate = true)
    public long id;

    @NonNull
    public String title = "";

    @NonNull
    public String message = "";

    @NonNull
    public String type = "INFO"; // REMINDER, MORNING_SUMMARY, BAD_AIR, INFO

    public long timestampMillis;

    public boolean isRead;

    public AppNotificationEntity() {
    }

    @Ignore
    public AppNotificationEntity(
            @NonNull String title,
            @NonNull String message,
            @NonNull String type,
            long timestampMillis,
            boolean isRead
    ) {
        this.title = title;
        this.message = message;
        this.type = type;
        this.timestampMillis = timestampMillis;
        this.isRead = isRead;
    }
}
