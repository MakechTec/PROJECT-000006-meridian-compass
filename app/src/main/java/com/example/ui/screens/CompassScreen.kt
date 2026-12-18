package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.MyLocation
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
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
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import com.example.R
import com.example.sensor.InstrumentMath
import com.example.sensor.LocationState
import com.example.ui.InstrumentUiState
import com.example.ui.components.InstrumentBezel
import com.example.ui.components.InstrumentReadoutPill
import com.example.ui.components.ReadoutDivider
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.MeridianTheme
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun CompassScreen(
    uiState: InstrumentUiState,
    onRequestLocationPermission: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val instrumentColors = MeridianTheme.instrumentColors
    val headingText = InstrumentMath.formatHeadingDegrees(uiState.headingDegrees)
    val cardinal = uiState.cardinal
    val cardinalColor = if (cardinal == "N") {
        instrumentColors.northAccent
    } else {
        MaterialTheme.colorScheme.primary
    }

    // Continuous unwrapped angle to prevent 359° -> 0° spin-back
    var unwrappedTarget by remember { mutableFloatStateOf(-uiState.headingDegrees) }
    LaunchedEffect(uiState.headingDegrees) {
        val desired = -uiState.headingDegrees
        val diff = ((desired - unwrappedTarget + 540f) % 360f) - 180f
        unwrappedTarget += diff
    }
    val animatedDialRotation by animateFloatAsState(
        targetValue = unwrappedTarget,
        animationSpec = tween(durationMillis = 60, easing = LinearEasing),
        label = "compass_dial_rotation"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Top Heading Readout
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = stringResource(R.string.heading_label),
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.6.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = headingText,
                    style = MaterialTheme.typography.displayLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.testTag("compass_heading_degrees")
                )
                Text(
                    text = cardinal,
                    style = MaterialTheme.typography.titleLarge,
                    color = cardinalColor,
                    modifier = Modifier
                        .padding(bottom = 3.dp)
                        .testTag("compass_heading_cardinal")
                )
            }
        }

        // Central Magnetic Compass Instrument
        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            val bezelSize = min(320.dp, min(maxWidth, maxHeight - 24.dp)).coerceAtLeast(210.dp)
            val dialDesc = stringResource(R.string.compass_dial_description)

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.semantics { contentDescription = dialDesc }
                ) {
                    // Fixed Top Lubber Index
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .offset(y = (-8).dp)
                            .width(2.5.dp)
                            .height(14.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary)
                    )

                    InstrumentBezel(size = bezelSize) {
                        // Continuously Rotating Surrounding Dial
                        CompassDialCanvas(
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer { rotationZ = animatedDialRotation }
                        )

                        // Center Two-Arrow Needle Assembly (fixed upright)
                        CompassNeedle(
                            modifier = Modifier.size(bezelSize * 0.44f)
                        )

                        // Center Machined Pivot Cap
                        Box(
                            modifier = Modifier
                                .size(20.dp)
                                .clip(CircleShape)
                                .background(instrumentColors.pivotSurface)
                                .border(
                                    width = 1.dp,
                                    color = instrumentColors.highlightEdge,
                                    shape = CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary)
                            )
                        }
                    }
                }

                if (!uiState.hasCompassSensor) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = stringResource(R.string.sensor_unavailable_compass),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Coordinates Readout Pill
        val (latDisplay, lonDisplay) = when (val loc = uiState.locationState) {
            is LocationState.Available -> {
                InstrumentMath.formatCoordinate(loc.latitude) to
                    InstrumentMath.formatCoordinate(loc.longitude)
            }

            else -> {
                val fallback = stringResource(R.string.coord_unavailable)
                fallback to fallback
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            InstrumentReadoutPill(
                onClick = if (uiState.locationState is LocationState.PermissionRequired) {
                    onRequestLocationPermission
                } else {
                    null
                },
                modifier = Modifier.testTag("coordinates_pill")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = stringResource(R.string.lat_label),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = latDisplay,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.testTag("coord_lat")
                    )
                }

                ReadoutDivider()

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = stringResource(R.string.lon_label),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = lonDisplay,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.testTag("coord_lon")
                    )
                }

                if (uiState.locationState is LocationState.PermissionRequired) {
                    Icon(
                        imageVector = Icons.Outlined.MyLocation,
                        contentDescription = stringResource(R.string.location_tap_to_enable),
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun CompassDialCanvas(modifier: Modifier = Modifier) {
    val instrumentColors = MeridianTheme.instrumentColors
    val onSurface = MaterialTheme.colorScheme.onSurface
    val onSurfaceVariant = MaterialTheme.colorScheme.onSurfaceVariant
    val outlineColor = MaterialTheme.colorScheme.outline
    val textMeasurer = rememberTextMeasurer()

    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val scale = size.minDimension / 300f

        // Subtle outer and inner rings
        drawCircle(
            color = instrumentColors.ringOuter,
            radius = 142f * scale,
            center = Offset(cx, cy),
            style = Stroke(width = 1.dp.toPx())
        )
        drawCircle(
            color = instrumentColors.ringInner,
            radius = 112f * scale,
            center = Offset(cx, cy),
            style = Stroke(width = 1.dp.toPx())
        )

        // 72 precision tick marks (every 5 degrees)
        for (deg in 0 until 360 step 5) {
            val isCardinal = deg % 90 == 0
            val isIntercardinal = deg % 45 == 0 && !isCardinal
            val isMajor = deg % 15 == 0

            val rad = (deg - 90) * (PI / 180.0)
            val rOuter = 138f * scale
            val rInner = when {
                isCardinal -> 123f * scale
                isIntercardinal -> 125f * scale
                isMajor -> 128f * scale
                else -> 132f * scale
            }

            val start = Offset(
                x = cx + (rOuter * cos(rad)).toFloat(),
                y = cy + (rOuter * sin(rad)).toFloat()
            )
            val end = Offset(
                x = cx + (rInner * cos(rad)).toFloat(),
                y = cy + (rInner * sin(rad)).toFloat()
            )

            val tickColor = when {
                deg == 0 -> instrumentColors.northAccent
                isCardinal -> instrumentColors.lampGlow
                isIntercardinal || isMajor -> outlineColor
                else -> instrumentColors.tickMinor
            }
            val tickWidth = when {
                deg == 0 -> 2.5.dp.toPx()
                isCardinal -> 2.dp.toPx()
                isIntercardinal || isMajor -> 1.4.dp.toPx()
                else -> 1.dp.toPx()
            }

            drawLine(
                color = tickColor,
                start = start,
                end = end,
                strokeWidth = tickWidth,
                cap = StrokeCap.Round
            )
        }

        // Highlighted North Pip Triangle
        val pipPath = Path().apply {
            moveTo(150f * scale, 12f * scale)
            lineTo(145f * scale, 21f * scale)
            lineTo(155f * scale, 21f * scale)
            close()
        }
        drawPath(path = pipPath, color = instrumentColors.northAccent)

        // 4 Cardinal Labels
        val cardinals = listOf(
            Triple("N", Offset(150f * scale, 42f * scale), instrumentColors.northAccent to 20.sp),
            Triple("E", Offset(260f * scale, 150f * scale), onSurface to 16.sp),
            Triple("S", Offset(150f * scale, 260f * scale), onSurface to 16.sp),
            Triple("W", Offset(40f * scale, 150f * scale), onSurface to 16.sp)
        )
        cardinals.forEach { (label, centerPos, styleSpec) ->
            val layout = textMeasurer.measure(
                text = label,
                style = TextStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = if (label == "N") FontWeight.Bold else FontWeight.SemiBold,
                    fontSize = styleSpec.second,
                    color = styleSpec.first
                )
            )
            drawText(
                textLayoutResult = layout,
                topLeft = Offset(
                    x = centerPos.x - layout.size.width / 2f,
                    y = centerPos.y - layout.size.height / 2f
                )
            )
        }

        // 4 Intercardinal Labels
        val intercardinals = listOf(
            "NE" to Offset(228f * scale, 72f * scale),
            "SE" to Offset(228f * scale, 228f * scale),
            "SW" to Offset(72f * scale, 228f * scale),
            "NW" to Offset(72f * scale, 72f * scale)
        )
        intercardinals.forEach { (label, centerPos) ->
            val layout = textMeasurer.measure(
                text = label,
                style = TextStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 12.sp,
                    color = onSurfaceVariant
                )
            )
            drawText(
                textLayoutResult = layout,
                topLeft = Offset(
                    x = centerPos.x - layout.size.width / 2f,
                    y = centerPos.y - layout.size.height / 2f
                )
            )
        }
    }
}

