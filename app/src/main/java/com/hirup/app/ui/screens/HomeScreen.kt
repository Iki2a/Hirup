package com.hirup.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hirup.app.R
import com.hirup.app.domain.model.ActivityType
import com.hirup.app.domain.model.DaySummary
import com.hirup.app.domain.model.HirupUiState
import com.hirup.app.domain.model.ScoreLevel
import com.hirup.app.domain.model.ScoredHour
import com.hirup.app.domain.model.TimeSlotRecommendation
import com.hirup.app.ui.components.BulbBadge
import com.hirup.app.ui.components.DarkInsightCard
import com.hirup.app.ui.components.GlassCard
import com.hirup.app.ui.components.GlassIconButton
import com.hirup.app.ui.components.HirupChip
import com.hirup.app.ui.components.IndonesianFormat
import com.hirup.app.ui.components.LocationRequiredCard
import com.hirup.app.ui.components.PillAction
import com.hirup.app.ui.components.ScoreBadge
import com.hirup.app.ui.components.ScoreRing
import com.hirup.app.ui.theme.ColorBrand
import com.hirup.app.ui.theme.ColorBrandEnd
import com.hirup.app.ui.theme.ColorBrandSoft
import com.hirup.app.ui.theme.ColorBrandSoft60
import com.hirup.app.ui.theme.ColorInk
import com.hirup.app.ui.theme.ColorInk2
import com.hirup.app.ui.theme.ColorInk3
import com.hirup.app.ui.theme.ColorOnBrand
import com.hirup.app.ui.theme.GlassBorder
import com.hirup.app.ui.theme.GlassSurface
import com.hirup.app.ui.theme.GlassTileSurface
import com.hirup.app.ui.theme.GlassWhitePure
import com.hirup.app.ui.theme.HeroBarMuted
import com.hirup.app.ui.theme.HeroGlassBorder
import com.hirup.app.ui.theme.HeroGlassPill
import com.hirup.app.ui.theme.HirupTextStyles
import com.hirup.app.ui.theme.ScoreFair
import com.hirup.app.ui.theme.ScoreFairHeroDot
import com.hirup.app.ui.theme.ScoreFairInk
import com.hirup.app.ui.theme.ScoreFairSoft
import com.hirup.app.ui.theme.ScoreGood
import com.hirup.app.ui.theme.ScoreGoodInk
import com.hirup.app.ui.theme.ScoreGoodSoft
import com.hirup.app.ui.theme.ScoreGreat
import com.hirup.app.ui.theme.ScoreGreatInk
import com.hirup.app.ui.theme.ScoreGreatSoft
import com.hirup.app.ui.theme.ShadowBlue
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    state: HirupUiState,
    onOpenLocationPicker: () -> Unit,
    onRequestLocation: () -> Unit,
    onOpenAddLocation: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenHourly: (dayTab: Int, hour: Int?) -> Unit,
    onOpenHistory: () -> Unit,
    onSelectTimeChip: (Int) -> Unit,
    onScheduleReminder: (hour: Int, score: Int) -> Unit,
    onRefresh: () -> Unit
) {
    val scrollState = rememberScrollState()
    val pullRefreshState = rememberPullToRefreshState()
    val activity = ActivityType.fromCode(state.preferences.primaryActivity)
    val today = state.todaySummary
    val tomorrow = state.tomorrowSummary

    val isTomorrowSelected = state.selectedHomeTimeChip == 1
    val todayAllPassed = !isTomorrowSelected && (today?.isAllHoursPassed == true)
    val activeDay: DaySummary? = if (isTomorrowSelected) (tomorrow ?: today) else today
    val heroCurrent = activeDay?.currentHour
    val heroBest = activeDay?.recommendedHour
    val todayRecommended = today?.recommendedHour
    val tomorrowBest = tomorrow?.bestHour

    // Smart recommendation target: never recommend a past hour when tomorrow data is available
    val recommendTomorrow = isTomorrowSelected || (todayAllPassed && tomorrowBest != null)
    val recommendedTarget = if (recommendTomorrow) (tomorrowBest ?: heroBest) else (today?.upcomingBestHour ?: heroBest)
    val recommendedDayTab = if (recommendTomorrow) 1 else 0
    val alternativesDay = if (recommendTomorrow) tomorrow else today
    val sessionAlternatives = alternativesDay?.sessionAlternatives.orEmpty()

    PullToRefreshBox(
        isRefreshing = state.isLoading && state.todaySummary != null,
        onRefresh = onRefresh,
        state = pullRefreshState,
        modifier = Modifier.fillMaxSize(),
        indicator = {
            PullToRefreshDefaults.Indicator(
                state = pullRefreshState,
                isRefreshing = state.isLoading && state.todaySummary != null,
                containerColor = GlassWhitePure,
                color = ColorBrand,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
            )
        }
    ) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(top = 8.dp, bottom = 120.dp)
    ) {
        // Top bar (Figma 16:596)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Location picker glass pill (Figma 16:597)
            Row(
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .shadow(12.dp, CircleShape, ambientColor = ShadowBlue, spotColor = ShadowBlue)
                    .clip(CircleShape)
                    .background(GlassSurface)
                    .border(1.dp, GlassBorder, CircleShape)
                    .clickable(role = Role.Button, onClick = onOpenLocationPicker)
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_pin),
                    contentDescription = null,
                    tint = ColorBrand,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = state.primaryLocation?.name ?: "Pilih lokasi",
                    style = HirupTextStyles.LabelS,
                    color = ColorInk,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Icon(
                    painter = painterResource(id = R.drawable.ic_chevron_down),
                    contentDescription = "Pilih lokasi",
                    tint = ColorInk2,
                    modifier = Modifier.size(16.dp)
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            GlassIconButton(
                iconRes = R.drawable.ic_bell,
                contentDescription = "Notifikasi dan peringatan",
                showBadgeDot = state.unreadNotificationCount > 0 || state.activeReminder != null,
                onClick = onOpenNotifications
            )

            // User initials avatar (Figma 16:611)
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(ColorBrand)
                    .border(2.dp, GlassWhitePure, CircleShape)
                    .semantics { contentDescription = "Buka profil" }
                    .clickable(role = Role.Button, onClick = onOpenProfile),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = state.preferences.initials,
                    style = HirupTextStyles.LabelS,
                    color = ColorOnBrand
                )
            }
        }

        // Offline indicator pill if offline
        if (state.isOffline) {
            Row(
                modifier = Modifier
                    .padding(horizontal = 20.dp, vertical = 4.dp)
                    .clip(CircleShape)
                    .background(ScoreGoodSoft)
                    .clickable(onClick = onRefresh)
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "Offline · Menampilkan data terakhir tersimpan (ketuk untuk muat ulang)",
                    style = HirupTextStyles.Caption,
                    color = ColorInk
                )
            }
        }

        // Greeting section (Figma 16:613)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 14.dp)
        ) {
            if (state.primaryLocation == null) {
                val greetingAnnotated = buildAnnotatedString {
                    withStyle(SpanStyle(color = ColorInk, fontWeight = FontWeight.SemiBold)) {
                        append("${IndonesianFormat.greetingPrefix()}, ${state.preferences.firstName}!")
                    }
                    withStyle(SpanStyle(color = ColorInk2, fontWeight = FontWeight.Normal)) {
                        append(" Aktifkan lokasi buat cek udara")
                    }
                }
                Text(
                    text = greetingAnnotated,
                    style = HirupTextStyles.DisplayHero
                )
            } else {
                val greetingSeed = remember { LocalDate.now().dayOfYear + LocalTime.now().hour }
                val bestTimeText = recommendedTarget?.formattedHour() ?: "--.--"
                val middlePhrase = IndonesianFormat.greetingMiddlePhrase(
                    activityVerb = activity.verb,
                    score = recommendedTarget?.totalScore ?: 65,
                    forTomorrow = recommendTomorrow,
                    seed = greetingSeed
                )
                val greetingAnnotated = buildAnnotatedString {
                    withStyle(SpanStyle(color = ColorInk, fontWeight = FontWeight.SemiBold)) {
                        append("${IndonesianFormat.greetingPrefix()}, ${state.preferences.firstName}!")
                    }
                    withStyle(SpanStyle(color = ColorInk2, fontWeight = FontWeight.Normal)) {
                        append(" $middlePhrase ")
                    }
                    withStyle(SpanStyle(color = ColorInk, fontWeight = FontWeight.SemiBold)) {
                        append("jam $bestTimeText")
                    }
                }
                Text(
                    text = greetingAnnotated,
                    style = HirupTextStyles.DisplayHero
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (state.primaryLocation == null) {
                if (state.isLoading) {
                    HeroLoadingCard()
                } else {
                    LocationRequiredCard(
                        message = state.locationErrorMessage,
                        onEnableLocation = onRequestLocation,
                        onAddManualLocation = onOpenAddLocation
                    )
                }
            } else {
                // Current Score Hero Card (Figma 16:617)
                if (state.isLoading && activeDay == null) {
                    HeroLoadingCard()
                } else if (activeDay != null && heroCurrent != null && heroBest != null) {
                    CurrentScoreHeroCard(
                        daySummary = activeDay,
                        isTomorrow = state.selectedHomeTimeChip == 1,
                        onJumpToHourly = {
                            onOpenHourly(if (state.selectedHomeTimeChip == 1) 1 else 0, heroBest.hour)
                        }
                    )
                } else {
                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = onRefresh
                    ) {
                        Text(
                            text = "Belum ada data prakiraan",
                            style = HirupTextStyles.TitleM,
                            color = ColorInk
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Pastikan koneksi internet aktif lalu ketuk di sini untuk memuat data kualitas udara & cuaca Open-Meteo.",
                            style = HirupTextStyles.BodyS,
                            color = ColorInk3
                        )
                    }
                }

                // Time Chips + Minggu ini redirect button (Figma 16:665)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HirupChip(
                        label = "Hari ini",
                        selected = state.selectedHomeTimeChip == 0,
                        onClick = { onSelectTimeChip(0) }
                    )
                    HirupChip(
                        label = "Besok",
                        selected = state.selectedHomeTimeChip == 1,
                        onClick = { onSelectTimeChip(1) }
                    )
                    HirupChip(
                        label = "Minggu ini",
                        selected = false,
                        onClick = onOpenHistory
                    )
                }

                // Two-Column Hour Summary Cards (Figma 16:672)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Max),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SummaryBestCard(
                        title = if (today?.isAllHoursPassed == true) "Terbaik tadi" else "Terbaik",
                        scoredHour = todayRecommended,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        onClick = { onOpenHourly(0, todayRecommended?.hour) }
                    )
                    SummaryBestCard(
                        title = "Besok",
                        scoredHour = tomorrowBest,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        onClick = { onOpenHourly(1, tomorrowBest?.hour) }
                    )
                }

                // Alternative Time Slots Strip — lets users pick Pagi/Siang/Sore/Malam if #1 doesn't fit
                if (sessionAlternatives.size >= 2) {
                    SessionAlternativesCard(
                        title = if (recommendTomorrow) "Alternatif waktu besok" else "Alternatif waktu hari ini",
                        alternatives = sessionAlternatives,
                        highlightedHour = recommendedTarget?.hour,
                        onSelectSlot = { hour -> onOpenHourly(recommendedDayTab, hour) }
                    )
                }

                // Best Hour Conditions Card (Figma 16:697) + slide-to-remind CTA
                val displayBest = recommendedTarget ?: todayRecommended
                if (displayBest != null) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        BestHourConditionsCard(
                            title = if (recommendTomorrow) {
                                "Kondisi besok jam ${displayBest.formattedHour()}"
                            } else {
                                "Kondisi jam ${displayBest.formattedHour()}"
                            },
                            bestHour = displayBest,
                            onDetailClick = {
                                onOpenHourly(recommendedDayTab, displayBest.hour)
                            }
                        )

                        // PillAction CTA hides cleanly once a reminder is active; cancel via Notifikasi or Profil
                        AnimatedVisibility(
                            visible = state.activeReminder == null,
                            enter = fadeIn(tween(220)) + expandVertically(tween(240)),
                            exit = fadeOut(tween(200)) + shrinkVertically(tween(240))
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Spacer(modifier = Modifier.height(16.dp))
                                PillAction(
                                    label = if (recommendTomorrow) {
                                        "Ingatkan saya besok jam ${displayBest.formattedReminderTime()}"
                                    } else {
                                        "Ingatkan saya jam ${displayBest.formattedReminderTime()}"
                                    },
                                    iconRes = R.drawable.ic_bell,
                                    onClick = { onScheduleReminder(displayBest.hour, displayBest.totalScore) }
                                )
                            }
                        }
                    }
                }
            }

            // Dynamic condition-aware Dark Insight / Tip Card (Figma 16:751)
            val hintSeed = remember(state.selectedHomeTimeChip, state.primaryLocation?.id) {
                LocalDate.now().dayOfYear + LocalTime.now().hour + state.selectedHomeTimeChip
            }
            val hintReferenceHour = if (recommendTomorrow) (recommendedTarget ?: heroCurrent) else (heroCurrent ?: recommendedTarget)
            val hint = IndonesianFormat.contextualHint(
                scoredHour = hintReferenceHour,
                activityVerb = activity.verb,
                sensitiveMode = state.preferences.sensitiveMode,
                seed = hintSeed,
                tropicalClimateMode = state.preferences.tropicalClimateMode,
                dayBestScore = recommendedTarget?.totalScore ?: (hintReferenceHour?.totalScore ?: 100),
                dayBestHourText = recommendedTarget?.formattedHour()
            )
            DarkInsightCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    BulbBadge()
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = hint.title,
                            style = HirupTextStyles.BodyMStrong,
                            color = ColorOnBrand
                        )
                        Text(
                            text = hint.body,
                            style = HirupTextStyles.BodyS,
                            color = ColorBrandSoft
                        )
                    }
                }
            }
        }
    }
    }
}

