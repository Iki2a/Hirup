package com.hirup.app.data.local.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

@Entity(tableName = "hourly_forecasts")
public class HourlyForecastEntity {

    @PrimaryKey
    @NonNull
    public String id = "";

    public long locationId;

    @NonNull
    public String date = "";

    public int hour;

    public int usAqi;

    public double pm25;

    public double uvIndex;

    public double apparentTemp;

    public int humidity;

    public int precipProb;

    public double precipMm;

    public long fetchedAtMillis;

    public HourlyForecastEntity() {
    }

    @Ignore
    public HourlyForecastEntity(
            @NonNull String id,
            long locationId,
            @NonNull String date,
            int hour,
            int usAqi,
            double pm25,
            double uvIndex,
            double apparentTemp,
            int humidity,
            int precipProb,
            double precipMm,
            long fetchedAtMillis
    ) {
        this.id = id;
        this.locationId = locationId;
        this.date = date;
        this.hour = hour;
        this.usAqi = usAqi;
        this.pm25 = pm25;
        this.uvIndex = uvIndex;
        this.apparentTemp = apparentTemp;
        this.humidity = humidity;
        this.precipProb = precipProb;
        this.precipMm = precipMm;
        this.fetchedAtMillis = fetchedAtMillis;
    }
}
