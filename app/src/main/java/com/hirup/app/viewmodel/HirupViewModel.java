package com.hirup.app.viewmodel;

import android.app.Application;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;

import com.hirup.app.data.local.ActiveReminderStore;
import com.hirup.app.data.local.HirupDatabase;
import com.hirup.app.data.local.entity.AppNotificationEntity;
import com.hirup.app.data.local.entity.HourlyForecastEntity;
import com.hirup.app.data.local.entity.SavedLocationEntity;
import com.hirup.app.data.local.entity.UserPreferencesEntity;
import com.hirup.app.data.local.entity.WorkoutSessionEntity;
import com.hirup.app.data.remote.dto.GeocodingResponse;
import com.hirup.app.data.repository.HirupRepository;
import com.hirup.app.domain.SportScoreCalculator;
import com.hirup.app.domain.model.ActiveReminder;
import com.hirup.app.domain.model.ActivityType;
import com.hirup.app.domain.model.DailyChartBar;
import com.hirup.app.domain.model.DaySummary;
import com.hirup.app.domain.model.HabitInsight;
import com.hirup.app.domain.model.HirupUiState;
import com.hirup.app.domain.model.HistorySummary;
import com.hirup.app.domain.model.ScoredHour;
import com.hirup.app.domain.model.TimeSlotRecommendation;
import com.hirup.app.location.LocationHelper;
import com.hirup.app.worker.WorkScheduler;

import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

public class HirupViewModel extends AndroidViewModel {

    private final HirupRepository repository;
    private final LocationHelper locationHelper;

    private final MediatorLiveData<HirupUiState> uiState = new MediatorLiveData<>();

    private UserPreferencesEntity latestPrefs = UserPreferencesEntity.createDefault();
    private List<SavedLocationEntity> latestLocations = Collections.emptyList();
    private List<WorkoutSessionEntity> latestSessions = Collections.emptyList();
    private List<AppNotificationEntity> latestNotifications = Collections.emptyList();
    private List<HourlyForecastEntity> cachedForecastsForPrimary = Collections.emptyList();

    private long activePrimaryLocationId = -1L;
    private boolean initialized = false;
    private boolean isLoading = false;
    private boolean isOffline = false;
    @Nullable
    private String errorMessage = null;
    @Nullable
    private String locationErrorMessage = null;
    @Nullable
    private String snackbarMessage = null;

    private int selectedHomeTimeChip = 0;
    private int selectedHourlyDayTab = 0;
    private int selectedHourlyHour = -1;
    private int selectedHourlyInterval = 1;
    private int selectedHistoryPeriod = 0;

    private boolean isSearchingLocations = false;
    private List<GeocodingResponse.GeocodingResult> searchResults = Collections.emptyList();
    private final Handler searchDebounceHandler = new Handler(Looper.getMainLooper());
    private final AtomicInteger searchSeq = new AtomicInteger(0);
    @Nullable
    private Runnable pendingSearchTask = null;
    private long lastUpdatedMillis = 0L;
    @Nullable
    private ActiveReminder activeReminder = null;

    public HirupViewModel(@NonNull Application application) {
        super(application);
        this.repository = new HirupRepository(application);
        this.locationHelper = new LocationHelper(application);
        this.activeReminder = ActiveReminderStore.get(application);

        uiState.setValue(HirupUiState.initial());

        uiState.addSource(repository.observePreferences(), prefs -> {
            if (prefs != null) {
                latestPrefs = prefs;
                initialized = true;
                rebuildState();
            }
        });

        uiState.addSource(repository.observeLocations(), locations -> {
            if (locations != null) {
                latestLocations = locations;
                SavedLocationEntity primary = findPrimary(locations);
                if (primary != null && primary.id != activePrimaryLocationId) {
                    activePrimaryLocationId = primary.id;
                    loadCachedAndSyncLocation(primary, true);
                } else {
                    rebuildState();
                }
            }
        });

        uiState.addSource(repository.observeSessions(), sessions -> {
            if (sessions != null) {
                latestSessions = sessions;
                rebuildState();
            }
        });

        uiState.addSource(repository.observeNotifications(), notifications -> {
            if (notifications != null) {
                latestNotifications = notifications;
                rebuildState();
            }
        });

        HirupDatabase.DATABASE_EXECUTOR.execute(() -> {
            repository.ensureSeedDataSync();
            SavedLocationEntity primary = repository.getPrimaryLocationSync();
            if (primary != null) {
                activePrimaryLocationId = primary.id;
                loadCachedAndSyncLocation(primary, true);
            } else {
                isLoading = false;
                rebuildState();
            }
        });
    }

