package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LocalChartPalette
import com.example.ui.theme.MonoMetricLarge
import com.example.ui.theme.MonoMetricSmall
import kotlin.math.max

@Composable
fun ChapterHeader(
    numeral: String,
    title: String,
    subtitle: String,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 8.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Surface(
            color = MaterialTheme.colorScheme.primaryContainer,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.size(40.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "CHAPTER $numeral",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun AnalysisCard(
    indexTag: String,
    title: String,
    formula: String,
    insight: String? = null,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = indexTag,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = formula,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            content()

            if (!insight.isNullOrBlank()) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = insight,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun MetricChip(
    label: String,
    value: String,
    accent: Color = MaterialTheme.colorScheme.primary,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.28f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = value,
                style = MonoMetricSmall.copy(fontWeight = FontWeight.Bold),
                color = accent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun HeroKpiTile(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.82f),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
            Text(
                text = value,
                style = MonoMetricLarge,
                color = accent,
                maxLines = 1
            )
        }
    }
}

@Composable
fun LegendRow(
    items: List<Pair<String, Color>>,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        items.forEach { (label, color) ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(color)
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

data class BarDatum(
    val label: String,
    val value: Float,
    val highlighted: Boolean = true
)

@Composable
fun BarHistogramCanvas(
    bars: List<BarDatum>,
    barColor: Color,
    mutedColor: Color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
    referenceLineValue: Float? = null,
    referenceLineColor: Color = LocalChartPalette.current.cyan,
    height: Dp = 156.dp,
    modifier: Modifier = Modifier
) {
    val palette = LocalChartPalette.current
    if (bars.isEmpty()) return

    val maxVal = max(
        bars.maxOf { it.value },
        referenceLineValue ?: 0f
    ).coerceAtLeast(1f)

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(height)
                .clip(RoundedCornerShape(12.dp))
                .background(palette.canvasBg)
                .border(1.dp, palette.gridLine, RoundedCornerShape(12.dp))
                .padding(horizontal = 10.dp, vertical = 12.dp)
        ) {
            Canvas(modifier = Modifier.matchParentSize()) {
                val w = size.width
                val h = size.height
                // Horizontal gridlines
                for (step in 0..3) {
                    val y = h * (step / 3f)
                    drawLine(
                        color = palette.gridLine,
                        start = Offset(0f, y),
                        end = Offset(w, y),
                        strokeWidth = 1f
                    )
                }

                val slotW = w / bars.size
                val barW = (slotW * 0.68f).coerceAtLeast(3f)
                val gap = (slotW - barW) / 2f

                bars.forEachIndexed { idx, datum ->
                    val frac = (datum.value / maxVal).coerceIn(0f, 1f)
                    val barH = frac * (h - 4f)
                    val left = idx * slotW + gap
                    val top = h - barH
                    val color = if (datum.highlighted) barColor else mutedColor

                    drawRoundRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(color, color.copy(alpha = 0.55f)),
                            startY = top,
                            endY = h
                        ),
                        topLeft = Offset(left, top),
                        size = Size(barW, barH),
                        cornerRadius = CornerRadius(4f, 4f)
                    )
                }

                if (referenceLineValue != null && referenceLineValue > 0f) {
                    val refY = h - (referenceLineValue / maxVal).coerceIn(0f, 1f) * (h - 4f)
                    drawLine(
                        color = referenceLineColor,
                        start = Offset(0f, refY),
                        end = Offset(w, refY),
                        strokeWidth = 2.5f,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f))
                    )
                }
            }
        }

        // Crisp x-axis tick labels
        val labelStep = when {
            bars.size <= 10 -> 1
            bars.size <= 18 -> 2
            else -> 3
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            bars.forEachIndexed { i, b ->
                if (i % labelStep == 0 || i == bars.lastIndex) {
                    Text(
                        text = b.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.axisLabel
                    )
                }
            }
        }
    }
}

data class LineSeries(
    val name: String,
    val color: Color,
    val points: List<Pair<Float, Float>>,
    val dashed: Boolean = false,
    val fillUnder: Boolean = false
)

