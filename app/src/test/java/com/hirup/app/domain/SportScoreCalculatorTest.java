package com.hirup.app.domain;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import com.hirup.app.data.local.entity.HourlyForecastEntity;
import com.hirup.app.data.local.entity.UserPreferencesEntity;
import com.hirup.app.domain.model.ActivityType;
import com.hirup.app.domain.model.ScoreLevel;
import com.hirup.app.domain.model.ScoredHour;

import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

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
}
