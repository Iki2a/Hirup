package com.hirup.app.domain;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.hirup.app.data.local.entity.HourlyForecastEntity;
import com.hirup.app.data.local.entity.UserPreferencesEntity;
import com.hirup.app.data.local.entity.WorkoutSessionEntity;
import com.hirup.app.domain.model.ActivityType;
import com.hirup.app.domain.model.DailyChartBar;
import com.hirup.app.domain.model.DaySummary;
import com.hirup.app.domain.model.ScoreLevel;
import com.hirup.app.domain.model.ScoredHour;
import com.hirup.app.domain.model.TimeSlotRecommendation;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Dynamic outdoor sport score engine (0-100) matching PRD section 5.
 * Normal weights: Air 35%, Heat 30%, Rain 20%, UV 15%.
 * Sensitive mode weights: Air 50%, Heat 25%, Rain 15%, UV 10%.
 */
public final class SportScoreCalculator {

    private SportScoreCalculator() {
    }

    public static int calculateAirSubScore(int usAqi, double pm25, boolean sensitiveMode) {
        double aqiScore;
        if (usAqi <= 50) {
            aqiScore = 100.0 - (usAqi / 50.0) * 10.0; // 90..100
        } else if (usAqi <= 100) {
            aqiScore = 89.0 - ((usAqi - 51.0) / 49.0) * 29.0; // 60..89
        } else if (usAqi <= 150) {
            aqiScore = 59.0 - ((usAqi - 101.0) / 49.0) * 29.0; // 30..59
        } else {
            double excess = Math.min(usAqi - 150.0, 150.0);
            aqiScore = 29.0 - (excess / 150.0) * 29.0; // 0..29
        }

        double pmScore;
        if (pm25 <= 12.0) {
            pmScore = 100.0 - (pm25 / 12.0) * 10.0;
        } else if (pm25 <= 35.4) {
            pmScore = 89.0 - ((pm25 - 12.0) / 23.4) * 32.0;
        } else if (pm25 <= 55.4) {
            pmScore = 57.0 - ((pm25 - 35.4) / 20.0) * 28.0;
        } else {
            double excess = Math.min(pm25 - 55.4, 95.0);
            pmScore = 29.0 - (excess / 95.0) * 29.0;
        }

        double combined = Math.min(aqiScore, (aqiScore * 0.65) + (pmScore * 0.35));

        if (sensitiveMode) {
            if (usAqi > 100 || pm25 > 35.0) {
                combined -= 18.0;
            } else if (usAqi > 50 || pm25 > 15.0) {
                combined -= 12.0;
            } else if (usAqi > 30) {
                combined -= 5.0;
            }
        }

        return clamp(Math.round(combined));
    }

    public static int calculateHeatSubScore(double apparentTemp, int humidity, @NonNull ActivityType activityType) {
        return calculateHeatSubScore(apparentTemp, humidity, activityType, false);
    }

    public static int calculateHeatSubScore(
            double apparentTemp,
            int humidity,
            @NonNull ActivityType activityType,
            boolean tropicalClimateMode
    ) {
        double activityMultiplier;
        if (activityType == ActivityType.JOGGING) {
            activityMultiplier = 1.25;
        } else if (activityType == ActivityType.SEPEDA) {
            activityMultiplier = 1.15;
        } else {
            activityMultiplier = 0.90;
        }

        double score;
        if (tropicalClimateMode) {
            // Tropical Indonesian baseline: 23–28°C feels comfortable, gentler penalty up to 31°C
            if (apparentTemp >= 23.0 && apparentTemp <= 28.0) {
                double distFromCenter = Math.abs(apparentTemp - 25.5);
                score = 100.0 - distFromCenter * 2.0; // 95..100
            } else if (apparentTemp > 28.0) {
                double over = apparentTemp - 28.0;
                if (apparentTemp <= 31.0) {
                    score = 92.0 - over * 3.8 * activityMultiplier;
                } else {
                    score = 80.0 - (apparentTemp - 31.0) * 6.0 * activityMultiplier;
                }
            } else {
                double under = 23.0 - apparentTemp;
                score = 94.0 - under * 2.5;
            }
            if (humidity > 85) {
                double humPenalty = (humidity - 85) * 0.75;
                if (activityType == ActivityType.JOGGING) {
                    humPenalty *= 1.15;
                }
                score -= humPenalty;
            } else if (humidity > 78) {
                score -= (humidity - 78) * 0.25;
            }
            return clamp(Math.round(score));
        }

        if (apparentTemp >= 20.0 && apparentTemp <= 26.0) {
            double distFromCenter = Math.abs(apparentTemp - 23.0);
            score = 100.0 - distFromCenter * 2.5; // 92.5..100
        } else if (apparentTemp > 26.0) {
            double over = apparentTemp - 26.0;
            if (apparentTemp <= 28.0) {
                score = 90.0 - over * 4.0 * activityMultiplier;
            } else {
                score = 82.0 - (apparentTemp - 28.0) * 6.2 * activityMultiplier;
            }
        } else {
            // Cooler than 20°C
            double under = 20.0 - apparentTemp;
            score = 92.0 - under * 3.0;
        }

        // Humidity penalty above 75%
        if (humidity > 80) {
            double humPenalty = (humidity - 80) * 0.85;
            if (activityType == ActivityType.JOGGING) {
                humPenalty *= 1.15;
            }
            score -= humPenalty;
        } else if (humidity > 72) {
            score -= (humidity - 72) * 0.35;
        }

        return clamp(Math.round(score));
    }