    public LiveData<HirupUiState> getUiState() {
        return uiState;
    }

    private void loadCachedAndSyncLocation(@NonNull SavedLocationEntity location, boolean fetchRemote) {
        HirupDatabase.DATABASE_EXECUTOR.execute(() -> {
            List<HourlyForecastEntity> cached = repository.getCachedForecastsSync(location.id);
            cachedForecastsForPrimary = cached;
            long maxCachedFetch = findLatestFetchMillis(cached);
            if (maxCachedFetch > 0) {
                lastUpdatedMillis = maxCachedFetch;
            }
            if (fetchRemote) {
                isLoading = true;
                rebuildState();

                HirupRepository.SyncResult result = repository.fetchAndCacheForecastSync(location);
                List<HourlyForecastEntity> refreshed = repository.getCachedForecastsSync(location.id);
                cachedForecastsForPrimary = refreshed;
                long maxRefreshedFetch = findLatestFetchMillis(refreshed);
                if (maxRefreshedFetch > 0) {
                    lastUpdatedMillis = maxRefreshedFetch;
                }
                isLoading = false;
                isOffline = !result.fromNetwork;
                errorMessage = result.fromNetwork ? null : result.errorMessage;
                rebuildState();
            } else {
                isLoading = false;
                rebuildState();
            }
        });
    }

    private long findLatestFetchMillis(@NonNull List<HourlyForecastEntity> items) {
        long latest = 0L;
        for (HourlyForecastEntity item : items) {
            if (item.fetchedAtMillis > latest) {
                latest = item.fetchedAtMillis;
            }
        }
        return latest;
    }

    public void refreshForecast() {
        SavedLocationEntity primary = findPrimary(latestLocations);
        if (primary != null) {
            loadCachedAndSyncLocation(primary, true);
        }
    }

    public void onLocationPermissionDenied() {
        isLoading = false;
        locationErrorMessage = "Lokasi harus hidup dan diizinkan agar Hirup dapat membaca kualitas udara di lokasimu.";
        rebuildState();
    }

    public void refreshGpsLocation() {
        if (!locationHelper.hasLocationPermission()) {
            onLocationPermissionDenied();
            return;
        }
        if (!locationHelper.isLocationServiceEnabled()) {
            isLoading = false;
            locationErrorMessage = "Lokasi (GPS) perangkat mati. Hidupkan lokasi terlebih dahulu agar Hirup dapat mendeteksi daerahmu.";
            snackbarMessage = "Lokasi (GPS) harus hidup.";
            rebuildState();
            return;
        }
        isLoading = true;
        locationErrorMessage = null;
        rebuildState();

        locationHelper.fetchCurrentLocation(new LocationHelper.LocationCallback() {
            @Override
            public void onLocationResolved(@NonNull String name, @NonNull String subtitle, double lat, double lon) {
                HirupDatabase.DATABASE_EXECUTOR.execute(() -> {
                    repository.updateOrInsertGpsLocationSync(name, subtitle, lat, lon, true);
                    SavedLocationEntity primary = repository.getPrimaryLocationSync();
                    if (primary != null) {
                        activePrimaryLocationId = primary.id;
                        locationErrorMessage = null;
                        snackbarMessage = "Lokasi GPS diperbarui ke " + name;
                        loadCachedAndSyncLocation(primary, true);
                    }
                });
            }

            @Override
            public void onLocationError(@NonNull String message) {
                isLoading = false;
                locationErrorMessage = message;
                snackbarMessage = message;
                rebuildState();
            }
        });
    }

