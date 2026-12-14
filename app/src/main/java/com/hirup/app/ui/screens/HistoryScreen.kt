package com.hirup.app.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.hirup.app.R
import com.hirup.app.data.local.entity.WorkoutSessionEntity
import com.hirup.app.domain.model.DailyChartBar
import com.hirup.app.domain.model.HirupUiState
import com.hirup.app.domain.model.ScoreLevel
import com.hirup.app.ui.components.GlassCard
import com.hirup.app.ui.components.IndonesianFormat
import com.hirup.app.ui.components.ScoreRing
import com.hirup.app.ui.theme.ColorAccent
import com.hirup.app.ui.theme.ColorBrand
import com.hirup.app.ui.theme.ColorBrandEnd
import com.hirup.app.ui.theme.ColorBrandSoft
import com.hirup.app.ui.theme.ColorBrandSoft60
import com.hirup.app.ui.theme.ColorBrandSoft75
import com.hirup.app.ui.theme.ColorInk
import com.hirup.app.ui.theme.ColorInk2
import com.hirup.app.ui.theme.ColorInk3
import com.hirup.app.ui.theme.ColorOnBrand
import com.hirup.app.ui.theme.GlassBorder
import com.hirup.app.ui.theme.GlassSurface
import com.hirup.app.ui.theme.GlassSurfaceStrong
import com.hirup.app.ui.theme.GlassWhitePure
import com.hirup.app.ui.theme.HirupTextStyles
import com.hirup.app.ui.theme.ScoreFair
import com.hirup.app.ui.theme.ScoreFairInk
import com.hirup.app.ui.theme.ScoreGood
import com.hirup.app.ui.theme.ScoreGreat
import com.hirup.app.ui.theme.ScoreGreatInk
import com.hirup.app.ui.theme.ScoreGreatSoft
import com.hirup.app.ui.theme.ShadowBlue
import java.util.Locale