    public static int calculateRainSubScore(int precipProb, double precipMm) {
        double score;
        if (precipProb <= 10 && precipMm <= 0.05) {
            score = 100.0 - precipProb; // 90..100
        } else if (precipProb <= 30 && precipMm <= 0.4) {
            score = 88.0 - ((precipProb - 10.0) / 20.0) * 18.0; // 70..88
        } else if (precipProb <= 60 && precipMm <= 2.0) {
            score = 69.0 - ((precipProb - 30.0) / 30.0) * 27.0; // 42..69
        } else {
            double probPenalty = Math.max(0, precipProb - 60) * 0.65;
            score = 38.0 - probPenalty;
        }

        if (precipMm > 2.0) {
            score = Math.min(score, Math.max(5.0, 35.0 - (precipMm - 2.0) * 8.0));
        } else if (precipMm > 0.5) {
            score -= precipMm * 10.0;
        }

        return clamp(Math.round(score));
    }

    public static int calculateUvSubScore(double uvIndex) {
        double score;
        if (uvIndex <= 2.0) {
            score = 100.0 - uvIndex * 5.0; // 90..100
        } else if (uvIndex <= 5.0) {
            score = 89.0 - ((uvIndex - 2.0) / 3.0) * 19.0; // 70..89
        } else if (uvIndex <= 7.0) {
            score = 69.0 - ((uvIndex - 5.0) / 2.0) * 24.0; // 45..69
        } else {
            score = 44.0 - Math.min(uvIndex - 7.0, 5.0) * 8.0; // 4..44
        }
        return clamp(Math.round(score));
    }

    @NonNull
    public static ScoredHour scoreHour(
            @NonNull HourlyForecastEntity entity,
            @NonNull UserPreferencesEntity prefs
    ) {
        ActivityType activityType = ActivityType.fromCode(prefs.primaryActivity);
        boolean sensitive = prefs.sensitiveMode;

        int airSub = calculateAirSubScore(entity.usAqi, entity.pm25, sensitive);
        int heatSub = calculateHeatSubScore(entity.apparentTemp, entity.humidity, activityType, prefs.tropicalClimateMode);
        int rainSub = calculateRainSubScore(entity.precipProb, entity.precipMm);
        int uvSub = calculateUvSubScore(entity.uvIndex);

        double wAir = sensitive ? 0.50 : 0.35;
        double wHeat = sensitive ? 0.25 : 0.30;
        double wRain = sensitive ? 0.15 : 0.20;
        double wUv = sensitive ? 0.10 : 0.15;

        int total = clamp(Math.round(
                airSub * wAir + heatSub * wHeat + rainSub * wRain + uvSub * wUv
        ));

        ScoreLevel level = ScoreLevel.fromScore(total);
        String worstFactor = detectWorstFactor(airSub, heatSub, rainSub, uvSub);

        String heroInsight = buildHeroInsight(entity, activityType, worstFactor, total);
        String shortSummary = buildShortSummary(entity, airSub, rainSub);
        String factorExplanation = buildFactorExplanation(worstFactor, sensitive);
        String uvLabel = getUvLabel(entity.uvIndex);
        String uvAdvice = getUvAdvice(entity.uvIndex);

        return new ScoredHour(
                entity.date,
                entity.hour,
                total,
                level,
                airSub,
                heatSub,
                rainSub,
                uvSub,
                entity.usAqi,
                entity.pm25,
                entity.uvIndex,
                entity.apparentTemp,
                entity.humidity,
                entity.precipProb,
                entity.precipMm,
                worstFactor,
                heroInsight,
                shortSummary,
                factorExplanation,
                uvLabel,
                uvAdvice
        );
    }

