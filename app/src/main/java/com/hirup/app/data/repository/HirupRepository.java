package com.hirup.app.data.repository;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;

import com.hirup.app.data.local.HirupDatabase;
import com.hirup.app.data.local.dao.AppNotificationDao;
import com.hirup.app.data.local.dao.HourlyForecastDao;
import com.hirup.app.data.local.dao.SavedLocationDao;
import com.hirup.app.data.local.dao.UserPreferencesDao;
import com.hirup.app.data.local.dao.WorkoutSessionDao;
import com.hirup.app.data.local.entity.AppNotificationEntity;
import com.hirup.app.data.local.entity.HourlyForecastEntity;
import com.hirup.app.data.local.entity.SavedLocationEntity;
import com.hirup.app.data.local.entity.UserPreferencesEntity;
import com.hirup.app.data.local.entity.WorkoutSessionEntity;
import com.hirup.app.data.remote.ApiClient;
import com.hirup.app.data.remote.OpenMeteoAirQualityService;
import com.hirup.app.data.remote.OpenMeteoGeocodingService;
import com.hirup.app.data.remote.OpenMeteoWeatherService;
import com.hirup.app.data.remote.dto.AirQualityResponse;
import com.hirup.app.data.remote.dto.GeocodingResponse;
import com.hirup.app.data.remote.dto.WeatherForecastResponse;
import com.hirup.app.domain.SportScoreCalculator;
import com.hirup.app.domain.model.ScoredHour;
import com.hirup.app.notification.NotificationHelper;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import retrofit2.Response;

public class HirupRepository {

    public static class SyncResult {
        public final boolean fromNetwork;
        public final boolean hasBadAir;
        public final int maxAqiToday;
        @Nullable
        public final String errorMessage;

        public SyncResult(boolean fromNetwork, boolean hasBadAir, int maxAqiToday, @Nullable String errorMessage) {
            this.fromNetwork = fromNetwork;
            this.hasBadAir = hasBadAir;
            this.maxAqiToday = maxAqiToday;
            this.errorMessage = errorMessage;
        }
    }

    private final Context appContext;
    private final UserPreferencesDao preferencesDao;
    private final SavedLocationDao locationDao;
    private final HourlyForecastDao forecastDao;
    private final WorkoutSessionDao sessionDao;
    private final AppNotificationDao notificationDao;

    private final OpenMeteoAirQualityService airQualityService;
    private final OpenMeteoWeatherService weatherService;
    private final OpenMeteoGeocodingService geocodingService;

    public HirupRepository(@NonNull Context context) {
        this.appContext = context.getApplicationContext();
        HirupDatabase db = HirupDatabase.getInstance(this.appContext);
        this.preferencesDao = db.userPreferencesDao();
        this.locationDao = db.savedLocationDao();
        this.forecastDao = db.hourlyForecastDao();
        this.sessionDao = db.workoutSessionDao();
        this.notificationDao = db.appNotificationDao();

        this.airQualityService = ApiClient.getAirQualityService();
        this.weatherService = ApiClient.getWeatherService();
        this.geocodingService = ApiClient.getGeocodingService();
    }

    public LiveData<UserPreferencesEntity> observePreferences() {
        return preferencesDao.observePreferences();
    }

    public LiveData<List<SavedLocationEntity>> observeLocations() {
        return locationDao.observeAllLocations();
    }

    public LiveData<List<WorkoutSessionEntity>> observeSessions() {
        return sessionDao.observeAllSessions();
    }

    public LiveData<List<AppNotificationEntity>> observeNotifications() {
        return notificationDao.observeNotifications();
    }

    public void ensureSeedDataSync() {
        UserPreferencesEntity prefs = preferencesDao.getPreferencesSync();
        if (prefs == null) {
            preferencesDao.upsert(UserPreferencesEntity.createDefault());
        }
    }

    @NonNull
    public UserPreferencesEntity getPreferencesSync() {
        UserPreferencesEntity prefs = preferencesDao.getPreferencesSync();
        if (prefs == null) {
            prefs = UserPreferencesEntity.createDefault();
            preferencesDao.upsert(prefs);
        }
        return prefs;
    }

    public void savePreferencesSync(@NonNull UserPreferencesEntity prefs) {
        prefs.id = 1;
        preferencesDao.upsert(prefs);
    }

    @Nullable
    public SavedLocationEntity getPrimaryLocationSync() {
        SavedLocationEntity primary = locationDao.getPrimaryLocationSync();
        if (primary == null) {
            List<SavedLocationEntity> all = locationDao.getAllLocationsSync();
            if (!all.isEmpty()) {
                primary = all.get(0);
                locationDao.setPrimaryLocation(primary.id);
                primary.isPrimary = true;
            }
        }
        return primary;
    }