@Composable
private fun CompassNeedle(modifier: Modifier = Modifier) {
    val instrumentColors = MeridianTheme.instrumentColors
    Canvas(modifier = modifier) {
        val scale = size.minDimension / 120f
        val shadowOffsetY = 4.dp.toPx()

        // Soft drop shadow beneath needle
        val shadowNorth = Path().apply {
            moveTo(60f * scale, 12f * scale + shadowOffsetY)
            lineTo(52f * scale, 60f * scale + shadowOffsetY)
            lineTo(68f * scale, 60f * scale + shadowOffsetY)
            close()
        }
        val shadowSouth = Path().apply {
            moveTo(60f * scale, 108f * scale + shadowOffsetY)
            lineTo(52f * scale, 60f * scale + shadowOffsetY)
            lineTo(68f * scale, 60f * scale + shadowOffsetY)
            close()
        }
        val shadowColor = Color.Black.copy(alpha = 0.48f)
        drawPath(shadowNorth, color = shadowColor)
        drawPath(shadowSouth, color = shadowColor)

        // North Arrow (Top, Coral Accent with beveled shade)
        val northLeft = Path().apply {
            moveTo(60f * scale, 12f * scale)
            lineTo(52f * scale, 60f * scale)
            lineTo(60f * scale, 60f * scale)
            close()
        }
        val northRight = Path().apply {
            moveTo(60f * scale, 12f * scale)
            lineTo(68f * scale, 60f * scale)
            lineTo(60f * scale, 60f * scale)
            close()
        }
        drawPath(northLeft, color = instrumentColors.northAccent)
        drawPath(northRight, color = instrumentColors.northAccentShade)

        // South Arrow (Bottom, Brushed Light Neutral with beveled shade)
        val southLeft = Path().apply {
            moveTo(60f * scale, 108f * scale)
            lineTo(52f * scale, 60f * scale)
            lineTo(60f * scale, 60f * scale)
            close()
        }
        val southRight = Path().apply {
            moveTo(60f * scale, 108f * scale)
            lineTo(68f * scale, 60f * scale)
            lineTo(60f * scale, 60f * scale)
            close()
        }
        drawPath(southLeft, color = instrumentColors.needleSouthLight)
        drawPath(southRight, color = instrumentColors.needleSouthShade)
    }
}