    @NonNull
    public static List<ScoredHour> scoreDayFiltered(
            @NonNull List<HourlyForecastEntity> entities,
            @NonNull UserPreferencesEntity prefs
    ) {
        int effectiveStart = prefs.activeStartHour;
        int effectiveEnd = prefs.activeEndHour;
        if (prefs.daylightOnly) {
            effectiveStart = Math.max(effectiveStart, 6);
            effectiveEnd = Math.min(effectiveEnd, 18);
        }
        if (effectiveEnd < effectiveStart) {
            effectiveStart = 6;
            effectiveEnd = 18;
        }

        List<ScoredHour> result = new ArrayList<>();
        for (HourlyForecastEntity e : entities) {
            if (e.hour >= effectiveStart && e.hour <= effectiveEnd) {
                result.add(scoreHour(e, prefs));
            }
        }
        if (result.isEmpty()) {
            for (HourlyForecastEntity e : entities) {
                result.add(scoreHour(e, prefs));
            }
        }
        return result;
    }

    public static ScoredHour findBestHour(@NonNull List<ScoredHour> scoredHours) {
        ScoredHour best = null;
        for (ScoredHour h : scoredHours) {
            if (best == null || h.totalScore > best.totalScore) {
                best = h;
            }
        }
        return best;
    }

    /**
     * Finds the highest-scoring hour at or after {@code fromHour}, or null if every
     * active hour in the list has already passed.
     */
    @Nullable
    public static ScoredHour findBestUpcomingHour(@NonNull List<ScoredHour> scoredHours, int fromHour) {
        ScoredHour best = null;
        for (ScoredHour h : scoredHours) {
            if (h.hour >= fromHour && (best == null || h.totalScore > best.totalScore)) {
                best = h;
            }
        }
        return best;
    }

    public static ScoredHour findBestWindowStart(@NonNull List<ScoredHour> scoredHours, int windowHours) {
        return findBestWindowStart(scoredHours, windowHours, 0);
    }

    /**
     * Finds the starting hour of the highest-average contiguous window of {@code windowHours}
     * starting at or after {@code fromHour}. Falls back to all hours if no upcoming window fits.
     */
    public static ScoredHour findBestWindowStart(
            @NonNull List<ScoredHour> scoredHours,
            int windowHours,
            int fromHour
    ) {
        if (scoredHours.isEmpty()) return null;
        List<ScoredHour> candidates = new ArrayList<>();
        for (ScoredHour h : scoredHours) {
            if (h.hour >= fromHour) {
                candidates.add(h);
            }
        }
        List<ScoredHour> pool = candidates.size() >= Math.max(1, windowHours)
                ? candidates
                : (!candidates.isEmpty() ? candidates : scoredHours);

        if (windowHours <= 1 || pool.size() < windowHours) {
            return findBestHour(pool);
        }
        double bestAvg = -1;
        ScoredHour bestStart = pool.get(0);
        for (int i = 0; i <= pool.size() - windowHours; i++) {
            double sum = 0;
            for (int j = 0; j < windowHours; j++) {
                sum += pool.get(i + j).totalScore;
            }
            double avg = sum / windowHours;
            if (avg > bestAvg) {
                bestAvg = avg;
                bestStart = pool.get(i);
            }
        }
        return bestStart;
    }

    /**
     * Computes the best hour within each natural Indonesian daypart (Pagi, Siang, Sore, Malam)
     * at or after {@code fromHour} so users who cannot make the #1 hour can immediately pick an alternative.
     */
    @NonNull
    public static List<TimeSlotRecommendation> findSessionAlternatives(
            @NonNull List<ScoredHour> scoredHours,
            int fromHour
    ) {
        String[] labels = {"Pagi", "Siang", "Sore", "Malam"};
        int[] starts = {5, 11, 15, 19};
        int[] ends = {10, 14, 18, 23};

        List<TimeSlotRecommendation> result = new ArrayList<>();
        for (int s = 0; s < labels.length; s++) {
            ScoredHour best = null;
            for (ScoredHour h : scoredHours) {
                if (h.hour >= fromHour && h.hour >= starts[s] && h.hour <= ends[s]) {
                    if (best == null || h.totalScore > best.totalScore) {
                        best = h;
                    }
                }
            }
            if (best != null) {
                result.add(new TimeSlotRecommendation(labels[s], best));
            }
        }
        return result;
    }

