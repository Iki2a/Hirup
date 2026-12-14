package com.hirup.app.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
import com.hirup.app.R
import com.hirup.app.domain.model.ScoreLevel
import com.hirup.app.ui.theme.BgBottom
import com.hirup.app.ui.theme.BgTop
import com.hirup.app.ui.theme.ColorBrand
import com.hirup.app.ui.theme.ColorBrandEnd
import com.hirup.app.ui.theme.ColorBrandSoft
import com.hirup.app.ui.theme.ColorBrandSoft16
import com.hirup.app.ui.theme.ColorInk
import com.hirup.app.ui.theme.ColorInk2
import com.hirup.app.ui.theme.ColorInk3
import com.hirup.app.ui.theme.ColorOnBrand
import com.hirup.app.ui.theme.GlassBorder
import com.hirup.app.ui.theme.GlassSurface
import com.hirup.app.ui.theme.GlassWhitePure
import com.hirup.app.ui.theme.GlowCyanLeft
import com.hirup.app.ui.theme.GlowCyanTop
import com.hirup.app.ui.theme.HirupTextStyles
import com.hirup.app.ui.theme.RingTrack
import com.hirup.app.ui.theme.ScoreFair
import com.hirup.app.ui.theme.ScoreFairInk
import com.hirup.app.ui.theme.ScoreFairSoft
import com.hirup.app.ui.theme.ScoreGood
import com.hirup.app.ui.theme.ScoreGoodInk
import com.hirup.app.ui.theme.ScoreGoodSoft
import com.hirup.app.ui.theme.ScoreGreat
import com.hirup.app.ui.theme.ScoreGreatInk
import com.hirup.app.ui.theme.ScoreGreatSoft
import com.hirup.app.ui.theme.ShadowBlue
import com.hirup.app.ui.theme.ShadowFloat
import com.hirup.app.ui.theme.ToggleOffTrack
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

enum class HirupTab(
    val route: String,
    val label: String,
    @DrawableRes val iconRes: Int
) {
    HOME("home", "Beranda", R.drawable.ic_home),
    HOURLY("hourly", "Per jam", R.drawable.ic_chart),
    HISTORY("history", "Riwayat", R.drawable.ic_history),
    PROFILE("profile", "Profil", R.drawable.ic_user)
}

@Composable
fun HirupBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    0.0f to BgTop,
                    0.55f to BgBottom,
                    1.0f to BgBottom
                )
            )
    ) {
        // Ambient soft glow orbs matching Figma Glow layers (16:761 & 16:762)
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(GlowCyanTop, Color.Transparent),
                    center = Offset(size.width * 0.85f, size.height * 0.04f),
                    radius = size.width * 0.72f
                ),
                center = Offset(size.width * 0.85f, size.height * 0.04f),
                radius = size.width * 0.72f
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(GlowCyanLeft, Color.Transparent),
                    center = Offset(-size.width * 0.1f, size.height * 0.42f),
                    radius = size.width * 0.78f
                ),
                center = Offset(-size.width * 0.1f, size.height * 0.42f),
                radius = size.width * 0.78f
            )
        }
        content()
    }
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 28.dp,
    surfaceColor: Color = GlassSurface,
    contentPadding: PaddingValues = PaddingValues(18.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    val baseModifier = modifier
        .shadow(
            elevation = 14.dp,
            shape = shape,
            ambientColor = ShadowBlue,
            spotColor = ShadowBlue
        )
        .clip(shape)
        .background(surfaceColor)
        .border(1.dp, GlassBorder, shape)
        .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
        .padding(contentPadding)

    Column(
        modifier = baseModifier,
        content = content
    )
}

@Composable
fun GlassIconButton(
    @DrawableRes iconRes: Int,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    showBadgeDot: Boolean = false,
    iconTint: Color = ColorInk
) {
    val shape = CircleShape
    Box(
        modifier = modifier
            .size(48.dp)
            .shadow(
                elevation = 10.dp,
                shape = shape,
                ambientColor = ShadowBlue,
                spotColor = ShadowBlue
            )
            .clip(shape)
            .background(GlassWhitePure.copy(alpha = 0.92f))
            .border(1.dp, GlassWhitePure, shape)
            .semantics { this.contentDescription = contentDescription }
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painter = painterResource(id = iconRes),
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(22.dp)
        )
        if (showBadgeDot) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = (-11).dp, y = 11.dp)
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(ScoreFair)
                    .border(1.5.dp, GlassWhitePure, CircleShape)
            )
        }
    }
}

