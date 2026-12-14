package com.hirup.app.data.remote.dto;

import androidx.annotation.NonNull;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public class GeocodingResponse {

    @SerializedName("results")
    public List<GeocodingResult> results;

    public static class GeocodingResult {
        @SerializedName("id")
        public long id;

        @SerializedName("name")
        public String name;

        @SerializedName("latitude")
        public double latitude;

        @SerializedName("longitude")
        public double longitude;

        @SerializedName("admin1")
        public String admin1;

        @SerializedName("admin2")
        public String admin2;

        @SerializedName("country")
        public String country;

        @NonNull
        public String buildSubtitle() {
            StringBuilder sb = new StringBuilder();
            if (admin1 != null && !admin1.isEmpty()) {
                sb.append(admin1);
            }
            if (country != null && !country.isEmpty()) {
                if (sb.length() > 0) sb.append(", ");
                sb.append(country);
            }
            return sb.length() > 0 ? sb.toString() : "Lokasi tersimpan";
        }
    }
}