@Composable
fun HistoryScreen(
    state: HirupUiState,
    onSelectPeriod: (Int) -> Unit,
    onOpenLogSession: () -> Unit,
    onOpenAllSessions: () -> Unit,
    onScheduleReminder: (hour: Int, score: Int) -> Unit,
    onDeleteSession: (WorkoutSessionEntity) -> Unit
) {
    val scrollState = rememberScrollState()
    val summary = state.historySummary
    var periodMenuExpanded by remember { mutableStateOf(false) }
    val periodLabels = listOf("Minggu ini", "Bulan ini", "Semua")

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .statusBarsPadding()
                .padding(top = 10.dp, bottom = 172.dp)
        ) {
            // Header (Figma 16:966)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Riwayat",
                    style = HirupTextStyles.DisplayHero,
                    color = ColorInk,
                    modifier = Modifier.weight(1f)
                )
                Box {
                    Row(
                        modifier = Modifier
                            .defaultMinSize(minHeight = 44.dp)
                            .shadow(10.dp, CircleShape, ambientColor = ShadowBlue, spotColor = ShadowBlue)
                            .clip(CircleShape)
                            .background(GlassSurface)
                            .border(1.dp, GlassBorder, CircleShape)
                            .clickable(role = Role.DropdownList) { periodMenuExpanded = true }
                            .padding(start = 16.dp, end = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = periodLabels.getOrElse(state.selectedHistoryPeriod) { "Minggu ini" },
                            style = HirupTextStyles.LabelS,
                            color = ColorInk
                        )
                        Icon(
                            painter = painterResource(id = R.drawable.ic_chevron_down),
                            contentDescription = "Pilih periode",
                            tint = ColorInk2,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    DropdownMenu(
                        expanded = periodMenuExpanded,
                        onDismissRequest = { periodMenuExpanded = false }
                    ) {
                        periodLabels.forEachIndexed { idx, label ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = label,
                                        style = HirupTextStyles.LabelS,
                                        color = if (idx == state.selectedHistoryPeriod) ColorBrand else ColorInk
                                    )
                                },
                                onClick = {
                                    onSelectPeriod(idx)
                                    periodMenuExpanded = false
                                }
                            )
                        }
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 20.dp, top = 14.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 3 Stat Cards (Figma 16:973)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HistoryStatCard(
                        title = "Sesi",
                        number = (summary?.totalSessions ?: 0).toString(),
                        unit = "kali",
                        modifier = Modifier.weight(1f)
                    )
                    HistoryStatCard(
                        title = "Rata-rata",
                        number = if ((summary?.totalSessions ?: 0) > 0) summary!!.averageScore.toString() else "–",
                        unit = "skor",
                        modifier = Modifier.weight(1f)
                    )
                    HistoryStatCard(
                        title = "Jam sehat",
                        number = "${summary?.healthySessions ?: 0}/${summary?.totalSessions ?: 0}",
                        unit = null,
                        modifier = Modifier.weight(1f)
                    )
                }

                // Streak Banner (Figma 16:988) — fixed height across streak states
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(94.dp),
                    cornerRadius = 28.dp,
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(ScoreGreatSoft),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_flame),
                                contentDescription = null,
                                tint = ScoreGreat,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            val streak = summary?.healthyStreak ?: 0
                            Text(
                                text = if (streak > 0) "$streak sesi beruntun di jam sehat"
                                else "Mulai streak jam sehatmu",
                                style = HirupTextStyles.BodyMStrong,
                                color = ColorInk,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = summary?.streakSubtitle ?: "Catat sesi pertamamu lewat tombol +.",
                                style = HirupTextStyles.BodyS,
                                color = ColorInk3,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                // Weekly Chart Card (Figma 16:995) — fixed height
                if (summary != null) {
                    GlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(276.dp),
                        cornerRadius = 28.dp,
                        contentPadding = PaddingValues(18.dp)
                    ) {
                        Text(
                            text = "Jam terbaik vs sesimu",
                            style = HirupTextStyles.TitleM,
                            color = ColorInk
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        WeeklyComparisonChart(bars = summary.weeklyBars)
                        Spacer(modifier = Modifier.height(14.dp))

                        // Legend (Figma 16:1016)
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .width(10.dp)
                                            .height(14.dp)
                                            .clip(RoundedCornerShape(5.dp))
                                            .background(ColorBrandSoft75)
                                    )
                                    Text("Skor terbaik harian", style = HirupTextStyles.BodyS, color = ColorInk2)
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .clip(CircleShape)
                                            .background(ColorInk)
                                    )
                                    Text("Sesimu", style = HirupTextStyles.BodyS, color = ColorInk2)
                                }
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Canvas(modifier = Modifier.width(10.dp).height(14.dp)) {
                                    drawRoundRect(
                                        color = ColorAccent,
                                        cornerRadius = CornerRadius(5.dp.toPx(), 5.dp.toPx()),
                                        style = Stroke(
                                            width = 1.25.dp.toPx(),
                                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(5f, 4f), 0f)
                                        )
                                    )
                                }
                                Text("Prakiraan", style = HirupTextStyles.BodyS, color = ColorInk2)
                            }
                        }
                    }

                    // Recent Sessions Header (Figma 16:1048)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Sesi terakhir",
                            style = HirupTextStyles.TitleM,
                            color = ColorInk,
                            modifier = Modifier.weight(1f)
                        )
                        if (summary.filteredSessions.isNotEmpty()) {
                            Box(
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 40.dp)
                                    .clip(CircleShape)
                                    .clickable(role = Role.Button, onClick = onOpenAllSessions)
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Lihat semua",
                                    style = HirupTextStyles.LabelS,
                                    color = ColorBrand
                                )
                            }
                        }
                    }

                    if (summary.filteredSessions.isEmpty()) {
                        GlassCard(
                            modifier = Modifier.fillMaxWidth(),
                            cornerRadius = 24.dp,
                            onClick = onOpenLogSession
                        ) {
                            Text(
                                text = "Belum ada sesi tercatat",
                                style = HirupTextStyles.BodyMStrong,
                                color = ColorInk
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Ketuk tombol + untuk mencatat latihanmu dan melihat skor kualitas udara saat sesi berlangsung.",
                                style = HirupTextStyles.BodyS,
                                color = ColorInk3
                            )
                        }
                    } else {
                        summary.filteredSessions.take(5).forEach { session ->
                            SessionItemCard(session = session)
                        }
                    }
                }
            }
        }

        // FAB Log Session (Figma 16:1111) positioned cleanly above FloatingNav
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .navigationBarsPadding()
                .padding(end = 20.dp, bottom = 104.dp)
                .size(56.dp)
                .shadow(
                    elevation = 16.dp,
                    shape = CircleShape,
                    ambientColor = ColorBrand.copy(alpha = 0.5f),
                    spotColor = ColorBrand.copy(alpha = 0.5f)
                )
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(
                        colors = listOf(ColorBrand, ColorBrandEnd),
                        start = Offset(0f, 0f),
                        end = Offset(150f, 130f)
                    )
                )
                .semantics { contentDescription = "Catat sesi olahraga baru" }
                .clickable(role = Role.Button, onClick = onOpenLogSession),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_plus),
                contentDescription = null,
                tint = ColorOnBrand,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