@Composable
fun HirupChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = CircleShape
    val bgColor by animateColorAsState(
        targetValue = if (selected) ColorBrand else GlassWhitePure.copy(alpha = 0.9f),
        label = "chipBg"
    )
    val textColor by animateColorAsState(
        targetValue = if (selected) ColorOnBrand else ColorInk2,
        label = "chipText"
    )
    Box(
        modifier = modifier
            .defaultMinSize(minHeight = 44.dp)
            .clip(shape)
            .background(bgColor)
            .then(
                if (!selected) Modifier.border(1.dp, GlassWhitePure, shape) else Modifier
            )
            .clickable(role = Role.Tab, onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 11.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = HirupTextStyles.LabelS,
            color = textColor,
            maxLines = 1
        )
    }
}

@Composable
fun ScoreBadge(
    level: ScoreLevel,
    modifier: Modifier = Modifier
) {
    val (bg, dot, text) = when (level) {
        ScoreLevel.GREAT -> Triple(ScoreGreatSoft, ScoreGreat, ScoreGreatInk)
        ScoreLevel.GOOD -> Triple(ScoreGoodSoft, ScoreGood, ScoreGoodInk)
        ScoreLevel.FAIR -> Triple(ScoreFairSoft, ScoreFair, ScoreFairInk)
    }
    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(bg)
            .padding(start = 10.dp, end = 12.dp, top = 4.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(dot)
        )
        Text(
            text = level.label,
            style = HirupTextStyles.LabelS,
            color = text,
            maxLines = 1
        )
    }
}

@Composable
fun ScoreRing(
    score: Int,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    strokeWidth: Dp = 4.dp,
    useBodyText: Boolean = false
) {
    val level = ScoreLevel.fromScore(score)
    val arcColor = when (level) {
        ScoreLevel.GREAT -> ScoreGreat
        ScoreLevel.GOOD -> ScoreGood
        ScoreLevel.FAIR -> ScoreFair
    }
    val inkColor = when (level) {
        ScoreLevel.GREAT -> ScoreGreatInk
        ScoreLevel.GOOD -> ScoreGoodInk
        ScoreLevel.FAIR -> ScoreFairInk
    }

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokePx = strokeWidth.toPx()
            val inset = strokePx / 2f
            val arcSize = Size(this.size.width - strokePx, this.size.height - strokePx)
            drawArc(
                color = RingTrack,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
            val sweep = (score.coerceIn(0, 100) / 100f) * 360f
            drawArc(
                color = arcColor,
                startAngle = -90f,
                sweepAngle = sweep,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
        }
        Text(
            text = score.toString(),
            style = if (useBodyText) HirupTextStyles.BodyMStrong else HirupTextStyles.LabelS,
            color = inkColor,
            maxLines = 1
        )
    }
}

