package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.MeridianTheme

@Composable
fun InstrumentBezel(
    size: Dp,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val instrumentColors = MeridianTheme.instrumentColors
    val bezelColor = instrumentColors.bezelSurface
    val wellColor = instrumentColors.wellSurface
    val highlightEdge = instrumentColors.highlightEdge
    val shadowDeep = instrumentColors.shadowDeep

    Box(
        modifier = modifier
            .size(size)
            .drawBehind {
                val radius = this.size.minDimension / 2f
                // Soft top-left rim glow
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.035f),
                            Color.Transparent
                        ),
                        center = Offset(this.size.width * 0.3f, this.size.height * 0.25f),
                        radius = radius * 1.15f
                    ),
                    radius = radius * 1.05f,
                    center = Offset(this.size.width * 0.46f, this.size.height * 0.46f)
                )
                // Deep bottom-right extruded shadow
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            shadowDeep,
                            shadowDeep.copy(alpha = 0.32f),
                            Color.Transparent
                        ),
                        center = Offset(this.size.width * 0.56f, this.size.height * 0.60f),
                        radius = radius * 1.14f
                    ),
                    radius = radius * 1.14f,
                    center = Offset(this.size.width * 0.56f, this.size.height * 0.60f)
                )
            }
            .clip(CircleShape)
            .background(bezelColor)
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        highlightEdge,
                        Color.Transparent,
                        Color.Black.copy(alpha = 0.35f)
                    )
                ),
                shape = CircleShape
            )
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        // Recessed Inner Well
        Box(
            modifier = Modifier
                .size(size - 32.dp)
                .clip(CircleShape)
                .background(wellColor)
                .drawWithContent {
                    drawContent()
                    // Subtle recessed inner shadow around circumference
                    val r = this.size.minDimension / 2f
                    drawCircle(
                        brush = Brush.radialGradient(
                            0.0f to Color.Transparent,
                            0.82f to Color.Transparent,
                            0.96f to Color.Black.copy(alpha = 0.48f),
                            1.0f to Color.Black.copy(alpha = 0.72f),
                            center = Offset(r, r),
                            radius = r
                        ),
                        radius = r,
                        center = Offset(r, r)
                    )
                },
            contentAlignment = Alignment.Center,
            content = content
        )
    }
}

@Composable
fun InstrumentReadoutPill(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable RowScope.() -> Unit,
) {
    val instrumentColors = MeridianTheme.instrumentColors
    val shape = RoundedCornerShape(50)

    Surface(
        modifier = modifier
            .then(
                if (onClick != null) {
                    Modifier
                        .sizeIn(minHeight = 48.dp)
                        .clip(shape)
                        .clickable(onClick = onClick)
                } else {
                    Modifier
                }
            ),
        shape = shape,
        color = instrumentColors.pillSurface,
        shadowElevation = 10.dp,
        tonalElevation = 2.dp
    ) {
        Row(
            modifier = Modifier
                .border(
                    width = 1.dp,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            instrumentColors.highlightEdge,
                            Color.Transparent
                        )
                    ),
                    shape = shape
                )
                .padding(horizontal = 24.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            content = content
        )
    }
}

@Composable
fun ReadoutDivider(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .width(1.dp)
            .height(16.dp)
            .background(MaterialTheme.colorScheme.outlineVariant)
    )
}

@Composable
fun InstrumentPageIndicator(
    currentPage: Int,
    onSelectPage: (Int) -> Unit,
    compassDescription: String,
    tiltDescription: String,
    modifier: Modifier = Modifier,
) {
    val instrumentColors = MeridianTheme.instrumentColors
    val primaryColor = MaterialTheme.colorScheme.primary
    val inactiveColor = instrumentColors.inactiveDot

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        val pages = listOf(
            0 to compassDescription,
            1 to tiltDescription
        )
        pages.forEach { (index, description) ->
            val isSelected = currentPage == index
            val pillWidth by animateDpAsState(
                targetValue = if (isSelected) 24.dp else 10.dp,
                animationSpec = tween(durationMillis = 120),
                label = "bullet_width_$index"
            )
            val pillColor by animateColorAsState(
                targetValue = if (isSelected) primaryColor else inactiveColor,
                animationSpec = tween(durationMillis = 120),
                label = "bullet_color_$index"
            )

            Box(
                modifier = Modifier
                    .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                    .clip(CircleShape)
                    .clickable(
                        role = Role.Tab,
                        onClick = { onSelectPage(index) }
                    )
                    .semantics {
                        selected = isSelected
                        contentDescription = description
                    }
                    .testTag(if (index == 0) "nav_bullet_compass" else "nav_bullet_tilt"),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .width(pillWidth)
                        .height(10.dp)
                        .clip(CircleShape)
                        .background(pillColor)
                )
            }
        }
    }
}
