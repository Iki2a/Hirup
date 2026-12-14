package com.hirup.app.ui.screens

import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.hirup.app.R
import com.hirup.app.domain.model.ActivityType
import com.hirup.app.ui.components.GlassCard
import com.hirup.app.ui.components.GlassIconButton
import com.hirup.app.ui.components.HirupBackground
import com.hirup.app.ui.components.HirupPrimaryButton
import com.hirup.app.ui.components.HirupToggle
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
import com.hirup.app.ui.theme.GlassWhite95
import com.hirup.app.ui.theme.GlassWhitePure
import com.hirup.app.ui.theme.HirupTextStyles
import com.hirup.app.ui.theme.ShadowBlue
import java.util.Locale
import kotlin.math.roundToInt

private const val TOTAL_STEPS = 3

@Composable
fun OnboardingScreen(
    initialName: String,
    onComplete: (
        name: String,
        activityCode: String,
        sensitiveMode: Boolean,
        startHour: Int,
        endHour: Int
    ) -> Unit
) {
    var step by remember { mutableIntStateOf(0) }
    var name by remember { mutableStateOf("") }
    var selectedActivity by remember { mutableStateOf(ActivityType.JOGGING.code) }
    var sensitiveMode by remember { mutableStateOf(false) }
    var hourRange by remember { mutableStateOf(5f..21f) }

    BackHandler(enabled = step > 0) {
        step -= 1
    }

    val finishOnboarding = {
        onComplete(
            name.trim().ifBlank { "Raka Pratama" },
            selectedActivity,
            sensitiveMode,
            hourRange.start.roundToInt(),
            hourRange.endInclusive.roundToInt()
        )
    }

    HirupBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 20.dp, vertical = 14.dp)
        ) {
            // Top bar: Full-width animated progress bar (with back button on steps 2-3)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (step > 0) {
                    GlassIconButton(
                        iconRes = R.drawable.ic_chevron_left,
                        contentDescription = "Kembali ke langkah sebelumnya",
                        onClick = { step -= 1 }
                    )
                }

                FullWidthStepProgressBar(
                    currentStep = step,
                    totalSteps = TOTAL_STEPS,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Animated single-focus step content
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                AnimatedContent(
                    targetState = step,
                    transitionSpec = {
                        val forward = targetState > initialState
                        (slideInHorizontally(
                            animationSpec = tween(320, easing = FastOutSlowInEasing),
                            initialOffsetX = { if (forward) it / 3 else -it / 3 }
                        ) + fadeIn(tween(260))) togetherWith
                                (slideOutHorizontally(
                                    animationSpec = tween(240, easing = FastOutSlowInEasing),
                                    targetOffsetX = { if (forward) -it / 4 else it / 4 }
                                ) + fadeOut(tween(180)))
                    },
                    label = "onboardingStep"
                ) { currentStep ->
                    when (currentStep) {
                        0 -> StepNamePage(
                            name = name,
                            onNameChange = { name = it },
                            onNext = {
                                if (name.isNotBlank()) {
                                    step = 1
                                }
                            }
                        )

                        1 -> StepActivityPage(
                            selectedActivity = selectedActivity,
                            onSelectActivity = { selectedActivity = it }
                        )

                        else -> StepSensitivityPage(
                            sensitiveMode = sensitiveMode,
                            onToggleSensitive = { sensitiveMode = it },
                            hourRange = hourRange,
                            onHourRangeChange = { hourRange = it }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Bottom Primary CTA Button (clean gradient button, no slide bar)
            val canProceed = step != 0 || name.isNotBlank()
            if (step < TOTAL_STEPS - 1) {
                HirupPrimaryButton(
                    label = "Lanjut",
                    enabled = canProceed,
                    onClick = {
                        if (canProceed) {
                            step += 1
                        }
                    }
                )
            } else {
                HirupPrimaryButton(
                    label = "Mulai dengan Hirup",
                    onClick = finishOnboarding
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun FullWidthStepProgressBar(
    currentStep: Int,
    totalSteps: Int,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(totalSteps) { index ->
            val filled = index <= currentStep
            val segmentColor by animateColorAsState(
                targetValue = if (filled) ColorBrand else ColorInk.copy(alpha = 0.12f),
                animationSpec = tween(durationMillis = 280, easing = FastOutSlowInEasing),
                label = "segmentColor$index"
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(6.dp)
                    .clip(CircleShape)
                    .background(segmentColor)
            )
        }
    }
}

@Composable
private fun StepNamePage(
    name: String,
    onNameChange: (String) -> Unit,
    onNext: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "LANGKAH 1 DARI 3",
                style = HirupTextStyles.Caption,
                color = ColorBrand
            )
            Text(
                text = "Halo! Siapa nama panggilanmu?",
                style = HirupTextStyles.DisplayL,
                color = ColorInk
            )
            Text(
                text = "Hirup akan menyapamu setiap hari dan mencarikan jam olahraga dengan udara paling bersih.",
                style = HirupTextStyles.BodyM,
                color = ColorInk2
            )
        }

        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 28.dp,
            contentPadding = PaddingValues(20.dp)
        ) {
            Text(
                text = "Nama panggilan",
                style = HirupTextStyles.LabelS,
                color = ColorInk2
            )
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = name,
                onValueChange = onNameChange,
                singleLine = true,
                placeholder = {
                    Text("ex. Rifki Haidar", style = HirupTextStyles.BodyM, color = ColorInk3)
                },
                textStyle = HirupTextStyles.TitleM.copy(color = ColorInk),
                shape = RoundedCornerShape(20.dp),
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Words,
                    imeAction = ImeAction.Next
                ),
                keyboardActions = KeyboardActions(onNext = { onNext() }),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = GlassWhitePure,
                    unfocusedContainerColor = GlassWhite95,
                    focusedBorderColor = ColorBrand,
                    unfocusedBorderColor = GlassBorder
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun StepActivityPage(
    selectedActivity: String,
    onSelectActivity: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "LANGKAH 2 DARI 3",
                style = HirupTextStyles.Caption,
                color = ColorBrand
            )
            Text(
                text = "Olahraga apa yang paling sering kamu lakukan?",
                style = HirupTextStyles.DisplayL,
                color = ColorInk
            )
            Text(
                text = "Pembobotan panas dan kenyamanan cuaca akan disesuaikan dengan intensitas latihanmu.",
                style = HirupTextStyles.BodyM,
                color = ColorInk2
            )
        }

        Spacer(modifier = Modifier.height(4.dp))

        ActivityOptionCard(
            title = "Jalan",
            subtitle = "Santai & ringan · penalti panas paling rendah",
            iconRes = R.drawable.ic_sun,
            selected = selectedActivity == ActivityType.JALAN.code,
            onClick = { onSelectActivity(ActivityType.JALAN.code) }
        )

        ActivityOptionCard(
            title = "Jogging",
            subtitle = "Intensitas menengah · sensitif terhadap panas & lembap",
            iconRes = R.drawable.ic_run,
            selected = selectedActivity == ActivityType.JOGGING.code,
            onClick = { onSelectActivity(ActivityType.JOGGING.code) }
        )

        ActivityOptionCard(
            title = "Sepeda",
            subtitle = "Jarak jauh luar ruang · peka terhadap polusi & hujan",
            iconRes = R.drawable.ic_wind,
            selected = selectedActivity == ActivityType.SEPEDA.code,
            onClick = { onSelectActivity(ActivityType.SEPEDA.code) }
        )
    }
}

