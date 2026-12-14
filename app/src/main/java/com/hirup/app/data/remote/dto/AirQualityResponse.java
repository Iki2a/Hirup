package com.hirup.app.data.remote.dto;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public class AirQualityResponse {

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

        @SerializedName("pm2_5")
        public List<Double> pm25;

        @SerializedName("us_aqi")
        public List<Double> usAqi;

        @SerializedName("uv_index")
        public List<Double> uvIndex;
    }
}