@Composable
private fun HeroLoadingCard() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(260.dp)
            .shadow(18.dp, RoundedCornerShape(32.dp), ambientColor = ShadowBlue, spotColor = ShadowBlue)
            .clip(RoundedCornerShape(32.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(ColorBrand, ColorBrandEnd),
                    start = Offset(0f, 0f),
                    end = Offset(700f, 500f)
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CircularProgressIndicator(color = ColorOnBrand, strokeWidth = 2.5.dp)
            Text(
                text = "Memuat data Open-Meteo...",
                style = HirupTextStyles.BodyS,
                color = ColorOnBrand
            )
        }
    }
}

@Composable
private fun CurrentScoreHeroCard(
    daySummary: DaySummary,
    isTomorrow: Boolean,
    onJumpToHourly: () -> Unit
) {
    val current = daySummary.currentHour ?: return
    val best = daySummary.recommendedHour ?: return
    val isPastBest = !isTomorrow && daySummary.isAllHoursPassed
    val hours = daySummary.hours
    val currentInBars = isTomorrow || hours.any { it.hour == current.hour }
    val shape = RoundedCornerShape(28.dp)

    // Real-time HH.mm clock (00.00–23.59) for "Skor sekarang" header
    val timeFormatter = remember { DateTimeFormatter.ofPattern("HH.mm", Locale.US) }
    var liveTimeText by remember { mutableStateOf(LocalTime.now().format(timeFormatter)) }
    LaunchedEffect(isTomorrow) {
        if (!isTomorrow) {
            while (true) {
                liveTimeText = LocalTime.now().format(timeFormatter)
                delay(30_000L)
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(268.dp)
            .shadow(
                elevation = 18.dp,
                shape = shape,
                ambientColor = ColorBrand.copy(alpha = 0.45f),
                spotColor = ColorBrand.copy(alpha = 0.45f)
            )
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(ColorBrand, ColorBrandEnd),
                    start = Offset(0f, 0f),
                    end = Offset(750f, 440f)
                )
            )
            .clickable(role = Role.Button, onClick = onJumpToHourly)
    ) {
        // Gloss orb (Figma 16:618)
        Canvas(modifier = Modifier.matchParentSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x28FFFFFF), Color.Transparent),
                    center = Offset(size.width * 0.88f, size.height * 0.02f),
                    radius = size.width * 0.56f
                ),
                center = Offset(size.width * 0.88f, size.height * 0.02f),
                radius = size.width * 0.56f
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 20.dp, end = 18.dp, top = 16.dp, bottom = 14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Top label + translucent status badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = if (isTomorrow) "Prakiraan besok" else "Skor sekarang",
                        style = HirupTextStyles.LabelS,
                        color = ColorOnBrand,
                        maxLines = 1
                    )
                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(12.dp)
                            .background(ColorOnBrand.copy(alpha = 0.45f))
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_clock),
                            contentDescription = null,
                            tint = ColorOnBrand.copy(alpha = 0.9f),
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = if (isTomorrow) current.formattedHour() else liveTimeText,
                            style = HirupTextStyles.LabelS,
                            color = ColorOnBrand,
                            maxLines = 1
                        )
                    }
                }
                val dotColor = when (current.level) {
                    ScoreLevel.GREAT -> ScoreGreatSoft
                    ScoreLevel.GOOD -> ScoreGoodSoft
                    ScoreLevel.FAIR -> ScoreFairHeroDot
                }
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(HeroGlassPill)
                        .border(1.dp, HeroGlassBorder, CircleShape)
                        .padding(start = 10.dp, end = 12.dp, top = 3.dp, bottom = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(dotColor)
                    )
                    Text(
                        text = current.level.label,
                        style = HirupTextStyles.LabelS,
                        color = ColorOnBrand
                    )
                }
            }

            // Compact bold score + /100 (baseline-aligned) + insight grouped tightly
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = current.totalScore.toString(),
                        style = HirupTextStyles.DisplayScore.copy(
                            fontSize = 52.sp,
                            lineHeight = 52.sp,
                            platformStyle = PlatformTextStyle(includeFontPadding = false)
                        ),
                        color = ColorOnBrand,
                        modifier = Modifier.alignByBaseline()
                    )
                    Text(
                        text = "/100",
                        style = HirupTextStyles.BodyMStrong.copy(
                            platformStyle = PlatformTextStyle(includeFontPadding = false)
                        ),
                        color = ColorOnBrand.copy(alpha = 0.88f),
                        modifier = Modifier.alignByBaseline()
                    )
                }

                // 1-sentence dynamic insight (fixed 2 lines so card never shifts)
                Text(
                    text = current.heroInsight,
                    style = HirupTextStyles.BodyS,
                    color = ColorOnBrand.copy(alpha = 0.94f),
                    minLines = 2,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Slim mini hourly bars + axis ticks grouped tightly (always productive/active hours only)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 2.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(34.dp),
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    verticalAlignment = Alignment.Bottom
                ) {
                    hours.forEach { h ->
                        val frac = (h.totalScore / 100f).coerceIn(0.24f, 1f)
                        val barColor = when {
                            h.hour == current.hour -> ColorOnBrand
                            h.hour == best.hour -> ColorBrandSoft
                            else -> HeroBarMuted
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            contentAlignment = Alignment.BottomCenter
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(9.dp)
                                    .fillMaxHeight(frac)
                                    .clip(CircleShape)
                                    .background(barColor)
                            )
                        }
                    }
                }

                // Axis labels (5 evenly spaced hour ticks)
                if (hours.isNotEmpty()) {
                    val ticks = buildAxisTicks(hours)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        ticks.forEach { tick ->
                            Text(
                                text = tick,
                                style = HirupTextStyles.Caption,
                                color = ColorOnBrand.copy(alpha = 0.88f)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            // Inline legend (show Sekarang dot only when current hour is inside the productive bar range)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (currentInBars) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(ColorOnBrand)
                        )
                        Text(
                            text = if (isTomorrow) "Awal hari" else "Sekarang",
                            style = HirupTextStyles.Caption,
                            color = ColorOnBrand,
                            maxLines = 1
                        )
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(ColorBrandSoft)
                    )
                    Text(
                        text = if (isPastBest) {
                            "Terbaik tadi ${best.formattedHour()} · skor ${best.totalScore}"
                        } else {
                            "Terbaik ${best.formattedHour()} · skor ${best.totalScore}"
                        },
                        style = HirupTextStyles.Caption,
                        color = ColorOnBrand,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun SummaryBestCard(
    title: String,
    scoredHour: ScoredHour?,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    GlassCard(
        modifier = modifier.height(216.dp),
        cornerRadius = 28.dp,
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 18.dp),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = title,
                style = HirupTextStyles.LabelS,
                color = ColorInk2,
                modifier = Modifier.weight(1f),
                maxLines = 1
            )
            ScoreRing(score = scoredHour?.totalScore ?: 0, size = 44.dp)
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = scoredHour?.formattedHour() ?: "--.--",
            style = HirupTextStyles.DisplayL,
            color = ColorInk,
            maxLines = 1
        )
        Spacer(modifier = Modifier.height(10.dp))
        ScoreBadge(level = scoredHour?.level ?: ScoreLevel.GOOD)
        Spacer(modifier = Modifier.weight(1f))
        Text(
            text = scoredHour?.shortSummary ?: "Menunggu data...",
            style = HirupTextStyles.BodyS,
            color = ColorInk3,
            minLines = 2,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun SessionAlternativesCard(
    title: String,
    alternatives: List<TimeSlotRecommendation>,
    highlightedHour: Int?,
    onSelectSlot: (Int) -> Unit
) {
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 28.dp,
        contentPadding = PaddingValues(18.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = title,
                style = HirupTextStyles.TitleM,
                color = ColorInk,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = "Tap untuk detail",
                style = HirupTextStyles.Caption,
                color = ColorInk3
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            alternatives.forEach { slot ->
                val isPrimary = slot.bestHour.hour == highlightedHour
                val (dotColor, badgeBg, badgeInk) = when (slot.bestHour.level) {
                    ScoreLevel.GREAT -> Triple(ScoreGreat, ScoreGreatSoft, ScoreGreatInk)
                    ScoreLevel.GOOD -> Triple(ScoreGood, ScoreGoodSoft, ScoreGoodInk)
                    ScoreLevel.FAIR -> Triple(ScoreFair, ScoreFairSoft, ScoreFairInk)
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(60.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(if (isPrimary) ColorBrand.copy(alpha = 0.09f) else GlassWhitePure)
                        .border(
                            width = 1.dp,
                            color = if (isPrimary) ColorBrand.copy(alpha = 0.28f) else GlassBorder,
                            shape = RoundedCornerShape(18.dp)
                        )
                        .clickable(role = Role.Button) { onSelectSlot(slot.bestHour.hour) }
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(dotColor)
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "${slot.slotLabel} · ${slot.bestHour.formattedHour()}",
                                style = HirupTextStyles.BodyMStrong.copy(
                                    fontWeight = if (isPrimary) FontWeight.SemiBold else FontWeight.Medium
                                ),
                                color = if (isPrimary) ColorBrand else ColorInk,
                                maxLines = 1
                            )
                            if (isPrimary) {
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(ColorBrandSoft.copy(alpha = 0.45f))
                                        .padding(horizontal = 7.dp, vertical = 1.dp)
                                ) {
                                    Text(
                                        text = "Terbaik",
                                        style = HirupTextStyles.Caption.copy(fontSize = 10.sp, letterSpacing = 0.sp),
                                        color = ColorBrand
                                    )
                                }
                            }
                        }
                        Text(
                            text = slot.bestHour.shortSummary,
                            style = HirupTextStyles.Caption.copy(letterSpacing = 0.sp),
                            color = ColorInk3,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(badgeBg)
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "${slot.bestHour.totalScore}",
                            style = HirupTextStyles.LabelS.copy(fontWeight = FontWeight.SemiBold),
                            color = badgeInk
                        )
                        Text(
                            text = slot.bestHour.level.label,
                            style = HirupTextStyles.Caption.copy(letterSpacing = 0.sp),
                            color = badgeInk
                        )
                    }
                    Icon(
                        painter = painterResource(id = R.drawable.ic_chevron_right),
                        contentDescription = null,
                        tint = ColorInk3,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun BestHourConditionsCard(
    title: String,
    bestHour: ScoredHour,
    onDetailClick: () -> Unit
) {
    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .height(206.dp),
        cornerRadius = 28.dp,
        contentPadding = PaddingValues(18.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                style = HirupTextStyles.TitleM,
                color = ColorInk,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Box(
                modifier = Modifier
                    .defaultMinSize(minHeight = 40.dp)
                    .clip(CircleShape)
                    .clickable(role = Role.Button, onClick = onDetailClick)
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Detail",
                    style = HirupTextStyles.LabelS,
                    color = ColorBrand
                )
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ConditionMiniTile(
                iconRes = R.drawable.ic_wind,
                value = "AQI ${bestHour.usAqi}",
                label = "Udara",
                modifier = Modifier.weight(1f)
            )
            ConditionMiniTile(
                iconRes = R.drawable.ic_thermo,
                value = "${bestHour.apparentTemp.roundToInt()}°C",
                label = "Terasa",
                modifier = Modifier.weight(1f)
            )
            ConditionMiniTile(
                iconRes = R.drawable.ic_sun,
                value = "UV ${bestHour.uvIndex.roundToInt()}",
                label = bestHour.uvLabel,
                modifier = Modifier.weight(1f)
            )
            ConditionMiniTile(
                iconRes = R.drawable.ic_rain,
                value = "${bestHour.precipProb}%",
                label = "Hujan",
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun ConditionMiniTile(
    iconRes: Int,
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .height(118.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(GlassTileSurface)
            .padding(vertical = 12.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(ColorBrandSoft60),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(id = iconRes),
                contentDescription = null,
                tint = ColorInk,
                modifier = Modifier.size(18.dp)
            )
        }
        Text(
            text = value,
            style = HirupTextStyles.BodyMStrong,
            color = ColorInk,
            maxLines = 1
        )
        Text(
            text = label,
            style = HirupTextStyles.Caption,
            color = ColorInk3,
            maxLines = 1
        )
    }
}

fun buildAxisTicks(hours: List<ScoredHour>): List<String> {
    if (hours.size <= 5) return hours.map { it.formattedHourShort() }
    val lastIdx = hours.lastIndex
    val indices = listOf(0, lastIdx / 4, lastIdx / 2, (lastIdx * 3) / 4, lastIdx).distinct()
    return indices.map { hours[it].formattedHourShort() }
}
