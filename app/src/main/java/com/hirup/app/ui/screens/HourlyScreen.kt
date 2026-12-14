package com.hirup.app.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.hirup.app.R
import com.hirup.app.domain.SportScoreCalculator
import com.hirup.app.domain.model.HirupUiState
import com.hirup.app.domain.model.ScoredHour
import com.hirup.app.ui.components.GlassCard
import com.hirup.app.ui.components.GlassIconButton
import com.hirup.app.ui.components.HirupChip
import com.hirup.app.ui.components.IndonesianFormat
import com.hirup.app.ui.components.LocationRequiredCard
import com.hirup.app.ui.components.PillAction
import com.hirup.app.ui.components.ScoreBadge
import com.hirup.app.ui.components.semanticInkForScore
import com.hirup.app.ui.theme.ColorBrand
import com.hirup.app.ui.theme.ColorBrandSoft60
import com.hirup.app.ui.theme.ColorBrandSoft80
import com.hirup.app.ui.theme.ColorInk
import com.hirup.app.ui.theme.ColorInk2
import com.hirup.app.ui.theme.ColorInk3
import com.hirup.app.ui.theme.ColorOnBrand
import com.hirup.app.ui.theme.GlassWhitePure
import com.hirup.app.ui.theme.HirupTextStyles
import java.time.LocalTime
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun HourlyScreen(
    state: HirupUiState,
    onOpenLocationPicker: () -> Unit,
    onRequestLocation: () -> Unit,
    onOpenAddLocation: () -> Unit,
    onOpenScoreInfo: () -> Unit,
    onSelectDayTab: (Int) -> Unit,
    onSelectHour: (Int) -> Unit,
    onSelectInterval: (Int) -> Unit,
    onScheduleReminder: (hour: Int, score: Int) -> Unit
) {
    val scrollState = rememberScrollState()
    val activeDay = if (state.selectedHourlyDayTab == 0) state.todaySummary else state.tomorrowSummary
    val hours = activeDay?.hours.orEmpty()
    val selectedHour = hours.firstOrNull { it.hour == state.selectedHourlyHour }
        ?: activeDay?.bestHour
        ?: hours.firstOrNull()
    val bestWindowStart = remember(hours, state.selectedHourlyInterval) {
        if (hours.isNotEmpty()) SportScoreCalculator.findBestWindowStart(hours, state.selectedHourlyInterval)
        else null
    }
    val nowHour = LocalTime.now().hour
    var intervalMenuExpanded by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .statusBarsPadding()
            .padding(top = 8.dp, bottom = 120.dp)
    ) {
        // Header (Figma 16:789)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            GlassIconButton(
                iconRes = R.drawable.ic_pin,
                contentDescription = "Ganti lokasi",
                onClick = onOpenLocationPicker
            )
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Skor per jam",
                    style = HirupTextStyles.TitleL,
                    color = ColorInk,
                    maxLines = 1
                )
                Text(
                    text = "${state.primaryLocation?.name ?: "Belum ada lokasi"} · ${IndonesianFormat.formatShortDate(activeDay?.date)}",
                    style = HirupTextStyles.BodyS,
                    color = ColorInk3,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            GlassIconButton(
                iconRes = R.drawable.ic_info,
                contentDescription = "Penjelasan bobot skor",
                onClick = onOpenScoreInfo
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 20.dp, top = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (state.primaryLocation == null) {
                LocationRequiredCard(
                    message = state.locationErrorMessage,
                    onEnableLocation = onRequestLocation,
                    onAddManualLocation = onOpenAddLocation
                )
            } else {
            // Day Tabs (Figma 16:807)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                HirupChip(
                    label = "Hari ini",
                    selected = state.selectedHourlyDayTab == 0,
                    onClick = { onSelectDayTab(0) }
                )
                HirupChip(
                    label = "Besok",
                    selected = state.selectedHourlyDayTab == 1,
                    onClick = { onSelectDayTab(1) }
                )
            }

            // Score Chart Card (Figma 16:812) — strictly fixed height across tabs & data changes
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(362.dp),
                cornerRadius = 28.dp,
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = (activeDay?.bestHour?.totalScore ?: 0).toString(),
                                style = HirupTextStyles.DisplayL,
                                color = ColorInk
                            )
                            Text(
                                text = "tertinggi",
                                style = HirupTextStyles.BodyS,
                                color = ColorInk2,
                                modifier = Modifier.padding(bottom = 5.dp)
                            )
                        }
                        val bestStart = bestWindowStart?.hour ?: 17
                        val bestEnd = (bestStart + state.selectedHourlyInterval).coerceAtMost(23)
                        Text(
                            text = String.format(Locale.US, "Terbaik %02d.00–%02d.00", bestStart, bestEnd),
                            style = HirupTextStyles.BodyS,
                            color = ColorInk3
                        )
                    }

                    // Duration interval dropdown pill (Figma 16:819)
                    Box {
                        Row(
                            modifier = Modifier
                                .defaultMinSize(minHeight = 44.dp)
                                .clip(CircleShape)
                                .background(GlassWhitePure)
                                .clickable(role = Role.DropdownList) { intervalMenuExpanded = true }
                                .padding(start = 14.dp, end = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "${state.selectedHourlyInterval} jam",
                                style = HirupTextStyles.LabelS,
                                color = ColorInk
                            )
                            Icon(
                                painter = painterResource(id = R.drawable.ic_chevron_down),
                                contentDescription = "Pilih durasi interval",
                                tint = ColorInk2,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        DropdownMenu(
                            expanded = intervalMenuExpanded,
                            onDismissRequest = { intervalMenuExpanded = false }
                        ) {
                            listOf(1, 2, 3).forEach { interval ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = "$interval jam",
                                            style = HirupTextStyles.LabelS,
                                            color = if (interval == state.selectedHourlyInterval) ColorBrand else ColorInk
                                        )
                                    },
                                    onClick = {
                                        onSelectInterval(interval)
                                        intervalMenuExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Interactive Bar Chart (Figma 16:823)
                if (hours.isNotEmpty() && selectedHour != null) {
                    InteractiveHourlyBarChart(
                        hours = hours,
                        selectedHour = selectedHour,
                        currentHour = if (state.selectedHourlyDayTab == 0) nowHour else -1,
                        onSelectHour = onSelectHour
                    )
                }

                Spacer(modifier = Modifier.weight(1f))

                // Legend (Figma 16:850)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        ChartLegendDot(color = ColorBrandSoft80, label = "Skor per jam")
                        ChartLegendDot(color = ColorBrand, label = "Jam terpilih")
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Canvas(modifier = Modifier.width(14.dp).height(2.dp)) {
                            drawLine(
                                color = ColorInk3,
                                start = Offset(0f, size.height / 2f),
                                end = Offset(size.width, size.height / 2f),
                                strokeWidth = 3f,
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(5f, 4f), 0f)
                            )
                        }
                        Text(
                            text = "Batas oke (60)",
                            style = HirupTextStyles.BodyS,
                            color = ColorInk2
                        )
                    }
                }
            }

            // Factors section (Figma 16:860)
            if (selectedHour != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Faktor jam ${selectedHour.formattedHour()}",
                        style = HirupTextStyles.TitleM,
                        color = ColorInk,
                        modifier = Modifier.weight(1f)
                    )
                    ScoreBadge(level = selectedHour.level)
                }

                // Asymmetric Factor Bento Grid (Figma 16:865) — fixed height so cards never resize
                val pm25Trend = buildPm25Window(hours, selectedHour)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(352.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Left tall card: Air (Figma 16:866)
                    GlassCard(
                        modifier = Modifier
                            .weight(1.22f)
                            .fillMaxHeight(),
                        cornerRadius = 28.dp,
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 18.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(ColorBrandSoft60),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_wind),
                                contentDescription = null,
                                tint = ColorInk,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(text = "Udara", style = HirupTextStyles.LabelS, color = ColorInk2)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(text = "AQI ${selectedHour.usAqi}", style = HirupTextStyles.NumberM, color = ColorInk)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "PM2.5 ${selectedHour.pm25.roundToInt()} µg/m³",
                            style = HirupTextStyles.BodyS,
                            color = ColorInk3
                        )
                        Spacer(modifier = Modifier.weight(1f))
                        Spacer(modifier = Modifier.height(10.dp))

                        // 6-bar PM2.5 trend (Figma 16:875)
                        val maxPm = (pm25Trend.maxOfOrNull { it.pm25 } ?: 25.0).coerceAtLeast(10.0)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.Bottom
                        ) {
                            pm25Trend.forEach { item ->
                                val hFrac = (item.pm25 / maxPm).toFloat().coerceIn(0.3f, 1f)
                                val isSel = item.hour == selectedHour.hour
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight(hFrac)
                                        .clip(CircleShape)
                                        .background(if (isSel) ColorBrand else ColorBrandSoft80)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Sub-skor ${selectedHour.airSubScore}",
                            style = HirupTextStyles.LabelS,
                            color = semanticInkForScore(selectedHour.airSubScore)
                        )
                    }

                    // Right stacked column: Temperature + Rain (Figma 16:883)
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Temperature (Figma 16:884)
                        GlassCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            cornerRadius = 28.dp,
                            contentPadding = PaddingValues(16.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(ColorBrandSoft60),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        painter = painterResource(id = R.drawable.ic_thermo),
                                        contentDescription = null,
                                        tint = ColorInk,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Text(text = "Suhu", style = HirupTextStyles.LabelS, color = ColorInk2)
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "${selectedHour.apparentTemp.roundToInt()}°C",
                                style = HirupTextStyles.NumberM,
                                color = ColorInk,
                                maxLines = 1
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Terasa · lembap ${selectedHour.humidity}%",
                                style = HirupTextStyles.BodyS,
                                color = ColorInk3,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.weight(1f))
                            Text(
                                text = "Sub-skor ${selectedHour.heatSubScore}",
                                style = HirupTextStyles.LabelS,
                                color = semanticInkForScore(selectedHour.heatSubScore)
                            )
                        }

                        // Rain (Figma 16:893)
                        GlassCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            cornerRadius = 28.dp,
                            contentPadding = PaddingValues(16.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(ColorBrandSoft60),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        painter = painterResource(id = R.drawable.ic_rain),
                                        contentDescription = null,
                                        tint = ColorInk,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Text(text = "Hujan", style = HirupTextStyles.LabelS, color = ColorInk2)
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "${selectedHour.precipProb}%",
                                style = HirupTextStyles.NumberM,
                                color = ColorInk,
                                maxLines = 1
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            val mmStr = if (selectedHour.precipMm < 0.05) "0 mm"
                            else String.format(Locale.US, "%.1f mm", selectedHour.precipMm)
                            Text(
                                text = "Peluang · $mmStr",
                                style = HirupTextStyles.BodyS,
                                color = ColorInk3,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.weight(1f))
                            Text(
                                text = "Sub-skor ${selectedHour.rainSubScore}",
                                style = HirupTextStyles.LabelS,
                                color = semanticInkForScore(selectedHour.rainSubScore)
                            )
                        }
                    }
                }

                // UV Wide Card (Figma 16:905) — fixed height across UV advice lengths
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(88.dp),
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
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(ColorBrandSoft60),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_sun),
                                contentDescription = null,
                                tint = ColorInk,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "UV indeks ${selectedHour.uvIndex.roundToInt()}",
                                style = HirupTextStyles.BodyMStrong,
                                color = ColorInk,
                                maxLines = 1
                            )
                            Text(
                                text = selectedHour.uvAdvice,
                                style = HirupTextStyles.BodyS,
                                color = ColorInk3,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Text(
                            text = selectedHour.uvSubScore.toString(),
                            style = HirupTextStyles.TitleM,
                            color = semanticInkForScore(selectedHour.uvSubScore)
                        )
                    }
                }

                // Explanation note (Figma 16:921)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_info),
                        contentDescription = null,
                        tint = ColorInk3,
                        modifier = Modifier
                            .padding(top = 1.dp)
                            .size(18.dp)
                    )
                    Text(
                        text = selectedHour.factorExplanation,
                        style = HirupTextStyles.BodyS,
                        color = ColorInk2,
                        modifier = Modifier.weight(1f)
                    )
                }

                // PillAction CTA (Figma 16:927)
                val reminderHour = activeDay?.bestHour ?: selectedHour
                PillAction(
                    label = "Ingatkan saya jam ${reminderHour.formattedReminderTime()}",
                    iconRes = R.drawable.ic_bell,
                    onClick = { onScheduleReminder(reminderHour.hour, reminderHour.totalScore) }
                )
            }
            }
        }
    }
}

