package com.hirup.app.domain;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import com.hirup.app.data.local.entity.HourlyForecastEntity;
import com.hirup.app.data.local.entity.UserPreferencesEntity;
import com.hirup.app.data.local.entity.WorkoutSessionEntity;
import com.hirup.app.domain.model.ActivityType;
import com.hirup.app.domain.model.DailyChartBar;
import com.hirup.app.domain.model.DaySummary;
import com.hirup.app.domain.model.ScoreLevel;
import com.hirup.app.domain.model.ScoredHour;
import com.hirup.app.domain.model.TimeSlotRecommendation;

import org.junit.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SportScoreCalculatorTest {

    @Test
    public void idealConditionsScoreGreat() {
        HourlyForecastEntity forecast = new HourlyForecastEntity(
                "1_2026-12-14T06:00", 1L, "2026-12-14", 6,
                28, 7.5, 1.0, 23.5, 65, 5, 0.0, 0L
        );
        UserPreferencesEntity prefs = UserPreferencesEntity.createDefault();
        ScoredHour scored = SportScoreCalculator.scoreHour(forecast, prefs);

        assertTrue("Expected score >= 85, got " + scored.totalScore, scored.totalScore >= 85);
        assertEquals(ScoreLevel.GREAT, scored.level);
        assertEquals("Sangat enak", scored.level.getLabel());
    }

    @Test
    public void sensitiveModePenalizesPoorAirMoreStrictly() {
        HourlyForecastEntity polluted = new HourlyForecastEntity(
                "1_2026-12-14T05:00", 1L, "2026-12-14", 5,
                118, 42.0, 0.0, 25.0, 75, 10, 0.0, 0L
        );
        UserPreferencesEntity normalPrefs = UserPreferencesEntity.createDefault();
        normalPrefs.sensitiveMode = false;

        UserPreferencesEntity sensitivePrefs = UserPreferencesEntity.createDefault();
        sensitivePrefs.sensitiveMode = true;

        ScoredHour normalScore = SportScoreCalculator.scoreHour(polluted, normalPrefs);
        ScoredHour sensitiveScore = SportScoreCalculator.scoreHour(polluted, sensitivePrefs);

        assertTrue(
                "Sensitive score (" + sensitiveScore.totalScore + ") should be strictly lower than normal (" + normalScore.totalScore + ")",
                sensitiveScore.totalScore < normalScore.totalScore
        );
        assertTrue(sensitiveScore.airSubScore < normalScore.airSubScore);
        assertEquals("Udara", sensitiveScore.worstFactorName);
    }

    @Test
    public void joggingHasStrongerHeatPenaltyThanWalking() {
        int walkHeat = SportScoreCalculator.calculateHeatSubScore(33.0, 82, ActivityType.JALAN);
        int jogHeat = SportScoreCalculator.calculateHeatSubScore(33.0, 82, ActivityType.JOGGING);
        assertTrue("Jogging heat sub-score (" + jogHeat + ") should be lower than walking (" + walkHeat + ")", jogHeat < walkHeat);
    }

    @Test
    public void rainAndUvThresholdsMatchPrd() {
        assertTrue(SportScoreCalculator.calculateRainSubScore(5, 0.0) >= 90);
        assertTrue(SportScoreCalculator.calculateRainSubScore(75, 3.5) < 40);

        assertTrue(SportScoreCalculator.calculateUvSubScore(1.0) >= 90);
        assertTrue(SportScoreCalculator.calculateUvSubScore(4.0) >= 70);
        assertTrue(SportScoreCalculator.calculateUvSubScore(9.5) < 45);
    }

    @Test
    public void daylightOnlyFilterHidesPreDawnAndNightHours() {
        List<HourlyForecastEntity> day = new ArrayList<>();
        for (int h = 0; h < 24; h++) {
            day.add(new HourlyForecastEntity(
                    "1_2026-12-14T" + h, 1L, "2026-12-14", h,
                    60, 16.0, 2.0, 27.0, 70, 10, 0.0, 0L
            ));
        }
        UserPreferencesEntity prefs = UserPreferencesEntity.createDefault();
        prefs.activeStartHour = 5;
        prefs.activeEndHour = 21;
        prefs.daylightOnly = true;

        List<ScoredHour> filtered = SportScoreCalculator.scoreDayFiltered(day, prefs);
        assertEquals(13, filtered.size()); // 06..18 inclusive
        assertEquals(6, filtered.get(0).hour);
        assertEquals(18, filtered.get(filtered.size() - 1).hour);

        ScoredHour best = SportScoreCalculator.findBestHour(filtered);
        assertNotNull(best);
    }

    @Test
    public void upcomingBestHourSkipsPastHoursAndReturnsNullWhenDone() {
        UserPreferencesEntity prefs = UserPreferencesEntity.createDefault();
        List<HourlyForecastEntity> day = new ArrayList<>();
        for (int h = 5; h <= 21; h++) {
            // Make 06:00 highest overall (AQI 20), 17:00 highest in afternoon (AQI 45), others worse (AQI 120)
            int aqi = (h == 6) ? 20 : (h == 17 ? 45 : 120);
            day.add(new HourlyForecastEntity(
                    "1_2026-12-14T" + h, 1L, "2026-12-14", h,
                    aqi, aqi * 0.25, 1.0, 25.0, 65, 5, 0.0, 0L
            ));
        }
        List<ScoredHour> scored = SportScoreCalculator.scoreDayFiltered(day, prefs);

        // Morning peak is 06:00 overall
        assertEquals(6, SportScoreCalculator.findBestHour(scored).hour);

        // At 14:00, upcoming best must skip 06:00 and pick 17:00
        ScoredHour afternoonBest = SportScoreCalculator.findBestUpcomingHour(scored, 14);
        assertNotNull(afternoonBest);
        assertEquals(17, afternoonBest.hour);

        // After active hours (22:00), no upcoming hour remains
        assertNull(SportScoreCalculator.findBestUpcomingHour(scored, 22));

        // Session alternatives from 05:00 should include all 4 dayparts
        List<TimeSlotRecommendation> slots = SportScoreCalculator.findSessionAlternatives(scored, 5);
        assertEquals(4, slots.size());
        assertEquals("Pagi", slots.get(0).slotLabel);
        assertEquals(6, slots.get(0).bestHour.hour);
        assertEquals("Sore", slots.get(2).slotLabel);
        assertEquals(17, slots.get(2).bestHour.hour);
    }

    @Test
    public void tropicalClimateModeSoftensWarmHeatWithoutRelaxingAirQuality() {
        HourlyForecastEntity warmPolluted = new HourlyForecastEntity(
                "1_2026-12-14T07:00", 1L, "2026-12-14", 7,
                165, 68.0, 2.0, 30.0, 82, 5, 0.0, 0L
        );
        UserPreferencesEntity defaultPrefs = UserPreferencesEntity.createDefault();
        defaultPrefs.tropicalClimateMode = false;

        UserPreferencesEntity tropicalPrefs = UserPreferencesEntity.createDefault();
        tropicalPrefs.tropicalClimateMode = true;

        ScoredHour normal = SportScoreCalculator.scoreHour(warmPolluted, defaultPrefs);
        ScoredHour tropical = SportScoreCalculator.scoreHour(warmPolluted, tropicalPrefs);

        assertEquals("Air sub-score must remain strictly unchanged", normal.airSubScore, tropical.airSubScore);
        assertTrue(
                "Tropical heat sub-score (" + tropical.heatSubScore + ") should be higher than default (" + normal.heatSubScore + ")",
                tropical.heatSubScore > normal.heatSubScore
        );
    }

    @Test
    public void weeklyBarsLeaveMissingDaysNullInsteadOfSynthesizingScores() {
        LocalDate thursday = LocalDate.of(2026, 12, 17);
        UserPreferencesEntity prefs = UserPreferencesEntity.createDefault();

        HourlyForecastEntity thuHour = new HourlyForecastEntity(
                "1_2026-12-17T06:00", 1L, "2026-12-17", 6,
                25, 7.0, 1.0, 24.0, 65, 5, 0.0, 0L
        );
        ScoredHour thuScored = SportScoreCalculator.scoreHour(thuHour, prefs);
        DaySummary todaySummary = new DaySummary(
                "2026-12-17",
                Collections.singletonList(thuScored),
                thuScored,
                thuScored,
                thuScored,
                Collections.emptyList()
        );

        List<DailyChartBar> bars = SportScoreCalculator.buildWeeklyBars(
                thursday,
                thursday,
                todaySummary,
                null,
                Collections.singletonList(thuHour),
                Collections.emptyMap(),
                prefs
        );

        assertEquals(7, bars.size());
        // Mon, Tue, Wed (no cached forecast and no session) must be null, not fabricated
        assertNull(bars.get(0).bestScore);
        assertNull(bars.get(1).bestScore);
        assertNull(bars.get(2).bestScore);
        // Thu (today) has real score
        assertEquals(Integer.valueOf(thuScored.totalScore), bars.get(3).bestScore);
        assertTrue(bars.get(3).isToday);
        // Fri, Sat, Sun (no forecast) must also be null
        assertNull(bars.get(4).bestScore);
        assertNull(bars.get(5).bestScore);
        assertNull(bars.get(6).bestScore);
    }

    @Test
    public void weeklyBarsUseCachedPastAndForecastDaysAndSessionFallback() {
        LocalDate thursday = LocalDate.of(2026, 12, 17);
        UserPreferencesEntity prefs = UserPreferencesEntity.createDefault();

        // Cached past day (Tue 2026-12-15) and cached forecast day (Sat 2026-12-19)
        HourlyForecastEntity tueHour = new HourlyForecastEntity(
                "1_2026-12-15T06:00", 1L, "2026-12-15", 6,
                30, 8.0, 1.0, 24.0, 65, 5, 0.0, 0L
        );
        HourlyForecastEntity satHour = new HourlyForecastEntity(
                "1_2026-12-19T06:00", 1L, "2026-12-19", 6,
                95, 34.0, 2.0, 28.0, 75, 20, 0.0, 0L
        );
        List<HourlyForecastEntity> cached = new ArrayList<>();
        cached.add(tueHour);
        cached.add(satHour);

        // Logged session on Mon (2026-12-14) with no hourly cache remaining
        WorkoutSessionEntity monSession = new WorkoutSessionEntity(
                "2026-12-14", 6, 0, 6, 45, 45,
                "jogging", "Kebon Jeruk", 72, 84, 86
        );
        Map<String, WorkoutSessionEntity> sessionByDate = new HashMap<>();
        sessionByDate.put("2026-12-14", monSession);

        List<DailyChartBar> bars = SportScoreCalculator.buildWeeklyBars(
                thursday,
                LocalDate.of(2026, 12, 14),
                null,
                null,
                cached,
                sessionByDate,
                prefs
        );

        assertEquals(Integer.valueOf(84), bars.get(0).bestScore);
        assertEquals(Integer.valueOf(72), bars.get(0).sessionScore);
        assertEquals(Integer.valueOf(SportScoreCalculator.scoreHour(tueHour, prefs).totalScore), bars.get(1).bestScore);
        assertNull(bars.get(2).bestScore);
        assertEquals(Integer.valueOf(SportScoreCalculator.scoreHour(satHour, prefs).totalScore), bars.get(5).bestScore);
        assertTrue(bars.get(5).isForecast);
    }

    @Test
    public void weeklyBarsHidePreInstallCachedDaysUnlessSessionLogged() {
        LocalDate thursday = LocalDate.of(2026, 12, 17);
        UserPreferencesEntity prefs = UserPreferencesEntity.createDefault();

        // Cached past_days data from Tue & Wed, but app was installed on Thursday
        HourlyForecastEntity tueHour = new HourlyForecastEntity(
                "1_2026-12-15T06:00", 1L, "2026-12-15", 6,
                30, 8.0, 1.0, 24.0, 65, 5, 0.0, 0L
        );
        HourlyForecastEntity wedHour = new HourlyForecastEntity(
                "1_2026-12-16T06:00", 1L, "2026-12-16", 6,
                35, 9.0, 1.0, 24.0, 65, 5, 0.0, 0L
        );
        List<HourlyForecastEntity> cached = new ArrayList<>();
        cached.add(tueHour);
        cached.add(wedHour);

        // User explicitly logged a session on Wed, but NOT on Tue
        WorkoutSessionEntity wedSession = new WorkoutSessionEntity(
                "2026-12-16", 6, 0, 6, 45, 45,
                "jogging", "Kebon Jeruk", 80, 90, 89
        );
        Map<String, WorkoutSessionEntity> sessionByDate = new HashMap<>();
        sessionByDate.put("2026-12-16", wedSession);

        List<DailyChartBar> bars = SportScoreCalculator.buildWeeklyBars(
                thursday,
                thursday, // installed today (Thursday)
                null,
                null,
                cached,
                sessionByDate,
                prefs
        );

        // Tue has no logged session and is pre-install -> must remain null
        assertNull(bars.get(1).bestScore);
        // Wed has a logged session -> uses real cached score for Wed
        assertEquals(Integer.valueOf(SportScoreCalculator.scoreHour(wedHour, prefs).totalScore), bars.get(2).bestScore);
        assertEquals(Integer.valueOf(80), bars.get(2).sessionScore);
    }

    @Test
    public void clampActiveHoursEnforcesOneHourMinimumAndBounds() {
        // Allows exact 1-hour window
        int[] oneHour = SportScoreCalculator.clampActiveHours(6, 7, false);
        assertEquals(6, oneHour[0]);
        assertEquals(7, oneHour[1]);

        // Equal hours push end forward when start is prioritized
        int[] equalStartPriority = SportScoreCalculator.clampActiveHours(10, 10, false);
        assertEquals(10, equalStartPriority[0]);
        assertEquals(11, equalStartPriority[1]);

        // Inverted range pulls start earlier when end is prioritized
        int[] endPriority = SportScoreCalculator.clampActiveHours(18, 17, true);
        assertEquals(16, endPriority[0]);
        assertEquals(17, endPriority[1]);

        // Out-of-bounds values clamp into [4..21] start and [5..22] end
        int[] clampedHigh = SportScoreCalculator.clampActiveHours(25, 25, false);
        assertEquals(21, clampedHigh[0]);
        assertEquals(22, clampedHigh[1]);

        int[] clampedLow = SportScoreCalculator.clampActiveHours(1, 2, true);
        assertEquals(4, clampedLow[0]);
        assertEquals(5, clampedLow[1]);
    }
}
