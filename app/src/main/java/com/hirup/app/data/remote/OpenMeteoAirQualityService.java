package com.hirup.app.data.remote;

import com.hirup.app.data.remote.dto.AirQualityResponse;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

public interface OpenMeteoAirQualityService {

    @GET("v1/air-quality")
    Call<AirQualityResponse> getAirQuality(
            @Query("latitude") double latitude,
            @Query("longitude") double longitude,
            @Query("hourly") String hourly,
            @Query("timezone") String timezone,
            @Query("past_days") int pastDays,
            @Query("forecast_days") int forecastDays
    );
}