@Composable
fun HirupPrimaryButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    @DrawableRes trailingIconRes: Int? = null
) {
    val shape = CircleShape
    val alpha = if (enabled) 1f else 0.45f
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(58.dp)
            .shadow(
                elevation = if (enabled) 18.dp else 0.dp,
                shape = shape,
                ambientColor = ColorBrand.copy(alpha = 0.45f),
                spotColor = ColorBrand.copy(alpha = 0.45f)
            )
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        ColorBrand.copy(alpha = alpha),
                        ColorBrandEnd.copy(alpha = alpha)
                    ),
                    start = Offset(0f, 0f),
                    end = Offset(700f, 180f)
                )
            )
            .border(
                width = 1.dp,
                color = GlassWhitePure.copy(alpha = if (enabled) 0.28f else 0.12f),
                shape = shape
            )
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(horizontal = 24.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = label,
                style = HirupTextStyles.TitleM,
                color = ColorOnBrand
            )
            if (trailingIconRes != null) {
                Icon(
                    painter = painterResource(id = trailingIconRes),
                    contentDescription = null,
                    tint = ColorOnBrand,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
fun PillAction(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    @DrawableRes iconRes: Int = R.drawable.ic_bell
) {
    val shape = CircleShape
    val thumbSize = 48.dp
    val trackPadding = 6.dp
    val density = LocalDensity.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val currentOnClick by rememberUpdatedState(onClick)
    val offsetX = remember { Animatable(0f) }
    var isConfirmed by remember { mutableStateOf(false) }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(60.dp)
            .shadow(
                elevation = 14.dp,
                shape = shape,
                ambientColor = ShadowBlue,
                spotColor = ShadowBlue
            )
            .clip(shape)
            .background(GlassWhitePure)
            .semantics { contentDescription = "Geser ke kanan: $label" }
    ) {
        val thumbPx = with(density) { thumbSize.toPx() }
        val paddingPx = with(density) { trackPadding.toPx() }
        val totalWidthPx = with(density) { maxWidth.toPx() }
        val maxDragPx = (totalWidthPx - thumbPx - paddingPx * 2f).coerceAtLeast(1f)
        val progress = (offsetX.value / maxDragPx).coerceIn(0f, 1f)
        val extraGrabPx = with(density) { 40.dp.toPx() }
        val nudgePx = with(density) { 12.dp.toPx() }

        // Expanding soft progress trail behind the sliding thumb
        if (progress > 0.01f || isConfirmed) {
            val fillWidthDp = with(density) {
                (paddingPx * 2f + thumbPx + offsetX.value).coerceAtMost(totalWidthPx).toDp()
            }
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(fillWidthDp)
                    .clip(shape)
                    .background(
                        Brush.horizontalGradient(
                            colors = if (isConfirmed) {
                                listOf(ScoreGreatSoft, ColorBrandSoft.copy(alpha = 0.45f))
                            } else {
                                listOf(
                                    ColorBrandSoft.copy(alpha = 0.25f + 0.25f * progress),
                                    ColorBrand.copy(alpha = 0.12f + 0.12f * progress)
                                )
                            }
                        )
                    )
            )
        }

        // Track interaction layer: tap nudges the thumb as a slide hint; horizontal drag slides to confirm
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(maxDragPx) {
                    detectTapGestures {
                        if (!isConfirmed && offsetX.value < 2f) {
                            scope.launch {
                                offsetX.animateTo(
                                    targetValue = nudgePx.coerceAtMost(maxDragPx),
                                    animationSpec = spring(
                                        dampingRatio = Spring.DampingRatioNoBouncy,
                                        stiffness = Spring.StiffnessMedium
                                    )
                                )
                                offsetX.animateTo(
                                    targetValue = 0f,
                                    animationSpec = spring(
                                        dampingRatio = Spring.DampingRatioMediumBouncy,
                                        stiffness = Spring.StiffnessMedium
                                    )
                                )
                            }
                        }
                    }
                }
                .pointerInput(maxDragPx) {
                    var draggingThumb = false
                    detectHorizontalDragGestures(
                        onDragStart = { startOffset ->
                            draggingThumb = !isConfirmed &&
                                    startOffset.x <= paddingPx + offsetX.value + thumbPx + extraGrabPx
                        },
                        onDragCancel = {
                            if (draggingThumb) {
                                draggingThumb = false
                                scope.launch {
                                    offsetX.animateTo(
                                        targetValue = 0f,
                                        animationSpec = spring(
                                            dampingRatio = Spring.DampingRatioMediumBouncy,
                                            stiffness = Spring.StiffnessMedium
                                        )
                                    )
                                }
                            }
                        },
                        onDragEnd = {
                            if (!draggingThumb) return@detectHorizontalDragGestures
                            draggingThumb = false
                            if (offsetX.value >= maxDragPx * 0.75f) {
                                isConfirmed = true
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                scope.launch {
                                    offsetX.animateTo(
                                        targetValue = maxDragPx,
                                        animationSpec = spring(
                                            dampingRatio = Spring.DampingRatioNoBouncy,
                                            stiffness = Spring.StiffnessMediumLow
                                        )
                                    )
                                    currentOnClick()
                                    delay(900)
                                    offsetX.animateTo(
                                        targetValue = 0f,
                                        animationSpec = spring(
                                            dampingRatio = Spring.DampingRatioMediumBouncy,
                                            stiffness = Spring.StiffnessMedium
                                        )
                                    )
                                    isConfirmed = false
                                }
                            } else {
                                scope.launch {
                                    offsetX.animateTo(
                                        targetValue = 0f,
                                        animationSpec = spring(
                                            dampingRatio = Spring.DampingRatioMediumBouncy,
                                            stiffness = Spring.StiffnessMedium
                                        )
                                    )
                                }
                            }
                        },
                        onHorizontalDrag = { change, dragAmount ->
                            if (!draggingThumb) return@detectHorizontalDragGestures
                            change.consume()
                            val next = (offsetX.value + dragAmount).coerceIn(0f, maxDragPx)
                            scope.launch {
                                offsetX.snapTo(next)
                            }
                        }
                    )
                }
                .padding(trackPadding)
        ) {
            // Label + right chevrons (fade out smoothly as thumb slides right)
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(start = thumbSize + 14.dp, end = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = label,
                    style = HirupTextStyles.BodyMStrong,
                    color = ColorInk,
                    modifier = Modifier
                        .weight(1f)
                        .alpha((1f - progress * 1.45f).coerceIn(0f, 1f)),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Icon(
                    painter = painterResource(id = R.drawable.ic_chevrons_right),
                    contentDescription = null,
                    tint = ColorInk3,
                    modifier = Modifier
                        .size(20.dp)
                        .alpha((1f - progress * 2.2f).coerceIn(0f, 1f))
                )
            }

            // Confirmed label shown cleanly while thumb holds on the right
            if (isConfirmed) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(start = 16.dp, end = thumbSize + 12.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Text(
                        text = "Pengingat dijadwalkan",
                        style = HirupTextStyles.BodyMStrong,
                        color = ScoreGreatInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Draggable circular gradient thumb
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .offset { IntOffset(offsetX.value.roundToInt(), 0) }
                    .size(thumbSize)
                    .shadow(
                        elevation = 6.dp,
                        shape = CircleShape,
                        ambientColor = ShadowBlue,
                        spotColor = ShadowBlue
                    )
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            colors = if (isConfirmed) {
                                listOf(ScoreGreat, ScoreGreatInk)
                            } else {
                                listOf(ColorBrand, ColorBrandEnd)
                            },
                            start = Offset(0f, 0f),
                            end = Offset(140f, 120f)
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(id = iconRes),
                    contentDescription = null,
                    tint = ColorOnBrand,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

@Composable
fun DarkInsightCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(28.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(ColorInk)
    ) {
        // Subtle blue-cyan glow matching Figma Ellipse (16:752 / 16:1027)
        Canvas(modifier = Modifier.matchParentSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x664688BD), Color.Transparent),
                    center = Offset(size.width * 0.88f, -size.height * 0.12f),
                    radius = size.width * 0.56f
                ),
                center = Offset(size.width * 0.88f, -size.height * 0.12f),
                radius = size.width * 0.56f
            )
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            content = content
        )
    }
}

