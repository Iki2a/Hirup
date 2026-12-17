package com.hirup.app.data.repository;

import android.content.Context;
import android.content.SharedPreferences;
import android.location.Address;
import android.location.Geocoder;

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
import com.hirup.app.data.remote.PhotonGeocodingService;
import com.hirup.app.data.remote.dto.AirQualityResponse;
import com.hirup.app.data.remote.dto.GeocodingResponse;
import com.hirup.app.data.remote.dto.PhotonResponse;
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

    private static final String PREFS_BAD_AIR_COOLDOWN = "hirup_bad_air_cooldown";

    private final Context appContext;
    private final UserPreferencesDao preferencesDao;
    private final SavedLocationDao locationDao;
    private final HourlyForecastDao forecastDao;
    private final WorkoutSessionDao sessionDao;
    private final AppNotificationDao notificationDao;

    private final OpenMeteoAirQualityService airQualityService;
    private final OpenMeteoWeatherService weatherService;
    private final OpenMeteoGeocodingService geocodingService;
    private final PhotonGeocodingService photonGeocodingService;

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
        this.photonGeocodingService = ApiClient.getPhotonGeocodingService();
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
                2,
                7
        ).execute());

        Response<WeatherForecastResponse> weatherResp = executeWithRetry(() -> weatherService.getWeatherForecast(
                location.latitude,
                location.longitude,
                "apparent_temperature,relative_humidity_2m,precipitation_probability,precipitation",
                "auto",
                2,
                7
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
                Double rawAqi = getNullable(air != null ? air.usAqi : null, aIdx);
                Double rawPm25 = getNullable(air != null ? air.pm25 : null, aIdx);
                Double rawUv = getNullable(air != null ? air.uvIndex : null, aIdx);
                int aqi;
                double pm25;
                double uv;
                if (rawAqi != null && rawPm25 != null) {
                    aqi = (int) Math.round(rawAqi);
                    pm25 = rawPm25;
                    uv = rawUv != null ? rawUv : (prev != null ? prev.uvIndex : 0.0);
                } else if (prev != null) {
                    aqi = prev.usAqi;
                    pm25 = prev.pm25;
                    uv = prev.uvIndex;
                } else {
                    continue; // Do not fabricate air quality numbers when API lacks data or failed
                }

                Integer wIdx = weatherIndexByTime.get(isoTime);
                Double rawTemp = getNullable(weather != null ? weather.apparentTemperature : null, wIdx);
                Double rawHum = getNullable(weather != null ? weather.relativeHumidity2m : null, wIdx);
                Double rawPrecipProb = getNullable(weather != null ? weather.precipitationProbability : null, wIdx);
                Double rawPrecipMm = getNullable(weather != null ? weather.precipitation : null, wIdx);
                double apparentTemp;
                int humidity;
                int precipProb;
                double precipMm;
                if (rawTemp != null && rawHum != null) {
                    apparentTemp = rawTemp;
                    humidity = (int) Math.round(rawHum);
                    precipProb = (int) Math.round(rawPrecipProb != null ? rawPrecipProb : (prev != null ? prev.precipProb : 0.0));
                    precipMm = rawPrecipMm != null ? rawPrecipMm : (prev != null ? prev.precipMm : 0.0);
                } else if (prev != null) {
                    apparentTemp = prev.apparentTemp;
                    humidity = prev.humidity;
                    precipProb = prev.precipProb;
                    precipMm = prev.precipMm;
                } else {
                    continue; // Do not fabricate weather numbers when API lacks data or failed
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
        if (hasBadAir && prefs.badAirAlertEnabled && claimDailyBadAirAlertSlot(location.id, todayStr)) {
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

    /**
     * Ensures bad air alert fires at most once per calendar day per location,
     * preventing repeated notifications on app relaunch or manual refresh.
     */
    private synchronized boolean claimDailyBadAirAlertSlot(long locationId, @NonNull String todayStr) {
        SharedPreferences sp = appContext.getSharedPreferences(PREFS_BAD_AIR_COOLDOWN, Context.MODE_PRIVATE);
        String key = "last_alert_date_" + locationId;
        String lastDate = sp.getString(key, null);
        if (todayStr.equals(lastDate)) {
            return false;
        }
        sp.edit().putString(key, todayStr).apply();
        return true;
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
        return searchLocationsSync(query, null, null);
    }

    /**
     * Hybrid POI + Area search:
     * 1. Photon (OpenStreetMap POI search — finds universities, stadiums, parks, buildings, areas)
     * 2. Android Geocoder (Google Play Services POI fallback on real devices)
     * 3. Open-Meteo Geocoding (city & district coverage)
     */
    @NonNull
    public List<GeocodingResponse.GeocodingResult> searchLocationsSync(
            @NonNull String query,
            @Nullable Double biasLat,
            @Nullable Double biasLon
    ) {
        String trimmed = query.trim();
        if (trimmed.length() < 2) {
            return Collections.emptyList();
        }

        // Default bias to Jakarta so Indonesian landmarks rank near the top when GPS isn't set yet
        double lat = (biasLat != null) ? biasLat : -6.2088;
        double lon = (biasLon != null) ? biasLon : 106.8456;

        List<GeocodingResponse.GeocodingResult> merged = new ArrayList<>();
        long[] nextId = {1L};

        // Expand well-known Indonesian landmark acronyms so searches like "GBK" find Stadion Utama GBK
        String expandedAlias = resolveLandmarkAlias(trimmed);
        if (expandedAlias != null) {
            appendUniqueResults(merged, queryPhotonSync(expandedAlias, 6, lat, lon), nextId, 10);
        }

        // Primary POI & place search via Photon
        appendUniqueResults(merged, queryPhotonSync(trimmed, 8, lat, lon), nextId, 10);

        // Secondary Google Play Services Geocoder POI lookup when Photon results are sparse
        if (merged.size() < 5) {
            String geoQuery = expandedAlias != null ? expandedAlias : trimmed;
            appendUniqueResults(merged, queryAndroidGeocoderSync(geoQuery, 5), nextId, 10);
        }

        // City / district enrichment via Open-Meteo Geocoding
        if (merged.size() < 8) {
            appendUniqueResults(merged, queryOpenMeteoGeocodingSync(trimmed, 6), nextId, 10);
        }

        return merged;
    }

    @Nullable
    private String resolveLandmarkAlias(@NonNull String query) {
        String key = query.toLowerCase(Locale.US).replaceAll("\\s+", " ").trim();
        switch (key) {
            case "gbk":
                return "Gelora Bung Karno";
            case "binus":
                return "Binus University";
            case "ui":
                return "Universitas Indonesia";
            case "itb":
                return "Institut Teknologi Bandung";
            case "ugm":
                return "Universitas Gadjah Mada";
            case "monas":
                return "Monumen Nasional Jakarta";
            case "scbd":
                return "Sudirman Central Business District Jakarta";
            case "cfd":
                return "Bundaran HI Jakarta";
            default:
                return null;
        }
    }

    @NonNull
    private List<GeocodingResponse.GeocodingResult> queryPhotonSync(
            @NonNull String query,
            int limit,
            double lat,
            double lon
    ) {
        List<GeocodingResponse.GeocodingResult> out = new ArrayList<>();
        try {
            Response<PhotonResponse> resp = photonGeocodingService.searchPlaces(query, limit, lat, lon).execute();
            if (resp.isSuccessful() && resp.body() != null && resp.body().features != null) {
                for (PhotonResponse.Feature f : resp.body().features) {
                    if (f == null || f.geometry == null || f.geometry.coordinates == null
                            || f.geometry.coordinates.size() < 2 || f.properties == null) {
                        continue;
                    }
                    PhotonResponse.Properties p = f.properties;
                    String displayName = firstNonEmpty(p.name, p.street, p.district, p.city);
                    if (displayName == null) continue;

                    GeocodingResponse.GeocodingResult item = new GeocodingResponse.GeocodingResult();
                    item.id = p.osmId > 0 ? p.osmId : 0L;
                    item.name = displayName;
                    item.longitude = f.geometry.coordinates.get(0);
                    item.latitude = f.geometry.coordinates.get(1);
                    item.admin2 = firstNonEmpty(p.district, p.locality, p.street);
                    item.admin1 = firstNonEmpty(p.city, p.county, p.state);
                    item.country = p.country;
                    out.add(item);
                }
            }
        } catch (IOException ignored) {
        }
        return out;
    }

    @SuppressWarnings("deprecation")
    @NonNull
    private List<GeocodingResponse.GeocodingResult> queryAndroidGeocoderSync(@NonNull String query, int limit) {
        List<GeocodingResponse.GeocodingResult> out = new ArrayList<>();
        if (!Geocoder.isPresent()) {
            return out;
        }
        try {
            Geocoder geocoder = new Geocoder(appContext, new Locale("id", "ID"));
            List<Address> addresses = geocoder.getFromLocationName(query, limit);
            if (addresses != null) {
                for (Address addr : addresses) {
                    if (addr == null) continue;
                    String displayName = firstNonEmpty(
                            addr.getFeatureName(),
                            addr.getSubLocality(),
                            addr.getLocality()
                    );
                    if (displayName == null) continue;
                    // Skip bare street house numbers as primary name
                    if (displayName.matches("^\\d+[A-Za-z]?$")) {
                        displayName = firstNonEmpty(addr.getThoroughfare(), addr.getSubLocality(), addr.getLocality());
                        if (displayName == null) continue;
                    }
                    GeocodingResponse.GeocodingResult item = new GeocodingResponse.GeocodingResult();
                    item.name = displayName;
                    item.latitude = addr.getLatitude();
                    item.longitude = addr.getLongitude();
                    item.admin2 = firstNonEmpty(addr.getSubLocality(), addr.getThoroughfare());
                    item.admin1 = firstNonEmpty(addr.getSubAdminArea(), addr.getLocality(), addr.getAdminArea());
                    item.country = addr.getCountryName();
                    out.add(item);
                }
            }
        } catch (Exception ignored) {
        }
        return out;
    }

    @NonNull
    private List<GeocodingResponse.GeocodingResult> queryOpenMeteoGeocodingSync(@NonNull String query, int limit) {
        try {
            Response<GeocodingResponse> resp = geocodingService.searchLocations(
                    query, limit, "id", "json"
            ).execute();
            if (resp.isSuccessful() && resp.body() != null && resp.body().results != null) {
                return resp.body().results;
            }
        } catch (IOException ignored) {
        }
        return Collections.emptyList();
    }

    private void appendUniqueResults(
            @NonNull List<GeocodingResponse.GeocodingResult> target,
            @NonNull List<GeocodingResponse.GeocodingResult> incoming,
            @NonNull long[] nextId,
            int maxSize
    ) {
        for (GeocodingResponse.GeocodingResult candidate : incoming) {
            if (target.size() >= maxSize) break;
            if (candidate == null || candidate.name == null || candidate.name.trim().isEmpty()) continue;

            boolean duplicate = false;
            String normName = candidate.name.trim().toLowerCase(Locale.US);
            for (GeocodingResponse.GeocodingResult existing : target) {
                String existingNorm = existing.name != null ? existing.name.trim().toLowerCase(Locale.US) : "";
                boolean closeCoords = Math.abs(existing.latitude - candidate.latitude) < 0.004
                        && Math.abs(existing.longitude - candidate.longitude) < 0.004;
                if (closeCoords && (existingNorm.equals(normName)
                        || existingNorm.contains(normName)
                        || normName.contains(existingNorm))) {
                    duplicate = true;
                    break;
                }
            }
            if (!duplicate) {
                candidate.id = nextId[0]++;
                target.add(candidate);
            }
        }
    }

    @Nullable
    private static String firstNonEmpty(@Nullable String... values) {
        for (String v : values) {
            if (v != null && !v.trim().isEmpty()) {
                return v.trim();
            }
        }
        return null;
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

    @NonNull
    public WorkoutSessionEntity updateWorkoutSessionSync(
            long sessionId,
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
        entity.id = sessionId;
        sessionDao.update(entity);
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

    public void markNotificationReadSync(long notificationId) {
        notificationDao.markRead(notificationId);
    }

    public void markNotificationsReadSync() {
        notificationDao.markAllRead();
    }

    public void clearReadNotificationsSync() {
        notificationDao.deleteRead();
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

    @Nullable
    private Double getNullable(@Nullable List<Double> list, @Nullable Integer index) {
        if (list == null || index == null || index < 0 || index >= list.size()) return null;
        return list.get(index);
    }
}
