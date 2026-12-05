package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.QueryStats
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.AnalysisCard
import com.example.ui.components.BarDatum
import com.example.ui.components.BarHistogramCanvas
import com.example.ui.components.ChapterHeader
import com.example.ui.components.GroupedBarComparisonCanvas
import com.example.ui.components.HorizontalBarMetricRow
import com.example.ui.components.LineSeries
import com.example.ui.components.MetricChip
import com.example.ui.components.MultiLineChartCanvas
import com.example.ui.theme.LocalChartPalette
import com.example.ui.viewmodel.PrimeAtlasUiState

@Composable
fun StatsScreen(
    state: PrimeAtlasUiState,
    onRunBenchmark: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalChartPalette.current
    var entropyTab by rememberSaveable { mutableIntStateOf(0) }
    var randomTab by rememberSaveable { mutableIntStateOf(0) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("stats_screen_list"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item(key = "chapter_4") {
            ChapterHeader(
                numeral = "IV",
                title = "Statistical & Probabilistic",
                subtitle = "Shannon digit entropy, Benford's law, KS, chi-squared, and DFT spectral tests",
                icon = Icons.Rounded.QueryStats
            )
        }

        // 09. Entropy of Prime Digits
        item(key = "analysis_09") {
            val entropy = state.entropy
            AnalysisCard(
                indexTag = "09",
                title = "Entropy of Prime Digits",
                formula = "H(X) = −Σ p(d) · log₂ p(d)  |  Max Uniform = log₂(10) ≈ 3.322 bits",
                insight = if (entropy != null) {
                    "All-digit entropy reaches ${"%.3f".format(entropy.allDigitsEntropy)} bits (${"%.1f%%".format(entropy.efficiencyPct)} of max), " +
                        "whereas terminal-digit entropy collapses to ${"%.3f".format(entropy.lastDigitEntropy)} bits because primes > 5 only end in {1, 3, 7, 9} (≈ log₂4 = 2.00 bits)."
                } else null
            ) {
                if (entropy != null) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MetricChip("All Digits H", "%.3f b".format(entropy.allDigitsEntropy), palette.gold, Modifier.weight(1f))
                        MetricChip("Last Digit H", "%.3f b".format(entropy.lastDigitEntropy), palette.cyan, Modifier.weight(1f))
                        MetricChip("Efficiency", "%.1f%%".format(entropy.efficiencyPct), palette.emerald, Modifier.weight(1f))
                    }

                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        val labels = listOf("All Digits", "Terminal Digit")
                        labels.forEachIndexed { idx, label ->
                            SegmentedButton(
                                selected = entropyTab == idx,
                                onClick = { entropyTab = idx },
                                shape = SegmentedButtonDefaults.itemShape(idx, labels.size),
                                modifier = Modifier.testTag("entropy_tab_$idx")
                            ) {
                                Text(label, style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }

                    val probs = if (entropyTab == 0) entropy.allDigitProbs else entropy.lastDigitProbs
                    BarHistogramCanvas(
                        bars = probs.map { (d, p) ->
                            BarDatum(
                                label = "$d",
                                value = (p * 100.0).toFloat(),
                                highlighted = if (entropyTab == 0) true else d in setOf(1, 3, 7, 9)
                            )
                        },
                        barColor = if (entropyTab == 0) palette.gold else palette.cyan,
                        referenceLineValue = if (entropyTab == 0) 10f else 25f,
                        referenceLineColor = palette.emerald
                    )
                }
            }
        }

        // 10. Benford's Law for Primes
        item(key = "analysis_10") {
            val benford = state.benford
            AnalysisCard(
                indexTag = "10",
                title = "Benford's Law for Primes",
                formula = "P(d) = log₁₀(1 + 1/d)  for leading digit d ∈ {1..9}",
                insight = benford?.interpretation
            ) {
                if (benford != null) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MetricChip("χ² Score", "%.1f".format(benford.chiSquare), palette.rose, Modifier.weight(1f))
                        MetricChip("Max Dev", "%.2f%%".format(benford.maxDeviationPct), palette.gold, Modifier.weight(1f))
                        MetricChip(
                            "Benford Fit",
                            if (benford.obeysBenford) "Close" else "Diverges",
                            if (benford.obeysBenford) palette.emerald else palette.cyan,
                            Modifier.weight(1f)
                        )
                    }

                    GroupedBarComparisonCanvas(
                        labels = benford.rows.map { "${it.digit}" },
                        seriesA = benford.rows.map { it.actualPct.toFloat() },
                        seriesB = benford.rows.map { it.benfordPct.toFloat() },
                        labelA = "Observed Primes (%)",
                        labelB = "Benford Ideal (%)",
                        colorA = palette.gold,
                        colorB = palette.cyan
                    )
                }
            }
        }

        // 11. Randomness Tests
        item(key = "analysis_11") {
            val rand = state.randomness
            AnalysisCard(
                indexTag = "11",
                title = "Statistical Randomness Tests",
                formula = "KS (Gaps vs Exp(1))  |  χ² (Digits)  |  DFT Power Spectrum",
                insight = if (rand != null) {
                    "Normalized gaps diverge from pure Poisson Exp(1) (KS D=${"%.3f".format(rand.ksStatistic)} vs 95% crit ${"%.3f".format(rand.ksCritical95)}) due to discrete even-gap parity and mod-6 clustering. " +
                        "Spectral flatness ${"%.2f".format(rand.spectralFlatness)} indicates broadband noise with subtle local periodicity."
                } else null
            ) {
                if (rand != null) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MetricChip("KS Stat D", "%.3f".format(rand.ksStatistic), palette.gold, Modifier.weight(1f))
                        MetricChip("Digit χ²", "%.1f".format(rand.digitChiSquare), palette.rose, Modifier.weight(1f))
                        MetricChip("Flatness", "%.2f".format(rand.spectralFlatness), palette.cyan, Modifier.weight(1f))
                    }

                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        val labels = listOf("KS Test", "Chi-Squared", "Spectral DFT")
                        labels.forEachIndexed { idx, label ->
                            SegmentedButton(
                                selected = randomTab == idx,
                                onClick = { randomTab = idx },
                                shape = SegmentedButtonDefaults.itemShape(idx, labels.size),
                                modifier = Modifier.testTag("random_tab_$idx")
                            ) {
                                Text(label, style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }

                    when (randomTab) {
                        0 -> {
                            val empPts = remember(rand.ksCurve) { rand.ksCurve.map { it.normalizedGap to it.empiricalCdf } }
                            val expPts = remember(rand.ksCurve) { rand.ksCurve.map { it.normalizedGap to it.exponentialCdf } }
                            MultiLineChartCanvas(
                                series = listOf(
                                    LineSeries("Empirical CDF (g/ln p)", palette.gold, empPts, fillUnder = true),
                                    LineSeries("Exp(1) Theoretical", palette.cyan, expPts, dashed = true)
                                ),
                                xStartLabel = "0.0",
                                xEndLabel = "4.5 × ln(p)",
                                yTopLabel = "1.00",
                                yBottomLabel = "0.00"
                            )
                        }
                        1 -> {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                HorizontalBarMetricRow(
                                    label = "Observed Digit χ² (df = 9)",
                                    valueText = "%.2f".format(rand.digitChiSquare),
                                    fraction = (rand.digitChiSquare / (rand.digitChiSquare + 40.0)).toFloat(),
                                    color = palette.rose,
                                    sublabel = "Critical threshold α=0.05 is 16.92; leading-digit boundary effects & parity skew decimal counts."
                                )
                                HorizontalBarMetricRow(
                                    label = "95% Critical Threshold (χ²₀.₉₅)",
                                    valueText = "%.2f".format(rand.digitChiCritical95),
                                    fraction = (rand.digitChiCritical95 / (rand.digitChiSquare + 40.0)).toFloat(),
                                    color = palette.emerald,
                                    sublabel = "Values below 16.92 would be indistinguishable from a uniform 0–9 RNG."
                                )
                            }
                        }
                        else -> {
                            val specPts = remember(rand.spectralBins) { rand.spectralBins }
                            MultiLineChartCanvas(
                                series = listOf(
                                    LineSeries("Gap DFT Power Spectrum", palette.violet, specPts, fillUnder = true)
                                ),
                                xStartLabel = "f = 0.00",
                                xEndLabel = "Nyquist 0.50 (Peak: ${"%.2f".format(rand.spectralPeakFreq)})",
                                yTopLabel = "%.1f".format(specPts.maxOfOrNull { it.second } ?: 1f),
                                yBottomLabel = "0"
                            )
                        }
                    }
                }
            }
        }

        // Chapter VI Header
        item(key = "chapter_6") {
            ChapterHeader(
                numeral = "VI",
                title = "Cognitive & Complexity",
                subtitle = "Kolmogorov DEFLATE bounds, Turing/runtime hardness, and LZ76 sequence complexity",
                icon = Icons.Rounded.Memory
            )
        }

        // 15. Kolmogorov Complexity Score
        item(key = "analysis_15") {
            val kol = state.kolmogorov
            AnalysisCard(
                indexTag = "15",
                title = "Kolmogorov Complexity Estimate",
                formula = "K(x) ≈ |DEFLATE(x)| / |x|  (Algorithmic Compressibility)",
                insight = if (kol != null) {
                    "While prime indicator bits have tiny true Kolmogorov complexity (a short sieve program), lossless DEFLATE achieves " +
                        "${"%.1f%%".format(kol.indicatorRatio * 100)} ratio (${kol.indicatorCompressedBytes}/${kol.indicatorRawBytes} B) — far higher than periodic mod-6 (${"%.1f%%".format(kol.periodicBaselineRatio * 100)}) yet below unstructured noise."
                } else null
            ) {
                if (kol != null) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        HorizontalBarMetricRow(
                            label = "Prime Indicator Bitstream",
                            valueText = "%.1f%%".format(kol.indicatorRatio * 100),
                            fraction = kol.indicatorRatio.toFloat(),
                            color = palette.gold
                        )
                        HorizontalBarMetricRow(
                            label = "Prime Gap Stream",
                            valueText = "%.1f%%".format(kol.gapStreamRatio * 100),
                            fraction = kol.gapStreamRatio.toFloat(),
                            color = palette.cyan
                        )
                        HorizontalBarMetricRow(
                            label = "Prime Decimal Digits",
                            valueText = "%.1f%%".format(kol.digitStreamRatio * 100),
                            fraction = kol.digitStreamRatio.toFloat(),
                            color = palette.violet
                        )
                        HorizontalBarMetricRow(
                            label = "Matched-Density Random Baseline",
                            valueText = "%.1f%%".format(kol.randomBaselineRatio * 100),
                            fraction = kol.randomBaselineRatio.toFloat(),
                            color = palette.rose
                        )
                        HorizontalBarMetricRow(
                            label = "Periodic (6k±1) Baseline",
                            valueText = "%.1f%%".format(kol.periodicBaselineRatio * 100),
                            fraction = kol.periodicBaselineRatio.toFloat(),
                            color = palette.emerald
                        )
                    }
                }
            }
        }

        // 16. Turing Reducibility & Computational Hardness
        item(key = "analysis_16") {
            AnalysisCard(
                indexTag = "16",
                title = "Turing Reducibility & Hardness",
                formula = "PRIMES ∈ P (AKS)  |  Live On-Device Benchmark",
                insight = "Deciding primality reduces in polynomial time to modular exponentiation (Miller–Rabin) or polynomial congruences (AKS), whereas factorization remains outside known P."
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    state.benchmarks.forEachIndexed { idx, bench ->
                        val accent = when (idx) {
                            0 -> palette.emerald
                            1 -> palette.cyan
                            2 -> palette.gold
                            else -> palette.violet
                        }
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, accent.copy(alpha = 0.25f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = bench.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Surface(
                                        color = accent.copy(alpha = 0.16f),
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text(
                                            text = bench.timeComplexity,
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = accent,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                HorizontalBarMetricRow(
                                    label = bench.classTag,
                                    valueText = "%.0f µs".format(bench.measuredMicros),
                                    fraction = bench.relativeCost,
                                    color = accent,
                                    sublabel = bench.summary
                                )
                            }
                        }
                    }

                    Button(
                        onClick = onRunBenchmark,
                        enabled = !state.isBenchmarking,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("run_benchmark_button")
                    ) {
                        if (state.isBenchmarking) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.Speed,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.size(8.dp))
                            Text(stringResource(R.string.benchmark_run))
                        }
                    }
                }
            }
        }

        // 17. Lempel–Ziv Complexity
        item(key = "analysis_17") {
            val lz = state.lempelZiv
            AnalysisCard(
                indexTag = "17",
                title = "Lempel–Ziv Complexity (LZ76)",
                formula = "C_LZ = c(n) / (n / log_α n)  over ${lz?.sampleLength ?: 1200} symbols",
                insight = if (lz != null) {
                    "Prime decimal digits score C_LZ = ${"%.2f".format(lz.primeDigitsNormalized)} (${lz.primeDigitsCount} unique phrases), " +
                        "nearly matching uniform random digits (${"%.2f".format(lz.randomNormalized)}), while prime gaps exhibit richer repetition (${"%.2f".format(lz.primeGapsNormalized)})."
                } else null
            ) {
                if (lz != null) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        HorizontalBarMetricRow(
                            label = "Prime Decimal Digits (${lz.primeDigitsCount} phrases)",
                            valueText = "%.3f".format(lz.primeDigitsNormalized),
                            fraction = (lz.primeDigitsNormalized / 1.2).toFloat(),
                            color = palette.gold
                        )
                        HorizontalBarMetricRow(
                            label = "Prime Gap Symbols (${lz.primeGapsCount} phrases)",
                            valueText = "%.3f".format(lz.primeGapsNormalized),
                            fraction = (lz.primeGapsNormalized / 1.2).toFloat(),
                            color = palette.cyan
                        )
                        HorizontalBarMetricRow(
                            label = "Random Digit Sequence",
                            valueText = "%.3f".format(lz.randomNormalized),
                            fraction = (lz.randomNormalized / 1.2).toFloat(),
                            color = palette.rose
                        )
                        HorizontalBarMetricRow(
                            label = "Periodic Sequence (mod 6)",
                            valueText = "%.3f".format(lz.periodicNormalized),
                            fraction = (lz.periodicNormalized / 1.2).toFloat(),
                            color = palette.emerald
                        )
                    }
                }
            }
        }

        item { Spacer(Modifier.height(12.dp)) }
    }
}