@Composable
fun HirupToggle(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    contentDescription: String,
    modifier: Modifier = Modifier
) {
    val trackColor by animateColorAsState(
        targetValue = if (checked) ColorBrand else ToggleOffTrack,
        label = "toggleTrack"
    )
    val thumbColor by animateColorAsState(
        targetValue = if (checked) GlassWhitePure else ColorInk2,
        label = "toggleThumb"
    )
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 23.dp else 5.dp,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "toggleOffset"
    )

    Box(
        modifier = modifier
            .size(width = 52.dp, height = 32.dp)
            .clip(CircleShape)
            .background(trackColor)
            .then(
                if (!checked) Modifier.border(1.25.dp, ColorInk2.copy(alpha = 0.5f), CircleShape)
                else Modifier
            )
            .semantics { this.contentDescription = contentDescription }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                role = Role.Switch
            ) { onCheckedChange(!checked) },
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            modifier = Modifier
                .offset(x = thumbOffset)
                .size(if (checked) 24.dp else 18.dp)
                .clip(CircleShape)
                .background(thumbColor)
        )
    }
}

@Composable
fun FloatingNav(
    activeTab: HirupTab,
    onSelectTab: (HirupTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val tabs = HirupTab.entries
    val activeIndex = tabs.indexOf(activeTab).coerceAtLeast(0)
    val shape = CircleShape

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .height(68.dp)
            .shadow(
                elevation = 20.dp,
                shape = shape,
                ambientColor = ShadowFloat,
                spotColor = ShadowFloat
            )
            .clip(shape)
            .background(ColorInk)
            .border(1.dp, GlassWhitePure.copy(alpha = 0.08f), shape)
            .padding(6.dp)
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val slotWidth = maxWidth / tabs.size
            val indicatorOffset by animateDpAsState(
                targetValue = slotWidth * activeIndex,
                animationSpec = spring(
                    dampingRatio = 0.88f,
                    stiffness = Spring.StiffnessHigh
                ),
                label = "navIndicatorOffset"
            )

            // Smooth sliding aqua pill indicator
            Box(
                modifier = Modifier
                    .offset(x = indicatorOffset)
                    .width(slotWidth)
                    .fillMaxHeight()
                    .clip(CircleShape)
                    .background(ColorBrandSoft)
            )

            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                tabs.forEach { tab ->
                    val selected = tab == activeTab
                    val contentColor by animateColorAsState(
                        targetValue = if (selected) ColorInk else ColorOnBrand.copy(alpha = 0.72f),
                        label = "navTabColor_${tab.route}"
                    )

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(CircleShape)
                            .semantics { contentDescription = tab.label }
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                role = Role.Tab
                            ) { onSelectTab(tab) },
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            painter = painterResource(id = tab.iconRes),
                            contentDescription = null,
                            tint = contentColor,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = tab.label,
                            style = HirupTextStyles.Caption.copy(
                                fontSize = 11.sp,
                                lineHeight = 14.sp,
                                letterSpacing = 0.sp
                            ),
                            color = contentColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun LocationRequiredCard(
    message: String?,
    onEnableLocation: () -> Unit,
    onAddManualLocation: () -> Unit,
    modifier: Modifier = Modifier
) {
    GlassCard(
        modifier = modifier.fillMaxWidth(),
        cornerRadius = 28.dp,
        contentPadding = PaddingValues(22.dp)
    ) {
        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(CircleShape)
                .background(ColorBrandSoft.copy(alpha = 0.45f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_pin),
                contentDescription = null,
                tint = ColorBrand,
                modifier = Modifier.size(24.dp)
            )
        }
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = "Lokasi harus hidup",
            style = HirupTextStyles.TitleL,
            color = ColorInk
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = message ?: "Izinkan akses lokasi dan hidupkan GPS agar Hirup dapat membaca kualitas udara dan cuaca akurat di sekitarmu.",
            style = HirupTextStyles.BodyM,
            color = ColorInk2
        )
        Spacer(modifier = Modifier.height(18.dp))
        HirupPrimaryButton(
            label = "Aktifkan Lokasi",
            onClick = onEnableLocation
        )
        Spacer(modifier = Modifier.height(10.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 44.dp)
                .clip(CircleShape)
                .clickable(role = Role.Button, onClick = onAddManualLocation),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Atau cari lokasi manual",
                style = HirupTextStyles.LabelS,
                color = ColorBrand
            )
        }
    }
}

