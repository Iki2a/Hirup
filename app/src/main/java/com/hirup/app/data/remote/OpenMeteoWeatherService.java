package com.hirup.app.data.remote;

import com.hirup.app.data.remote.dto.WeatherForecastResponse;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

public interface OpenMeteoWeatherService {

    @GET("v1/forecast")
    Call<WeatherForecastResponse> getWeatherForecast(
            @Query("latitude") double latitude,
            @Query("longitude") double longitude,
            @Query("hourly") String hourly,
            @Query("timezone") String timezone,
            @Query("past_days") int pastDays,
            @Query("forecast_days") int forecastDays
    );
}
