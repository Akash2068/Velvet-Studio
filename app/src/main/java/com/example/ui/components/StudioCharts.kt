package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LocalStudioGlass
import kotlin.math.roundToInt

data class ChartDataPoint(
    val label: String,
    val revenue: Float,
    val expenses: Float
)

data class DonutSlice(
    val label: String,
    val value: Float,
    val color: Color
)

@Composable
fun RevenueBezierChart(
    points: List<ChartDataPoint>,
    modifier: Modifier = Modifier,
    onPointSelected: ((ChartDataPoint) -> Unit)? = null
) {
    if (points.isEmpty()) return

    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary
    val outlineColor = MaterialTheme.colorScheme.outlineVariant
    val labelColor = MaterialTheme.colorScheme.onSurfaceVariant
    val glass = LocalStudioGlass.current

    var selectedIndex by remember(points) { mutableIntStateOf(points.lastIndex) }
    val progress = remember(points) { Animatable(0f) }

    LaunchedEffect(points) {
        progress.snapTo(0f)
        progress.animateTo(1f, animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing))
    }

    val selectedPoint = points.getOrElse(selectedIndex) { points.last() }

    Column(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "${selectedPoint.label} Revenue",
                    style = MaterialTheme.typography.bodyMedium,
                    color = labelColor
                )
                OdometerText(
                    text = "$${selectedPoint.revenue.roundToInt().toString().replace(Regex("(\\d)(?=(\\d{3})+$)"), "$1,")}",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            StatusPill(
                label = "Outflow $${selectedPoint.expenses.roundToInt()}k",
                color = secondaryColor,
                showDot = true
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(168.dp)
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(points) {
                        detectTapGestures { offset ->
                            if (points.size > 1) {
                                val stepX = size.width.toFloat() / (points.size - 1)
                                val idx = (offset.x / stepX).roundToInt().coerceIn(0, points.lastIndex)
                                selectedIndex = idx
                                onPointSelected?.invoke(points[idx])
                            }
                        }
                    }
            ) {
                val maxVal = (points.maxOf { maxOf(it.revenue, it.expenses * 1000f) } * 1.15f).coerceAtLeast(1f)
                val minVal = (points.minOf { minOf(it.revenue, it.expenses * 1000f) } * 0.72f).coerceAtLeast(0f)
                val range = (maxVal - minVal).coerceAtLeast(1f)

                val topPad = 12.dp.toPx()
                val bottomPad = 14.dp.toPx()
                val chartHeight = (size.height - topPad - bottomPad).coerceAtLeast(1f)
                val stepX = if (points.size > 1) size.width / (points.size - 1) else size.width

                // Subtle horizontal studio grid lines
                repeat(4) { i ->
                    val y = topPad + chartHeight * (i / 3f)
                    drawLine(
                        color = outlineColor.copy(alpha = 0.55f),
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = 1.dp.toPx()
                    )
                }

                val coords = points.mapIndexed { i, pt ->
                    val x = i * stepX
                    val y = topPad + chartHeight * (1f - ((pt.revenue - minVal) / range))
                    Offset(x, y)
                }

                val expenseCoords = points.mapIndexed { i, pt ->
                    val x = i * stepX
                    val y = topPad + chartHeight * (1f - (((pt.expenses * 1000f) - minVal) / range))
                    Offset(x, y)
                }

                val linePath = Path().apply {
                    coords.forEachIndexed { idx, p ->
                        if (idx == 0) moveTo(p.x, p.y)
                        else {
                            val prev = coords[idx - 1]
                            val cx = (prev.x + p.x) / 2f
                            cubicTo(cx, prev.y, cx, p.y, p.x, p.y)
                        }
                    }
                }

                val fillPath = Path().apply {
                    addPath(linePath)
                    lineTo(coords.last().x, size.height - bottomPad)
                    lineTo(coords.first().x, size.height - bottomPad)
                    close()
                }

                val expensePath = Path().apply {
                    expenseCoords.forEachIndexed { idx, p ->
                        if (idx == 0) moveTo(p.x, p.y)
                        else {
                            val prev = expenseCoords[idx - 1]
                            val cx = (prev.x + p.x) / 2f
                            cubicTo(cx, prev.y, cx, p.y, p.x, p.y)
                        }
                    }
                }

                clipRect(right = size.width * progress.value) {
                    drawPath(
                        path = fillPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                primaryColor.copy(alpha = 0.36f),
                                primaryColor.copy(alpha = 0.02f)
                            ),
                            startY = topPad,
                            endY = size.height - bottomPad
                        )
                    )
                    drawPath(
                        path = expensePath,
                        color = secondaryColor.copy(alpha = 0.65f),
                        style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
                    )
                    drawPath(
                        path = linePath,
                        color = primaryColor,
                        style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                    )
                }

                // Active scrubber indicator
                val activeCoord = coords.getOrNull(selectedIndex)
                if (activeCoord != null && progress.value > 0.85f) {
                    drawLine(
                        color = primaryColor.copy(alpha = 0.45f),
                        start = Offset(activeCoord.x, topPad),
                        end = Offset(activeCoord.x, size.height - bottomPad),
                        strokeWidth = 1.5.dp.toPx()
                    )
                    drawCircle(
                        color = glass.dockBackground,
                        radius = 7.dp.toPx(),
                        center = activeCoord
                    )
                    drawCircle(
                        color = primaryColor,
                        radius = 4.5.dp.toPx(),
                        center = activeCoord
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            points.forEachIndexed { index, pt ->
                val isSelected = index == selectedIndex
                Text(
                    text = pt.label,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isSelected) primaryColor else labelColor
                )
            }
        }
    }
}

@Composable
fun StudioRingChart(
    slices: List<DonutSlice>,
    centerLabel: String,
    centerValue: String,
    modifier: Modifier = Modifier
) {
    val total = slices.sumOf { it.value.toDouble() }.toFloat().coerceAtLeast(1f)
    val trackColor = MaterialTheme.colorScheme.outlineVariant

    val progress = remember(slices) { Animatable(0f) }
    LaunchedEffect(slices) {
        progress.snapTo(0f)
        progress.animateTo(1f, animationSpec = tween(durationMillis = 600, easing = FastOutSlowInEasing))
    }

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Box(
            modifier = Modifier.size(116.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize().padding(6.dp)) {
                val stroke = 13.dp.toPx()
                val arcSize = Size(size.width - stroke, size.height - stroke)
                val topLeft = Offset(stroke / 2f, stroke / 2f)

                drawArc(
                    color = trackColor.copy(alpha = 0.35f),
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                )

                var startAngle = -90f
                slices.forEach { slice ->
                    val sweep = (slice.value / total) * 360f * progress.value
                    if (sweep > 1f) {
                        drawArc(
                            color = slice.color,
                            startAngle = startAngle,
                            sweepAngle = (sweep - 4f).coerceAtLeast(1f),
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = stroke, cap = StrokeCap.Round)
                        )
                    }
                    startAngle += (slice.value / total) * 360f
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                OdometerText(
                    text = centerValue,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = centerLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            slices.forEach { slice ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Canvas(modifier = Modifier.size(8.dp)) {
                            drawCircle(color = slice.color)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = slice.label,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Text(
                        text = "${slice.value.roundToInt()}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
