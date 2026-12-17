package com.hirup.app.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitHorizontalTouchSlopOrCancellation
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.horizontalDrag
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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt
import com.hirup.app.R
import com.hirup.app.domain.SportScoreCalculator
import com.hirup.app.domain.model.ScoreLevel
import com.hirup.app.ui.theme.BgBottom
import com.hirup.app.ui.theme.BgTop
import com.hirup.app.ui.theme.ColorBrand
import com.hirup.app.ui.theme.ColorBrandEnd
import com.hirup.app.ui.theme.ColorBrandSoft
import com.hirup.app.ui.theme.ColorBrandSoft16
import com.hirup.app.ui.theme.ColorBrandSoft60
import com.hirup.app.ui.theme.ColorInk
import com.hirup.app.ui.theme.ColorInk2
import com.hirup.app.ui.theme.ColorInk3
import com.hirup.app.ui.theme.ColorOnBrand
import com.hirup.app.ui.theme.GlassBorder
import com.hirup.app.ui.theme.GlassSurface
import com.hirup.app.ui.theme.GlassWhite95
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

        val resetSpring = spring<Float>(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        )

        // Track interaction layer: tap nudges the thumb as a slide hint; horizontal drag on thumb slides to confirm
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
                                offsetX.animateTo(targetValue = 0f, animationSpec = resetSpring)
                            }
                        }
                    }
                }
                .pointerInput(maxDragPx) {
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        // Ignore drags starting outside the thumb grab zone so parent HorizontalPager can swipe freely
                        if (isConfirmed || down.position.x > paddingPx + offsetX.value + thumbPx + extraGrabPx) {
                            return@awaitEachGesture
                        }
                        var currentDragX = offsetX.value
                        val drag = awaitHorizontalTouchSlopOrCancellation(down.id) { change, over ->
                            change.consume()
                            currentDragX = (currentDragX + over).coerceIn(0f, maxDragPx)
                            scope.launch { offsetX.snapTo(currentDragX) }
                        } ?: return@awaitEachGesture

                        val completed = horizontalDrag(drag.id) { change ->
                            val dragAmount = change.positionChange().x
                            change.consume()
                            currentDragX = (currentDragX + dragAmount).coerceIn(0f, maxDragPx)
                            scope.launch { offsetX.snapTo(currentDragX) }
                        }

                        if (completed && currentDragX >= maxDragPx * 0.75f) {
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
                                delay(500)
                                currentOnClick()
                                delay(450)
                                offsetX.animateTo(targetValue = 0f, animationSpec = resetSpring)
                                isConfirmed = false
                            }
                        } else {
                            scope.launch {
                                offsetX.animateTo(targetValue = 0f, animationSpec = resetSpring)
                            }
                        }
                    }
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
    modifier: Modifier = Modifier,
    pagePosition: Float = activeTab.ordinal.toFloat()
) {
    val tabs = HirupTab.entries
    val clampedPosition = pagePosition.coerceIn(0f, (tabs.size - 1).toFloat())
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
            val indicatorOffset = slotWidth * clampedPosition

            // Smooth sliding aqua pill indicator synced with pager swipe progress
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
                tabs.forEachIndexed { index, tab ->
                    val selectionWeight = (1f - abs(clampedPosition - index)).coerceIn(0f, 1f)
                    val contentColor = lerp(
                        ColorOnBrand.copy(alpha = 0.72f),
                        ColorInk,
                        selectionWeight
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

@Stable
class ActiveHoursState(initialStart: Int, initialEnd: Int) {
    private val initialBounds = SportScoreCalculator.clampActiveHours(initialStart, initialEnd, false)

    var startHour by mutableIntStateOf(initialBounds[0])
        private set
    var endHour by mutableIntStateOf(initialBounds[1])
        private set
    var startText by mutableStateOf(formatHourTwoDigits(initialBounds[0]))
        private set
    var endText by mutableStateOf(formatHourTwoDigits(initialBounds[1]))
        private set
    private var lastEditedEnd = false

    val hasInputConflict: Boolean
        get() {
            val s = startText.toIntOrNull()
            val e = endText.toIntOrNull()
            val minStart = SportScoreCalculator.MIN_ACTIVE_HOUR
            val maxEnd = SportScoreCalculator.MAX_ACTIVE_HOUR
            return (s != null && s !in minStart..(maxEnd - 1)) ||
                    (e != null && e !in (minStart + 1)..maxEnd) ||
                    (s != null && e != null && e - s < 1)
        }

    fun onSliderChange(range: ClosedFloatingPointRange<Float>) {
        val minStart = SportScoreCalculator.MIN_ACTIVE_HOUR
        val maxEnd = SportScoreCalculator.MAX_ACTIVE_HOUR
        val s = range.start.roundToInt().coerceIn(minStart, maxEnd - 1)
        val e = range.endInclusive.roundToInt().coerceIn(minStart + 1, maxEnd)
        if (e - s >= 1) {
            startHour = s
            endHour = e
            startText = formatHourTwoDigits(s)
            endText = formatHourTwoDigits(e)
        }
    }

    fun onStartTextChange(raw: String) {
        val minStart = SportScoreCalculator.MIN_ACTIVE_HOUR
        val maxEnd = SportScoreCalculator.MAX_ACTIVE_HOUR
        val digits = raw.filter { it.isDigit() }.take(2)
        startText = digits
        lastEditedEnd = false
        val parsed = digits.toIntOrNull() ?: return
        val targetEnd = endText.toIntOrNull()?.takeIf { it in (minStart + 1)..maxEnd } ?: endHour
        if (parsed in minStart..(maxEnd - 1) && targetEnd - parsed >= 1) {
            startHour = parsed
            endHour = targetEnd
        }
    }

    fun onEndTextChange(raw: String) {
        val minStart = SportScoreCalculator.MIN_ACTIVE_HOUR
        val maxEnd = SportScoreCalculator.MAX_ACTIVE_HOUR
        val digits = raw.filter { it.isDigit() }.take(2)
        endText = digits
        lastEditedEnd = true
        val parsed = digits.toIntOrNull() ?: return
        val targetStart = startText.toIntOrNull()?.takeIf { it in minStart..(maxEnd - 1) } ?: startHour
        if (parsed in (minStart + 1)..maxEnd && parsed - targetStart >= 1) {
            startHour = targetStart
            endHour = parsed
        }
    }

    fun commitInputs(): Pair<Int, Int> {
        val rawStart = startText.toIntOrNull() ?: startHour
        val rawEnd = endText.toIntOrNull() ?: endHour
        val bounds = SportScoreCalculator.clampActiveHours(rawStart, rawEnd, lastEditedEnd)
        startHour = bounds[0]
        endHour = bounds[1]
        startText = formatHourTwoDigits(bounds[0])
        endText = formatHourTwoDigits(bounds[1])
        return bounds[0] to bounds[1]
    }

    private fun formatHourTwoDigits(hour: Int): String = String.format(Locale.US, "%02d", hour)
}

@Composable
fun rememberActiveHoursState(initialStart: Int, initialEnd: Int): ActiveHoursState {
    return remember(initialStart, initialEnd) { ActiveHoursState(initialStart, initialEnd) }
}

/**
 * Shared daily active hours picker supporting both a 1-hour-minimum RangeSlider (04.00-22.00)
 * and synchronized numeric hour inputs.
 */
@Composable
fun ActiveHoursSelector(
    state: ActiveHoursState,
    modifier: Modifier = Modifier
) {
    val focusManager = LocalFocusManager.current

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = String.format(Locale.US, "%02d.00 – %02d.00", state.startHour, state.endHour),
                style = HirupTextStyles.DisplayL,
                color = ColorBrand
            )
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(ColorBrandSoft.copy(alpha = 0.45f))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "${state.endHour - state.startHour} jam",
                    style = HirupTextStyles.LabelS,
                    color = ColorBrand
                )
            }
        }

        Column(modifier = Modifier.fillMaxWidth()) {
            RangeSlider(
                value = state.startHour.toFloat()..state.endHour.toFloat(),
                onValueChange = state::onSliderChange,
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

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            HourNumberField(
                label = "Jam mulai",
                value = state.startText,
                onValueChange = state::onStartTextChange,
                imeAction = ImeAction.Next,
                onImeAction = {
                    state.commitInputs()
                    focusManager.moveFocus(FocusDirection.Next)
                },
                onFocusLost = { state.commitInputs() },
                modifier = Modifier.weight(1f)
            )
            HourNumberField(
                label = "Jam selesai",
                value = state.endText,
                onValueChange = state::onEndTextChange,
                imeAction = ImeAction.Done,
                onImeAction = {
                    state.commitInputs()
                    focusManager.clearFocus()
                },
                onFocusLost = { state.commitInputs() },
                modifier = Modifier.weight(1f)
            )
        }

        if (state.hasInputConflict) {
            Text(
                text = "Rentang minimal 1 jam (mulai 04–21, selesai 05–22). Otomatis disesuaikan saat disimpan.",
                style = HirupTextStyles.Caption,
                color = ScoreFairInk
            )
        }
    }
}

