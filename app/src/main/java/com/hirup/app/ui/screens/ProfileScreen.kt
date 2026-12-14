package com.hirup.app.ui.screens

import androidx.annotation.DrawableRes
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.hirup.app.R
import com.hirup.app.data.local.entity.SavedLocationEntity
import com.hirup.app.domain.model.ActivityType
import com.hirup.app.domain.model.HirupUiState
import com.hirup.app.ui.components.GlassCard
import com.hirup.app.ui.components.GlassIconButton
import com.hirup.app.ui.components.HirupChip
import com.hirup.app.ui.components.HirupToggle
import com.hirup.app.ui.theme.ColorBrand
import com.hirup.app.ui.theme.ColorBrandSoft
import com.hirup.app.ui.theme.ColorInk
import com.hirup.app.ui.theme.ColorInk3
import com.hirup.app.ui.theme.ColorOnBrand
import com.hirup.app.ui.theme.GlassTileSurface
import com.hirup.app.ui.theme.GlassWhite95
import com.hirup.app.ui.theme.GlassWhitePure
import com.hirup.app.ui.theme.HirupTextStyles
import com.hirup.app.ui.theme.ScoreFair
import com.hirup.app.ui.theme.ScoreFairInk
import com.hirup.app.ui.theme.ScoreFairSoft
import java.util.Locale

