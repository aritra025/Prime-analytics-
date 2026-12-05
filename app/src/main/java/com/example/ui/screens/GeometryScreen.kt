package com.example.ui.screens

import android.graphics.Bitmap
import android.graphics.Color as AndroidColor
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Animation
import androidx.compose.material.icons.rounded.ColorLens
import androidx.compose.material.icons.rounded.Hub
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.math.AnalyticNumberTheoryEngine
import com.example.math.Complex
import com.example.math.GapHeatmapCell
import com.example.math.ModularChord
import com.example.math.PrimeDataset
import com.example.math.PrimeSieveEngine
import com.example.ui.components.AnalysisCard
import com.example.ui.components.ChapterHeader
import com.example.ui.components.LegendRow
import com.example.ui.components.MetricChip
import com.example.ui.components.SelectableChipStrip
import com.example.ui.theme.LocalChartPalette
import com.example.ui.viewmodel.PrimeAtlasUiState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.ln
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

@Composable
fun GeometryScreen(
    state: PrimeAtlasUiState,
    onSelectModularPlotMod: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalChartPalette.current
    val compactN = PrimeSieveEngine.formatCompact(state.upperBoundN)

    var subModule by rememberSaveable { mutableIntStateOf(0) } // 0: Spirals & Circles, 1: Domain Coloring, 2: Heatmaps & Anim

    var ulamGridSize by rememberSaveable { mutableIntStateOf(61) }
    var ulamMode by rememberSaveable { mutableIntStateOf(0) }
    var ulamAnchorFrontier by rememberSaveable { mutableStateOf(false) }

    var polarPrimeBudget by rememberSaveable { mutableIntStateOf(2000) }
    var polarColorMode by rememberSaveable { mutableIntStateOf(0) }

    // Feature #24: Modular Multiplication Circle k * n mod M
    var multCircleK by rememberSaveable { mutableIntStateOf(2) }
    var multCircleM by rememberSaveable { mutableIntStateOf(120) }

    // Feature #26: Complex Function Domain Coloring
    var domainFuncMode by rememberSaveable { mutableIntStateOf(0) } // 0: Riemann zeta(s), 1: Dirichlet L(s, chi4)
    var domainBitmap by remember { mutableStateOf<ImageBitmap?>(null) }

    var selectedHeatCellIndex by rememberSaveable { mutableIntStateOf(-1) }
    var isPlaying by rememberSaveable { mutableStateOf(false) }
    var animSpeed by rememberSaveable { mutableIntStateOf(1) }
    var animProgress by rememberSaveable { mutableFloatStateOf(0.28f) }

    LaunchedEffect(isPlaying, animSpeed) {
        while (isPlaying) {
            delay(32L)
            val next = animProgress + 0.0045f * animSpeed
            if (next >= 1f) {
                animProgress = 1f
                isPlaying = false
            } else {
                animProgress = next
            }
        }
    }

    LaunchedEffect(subModule, domainFuncMode) {
        if (subModule == 1) {
            domainBitmap = withContext(Dispatchers.Default) {
                renderComplexDomainBitmap(isDirichletL = domainFuncMode == 1, sizePx = 128)
            }
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("geometry_screen_list"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item(key = "vis_submodules") {
            SelectableChipStrip(
                options = listOf(0, 1, 2),
                selected = subModule,
                labelProvider = {
                    when (it) {
                        0 -> "Spirals & Circles"
                        1 -> "Complex Domain Color"
                        else -> "Heatmaps & Anim"
                    }
                },
                tagPrefix = "vis_submod",
                onSelect = { subModule = it }
            )
        }

        when (subModule) {
            0 -> {
                item(key = "chapter_3") {
                    ChapterHeader(
                        numeral = "III",
                        title = "Spirals & Modular Geometry",
                        subtitle = "Ulam diagonals, sunflower polar arms, modular multiplication envelopes & prime chords",
                        icon = Icons.Rounded.Hub
                    )
                }

                // 23. Ulam Spiral
                item(key = "analysis_06") {
                    val cellCount = ulamGridSize * ulamGridSize
                    val spiralStart = if (ulamAnchorFrontier && state.dataset.isSegmentedMode) {
                        max(state.dataset.windowStart, state.dataset.limit - cellCount.toLong() + 1L)
                    } else 1L
                    val maxSpiralN = min(spiralStart + cellCount.toLong() - 1L, state.dataset.limit)

                    AnalysisCard(
                        indexTag = "23",
                        title = "Ulam Prime Spiral",
                        formula = "Center: ${"%,d".format(spiralStart)}  |  Euler 4n² + 2n + 41 diagonal overlay",
                        insight = if (ulamAnchorFrontier && state.dataset.isSegmentedMode) {
                            "Frontier primes in [${"%,d".format(spiralStart)}..${"%,d".format(maxSpiralN)}]: diagonal clusters persist near $compactN."
                        } else {
                            "Primes align along quadratic diagonal rays such as Euler's prime-generating polynomial 4n² + 2n + 41."
                        }
                    ) {
                        SelectableChipStrip(
                            options = listOf(41, 61, 85, 111),
                            selected = ulamGridSize,
                            labelProvider = { "${it}×${it}" },
                            tagPrefix = "ulam_grid",
                            onSelect = { ulamGridSize = it }
                        )
                        if (state.dataset.isSegmentedMode) {
                            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                                val anchors = listOf("Origin: 1", "Frontier $compactN")
                                anchors.forEachIndexed { idx, lbl ->
                                    SegmentedButton(
                                        selected = (idx == 1) == ulamAnchorFrontier,
                                        onClick = { ulamAnchorFrontier = (idx == 1) },
                                        shape = SegmentedButtonDefaults.itemShape(idx, anchors.size),
                                        modifier = Modifier.testTag("ulam_anchor_$idx")
                                    ) { Text(lbl, style = MaterialTheme.typography.labelMedium) }
                                }
                            }
                        }
                        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                            val modes = listOf("Primes", "Twins", "Euler Diag")
                            modes.forEachIndexed { idx, label ->
                                SegmentedButton(
                                    selected = ulamMode == idx,
                                    onClick = { ulamMode = idx },
                                    shape = SegmentedButtonDefaults.itemShape(idx, modes.size),
                                    modifier = Modifier.testTag("ulam_mode_$idx")
                                ) { Text(label, style = MaterialTheme.typography.labelMedium) }
                            }
                        }
                        UlamSpiralCanvas(
                            dataset = state.dataset,
                            gridSize = ulamGridSize,
                            startValue = spiralStart,
                            mode = ulamMode,
                            modifier = Modifier.fillMaxWidth().aspectRatio(1f)
                        )
                        LegendRow(
                            items = when (ulamMode) {
                                1 -> listOf("Twin Prime" to palette.cyan, "Other Prime" to palette.gold.copy(alpha = 0.55f), "Center" to palette.rose)
                                2 -> listOf("Euler 4n²+2n+41" to palette.rose, "Prime" to palette.gold, "Center" to palette.cyan)
                                else -> listOf("Prime (≤ ${PrimeSieveEngine.formatCompact(maxSpiralN)})" to palette.gold, "Center" to palette.cyan)
                            }
                        )
                    }
                }

                // 24. Modular Multiplication Circle (Cardioid / Nephroid / Epicycloid Envelopes)
                item(key = "analysis_24_mult_circle") {
                    AnalysisCard(
                        indexTag = "24",
                        title = "Modular Multiplication Circle",
                        formula = "Chord: n  →  (k · n) mod M   (k = $multCircleK, M = $multCircleM)",
                        insight = "Multiplier k = 2 forms a cardioid, k = 3 forms a nephroid, and k = m + 1 traces an m-cusped epicycloid caustic envelope."
                    ) {
                        SelectableChipStrip(
                            options = listOf(2, 3, 5, 7, 11, 21, 37, 51),
                            selected = multCircleK,
                            labelProvider = { "k=$it" },
                            tagPrefix = "mult_k",
                            onSelect = { multCircleK = it }
                        )
                        SelectableChipStrip(
                            options = listOf(60, 120, 200),
                            selected = multCircleM,
                            labelProvider = { "M=$it" },
                            tagPrefix = "mult_m",
                            onSelect = { multCircleM = it }
                        )
                        ModularMultiplicationCircleCanvas(
                            multiplier = multCircleK,
                            modulus = multCircleM,
                            modifier = Modifier.fillMaxWidth().aspectRatio(1f)
                        )
                    }
                }

                // 07. Sunflower / Polar Spiral
                item(key = "analysis_07") {
                    AnalysisCard(
                        indexTag = "07",
                        title = "Sunflower / Polar Prime Spiral",
                        formula = "(r, θ) = (p, p rad)  |  Rational approximation arms",
                        insight = "Plotting primes at angle θ = p radians reveals spiral arms driven by rational approximations to 2π."
                    ) {
                        SelectableChipStrip(
                            options = listOf(600, 1500, 3000, 6000),
                            selected = polarPrimeBudget,
                            labelProvider = { "$it pts" },
                            tagPrefix = "polar_pts",
                            onSelect = { polarPrimeBudget = it }
                        )
                        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                            val labels = listOf("Gold", "Mod 4", "Mod 6")
                            labels.forEachIndexed { idx, label ->
                                SegmentedButton(
                                    selected = polarColorMode == idx,
                                    onClick = { polarColorMode = idx },
                                    shape = SegmentedButtonDefaults.itemShape(idx, labels.size),
                                    modifier = Modifier.testTag("polar_mode_$idx")
                                ) { Text(label, style = MaterialTheme.typography.labelMedium) }
                            }
                        }
                        PolarSpiralCanvas(
                            dataset = state.dataset,
                            maxPoints = polarPrimeBudget,
                            colorMode = polarColorMode,
                            modifier = Modifier.fillMaxWidth().aspectRatio(1f)
                        )
                    }
                }

                // 08. Prime Transition Residue Circle
                item(key = "analysis_08") {
                    AnalysisCard(
                        indexTag = "08",
                        title = "Prime Residue Transition Circle",
                        formula = "Chords: (pₖ mod n) → (pₖ₊₁ mod n) on Zₙ circle",
                        insight = "Chords connect only coprime residues; brighter arcs highlight consecutive-prime transition biases."
                    ) {
                        SelectableChipStrip(
                            options = listOf(6, 12, 18, 24, 30, 60),
                            selected = state.modularPlotMod,
                            labelProvider = { "mod $it" },
                            tagPrefix = "mod_circle",
                            onSelect = onSelectModularPlotMod
                        )
                        ModularCircleCanvas(
                            modulus = state.modularPlotMod,
                            chords = state.modularChords,
                            modifier = Modifier.fillMaxWidth().aspectRatio(1f)
                        )
                    }
                }
            }

            1 -> {
                // Feature #26: Complex Function Domain Coloring (Riemann zeta & Dirichlet L)
                item(key = "domain_header") {
                    ChapterHeader(
                        numeral = "VIS · 26",
                        title = "Complex Function Domain Coloring",
                        subtitle = "Phase arg(f(s)) → HSV hue  |  Magnitude log|f(s)| → contour brightness",
                        icon = Icons.Rounded.ColorLens
                    )
                }

                item(key = "domain_card") {
                    AnalysisCard(
                        indexTag = "26",
                        title = if (domainFuncMode == 0) "Riemann Zeta ζ(s) Critical Strip" else "Dirichlet L(s, χ₄) Critical Strip",
                        formula = "Re(s) ∈ [0.05, 2.2] (x)  ×  Im(s) ∈ [−2, 32] (y)  |  Dashed line: Re(s) = 1/2",
                        insight = if (domainFuncMode == 0) {
                            "Full-spectrum color pinwheels along the white dashed critical line Re(s) = 1/2 mark nontrivial zeros at t ≈ 14.13, 21.02, 25.01, 30.42; bright blaze at s = 1 is the simple pole."
                        } else {
                            "Dirichlet L(s, χ₄) has no pole at s = 1 (L(1, χ₄) = π/4 ≈ 0.7854) and displays its own nontrivial zeros along Re(s) = 1/2 (Generalized Riemann Hypothesis)."
                        }
                    ) {
                        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                            val labels = listOf("Riemann ζ(s)", "Dirichlet L(s, χ₄)")
                            labels.forEachIndexed { idx, label ->
                                SegmentedButton(
                                    selected = domainFuncMode == idx,
                                    onClick = { domainFuncMode = idx },
                                    shape = SegmentedButtonDefaults.itemShape(idx, labels.size),
                                    modifier = Modifier.testTag("domain_mode_$idx")
                                ) { Text(label, style = MaterialTheme.typography.labelMedium) }
                            }
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(1f)
                                .clip(RoundedCornerShape(16.dp))
                                .background(palette.canvasBg)
                                .border(1.dp, palette.gridLine, RoundedCornerShape(16.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            val bmp = domainBitmap
                            if (bmp == null) {
                                CircularProgressIndicator(color = palette.gold)
                            } else {
                                Image(
                                    bitmap = bmp,
                                    contentDescription = "Complex domain coloring plot of ${if (domainFuncMode == 0) "Riemann zeta" else "Dirichlet L"} function",
                                    contentScale = ContentScale.FillBounds,
                                    modifier = Modifier.fillMaxSize()
                                )
                                // Overlay critical line Re(s) = 0.5 and pole s = 1
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    val xMin = 0.05f
                                    val xMax = 2.2f
                                    val yMin = -2f
                                    val yMax = 32f
                                    val critX = ((0.5f - xMin) / (xMax - xMin)) * size.width
                                    drawLine(
                                        color = Color.White.copy(alpha = 0.85f),
                                        start = Offset(critX, 0f),
                                        end = Offset(critX, size.height),
                                        strokeWidth = 2f,
                                        pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(10f, 8f))
                                    )
                                    if (domainFuncMode == 0) {
                                        val poleX = ((1.0f - xMin) / (xMax - xMin)) * size.width
                                        val poleY = (1f - ((0f - yMin) / (yMax - yMin))) * size.height
                                        drawCircle(
                                            color = Color.White,
                                            radius = 8f,
                                            center = Offset(poleX, poleY),
                                            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.5f)
                                        )
                                        listOf(14.1347f, 21.0220f, 25.0109f, 30.4249f).forEach { g ->
                                            val zy = (1f - ((g - yMin) / (yMax - yMin))) * size.height
                                            drawCircle(
                                                color = Color.White,
                                                radius = 6f,
                                                center = Offset(critX, zy),
                                                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2f)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        LegendRow(
                            items = listOf(
                                "Phase 0°" to Color.Red,
                                "Phase 120°" to Color.Green,
                                "Phase 240°" to Color.Cyan,
                                "Dashed: Re(s)=1/2" to Color.White
                            )
                        )
                    }
                }
            }

            else -> {
                item(key = "chapter_8_vis") {
                    ChapterHeader(
                        numeral = "VIS · 25",
                        title = "Gap Heatmaps & Growth Animation",
                        subtitle = "Range gap intensity matrix across [1, $compactN] and live prime sweep",
                        icon = Icons.Rounded.Animation
                    )
                }

                item(key = "analysis_22a") {
                    val cells = state.gapHeatmap
                    val selectedCell = cells.getOrNull(selectedHeatCellIndex)
                    AnalysisCard(
                        indexTag = "25",
                        title = "Prime Gap Heatmap Across [1, $compactN]",
                        formula = "8×8 interval blocks colored by local average gap",
                        insight = if (selectedCell != null) {
                            "Block [${PrimeSieveEngine.formatCompact(selectedCell.rangeStart)}..${PrimeSieveEngine.formatCompact(selectedCell.rangeEnd)}]: " +
                                "probe count ${selectedCell.primeCount}, avg gap = ${"%.2f".format(selectedCell.avgGap)}, max gap = ${selectedCell.maxGap}."
                        } else "Tap any tile to inspect interval bounds, prime count, average gap, and peak desert."
                    ) {
                        GapHeatmapGrid(
                            cells = cells,
                            selectedIndex = selectedHeatCellIndex,
                            onSelectCell = { selectedHeatCellIndex = it }
                        )
                        LegendRow(
                            items = listOf(
                                "Dense" to palette.cyan,
                                "Medium" to palette.gold,
                                "Prime Desert" to palette.rose
                            )
                        )
                    }
                }

                item(key = "analysis_22b") {
                    val currentX = (2L + (animProgress.toDouble() * (state.upperBoundN - 2L)).toLong()).coerceIn(2L, state.upperBoundN)
                    val primesUpToX = remember(state.dataset, currentX) {
                        if (!state.dataset.isSegmentedMode) {
                            var lo = 0
                            var hi = state.dataset.primes.size
                            while (lo < hi) {
                                val mid = (lo + hi) ushr 1
                                if (state.dataset.primes[mid] <= currentX) lo = mid + 1 else hi = mid
                            }
                            lo.toLong()
                        } else if (currentX >= state.upperBoundN) {
                            state.dataset.exactTotalCount
                        } else {
                            PrimeSieveEngine.logarithmicIntegral(currentX.toDouble()).toLong()
                        }
                    }
                    val pntEstimate = if (currentX > 2L) (currentX.toDouble() / ln(currentX.toDouble())).toLong() else 1L

                    AnalysisCard(
                        indexTag = "28",
                        title = "Number-Line Prime Growth Animation",
                        formula = "Live sweep x ∈ [2, $compactN]  |  π(x) vs. x / ln(x)",
                        insight = "Watch prime ticks thin out dynamically toward $compactN while π(x) tracks the Prime Number Theorem."
                    ) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            MetricChip("Cursor x", PrimeSieveEngine.formatCompact(currentX), palette.cyan, Modifier.weight(1f))
                            MetricChip("π(x)", PrimeSieveEngine.formatCompact(primesUpToX), palette.gold, Modifier.weight(1f))
                            MetricChip("x/ln(x)", PrimeSieveEngine.formatCompact(pntEstimate), palette.emerald, Modifier.weight(1f))
                        }

                        NumberLineAnimationCanvas(
                            dataset = state.dataset,
                            progress = animProgress,
                            modifier = Modifier.fillMaxWidth().height(104.dp)
                        )

                        Slider(
                            value = animProgress,
                            onValueChange = { isPlaying = false; animProgress = it },
                            modifier = Modifier.fillMaxWidth().testTag("number_line_slider")
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                FilledTonalIconButton(
                                    onClick = {
                                        if (!isPlaying && animProgress >= 0.99f) animProgress = 0.02f
                                        isPlaying = !isPlaying
                                    },
                                    modifier = Modifier.size(48.dp).testTag("play_pause_anim_button")
                                ) {
                                    Icon(
                                        imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                        contentDescription = stringResource(if (isPlaying) R.string.pause_animation_cd else R.string.play_animation_cd)
                                    )
                                }
                                FilledTonalIconButton(
                                    onClick = { isPlaying = false; animProgress = 0.02f },
                                    modifier = Modifier.size(48.dp).testTag("reset_anim_button")
                                ) {
                                    Icon(Icons.Rounded.RestartAlt, contentDescription = stringResource(R.string.reset_animation_cd))
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf(1, 2, 4).forEach { spd ->
                                    val selected = animSpeed == spd
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                                        border = BorderStroke(1.dp, if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant),
                                        modifier = Modifier.clickable { animSpeed = spd }.testTag("anim_speed_${spd}x")
                                    ) {
                                        Text(
                                            text = "${spd}×",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(12.dp)) }
    }
}

private fun renderComplexDomainBitmap(isDirichletL: Boolean, sizePx: Int): ImageBitmap {
    val bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
    val pixels = IntArray(sizePx * sizePx)
    val xMin = 0.05
    val xMax = 2.2
    val yMin = -2.0
    val yMax = 32.0
    val hsv = FloatArray(3)

    for (py in 0 until sizePx) {
        val im = yMax - (yMax - yMin) * py / (sizePx - 1)
        for (px in 0 until sizePx) {
            val re = xMin + (xMax - xMin) * px / (sizePx - 1)
            val z = if (isDirichletL) {
                AnalyticNumberTheoryEngine.dirichletL4(Complex(re, im))
            } else {
                AnalyticNumberTheoryEngine.riemannZeta(Complex(re, im))
            }
            val mag = z.abs().coerceIn(1e-6, 1e6)
            val arg = z.arg() // [-pi, pi]
            val hue = (((arg + PI) / (2.0 * PI)) * 360.0).toFloat().coerceIn(0f, 359.9f)
            val logMag = ln(mag)
            val ring = (logMag - floor(logMag)).toFloat()
            val lightness = (0.35f + 0.55f * (1f - 0.35f * ring)).coerceIn(0.15f, 0.98f)
            val sat = if (mag > 8.0) (1.0f / (1.0f + (logMag - 2.0).toFloat() * 0.45f)).coerceIn(0.15f, 1f) else 0.92f
            val vVal = if (mag < 0.08) (mag.toFloat() / 0.08f * 0.55f + 0.1f) else lightness

            hsv[0] = hue
            hsv[1] = sat
            hsv[2] = vVal.coerceIn(0.08f, 1f)
            pixels[py * sizePx + px] = AndroidColor.HSVToColor(hsv)
        }
    }
    bmp.setPixels(pixels, 0, sizePx, 0, 0, sizePx, sizePx)
    return bmp.asImageBitmap()
}

@Composable
private fun ModularMultiplicationCircleCanvas(
    multiplier: Int,
    modulus: Int,
    modifier: Modifier = Modifier
) {
    val palette = LocalChartPalette.current
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(palette.canvasBg)
            .border(1.dp, palette.gridLine, RoundedCornerShape(16.dp))
            .padding(12.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val radius = min(size.width, size.height) * 0.45f

            drawCircle(
                color = palette.gridLine,
                radius = radius,
                center = Offset(cx, cy),
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.5f)
            )

            fun pt(i: Int): Offset {
                val angle = -PI / 2.0 + 2.0 * PI * (i % modulus) / modulus
                return Offset(cx + (radius * cos(angle)).toFloat(), cy + (radius * sin(angle)).toFloat())
            }

            for (n in 0 until modulus) {
                val target = (n * multiplier) % modulus
                val t = n.toFloat() / modulus
                val c = lerp(palette.cyan.copy(alpha = 0.65f), palette.gold.copy(alpha = 0.78f), t)
                drawLine(color = c, start = pt(n), end = pt(target), strokeWidth = 1.3f)
            }
        }
    }
}

@Composable
private fun UlamSpiralCanvas(
    dataset: PrimeDataset,
    gridSize: Int,
    startValue: Long,
    mode: Int,
    modifier: Modifier = Modifier
) {
    val palette = LocalChartPalette.current
    val eulerSet = remember(gridSize, startValue) {
        if (startValue != 1L) emptySet()
        else {
            val maxN = gridSize * gridSize
            buildSet {
                var n = 0
                while (true) {
                    val v = 4L * n * n + 2L * n + 41L
                    if (v > maxN) break
                    add(v)
                    n++
                }
            }
        }
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(palette.canvasBg)
            .border(1.dp, palette.gridLine, RoundedCornerShape(16.dp))
            .padding(8.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cellSize = min(size.width, size.height) / gridSize
            val originX = (size.width - cellSize * gridSize) / 2f
            val originY = (size.height - cellSize * gridSize) / 2f

            var gx = gridSize / 2
            var gy = gridSize / 2
            var num = startValue
            var stepLen = 1
            val dirs = arrayOf(1 to 0, 0 to -1, -1 to 0, 0 to 1)
            var dirIdx = 0
            val maxNum = min(startValue + (gridSize.toLong() * gridSize.toLong()) - 1L, dataset.limit)
            val dotRadius = (cellSize * 0.42f).coerceAtLeast(1.1f)

            drawCircle(
                color = if (mode == 1) palette.rose else palette.cyan,
                radius = (cellSize * 0.55f).coerceAtLeast(2.5f),
                center = Offset(originX + (gx + 0.5f) * cellSize, originY + (gy + 0.5f) * cellSize)
            )

            while (num < maxNum) {
                repeat(2) {
                    val (dx, dy) = dirs[dirIdx % 4]
                    dirIdx++
                    for (step in 0 until stepLen) {
                        gx += dx; gy += dy; num++
                        if (num > maxNum) break
                        if (gx in 0 until gridSize && gy in 0 until gridSize && dataset.isPrimeInWindowOrMillerRabin(num)) {
                            val cx = originX + (gx + 0.5f) * cellSize
                            val cy = originY + (gy + 0.5f) * cellSize
                            val color = when (mode) {
                                1 -> {
                                    val isTwin = (num + 2L <= dataset.limit && dataset.isPrimeInWindowOrMillerRabin(num + 2L)) ||
                                        (num - 2L >= 2L && dataset.isPrimeInWindowOrMillerRabin(num - 2L))
                                    if (isTwin) palette.cyan else palette.gold.copy(alpha = 0.35f)
                                }
                                2 -> if (num in eulerSet) palette.rose else palette.gold.copy(alpha = 0.55f)
                                else -> palette.gold
                            }
                            drawCircle(
                                color = color,
                                radius = if (mode == 2 && num in eulerSet) dotRadius * 1.35f else dotRadius,
                                center = Offset(cx, cy)
                            )
                        }
                    }
                    if (num >= maxNum) return@repeat
                }
                stepLen++
            }
        }
    }
}

@Composable
private fun PolarSpiralCanvas(
    dataset: PrimeDataset,
    maxPoints: Int,
    colorMode: Int,
    modifier: Modifier = Modifier
) {
    val palette = LocalChartPalette.current
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(palette.canvasBg)
            .border(1.dp, palette.gridLine, RoundedCornerShape(16.dp))
            .padding(8.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val maxR = min(size.width, size.height) * 0.47f
            for (ring in 1..4) {
                drawCircle(
                    color = palette.gridLine.copy(alpha = 0.45f),
                    radius = maxR * (ring / 4f),
                    center = Offset(cx, cy),
                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1f)
                )
            }
            val primes = dataset.smallPrimes
            val count = min(maxPoints, primes.size)
            if (count == 0) return@Canvas
            val maxP = primes[count - 1].toFloat().coerceAtLeast(1f)
            val dotRadius = if (count <= 800) 2.8f else if (count <= 2000) 2.1f else 1.45f
            for (i in 0 until count) {
                val p = primes[i]
                val r = (p / maxP) * maxR
                val x = cx + (r * cos(p.toDouble())).toFloat()
                val y = cy + (r * sin(p.toDouble())).toFloat()
                val color = when (colorMode) {
                    1 -> if (p % 4 == 1) palette.cyan else palette.gold
                    2 -> if (p % 6 == 1) palette.emerald else palette.violet
                    else -> palette.gold
                }
                drawCircle(color = color, radius = dotRadius, center = Offset(x, y))
            }
        }
    }
}

@Composable
private fun ModularCircleCanvas(
    modulus: Int,
    chords: List<ModularChord>,
    modifier: Modifier = Modifier
) {
    val palette = LocalChartPalette.current
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(palette.canvasBg)
            .border(1.dp, palette.gridLine, RoundedCornerShape(16.dp))
            .padding(12.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val radius = min(size.width, size.height) * 0.44f
            drawCircle(palette.gridLine, radius, Offset(cx, cy), style = androidx.compose.ui.graphics.drawscope.Stroke(1.5f))
            fun nodeOffset(r: Int): Offset {
                val angle = -PI / 2.0 + 2.0 * PI * r / modulus
                return Offset(cx + (radius * cos(angle)).toFloat(), cy + (radius * sin(angle)).toFloat())
            }
            val maxWeight = (chords.maxOfOrNull { it.weight } ?: 1).toFloat()
            chords.forEach { chord ->
                val intensity = (chord.weight / maxWeight).coerceIn(0.12f, 1f)
                drawLine(
                    color = lerp(palette.cyan.copy(alpha = 0.25f), palette.gold.copy(alpha = 0.85f), intensity),
                    start = nodeOffset(chord.fromResidue),
                    end = nodeOffset(chord.toResidue),
                    strokeWidth = 0.8f + intensity * 3.0f
                )
            }
            val nodeRadius = if (modulus <= 18) 5.5f else if (modulus <= 30) 4.0f else 2.8f
            for (r in 0 until modulus) {
                val isCoprime = PrimeSieveEngine.gcd(r, modulus) == 1
                drawCircle(
                    color = if (isCoprime) palette.gold else palette.gridLine,
                    radius = if (isCoprime) nodeRadius * 1.25f else nodeRadius,
                    center = nodeOffset(r)
                )
            }
        }
    }
}

@Composable
private fun GapHeatmapGrid(
    cells: List<GapHeatmapCell>,
    selectedIndex: Int,
    onSelectCell: (Int) -> Unit
) {
    val palette = LocalChartPalette.current
    if (cells.isEmpty()) return
    val maxAvg = cells.maxOf { it.avgGap }.coerceAtLeast(1f)
    val minAvg = cells.minOf { it.avgGap }
    val span = (maxAvg - minAvg).coerceAtLeast(0.5f)
    val cols = 8
    val rows = (cells.size + cols - 1) / cols

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(palette.canvasBg)
            .border(1.dp, palette.gridLine, RoundedCornerShape(14.dp))
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        for (r in 0 until rows) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                for (c in 0 until cols) {
                    val idx = r * cols + c
                    val cell = cells.getOrNull(idx)
                    if (cell != null) {
                        val t = ((cell.avgGap - minAvg) / span).coerceIn(0f, 1f)
                        val color = if (t < 0.5f) lerp(palette.cyan.copy(alpha = 0.55f), palette.gold.copy(alpha = 0.85f), t * 2f)
                        else lerp(palette.gold.copy(alpha = 0.85f), palette.rose.copy(alpha = 0.95f), (t - 0.5f) * 2f)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1.1f)
                                .clip(RoundedCornerShape(5.dp))
                                .background(color)
                                .then(if (idx == selectedIndex) Modifier.border(2.dp, Color.White, RoundedCornerShape(5.dp)) else Modifier)
                                .clickable { onSelectCell(idx) }
                                .testTag("heatmap_cell_$idx"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("${cell.maxGap}", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = Color(0xFF070B14))
                        }
                    } else Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun NumberLineAnimationCanvas(
    dataset: PrimeDataset,
    progress: Float,
    modifier: Modifier = Modifier
) {
    val palette = LocalChartPalette.current
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(palette.canvasBg)
            .border(1.dp, palette.gridLine, RoundedCornerShape(14.dp))
            .padding(10.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val axisY = h * 0.62f
            drawLine(palette.gridLine, Offset(0f, axisY), Offset(w, axisY), 3f)
            val cursorFrac = progress.coerceIn(0f, 1f)
            val cursorPx = cursorFrac * w
            drawLine(palette.cyan, Offset(0f, axisY), Offset(cursorPx, axisY), 4f)
            val samplePrimes = dataset.multiScaleSamplePrimes
            val stride = (samplePrimes.size / 420).coerceAtLeast(1)
            val limitD = dataset.limit.toDouble().coerceAtLeast(1.0)
            for (i in samplePrimes.indices step stride) {
                val p = samplePrimes[i]
                val frac = (p.toDouble() / limitD).toFloat()
                if (frac > cursorFrac) break
                val x = frac * w
                val gap = if (i + 1 < samplePrimes.size) (samplePrimes[i + 1] - p).coerceIn(2L, 300L).toFloat() else 2f
                val spikeH = (12f + sqrt(gap) * 4.5f).coerceAtMost(axisY - 8f)
                val isRecent = (cursorFrac - frac) < 0.04f
                drawLine(
                    color = if (isRecent) palette.gold else palette.gold.copy(alpha = 0.55f),
                    start = Offset(x, axisY),
                    end = Offset(x, axisY - spikeH),
                    strokeWidth = if (isRecent) 3f else 1.8f
                )
            }
            drawCircle(palette.cyan.copy(alpha = 0.28f), 14f, Offset(cursorPx, axisY))
            drawCircle(palette.cyan, 5.5f, Offset(cursorPx, axisY))
            val stripTop = axisY + 14f
            drawRect(palette.gridLine.copy(alpha = 0.4f), Offset(0f, stripTop), Size(w, 10f))
            drawRect(palette.emerald.copy(alpha = 0.8f), Offset(0f, stripTop), Size(cursorPx, 10f))
        }
    }
}