    @NonNull
    public List<SavedLocationEntity> getAllLocationsSync() {
        return locationDao.getAllLocationsSync();
    }

    public void setPrimaryLocationSync(long locationId) {
        locationDao.setPrimaryLocation(locationId);
    }

    public long addLocationSync(@NonNull SavedLocationEntity location, boolean makePrimary) {
        long id = locationDao.insert(location);
        if (makePrimary) {
            locationDao.setPrimaryLocation(id);
        }
        return id;
    }

    public void updateOrInsertGpsLocationSync(
            @NonNull String name,
            @NonNull String subtitle,
            double latitude,
            double longitude,
            boolean makePrimary
    ) {
        SavedLocationEntity existingGps = locationDao.getCurrentGpsLocationSync();
        long targetId;
        if (existingGps != null) {
            existingGps.name = name;
            existingGps.subtitle = subtitle;
            existingGps.latitude = latitude;
            existingGps.longitude = longitude;
            locationDao.update(existingGps);
            targetId = existingGps.id;
        } else {
            SavedLocationEntity gps = new SavedLocationEntity(
                    name, subtitle, latitude, longitude, makePrimary, true
            );
            targetId = locationDao.insert(gps);
        }
        if (makePrimary) {
            locationDao.setPrimaryLocation(targetId);
        }
    }

    public void deleteLocationSync(@NonNull SavedLocationEntity location) {
        List<SavedLocationEntity> all = locationDao.getAllLocationsSync();
        if (all.size() <= 1) {
            return; // Keep at least one location
        }
        locationDao.delete(location);
        if (location.isPrimary) {
            List<SavedLocationEntity> remaining = locationDao.getAllLocationsSync();
            if (!remaining.isEmpty()) {
                locationDao.setPrimaryLocation(remaining.get(0).id);
            }
        }
    }

    @NonNull
    public List<HourlyForecastEntity> getCachedForecastsSync(long locationId) {
        return forecastDao.getForecastsForLocationSync(locationId);
    }

    @NonNull
    public SyncResult fetchAndCacheForecastSync(@NonNull SavedLocationEntity location) {
        Response<AirQualityResponse> airResp = executeWithRetry(() -> airQualityService.getAirQuality(
                location.latitude,
                location.longitude,
                "pm2_5,us_aqi,uv_index",
                "auto",
                2
        ).execute());

        Response<WeatherForecastResponse> weatherResp = executeWithRetry(() -> weatherService.getWeatherForecast(
                location.latitude,
                location.longitude,
                "apparent_temperature,relative_humidity_2m,precipitation_probability,precipitation",
                "auto",
                2
        ).execute());

        AirQualityResponse.Hourly air = (airResp != null && airResp.isSuccessful() && airResp.body() != null)
                ? airResp.body().hourly : null;
        WeatherForecastResponse.Hourly weather = (weatherResp != null && weatherResp.isSuccessful() && weatherResp.body() != null)
                ? weatherResp.body().hourly : null;

        if (air == null && weather == null) {
            return new SyncResult(false, false, 0, "Mode offline — menampilkan data terakhir tersimpan.");
        }

        // Load existing cached rows so partial network failures NEVER overwrite real data with fake defaults
        List<HourlyForecastEntity> existingList = forecastDao.getForecastsForLocationSync(location.id);
        Map<String, HourlyForecastEntity> existingByPk = new HashMap<>();
        for (HourlyForecastEntity row : existingList) {
            existingByPk.put(row.id, row);
        }

        if ((air == null || weather == null) && existingByPk.isEmpty()) {
            return new SyncResult(false, false, 0, "Sebagian data Open-Meteo belum tersedia. Ketuk untuk muat ulang.");
        }

        Map<String, Integer> airIndexByTime = new HashMap<>();
        if (air != null && air.time != null) {
            for (int i = 0; i < air.time.size(); i++) {
                airIndexByTime.put(air.time.get(i), i);
            }
        }

        Map<String, Integer> weatherIndexByTime = new HashMap<>();
        if (weather != null && weather.time != null) {
            for (int i = 0; i < weather.time.size(); i++) {
                weatherIndexByTime.put(weather.time.get(i), i);
            }
        }

        List<String> baseTimes = (air != null && air.time != null) ? air.time : weather.time;

        long nowMillis = System.currentTimeMillis();
        List<HourlyForecastEntity> entities = new ArrayList<>();
        int maxAqiToday = 0;
        String todayStr = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE);