@Composable
fun ProfileScreen(
    state: HirupUiState,
    onOpenNotifications: () -> Unit,
    onEditName: () -> Unit,
    onSelectActivity: (String) -> Unit,
    onToggleSensitiveMode: (Boolean) -> Unit,
    onToggleTropicalClimateMode: (Boolean) -> Unit,
    onEditActiveHours: () -> Unit,
    onToggleDaylightOnly: (Boolean) -> Unit,
    onToggleMorningSummary: (Boolean) -> Unit,
    onToggleBadAirAlert: (Boolean) -> Unit,
    onCancelReminder: () -> Unit,
    onSelectPrimaryLocation: (SavedLocationEntity) -> Unit,
    onOpenAddLocation: () -> Unit
) {
    val scrollState = rememberScrollState()
    val prefs = state.preferences
    val activity = ActivityType.fromCode(prefs.primaryActivity)
    val history = state.historySummary

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(top = 10.dp, bottom = 120.dp)
    ) {
        // Header (Figma 16:1120)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Profil",
                style = HirupTextStyles.DisplayHero,
                color = ColorInk,
                modifier = Modifier.weight(1f)
            )
            GlassIconButton(
                iconRes = R.drawable.ic_bell,
                contentDescription = "Notifikasi",
                showBadgeDot = state.unreadNotificationCount > 0 || state.activeReminder != null,
                onClick = onOpenNotifications
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 20.dp, top = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Profile Card (Figma 16:1129)
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 28.dp,
                contentPadding = PaddingValues(18.dp),
                onClick = onEditName
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(ColorBrand)
                            .border(3.dp, GlassWhitePure, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = prefs.initials,
                            style = HirupTextStyles.TitleM,
                            color = ColorOnBrand
                        )
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = prefs.userName,
                            style = HirupTextStyles.TitleL,
                            color = ColorInk,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_pin),
                                contentDescription = null,
                                tint = ColorBrand,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = state.primaryLocation?.let {
                                    if (it.subtitle.isNotBlank() && !it.subtitle.startsWith("Lokasi GPS"))
                                        "${it.name}, ${it.subtitle}"
                                    else it.name
                                } ?: "Lokasi belum diaktifkan",
                                style = HirupTextStyles.BodyS,
                                color = ColorInk3,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Icon(
                        painter = painterResource(id = R.drawable.ic_chevron_right),
                        contentDescription = "Ubah nama profil",
                        tint = ColorInk3,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // 3 Inner Summary Tiles (Figma 16:1142)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ProfileStatTile(
                        label = "Aktivitas",
                        value = activity.displayName,
                        unit = null,
                        modifier = Modifier.weight(1f)
                    )
                    ProfileStatTile(
                        label = "Sesi",
                        value = (history?.totalSessions ?: 0).toString(),
                        unit = "kali",
                        modifier = Modifier.weight(1f)
                    )
                    ProfileStatTile(
                        label = "Streak",
                        value = (history?.healthyStreak ?: 0).toString(),
                        unit = "sesi",
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Aktivitas Utama (Figma 16:1157)
            Text(
                text = "Aktivitas utama",
                style = HirupTextStyles.TitleM,
                color = ColorInk
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ActivityType.entries.forEach { item ->
                    HirupChip(
                        label = item.displayName,
                        selected = item.code.equals(prefs.primaryActivity, ignoreCase = true),
                        onClick = { onSelectActivity(item.code) }
                    )
                }
            }
            Text(
                text = activity.description,
                style = HirupTextStyles.BodyS,
                color = ColorInk3
            )

            // Preferensi (Figma 16:1166)
            Text(
                text = "Preferensi",
                style = HirupTextStyles.TitleM,
                color = ColorInk
            )

            PreferenceToggleRow(
                iconRes = R.drawable.ic_heart,
                title = "Mode sensitif",
                subtitle = "Bobot udara 50%, batas AQI lebih ketat",
                checked = prefs.sensitiveMode,
                onCheckedChange = onToggleSensitiveMode
            )

            PreferenceToggleRow(
                iconRes = R.drawable.ic_thermo,
                title = "Mode iklim tropis",
                subtitle = "Kalibrasi suhu nyaman iklim tropis",
                checked = prefs.tropicalClimateMode,
                onCheckedChange = onToggleTropicalClimateMode
            )

            PreferenceActionRow(
                iconRes = R.drawable.ic_clock,
                title = "Jam aktif",
                subtitle = String.format(Locale.US, "%02d.00–%02d.00", prefs.activeStartHour, prefs.activeEndHour),
                onClick = onEditActiveHours
            )

            PreferenceToggleRow(
                iconRes = R.drawable.ic_moon,
                title = "Hanya saat terang",
                subtitle = "Sembunyikan jam sebelum fajar",
                checked = prefs.daylightOnly,
                onCheckedChange = onToggleDaylightOnly
            )

            val activeReminder = state.activeReminder
            if (activeReminder != null) {
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 24.dp,
                    contentPadding = PaddingValues(start = 10.dp, end = 12.dp, top = 10.dp, bottom = 10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(ColorBrand),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_bell),
                                contentDescription = null,
                                tint = ColorOnBrand,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = "Pengingat jam ${activeReminder.reminderTime}",
                                style = HirupTextStyles.BodyMStrong,
                                color = ColorInk,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Aktif · jam ${activeReminder.formattedTargetHour()} di ${activeReminder.locationName}",
                                style = HirupTextStyles.BodyS,
                                color = ColorInk3,
                                maxLines = 1,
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
            }

            PreferenceToggleRow(
                iconRes = R.drawable.ic_bell,
                title = "Ringkasan pagi",
                subtitle = "Setiap hari jam 05.00",
                checked = prefs.morningSummaryEnabled,
                onCheckedChange = onToggleMorningSummary
            )

            PreferenceToggleRow(
                iconRes = R.drawable.ic_wind,
                title = "Udara buruk",
                subtitle = "Peringatan saat AQI di atas 150",
                checked = prefs.badAirAlertEnabled,
                onCheckedChange = onToggleBadAirAlert
            )

            // Lokasi Tersimpan (Figma 16:1216)
            Text(
                text = "Lokasi tersimpan",
                style = HirupTextStyles.TitleM,
                color = ColorInk
            )

            if (state.savedLocations.isEmpty()) {
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 26.dp,
                    contentPadding = PaddingValues(16.dp)
                ) {
                    Text(
                        text = "Belum ada lokasi tersimpan. Aktifkan GPS atau tambahkan lokasi secara manual.",
                        style = HirupTextStyles.BodyS,
                        color = ColorInk3
                    )
                }
            } else {
                state.savedLocations.forEach { loc ->
                    SavedLocationRow(
                        location = loc,
                        onClick = { onSelectPrimaryLocation(loc) }
                    )
                }
            }

            // + Tambah lokasi (Figma 16:1237)
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 60.dp),
                cornerRadius = 26.dp,
                contentPadding = PaddingValues(start = 10.dp, end = 14.dp, top = 10.dp, bottom = 10.dp),
                onClick = onOpenAddLocation
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(GlassWhite95),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_plus),
                            contentDescription = null,
                            tint = ColorBrand,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Text(
                        text = "Tambah lokasi",
                        style = HirupTextStyles.BodyMStrong,
                        color = ColorBrand,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Footer attribution (Figma 16:1244)
            Text(
                text = "Data cuaca dan kualitas udara dari Open-Meteo.com (CC BY 4.0). Prakiraan berskala kota.",
                style = HirupTextStyles.BodyS,
                color = ColorInk3
            )
        }
    }
}

