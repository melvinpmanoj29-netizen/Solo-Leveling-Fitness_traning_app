package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.ui.theme.ArchitecturalEasing
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.ui.theme.SystemTheme

/**
 * Architectural matte slate card with 1dp hairline border and subtle top-edge inner highlight.
 */
@Composable
fun SystemWindow(
    modifier: Modifier = Modifier,
    glowColor: Color? = null,
    isDanger: Boolean = false,
    showScanlines: Boolean = false,
    showReticles: Boolean = false,
    cornerRadius: Dp = 22.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val palette = SystemTheme.palette
    val shape = RoundedCornerShape(cornerRadius)
    val bgColor = if (isDanger) Color(0xFF1A1214) else palette.cardGlass
    val borderColor = if (isDanger) {
        palette.danger.copy(alpha = 0.28f)
    } else {
        palette.borderSubtle
    }
    val clickMod = if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier

    Box(
        modifier = modifier
            .clip(shape)
            .background(bgColor)
            .border(width = 1.dp, color = borderColor, shape = shape)
            .drawWithContent {
                drawContent()
                // Soft ambient top-edge inner highlight
                drawLine(
                    color = Color.White.copy(alpha = 0.055f),
                    start = Offset(cornerRadius.toPx() * 0.6f, 0.75f),
                    end = Offset(size.width - cornerRadius.toPx() * 0.6f, 0.75f),
                    strokeWidth = 1.dp.toPx()
                )
            }
            .then(clickMod),
        content = content
    )
}

/**
 * Deep matte obsidian canvas (#090A0D) with restrained ambient studio wash.
 */
@Composable
fun ShadowParticleBackground(
    enabled: Boolean,
    modifier: Modifier = Modifier
) {
    val palette = SystemTheme.palette
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(palette.background)
            .then(
                if (enabled) {
                    Modifier.background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.022f),
                                Color.Transparent,
                                Color.Transparent
                            )
                        )
                    )
                } else Modifier
            )
    )
}

/**
 * Ultra-slim architectural rounded progress bar (4dp-5dp) with calm weighted easing.
 */
@Composable
fun SystemBarMeter(
    progress: Float,
    label: String,
    valueText: String,
    color: Color,
    modifier: Modifier = Modifier,
    height: Dp = 4.5.dp
) {
    val clamped = progress.coerceIn(0f, 1f)
    val animated by animateFloatAsState(
        targetValue = clamped,
        animationSpec = tween(durationMillis = 520, easing = ArchitecturalEasing),
        label = "bar_progress"
    )
    val palette = SystemTheme.palette

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = palette.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = valueText,
                style = MaterialTheme.typography.labelMedium,
                color = palette.textPrimary
            )
        }
        Spacer(modifier = Modifier.height(7.dp))
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(height)
                .clip(RoundedCornerShape(height))
        ) {
            val r = CornerRadius(size.height / 2f, size.height / 2f)
            drawRoundRect(
                color = Color.White.copy(alpha = 0.08f),
                cornerRadius = r
            )
            val fillW = size.width * animated
            if (fillW > 2f) {
                drawRoundRect(
                    color = color,
                    size = Size(fillW, size.height),
                    cornerRadius = r
                )
            }
        }
    }
}

/**
 * Clean circular metallic rank emblem with an optional delicate progress ring.
 */