    public void completeOnboarding(
            @NonNull String userName,
            @NonNull String primaryActivity,
            boolean sensitiveMode,
            int activeStartHour,
            int activeEndHour
    ) {
        int[] bounds = SportScoreCalculator.clampActiveHours(activeStartHour, activeEndHour, false);
        String cleanName = userName.trim().isEmpty() ? "Raka Pratama" : userName.trim();
        UserPreferencesEntity updated = latestPrefs.copy();
        updated.userName = cleanName;
        updated.primaryActivity = primaryActivity;
        updated.sensitiveMode = sensitiveMode;
        updated.activeStartHour = bounds[0];
        updated.activeEndHour = bounds[1];
        updated.onboardingCompleted = true;

        HirupDatabase.DATABASE_EXECUTOR.execute(() -> {
            repository.savePreferencesSync(updated);
            WorkScheduler.updateMorningSummarySchedule(getApplication(), updated.morningSummaryEnabled);
        });
        if (locationHelper.hasLocationPermission()) {
            refreshGpsLocation();
        }
    }

    public void updateUserName(@NonNull String newName) {
        String clean = newName.trim();
        if (clean.isEmpty()) return;
        UserPreferencesEntity updated = latestPrefs.copy();
        updated.userName = clean;
        savePrefsAsync(updated);
    }

    public void updatePrimaryActivity(@NonNull String activityCode) {
        UserPreferencesEntity updated = latestPrefs.copy();
        updated.primaryActivity = activityCode;
        savePrefsAsync(updated);
    }

    public void updateSensitiveMode(boolean enabled) {
        UserPreferencesEntity updated = latestPrefs.copy();
        updated.sensitiveMode = enabled;
        savePrefsAsync(updated);
    }

    public void updateActiveHours(int startHour, int endHour) {
        int[] bounds = SportScoreCalculator.clampActiveHours(startHour, endHour, false);
        UserPreferencesEntity updated = latestPrefs.copy();
        updated.activeStartHour = bounds[0];
        updated.activeEndHour = bounds[1];
        savePrefsAsync(updated);
    }

    public void updateDaylightOnly(boolean enabled) {
        UserPreferencesEntity updated = latestPrefs.copy();
        updated.daylightOnly = enabled;
        savePrefsAsync(updated);
    }

    public void updateMorningSummary(boolean enabled) {
        UserPreferencesEntity updated = latestPrefs.copy();
        updated.morningSummaryEnabled = enabled;
        savePrefsAsync(updated);
        WorkScheduler.updateMorningSummarySchedule(getApplication(), enabled);
    }

    public void updateBadAirAlert(boolean enabled) {
        UserPreferencesEntity updated = latestPrefs.copy();
        updated.badAirAlertEnabled = enabled;
        savePrefsAsync(updated);
    }

    public void updateTropicalClimateMode(boolean enabled) {
        UserPreferencesEntity updated = latestPrefs.copy();
        updated.tropicalClimateMode = enabled;
        savePrefsAsync(updated);
    }

    private void savePrefsAsync(@NonNull UserPreferencesEntity updated) {
        latestPrefs = updated;
        rebuildState();
        HirupDatabase.DATABASE_EXECUTOR.execute(() -> repository.savePreferencesSync(updated));
    }

    public void selectPrimaryLocation(long locationId) {
        HirupDatabase.DATABASE_EXECUTOR.execute(() -> {
            repository.setPrimaryLocationSync(locationId);
            SavedLocationEntity primary = repository.getPrimaryLocationSync();
            if (primary != null) {
                activePrimaryLocationId = primary.id;
                selectedHourlyHour = -1;
                loadCachedAndSyncLocation(primary, true);
            }
        });
    }

    public void searchLocations(@NonNull String query) {
        if (pendingSearchTask != null) {
            searchDebounceHandler.removeCallbacks(pendingSearchTask);
            pendingSearchTask = null;
        }
        final int seq = searchSeq.incrementAndGet();
        final String trimmed = query.trim();
        if (trimmed.length() < 2) {
            searchResults = Collections.emptyList();
            isSearchingLocations = false;
            rebuildState();
            return;
        }
        isSearchingLocations = true;
        rebuildState();

        SavedLocationEntity primary = findPrimary(latestLocations);
        final Double biasLat = primary != null ? primary.latitude : null;
        final Double biasLon = primary != null ? primary.longitude : null;

        pendingSearchTask = () -> HirupDatabase.DATABASE_EXECUTOR.execute(() -> {
            if (searchSeq.get() != seq) return;
            List<GeocodingResponse.GeocodingResult> results = repository.searchLocationsSync(trimmed, biasLat, biasLon);
            if (searchSeq.get() != seq) return;
            searchResults = results;
            isSearchingLocations = false;
            rebuildState();
        });
        searchDebounceHandler.postDelayed(pendingSearchTask, 280L);
    }