@Composable
private fun HourNumberField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    imeAction: ImeAction,
    onImeAction: () -> Unit,
    onFocusLost: () -> Unit,
    modifier: Modifier = Modifier
) {
    var wasFocused by remember { mutableStateOf(false) }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = label,
            style = HirupTextStyles.Caption,
            color = ColorInk2
        )
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            placeholder = {
                Text("00", style = HirupTextStyles.TitleM, color = ColorInk3)
            },
            suffix = {
                Text(".00", style = HirupTextStyles.BodyMStrong, color = ColorInk3)
            },
            textStyle = HirupTextStyles.TitleM.copy(color = ColorInk),
            shape = RoundedCornerShape(16.dp),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number,
                imeAction = imeAction
            ),
            keyboardActions = KeyboardActions(
                onNext = { onImeAction() },
                onDone = { onImeAction() }
            ),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = GlassWhitePure,
                unfocusedContainerColor = GlassWhite95,
                focusedBorderColor = ColorBrand,
                unfocusedBorderColor = GlassBorder
            ),
            modifier = Modifier
                .fillMaxWidth()
                .onFocusChanged { focusState ->
                    if (focusState.isFocused) {
                        wasFocused = true
                    } else if (wasFocused) {
                        wasFocused = false
                        onFocusLost()
                    }
                }
        )
    }
}