@Composable
fun RankCrestBadge(
    rankCode: String,
    rankColor: Color,
    size: Dp = 64.dp,
    ringProgress: Float? = null,
    modifier: Modifier = Modifier
) {
    val animatedRing by animateFloatAsState(
        targetValue = (ringProgress ?: 1f).coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 650, easing = ArchitecturalEasing),
        label = "rank_ring"
    )

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = 2.dp.toPx()
            val inset = stroke / 2f + 1.dp.toPx()
            val d = this.size.minDimension - inset * 2f
            val topLeft = Offset(inset, inset)

            // Subtle matte fill disc
            drawCircle(
                color = Color(0xFF171A21),
                radius = d / 2f - 4.dp.toPx(),
                center = center
            )
            // Hairline track circle
            drawArc(
                color = Color.White.copy(alpha = 0.10f),
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = Size(d, d),
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
            // Delicate progress arc
            drawArc(
                color = rankColor,
                startAngle = -90f,
                sweepAngle = (if (ringProgress != null) animatedRing else 1f) * 360f,
                useCenter = false,
                topLeft = topLeft,
                size = Size(d, d),
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
        }
        Text(
            text = rankCode,
            fontFamily = PlusJakartaSansFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = if (rankCode.length > 2) (size.value * 0.24f).sp else (size.value * 0.36f).sp,
            color = rankColor,
            letterSpacing = 0.2.sp
        )
    }
}

/**
 * Understated rounded metadata pill with tiny dot indicator.
 */
@Composable
fun PulsingStatusChip(
    text: String,
    color: Color,
    reducedMotion: Boolean = true,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(100.dp))
            .background(color.copy(alpha = 0.11f))
            .border(1.dp, color.copy(alpha = 0.24f), RoundedCornerShape(100.dp))
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(5.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = text.uppercase(),
            fontFamily = InterFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 10.sp,
            letterSpacing = 1.2.sp,
            color = color,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Architectural editorial section heading with wide-tracked micro-kicker.
 */
@Composable
fun HudSectionHeader(
    kicker: String,
    title: String,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null
) {
    val palette = SystemTheme.palette
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = kicker.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = palette.textMuted
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                color = palette.textPrimary
            )
        }
        if (trailing != null) {
            Spacer(modifier = Modifier.width(8.dp))
            trailing()
        }
    }
}

/**
 * Refined 12dp-radius architectural button with calm tonal contrast.
 */
@Composable
fun SystemActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    accent: Color? = null,
    filled: Boolean = true,
    enabled: Boolean = true,
    testTag: String = ""
) {
    val palette = SystemTheme.palette
    val color = accent ?: palette.primary
    val shape = RoundedCornerShape(12.dp)
    val bgColor = when {
        !enabled -> Color.White.copy(alpha = 0.05f)
        filled -> color
        else -> palette.surfaceElevated
    }
    val contentColor = when {
        !enabled -> palette.textMuted
        filled -> Color(0xFF090A0D)
        else -> palette.textPrimary
    }
    val borderColor = when {
        !enabled -> Color.Transparent
        filled -> Color.Transparent
        else -> palette.borderSubtle
    }

    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = shape,
        color = bgColor,
        modifier = modifier
            .heightIn(min = 48.dp)
            .border(width = 1.dp, color = borderColor, shape = shape)
            .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (!filled && enabled) color else contentColor,
                    modifier = Modifier.size(17.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = text,
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
                letterSpacing = 0.1.sp,
                color = contentColor,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun AsyncDrawableBanner(
    @DrawableRes drawableRes: Int,
    contentDescription: String,
    modifier: Modifier = Modifier
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(drawableRes)
    } else null

    AsyncImage(
        model = drawableRes,
        contentDescription = contentDescription,
        placeholder = previewPainter,
        error = previewPainter,
        contentScale = ContentScale.Crop,
        modifier = modifier
    )
}

@Composable
fun SystemAlertFlashOverlay(
    levelUpFlashAlpha: Float,
    penaltyVignetteAlpha: Float,
    modifier: Modifier = Modifier
) {
    val palette = SystemTheme.palette
    Canvas(modifier = modifier.fillMaxSize()) {
        if (penaltyVignetteAlpha > 0.01f) {
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        palette.danger.copy(alpha = penaltyVignetteAlpha * 0.12f),
                        Color.Transparent,
                        Color.Transparent
                    )
                )
            )
        }
        if (levelUpFlashAlpha > 0.01f) {
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(
                        palette.gold.copy(alpha = levelUpFlashAlpha * 0.08f),
                        Color.Transparent
                    ),
                    center = center,
                    radius = size.maxDimension * 0.72f
                )
            )
        }
    }
}
