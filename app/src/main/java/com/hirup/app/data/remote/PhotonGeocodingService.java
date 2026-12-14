package com.hirup.app.data.remote;

import com.hirup.app.data.remote.dto.PhotonResponse;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

public interface PhotonGeocodingService {

    @GET("api/")
    Call<PhotonResponse> searchPlaces(
            @Query("q") String query,
            @Query("limit") int limit,
            @Query("lat") Double lat,
            @Query("lon") Double lon
    );
}
