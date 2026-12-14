package com.hirup.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.hirup.app.R
import com.hirup.app.data.local.entity.AppNotificationEntity
import com.hirup.app.data.local.entity.SavedLocationEntity
import com.hirup.app.data.local.entity.WorkoutSessionEntity
import com.hirup.app.data.remote.dto.GeocodingResponse
import com.hirup.app.domain.model.ActiveReminder
import com.hirup.app.domain.model.ActivityType
import com.hirup.app.ui.components.HirupChip
import com.hirup.app.ui.components.HirupPrimaryButton
import com.hirup.app.ui.components.IndonesianFormat
import com.hirup.app.ui.theme.BgTop
import com.hirup.app.ui.theme.ColorBrand
import com.hirup.app.ui.theme.ColorBrandSoft
import com.hirup.app.ui.theme.ColorBrandSoft60
import com.hirup.app.ui.theme.ColorInk
import com.hirup.app.ui.theme.ColorInk2
import com.hirup.app.ui.theme.ColorInk3
import com.hirup.app.ui.theme.ColorOnBrand
import com.hirup.app.ui.theme.GlassWhitePure
import com.hirup.app.ui.theme.HirupTextStyles
import com.hirup.app.ui.theme.ScoreFair
import com.hirup.app.ui.theme.ScoreFairInk
import com.hirup.app.ui.theme.ScoreFairSoft
import com.hirup.app.ui.theme.ScoreGood
import com.hirup.app.ui.theme.ScoreGoodInk
import com.hirup.app.ui.theme.ScoreGoodSoft
import com.hirup.app.ui.theme.ScoreGreat
import com.hirup.app.ui.theme.ScoreGreatInk
import com.hirup.app.ui.theme.ScoreGreatSoft
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt

