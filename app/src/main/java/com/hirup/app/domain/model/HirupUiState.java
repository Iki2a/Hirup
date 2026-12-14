package com.hirup.app.domain.model;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.hirup.app.data.local.entity.AppNotificationEntity;
import com.hirup.app.data.local.entity.SavedLocationEntity;
import com.hirup.app.data.local.entity.UserPreferencesEntity;
import com.hirup.app.data.remote.dto.GeocodingResponse;

import java.util.Collections;
import java.util.List;

public class HirupUiState {

    public final boolean isInitialized;
    public final boolean isLoading;
    public final boolean isOffline;
    @Nullable
    public final String errorMessage;
    @Nullable
    public final String locationErrorMessage;
    @Nullable
    public final String snackbarMessage;

    @NonNull
    public final UserPreferencesEntity preferences;
    @NonNull
    public final List<SavedLocationEntity> savedLocations;
    @Nullable
    public final SavedLocationEntity primaryLocation;

    @Nullable
    public final DaySummary todaySummary;
    @Nullable
    public final DaySummary tomorrowSummary;

    public final int selectedHomeTimeChip; // 0 = Hari ini, 1 = Besok, 2 = Minggu ini
    public final int selectedHourlyDayTab; // 0 = Hari ini, 1 = Besok
    public final int selectedHourlyHour;   // 0..23
    public final int selectedHourlyInterval; // 1, 2, or 3 hours

    public final int selectedHistoryPeriod; // 0 = Minggu ini, 1 = Bulan ini, 2 = Semua
    @Nullable
    public final HistorySummary historySummary;

    @NonNull
    public final List<AppNotificationEntity> notifications;
    @Nullable
    public final ActiveReminder activeReminder;

    public final boolean isSearchingLocations;
    @NonNull
    public final List<GeocodingResponse.GeocodingResult> searchResults;

    public final long lastUpdatedMillis;

    public HirupUiState(
            boolean isInitialized,
            boolean isLoading,
            boolean isOffline,
            @Nullable String errorMessage,
            @Nullable String locationErrorMessage,
            @Nullable String snackbarMessage,
            @NonNull UserPreferencesEntity preferences,
            @NonNull List<SavedLocationEntity> savedLocations,
            @Nullable SavedLocationEntity primaryLocation,
            @Nullable DaySummary todaySummary,
            @Nullable DaySummary tomorrowSummary,
            int selectedHomeTimeChip,
            int selectedHourlyDayTab,
            int selectedHourlyHour,
            int selectedHourlyInterval,
            int selectedHistoryPeriod,
            @Nullable HistorySummary historySummary,
            @NonNull List<AppNotificationEntity> notifications,
            @Nullable ActiveReminder activeReminder,
            boolean isSearchingLocations,
            @NonNull List<GeocodingResponse.GeocodingResult> searchResults,
            long lastUpdatedMillis
    ) {
        this.isInitialized = isInitialized;
        this.isLoading = isLoading;
        this.isOffline = isOffline;
        this.errorMessage = errorMessage;
        this.locationErrorMessage = locationErrorMessage;
        this.snackbarMessage = snackbarMessage;
        this.preferences = preferences;
        this.savedLocations = savedLocations;
        this.primaryLocation = primaryLocation;
        this.todaySummary = todaySummary;
        this.tomorrowSummary = tomorrowSummary;
        this.selectedHomeTimeChip = selectedHomeTimeChip;
        this.selectedHourlyDayTab = selectedHourlyDayTab;
        this.selectedHourlyHour = selectedHourlyHour;
        this.selectedHourlyInterval = selectedHourlyInterval;
        this.selectedHistoryPeriod = selectedHistoryPeriod;
        this.historySummary = historySummary;
        this.notifications = notifications;
        this.activeReminder = activeReminder;
        this.isSearchingLocations = isSearchingLocations;
        this.searchResults = searchResults;
        this.lastUpdatedMillis = lastUpdatedMillis;
    }

    public static HirupUiState initial() {
        return new HirupUiState(
                false,
                true,
                false,
                null,
                null,
                null,
                UserPreferencesEntity.createDefault(),
                Collections.emptyList(),
                null,
                null,
                null,
                0,
                0,
                17,
                1,
                0,
                null,
                Collections.emptyList(),
                null,
                false,
                Collections.emptyList(),
                0L
        );
    }

    public int getUnreadNotificationCount() {
        int count = 0;
        for (AppNotificationEntity n : notifications) {
            if (!n.isRead) count++;
        }
        return count;
    }
}