    @NonNull
    private static String detectWorstFactor(int airSub, int heatSub, int rainSub, int uvSub) {
        int min = airSub;
        String worst = "Udara";
        if (heatSub < min) {
            min = heatSub;
            worst = "Panas";
        }
        if (rainSub < min) {
            min = rainSub;
            worst = "Hujan";
        }
        if (uvSub < min) {
            worst = "UV";
        }
        return worst;
    }

    @NonNull
    private static String buildHeroInsight(
            HourlyForecastEntity e,
            ActivityType activity,
            String worstFactor,
            int totalScore
    ) {
        String verb = activity.getVerb();
        if (totalScore >= 80) {
            return String.format(
                    Locale.US,
                    "Udara bersih (AQI %d) & terasa %d°C. Waktu ideal untuk %s di luar.",
                    e.usAqi, Math.round(e.apparentTemp), verb
            );
        }
        switch (worstFactor) {
            case "Udara":
                if (e.hour < 9) {
                    return String.format(
                            Locale.US,
                            "PM2.5 tinggi (%d µg/m³) karena udara pagi tertahan. Tunda %s pagimu.",
                            Math.round(e.pm25), verb
                    );
                }
                return String.format(
                        Locale.US,
                        "Kualitas udara sedang turun (AQI %d, PM2.5 %d µg/m³). Pilih jam lebih bersih.",
                        e.usAqi, Math.round(e.pm25)
                );
            case "Panas":
                return String.format(
                        Locale.US,
                        "Terasa panas %d°C dengan lembap %d%%. Hidrasi ekstra atau geser jadwal %s.",
                        Math.round(e.apparentTemp), e.humidity, verb
                );
            case "Hujan":
                return String.format(
                        Locale.US,
                        "Peluang hujan %d%% (%.1f mm). Pertimbangkan jam yang lebih kering untuk %s.",
                        e.precipProb, e.precipMm, verb
                );
            default:
                return String.format(
                        Locale.US,
                        "Indeks UV tinggi (UV %.0f). Gunakan pelindung matahari atau geser waktu %s.",
                        e.uvIndex, verb
                );
        }
    }

    @NonNull
    private static String buildShortSummary(HourlyForecastEntity e, int airSub, int rainSub) {
        if (airSub >= 80 && e.apparentTemp <= 28.0) {
            return String.format(Locale.US, "Udara bersih, terasa %d°C", Math.round(e.apparentTemp));
        }
        if (airSub >= 68) {
            return String.format(Locale.US, "Udara bersih, terasa %d°C", Math.round(e.apparentTemp));
        }
        if (rainSub < 65) {
            return String.format(Locale.US, "Peluang hujan %d%%, %d°C", e.precipProb, Math.round(e.apparentTemp));
        }
        return String.format(Locale.US, "AQI %d, terasa %d°C", e.usAqi, Math.round(e.apparentTemp));
    }

    @NonNull
    private static String buildFactorExplanation(String worstFactor, boolean sensitiveMode) {
        String weights = sensitiveMode
                ? "Bobot sensitif: udara 50%, panas 25%, hujan 15%, UV 10%."
                : "Bobot: udara 35%, panas 30%, hujan 20%, UV 15%.";
        return worstFactor + " paling menurunkan skor di jam ini. " + weights;
    }

    @NonNull
    public static String getUvLabel(double uvIndex) {
        if (uvIndex <= 2.4) return "Rendah";
        if (uvIndex <= 5.4) return "Sedang";
        if (uvIndex <= 7.4) return "Tinggi";
        return "Ekstrem";
    }

    @NonNull
    public static String getUvAdvice(double uvIndex) {
        if (uvIndex <= 2.4) return "Rendah, aman tanpa topi";
        if (uvIndex <= 5.4) return "Sedang, pakai sunscreen tipis";
        if (uvIndex <= 7.4) return "Tinggi, pakai topi & sunscreen";
        return "Sangat tinggi, hindari terik";
    }

