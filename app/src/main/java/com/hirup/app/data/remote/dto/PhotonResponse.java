package com.hirup.app.data.remote.dto;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public class PhotonResponse {

    @SerializedName("features")
    public List<Feature> features;

    public static class Feature {
        @SerializedName("geometry")
        public Geometry geometry;

        @SerializedName("properties")
        public Properties properties;
    }

    public static class Geometry {
        // GeoJSON order: [longitude, latitude]
        @SerializedName("coordinates")
        public List<Double> coordinates;
    }

    public static class Properties {
        @SerializedName("osm_id")
        public long osmId;

        @SerializedName("name")
        public String name;

        @SerializedName("street")
        public String street;

        @SerializedName("district")
        public String district;

        @SerializedName("locality")
        public String locality;

        @SerializedName("city")
        public String city;

        @SerializedName("county")
        public String county;

        @SerializedName("state")
        public String state;

        @SerializedName("country")
        public String country;
    }
}