@Composable
private fun ProfileStatTile(
    label: String,
    value: String,
    unit: String?,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(GlassTileSurface)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = label,
            style = HirupTextStyles.Caption,
            color = ColorInk3,
            maxLines = 1
        )
        Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = value,
                style = HirupTextStyles.BodyMStrong,
                color = ColorInk,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (unit != null) {
                Text(
                    text = unit,
                    style = HirupTextStyles.Caption,
                    color = ColorInk3,
                    modifier = Modifier.padding(bottom = 2.dp)
                )
            }
        }
    }
}

@Composable
private fun PreferenceToggleRow(
    @DrawableRes iconRes: Int,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 60.dp),
        cornerRadius = 26.dp,
        contentPadding = PaddingValues(start = 10.dp, end = 14.dp, top = 10.dp, bottom = 10.dp),
        onClick = { onCheckedChange(!checked) }
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(GlassWhite95),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(id = iconRes),
                    contentDescription = null,
                    tint = ColorInk,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, style = HirupTextStyles.BodyMStrong, color = ColorInk)
                Text(text = subtitle, style = HirupTextStyles.BodyS, color = ColorInk3)
            }
            HirupToggle(
                checked = checked,
                onCheckedChange = onCheckedChange,
                contentDescription = title
            )
        }
    }
}

@Composable
private fun PreferenceActionRow(
    @DrawableRes iconRes: Int,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 60.dp),
        cornerRadius = 26.dp,
        contentPadding = PaddingValues(start = 10.dp, end = 14.dp, top = 10.dp, bottom = 10.dp),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(GlassWhite95),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(id = iconRes),
                    contentDescription = null,
                    tint = ColorInk,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, style = HirupTextStyles.BodyMStrong, color = ColorInk)
                Text(text = subtitle, style = HirupTextStyles.BodyS, color = ColorInk3)
            }
            Icon(
                painter = painterResource(id = R.drawable.ic_chevron_right),
                contentDescription = null,
                tint = ColorInk3,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun SavedLocationRow(
    location: SavedLocationEntity,
    onClick: () -> Unit
) {
    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 60.dp),
        cornerRadius = 26.dp,
        contentPadding = PaddingValues(start = 10.dp, end = 14.dp, top = 10.dp, bottom = 10.dp),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(GlassWhite95),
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
                Text(
                    text = location.name,
                    style = HirupTextStyles.BodyMStrong,
                    color = ColorInk,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = location.subtitle,
                    style = HirupTextStyles.BodyS,
                    color = ColorInk3,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (location.isPrimary) {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(ColorBrandSoft)
                        .padding(horizontal = 10.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = "Utama",
                        style = HirupTextStyles.LabelS,
                        color = ColorBrand
                    )
                }
            } else {
                Icon(
                    painter = painterResource(id = R.drawable.ic_chevron_right),
                    contentDescription = "Jadikan lokasi utama",
                    tint = ColorInk3,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