    /**
     * Builds Mon-Sun bars using real cached/fetched forecast scores and logged sessions,
     * leaving {@code bestScore} null for pre-install days (when no session was logged) and
     * days with no actual data instead of synthesizing values.
     */
    @NonNull
    public static List<DailyChartBar> buildWeeklyBars(
            @NonNull LocalDate today,
            @Nullable LocalDate minHistoryDate,
            @Nullable DaySummary todaySummary,
            @Nullable DaySummary tomorrowSummary,
            @NonNull List<HourlyForecastEntity> cachedForecasts,
            @NonNull Map<String, WorkoutSessionEntity> sessionByDate,
            @NonNull UserPreferencesEntity prefs
    ) {
        LocalDate startOfWeek = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        Map<String, List<HourlyForecastEntity>> cachedByDate = new HashMap<>();
        for (HourlyForecastEntity f : cachedForecasts) {
            cachedByDate.computeIfAbsent(f.date, k -> new ArrayList<>()).add(f);
        }

        String[] dayLabels = {"Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min"};
        List<DailyChartBar> weeklyBars = new ArrayList<>(7);
        for (int i = 0; i < 7; i++) {
            LocalDate day = startOfWeek.plusDays(i);
            String iso = day.format(DateTimeFormatter.ISO_LOCAL_DATE);
            boolean isDayToday = day.equals(today);
            boolean isFuture = day.isAfter(today);

            WorkoutSessionEntity sess = sessionByDate.get(iso);
            Integer sessScore = sess != null ? sess.sessionScore : null;

            Integer barBestScore;
            if (isDayToday && todaySummary != null && todaySummary.bestHour != null) {
                barBestScore = todaySummary.bestHour.totalScore;
            } else if (day.equals(today.plusDays(1)) && tomorrowSummary != null && tomorrowSummary.bestHour != null) {
                barBestScore = tomorrowSummary.bestHour.totalScore;
            } else if (day.isBefore(today)) {
                boolean allowCachedPast = sess != null || minHistoryDate == null || !day.isBefore(minHistoryDate);
                barBestScore = allowCachedPast ? bestScoreForRawDay(cachedByDate.get(iso), prefs) : null;
                if (barBestScore == null && sess != null && sess.bestHourScore > 0) {
                    barBestScore = sess.bestHourScore;
                }
            } else {
                barBestScore = bestScoreForRawDay(cachedByDate.get(iso), prefs);
            }

            weeklyBars.add(new DailyChartBar(
                    dayLabels[i],
                    iso,
                    barBestScore,
                    sessScore,
                    isDayToday,
                    isFuture
            ));
        }
        return weeklyBars;
    }

    @Nullable
    private static Integer bestScoreForRawDay(
            @Nullable List<HourlyForecastEntity> raw,
            @NonNull UserPreferencesEntity prefs
    ) {
        if (raw == null || raw.isEmpty()) return null;
        List<ScoredHour> scored = scoreDayFiltered(raw, prefs);
        ScoredHour best = findBestHour(scored);
        return best != null ? best.totalScore : null;
    }

    public static final int MIN_ACTIVE_HOUR = 4;
    public static final int MAX_ACTIVE_HOUR = 22;

    /**
     * Clamps daily active hours to {@code [4..21]} start and {@code [5..22]} end with at least a 1-hour span.
     * When {@code prioritizeEnd} is true and {@code end <= start}, start is pulled earlier to preserve end;
     * otherwise end is pushed later to preserve start.
     */
    @NonNull
    public static int[] clampActiveHours(int startHour, int endHour, boolean prioritizeEnd) {
        int s = Math.max(MIN_ACTIVE_HOUR, Math.min(MAX_ACTIVE_HOUR - 1, startHour));
        int e = Math.max(MIN_ACTIVE_HOUR + 1, Math.min(MAX_ACTIVE_HOUR, endHour));
        if (e - s < 1) {
            if (prioritizeEnd) {
                s = Math.max(MIN_ACTIVE_HOUR, e - 1);
                e = Math.max(s + 1, e);
            } else {
                e = Math.min(MAX_ACTIVE_HOUR, s + 1);
                s = Math.min(s, e - 1);
            }
        }
        return new int[]{s, e};
    }

    private static int clamp(long val) {
        return (int) Math.max(0, Math.min(100, val));
    }
}
