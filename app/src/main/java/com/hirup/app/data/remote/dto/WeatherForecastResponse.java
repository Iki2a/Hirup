package com.hirup.app.data.remote.dto;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public class WeatherForecastResponse {

    @SerializedName("latitude")
    public double latitude;

    @SerializedName("longitude")
    public double longitude;

    @SerializedName("timezone")
    public String timezone;

    @SerializedName("hourly")
    public Hourly hourly;

    public static class Hourly {
        @SerializedName("time")
        public List<String> time;

        @SerializedName("apparent_temperature")
        public List<Double> apparentTemperature;

        @SerializedName("relative_humidity_2m")
        public List<Double> relativeHumidity2m;

        @SerializedName("precipitation_probability")
        public List<Double> precipitationProbability;

        @SerializedName("precipitation")
        public List<Double> precipitation;
    }
}
