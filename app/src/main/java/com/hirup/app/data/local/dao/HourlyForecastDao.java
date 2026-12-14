package com.hirup.app.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.hirup.app.data.local.entity.HourlyForecastEntity;

import java.util.List;

@Dao
public interface HourlyForecastDao {

    @Query("SELECT * FROM hourly_forecasts WHERE locationId = :locationId ORDER BY date ASC, hour ASC")
    LiveData<List<HourlyForecastEntity>> observeForecastsForLocation(long locationId);

    @Query("SELECT * FROM hourly_forecasts WHERE locationId = :locationId ORDER BY date ASC, hour ASC")
    List<HourlyForecastEntity> getForecastsForLocationSync(long locationId);

    @Query("SELECT * FROM hourly_forecasts WHERE locationId = :locationId AND date = :date ORDER BY hour ASC")
    List<HourlyForecastEntity> getForecastsForLocationAndDateSync(long locationId, String date);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void upsertAll(List<HourlyForecastEntity> forecasts);

    @Query("DELETE FROM hourly_forecasts WHERE locationId = :locationId AND date < :cutoffDate")
    void deleteOlderThan(long locationId, String cutoffDate);
}
