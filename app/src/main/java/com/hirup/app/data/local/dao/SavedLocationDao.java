package com.hirup.app.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Transaction;
import androidx.room.Update;

import com.hirup.app.data.local.entity.SavedLocationEntity;

import java.util.List;

@Dao
public interface SavedLocationDao {

    @Query("SELECT * FROM saved_locations ORDER BY isPrimary DESC, id ASC")
    LiveData<List<SavedLocationEntity>> observeAllLocations();

    @Query("SELECT * FROM saved_locations ORDER BY isPrimary DESC, id ASC")
    List<SavedLocationEntity> getAllLocationsSync();

    @Query("SELECT * FROM saved_locations WHERE isPrimary = 1 LIMIT 1")
    SavedLocationEntity getPrimaryLocationSync();

    @Query("SELECT * FROM saved_locations WHERE isCurrentGps = 1 LIMIT 1")
    SavedLocationEntity getCurrentGpsLocationSync();

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(SavedLocationEntity location);

    @Update
    void update(SavedLocationEntity location);

    @Delete
    void delete(SavedLocationEntity location);

    @Query("UPDATE saved_locations SET isPrimary = 0")
    void clearAllPrimary();

    @Query("UPDATE saved_locations SET isPrimary = 1 WHERE id = :locationId")
    void markPrimary(long locationId);

    @Transaction
    default void setPrimaryLocation(long locationId) {
        clearAllPrimary();
        markPrimary(locationId);
    }

    @Query("SELECT COUNT(*) FROM saved_locations")
    int countSync();
}
