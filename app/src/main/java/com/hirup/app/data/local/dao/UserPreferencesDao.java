package com.hirup.app.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.hirup.app.data.local.entity.UserPreferencesEntity;

@Dao
public interface UserPreferencesDao {

    @Query("SELECT * FROM user_preferences WHERE id = 1 LIMIT 1")
    LiveData<UserPreferencesEntity> observePreferences();

    @Query("SELECT * FROM user_preferences WHERE id = 1 LIMIT 1")
    UserPreferencesEntity getPreferencesSync();

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void upsert(UserPreferencesEntity preferences);
}