    public void clearLocationSearch() {
        searchSeq.incrementAndGet();
        if (pendingSearchTask != null) {
            searchDebounceHandler.removeCallbacks(pendingSearchTask);
            pendingSearchTask = null;
        }
        searchResults = Collections.emptyList();
        isSearchingLocations = false;
        rebuildState();
    }

    public void addLocationFromSearch(@NonNull GeocodingResponse.GeocodingResult result, boolean makePrimary) {
        HirupDatabase.DATABASE_EXECUTOR.execute(() -> {
            SavedLocationEntity entity = new SavedLocationEntity(
                    result.name != null ? result.name : "Lokasi Baru",
                    result.buildSubtitle(),
                    result.latitude,
                    result.longitude,
                    makePrimary,
                    false
            );
            long id = repository.addLocationSync(entity, makePrimary);
            entity.id = id;
            searchResults = Collections.emptyList();
            isSearchingLocations = false;
            locationErrorMessage = null;
            snackbarMessage = "Lokasi " + entity.name + " ditambahkan.";
            if (makePrimary) {
                activePrimaryLocationId = id;
                selectedHourlyHour = -1;
                loadCachedAndSyncLocation(entity, true);
            } else {
                rebuildState();
            }
        });
    }

    public void deleteLocation(@NonNull SavedLocationEntity location) {
        HirupDatabase.DATABASE_EXECUTOR.execute(() -> {
            repository.deleteLocationSync(location);
            SavedLocationEntity primary = repository.getPrimaryLocationSync();
            if (primary != null && primary.id != activePrimaryLocationId) {
                activePrimaryLocationId = primary.id;
                loadCachedAndSyncLocation(primary, true);
            } else {
                rebuildState();
            }
        });
    }

    public void selectHomeTimeChip(int chipIndex) {
        selectedHomeTimeChip = chipIndex;
        rebuildState();
    }

    public void selectHourlyDayTab(int tabIndex) {
        selectedHourlyDayTab = tabIndex;
        selectedHourlyHour = -1; // reset to best hour of that day
        rebuildState();
    }

    public void selectHourlyHour(int hour) {
        selectedHourlyHour = hour;
        rebuildState();
    }

    public void selectHourlyInterval(int intervalHours) {
        selectedHourlyInterval = intervalHours;
        selectedHourlyHour = -1; // snap to best window start for the new interval
        rebuildState();
    }

    public void selectHistoryPeriod(int periodIndex) {
        selectedHistoryPeriod = periodIndex;
        rebuildState();
    }

    public void logWorkoutSession(
            @NonNull String isoDate,
            int startHour,
            int startMinute,
            int endHour,
            int endMinute,
            @NonNull String activityType,
            long locationId
    ) {
        HirupDatabase.DATABASE_EXECUTOR.execute(() -> {
            SavedLocationEntity loc = null;
            for (SavedLocationEntity item : latestLocations) {
                if (item.id == locationId) {
                    loc = item;
                    break;
                }
            }
            if (loc == null) {
                loc = repository.getPrimaryLocationSync();
            }
            if (loc == null) return;

            WorkoutSessionEntity saved = repository.logWorkoutSessionSync(
                    isoDate, startHour, startMinute, endHour, endMinute, activityType, loc
            );
            snackbarMessage = String.format(
                    Locale.US,
                    "Sesi dicatat · Skor %d (%d%% dari jam terbaik)",
                    saved.sessionScore, saved.percentageOfBest
            );
            rebuildState();
        });
    }

    public void updateWorkoutSession(
            long sessionId,
            @NonNull String isoDate,
            int startHour,
            int startMinute,
            int endHour,
            int endMinute,
            @NonNull String activityType,
            long locationId
    ) {
        HirupDatabase.DATABASE_EXECUTOR.execute(() -> {
            SavedLocationEntity loc = null;
            for (SavedLocationEntity item : latestLocations) {
                if (item.id == locationId) {
                    loc = item;
                    break;
                }
            }
            if (loc == null) {
                loc = findPrimary(latestLocations);
            }
            if (loc == null) {
                loc = new SavedLocationEntity("Lokasi", "Tersimpan", -6.2088, 106.8456, false, false);
            }
            WorkoutSessionEntity updated = repository.updateWorkoutSessionSync(
                    sessionId, isoDate, startHour, startMinute, endHour, endMinute, activityType, loc
            );
            snackbarMessage = String.format(
                    Locale.US,
                    "Sesi diperbarui · Skor %d (%d%% dari jam terbaik)",
                    updated.sessionScore, updated.percentageOfBest
            );
            rebuildState();
        });
    }

