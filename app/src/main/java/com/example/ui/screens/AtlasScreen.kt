package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Functions
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Loop
import androidx.compose.material.icons.rounded.Waves
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.math.PrimeSieveEngine
import com.example.ui.components.AnalysisCard
import com.example.ui.components.BarDatum
import com.example.ui.components.BarHistogramCanvas
import com.example.ui.components.ChapterHeader
import com.example.ui.components.HeroKpiTile
import com.example.ui.components.LineSeries
import com.example.ui.components.MetricChip
import com.example.ui.components.MultiLineChartCanvas
import com.example.ui.components.SaveExperimentActionRow
import com.example.ui.components.SelectableChipStrip
import com.example.ui.theme.LocalChartPalette
import com.example.ui.theme.MonoMetricSmall
import com.example.ui.viewmodel.PrimeAtlasUiState
import kotlin.math.ln

@Composable
fun AtlasScreen(
    state: PrimeAtlasUiState,
    onSelectUpperBound: (Long) -> Unit,
    onToggleTheme: () -> Unit,
    onSelectWindowWidth: (Int) -> Unit,
    onSelectModulo: (Int) -> Unit,
    onSelectQuadraticPrime: (Int) -> Unit,
    onSelectArithmeticProgression: (Int, Int) -> Unit,
    onSelectZetaZeros: (Int) -> Unit,
    onSelectMultiplicativeLimit: (Int) -> Unit,
    onSaveNotebook: (module: String, title: String, params: String, formula: String, result: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalChartPalette.current
    var subModule by rememberSaveable { mutableIntStateOf(0) } // 0: Distribution & PNT, 1: Analytic & Zeta, 2: Multiplicative
    var gapSubTab by rememberSaveable { mutableIntStateOf(0) }
    var pntChartMode by rememberSaveable { mutableIntStateOf(0) } // 0: Density, 1: Ratio pi/(x/ln x)
    val compactN = PrimeSieveEngine.formatCompact(state.upperBoundN)

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("atlas_screen_list"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item(key = "hero") {
            ObservatoryHeroHeader(
                state = state,
                onSelectUpperBound = onSelectUpperBound,
                onToggleTheme = onToggleTheme
            )
        }

        item(key = "atlas_submodules") {
            SelectableChipStrip(
                options = listOf(0, 1, 2),
                selected = subModule,
                labelProvider = {
                    when (it) {
                        0 -> "Distribution & PNT"
                        1 -> "Riemann Zeta & Zeros"
                        else -> "Multiplicative (μ, ψ, φ)"
                    }
                },
                tagPrefix = "atlas_submod",
                onSelect = { subModule = it }
            )
        }

        when (subModule) {
            0 -> {
                // Chapter I: PNT & Prime Gaps
                item(key = "chapter_1") {
                    ChapterHeader(
                        numeral = "I",
                        title = "Prime Distribution & PNT Lab",
                        subtitle = "Exact π(x), Li(x), Riemann R(x), prime gaps, Andrica & Cramér",
                        icon = Icons.Rounded.AutoGraph
                    )
                }

                // Feature #1: Enhanced PNT Laboratory (pi(x) vs x/ln x vs Li(x) vs Riemann R(x))
                item(key = "pnt_lab") {
                    val pnt = state.pntLab
                    val density = state.density
                    AnalysisCard(
                        indexTag = "01",
                        title = "Prime Number Theorem & Riemann R(x)",
                        formula = "π(x)  vs.  x/ln(x),  Li(x),  R(x) = Σ (μ(k)/k)·Li(x¹/ᵏ)",
                        insight = if (pnt != null) {
                            "At N = $compactN, Riemann R(x) reduces error to ${"%.4f%%".format(pnt.riemannRelErrorPct)} " +
                                "(vs. Li(x) ${"%.4f%%".format(pnt.liRelErrorPct)} and x/ln(x) ${"%.2f%%".format(pnt.pntRelErrorPct)})."
                        } else null
                    ) {
                        if (pnt != null) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                MetricChip("Exact π(N)", PrimeSieveEngine.formatCompact(pnt.exactPi), palette.gold, Modifier.weight(1f))
                                MetricChip("Li(N)", PrimeSieveEngine.formatCompact(pnt.liApprox.toLong()), palette.cyan, Modifier.weight(1f))
                                MetricChip("Riemann R(N)", PrimeSieveEngine.formatCompact(pnt.riemannR.toLong()), palette.emerald, Modifier.weight(1f))
                            }

                            // Approximation Error Comparison Table
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("Estimator", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1.2f))
                                        Text("Value", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1.2f))
                                        Text("Abs Error", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
                                        Text("Rel %", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(0.9f))
                                    }
                                    PntErrorRow("x / ln(x)", "%,.0f".format(pnt.pntApprox), "%,.0f".format(pnt.pntAbsError), "%.3f%%".format(pnt.pntRelErrorPct), palette.cyan)
                                    PntErrorRow("Li(x)", "%,.0f".format(pnt.liApprox), "%,.0f".format(pnt.liAbsError), "%.4f%%".format(pnt.liRelErrorPct), palette.violet)
                                    PntErrorRow("Riemann R(x)", "%,.0f".format(pnt.riemannR), "%,.0f".format(pnt.riemannAbsError), "%.4f%%".format(pnt.riemannRelErrorPct), palette.emerald)
                                }
                            }

                            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                                val labels = listOf("Density π(x)/x", "PNT Ratio π/(x/ln x)")
                                labels.forEachIndexed { idx, label ->
                                    SegmentedButton(
                                        selected = pntChartMode == idx,
                                        onClick = { pntChartMode = idx },
                                        shape = SegmentedButtonDefaults.itemShape(idx, labels.size),
                                        modifier = Modifier.testTag("pnt_chart_mode_$idx")
                                    ) {
                                        Text(label, style = MaterialTheme.typography.labelMedium)
                                    }
                                }
                            }

                            if (pntChartMode == 0 && density != null) {
                                val actualPts = remember(density.points) { density.points.map { it.x to it.actualDensity } }
                                val pntPts = remember(density.points) { density.points.map { it.x to it.pntDensity } }
                                val liPts = remember(density.points) { density.points.map { it.x to it.liDensity } }
                                MultiLineChartCanvas(
                                    series = listOf(
                                        LineSeries("π(x)/x Exact", palette.gold, actualPts, fillUnder = true),
                                        LineSeries("1/ln(x)", palette.cyan, pntPts, dashed = true),
                                        LineSeries("Li(x)/x", palette.emerald, liPts, dashed = true)
                                    ),
                                    xStartLabel = if (state.dataset.isSegmentedMode) "log₁₀ x = 2" else "x = 10",
                                    xEndLabel = "x = $compactN",
                                    yTopLabel = "%.2f".format(actualPts.maxOfOrNull { it.second } ?: 0.5f),
                                    yBottomLabel = "0.00"
                                )
                            } else {
                                val unitRef = remember(pnt.ratioCurve) {
                                    if (pnt.ratioCurve.size >= 2) {
                                        listOf(pnt.ratioCurve.first().first to 1f, pnt.ratioCurve.last().first to 1f)
                                    } else emptyList()
                                }
                                MultiLineChartCanvas(
                                    series = listOf(
                                        LineSeries("π(x) / (x/ln x)", palette.gold, pnt.ratioCurve, fillUnder = true),
                                        LineSeries("Asymptotic Limit = 1.0", palette.cyan, unitRef, dashed = true)
                                    ),
                                    xStartLabel = "x = 20",
                                    xEndLabel = "x = $compactN (log₁₀)",
                                    yTopLabel = "%.2f".format(pnt.ratioCurve.maxOfOrNull { it.second } ?: 1.3f),
                                    yBottomLabel = "0.00"
                                )
                            }

                            SaveExperimentActionRow(
                                tag = "save_pnt_notebook",
                                onSave = {
                                    onSaveNotebook(
                                        "PNT Lab",
                                        "PNT & Riemann R(x) at N=$compactN",
                                        "N = ${"%,d".format(pnt.x)}",
                                        "π(x) vs x/ln(x), Li(x), R(x)",
                                        "Exact π = ${"%,d".format(pnt.exactPi)}, R(x) err = ${"%.4f%%".format(pnt.riemannRelErrorPct)}, Li(x) err = ${"%.4f%%".format(pnt.liRelErrorPct)}"
                                    )
                                }
                            )
                        }
                    }
                }

                // Feature #2: Prime Gap Analysis Laboratory (with Andrica & Normalized gaps)
                item(key = "analysis_02_gaps") {
                    val gaps = state.gaps
                    val pnt = state.pntLab
                    AnalysisCard(
                        indexTag = "02",
                        title = "Prime Gap, Cramér & Andrica Lab",
                        formula = "gₙ = pₙ₊₁ − pₙ  |  gₙ/ln(pₙ)  |  Aₙ = √pₙ₊₁ − √pₙ < 1",
                        insight = if (gaps != null && pnt != null) {
                            "Mean gap ${"%.2f".format(gaps.meanGap)}, normalized mean gₙ/ln(pₙ) = ${"%.3f".format(pnt.normalizedGapMean)}. " +
                                "Andrica max Aₙ = ${"%.4f".format(pnt.andricaMax)} at p = ${"%,d".format(pnt.andricaMaxPrime)} (< 1 holds)."
                        } else null
                    ) {
                        if (gaps != null) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                MetricChip("Min / Max", "${pnt?.minGap ?: 1} / ${gaps.maxGap}", palette.rose, Modifier.weight(1f))
                                MetricChip("Mean g/ln p", "%.3f".format(pnt?.normalizedGapMean ?: 1.0), palette.cyan, Modifier.weight(1f))
                                MetricChip("Andrica Max", "%.4f".format(pnt?.andricaMax ?: 0.0), palette.emerald, Modifier.weight(1f))
                            }

                            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                                val labels = listOf("Histogram", "Running Avg", "Cramér Max")
                                labels.forEachIndexed { idx, label ->
                                    SegmentedButton(
                                        selected = gapSubTab == idx,
                                        onClick = { gapSubTab = idx },
                                        shape = SegmentedButtonDefaults.itemShape(idx, labels.size),
                                        modifier = Modifier.testTag("gap_mode_$idx")
                                    ) {
                                        Text(label, style = MaterialTheme.typography.labelMedium)
                                    }
                                }
                            }

                            when (gapSubTab) {
                                0 -> BarHistogramCanvas(
                                    bars = gaps.histogram.map { (g, c) ->
                                        BarDatum(label = "$g", value = c.toFloat(), highlighted = g % 6 == 0 || g == 2)
                                    },
                                    barColor = palette.gold,
                                    mutedColor = palette.cyan.copy(alpha = 0.72f)
                                )
                                1 -> {
                                    val xOrigin = state.dataset.primes.firstOrNull() ?: 2L
                                    val lnSeries = remember(gaps.runningAverage, xOrigin) {
                                        gaps.runningAverage.map { (dx, _) ->
                                            val pApprox = (xOrigin + dx.toLong()).coerceAtLeast(3L)
                                            dx to ln(pApprox.toDouble()).toFloat()
                                        }
                                    }
                                    MultiLineChartCanvas(
                                        series = listOf(
                                            LineSeries("Running Avg Gap", palette.gold, gaps.runningAverage, fillUnder = true),
                                            LineSeries("ln(p) Asymptote", palette.cyan, lnSeries, dashed = true)
                                        ),
                                        xStartLabel = "p = ${PrimeSieveEngine.formatCompact(xOrigin)}",
                                        xEndLabel = "p ≤ $compactN",
                                        yTopLabel = "%.1f".format(
                                            maxOf(
                                                gaps.runningAverage.maxOfOrNull { it.second } ?: 1f,
                                                lnSeries.maxOfOrNull { it.second } ?: 1f
                                            )
                                        ),
                                        yBottomLabel = "0"
                                    )
                                }
                                else -> {
                                    val originP = gaps.maxGapProgression.firstOrNull()?.prime ?: 2L
                                    val maxPoints = remember(gaps.maxGapProgression, originP) {
                                        gaps.maxGapProgression.map { (it.prime - originP).toFloat() to it.gap.toFloat() }
                                    }
                                    val cramerPoints = remember(gaps.maxGapProgression, originP) {
                                        gaps.maxGapProgression.map { (it.prime - originP).toFloat() to it.cramerBound.toFloat() }
                                    }
                                    MultiLineChartCanvas(
                                        series = listOf(
                                            LineSeries("Record Max Gap", palette.rose, maxPoints, fillUnder = true),
                                            LineSeries("Cramér (ln p)²", palette.cyan, cramerPoints, dashed = true)
                                        ),
                                        xStartLabel = "p = ${PrimeSieveEngine.formatCompact(originP)}",
                                        xEndLabel = "p = ${PrimeSieveEngine.formatCompact(gaps.maxGapStartPrime)}",
                                        yTopLabel = "%.0f".format(cramerPoints.maxOfOrNull { it.second } ?: 1f),
                                        yBottomLabel = "0"
                                    )
                                }
                            }
                        }
                    }
                }

                // 03. Local Fluctuations & Moving Windows
                item(key = "analysis_03") {
                    val win = state.slidingWindows
                    AnalysisCard(
                        indexTag = "03",
                        title = "Local Fluctuations & Moving Windows",
                        formula = "Δπ(x, W) = π(x + W) − π(x)",
                        insight = if (win != null) {
                            "Width W = ${win.windowWidth}: mean ${"%.1f".format(win.meanCount)} ± ${"%.2f".format(win.stdDev)} primes per window."
                        } else null
                    ) {
                        SelectableChipStrip(
                            options = listOf(100, 200, 500, 1000, 2500, 5000),
                            selected = state.windowWidth,
                            labelProvider = { "W=$it" },
                            tagPrefix = "window_width",
                            onSelect = onSelectWindowWidth
                        )
                        if (win != null) {
                            val pts = remember(win.bins) { win.bins.mapIndexed { idx, (_, c) -> idx.toFloat() to c.toFloat() } }
                            MultiLineChartCanvas(
                                series = listOf(LineSeries("Primes in [x, x+W]", palette.violet, pts, fillUnder = true)),
                                xStartLabel = "x = 1",
                                xEndLabel = "x = $compactN",
                                yTopLabel = "${win.maxCount}",
                                yBottomLabel = "0"
                            )
                        }
                    }
                }

                // Chapter II: Arithmetic Progressions, Dirichlet & Residues
                item(key = "chapter_2") {
                    ChapterHeader(
                        numeral = "II",
                        title = "Arithmetic Progressions & Dirichlet",
                        subtitle = "Primes in an + b, reduced residue classes, L(1, χ), and quadratic residues",
                        icon = Icons.Rounded.Loop
                    )
                }

                // Feature #3 & #16: Arithmetic Progressions an + b & Dirichlet's Theorem Explorer
                item(key = "analysis_04_ap") {
                    val ap = state.arithmeticProgression
                    AnalysisCard(
                        indexTag = "04",
                        title = "Arithmetic Progressions & Dirichlet L(1, χ)",
                        formula = "p = a·n + b  |  gcd(a, b) = 1 ⇒ infinitely many primes (Dirichlet 1837)",
                        insight = ap?.characterSummary
                    ) {
                        Text("Step modulus a (including 3, 4, 5, 7, 8, 10, 12, 30):", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        SelectableChipStrip(
                            options = listOf(3, 4, 5, 6, 7, 8, 10, 12, 30),
                            selected = state.apA,
                            labelProvider = { "a=$it" },
                            tagPrefix = "ap_a",
                            onSelect = { newA ->
                                onSelectArithmeticProgression(newA, 1)
                                onSelectModulo(newA)
                            }
                        )

                        val residueChoices = remember(state.apA) {
                            (1 until state.apA).filter { PrimeSieveEngine.gcd(it, state.apA) == 1 }.take(8)
                        }
                        if (residueChoices.isNotEmpty()) {
                            SelectableChipStrip(
                                options = residueChoices,
                                selected = state.apB,
                                labelProvider = { "${state.apA}n+$it" },
                                tagPrefix = "ap_b",
                                onSelect = { newB -> onSelectArithmeticProgression(state.apA, newB) }
                            )
                        }

                        if (ap != null) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                MetricChip("${ap.a}n+${ap.b} Hits", "${ap.countFound}", palette.gold, Modifier.weight(1f))
                                MetricChip("Dirichlet Exp", "%.0f".format(ap.expectedDirichlet), palette.cyan, Modifier.weight(1f))
                                MetricChip("L(1, χ)", "%.4f".format(ap.lFunctionAt1), palette.emerald, Modifier.weight(1f))
                            }

                            BarHistogramCanvas(
                                bars = ap.reducedClasses.map { (res, cnt, _) ->
                                    BarDatum(label = "$res", value = cnt.toFloat(), highlighted = res == ap.b)
                                },
                                barColor = palette.gold,
                                mutedColor = palette.cyan.copy(alpha = 0.72f),
                                referenceLineValue = ap.expectedDirichlet.toFloat(),
                                referenceLineColor = palette.emerald
                            )

                            if (ap.samples.isNotEmpty()) {
                                Text(
                                    text = "Primes ≡ ${ap.b} (mod ${ap.a}): ${ap.samples.take(12).joinToString(", ")}",
                                    style = MonoMetricSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }

                // 05. Quadratic Residues
                item(key = "analysis_05") {
                    val qr = state.quadraticResidues
                    AnalysisCard(
                        indexTag = "05",
                        title = "Quadratic Residues Modulo p",
                        formula = "Legendre (q/p) = +1  ⇔  q ≡ a² (mod p)",
                        insight = if (qr != null) {
                            "QR mod ${qr.modulusPrime}: {${qr.quadraticResidues.sorted().joinToString(", ")}} — ${"%.2f%%".format(qr.qrRatio * 100)} of primes are residues."
                        } else null
                    ) {
                        SelectableChipStrip(
                            options = listOf(5, 7, 11, 13, 17, 19, 23),
                            selected = state.quadraticModPrime,
                            labelProvider = { "p=$it" },
                            tagPrefix = "qr_mod",
                            onSelect = onSelectQuadraticPrime
                        )
                        if (qr != null) {
                            BarHistogramCanvas(
                                bars = qr.residueCounts.map { (res, cnt) ->
                                    BarDatum(label = "$res", value = cnt.toFloat(), highlighted = res in qr.quadraticResidues)
                                },
                                barColor = palette.emerald,
                                mutedColor = palette.rose.copy(alpha = 0.72f)
                            )
                        }
                    }
                }
            }

            1 -> {
                // Feature #6: Riemann Zeta Function & Zero Explorer
                item(key = "zeta_header") {
                    ChapterHeader(
                        numeral = "I · ζ",
                        title = "Riemann Zeta & Zero Explorer",
                        subtitle = "Critical line |ζ(1/2 + it)|, nontrivial zeros, and explicit prime staircase",
                        icon = Icons.Rounded.Waves
                    )
                }

                item(key = "rh_safeguard") {
                    Surface(
                        color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.45f),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, palette.rose.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "MATHEMATICAL SAFEGUARD: Numerical evaluation of ζ(1/2 + it) and inspection of known zeros verify finite height T only — they illustrate the Riemann Hypothesis but do NOT constitute a proof.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                item(key = "zeta_critical_line") {
                    val zeta = state.zetaExplorer
                    AnalysisCard(
                        indexTag = "06A",
                        title = "Critical Line |ζ(1/2 + it)|",
                        formula = "η(s) = (1 − 2¹⁻ˢ)ζ(s) via Borwein analytic continuation on Re(s) = 1/2",
                        insight = "Zero dips hit 0 precisely at t = 14.1347, 21.0220, 25.0109, 30.4249, 32.9351, 37.5862, 40.9187, 43.3271, 48.0052, 49.7738."
                    ) {
                        if (zeta != null) {
                            MultiLineChartCanvas(
                                series = listOf(
                                    LineSeries("|ζ(1/2 + it)|", palette.cyan, zeta.criticalLineCurve, fillUnder = true)
                                ),
                                xStartLabel = "t = 0.5",
                                xEndLabel = "t = 52.0",
                                yTopLabel = "%.1f".format(zeta.criticalLineCurve.maxOfOrNull { it.second } ?: 4f),
                                yBottomLabel = "0.0"
                            )

                            // Known zeros verification table
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text("FIRST 10 NONTRIVIAL ZEROS  ρₖ = 1/2 + iγₖ", style = MaterialTheme.typography.labelSmall, color = palette.gold)
                                    zeta.knownZeros.chunked(2).forEach { pair ->
                                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            pair.forEach { z ->
                                                Text(
                                                    text = "γ${z.index}=${"%.4f".format(z.gamma)} (|ζ|=${"%.4f".format(z.zetaAbsAtZero)})",
                                                    style = MonoMetricSmall,
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                    modifier = Modifier.weight(1f)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                item(key = "zeta_explicit_formula") {
                    val zeta = state.zetaExplorer
                    AnalysisCard(
                        indexTag = "06B",
                        title = "Riemann Explicit Formula Reconstruction",
                        formula = "π(x) ≈ R(x) − Σ_{k=1..K} 2·(√x/ln x)·cos(γₖ ln x − arg ρₖ)/|ρₖ|",
                        insight = "Adding more nontrivial zeta zeros sharpens the oscillatory waves around the exact prime-counting step function π(x)."
                    ) {
                        SelectableChipStrip(
                            options = listOf(3, 6, 10, 15),
                            selected = state.zetaZeroCount,
                            labelProvider = { "$it Zeros" },
                            tagPrefix = "zeta_zeros",
                            onSelect = onSelectZetaZeros
                        )
                        if (zeta != null) {
                            val exactPts = remember(zeta.explicitFormulaPoints) { zeta.explicitFormulaPoints.map { it.first to it.second } }
                            val approxPts = remember(zeta.explicitFormulaPoints) { zeta.explicitFormulaPoints.map { it.first to it.third } }
                            MultiLineChartCanvas(
                                series = listOf(
                                    LineSeries("Exact π(x)", palette.gold, exactPts),
                                    LineSeries("Explicit Formula (${zeta.zeroCountUsed} zeros)", palette.rose, approxPts, dashed = true)
                                ),
                                xStartLabel = "x = 4",
                                xEndLabel = "x = 100",
                                yTopLabel = "26",
                                yBottomLabel = "0"
                            )
                            SaveExperimentActionRow(
                                tag = "save_zeta_notebook",
                                onSave = {
                                    onSaveNotebook(
                                        "Riemann Zeta",
                                        "Explicit Formula (${zeta.zeroCountUsed} Zeros)",
                                        "K = ${zeta.zeroCountUsed} nontrivial zeros on Re(s)=1/2",
                                        "π(x) ≈ R(x) − Σ 2·(√x/ln x)cos(γₖ ln x − θₖ)/|ρₖ|",
                                        "First zero γ₁ = 14.134725 evaluated at |ζ(1/2+iγ₁)| = ${"%.5f".format(zeta.knownZeros.firstOrNull()?.zetaAbsAtZero ?: 0.0)}"
                                    )
                                }
                            )
                        }
                    }
                }
            }

            else -> {
                // Features #7 & #17: Multiplicative & Arithmetic Functions
                item(key = "mult_header") {
                    ChapterHeader(
                        numeral = "II · μ",
                        title = "Multiplicative & Arithmetic Functions",
                        subtitle = "Möbius μ(n), Mertens M(x), von Mangoldt Λ(n), Chebyshev ψ/θ, Liouville λ, φ, τ, σ",
                        icon = Icons.Rounded.Functions
                    )
                }

                item(key = "mult_controls_and_mertens") {
                    val mult = state.multiplicativeResult
                    AnalysisCard(
                        indexTag = "07A",
                        title = "Mertens Function M(x) & Liouville Sum",
                        formula = "M(x) = Σ_{n≤x} μ(n)  |  RH ⇔ M(x) = O(x^(1/2 + ε))",
                        insight = if (mult != null) {
                            "Over n ≤ ${mult.limitN}, M(${mult.limitN}) = ${mult.mertensFinal} (peak |M| = ${mult.mertensMaxAbs}), Liouville sum L(${mult.limitN}) = ${mult.liouvilleSumFinal}."
                        } else null
                    ) {
                        SelectableChipStrip(
                            options = listOf(250, 500, 1000, 2000),
                            selected = state.multiplicativeLimit,
                            labelProvider = { "n≤$it" },
                            tagPrefix = "mult_limit",
                            onSelect = onSelectMultiplicativeLimit
                        )
                        if (mult != null) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                MetricChip("M(N)", "${mult.mertensFinal}", palette.cyan, Modifier.weight(1f))
                                MetricChip("Peak |M|", "${mult.mertensMaxAbs}", palette.gold, Modifier.weight(1f))
                                MetricChip("Liouville L", "${mult.liouvilleSumFinal}", palette.violet, Modifier.weight(1f))
                            }
                            MultiLineChartCanvas(
                                series = listOf(LineSeries("Mertens M(x)", palette.cyan, mult.mertensCurve, fillUnder = true)),
                                xStartLabel = "1",
                                xEndLabel = "${mult.limitN}",
                                yTopLabel = "${mult.mertensCurve.maxOfOrNull { it.second }?.toInt() ?: 0}",
                                yBottomLabel = "${mult.mertensCurve.minOfOrNull { it.second }?.toInt() ?: 0}"
                            )
                        }
                    }
                }

                item(key = "mult_chebyshev") {
                    val mult = state.multiplicativeResult
                    AnalysisCard(
                        indexTag = "07B",
                        title = "Chebyshev Functions ψ(x) & θ(x)",
                        formula = "ψ(x) = Σ Λ(n)  |  θ(x) = Σ_{p≤x} ln(p)  |  PNT ⇔ ψ(x) ~ x",
                        insight = "Both Chebyshev functions tightly hug the diagonal y = x — equivalent to the Prime Number Theorem."
                    ) {
                        if (mult != null) {
                            val diagLine = remember(mult.limitN) { listOf(1f to 1f, mult.limitN.toFloat() to mult.limitN.toFloat()) }
                            MultiLineChartCanvas(
                                series = listOf(
                                    LineSeries("ψ(x) (von Mangoldt)", palette.gold, mult.chebyshevPsiCurve),
                                    LineSeries("θ(x) (primes only)", palette.emerald, mult.chebyshevThetaCurve),
                                    LineSeries("y = x Asymptote", palette.cyan, diagLine, dashed = true)
                                ),
                                xStartLabel = "1",
                                xEndLabel = "${mult.limitN}",
                                yTopLabel = "${mult.limitN}",
                                yBottomLabel = "0"
                            )
                        }
                    }
                }

                item(key = "mult_table") {
                    val mult = state.multiplicativeResult
                    AnalysisCard(
                        indexTag = "17",
                        title = "Arithmetic Function Table (n = 1..20)",
                        formula = "μ(n) Möbius · λ(n) Liouville · φ(n) Euler Totient · τ(n) · σ(n) · Λ(n)"
                    ) {
                        if (mult != null) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(Modifier.fillMaxWidth()) {
                                    listOf("n", "μ", "λ", "φ", "τ", "σ", "Λ(n)").forEach { h ->
                                        Text(
                                            text = h,
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = palette.gold,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                                mult.sampleRows.take(20).forEach { r ->
                                    Row(Modifier.fillMaxWidth()) {
                                        Text("${r.n}", style = MonoMetricSmall, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
                                        Text("${r.mu}", style = MonoMetricSmall, color = if (r.mu == 0) palette.rose else palette.cyan, modifier = Modifier.weight(1f))
                                        Text("${r.lambda}", style = MonoMetricSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
                                        Text("${r.phi}", style = MonoMetricSmall, color = palette.emerald, modifier = Modifier.weight(1f))
                                        Text("${r.tau}", style = MonoMetricSmall, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
                                        Text("${r.sigma}", style = MonoMetricSmall, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
                                        Text(if (r.vonMangoldt > 0.0) "%.2f".format(r.vonMangoldt) else "0", style = MonoMetricSmall, color = palette.gold, modifier = Modifier.weight(1f))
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

@Composable
private fun PntErrorRow(label: String, value: String, absErr: String, relErr: String, accent: Color) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = accent, modifier = Modifier.weight(1.2f))
        Text(value, style = MonoMetricSmall, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1.2f))
        Text(absErr, style = MonoMetricSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
        Text(relErr, style = MonoMetricSmall, color = accent, modifier = Modifier.weight(0.9f))
    }
}

@Composable
private fun ObservatoryHeroHeader(
    state: PrimeAtlasUiState,
    onSelectUpperBound: (Long) -> Unit,
    onToggleTheme: () -> Unit
) {
    val palette = LocalChartPalette.current
    var customInput by rememberSaveable { mutableStateOf("") }
    var inputError by remember { mutableStateOf<String?>(null) }

    fun applyCustomN() {
        val cleaned = customInput.replace(",", "").replace("_", "").trim()
        val parsed = cleaned.toLongOrNull()
        if (parsed == null || parsed < PrimeSieveEngine.MIN_UPPER_BOUND || parsed > PrimeSieveEngine.MAX_UPPER_BOUND) {
            inputError = "Enter 100 to 10,000,000,000 (10¹⁰)"
        } else {
            inputError = null
            onSelectUpperBound(parsed)
        }
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        color = MaterialTheme.colorScheme.surface
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(168.dp)
                    .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_prime_hero_1796398497773),
                    contentDescription = stringResource(R.string.hero_banner_cd),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color(0x66070B14), Color(0xCC070B14), Color(0xF2070B14))
                            )
                        )
                )

                IconButton(
                    onClick = onToggleTheme,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .testTag("toggle_theme_button")
                ) {
                    Icon(
                        imageVector = if (state.darkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                        contentDescription = stringResource(R.string.toggle_theme_cd),
                        tint = Color(0xFFF5B73B)
                    )
                }

                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.displaySmall,
                            color = Color(0xFFF8FAFC)
                        )
                        if (state.isComputing) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = Color(0xFFF5B73B)
                            )
                        }
                    }
                    Text(
                        text = stringResource(R.string.app_tagline),
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFCBD5E1)
                    )
                }
            }

            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HeroKpiTile(
                        label = "Exact π(N)",
                        value = if (state.dataset.count >= 10_000_000L) "%.2fM".format(state.dataset.count / 1e6) else "%,d".format(state.dataset.count),
                        accent = palette.gold,
                        modifier = Modifier.weight(1f)
                    )
                    HeroKpiTile(
                        label = "Density",
                        value = "%.2f%%".format(state.dataset.density * 100),
                        accent = palette.cyan,
                        modifier = Modifier.weight(1f)
                    )
                    HeroKpiTile(
                        label = "Max Gap",
                        value = "${state.gaps?.maxGap ?: 0}",
                        accent = palette.emerald,
                        modifier = Modifier.weight(1f)
                    )
                }

                if (state.dataset.isSegmentedMode) {
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, palette.cyan.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Exact Meissel π(N) = %,d  ·  Segmented Frontier [%,d .. %,d]"
                                .format(state.dataset.exactTotalCount, state.dataset.windowStart, state.dataset.limit),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "UPPER BOUND N (UP TO 10¹⁰ = 10,000,000,000)",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    SelectableChipStrip(
                        options = listOf(1_000L, 10_000L, 100_000L, 1_000_000L, 10_000_000L, 100_000_000L, 1_000_000_000L, 10_000_000_000L),
                        selected = state.upperBoundN,
                        labelProvider = { PrimeSieveEngine.formatCompact(it) },
                        tagPrefix = "bound_n",
                        onSelect = { inputError = null; onSelectUpperBound(it) }
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = customInput,
                            onValueChange = { txt ->
                                customInput = txt.filter { it.isDigit() || it == ',' }.take(14)
                                inputError = null
                            },
                            label = { Text("Custom N (up to 10,000,000,000)") },
                            isError = inputError != null,
                            supportingText = inputError?.let { msg -> { Text(msg) } },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(onDone = { applyCustomN() }),
                            modifier = Modifier.weight(1f).testTag("custom_bound_input")
                        )
                        FilledTonalButton(
                            onClick = { applyCustomN() },
                            modifier = Modifier.testTag("apply_custom_bound_button")
                        ) { Text("Set N") }
                    }
                }
            }
        }
    }
}
