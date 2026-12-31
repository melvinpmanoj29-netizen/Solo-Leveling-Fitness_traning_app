package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.SystemTheme
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.sin

data class RadarAxis(
    val code: String,
    val label: String,
    val value: Int
)

/**
 * Refined minimal 5-axis balance radar chart (STR/AGI/VIT/INT/PER).
 */
@Composable
fun HunterRadarChart(
    axes: List<RadarAxis>,
    selectedCode: String?,
    onSelectAxis: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = SystemTheme.palette
    val maxVal = max(40, (axes.maxOfOrNull { it.value } ?: 40) + 10).toFloat()

    val animatedValues = axes.map { axis ->
        val animated by animateFloatAsState(
            targetValue = (axis.value / maxVal).coerceIn(0.10f, 1f),
            animationSpec = spring(dampingRatio = 0.80f, stiffness = 190f),
            label = "radar_${axis.code}"
        )
        animated
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size(208.dp)) {
                val cx = size.width / 2f
                val cy = size.height / 2f
                val radius = size.minDimension * 0.35f
                val count = axes.size
                if (count < 3) return@Canvas

                // Soft concentric rings
                for (ring in 1..4) {
                    val r = radius * (ring / 4f)
                    val ringPath = Path().apply {
                        for (i in 0 until count) {
                            val angle = (2.0 * PI * i / count) - PI / 2.0
                            val px = cx + (r * cos(angle)).toFloat()
                            val py = cy + (r * sin(angle)).toFloat()
                            if (i == 0) moveTo(px, py) else lineTo(px, py)
                        }
                        close()
                    }
                    drawPath(
                        path = ringPath,
                        color = Color.White.copy(alpha = if (ring == 4) 0.14f else 0.06f),
                        style = Stroke(width = 0.8.dp.toPx())
                    )
                }

                // Hairline spokes
                for (i in 0 until count) {
                    val angle = (2.0 * PI * i / count) - PI / 2.0
                    val endX = cx + (radius * cos(angle)).toFloat()
                    val endY = cy + (radius * sin(angle)).toFloat()
                    drawLine(
                        color = Color.White.copy(alpha = 0.07f),
                        start = Offset(cx, cy),
                        end = Offset(endX, endY),
                        strokeWidth = 0.8.dp.toPx()
                    )
                }

                // Polygon fill
                val dataPath = Path().apply {
                    for (i in 0 until count) {
                        val angle = (2.0 * PI * i / count) - PI / 2.0
                        val r = radius * animatedValues[i]
                        val px = cx + (r * cos(angle)).toFloat()
                        val py = cy + (r * sin(angle)).toFloat()
                        if (i == 0) moveTo(px, py) else lineTo(px, py)
                    }
                    close()
                }
                drawPath(
                    path = dataPath,
                    color = palette.primary.copy(alpha = 0.22f)
                )
                drawPath(
                    path = dataPath,
                    color = palette.primary,
                    style = Stroke(width = 1.8.dp.toPx(), join = StrokeJoin.Round)
                )

                val paint = android.graphics.Paint().apply {
                    isAntiAlias = true
                    textAlign = android.graphics.Paint.Align.CENTER
                    textSize = 11.sp.toPx()
                    typeface = android.graphics.Typeface.create(android.graphics.Typeface.SANS_SERIF, android.graphics.Typeface.BOLD)
                }
                for (i in 0 until count) {
                    val angle = (2.0 * PI * i / count) - PI / 2.0
                    val r = radius * animatedValues[i]
                    val px = cx + (r * cos(angle)).toFloat()
                    val py = cy + (r * sin(angle)).toFloat()
                    val isSelected = selectedCode == axes[i].code
                    drawCircle(
                        color = palette.background,
                        radius = if (isSelected) 5.5.dp.toPx() else 4.dp.toPx(),
                        center = Offset(px, py)
                    )
                    drawCircle(
                        color = if (isSelected) palette.gold else palette.primary,
                        radius = if (isSelected) 4.dp.toPx() else 2.8.dp.toPx(),
                        center = Offset(px, py)
                    )
                    val lr = radius + 24.dp.toPx()
                    val lx = cx + (lr * cos(angle)).toFloat()
                    val ly = cy + (lr * sin(angle)).toFloat() + 4.dp.toPx()
                    paint.color = if (isSelected) {
                        android.graphics.Color.rgb(243, 245, 248)
                    } else {
                        android.graphics.Color.rgb(163, 173, 189)
                    }
                    drawContext.canvas.nativeCanvas.drawText(
                        "${axes[i].code} · ${axes[i].value}",
                        lx,
                        ly,
                        paint
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally)
        ) {
            axes.forEach { axis ->
                val active = selectedCode == axis.code
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(100.dp))
                        .background(
                            if (active) palette.primary.copy(alpha = 0.16f)
                            else Color.White.copy(alpha = 0.04f)
                        )
                        .border(
                            0.75.dp,
                            if (active) palette.primary.copy(alpha = 0.45f) else palette.borderSubtle,
                            RoundedCornerShape(100.dp)
                        )
                        .clickable { onSelectAxis(axis.code) }
                        .padding(horizontal = 12.dp, vertical = 7.dp)
                ) {
                    Text(
                        text = axis.code,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (active) palette.primary else palette.textSecondary,
                        fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium
                    )
                }
            }
        }
    }
}