@Composable
fun BulbBadge(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(ColorBrandSoft16),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painter = painterResource(id = R.drawable.ic_bulb),
            contentDescription = null,
            tint = ColorBrandSoft,
            modifier = Modifier.size(20.dp)
        )
    }
}

fun semanticInkForScore(score: Int): Color = when (ScoreLevel.fromScore(score)) {
    ScoreLevel.GREAT -> ScoreGreatInk
    ScoreLevel.GOOD -> ScoreGoodInk
    ScoreLevel.FAIR -> ScoreFairInk
}

object IndonesianFormat {
    private val ID_LOCALE = Locale("id", "ID")
    private val FULL_DATE = DateTimeFormatter.ofPattern("EEEE, d MMMM", ID_LOCALE)
    private val SHORT_DATE = DateTimeFormatter.ofPattern("EEEE, d MMM", ID_LOCALE)
    private val TIME_DOT = DateTimeFormatter.ofPattern("HH.mm", Locale.US)

    fun greetingPrefix(): String {
        val hour = LocalTime.now().hour
        return when {
            hour < 11 -> "Pagi"
            hour < 15 -> "Siang"
            hour < 18 -> "Sore"
            else -> "Malam"
        }
    }

    fun formatFullDate(isoDate: String?): String {
        val date = parseDateOrToday(isoDate)
        return capitalizeFirst(date.format(FULL_DATE))
    }

    fun formatShortDate(isoDate: String?): String {
        val date = parseDateOrToday(isoDate)
        return capitalizeFirst(date.format(SHORT_DATE))
    }

    fun formatTimeFromMillis(millis: Long): String {
        if (millis <= 0L) return LocalTime.now().format(TIME_DOT)
        val ldt = Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).toLocalTime()
        return ldt.format(TIME_DOT)
    }

    private fun parseDateOrToday(isoDate: String?): LocalDate {
        if (isoDate.isNullOrBlank()) return LocalDate.now()
        return try {
            LocalDate.parse(isoDate, DateTimeFormatter.ISO_LOCAL_DATE)
        } catch (_: Exception) {
            LocalDate.now()
        }
    }

    private fun capitalizeFirst(s: String): String {
        return s.replaceFirstChar { if (it.isLowerCase()) it.titlecase(ID_LOCALE) else it.toString() }
    }
}
