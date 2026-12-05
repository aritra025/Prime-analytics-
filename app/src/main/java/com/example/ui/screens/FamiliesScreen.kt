package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Functions
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.math.PrimeSieveEngine
import com.example.ui.components.AnalysisCard
import com.example.ui.components.BarDatum
import com.example.ui.components.BarHistogramCanvas
import com.example.ui.components.ChapterHeader
import com.example.ui.components.LineSeries
import com.example.ui.components.MetricChip
import com.example.ui.components.MultiLineChartCanvas
import com.example.ui.components.SelectableChipStrip
import com.example.ui.theme.LocalChartPalette
import com.example.ui.theme.MonoMetricSmall
import com.example.ui.viewmodel.PrimeAtlasUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FamiliesScreen(
    state: PrimeAtlasUiState,
    onToggleAllowedDigit: (Int) -> Unit,
    onSelectDigitPreset: (Set<Int>) -> Unit,
    onSelectBase: (Int) -> Unit,
    onSelectHammingWeight: (Int?) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalChartPalette.current
    var digitFeatureTab by rememberSaveable { mutableIntStateOf(0) }
    val compactN = PrimeSieveEngine.formatCompact(state.upperBoundN)

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("families_screen_list"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item(key = "chapter_5") {
            ChapterHeader(
                numeral = "V",
                title = "Exploratory & Comparative",
                subtitle = "Prime constellations, Sophie Germain vs. Safe overlap, and digit signatures",
                icon = Icons.Rounded.AutoAwesome
            )
        }

        // 12. Twin, Cousin, Sexy Prime Density
        item(key = "analysis_12") {
            val constel = state.constellations
            AnalysisCard(
                indexTag = "12",
                title = "Twin, Cousin & Sexy Prime Density",
                formula = "(p, p+2) Twin  |  (p, p+4) Cousin  |  (p, p+6) Sexy",
                insight = if (constel != null) {
                    "Hardy–Littlewood predicts Sexy pairs occur roughly twice as often as Twin or Cousin pairs because 6 is divisible by both 2 and 3. " +
                        "Observed ratio Sexy/Twin = ${"%.2f".format(if (constel.twinCount > 0) constel.sexyCount.toDouble() / constel.twinCount else 0.0)}×."
                } else null
            ) {
                if (constel != null) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MetricChip("Twin (+2)", "${constel.twinCount} (${"%.1f%%".format(constel.twinSharePct)})", palette.gold, Modifier.weight(1f))
                        MetricChip("Cousin (+4)", "${constel.cousinCount} (${"%.1f%%".format(constel.cousinSharePct)})", palette.cyan, Modifier.weight(1f))
                        MetricChip("Sexy (+6)", "${constel.sexyCount} (${"%.1f%%".format(constel.sexySharePct)})", palette.emerald, Modifier.weight(1f))
                    }

                    val twinPts = remember(constel.decayCurve) { constel.decayCurve.map { it.x to it.twinDensity * 100f } }
                    val cousinPts = remember(constel.decayCurve) { constel.decayCurve.map { it.x to it.cousinDensity * 100f } }
                    val sexyPts = remember(constel.decayCurve) { constel.decayCurve.map { it.x to it.sexyDensity * 100f } }
                    MultiLineChartCanvas(
                        series = listOf(
                            LineSeries("Sexy (+6) %", palette.emerald, sexyPts, fillUnder = true),
                            LineSeries("Twin (+2) %", palette.gold, twinPts),
                            LineSeries("Cousin (+4) %", palette.cyan, cousinPts, dashed = true)
                        ),
                        xStartLabel = if (state.dataset.isSegmentedMode) "10³ (log scale)" else "p = 2",
                        xEndLabel = "p ≤ $compactN",
                        yTopLabel = "%.0f%%".format(sexyPts.maxOfOrNull { it.second } ?: 50f),
                        yBottomLabel = "0%"
                    )
                }
            }
        }

        // 13. Sophie Germain vs Safe Primes
        item(key = "analysis_13") {
            val ss = state.sophieSafe
            AnalysisCard(
                indexTag = "13",
                title = "Sophie Germain vs. Safe Primes",
                formula = "Sophie: 2p+1 prime  |  Safe: (q−1)/2 prime",
                insight = if (ss != null) {
                    "${ss.overlapCount} primes in active window ≤ $compactN belong to BOTH sets (Cunningham chains of length ≥ 3, e.g., ${ss.overlapSamples.take(6).joinToString(", ").ifEmpty { "rare at high N" }})."
                } else null
            ) {
                if (ss != null) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MetricChip("Sophie", "${ss.sophieCount}", palette.gold, Modifier.weight(1f))
                        MetricChip("Safe", "${ss.safeCount}", palette.cyan, Modifier.weight(1f))
                        MetricChip("Overlap", "${ss.overlapCount}", palette.violet, Modifier.weight(1f))
                    }

                    val sophiePts = remember(ss.decayCurve) { ss.decayCurve.map { it.x to it.sophieDensity * 100f } }
                    val safePts = remember(ss.decayCurve) { ss.decayCurve.map { it.x to it.safeDensity * 100f } }
                    MultiLineChartCanvas(
                        series = listOf(
                            LineSeries("Sophie Germain %", palette.gold, sophiePts, fillUnder = true),
                            LineSeries("Safe Primes %", palette.cyan, safePts, dashed = true)
                        ),
                        xStartLabel = if (state.dataset.isSegmentedMode) "10³ (log scale)" else "p = 2",
                        xEndLabel = "p ≤ $compactN",
                        yTopLabel = "%.0f%%".format(sophiePts.maxOfOrNull { it.second } ?: 40f),
                        yBottomLabel = "0%"
                    )

                    PrimePillStrip(
                        title = "Cunningham Overlap (Both Sophie & Safe)",
                        items = ss.overlapSamples.map { it.toString() },
                        accent = palette.violet
                    )
                }
            }
        }

        // 14. Digit Feature Analysis
        item(key = "analysis_14") {
            val df = state.digitFeatures
            AnalysisCard(
                indexTag = "14",
                title = "Digit Feature Analysis",
                formula = "Digit Sums s(p), Digit Frequencies & Base-10 Palindromes",
                insight = if (df != null) {
                    "Mean digit sum is ${"%.2f".format(df.meanDigitSum)}; most frequent digit is '${df.mostCommonDigit}'. " +
                        "Found ${df.palindromicPrimes.size} palindromic primes ≤ $compactN (all even-length palindromes > 11 are divisible by 11!)."
                } else null
            ) {
                if (df != null) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MetricChip("Mean Sum", "%.2f".format(df.meanDigitSum), palette.gold, Modifier.weight(1f))
                        MetricChip("Top Digit", "${df.mostCommonDigit}", palette.cyan, Modifier.weight(1f))
                        MetricChip("Palindromes", "${df.palindromicPrimes.size}", palette.emerald, Modifier.weight(1f))
                    }

                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        val labels = listOf("Digit Sums", "Digit Freq")
                        labels.forEachIndexed { idx, label ->
                            SegmentedButton(
                                selected = digitFeatureTab == idx,
                                onClick = { digitFeatureTab = idx },
                                shape = SegmentedButtonDefaults.itemShape(idx, labels.size),
                                modifier = Modifier.testTag("digit_feat_tab_$idx")
                            ) {
                                Text(label, style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }

                    if (digitFeatureTab == 0) {
                        BarHistogramCanvas(
                            bars = df.digitSumHistogram.take(24).map { (sum, cnt) ->
                                BarDatum(label = "$sum", value = cnt.toFloat(), highlighted = sum % 3 != 0)
                            },
                            barColor = palette.gold,
                            mutedColor = palette.rose.copy(alpha = 0.7f)
                        )
                        Text(
                            text = "Note: multiples of 3 (except p = 3) are absent because 3 | s(p) ⇒ 3 | p.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        BarHistogramCanvas(
                            bars = df.digitFrequency.map { (d, cnt) ->
                                BarDatum(label = "$d", value = cnt.toFloat(), highlighted = d in setOf(1, 3, 7, 9))
                            },
                            barColor = palette.cyan,
                            mutedColor = palette.violet.copy(alpha = 0.65f)
                        )
                    }

                    PrimePillStrip(
                        title = "Palindromic Primes Sample",
                        items = df.palindromicPrimes.take(24).map { it.toString() },
                        accent = palette.emerald
                    )
                }
            }
        }

        // Chapter VII Header
        item(key = "chapter_7") {
            ChapterHeader(
                numeral = "VII",
                title = "Sequence & Generation",
                subtitle = "Super-prime growth convexity, digit-constrained sieves, and multi-base properties",
                icon = Icons.Rounded.Functions
            )
        }

        // 18. Prime-Indexed Prime Growth Rate (Super-Primes)
        item(key = "analysis_18") {
            val sp = state.superPrimes
            AnalysisCard(
                indexTag = "18",
                title = "Prime-Indexed Prime Growth Rate",
                formula = "aₙ = p_{pₙ}  |  Asymptotic: aₙ ~ n · (ln n)²",
                insight = if (sp != null) {
                    "Discrete second differences Δ²aₙ ≥ 0 hold for ${"%.1f%%".format(sp.convexityPositivePct)} of intervals, confirming mild super-linear convexity above n·(ln n)²."
                } else null
            ) {
                if (sp != null) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MetricChip("Count", "${sp.count}", palette.gold, Modifier.weight(1f))
                        MetricChip("Convexity Δ²≥0", "%.1f%%".format(sp.convexityPositivePct), palette.emerald, Modifier.weight(1f))
                        MetricChip("Largest", "%,d".format(sp.largestSuperPrime), palette.cyan, Modifier.weight(1f))
                    }

                    val actualPts = remember(sp.points) { sp.points.map { it.n.toFloat() to it.value.toFloat() } }
                    val asymPts = remember(sp.points) { sp.points.map { it.n.toFloat() to it.asymptoticApprox } }
                    MultiLineChartCanvas(
                        series = listOf(
                            LineSeries("Super-Prime p(pₙ)", palette.gold, actualPts, fillUnder = true),
                            LineSeries("n · (ln n)² Ref", palette.cyan, asymPts, dashed = true)
                        ),
                        xStartLabel = "n = 1",
                        xEndLabel = "n = ${sp.count}",
                        yTopLabel = "%,d".format(sp.largestSuperPrime),
                        yBottomLabel = "0"
                    )

                    PrimePillStrip(
                        title = "First Super-Primes (3, 5, 11, 17, 31, …)",
                        items = sp.sampleList.map { it.toString() },
                        accent = palette.gold
                    )
                }
            }
        }

        // 19. Digit-Constrained Primes
        item(key = "analysis_19") {
            val dc = state.digitConstrained
            AnalysisCard(
                indexTag = "19",
                title = "Digit-Constrained Primes",
                formula = "Primes formed exclusively from allowed digit set D ⊆ {0..9}",
                insight = if (dc != null) {
                    "Maynard (2019) proved infinitely many primes omit any single digit. With D = {${dc.allowedDigits.sorted().joinToString(",")}}, " +
                        "${dc.count} primes match (${"%.2f%%".format(dc.shareOfPrimesPct)} of π(N))."
                } else null
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val presets = listOf(
                        "1,3,7,9" to setOf(1, 3, 7, 9),
                        "Prime Digits" to setOf(2, 3, 5, 7),
                        "1 & 7" to setOf(1, 7),
                        "No 0/5" to setOf(1, 2, 3, 4, 6, 7, 8, 9)
                    )
                    presets.forEach { (label, set) ->
                        FilterChip(
                            selected = state.allowedDigits == set,
                            onClick = { onSelectDigitPreset(set) },
                            label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                            modifier = Modifier.testTag("digit_preset_$label")
                        )
                    }
                }

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    (0..9).forEach { digit ->
                        val active = digit in state.allowedDigits
                        FilterChip(
                            selected = active,
                            onClick = { onToggleAllowedDigit(digit) },
                            label = { Text("$digit", style = MonoMetricSmall) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.primary
                            ),
                            modifier = Modifier.testTag("digit_toggle_$digit")
                        )
                    }
                }

                if (dc != null) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MetricChip("Matches", "${dc.count}", palette.gold, Modifier.weight(1f))
                        MetricChip("Share", "%.2f%%".format(dc.shareOfPrimesPct), palette.cyan, Modifier.weight(1f))
                        MetricChip("Largest", dc.largestMatch?.toString() ?: "—", palette.emerald, Modifier.weight(1f))
                    }
                    PrimePillStrip(
                        title = "Matching Primes",
                        items = dc.samples.map { it.toString() },
                        accent = palette.cyan
                    )
                }
            }
        }

        // 20. Base-Dependent Prime Properties
        item(key = "analysis_20") {
            val bp = state.baseProperties
            AnalysisCard(
                indexTag = "20",
                title = "Base-Dependent Prime Properties",
                formula = "Palindromes in Base 2 / 8 / 10 / 16  &  Binary Hamming Weight w(p)",
                insight = if (bp != null) {
                    "Dual Base-2 & Base-10 palindromic primes ≤ $compactN: ${bp.dualBase2And10.joinToString(", ").ifEmpty { "None" }}. " +
                        "Binary Hamming weights follow a binomial bell curve centered near ½ log₂(N)."
                } else null
            ) {
                if (bp != null) {
                    SelectableChipStrip(
                        options = listOf(2, 8, 10, 16),
                        selected = state.selectedBase,
                        labelProvider = { "Base $it" },
                        tagPrefix = "pal_base",
                        onSelect = onSelectBase
                    )

                    val palList = when (state.selectedBase) {
                        2 -> bp.base2Palindromes
                        8 -> bp.base8Palindromes
                        10 -> bp.base10Palindromes
                        else -> bp.base16Palindromes
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MetricChip("Base-${state.selectedBase} Pals", "${palList.size}", palette.gold, Modifier.weight(1f))
                        MetricChip("Dual (2 & 10)", "${bp.dualBase2And10.size}", palette.violet, Modifier.weight(1f))
                    }

                    PrimePillStrip(
                        title = "Base-${state.selectedBase} Palindromic Primes (dec → base-${state.selectedBase})",
                        items = palList.take(20).map { p -> "$p (${p.toString(state.selectedBase).uppercase()})" },
                        accent = palette.gold
                    )

                    Text(
                        text = "Binary Hamming Weight Distribution (popcount of 1-bits)",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    BarHistogramCanvas(
                        bars = bp.hammingHistogram.map { (hw, cnt) ->
                            BarDatum(
                                label = "w=$hw",
                                value = cnt.toFloat(),
                                highlighted = state.selectedHammingWeight == null || state.selectedHammingWeight == hw
                            )
                        },
                        barColor = palette.cyan
                    )

                    val weights = listOf<Int?>(null) + bp.hammingHistogram.map { it.first }
                    SelectableChipStrip(
                        options = weights,
                        selected = state.selectedHammingWeight,
                        labelProvider = { w -> if (w == null) "All w" else "w=$w" },
                        tagPrefix = "hamming_w",
                        onSelect = onSelectHammingWeight
                    )

                    val hwMatches = remember(state.dataset, state.selectedHammingWeight) {
                        val target = state.selectedHammingWeight
                        if (target == null) emptyList()
                        else state.dataset.primes.filter { java.lang.Long.bitCount(it) == target }.take(18)
                    }
                    if (state.selectedHammingWeight != null) {
                        PrimePillStrip(
                            title = "Primes with Hamming Weight ${state.selectedHammingWeight}",
                            items = hwMatches.map { "$it (0b${it.toString(2)})" },
                            accent = palette.emerald
                        )
                    }
                }
            }
        }

        item { Spacer(Modifier.height(12.dp)) }
    }
}

@Composable
private fun PrimePillStrip(
    title: String,
    items: List<String>,
    accent: Color
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        if (items.isEmpty()) {
            Text(
                text = "No primes match the current selection.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items.forEach { item ->
                    Surface(
                        color = accent.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f))
                    ) {
                        Text(
                            text = item,
                            style = MonoMetricSmall,
                            color = accent,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                        )
                    }
                }
            }
        }
    }
}