/**
 * Clean minimal 10-week consistency heatmap grid.
 */
@Composable
fun WeeklyHeatmapGrid(
    intensities: List<Int>,
    modifier: Modifier = Modifier
) {
    val palette = SystemTheme.palette
    val padded = if (intensities.size >= 70) {
        intensities.takeLast(70)
    } else {
        List(70 - intensities.size) { 0 } + intensities
    }
    val weeks = padded.chunked(7)

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            weeks.forEach { week ->
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    week.forEach { level ->
                        val cellColor = when (level) {
                            0 -> Color.White.copy(alpha = 0.05f)
                            1 -> palette.primary.copy(alpha = 0.25f)
                            2 -> palette.primary.copy(alpha = 0.48f)
                            3 -> palette.primary.copy(alpha = 0.72f)
                            else -> palette.primary
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(1f)
                                .clip(RoundedCornerShape(5.dp))
                                .background(cellColor)
                        )
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Less", style = MaterialTheme.typography.labelSmall, color = palette.textMuted)
            Spacer(Modifier.width(6.dp))
            listOf(0f, 0.25f, 0.48f, 0.72f, 1f).forEach { alpha ->
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(if (alpha == 0f) Color.White.copy(alpha = 0.06f) else palette.primary.copy(alpha = alpha))
                )
                Spacer(Modifier.width(3.dp))
            }
            Spacer(Modifier.width(3.dp))
            Text("More", style = MaterialTheme.typography.labelSmall, color = palette.textMuted)
        }
    }
}

/**
 * Smooth bezier trend chart with soft gradient wash.
 */
@Composable
fun TrendSparklineChart(
    values: List<Float>,
    labels: List<String>,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    val palette = SystemTheme.palette
    val maxVal = max(1f, values.maxOrNull() ?: 1f)

    Column(modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
        ) {
            if (values.size < 2) return@Canvas
            val padX = 10.dp.toPx()
            val padY = 14.dp.toPx()
            val usableW = size.width - padX * 2
            val usableH = size.height - padY * 2

            for (i in 0..3) {
                val y = padY + usableH * (i / 3f)
                drawLine(
                    color = Color.White.copy(alpha = 0.06f),
                    start = Offset(padX, y),
                    end = Offset(size.width - padX, y),
                    strokeWidth = 0.8.dp.toPx()
                )
            }

            val pts = values.mapIndexed { idx, v ->
                val x = padX + usableW * (idx.toFloat() / (values.size - 1))
                val y = padY + usableH * (1f - (v / maxVal).coerceIn(0f, 1f))
                Offset(x, y)
            }

            val linePath = Path().apply {
                moveTo(pts.first().x, pts.first().y)
                for (i in 1 until pts.size) {
                    val prev = pts[i - 1]
                    val curr = pts[i]
                    val cx = (prev.x + curr.x) / 2f
                    cubicTo(cx, prev.y, cx, curr.y, curr.x, curr.y)
                }
            }
            val fillPath = Path().apply {
                addPath(linePath)
                lineTo(pts.last().x, size.height - padY)
                lineTo(pts.first().x, size.height - padY)
                close()
            }
            drawPath(
                path = fillPath,
                brush = Brush.verticalGradient(
                    colors = listOf(accentColor.copy(alpha = 0.20f), Color.Transparent),
                    startY = padY,
                    endY = size.height - padY
                )
            )
            drawPath(
                path = linePath,
                color = accentColor,
                style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
            )
            pts.forEach { pt ->
                drawCircle(color = palette.cardGlass, radius = 4.5.dp.toPx(), center = pt)
                drawCircle(color = accentColor, radius = 3.dp.toPx(), center = pt)
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            labels.forEach { lbl ->
                Text(
                    text = lbl,
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.textMuted
                )
            }
        }
    }
}
