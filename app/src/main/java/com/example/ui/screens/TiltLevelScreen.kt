package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.sensor.InstrumentMath
import com.example.ui.InstrumentUiState
import com.example.ui.components.InstrumentBezel
import com.example.ui.components.InstrumentReadoutPill
import com.example.ui.components.ReadoutDivider
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.MeridianTheme
import kotlin.math.hypot

@Composable
fun TiltLevelScreen(
    uiState: InstrumentUiState,
    modifier: Modifier = Modifier,
) {
    val instrumentColors = MeridianTheme.instrumentColors
    val primaryColor = MaterialTheme.colorScheme.primary
    val outlineColor = MaterialTheme.colorScheme.outline

    val animatedTiltX by animateFloatAsState(
        targetValue = uiState.tiltXDegrees,
        animationSpec = tween(durationMillis = 60, easing = LinearEasing),
        label = "tilt_x_anim"
    )
    val animatedTiltY by animateFloatAsState(
        targetValue = uiState.tiltYDegrees,
        animationSpec = tween(durationMillis = 60, easing = LinearEasing),
        label = "tilt_y_anim"
    )
    val targetRingColor by animateColorAsState(
        targetValue = if (uiState.isLevel) primaryColor else outlineColor,
        animationSpec = tween(durationMillis = 120),
        label = "bullseye_ring_color"
    )
    val targetRingStroke by animateDpAsState(
        targetValue = if (uiState.isLevel) 2.5.dp else 1.5.dp,
        animationSpec = tween(durationMillis = 120),
        label = "bullseye_ring_stroke"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Top Header
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = stringResource(R.string.inclinometer_label),
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.6.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = stringResource(R.string.tilt_level_title),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.testTag("tilt_level_title")
            )
        }

        // Central Bullseye X/Y Tilt Instrument
        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            val bezelSize = min(320.dp, min(maxWidth, maxHeight - 24.dp)).coerceAtLeast(210.dp)
            val bullseyeDesc = stringResource(R.string.bullseye_description)

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                InstrumentBezel(
                    size = bezelSize,
                    modifier = Modifier.semantics { contentDescription = bullseyeDesc }
                ) {
                    val textMeasurer = rememberTextMeasurer()
                    val outlineVariant = MaterialTheme.colorScheme.outlineVariant

                    BullseyeTargetCanvas(
                        ringColor = targetRingColor,
                        ringStrokeWidth = targetRingStroke.value,
                        isLevel = uiState.isLevel,
                        ringOuter = instrumentColors.ringOuter,
                        ringInner = instrumentColors.ringBullseyeInner,
                        axisColor = outlineVariant,
                        axisTickColor = instrumentColors.axisTick,
                        axisLabelColor = outlineColor,
                        textMeasurer = textMeasurer,
                        modifier = Modifier.fillMaxSize()
                    )

                    // Live Moving Tilt Point
                    val wellRadiusPx = with(androidx.compose.ui.platform.LocalDensity.current) {
                        ((bezelSize - 32.dp) / 2f).toPx()
                    }
                    val scale = (wellRadiusPx * 2f) / 280f
                    val pxPerDeg = 7.2f * scale
                    val maxRadius = 96f * scale

                    val rawDx = animatedTiltX * pxPerDeg
                    val rawDy = -animatedTiltY * pxPerDeg
                    val mag = hypot(rawDx.toDouble(), rawDy.toDouble()).toFloat()
                    val (dx, dy) = if (mag > maxRadius && mag > 0f) {
                        (rawDx / mag * maxRadius) to (rawDy / mag * maxRadius)
                    } else {
                        rawDx to rawDy
                    }

                    Box(
                        modifier = Modifier
                            .graphicsLayer {
                                translationX = dx
                                translationY = dy
                            }
                            .size(44.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        // Warm lamp-glow aura behind bullseye point
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        instrumentColors.lampGlow.copy(alpha = 0.55f),
                                        Color.Transparent
                                    )
                                )
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(primaryColor)
                                .testTag("tilt_point"),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.onPrimary)
                            )
                        }
                    }
                }

                if (!uiState.hasTiltSensor) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = stringResource(R.string.sensor_unavailable_tilt),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Current Tilt Float Readout Pill
        InstrumentReadoutPill(modifier = Modifier.testTag("tilt_readout_pill")) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = stringResource(R.string.axis_x_label),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = InstrumentMath.formatSignedDegrees(uiState.tiltXDegrees),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.testTag("tilt_x_readout")
                )
            }

            ReadoutDivider()

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = stringResource(R.string.axis_y_label),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = InstrumentMath.formatSignedDegrees(uiState.tiltYDegrees),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.testTag("tilt_y_readout")
                )
            }
        }
    }
}

