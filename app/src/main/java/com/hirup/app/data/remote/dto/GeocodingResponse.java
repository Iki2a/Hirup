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
            appendUniquePart(sb, admin2);
            appendUniquePart(sb, admin1);
            if (sb.length() == 0 || (admin2 == null || admin2.isEmpty())) {
                appendUniquePart(sb, country);
            }
            return sb.length() > 0 ? sb.toString() : "Lokasi tersimpan";
        }

        private void appendUniquePart(StringBuilder sb, String part) {
            if (part == null) return;
            String clean = part.trim();
            if (clean.isEmpty()) return;
            if (name != null && clean.equalsIgnoreCase(name.trim())) return;
            if (sb.toString().toLowerCase().contains(clean.toLowerCase())) return;
            if (sb.length() > 0) sb.append(", ");
            sb.append(clean);
        }
    }
}