@Composable
private fun InteractiveHourlyBarChart(
    hours: List<ScoredHour>,
    selectedHour: ScoredHour,
    currentHour: Int,
    onSelectHour: (Int) -> Unit
) {
    val selectedIndex = hours.indexOfFirst { it.hour == selectedHour.hour }.coerceAtLeast(0)
    val chartAreaHeight = 128.dp

    Column(modifier = Modifier.fillMaxWidth()) {
        // Tooltip row aligned dynamically over selected bar
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(30.dp)
        ) {
            val fraction = if (hours.size <= 1) 0.5f else selectedIndex.toFloat() / (hours.size - 1).toFloat()
            val tooltipWidth = 84.dp
            val rawOffset = (maxWidth - tooltipWidth) * fraction
            Box(
                modifier = Modifier
                    .offset(x = rawOffset.coerceIn(0.dp, (maxWidth - tooltipWidth).coerceAtLeast(0.dp)))
                    .clip(CircleShape)
                    .background(ColorInk)
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "${selectedHour.formattedHour()} · ${selectedHour.totalScore}",
                    style = HirupTextStyles.Caption,
                    color = ColorOnBrand,
                    maxLines = 1
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Bars + dashed Batas oke (60) line
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(chartAreaHeight)
        ) {
            // Dashed line at score = 60 (40% from top)
            Canvas(modifier = Modifier.fillMaxSize()) {
                val y = size.height * (1f - 0.60f)
                drawLine(
                    color = ColorInk3.copy(alpha = 0.6f),
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 2.5f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)
                )
            }

            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                hours.forEach { h ->
                    val isSelected = h.hour == selectedHour.hour
                    val isNow = h.hour == currentHour
                    val frac = (h.totalScore / 100f).coerceIn(0.18f, 1f)

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clickable(role = Role.Button) { onSelectHour(h.hour) },
                        contentAlignment = Alignment.BottomCenter
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .fillMaxHeight(frac)
                                .clip(CircleShape)
                                .background(
                                    when {
                                        isSelected -> ColorBrand
                                        isNow -> GlassWhitePure
                                        else -> ColorBrandSoft80
                                    }
                                )
                                .then(
                                    if (isNow && !isSelected) {
                                        Modifier.border(1.5.dp, ColorInk, CircleShape)
                                    } else {
                                        Modifier
                                    }
                                )
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Axis tick labels — fixed height so bold selected tick never shifts layout
        val ticks = buildAxisTicks(hours)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            ticks.forEach { tick ->
                val isSelectedTick = tick == selectedHour.formattedHourShort()
                Text(
                    text = tick,
                    style = if (isSelectedTick) HirupTextStyles.LabelS else HirupTextStyles.Caption,
                    color = if (isSelectedTick) ColorInk else ColorInk3
                )
            }
        }

        // Fixed-height slot for "Sekarang" marker so switching Hari ini <-> Besok never changes card height
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(18.dp)
                .padding(top = 2.dp)
        ) {
            if (currentHour >= 0 && hours.any { it.hour == currentHour }) {
                val nowIdx = hours.indexOfFirst { it.hour == currentHour }
                val frac = if (hours.size <= 1) 0f else nowIdx.toFloat() / (hours.size - 1).toFloat()
                val labelW = 64.dp
                val xOff = ((maxWidth - labelW) * frac).coerceIn(0.dp, (maxWidth - labelW).coerceAtLeast(0.dp))
                Text(
                    text = "Sekarang",
                    style = HirupTextStyles.Caption,
                    color = ColorInk,
                    modifier = Modifier.offset(x = xOff)
                )
            }
        }
    }
}

@Composable
private fun ChartLegendDot(color: androidx.compose.ui.graphics.Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(text = label, style = HirupTextStyles.BodyS, color = ColorInk2)
    }
}

private fun buildPm25Window(hours: List<ScoredHour>, selected: ScoredHour): List<ScoredHour> {
    if (hours.size <= 6) return hours
    val idx = hours.indexOfFirst { it.hour == selected.hour }.coerceAtLeast(0)
    val start = (idx - 4).coerceIn(0, (hours.size - 6).coerceAtLeast(0))
    return hours.subList(start, (start + 6).coerceAtMost(hours.size))
}