        if (baseTimes != null) {
            for (int i = 0; i < baseTimes.size(); i++) {
                String isoTime = baseTimes.get(i);
                if (isoTime == null || isoTime.length() < 13) continue;

                String datePart = isoTime.substring(0, 10);
                int hourPart;
                try {
                    hourPart = Integer.parseInt(isoTime.substring(11, 13));
                } catch (NumberFormatException e) {
                    continue;
                }

                String pk = location.id + "_" + isoTime;
                HourlyForecastEntity prev = existingByPk.get(pk);

                Integer aIdx = airIndexByTime.get(isoTime);
                int aqi;
                double pm25;
                double uv;
                if (air != null && aIdx != null) {
                    aqi = (int) Math.round(safeGet(air.usAqi, aIdx, prev != null ? prev.usAqi : 55.0));
                    pm25 = safeGet(air.pm25, aIdx, prev != null ? prev.pm25 : 15.0);
                    uv = safeGet(air.uvIndex, aIdx, prev != null ? prev.uvIndex : 0.0);
                } else if (prev != null) {
                    aqi = prev.usAqi;
                    pm25 = prev.pm25;
                    uv = prev.uvIndex;
                } else {
                    continue; // Do not fabricate air quality numbers when API failed and no cache exists
                }

                Integer wIdx = weatherIndexByTime.get(isoTime);
                double apparentTemp;
                int humidity;
                int precipProb;
                double precipMm;
                if (weather != null && wIdx != null) {
                    apparentTemp = safeGet(weather.apparentTemperature, wIdx, prev != null ? prev.apparentTemp : 28.0);
                    humidity = (int) Math.round(safeGet(weather.relativeHumidity2m, wIdx, prev != null ? prev.humidity : 70.0));
                    precipProb = (int) Math.round(safeGet(weather.precipitationProbability, wIdx, prev != null ? prev.precipProb : 10.0));
                    precipMm = safeGet(weather.precipitation, wIdx, prev != null ? prev.precipMm : 0.0);
                } else if (prev != null) {
                    apparentTemp = prev.apparentTemp;
                    humidity = prev.humidity;
                    precipProb = prev.precipProb;
                    precipMm = prev.precipMm;
                } else {
                    continue; // Do not fabricate weather numbers when API failed and no cache exists
                }

                if (todayStr.equals(datePart) && aqi > maxAqiToday) {
                    maxAqiToday = aqi;
                }

                entities.add(new HourlyForecastEntity(
                        pk,
                        location.id,
                        datePart,
                        hourPart,
                        aqi,
                        pm25,
                        uv,
                        apparentTemp,
                        humidity,
                        precipProb,
                        precipMm,
                        nowMillis
                ));
            }
        }

        if (entities.isEmpty()) {
            return new SyncResult(false, false, 0, "Data prakiraan kosong.");
        }

        forecastDao.upsertAll(entities);
        String cutoffDate = LocalDate.now().minusDays(14).format(DateTimeFormatter.ISO_LOCAL_DATE);
        forecastDao.deleteOlderThan(location.id, cutoffDate);

        boolean hasBadAir = maxAqiToday > 150;
        UserPreferencesEntity prefs = getPreferencesSync();
        if (hasBadAir && prefs.badAirAlertEnabled) {
            NotificationHelper.sendNotification(
                    appContext,
                    NotificationHelper.CHANNEL_BAD_AIR,
                    3001,
                    "Peringatan Udara Buruk · " + location.name,
                    String.format(Locale.US, "AQI mencapai %d (>150) hari ini. Pertimbangkan olahraga di dalam ruang.", maxAqiToday),
                    "BAD_AIR"
            );
        }