@Composable
private fun HistoryStatCard(
    title: String,
    number: String,
    unit: String?,
    modifier: Modifier = Modifier
) {
    GlassCard(
        modifier = modifier.height(88.dp),
        cornerRadius = 22.dp,
        surfaceColor = GlassSurfaceStrong,
        contentPadding = PaddingValues(14.dp)
    ) {
        Text(
            text = title,
            style = HirupTextStyles.Caption,
            color = ColorInk3,
            maxLines = 1
        )
        Spacer(modifier = Modifier.height(4.dp))
        Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = number,
                style = HirupTextStyles.NumberM,
                color = ColorInk,
                maxLines = 1
            )
            if (unit != null) {
                Text(
                    text = unit,
                    style = HirupTextStyles.BodyS,
                    color = ColorInk2,
                    modifier = Modifier.padding(bottom = 3.dp),
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun WeeklyComparisonChart(bars: List<DailyChartBar>) {
    val barMaxHeight = 112.dp
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom
    ) {
        bars.forEach { item ->
            val bestFrac = (item.bestScore / 100f).coerceIn(0.25f, 1f)
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .height(barMaxHeight)
                        .width(26.dp),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    val barHeight = barMaxHeight * bestFrac
                    if (item.isForecast) {
                        Canvas(
                            modifier = Modifier
                                .width(26.dp)
                                .height(barHeight)
                        ) {
                            drawRoundRect(
                                color = ColorAccent,
                                cornerRadius = CornerRadius(13.dp.toPx(), 13.dp.toPx()),
                                style = Stroke(
                                    width = 1.4.dp.toPx(),
                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f)
                                )
                            )
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .width(26.dp)
                                .height(barHeight)
                                .clip(CircleShape)
                                .background(if (item.isToday) ColorBrand else ColorBrandSoft75)
                        )
                    }

                    // Session marker dot (Figma 16:999, 16:1004, 16:1007, 16:1010)
                    item.sessionScore?.let { sScore ->
                        val sFrac = (sScore / 100f).coerceIn(0.15f, 0.96f)
                        val dotOffsetY = -(barMaxHeight * sFrac) + 7.dp
                        val dotColor = when (ScoreLevel.fromScore(sScore)) {
                            ScoreLevel.GREAT -> ScoreGreat
                            ScoreLevel.GOOD -> ScoreGood
                            ScoreLevel.FAIR -> ScoreFair
                        }
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .offset(y = dotOffsetY)
                                .size(15.dp)
                                .clip(CircleShape)
                                .background(GlassWhitePure)
                                .padding(2.5.dp)
                                .clip(CircleShape)
                                .background(dotColor)
                        )
                    }
                }

                Text(
                    text = item.dayLabel,
                    style = if (item.isToday) HirupTextStyles.LabelS else HirupTextStyles.Caption,
                    color = if (item.isToday) ColorInk else ColorInk3
                )
            }
        }
    }
}

@Composable
fun SessionItemCard(
    session: WorkoutSessionEntity,
    modifier: Modifier = Modifier
) {
    GlassCard(
        modifier = modifier.fillMaxWidth(),
        cornerRadius = 24.dp,
        contentPadding = PaddingValues(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(ColorBrandSoft60),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_run),
                    contentDescription = null,
                    tint = ColorInk,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(1.dp)
            ) {
                Text(
                    text = IndonesianFormat.formatShortDate(session.date),
                    style = HirupTextStyles.BodyMStrong,
                    color = ColorInk,
                    maxLines = 1
                )
                Text(
                    text = String.format(
                        Locale.US,
                        "%02d.%02d–%02d.%02d · %d mnt",
                        session.startHour, session.startMinute,
                        session.endHour, session.endMinute,
                        session.durationMinutes
                    ),
                    style = HirupTextStyles.BodyS,
                    color = ColorInk3,
                    maxLines = 1
                )
                val isHighExposure = session.sessionScore < 60
                Text(
                    text = if (isHighExposure) "${session.percentageOfBest}% · paparan tinggi"
                    else "${session.percentageOfBest}% dari jam terbaik",
                    style = HirupTextStyles.BodyS,
                    color = if (isHighExposure) ScoreFairInk else ScoreGreatInk,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            ScoreRing(
                score = session.sessionScore,
                size = 48.dp,
                useBodyText = true
            )
        }
    }
}