    public void deleteWorkoutSession(@NonNull WorkoutSessionEntity session) {
        HirupDatabase.DATABASE_EXECUTOR.execute(() -> {
            repository.deleteSessionSync(session);
            snackbarMessage = "Sesi dihapus.";
            rebuildState();
        });
    }

    public void scheduleBestHourReminder(int targetHour, int score) {
        SavedLocationEntity primary = findPrimary(latestLocations);
        String locName = primary != null ? primary.name : "lokasimu";
        ActivityType activity = ActivityType.fromCode(latestPrefs.primaryActivity);
        ActiveReminder scheduled = WorkScheduler.scheduleBestHourReminder(
                getApplication(),
                targetHour,
                activity.getVerb(),
                locName,
                score
        );
        ActiveReminderStore.save(getApplication(), scheduled);
        this.activeReminder = scheduled;

        HirupDatabase.DATABASE_EXECUTOR.execute(() -> repository.logNotificationSync(
                "Pengingat dijadwalkan · " + scheduled.reminderTime,
                String.format(
                        Locale.US,
                        "Hirup akan mengingatkanmu jam %s (15 menit sebelum jam %02d.00 di %s).",
                        scheduled.reminderTime, targetHour, locName
                ),
                "REMINDER"
        ));

        snackbarMessage = "Pengingat jam " + scheduled.reminderTime + " aktif · Kelola di ikon lonceng";
        rebuildState();
    }

    public void cancelActiveReminder() {
        ActiveReminder current = this.activeReminder != null
                ? this.activeReminder
                : ActiveReminderStore.get(getApplication());
        WorkScheduler.cancelBestHourReminder(getApplication());
        ActiveReminderStore.clear(getApplication());
        this.activeReminder = null;
        snackbarMessage = current != null
                ? "Pengingat jam " + current.reminderTime + " dibatalkan"
                : "Pengingat dibatalkan";
        rebuildState();
    }

    public void markNotificationRead(long notificationId) {
        HirupDatabase.DATABASE_EXECUTOR.execute(() -> repository.markNotificationReadSync(notificationId));
    }

    public void markAllNotificationsRead() {
        HirupDatabase.DATABASE_EXECUTOR.execute(repository::markNotificationsReadSync);
    }

    public void clearReadNotifications() {
        HirupDatabase.DATABASE_EXECUTOR.execute(() -> {
            repository.clearReadNotificationsSync();
            snackbarMessage = "Notifikasi yang sudah dibaca dibersihkan";
            rebuildState();
        });
    }

    public void refreshClockState() {
        rebuildState();
    }

    public void clearSnackbar() {
        if (snackbarMessage != null) {
            snackbarMessage = null;
            rebuildState();
        }
    }