data class HirupDropdownOption<T>(
    val value: T,
    val label: String,
    val subtitle: String? = null
)

/**
 * Custom glassmorphic dropdown pill with smooth scale/fade popup menu,
 * rotating chevron, soft blue elevation, and checked active highlight.
 */
@Composable
fun <T> HirupGlassDropdown(
    selectedValue: T,
    options: List<HirupDropdownOption<T>>,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    menuTitle: String? = null,
    contentDescription: String = "Pilih opsi",
    menuWidth: Dp = 184.dp
) {
    var expanded by remember { mutableStateOf(false) }
    val expandedState = remember { MutableTransitionState(false) }
    expandedState.targetState = expanded

    val chevronRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "dropdownChevron"
    )
    val triggerBorderColor by animateColorAsState(
        targetValue = if (expanded) ColorBrand.copy(alpha = 0.42f) else GlassBorder,
        animationSpec = tween(150),
        label = "dropdownBorder"
    )

    val selectedLabel = options.firstOrNull { it.value == selectedValue }?.label ?: ""
    val density = LocalDensity.current
    val verticalGapPx = with(density) { 8.dp.roundToPx() }
    val marginPx = with(density) { 12.dp.roundToPx() }

    val positionProvider = remember(verticalGapPx, marginPx) {
        object : PopupPositionProvider {
            override fun calculatePosition(
                anchorBounds: IntRect,
                windowSize: IntSize,
                layoutDirection: LayoutDirection,
                popupContentSize: IntSize
            ): IntOffset {
                val x = (anchorBounds.right - popupContentSize.width)
                    .coerceIn(
                        marginPx,
                        (windowSize.width - popupContentSize.width - marginPx).coerceAtLeast(marginPx)
                    )
                val yBelow = anchorBounds.bottom + verticalGapPx
                val y = if (yBelow + popupContentSize.height + marginPx <= windowSize.height) {
                    yBelow
                } else {
                    (anchorBounds.top - popupContentSize.height - verticalGapPx).coerceAtLeast(marginPx)
                }
                return IntOffset(x, y)
            }
        }
    }

    Box(modifier = modifier) {
        // Trigger pill
        Row(
            modifier = Modifier
                .defaultMinSize(minHeight = 42.dp)
                .shadow(
                    elevation = if (expanded) 12.dp else 6.dp,
                    shape = CircleShape,
                    ambientColor = ShadowBlue,
                    spotColor = ShadowBlue
                )
                .clip(CircleShape)
                .background(GlassWhitePure)
                .border(1.dp, triggerBorderColor, CircleShape)
                .clickable(role = Role.DropdownList) { expanded = !expanded }
                .padding(start = 14.dp, end = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Text(
                text = selectedLabel,
                style = HirupTextStyles.LabelS.copy(fontWeight = FontWeight.SemiBold),
                color = if (expanded) ColorBrand else ColorInk
            )
            Icon(
                painter = painterResource(id = R.drawable.ic_chevron_down),
                contentDescription = contentDescription,
                tint = if (expanded) ColorBrand else ColorInk2,
                modifier = Modifier
                    .size(16.dp)
                    .graphicsLayer { rotationZ = chevronRotation }
            )
        }

        // Custom glass popup menu
        if (expandedState.currentState || expandedState.targetState) {
            Popup(
                popupPositionProvider = positionProvider,
                onDismissRequest = { expanded = false },
                properties = PopupProperties(focusable = true)
            ) {
                AnimatedVisibility(
                    visibleState = expandedState,
                    enter = fadeIn(tween(150)) + scaleIn(
                        initialScale = 0.90f,
                        transformOrigin = TransformOrigin(0.92f, 0f),
                        animationSpec = spring(
                            dampingRatio = 0.82f,
                            stiffness = Spring.StiffnessMedium
                        )
                    ),
                    exit = fadeOut(tween(110)) + scaleOut(
                        targetScale = 0.94f,
                        transformOrigin = TransformOrigin(0.92f, 0f),
                        animationSpec = tween(110)
                    )
                ) {
                    val menuShape = RoundedCornerShape(22.dp)
                    Column(
                        modifier = Modifier
                            .width(menuWidth)
                            .shadow(
                                elevation = 18.dp,
                                shape = menuShape,
                                ambientColor = ShadowBlue,
                                spotColor = ShadowBlue
                            )
                            .clip(menuShape)
                            .background(GlassWhitePure.copy(alpha = 0.97f))
                            .border(1.dp, GlassBorder, menuShape)
                            .padding(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (!menuTitle.isNullOrBlank()) {
                            Text(
                                text = menuTitle,
                                style = HirupTextStyles.Caption,
                                color = ColorInk3,
                                modifier = Modifier.padding(start = 10.dp, end = 10.dp, top = 4.dp, bottom = 4.dp)
                            )
                        }
                        options.forEach { option ->
                            val isSelected = option.value == selectedValue
                            val itemShape = RoundedCornerShape(14.dp)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(itemShape)
                                    .background(
                                        if (isSelected) ColorBrand.copy(alpha = 0.09f)
                                        else Color.Transparent
                                    )
                                    .then(
                                        if (isSelected) {
                                            Modifier.border(
                                                1.dp,
                                                ColorBrand.copy(alpha = 0.20f),
                                                itemShape
                                            )
                                        } else {
                                            Modifier
                                        }
                                    )
                                    .clickable(role = Role.RadioButton) {
                                        onSelect(option.value)
                                        expanded = false
                                    }
                                    .padding(horizontal = 12.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(1.dp)
                                ) {
                                    Text(
                                        text = option.label,
                                        style = HirupTextStyles.LabelS.copy(
                                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium
                                        ),
                                        color = if (isSelected) ColorBrand else ColorInk
                                    )
                                    if (!option.subtitle.isNullOrBlank()) {
                                        Text(
                                            text = option.subtitle,
                                            style = HirupTextStyles.Caption.copy(
                                                fontSize = 11.sp,
                                                letterSpacing = 0.sp
                                            ),
                                            color = if (isSelected) ColorBrand.copy(alpha = 0.72f) else ColorInk3
                                        )
                                    }
                                }
                                if (isSelected) {
                                    Box(
                                        modifier = Modifier
                                            .size(20.dp)
                                            .clip(CircleShape)
                                            .background(ColorBrand),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Canvas(modifier = Modifier.size(10.dp)) {
                                            val path = Path().apply {
                                                moveTo(size.width * 0.14f, size.height * 0.54f)
                                                lineTo(size.width * 0.42f, size.height * 0.80f)
                                                lineTo(size.width * 0.88f, size.height * 0.22f)
                                            }
                                            drawPath(
                                                path = path,
                                                color = ColorOnBrand,
                                                style = Stroke(
                                                    width = 1.9.dp.toPx(),
                                                    cap = StrokeCap.Round,
                                                    join = StrokeJoin.Round
                                                )
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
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

    /**
     * Returns a concise middle greeting phrase (keeps the full DisplayHero greeting to 2 crisp lines)
     * tailored to daypart, today vs tomorrow, and score quality.
     */
    fun greetingMiddlePhrase(
        activityVerb: String,
        score: Int,
        forTomorrow: Boolean,
        seed: Int
    ): String {
        val hour = LocalTime.now().hour
        val variants = if (forTomorrow) {
            when {
                score >= 80 -> listOf(
                    "Besok segar buat $activityVerb",
                    "Besok udara mantap buat $activityVerb",
                    "Besok paling segar $activityVerb"
                )
                score >= 60 -> listOf(
                    "Besok paling enak $activityVerb",
                    "Besok cocok buat $activityVerb",
                    "Besok waktunya $activityVerb"
                )
                else -> listOf(
                    "Besok opsi terbaik $activityVerb",
                    "Besok paling aman $activityVerb",
                    "Besok jadwal terbaik $activityVerb"
                )
            }
        } else {
            when {
                score >= 80 -> when {
                    hour < 11 -> listOf("Udara segar buat $activityVerb", "Pagi ini mantap $activityVerb")
                    hour < 15 -> listOf("Nanti segar buat $activityVerb", "Udara mantap buat $activityVerb")
                    hour < 18 -> listOf("Sore ini segar buat $activityVerb", "Udara mantap buat $activityVerb")
                    else -> listOf("Malam ini segar buat $activityVerb", "Udara mantap buat $activityVerb")
                }
                score >= 60 -> when {
                    hour < 11 -> listOf("Hari ini paling enak $activityVerb", "Cocok buat $activityVerb")
                    hour < 15 -> listOf("Nanti paling enak $activityVerb", "Jadwal pas buat $activityVerb")
                    hour < 18 -> listOf("Sore ini enak buat $activityVerb", "Waktu pas buat $activityVerb")
                    else -> listOf("Malam ini enak buat $activityVerb", "Masih cocok $activityVerb")
                }
                else -> listOf(
                    "Opsi terbaik $activityVerb",
                    "Jam paling aman $activityVerb",
                    "Jadwal terbaik $activityVerb"
                )
            }
        }
        val idx = Math.floorMod(seed, variants.size)
        return variants[idx]
    }

    data class ContextualHint(val title: String, val body: String)

    /**
     * Picks a condition-aware outdoor sport tip tailored to the active forecast's
     * dominant factor (air quality, rain, heat, UV, sensitive mode, or great conditions).
     */
    fun contextualHint(
        scoredHour: com.hirup.app.domain.model.ScoredHour?,
        activityVerb: String,
        sensitiveMode: Boolean,
        seed: Int,
        tropicalClimateMode: Boolean = false,
        dayBestScore: Int = scoredHour?.totalScore ?: 100,
        dayBestHourText: String? = scoredHour?.formattedHour()
    ): ContextualHint {
        if (scoredHour == null) {
            return ContextualHint(
                title = "Aktifkan lokasi untuk tips akurat",
                body = "Tips olahraga Hirup menyesuaikan kondisi AQI, suhu terasa, hujan, dan UV secara real-time di lokasimu."
            )
        }

        // Tropical Climate Mode: when every active hour stays below 60, explicitly suggest indoor workout
        if (tropicalClimateMode && dayBestScore < 60) {
            val bestSlot = dayBestHourText ?: scoredHour.formattedHour()
            val indoorVariants = listOf(
                ContextualHint(
                    "Pertimbangkan latihan indoor",
                    "Skor terbaik baru $dayBestScore/100 (di bawah batas oke). Latihan di dalam ruangan lebih aman—atau pilih jam $bestSlot dengan intensitas ringan."
                ),
                ContextualHint(
                    "Udara kurang ideal seharian",
                    "Tertinggi hari ini $dayBestScore/100 di jam $bestSlot. Coba sesi indoor dulu agar tetap aktif tanpa paparan polusi tinggi."
                )
            )
            return indoorVariants[Math.floorMod(seed, indoorVariants.size)]
        }

        val candidates: List<ContextualHint> = when {
            scoredHour.totalScore >= 80 -> listOf(
                ContextualHint(
                    "Momen emas buat $activityVerb!",
                    "Udara bersih dan cuaca bersahabat. Manfaatkan jendela waktu ini untuk sesi $activityVerb terbaikmu."
                ),
                ContextualHint(
                    "Kondisi luar ruang sangat ideal",
                    "Jangan lupa pemanasan 5 menit sebelum mulai dan pendinginan setelah selesai agar otot tetap lentur."
                ),
                ContextualHint(
                    "Pas buat sesi lebih panjang",
                    "Dengan AQI rendah dan suhu nyaman, ini waktu tepat untuk latihan durasi lebih lama tanpa cepat lelah."
                )
            )
            scoredHour.precipProb >= 55 || scoredHour.precipMm >= 1.0 ||
                (scoredHour.worstFactorName == "Hujan" && scoredHour.rainSubScore < 60) -> listOf(
                ContextualHint(
                    "Waspada jalan licin & hujan",
                    "Peluang hujan cukup tinggi (${scoredHour.precipProb}%). Pakai sepatu dengan grip baik atau geser ke slot yang lebih kering."
                ),
                ContextualHint(
                    "Udara sering lebih bersih usai hujan",
                    "Hujan membantu menurunkan debu dan PM2.5. Cek grafik Per jam 1–2 jam setelah hujan reda untuk slot segar."
                ),
                ContextualHint(
                    "Siapkan opsi latihan ringan",
                    "Kalau hujan turun mendadak, pemanasan atau latihan di dalam ruangan tetap menjaga ritme harianmu."
                )
            )
            scoredHour.usAqi >= 151 || scoredHour.pm25 >= 55.0 ||
                (scoredHour.worstFactorName == "Udara" && scoredHour.airSubScore < 55) -> listOf(
                ContextualHint(
                    "Polusi udara sedang tinggi",
                    "Hindari rute tepi jalan raya saat AQI tinggi. Pilih taman berpepohonan atau geser ke jam yang lebih bersih."
                ),
                ContextualHint(
                    "Pagi belum tentu paling bersih",
                    "Di kota padat, PM2.5 sering menumpuk dari malam hingga pagi. Cek grafik Per jam untuk cari jendela udara terbaik."
                ),
                ContextualHint(
                    "Turunkan intensitas saat AQI tinggi",
                    "Saat napas lebih cepat, partikel halus lebih banyak terhirup. Pilih tempo santai atau kurangi durasi sesi."
                )
            )
            scoredHour.apparentTemp >= 32.0 || scoredHour.humidity >= 85 ||
                (scoredHour.worstFactorName == "Panas" && scoredHour.heatSubScore < 60) -> listOf(
                ContextualHint(
                    "Suhu terasa cukup menyengat",
                    "Kelembapan tinggi membuat keringat sulit menguap. Minum air sebelum keluar dan bawa botol minum."
                ),
                ContextualHint(
                    "Jaga hidrasi & atur pace",
                    "Saat terasa di atas 32°C, jantung bekerja lebih keras. Mulai dengan tempo santai dan hindari sprint panjang."
                ),
                ContextualHint(
                    "Pilih pakaian ringan & cerah",
                    "Bahan yang mudah menyerap keringat dan berwarna terang membantu tubuh melepas panas lebih cepat."
                )
            )
            scoredHour.uvIndex >= 6.0 ||
                (scoredHour.worstFactorName == "UV" && scoredHour.uvSubScore < 60) -> listOf(
                ContextualHint(
                    "Indeks UV sedang tinggi",
                    "Gunakan sunscreen minimal SPF 30, topi, atau kacamata hitam sebelum beraktivitas di luar ruangan."
                ),
                ContextualHint(
                    "Cari rute yang lebih teduh",
                    "Paparan UV paling kuat di antara jam 10.00–15.00. Jalur berpohon atau jadwal pagi/sore jauh lebih ramah kulit."
                )
            )
            sensitiveMode && scoredHour.usAqi >= 80 -> listOf(
                ContextualHint(
                    "Mode sensitif aktif",
                    "Hirup memprioritaskan kualitas udara (bobot 50%). Utamakan jam dengan AQI di bawah 100 agar napas tetap lega."
                ),
                ContextualHint(
                    "Dengarkan respons napasmu",
                    "Jika terasa kurang nyaman atau tenggorokan kering saat di luar, kurangi tempo dan istirahat di ruang bersih."
                )
            )
            else -> listOf(
                ContextualHint(
                    "Cukup nyaman untuk di luar",
                    "Kondisi tergolong oke untuk $activityVerb. Cek grafik Per jam kalau mau cari skor tertinggi hari ini."
                ),
                ContextualHint(
                    "Pantau perubahan jam sibuk",
                    "Kualitas udara bisa berubah cepat saat jam berangkat dan pulang kerja. Aktifkan pengingat 15 menit sebelum jam terbaik."
                ),
                ContextualHint(
                    "Pagi belum tentu terbaik",
                    "Di kota padat, PM2.5 bisa menumpuk di pagi hari. Bandingkan slot Pagi, Siang, dan Sore sebelum berangkat."
                )
            )
        }

        return candidates[Math.floorMod(seed, candidates.size)]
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