        boolean fullSuccess = (air != null && weather != null);
        return new SyncResult(fullSuccess, hasBadAir, maxAqiToday, fullSuccess ? null : "Sebagian data prakiraan gagal diperbarui.");
    }

    private interface IoCall<T> {
        T call() throws IOException;
    }

    @Nullable
    private <T> T executeWithRetry(IoCall<T> action) {
        for (int attempt = 0; attempt < 3; attempt++) {
            try {
                return action.call();
            } catch (IOException e) {
                if (attempt < 2) {
                    try {
                        Thread.sleep(attempt == 0 ? 500L : 1000L);
                    } catch (InterruptedException ignored) {
                        Thread.currentThread().interrupt();
                        return null;
                    }
                }
            }
        }
        return null;
    }

    @NonNull
    public List<GeocodingResponse.GeocodingResult> searchLocationsSync(@NonNull String query) {
        String trimmed = query.trim();
        if (trimmed.length() < 2) {
            return Collections.emptyList();
        }
        try {
            Response<GeocodingResponse> resp = geocodingService.searchLocations(
                    trimmed, 10, "id", "json"
            ).execute();
            if (resp.isSuccessful() && resp.body() != null && resp.body().results != null) {
                return resp.body().results;
            }
        } catch (IOException ignored) {
        }
        return Collections.emptyList();
    }

    @NonNull
    public WorkoutSessionEntity logWorkoutSessionSync(
            @NonNull String isoDate,
            int startHour,
            int startMinute,
            int endHour,
            int endMinute,
            @NonNull String activityType,
            @NonNull SavedLocationEntity location
    ) {
        UserPreferencesEntity prefs = getPreferencesSync();
        UserPreferencesEntity evalPrefs = prefs.copy();
        evalPrefs.primaryActivity = activityType;

        int startTotal = startHour * 60 + startMinute;
        int endTotal = endHour * 60 + endMinute;
        if (endTotal <= startTotal) {
            endTotal = startTotal + 30;
            endHour = (endTotal / 60) % 24;
            endMinute = endTotal % 60;
        }
        int durationMinutes = endTotal - startTotal;

        List<HourlyForecastEntity> dayForecasts = forecastDao.getForecastsForLocationAndDateSync(location.id, isoDate);
        if (dayForecasts.isEmpty()) {
            // Fall back to latest cached forecasts for that location so score still reflects real cached weather
            List<HourlyForecastEntity> allLoc = forecastDao.getForecastsForLocationSync(location.id);
            if (!allLoc.isEmpty()) {
                String fallbackDate = allLoc.get(0).date;
                for (HourlyForecastEntity f : allLoc) {
                    if (fallbackDate.equals(f.date)) {
                        dayForecasts.add(f);
                    }
                }
            }
        }

        int sessionScore;
        int bestHourScore;

        if (!dayForecasts.isEmpty()) {
            List<ScoredHour> scoredAll = SportScoreCalculator.scoreDayFiltered(dayForecasts, evalPrefs);
            ScoredHour best = SportScoreCalculator.findBestHour(scoredAll);
            bestHourScore = best != null ? best.totalScore : 78;

            int sumScore = 0;
            int count = 0;
            for (HourlyForecastEntity f : dayForecasts) {
                if (f.hour >= startHour && f.hour <= Math.max(startHour, endHour)) {
                    sumScore += SportScoreCalculator.scoreHour(f, evalPrefs).totalScore;
                    count++;
                }
            }
            if (count > 0) {
                sessionScore = Math.round((float) sumScore / count);
            } else {
                HourlyForecastEntity nearest = findNearestHour(dayForecasts, startHour);
                sessionScore = nearest != null ? SportScoreCalculator.scoreHour(nearest, evalPrefs).totalScore : 65;
            }
        } else {
            // Offline with no cache yet: derive deterministic baseline
            bestHourScore = 78;
            sessionScore = (startHour >= 16 && startHour <= 18) ? 76 : (startHour <= 7 ? 56 : 64);
        }

        int percentageOfBest = bestHourScore > 0
                ? Math.min(100, Math.round((sessionScore * 100f) / bestHourScore))
                : 100;

        WorkoutSessionEntity entity = new WorkoutSessionEntity(
                isoDate,
                startHour,
                startMinute,
                endHour,
                endMinute,
                durationMinutes,
                activityType,
                location.name,
                sessionScore,
                bestHourScore,
                percentageOfBest
        );
        entity.id = sessionDao.insert(entity);
        return entity;
    }

    public void deleteSessionSync(@NonNull WorkoutSessionEntity session) {
        sessionDao.delete(session);
    }

    @NonNull
    public List<WorkoutSessionEntity> getAllSessionsSync() {
        return sessionDao.getAllSessionsSync();
    }

    public void logNotificationSync(@NonNull String title, @NonNull String message, @NonNull String type) {
        notificationDao.insert(new AppNotificationEntity(title, message, type, System.currentTimeMillis(), false));
    }

    public void markNotificationsReadSync() {
        notificationDao.markAllRead();
    }

    @Nullable
    private HourlyForecastEntity findNearestHour(List<HourlyForecastEntity> list, int targetHour) {
        HourlyForecastEntity best = null;
        int bestDiff = Integer.MAX_VALUE;
        for (HourlyForecastEntity f : list) {
            int diff = Math.abs(f.hour - targetHour);
            if (diff < bestDiff) {
                bestDiff = diff;
                best = f;
            }
        }
        return best;
    }

    private double safeGet(@Nullable List<Double> list, int index, double fallback) {
        if (list == null || index < 0 || index >= list.size()) return fallback;
        Double v = list.get(index);
        return v != null ? v : fallback;
    }
}