    private void rebuildState() {
        SavedLocationEntity primary = findPrimary(latestLocations);

        LocalDate todayDate = LocalDate.now();
        String todayStr = todayDate.format(DateTimeFormatter.ISO_LOCAL_DATE);
        String tomorrowStr = todayDate.plusDays(1).format(DateTimeFormatter.ISO_LOCAL_DATE);

        List<HourlyForecastEntity> todayRaw = new ArrayList<>();
        List<HourlyForecastEntity> tomorrowRaw = new ArrayList<>();

        for (HourlyForecastEntity f : cachedForecastsForPrimary) {
            if (todayStr.equals(f.date)) {
                todayRaw.add(f);
            } else if (tomorrowStr.equals(f.date)) {
                tomorrowRaw.add(f);
            }
        }

        // If offline and cached dates are from an earlier day, gracefully use the most recent cached dates
        if (todayRaw.isEmpty() && !cachedForecastsForPrimary.isEmpty()) {
            List<String> distinctDates = new ArrayList<>();
            for (HourlyForecastEntity f : cachedForecastsForPrimary) {
                if (!distinctDates.contains(f.date)) {
                    distinctDates.add(f.date);
                }
            }
            int startIdx = Math.max(0, distinctDates.size() - 2);
            String firstCachedDate = distinctDates.get(startIdx);
            String secondCachedDate = (startIdx + 1 < distinctDates.size()) ? distinctDates.get(startIdx + 1) : null;
            for (HourlyForecastEntity f : cachedForecastsForPrimary) {
                if (firstCachedDate.equals(f.date)) {
                    todayRaw.add(f);
                } else if (secondCachedDate != null && secondCachedDate.equals(f.date)) {
                    tomorrowRaw.add(f);
                }
            }
        }

        DaySummary todaySummary = buildDaySummary(todayStr, todayRaw, latestPrefs, true);
        DaySummary tomorrowSummary = buildDaySummary(tomorrowStr, tomorrowRaw, latestPrefs, false);

        DaySummary activeHourlyDay = (selectedHourlyDayTab == 0) ? todaySummary : tomorrowSummary;
        int resolvedSelectedHour = selectedHourlyHour;
        if (activeHourlyDay != null && !activeHourlyDay.hours.isEmpty()) {
            boolean exists = false;
            for (ScoredHour h : activeHourlyDay.hours) {
                if (h.hour == resolvedSelectedHour) {
                    exists = true;
                    break;
                }
            }
            if (!exists) {
                int minHour = (selectedHourlyDayTab == 0) ? currentUpcomingMinHour() : 0;
                ScoredHour bestWindow = SportScoreCalculator.findBestWindowStart(
                        activeHourlyDay.hours, selectedHourlyInterval, minHour
                );
                resolvedSelectedHour = bestWindow != null
                        ? bestWindow.hour
                        : activeHourlyDay.hours.get(0).hour;
            }
        } else if (resolvedSelectedHour < 0) {
            resolvedSelectedHour = 17;
        }

        HistorySummary historySummary = buildHistorySummary(
                latestSessions,
                todaySummary,
                tomorrowSummary,
                cachedForecastsForPrimary,
                primary,
                latestPrefs,
                selectedHistoryPeriod
        );

        // Refresh / auto-expire active reminder if its scheduled trigger time has passed
        if (activeReminder != null && activeReminder.isExpired(System.currentTimeMillis())) {
            ActiveReminderStore.clear(getApplication());
            activeReminder = null;
        }

        HirupUiState snapshot = new HirupUiState(
                initialized,
                isLoading,
                isOffline,
                errorMessage,
                locationErrorMessage,
                snackbarMessage,
                latestPrefs,
                new ArrayList<>(latestLocations),
                primary,
                todaySummary,
                tomorrowSummary,
                selectedHomeTimeChip,
                selectedHourlyDayTab,
                resolvedSelectedHour,
                selectedHourlyInterval,
                selectedHistoryPeriod,
                historySummary,
                new ArrayList<>(latestNotifications),
                activeReminder,
                isSearchingLocations,
                new ArrayList<>(searchResults),
                lastUpdatedMillis
        );

        uiState.postValue(snapshot);
    }

    private int currentUpcomingMinHour() {
        LocalTime now = LocalTime.now();
        return now.getMinute() >= 30 ? now.getHour() + 1 : now.getHour();
    }

    @Nullable
    private DaySummary buildDaySummary(
            String dateStr,
            List<HourlyForecastEntity> raw,
            UserPreferencesEntity prefs,
            boolean isToday
    ) {
        if (raw.isEmpty()) return null;
        List<ScoredHour> scored = SportScoreCalculator.scoreDayFiltered(raw, prefs);
        if (scored.isEmpty()) return null;

        ScoredHour best = SportScoreCalculator.findBestHour(scored);
        ScoredHour upcomingBest;
        ScoredHour current;
        List<TimeSlotRecommendation> alternatives;
        if (isToday) {
            int nowHour = LocalTime.now().getHour();
            int upcomingFrom = currentUpcomingMinHour();
            upcomingBest = SportScoreCalculator.findBestUpcomingHour(scored, upcomingFrom);
            // Score real-time current hour across full 00..23 data while keeping bars in active hours only
            HourlyForecastEntity closestRaw = findClosestRawHour(raw, nowHour);
            current = closestRaw != null
                    ? SportScoreCalculator.scoreHour(closestRaw, prefs)
                    : findClosestScoredHour(scored, nowHour);
            alternatives = SportScoreCalculator.findSessionAlternatives(scored, upcomingFrom);
        } else {
            upcomingBest = best;
            current = scored.get(0);
            alternatives = SportScoreCalculator.findSessionAlternatives(scored, 0);
        }
        return new DaySummary(dateStr, scored, best, upcomingBest, current, alternatives);
    }