@Composable
private fun BullseyeTargetCanvas(
    ringColor: Color,
    ringStrokeWidth: Float,
    isLevel: Boolean,
    ringOuter: Color,
    ringInner: Color,
    axisColor: Color,
    axisTickColor: Color,
    axisLabelColor: Color,
    textMeasurer: androidx.compose.ui.text.TextMeasurer,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val scale = size.minDimension / 280f

        // Outer concentric rings
        drawCircle(
            color = ringOuter,
            radius = 122f * scale,
            center = Offset(cx, cy),
            style = Stroke(width = 1.dp.toPx())
        )
        drawCircle(
            color = ringOuter,
            radius = 84f * scale,
            center = Offset(cx, cy),
            style = Stroke(
                width = 1.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(
                    intervals = floatArrayOf(3.dp.toPx(), 4.dp.toPx())
                )
            )
        )
        drawCircle(
            color = ringInner,
            radius = 46f * scale,
            center = Offset(cx, cy),
            style = Stroke(width = 1.dp.toPx())
        )

        // X and Y Axis Cross
        drawLine(
            color = axisColor,
            start = Offset(16f * scale, cy),
            end = Offset(264f * scale, cy),
            strokeWidth = 1.2.dp.toPx()
        )
        drawLine(
            color = axisColor,
            start = Offset(cx, 16f * scale),
            end = Offset(cx, 264f * scale),
            strokeWidth = 1.2.dp.toPx()
        )

        // Axis Graduation Ticks
        val offsets = intArrayOf(-96, -72, -48, -24, 24, 48, 72, 96)
        val tickStroke = 1.dp.toPx()
        offsets.forEach { d ->
            val tickLen = if (kotlin.math.abs(d) % 48 == 0) 5f * scale else 3f * scale
            val offsetScaled = d * scale
            // X-axis vertical tick
            drawLine(
                color = axisTickColor,
                start = Offset(cx + offsetScaled, cy - tickLen),
                end = Offset(cx + offsetScaled, cy + tickLen),
                strokeWidth = tickStroke
            )
            // Y-axis horizontal tick
            drawLine(
                color = axisTickColor,
                start = Offset(cx - tickLen, cy + offsetScaled),
                end = Offset(cx + tickLen, cy + offsetScaled),
                strokeWidth = tickStroke
            )
        }

        // Center Bullseye Target Ring (0 Tilt Zone)
        drawCircle(
            color = ringColor,
            radius = 18f * scale,
            center = Offset(cx, cy),
            style = Stroke(width = ringStrokeWidth.dp.toPx())
        )
        drawCircle(
            color = if (isLevel) ringColor else axisLabelColor,
            radius = 2.5f * scale,
            center = Offset(cx, cy)
        )

        // Axis Labels
        val labelStyle = TextStyle(
            fontFamily = InterFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 10.sp,
            color = axisLabelColor
        )
        val xLayout = textMeasurer.measure("X", labelStyle)
        drawText(
            textLayoutResult = xLayout,
            topLeft = Offset(
                x = 256f * scale - xLayout.size.width,
                y = 131f * scale - xLayout.size.height
            )
        )
        val yLayout = textMeasurer.measure("Y", labelStyle)
        drawText(
            textLayoutResult = yLayout,
            topLeft = Offset(
                x = 149f * scale,
                y = 20f * scale
            )
        )
    }
}