@Composable
private fun ActivityOptionCard(
    title: String,
    subtitle: String,
    @DrawableRes iconRes: Int,
    selected: Boolean,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(26.dp)
    val bgColor by animateColorAsState(
        targetValue = if (selected) ColorBrand else GlassSurface,
        label = "actBg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) ColorBrandEnd else GlassBorder,
        label = "actBorder"
    )
    val titleColor by animateColorAsState(
        targetValue = if (selected) ColorOnBrand else ColorInk,
        label = "actTitle"
    )
    val subColor by animateColorAsState(
        targetValue = if (selected) ColorBrandSoft else ColorInk3,
        label = "actSub"
    )
    val iconContainer by animateColorAsState(
        targetValue = if (selected) ColorOnBrand.copy(alpha = 0.16f) else ColorBrandSoft60,
        label = "actIconBg"
    )
    val iconTint by animateColorAsState(
        targetValue = if (selected) ColorOnBrand else ColorInk,
        label = "actIconTint"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = if (selected) 16.dp else 10.dp,
                shape = shape,
                ambientColor = ShadowBlue,
                spotColor = ShadowBlue
            )
            .clip(shape)
            .background(bgColor)
            .border(1.25.dp, borderColor, shape)
            .clickable(role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(
            modifier = Modifier
                .size(46.dp)
                .clip(CircleShape)
                .background(iconContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(id = iconRes),
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(22.dp)
            )
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(text = title, style = HirupTextStyles.TitleM, color = titleColor)
            Text(text = subtitle, style = HirupTextStyles.BodyS, color = subColor)
        }
        Box(
            modifier = Modifier
                .size(22.dp)
                .clip(CircleShape)
                .border(
                    width = 2.dp,
                    color = if (selected) ColorBrandSoft else ColorInk3.copy(alpha = 0.35f),
                    shape = CircleShape
                )
                .padding(4.dp)
        ) {
            if (selected) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                        .background(ColorBrandSoft)
                )
            }
        }
    }
}