    @Nullable
    private HourlyForecastEntity findClosestRawHour(@NonNull List<HourlyForecastEntity> raw, int targetHour) {
        if (raw.isEmpty()) return null;
        HourlyForecastEntity closest = raw.get(0);
        int bestDiff = Math.abs(closest.hour - targetHour);
        for (HourlyForecastEntity h : raw) {
            int diff = Math.abs(h.hour - targetHour);
            if (diff < bestDiff) {
                bestDiff = diff;
                closest = h;
            }
        }
        return closest;
    }

    @NonNull
    private ScoredHour findClosestScoredHour(@NonNull List<ScoredHour> hours, int targetHour) {
        ScoredHour closest = hours.get(0);
        int bestDiff = Math.abs(closest.hour - targetHour);
        for (ScoredHour h : hours) {
            int diff = Math.abs(h.hour - targetHour);
            if (diff < bestDiff) {
                bestDiff = diff;
                closest = h;
            }
        }
        return closest;
    }

    @NonNull
    private HistorySummary buildHistorySummary(
            @NonNull List<WorkoutSessionEntity> allSessions,
            @Nullable DaySummary todaySummary,
            @Nullable DaySummary tomorrowSummary,
            @NonNull List<HourlyForecastEntity> cachedForecasts,
            @Nullable SavedLocationEntity primary,
            @NonNull UserPreferencesEntity prefs,
            int periodIndex
    ) {
        LocalDate today = LocalDate.now();
        LocalDate startOfWeek = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        LocalDate startOfMonth = today.withDayOfMonth(1);

        List<WorkoutSessionEntity> filtered = new ArrayList<>();
        for (WorkoutSessionEntity s : allSessions) {
            LocalDate d = parseIsoDate(s.date);
            if (d == null) {
                filtered.add(s);
                continue;
            }
            if (periodIndex == 0) {
                if (!d.isBefore(startOfWeek) && !d.isAfter(startOfWeek.plusDays(6))) {
                    filtered.add(s);
                }
            } else if (periodIndex == 1) {
                if (!d.isBefore(startOfMonth)) {
                    filtered.add(s);
                }
            } else {
                filtered.add(s);
            }
        }

        int total = filtered.size();
        int sumScore = 0;
        int healthy = 0;
        for (WorkoutSessionEntity s : filtered) {
            sumScore += s.sessionScore;
            if (s.sessionScore >= 60) healthy++;
        }
        int avgScore = total > 0 ? Math.round((float) sumScore / total) : 0;

        // Calculate consecutive healthy streak from newest sessions
        int streak = 0;
        for (WorkoutSessionEntity s : allSessions) {
            if (s.sessionScore >= 60) {
                streak++;
            } else {
                break;
            }
        }

        String verb = ActivityType.fromCode(prefs.primaryActivity).getDisplayName();
        String streakSubtitle;
        if (streak >= 3) {
            streakSubtitle = verb + " di jam sehat minggu ini konsisten.";
        } else if (streak > 0) {
            streakSubtitle = "Pertahankan pola latihan di jam udara bersih.";
        } else {
            streakSubtitle = "Catat sesi pertamamu lewat tombol + di bawah.";
        }

        // Build Mon-Sun weekly bars from real cached/fetched data (no synthetic +/-4 fallback)
        Map<String, WorkoutSessionEntity> sessionByDate = new HashMap<>();
        for (WorkoutSessionEntity s : allSessions) {
            if (!sessionByDate.containsKey(s.date)) {
                sessionByDate.put(s.date, s);
            }
        }

        List<DailyChartBar> weeklyBars = SportScoreCalculator.buildWeeklyBars(
                today,
                resolveFirstInstallDate(),
                todaySummary,
                tomorrowSummary,
                cachedForecasts,
                sessionByDate,
                prefs
        );

        Integer todayBest = (todaySummary != null && todaySummary.bestHour != null)
                ? todaySummary.bestHour.totalScore
                : null;

        // Build habit insight
        int bestHourNum = (todaySummary != null && todaySummary.bestHour != null)
                ? todaySummary.bestHour.hour
                : 17;
        String locName = primary != null ? primary.name : "lokasimu";
        String actVerb = ActivityType.fromCode(prefs.primaryActivity).getVerb();

        HabitInsight insight;
        if (!allSessions.isEmpty()) {
            Map<Integer, List<Integer>> scoresByHour = new HashMap<>();
            for (WorkoutSessionEntity s : allSessions) {
                scoresByHour.computeIfAbsent(s.startHour, k -> new ArrayList<>()).add(s.sessionScore);
            }
            int commonHour = allSessions.get(0).startHour;
            int maxFreq = 0;
            for (Map.Entry<Integer, List<Integer>> entry : scoresByHour.entrySet()) {
                if (entry.getValue().size() > maxFreq) {
                    maxFreq = entry.getValue().size();
                    commonHour = entry.getKey();
                }
            }
            List<Integer> commonScores = scoresByHour.get(commonHour);
            int commonAvg = 0;
            if (commonScores != null && !commonScores.isEmpty()) {
                int sum = 0;
                for (int sc : commonScores) sum += sc;
                commonAvg = Math.round((float) sum / commonScores.size());
            }

            String title = String.format(Locale.US, "Kamu sering %s jam %02d.00", actVerb, commonHour);
            String body = todayBest != null
                    ? String.format(
                            Locale.US,
                            "Rata-rata skornya %d. Hari ini, jam %02d.00 di %s mencapai skor %d.",
                            commonAvg, bestHourNum, locName, todayBest
                    )
                    : String.format(
                            Locale.US,
                            "Rata-rata skornya %d. Muat data prakiraan di Beranda untuk melihat jam terbaik hari ini.",
                            commonAvg
                    );
            String cta = String.format(Locale.US, "Ingatkan jam %02d.00", bestHourNum);
            insight = new HabitInsight(title, body, bestHourNum, cta);
        } else {
            String title = todayBest != null
                    ? String.format(Locale.US, "Jam terbaik hari ini %02d.00", bestHourNum)
                    : "Belum ada data prakiraan";
            String body = todayBest != null
                    ? String.format(
                            Locale.US,
                            "Skor mencapai %d di %s. Catat sesimu agar Hirup bisa menganalisis kebiasaan olahragamu.",
                            todayBest, locName
                    )
                    : String.format(
                            Locale.US,
                            "Aktifkan lokasi atau muat ulang di Beranda untuk melihat skor terbaik di %s.",
                            locName
                    );
            String cta = String.format(Locale.US, "Ingatkan jam %02d.00", bestHourNum);
            insight = new HabitInsight(title, body, bestHourNum, cta);
        }

        return new HistorySummary(
                total,
                avgScore,
                healthy,
                streak,
                streakSubtitle,
                weeklyBars,
                insight,
                filtered
        );
    }