@Composable
fun MultiLineChartCanvas(
    series: List<LineSeries>,
    xStartLabel: String,
    xEndLabel: String,
    yTopLabel: String,
    yBottomLabel: String,
    height: Dp = 172.dp,
    modifier: Modifier = Modifier
) {
    val palette = LocalChartPalette.current
    val allPoints = series.flatMap { it.points }
    if (allPoints.isEmpty()) return

    val minX = allPoints.minOf { it.first }
    val maxX = allPoints.maxOf { it.first }.let { if (it <= minX) minX + 1f else it }
    val minY = allPoints.minOf { it.second }.coerceAtMost(0f)
    val maxY = allPoints.maxOf { it.second }.let { if (it <= minY) minY + 1f else it }

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        LegendRow(items = series.map { it.name to it.color })

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(height)
                .clip(RoundedCornerShape(12.dp))
                .background(palette.canvasBg)
                .border(1.dp, palette.gridLine, RoundedCornerShape(12.dp))
                .padding(10.dp)
        ) {
            Canvas(modifier = Modifier.matchParentSize()) {
                val w = size.width
                val h = size.height
                val padTop = 8f
                val padBottom = 8f
                val drawH = (h - padTop - padBottom).coerceAtLeast(1f)

                for (i in 0..3) {
                    val y = padTop + drawH * (i / 3f)
                    drawLine(
                        color = palette.gridLine,
                        start = Offset(0f, y),
                        end = Offset(w, y),
                        strokeWidth = 1f
                    )
                }

                series.forEach { s ->
                    if (s.points.size < 2) return@forEach
                    val path = Path()
                    val fillPath = Path()
                    s.points.forEachIndexed { idx, (px, py) ->
                        val x = ((px - minX) / (maxX - minX)) * w
                        val y = padTop + drawH * (1f - ((py - minY) / (maxY - minY)).coerceIn(0f, 1f))
                        if (idx == 0) {
                            path.moveTo(x, y)
                            fillPath.moveTo(x, padTop + drawH)
                            fillPath.lineTo(x, y)
                        } else {
                            path.lineTo(x, y)
                            fillPath.lineTo(x, y)
                        }
                        if (idx == s.points.lastIndex) {
                            fillPath.lineTo(x, padTop + drawH)
                            fillPath.close()
                        }
                    }

                    if (s.fillUnder) {
                        drawPath(
                            path = fillPath,
                            brush = Brush.verticalGradient(
                                colors = listOf(s.color.copy(alpha = 0.25f), Color.Transparent),
                                startY = padTop,
                                endY = padTop + drawH
                            )
                        )
                    }

                    drawPath(
                        path = path,
                        color = s.color,
                        style = Stroke(
                            width = if (s.dashed) 3f else 4f,
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round,
                            pathEffect = if (s.dashed) PathEffect.dashPathEffect(floatArrayOf(12f, 8f)) else null
                        )
                    )
                }
            }

            // Corner Y labels
            Text(
                text = yTopLabel,
                style = MaterialTheme.typography.labelSmall,
                color = palette.axisLabel,
                modifier = Modifier.align(Alignment.TopStart)
            )
            Text(
                text = yBottomLabel,
                style = MaterialTheme.typography.labelSmall,
                color = palette.axisLabel,
                modifier = Modifier.align(Alignment.BottomStart)
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(xStartLabel, style = MaterialTheme.typography.labelSmall, color = palette.axisLabel)
            Text(xEndLabel, style = MaterialTheme.typography.labelSmall, color = palette.axisLabel)
        }
    }
}

@Composable
fun GroupedBarComparisonCanvas(
    labels: List<String>,
    seriesA: List<Float>,
    seriesB: List<Float>,
    labelA: String,
    labelB: String,
    colorA: Color,
    colorB: Color,
    height: Dp = 156.dp,
    modifier: Modifier = Modifier
) {
    val palette = LocalChartPalette.current
    if (labels.isEmpty()) return
    val maxVal = max(
        seriesA.maxOrNull() ?: 1f,
        seriesB.maxOrNull() ?: 1f
    ).coerceAtLeast(1f)

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        LegendRow(items = listOf(labelA to colorA, labelB to colorB))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(height)
                .clip(RoundedCornerShape(12.dp))
                .background(palette.canvasBg)
                .border(1.dp, palette.gridLine, RoundedCornerShape(12.dp))
                .padding(horizontal = 10.dp, vertical = 12.dp)
        ) {
            Canvas(modifier = Modifier.matchParentSize()) {
                val w = size.width
                val h = size.height
                for (i in 0..3) {
                    val y = h * (i / 3f)
                    drawLine(palette.gridLine, Offset(0f, y), Offset(w, y), 1f)
                }

                val slotW = w / labels.size
                val barW = (slotW * 0.34f).coerceAtLeast(3f)
                val innerGap = 3f
                val groupOffset = (slotW - (barW * 2 + innerGap)) / 2f

                labels.indices.forEach { idx ->
                    val aH = ((seriesA.getOrElse(idx) { 0f }) / maxVal).coerceIn(0f, 1f) * (h - 4f)
                    val bH = ((seriesB.getOrElse(idx) { 0f }) / maxVal).coerceIn(0f, 1f) * (h - 4f)
                    val xA = idx * slotW + groupOffset
                    val xB = xA + barW + innerGap

                    drawRoundRect(
                        color = colorA,
                        topLeft = Offset(xA, h - aH),
                        size = Size(barW, aH),
                        cornerRadius = CornerRadius(3f, 3f)
                    )
                    drawRoundRect(
                        color = colorB,
                        topLeft = Offset(xB, h - bH),
                        size = Size(barW, bH),
                        cornerRadius = CornerRadius(3f, 3f)
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            labels.forEach { lbl ->
                Text(lbl, style = MaterialTheme.typography.labelSmall, color = palette.axisLabel)
            }
        }
    }
}

@Composable
fun HorizontalBarMetricRow(
    label: String,
    valueText: String,
    fraction: Float,
    color: Color,
    sublabel: String? = null,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = valueText,
                style = MonoMetricSmall,
                color = color
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction.coerceIn(0.03f, 1f))
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(color)
            )
        }
        if (!sublabel.isNullOrBlank()) {
            Text(
                text = sublabel,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun <T> SelectableChipStrip(
    options: List<T>,
    selected: T,
    labelProvider: (T) -> String,
    tagPrefix: String,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        options.forEach { option ->
            val isSelected = option == selected
            FilterChip(
                selected = isSelected,
                onClick = { onSelect(option) },
                label = {
                    Text(
                        text = labelProvider(option),
                        style = MaterialTheme.typography.labelMedium
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedLabelColor = MaterialTheme.colorScheme.primary
                ),
                modifier = Modifier.testTag("${tagPrefix}_${labelProvider(option)}")
            )
        }
    }
}

@Composable
fun SaveExperimentActionRow(
    onSave: () -> Unit,
    tag: String,
    label: String = "Save to Research Notebook",
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.End
    ) {
        androidx.compose.material3.TextButton(
            onClick = onSave,
            modifier = Modifier.testTag(tag)
        ) {
            Text(
                text = "+ $label",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