@Composable
private fun StepSensitivityPage(
    sensitiveMode: Boolean,
    onToggleSensitive: (Boolean) -> Unit,
    hourRange: ClosedFloatingPointRange<Float>,
    onHourRangeChange: (ClosedFloatingPointRange<Float>) -> Unit
) {
    val startH = hourRange.start.roundToInt()
    val endH = hourRange.endInclusive.roundToInt()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "LANGKAH 3 DARI 3",
                style = HirupTextStyles.Caption,
                color = ColorBrand
            )
            Text(
                text = "Sesuaikan sensitivitas & jam aktifmu",
                style = HirupTextStyles.DisplayL,
                color = ColorInk
            )
            Text(
                text = "Kamu bisa mengubah preferensi ini kapan saja di halaman Profil.",
                style = HirupTextStyles.BodyM,
                color = ColorInk2
            )
        }

        Spacer(modifier = Modifier.height(2.dp))

        // Mode sensitif card
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 28.dp,
            contentPadding = PaddingValues(18.dp),
            onClick = { onToggleSensitive(!sensitiveMode) }
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(GlassWhite95),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_heart),
                        contentDescription = null,
                        tint = ColorBrand,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "Mode sensitif",
                        style = HirupTextStyles.TitleM,
                        color = ColorInk
                    )
                    Text(
                        text = "Bobot udara 50%, batas AQI lebih ketat untuk asma atau alergi.",
                        style = HirupTextStyles.BodyS,
                        color = ColorInk3
                    )
                }
                HirupToggle(
                    checked = sensitiveMode,
                    onCheckedChange = onToggleSensitive,
                    contentDescription = "Mode sensitif"
                )
            }
        }

        // Jam aktif card
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 28.dp,
            contentPadding = PaddingValues(18.dp)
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
                        .background(GlassWhite95),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_clock),
                        contentDescription = null,
                        tint = ColorBrand,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Jam aktif olahraga",
                        style = HirupTextStyles.TitleM,
                        color = ColorInk
                    )
                    Text(
                        text = "Rekomendasi hanya di rentang ini",
                        style = HirupTextStyles.BodyS,
                        color = ColorInk3
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = String.format(Locale.US, "%02d.00 – %02d.00", startH, endH),
                style = HirupTextStyles.DisplayL,
                color = ColorBrand
            )

            RangeSlider(
                value = hourRange,
                onValueChange = {
                    if (it.endInclusive - it.start >= 2f) {
                        onHourRangeChange(it)
                    }
                },
                valueRange = 4f..22f,
                steps = 17,
                colors = SliderDefaults.colors(
                    thumbColor = ColorBrand,
                    activeTrackColor = ColorBrand,
                    inactiveTrackColor = ColorBrandSoft.copy(alpha = 0.55f)
                )
            )
        }
    }
}
