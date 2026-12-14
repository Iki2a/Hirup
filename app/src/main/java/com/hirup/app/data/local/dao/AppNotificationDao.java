package com.hirup.app.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.hirup.app.data.local.entity.AppNotificationEntity;

import java.util.List;

@Dao
public interface AppNotificationDao {

    @Query("SELECT * FROM app_notifications ORDER BY timestampMillis DESC LIMIT 50")
    LiveData<List<AppNotificationEntity>> observeNotifications();

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(AppNotificationEntity notification);

    @Query("UPDATE app_notifications SET isRead = 1 WHERE id = :notificationId")
    void markRead(long notificationId);

    @Query("UPDATE app_notifications SET isRead = 1")
    void markAllRead();

    @Query("DELETE FROM app_notifications WHERE isRead = 1")
    void deleteRead();
}