    @NonNull
    private LocalDate resolveFirstInstallDate() {
        try {
            Application app = getApplication();
            PackageManager pm = app.getPackageManager();
            PackageInfo info = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                    ? pm.getPackageInfo(app.getPackageName(), PackageManager.PackageInfoFlags.of(0))
                    : pm.getPackageInfo(app.getPackageName(), 0);
            if (info.firstInstallTime > 0L) {
                return Instant.ofEpochMilli(info.firstInstallTime)
                        .atZone(ZoneId.systemDefault())
                        .toLocalDate();
            }
        } catch (Exception ignored) {
        }
        return LocalDate.now();
    }

    @Nullable
    private SavedLocationEntity findPrimary(@NonNull List<SavedLocationEntity> locations) {
        for (SavedLocationEntity loc : locations) {
            if (loc.isPrimary) return loc;
        }
        return locations.isEmpty() ? null : locations.get(0);
    }

    @Nullable
    private LocalDate parseIsoDate(@Nullable String iso) {
        if (iso == null || iso.isEmpty()) return null;
        try {
            return LocalDate.parse(iso, DateTimeFormatter.ISO_LOCAL_DATE);
        } catch (Exception e) {
            return null;
        }
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        if (pendingSearchTask != null) {
            searchDebounceHandler.removeCallbacks(pendingSearchTask);
            pendingSearchTask = null;
        }
    }
}
