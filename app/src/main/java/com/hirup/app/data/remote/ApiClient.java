package com.hirup.app.data.remote;

import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public final class ApiClient {

    private static final String AIR_QUALITY_BASE_URL = "https://air-quality-api.open-meteo.com/";
    private static final String WEATHER_BASE_URL = "https://api.open-meteo.com/";
    private static final String GEOCODING_BASE_URL = "https://geocoding-api.open-meteo.com/";
    private static final String PHOTON_BASE_URL = "https://photon.komoot.io/";

    private static volatile OpenMeteoAirQualityService airQualityService;
    private static volatile OpenMeteoWeatherService weatherService;
    private static volatile OpenMeteoGeocodingService geocodingService;
    private static volatile PhotonGeocodingService photonGeocodingService;
    private static volatile OkHttpClient okHttpClient;

    private ApiClient() {
    }

    private static OkHttpClient getHttpClient() {
        if (okHttpClient == null) {
            synchronized (ApiClient.class) {
                if (okHttpClient == null) {
                    HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
                    logging.setLevel(HttpLoggingInterceptor.Level.BASIC);
                    okHttpClient = new OkHttpClient.Builder()
                            .connectTimeout(15, TimeUnit.SECONDS)
                            .readTimeout(20, TimeUnit.SECONDS)
                            .writeTimeout(15, TimeUnit.SECONDS)
                            .retryOnConnectionFailure(true)
                            .addInterceptor(chain -> chain.proceed(
                                    chain.request().newBuilder()
                                            .header("User-Agent", "Hirup-Android/1.0")
                                            .build()
                            ))
                            .addInterceptor(logging)
                            .build();
                }
            }
        }
        return okHttpClient;
    }

    public static OpenMeteoAirQualityService getAirQualityService() {
        if (airQualityService == null) {
            synchronized (ApiClient.class) {
                if (airQualityService == null) {
                    airQualityService = new Retrofit.Builder()
                            .baseUrl(AIR_QUALITY_BASE_URL)
                            .client(getHttpClient())
                            .addConverterFactory(GsonConverterFactory.create())
                            .build()
                            .create(OpenMeteoAirQualityService.class);
                }
            }
        }
        return airQualityService;
    }

    public static OpenMeteoWeatherService getWeatherService() {
        if (weatherService == null) {
            synchronized (ApiClient.class) {
                if (weatherService == null) {
                    weatherService = new Retrofit.Builder()
                            .baseUrl(WEATHER_BASE_URL)
                            .client(getHttpClient())
                            .addConverterFactory(GsonConverterFactory.create())
                            .build()
                            .create(OpenMeteoWeatherService.class);
                }
            }
        }
        return weatherService;
    }

    public static OpenMeteoGeocodingService getGeocodingService() {
        if (geocodingService == null) {
            synchronized (ApiClient.class) {
                if (geocodingService == null) {
                    geocodingService = new Retrofit.Builder()
                            .baseUrl(GEOCODING_BASE_URL)
                            .client(getHttpClient())
                            .addConverterFactory(GsonConverterFactory.create())
                            .build()
                            .create(OpenMeteoGeocodingService.class);
                }
            }
        }
        return geocodingService;
    }

    public static PhotonGeocodingService getPhotonGeocodingService() {
        if (photonGeocodingService == null) {
            synchronized (ApiClient.class) {
                if (photonGeocodingService == null) {
                    photonGeocodingService = new Retrofit.Builder()
                            .baseUrl(PHOTON_BASE_URL)
                            .client(getHttpClient())
                            .addConverterFactory(GsonConverterFactory.create())
                            .build()
                            .create(PhotonGeocodingService.class);
                }
            }
        }
        return photonGeocodingService;
    }
}