/**
 * Shared draggable bottom sheet with a uniform height across all modals in Hirup.
 * Slides up from the bottom, supports dragging down to dismiss, scrim tap, and close button.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HirupBottomSheet(
    title: String,
    subtitle: String? = null,
    fitContent: Boolean = false,
    onDismiss: () -> Unit,
    footer: (@Composable (dismissWithAction: (() -> Unit) -> Unit) -> Unit)? = null,
    content: @Composable ColumnScope.(dismissWithAction: (() -> Unit) -> Unit) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()
    val screenHeight = LocalConfiguration.current.screenHeightDp.dp
    val uniformSheetHeight = (screenHeight * 0.62f).coerceIn(480.dp, 580.dp)
    val maxFitHeight = screenHeight * 0.88f

    val dismissWithAction: (() -> Unit) -> Unit = { afterDismiss ->
        scope.launch {
            sheetState.hide()
        }.invokeOnCompletion {
            onDismiss()
            afterDismiss()
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
        containerColor = GlassWhitePure,
        scrimColor = ColorInk.copy(alpha = 0.42f),
        dragHandle = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp, bottom = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .width(44.dp)
                        .height(5.dp)
                        .clip(CircleShape)
                        .background(ColorInk3.copy(alpha = 0.25f))
                )
            }
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .then(
                    if (fitContent) {
                        Modifier.heightIn(min = uniformSheetHeight, max = maxFitHeight)
                    } else {
                        Modifier.height(uniformSheetHeight)
                    }
                )
                .navigationBarsPadding()
                .padding(horizontal = 22.dp)
        ) {
            // Sheet Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp, bottom = 14.dp),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = title,
                        style = HirupTextStyles.TitleL,
                        color = ColorInk
                    )
                    if (!subtitle.isNullOrBlank()) {
                        Text(
                            text = subtitle,
                            style = HirupTextStyles.BodyS,
                            color = ColorInk3
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(BgTop.copy(alpha = 0.75f))
                        .border(1.dp, ColorInk.copy(alpha = 0.06f), CircleShape)
                        .clickable(role = Role.Button) { dismissWithAction {} },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "✕",
                        style = HirupTextStyles.LabelS,
                        color = ColorInk2
                    )
                }
            }

            HorizontalDivider(
                thickness = 1.dp,
                color = ColorInk.copy(alpha = 0.06f)
            )

            // Body container (uniform fixed height or wrap-to-fit content)
            Column(
                modifier = Modifier
                    .then(if (fitContent) Modifier.weight(1f, fill = false) else Modifier.weight(1f))
                    .fillMaxWidth()
                    .padding(top = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                content(dismissWithAction)
            }

            if (footer != null) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp, bottom = 16.dp)
                ) {
                    footer(dismissWithAction)
                }
            } else {
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun SheetSecondaryButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
            .clip(CircleShape)
            .background(BgTop.copy(alpha = 0.7f))
            .border(1.dp, ColorInk.copy(alpha = 0.08f), CircleShape)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = HirupTextStyles.BodyMStrong,
            color = ColorInk2
        )
    }
}

@Composable
fun LocationPickerDialog(
    locations: List<SavedLocationEntity>,
    onSelectLocation: (Long) -> Unit,
    onUseGps: () -> Unit,
    onAddLocationClick: () -> Unit,
    onDeleteLocation: (SavedLocationEntity) -> Unit,
    onDismiss: () -> Unit
) {
    HirupBottomSheet(
        title = "Pilih lokasi",
        subtitle = "Perbarui GPS atau pilih dari lokasi tersimpan",
        onDismiss = onDismiss,
        footer = { dismissWithAction ->
            HirupPrimaryButton(
                label = "+ Tambah lokasi",
                onClick = { dismissWithAction { onAddLocationClick() } }
            )
        }
    ) { dismissWithAction ->
        // GPS refresh card
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(BgTop)
                .border(1.dp, ColorBrandSoft60, RoundedCornerShape(20.dp))
                .clickable {
                    dismissWithAction { onUseGps() }
                }
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(GlassWhitePure),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_pin),
                    contentDescription = null,
                    tint = ColorBrand,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text("Perbarui lokasi GPS saat ini", style = HirupTextStyles.BodyMStrong, color = ColorBrand)
                Text("Gunakan koordinat GPS perangkat", style = HirupTextStyles.BodyS, color = ColorInk3)
            }
        }

        if (locations.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Belum ada lokasi tersimpan. Aktifkan GPS atau tambahkan lokasi manual.",
                    style = HirupTextStyles.BodyS,
                    color = ColorInk3
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 8.dp)
            ) {
                items(locations, key = { it.id }) { loc ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(if (loc.isPrimary) ColorBrandSoft.copy(alpha = 0.25f) else BgTop.copy(alpha = 0.4f))
                            .border(
                                width = 1.dp,
                                color = if (loc.isPrimary) ColorBrandSoft else ColorInk.copy(alpha = 0.05f),
                                shape = RoundedCornerShape(18.dp)
                            )
                            .clickable {
                                dismissWithAction { onSelectLocation(loc.id) }
                            }
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(loc.name, style = HirupTextStyles.BodyMStrong, color = ColorInk)
                            Text(
                                loc.subtitle,
                                style = HirupTextStyles.BodyS,
                                color = ColorInk3,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (loc.isPrimary) {
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(ColorBrandSoft)
                                    .padding(horizontal = 10.dp, vertical = 3.dp)
                            ) {
                                Text("Utama", style = HirupTextStyles.Caption, color = ColorBrand)
                            }
                        } else if (locations.size > 1) {
                            Text(
                                text = "Hapus",
                                style = HirupTextStyles.Caption,
                                color = ScoreFair,
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable { onDeleteLocation(loc) }
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AddLocationSearchDialog(
    isSearching: Boolean,
    results: List<GeocodingResponse.GeocodingResult>,
    onQueryChange: (String) -> Unit,
    onSelectResult: (GeocodingResponse.GeocodingResult) -> Unit,
    onDismiss: () -> Unit
) {
    var query by remember { mutableStateOf("") }

    HirupBottomSheet(
        title = "Tambah lokasi",
        subtitle = "Cari kampus, stadion, taman, tempat, atau kota",
        onDismiss = onDismiss,
        footer = { dismissWithAction ->
            SheetSecondaryButton(
                label = "Batal",
                onClick = { dismissWithAction {} }
            )
        }
    ) { dismissWithAction ->
        OutlinedTextField(
            value = query,
            onValueChange = {
                query = it
                onQueryChange(it)
            },
            singleLine = true,
            placeholder = { Text("Mis. BINUS University, GBK, Senayan, Bandung", style = HirupTextStyles.BodyS) },
            shape = RoundedCornerShape(18.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = ColorBrand,
                unfocusedBorderColor = ColorInk3.copy(alpha = 0.25f),
                focusedContainerColor = BgTop.copy(alpha = 0.35f),
                unfocusedContainerColor = BgTop.copy(alpha = 0.35f)
            ),
            modifier = Modifier.fillMaxWidth()
        )

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            if (isSearching) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = ColorBrand, strokeWidth = 2.5.dp, modifier = Modifier.size(30.dp))
                }
            } else if (results.isEmpty() && query.trim().length >= 2) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Tidak ada lokasi ditemukan untuk \"$query\".",
                        style = HirupTextStyles.BodyS,
                        color = ColorInk3
                    )
                }
            } else if (results.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Ketik nama tempat, kampus, stadion, atau kota (min. 2 huruf).",
                        style = HirupTextStyles.BodyS,
                        color = ColorInk3
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 8.dp)
                ) {
                    itemsIndexed(results, key = { idx, item -> "${item.id}_$idx" }) { _, item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .background(BgTop.copy(alpha = 0.55f))
                                .clickable {
                                    dismissWithAction { onSelectResult(item) }
                                }
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_pin),
                                contentDescription = null,
                                tint = ColorBrand,
                                modifier = Modifier.size(18.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.name ?: "Lokasi", style = HirupTextStyles.BodyMStrong, color = ColorInk)
                                Text(item.buildSubtitle(), style = HirupTextStyles.BodyS, color = ColorInk3)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LogWorkoutSessionDialog(
    locations: List<SavedLocationEntity>,
    defaultActivity: String,
    defaultLocationId: Long,
    editingSession: WorkoutSessionEntity? = null,
    onSave: (
        isoDate: String,
        startHour: Int,
        startMinute: Int,
        endHour: Int,
        endMinute: Int,
        activityCode: String,
        locationId: Long
    ) -> Unit,
    onDismiss: () -> Unit
) {
    val isEditing = editingSession != null
    val today = remember { LocalDate.now() }
    val dateOptions = remember(editingSession?.id) {
        val base = (0..2).map { offset ->
            val d = today.minusDays(offset.toLong())
            val iso = d.format(DateTimeFormatter.ISO_LOCAL_DATE)
            val label = when (offset) {
                0 -> "Hari ini"
                1 -> "Kemarin"
                else -> IndonesianFormat.formatShortDate(iso)
            }
            iso to label
        }.toMutableList()
        if (editingSession != null && base.none { it.first == editingSession.date }) {
            base.add(0, editingSession.date to IndonesianFormat.formatShortDate(editingSession.date))
        }
        base.toList()
    }

    val initialDateIdx = remember(editingSession?.id, dateOptions) {
        if (editingSession != null) {
            dateOptions.indexOfFirst { it.first == editingSession.date }.coerceAtLeast(0)
        } else 0
    }
    val initialLocationId = remember(editingSession?.id, locations, defaultLocationId) {
        if (editingSession != null) {
            locations.firstOrNull { it.name.equals(editingSession.locationName, ignoreCase = true) }?.id
                ?: if (defaultLocationId > 0) defaultLocationId else locations.firstOrNull()?.id ?: 0L
        } else {
            if (defaultLocationId > 0) defaultLocationId else locations.firstOrNull()?.id ?: 0L
        }
    }

    var selectedDateIndex by remember(editingSession?.id) { mutableIntStateOf(initialDateIdx) }
    var startHour by remember(editingSession?.id) { mutableIntStateOf(editingSession?.startHour ?: 17) }
    var startMinute by remember(editingSession?.id) { mutableIntStateOf(editingSession?.startMinute ?: 0) }
    var durationMinutes by remember(editingSession?.id) {
        mutableIntStateOf((editingSession?.durationMinutes ?: 45).coerceIn(15, 180))
    }
    var selectedActivity by remember(editingSession?.id) {
        mutableStateOf(editingSession?.activityType ?: defaultActivity)
    }
    var selectedLocationId by remember(editingSession?.id) { mutableStateOf(initialLocationId) }

    val endTotalMin = (startHour * 60 + startMinute + durationMinutes) % (24 * 60)
    val endHour = endTotalMin / 60
    val endMinute = endTotalMin % 60

    HirupBottomSheet(
        title = if (isEditing) "Edit sesi olahraga" else "Catat sesi olahraga",
        subtitle = "Skor sesi & % jam terbaik dihitung otomatis",
        fitContent = true,
        onDismiss = onDismiss,
        footer = { dismissWithAction ->
            HirupPrimaryButton(
                label = if (isEditing) "Simpan perubahan" else "Simpan sesi",
                onClick = {
                    val iso = dateOptions.getOrElse(selectedDateIndex) { dateOptions.first() }.first
                    dismissWithAction {
                        onSave(iso, startHour, startMinute, endHour, endMinute, selectedActivity, selectedLocationId)
                    }
                }
            )
        }
    ) { _ ->
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Date selector
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Tanggal", style = HirupTextStyles.LabelS, color = ColorInk2)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    dateOptions.take(3).forEachIndexed { idx, pair ->
                        HirupChip(
                            label = pair.second,
                            selected = selectedDateIndex == idx,
                            onClick = { selectedDateIndex = idx }
                        )
                    }
                }
            }

            // Start time & duration
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Waktu latihan", style = HirupTextStyles.LabelS, color = ColorInk2)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(BgTop.copy(alpha = 0.7f))
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("Mulai", style = HirupTextStyles.Caption, color = ColorInk3)
                        Text(
                            String.format(Locale.US, "%02d.%02d", startHour, startMinute),
                            style = HirupTextStyles.TitleL,
                            color = ColorInk
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        TimeStepButton("-") {
                            val total = ((startHour * 60 + startMinute - 15) + 1440) % 1440
                            startHour = total / 60
                            startMinute = total % 60
                        }
                        TimeStepButton("+") {
                            val total = (startHour * 60 + startMinute + 15) % 1440
                            startHour = total / 60
                            startMinute = total % 60
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(BgTop.copy(alpha = 0.7f))
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            "Durasi (selesai ${String.format(Locale.US, "%02d.%02d", endHour, endMinute)})",
                            style = HirupTextStyles.Caption,
                            color = ColorInk3
                        )
                        Text("$durationMinutes mnt", style = HirupTextStyles.TitleL, color = ColorInk)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        TimeStepButton("-") {
                            durationMinutes = (durationMinutes - 10).coerceAtLeast(15)
                        }
                        TimeStepButton("+") {
                            durationMinutes = (durationMinutes + 10).coerceAtMost(180)
                        }
                    }
                }
            }

            // Activity selector
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Aktivitas", style = HirupTextStyles.LabelS, color = ColorInk2)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ActivityType.entries.forEach { act ->
                        HirupChip(
                            label = act.displayName,
                            selected = selectedActivity == act.code,
                            onClick = { selectedActivity = act.code }
                        )
                    }
                }
            }

            // Location selector
            if (locations.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Lokasi", style = HirupTextStyles.LabelS, color = ColorInk2)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        locations.take(3).forEach { loc ->
                            HirupChip(
                                label = loc.name,
                                selected = selectedLocationId == loc.id,
                                onClick = { selectedLocationId = loc.id }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
        }
    }
}

@Composable
private fun TimeStepButton(label: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(36.dp)
            .clip(CircleShape)
            .background(GlassWhitePure)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(text = label, style = HirupTextStyles.TitleM, color = ColorBrand)
    }
}

@Composable
fun ActiveHoursDialog(
    initialStart: Int,
    initialEnd: Int,
    onSave: (Int, Int) -> Unit,
    onDismiss: () -> Unit
) {
    var range by remember { mutableStateOf(initialStart.toFloat()..initialEnd.toFloat()) }

    HirupBottomSheet(
        title = "Atur jam aktif",
        subtitle = "Hirup hanya merekomendasikan jam di rentang ini",
        onDismiss = onDismiss,
        footer = { dismissWithAction ->
            HirupPrimaryButton(
                label = "Simpan jam aktif",
                onClick = {
                    dismissWithAction {
                        onSave(range.start.roundToInt(), range.endInclusive.roundToInt())
                    }
                }
            )
        }
    ) { _ ->
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(BgTop.copy(alpha = 0.65f))
                .border(1.dp, ColorBrandSoft60, RoundedCornerShape(24.dp))
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "Rentang aktif harian",
                style = HirupTextStyles.LabelS,
                color = ColorInk2
            )
            Text(
                text = String.format(
                    Locale.US,
                    "%02d.00 – %02d.00",
                    range.start.roundToInt(),
                    range.endInclusive.roundToInt()
                ),
                style = HirupTextStyles.DisplayL,
                color = ColorBrand
            )
            RangeSlider(
                value = range,
                onValueChange = {
                    if (it.endInclusive - it.start >= 2f) range = it
                },
                valueRange = 4f..22f,
                steps = 17,
                colors = SliderDefaults.colors(
                    thumbColor = ColorBrand,
                    activeTrackColor = ColorBrand,
                    inactiveTrackColor = ColorBrandSoft60
                )
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("04.00", style = HirupTextStyles.Caption, color = ColorInk3)
                Text("13.00", style = HirupTextStyles.Caption, color = ColorInk3)
                Text("22.00", style = HirupTextStyles.Caption, color = ColorInk3)
            }
        }

        Text(
            text = "Geser kedua titik untuk memilih waktu paling pagi dan paling malam kamu biasa berolahraga.",
            style = HirupTextStyles.BodyS,
            color = ColorInk3
        )
    }
}

@Composable
fun EditNameDialog(
    currentName: String,
    onSave: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var text by remember { mutableStateOf(currentName) }
    val canSave = text.isNotBlank()

    HirupBottomSheet(
        title = "Ubah nama panggilan",
        subtitle = "Nama ini dipakai untuk menyapamu setiap hari",
        onDismiss = onDismiss,
        footer = { dismissWithAction ->
            HirupPrimaryButton(
                label = "Simpan nama",
                enabled = canSave,
                onClick = {
                    val trimmed = text.trim()
                    if (trimmed.isNotEmpty()) {
                        dismissWithAction { onSave(trimmed) }
                    }
                }
            )
        }
    ) { _ ->
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(BgTop.copy(alpha = 0.55f))
                .border(1.dp, ColorInk.copy(alpha = 0.06f), RoundedCornerShape(24.dp))
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Nama panggilan",
                style = HirupTextStyles.LabelS,
                color = ColorInk2
            )
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                singleLine = true,
                placeholder = { Text("ex. Rifki Haidar", style = HirupTextStyles.BodyM, color = ColorInk3) },
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ColorBrand,
                    unfocusedBorderColor = ColorInk3.copy(alpha = 0.25f),
                    focusedContainerColor = GlassWhitePure,
                    unfocusedContainerColor = GlassWhitePure
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun ScoreInfoDialog(
    sensitiveMode: Boolean,
    onDismiss: () -> Unit
) {
    HirupBottomSheet(
        title = "Cara hitung skor Hirup",
        subtitle = "Skor 0–100 dari kualitas udara & kenyamanan cuaca",
        onDismiss = onDismiss,
        footer = { dismissWithAction ->
            HirupPrimaryButton(
                label = "Mengerti",
                onClick = { dismissWithAction {} }
            )
        }
    ) { _ ->
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(BgTop)
                    .border(1.dp, ColorBrandSoft60, RoundedCornerShape(20.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = if (sensitiveMode) "Mode Sensitif aktif" else "Mode Normal aktif",
                    style = HirupTextStyles.LabelS,
                    color = ColorBrand
                )
                Text(
                    text = if (sensitiveMode) {
                        "Bobot: Udara 50% · Panas 25% · Hujan 15% · UV 10%"
                    } else {
                        "Bobot: Udara 35% · Panas 30% · Hujan 20% · UV 15%"
                    },
                    style = HirupTextStyles.BodyMStrong,
                    color = ColorInk
                )
            }

            ScoreTierInfoRow(
                badge = "80–100 · Sangat enak",
                description = "Udara bersih & cuaca sangat nyaman untuk olahraga luar ruang.",
                bg = ScoreGreatSoft,
                dot = ScoreGreat,
                ink = ScoreGreatInk
            )
            ScoreTierInfoRow(
                badge = "60–79 · Oke",
                description = "Masih aman untuk berolahraga dengan memperhatikan hidrasi.",
                bg = ScoreGoodSoft,
                dot = ScoreGood,
                ink = ScoreGoodInk
            )
            ScoreTierInfoRow(
                badge = "0–59 · Kurang",
                description = "Polusi, panas, hujan, atau UV tinggi — sebaiknya geser jam.",
                bg = ScoreFairSoft,
                dot = ScoreFair,
                ink = ScoreFairInk
            )

            Text(
                text = "Aktivitas Jogging dan Sepeda memberi penalti panas lebih tinggi dibanding Jalan santai.",
                style = HirupTextStyles.BodyS,
                color = ColorInk3
            )
        }
    }
}

@Composable
private fun ScoreTierInfoRow(
    badge: String,
    description: String,
    bg: Color,
    dot: Color,
    ink: Color
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(bg)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(dot)
            )
            Text(text = badge, style = HirupTextStyles.LabelS, color = ink)
        }
        Text(text = description, style = HirupTextStyles.BodyS, color = ColorInk2)
    }
}

@Composable
fun NotificationsHistoryDialog(
    notifications: List<AppNotificationEntity>,
    activeReminder: ActiveReminder?,
    onCancelReminder: () -> Unit,
    onMarkRead: (Long) -> Unit,
    onMarkAllRead: () -> Unit,
    onClearRead: () -> Unit,
    onDismiss: () -> Unit
) {
    val unreadCount = remember(notifications) { notifications.count { !it.isRead } }
    val readCount = remember(notifications) { notifications.count { it.isRead } }

    HirupBottomSheet(
        title = "Notifikasi & peringatan",
        subtitle = "Pengingat aktif & riwayat peringatan udara",
        onDismiss = onDismiss,
        footer = { dismissWithAction ->
            SheetSecondaryButton(
                label = "Tutup",
                onClick = { dismissWithAction {} }
            )
        }
    ) { _ ->
        // Active scheduled reminder card with 1-tap Cancel
        if (activeReminder != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(BgTop)
                    .border(1.dp, ColorBrandSoft60, RoundedCornerShape(20.dp))
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(ColorBrand),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_bell),
                        contentDescription = null,
                        tint = ColorOnBrand,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "Pengingat aktif · jam ${activeReminder.reminderTime}",
                        style = HirupTextStyles.LabelS,
                        color = ColorBrand,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Untuk jam ${activeReminder.formattedTargetHour()} di ${activeReminder.locationName} (skor ${activeReminder.score})",
                        style = HirupTextStyles.Caption,
                        color = ColorInk2,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(ScoreFairSoft)
                        .border(1.dp, ScoreFair.copy(alpha = 0.28f), CircleShape)
                        .clickable(role = Role.Button, onClick = onCancelReminder)
                        .padding(horizontal = 12.dp, vertical = 7.dp)
                ) {
                    Text(
                        text = "Batalkan",
                        style = HirupTextStyles.Caption,
                        color = ScoreFairInk
                    )
                }
            }
        }

        if (notifications.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Belum ada notifikasi. Geser \"Ingatkan saya jam ...\" di Beranda untuk menjadwalkan pengingat olahraga.",
                    style = HirupTextStyles.BodyS,
                    color = ColorInk3
                )
            }
        } else {
            // Unread summary + borderless "Tandai semua dibaca" + trash clear icon
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = if (unreadCount > 0) "$unreadCount belum dibaca" else "Semua sudah dibaca",
                    style = HirupTextStyles.Caption,
                    color = if (unreadCount > 0) ColorBrand else ColorInk3
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Tandai semua dibaca",
                        style = HirupTextStyles.Caption,
                        color = if (unreadCount > 0) ColorBrand else ColorInk3.copy(alpha = 0.5f),
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(enabled = unreadCount > 0, role = Role.Button) {
                                onMarkAllRead()
                            }
                            .padding(horizontal = 6.dp, vertical = 6.dp)
                    )
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .clickable(enabled = readCount > 0, role = Role.Button, onClick = onClearRead),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_trash),
                            contentDescription = "Hapus notifikasi yang sudah dibaca",
                            tint = if (readCount > 0) ScoreFairInk else ColorInk3.copy(alpha = 0.35f),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 8.dp)
            ) {
                items(notifications, key = { it.id }) { n ->
                    val baseBg = when (n.type) {
                        "BAD_AIR" -> ScoreGoodSoft
                        "MORNING_SUMMARY" -> ScoreGreatSoft
                        else -> BgTop.copy(alpha = 0.6f)
                    }
                    val cardBg = if (n.isRead) baseBg.copy(alpha = 0.5f) else baseBg
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(cardBg)
                            .then(
                                if (!n.isRead) {
                                    Modifier.border(1.dp, ColorBrand.copy(alpha = 0.22f), RoundedCornerShape(18.dp))
                                } else {
                                    Modifier
                                }
                            )
                            .clickable(enabled = !n.isRead) { onMarkRead(n.id) }
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (!n.isRead) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(ColorBrand)
                                )
                            }
                            Text(
                                text = n.title,
                                style = HirupTextStyles.BodyMStrong,
                                color = if (n.isRead) ColorInk2 else ColorInk,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Text(
                            text = n.message,
                            style = HirupTextStyles.BodyS,
                            color = if (n.isRead) ColorInk3 else ColorInk2
                        )
                        Text(
                            text = IndonesianFormat.formatTimeFromMillis(n.timestampMillis),
                            style = HirupTextStyles.Caption,
                            color = ColorInk3
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AllSessionsDialog(
    sessions: List<WorkoutSessionEntity>,
    onEditSession: (WorkoutSessionEntity) -> Unit,
    onDeleteSession: (WorkoutSessionEntity) -> Unit,
    onDismiss: () -> Unit
) {
    HirupBottomSheet(
        title = "Semua sesi (${sessions.size})",
        subtitle = "Ketuk sesi untuk edit, atau hapus dari riwayat",
        onDismiss = onDismiss,
        footer = { dismissWithAction ->
            SheetSecondaryButton(
                label = "Tutup",
                onClick = { dismissWithAction {} }
            )
        }
    ) { dismissWithAction ->
        if (sessions.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Belum ada sesi olahraga tercatat.",
                    style = HirupTextStyles.BodyS,
                    color = ColorInk3
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 8.dp)
            ) {
                items(sessions, key = { it.id }) { session ->
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        SessionItemCard(
                            session = session,
                            onClick = { dismissWithAction { onEditSession(session) } }
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(end = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.End)
                        ) {
                            Text(
                                text = "Edit sesi",
                                style = HirupTextStyles.Caption,
                                color = ColorBrand,
                                modifier = Modifier
                                    .clickable { dismissWithAction { onEditSession(session) } }
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                            Text(
                                text = "Hapus sesi",
                                style = HirupTextStyles.Caption,
                                color = ScoreFair,
                                modifier = Modifier
                                    .clickable { onDeleteSession(session) }
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
