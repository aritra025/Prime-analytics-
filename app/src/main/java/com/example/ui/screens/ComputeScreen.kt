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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.ui.components.AnalysisCard
import com.example.ui.components.ChapterHeader
import com.example.ui.components.HorizontalBarMetricRow
import com.example.ui.components.LineSeries
import com.example.ui.components.MetricChip
import com.example.ui.components.MultiLineChartCanvas
import com.example.ui.components.SaveExperimentActionRow
import com.example.ui.components.SelectableChipStrip
import com.example.ui.theme.LocalChartPalette
import com.example.ui.theme.MonoMetricSmall
import com.example.ui.viewmodel.PrimeAtlasUiState

@Composable
fun ComputeScreen(
    state: PrimeAtlasUiState,
    onSetGoldbachTarget: (Int) -> Unit,
    onSetConstellationOffsets: (List<Int>) -> Unit,
    onRunFactorization: (Long) -> Unit,
    onRunSieveBenchmarks: (Int) -> Unit,
    onRunPrimalityBenchmark: () -> Unit,
    onToggleAllowedDigit: (Int) -> Unit,
    onSelectDigitPreset: (Set<Int>) -> Unit,
    onSelectBase: (Int) -> Unit,
    onSelectHammingWeight: (Int?) -> Unit,
    onSaveNotebook: (module: String, title: String, params: String, formula: String, result: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalChartPalette.current
    var subModule by rememberSaveable { mutableIntStateOf(0) }
    var goldbachInput by rememberSaveable { mutableStateOf("") }
    var factorInput by rememberSaveable { mutableStateOf("") }
    var customTupleInput by rememberSaveable { mutableStateOf("") }

    Column(modifier = modifier.fillMaxSize()) {
        SelectableChipStrip(
            options = listOf(0, 1, 2, 3, 4),
            selected = subModule,
            labelProvider = {
                when (it) {
                    0 -> "Goldbach & Tuples"
                    1 -> "Factoring & Sieves"
                    2 -> "Pseudoprimes"
                    3 -> "Stats & Complexity"
                    else -> "Families & Base"
                }
            },
            tagPrefix = "compute_submod",
            onSelect = { subModule = it },
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )

        when (subModule) {
            0 -> LazyColumn(
                modifier = Modifier.fillMaxSize().testTag("compute_goldbach_list"),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item(key = "gb_header") {
                    ChapterHeader(
                        numeral = "CMP · I",
                        title = "Goldbach & Prime Constellations",
                        subtitle = "Additive prime partitions, Goldbach Comet, k-tuples & Hardy–Littlewood singular series",
                        icon = Icons.Rounded.AutoAwesome
                    )
                }

                // Feature #4: Goldbach Conjecture & Additive Representation Lab
                item(key = "goldbach_card") {
                    val gb = state.goldbachResult
                    fun applyGoldbach() {
                        val v = goldbachInput.filter { it.isDigit() }.toIntOrNull() ?: return
                        onSetGoldbachTarget(v)
                    }
                    AnalysisCard(
                        indexTag = "04",
                        title = "Goldbach Conjecture & Comet Lab",
                        formula = "2n = p + q  |  G(2n) vs. Hardy–Littlewood C₂ · 2n / (ln 2n)²",
                        insight = if (gb != null) {
                            "Across 2n ≤ 2,000, peak partitions G(${gb.maxRecordEven}) = ${gb.maxRecordCount} (multiples of 6 spike!) and min G(${gb.minRecordEven}) = ${gb.minRecordCount}."
                        } else null
                    ) {
                        SelectableChipStrip(
                            options = listOf(28, 100, 210, 1000, 2026),
                            selected = state.goldbachTarget,
                            labelProvider = { "2n=$it" },
                            tagPrefix = "gb_preset",
                            onSelect = onSetGoldbachTarget
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = goldbachInput,
                                onValueChange = { goldbachInput = it.filter { ch -> ch.isDigit() }.take(6) },
                                label = { Text("Custom even 2n (4..100,000)") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
                                keyboardActions = KeyboardActions(onDone = { applyGoldbach() }),
                                modifier = Modifier.weight(1f).testTag("goldbach_input")
                            )
                            FilledTonalButton(
                                onClick = { applyGoldbach() },
                                modifier = Modifier.testTag("goldbach_compute_btn")
                            ) { Text("Split") }
                        }

                        if (gb != null) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                MetricChip("Target 2n", "${gb.targetEven}", palette.gold, Modifier.weight(1f))
                                MetricChip("G(2n) Pairs", "${gb.pairCount}", palette.emerald, Modifier.weight(1f))
                                MetricChip("Peak ≤ 2k", "${gb.maxRecordCount} @ ${gb.maxRecordEven}", palette.cyan, Modifier.weight(1.2f))
                            }

                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = gb.pairs.take(18).joinToString("  ·  ") { (p, q) -> "$p+$q" } +
                                        if (gb.pairCount > 18) "  … (+${gb.pairCount - 18} more)" else "",
                                    style = MonoMetricSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }

                            MultiLineChartCanvas(
                                series = listOf(
                                    LineSeries("Goldbach Comet G(2n)", palette.gold, gb.cometPoints, fillUnder = true),
                                    LineSeries("HL Smooth Baseline", palette.cyan, gb.heuristicCurve, dashed = true)
                                ),
                                xStartLabel = "2n = 4",
                                xEndLabel = "2n = 2,000",
                                yTopLabel = "${gb.maxRecordCount}",
                                yBottomLabel = "0"
                            )

                            SaveExperimentActionRow(
                                tag = "save_goldbach_notebook",
                                onSave = {
                                    onSaveNotebook(
                                        "Goldbach Lab",
                                        "Goldbach Partitions for 2n = ${gb.targetEven}",
                                        "2n = ${gb.targetEven}",
                                        "G(2n) = #{(p,q) : p + q = 2n, p ≤ q}",
                                        "Found ${gb.pairCount} prime pairs; first pair ${gb.pairs.firstOrNull()?.let { "${it.first}+${it.second}" } ?: "—"}"
                                    )
                                }
                            )
                        }
                    }
                }

                // Feature #5: Prime Constellation & Hardy-Littlewood Lab
                item(key = "constellation_card") {
                    val cp = state.constellationPattern
                    val presets = listOf(
                        listOf(0, 2) to "Twin (0,2)",
                        listOf(0, 2, 6) to "Triplet (0,2,6)",
                        listOf(0, 4, 6) to "Triplet (0,4,6)",
                        listOf(0, 2, 6, 8) to "Quad (0,2,6,8)",
                        listOf(0, 4, 6, 10, 12, 16) to "Sextuplet",
                        listOf(0, 2, 4) to "Inadmissible (0,2,4)"
                    )
                    fun applyCustomTuple() {
                        val parsed = customTupleInput.split(",", " ").mapNotNull { it.trim().toIntOrNull() }.filter { it in 0..100 }
                        if (parsed.size >= 2) onSetConstellationOffsets(parsed)
                    }
                    AnalysisCard(
                        indexTag = "05",
                        title = "Prime Constellations & Hardy–Littlewood",
                        formula = "π_ℋ(x) ~ 𝔖(ℋ) · x / (ln x)^k  |  Admissibility: ν_p(ℋ) < p ∀p",
                        insight = if (cp != null) {
                            if (cp.isAdmissible) {
                                "Admissible ${cp.offsets.size}-tuple ℋ = (${cp.offsets.joinToString(",")}): singular series 𝔖(ℋ) ≈ ${"%.3f".format(cp.singularSeries)}. " +
                                    "Active window has ${cp.tripletCount} triplets and ${cp.quadrupletCount} quadruplets."
                            } else {
                                "INADMISSIBLE! Offsets (${cp.offsets.joinToString(",")}) cover ALL residue classes mod p = ${cp.blockingPrime}, forcing 𝔖(ℋ) = 0 (at most 1 trivial occurrence!)."
                            }
                        } else null
                    ) {
                        SelectableChipStrip(
                            options = presets,
                            selected = presets.firstOrNull { it.first == state.constellationOffsets } ?: presets.first(),
                            labelProvider = { it.second },
                            tagPrefix = "tuple_preset",
                            onSelect = { onSetConstellationOffsets(it.first) }
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = customTupleInput,
                                onValueChange = { customTupleInput = it.filter { ch -> ch.isDigit() || ch == ',' || ch == ' ' }.take(24) },
                                label = { Text("Custom offsets (e.g. 0,2,6,8)") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                                keyboardActions = KeyboardActions(onDone = { applyCustomTuple() }),
                                modifier = Modifier.weight(1f).testTag("custom_tuple_input")
                            )
                            FilledTonalButton(
                                onClick = { applyCustomTuple() },
                                modifier = Modifier.testTag("apply_tuple_btn")
                            ) { Text("Test") }
                        }

                        if (cp != null) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                MetricChip("Admissible", if (cp.isAdmissible) "YES" else "NO (p=${cp.blockingPrime})", if (cp.isAdmissible) palette.emerald else palette.rose, Modifier.weight(1f))
                                MetricChip("𝔖(ℋ)", "%.3f".format(cp.singularSeries), palette.cyan, Modifier.weight(1f))
                                MetricChip("Obs / HL", "${cp.observedCount} / ${"%.1f".format(cp.hlEstimate)}", palette.gold, Modifier.weight(1.2f))
                            }
                            if (cp.samples.isNotEmpty()) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                        Text("DISCOVERED CONSTELLATIONS", style = MaterialTheme.typography.labelSmall, color = palette.gold)
                                        cp.samples.take(6).forEach { tuple ->
                                            Text("(${tuple.joinToString(", ")})", style = MonoMetricSmall, color = MaterialTheme.colorScheme.onSurface)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                item { Spacer(Modifier.height(12.dp)) }
            }

            1 -> LazyColumn(
                modifier = Modifier.fillMaxSize().testTag("compute_factoring_list"),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item(key = "fact_header") {
                    ChapterHeader(
                        numeral = "CMP · II",
                        title = "Factorization, Sieves & Primality Lab",
                        subtitle = "Pollard's Rho, Pollard p−1, Fermat/QS, Wheel-30, Atkin, Sundaram & ECPP",
                        icon = Icons.Rounded.Bolt
                    )
                }

                // Feature #14: Prime Factorization Lab
                item(key = "factorization_card") {
                    val presets = listOf(
                        1_040_399L to "1,040,399 (1013×1027)",
                        10_000_019L * 1009L to "10.09B semiprime",
                        595_907L * 596_047L to "Close Fermat",
                        720_720L * 1009L to "Smooth p−1"
                    )
                    fun applyFactor() {
                        val v = factorInput.filter { it.isDigit() }.toLongOrNull() ?: return
                        onRunFactorization(v)
                    }
                    AnalysisCard(
                        indexTag = "14",
                        title = "Prime Factorization Laboratory",
                        formula = "Trial Division  ·  Pollard's Rho  ·  Pollard p − 1  ·  Fermat / QS Congruence",
                        insight = "Compare how structural properties (close factors for Fermat vs. smooth p−1 vs. general Pollard Rho) shift runtime by orders of magnitude."
                    ) {
                        SelectableChipStrip(
                            options = presets,
                            selected = presets.firstOrNull { it.first == state.factorTargetN } ?: presets.first(),
                            labelProvider = { it.second },
                            tagPrefix = "factor_preset",
                            onSelect = { onRunFactorization(it.first) }
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = factorInput,
                                onValueChange = { factorInput = it.filter { ch -> ch.isDigit() }.take(12) },
                                label = { Text("Custom n (4..10¹²)") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
                                keyboardActions = KeyboardActions(onDone = { applyFactor() }),
                                modifier = Modifier.weight(1f).testTag("factor_input")
                            )
                            FilledTonalButton(
                                onClick = { applyFactor() },
                                enabled = !state.isFactoring,
                                modifier = Modifier.testTag("factor_run_btn")
                            ) { Text("Factor") }
                        }

                        val firstFactors = state.factorizationResults.firstOrNull()?.factors
                        if (firstFactors != null) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                                border = BorderStroke(1.dp, palette.gold.copy(alpha = 0.4f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "%,d  =  %s".format(state.factorTargetN, firstFactors.joinToString(" × ")),
                                    style = MonoMetricSmall.copy(fontWeight = FontWeight.Bold),
                                    color = palette.gold,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }

                        val maxUs = state.factorizationResults.maxOfOrNull { it.micros }?.coerceAtLeast(1.0) ?: 1.0
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            state.factorizationResults.forEachIndexed { idx, row ->
                                val c = when (idx) {
                                    0 -> palette.rose
                                    1 -> palette.emerald
                                    2 -> palette.cyan
                                    else -> palette.violet
                                }
                                HorizontalBarMetricRow(
                                    label = "${row.methodName}  [${row.complexity}]",
                                    valueText = "%.1f µs".format(row.micros),
                                    fraction = (row.micros / maxUs).toFloat().coerceIn(0.05f, 1f),
                                    color = c,
                                    sublabel = row.note
                                )
                            }
                        }
                    }
                }

                // Feature #15: Sieve Algorithm Benchmark
                item(key = "sieve_bench_card") {
                    AnalysisCard(
                        indexTag = "15",
                        title = "Sieve Algorithm Benchmark",
                        formula = "Eratosthenes  ·  Wheel-30  ·  Sundaram  ·  Atkin (Quadratic Forms)",
                        insight = "All four sieves independently count the exact same π(N) while revealing trade-offs between asymptotic complexity and CPU cache locality."
                    ) {
                        SelectableChipStrip(
                            options = listOf(10_000, 25_000, 50_000, 100_000),
                            selected = state.sieveBenchLimit,
                            labelProvider = { "N=${it / 1000}k" },
                            tagPrefix = "sieve_lim",
                            onSelect = onRunSieveBenchmarks
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            state.sieveBenchmarks.forEachIndexed { idx, row ->
                                val c = when (idx) {
                                    0 -> palette.gold
                                    1 -> palette.emerald
                                    2 -> palette.cyan
                                    else -> palette.violet
                                }
                                HorizontalBarMetricRow(
                                    label = "${row.name}  [${row.complexity}]",
                                    valueText = "%.0f µs (π=%,d)".format(row.micros, row.primesFound),
                                    fraction = row.relativeCost.coerceIn(0.06f, 1f),
                                    color = c,
                                    sublabel = row.summary
                                )
                            }
                        }
                        Button(
                            onClick = { onRunSieveBenchmarks(state.sieveBenchLimit) },
                            enabled = !state.isSieveBenchmarking,
                            modifier = Modifier.fillMaxWidth().testTag("rerun_sieve_bench_btn")
                        ) {
                            if (state.isSieveBenchmarking) {
                                CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
                            } else {
                                Icon(Icons.Rounded.Memory, contentDescription = null, modifier = Modifier.size(18.dp))
                            }
                            Spacer(Modifier.size(8.dp))
                            Text("Re-run Live Sieve Benchmark")
                        }
                    }
                }

                // Feature #13: Primality Testing Benchmark (incl. ECPP)
                item(key = "primality_bench_card") {
                    AnalysisCard(
                        indexTag = "13",
                        title = "Primality Testing Benchmark (incl. ECPP & AKS)",
                        formula = "Sieve · Miller–Rabin · ECPP · Trial Division · AKS",
                        insight = "Miller–Rabin is deterministic for all 64-bit integers; ECPP generates succinct elliptic-curve primality certificates; AKS proves PRIMES ∈ P."
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            state.benchmarks.forEachIndexed { idx, b ->
                                val c = when (idx) {
                                    0 -> palette.emerald
                                    1 -> palette.cyan
                                    2 -> palette.gold
                                    3 -> palette.rose
                                    else -> palette.violet
                                }
                                HorizontalBarMetricRow(
                                    label = "${b.name}  [${b.timeComplexity}]",
                                    valueText = "%.0f µs".format(b.measuredMicros),
                                    fraction = b.relativeCost,
                                    color = c,
                                    sublabel = "${b.classTag} — ${b.summary}"
                                )
                            }
                        }
                        FilledTonalButton(
                            onClick = onRunPrimalityBenchmark,
                            enabled = !state.isBenchmarking,
                            modifier = Modifier.fillMaxWidth().testTag("compute_primality_bench_btn")
                        ) {
                            Text(if (state.isBenchmarking) "Benchmarking…" else "Re-run Primality Benchmark")
                        }
                    }
                }
                item { Spacer(Modifier.height(12.dp)) }
            }

            2 -> LazyColumn(
                modifier = Modifier.fillMaxSize().testTag("compute_pseudoprime_list"),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item(key = "pseudo_header") {
                    ChapterHeader(
                        numeral = "CMP · III",
                        title = "Pseudoprimes, Wieferich & Wilson",
                        subtitle = "Carmichael numbers (Korselt), Fermat/Strong pseudoprimes & ultra-rare congruences",
                        icon = Icons.Rounded.Security
                    )
                }

                // Feature #19: Carmichael & Pseudoprimes
                item(key = "carmichael_card") {
                    val ps = state.pseudoprimeLab
                    AnalysisCard(
                        indexTag = "19",
                        title = "Carmichael Numbers & Pseudoprimes (n ≤ 15,000)",
                        formula = "a^(n−1) ≡ 1 (mod n) for composite n  |  Korselt: n square-free & (p−1)|(n−1)",
                        insight = "Carmichael numbers (561 = 3·11·17, 1729 = 7·13·19) fool Fermat's test for EVERY coprime base, motivating Miller–Rabin strong witnesses."
                    ) {
                        if (ps != null) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                MetricChip("Carmichael", "${ps.carmichaelNumbers.size}", palette.rose, Modifier.weight(1f))
                                MetricChip("Fermat Base-2", "${ps.fermatBase2Pseudoprimes.size}+", palette.gold, Modifier.weight(1f))
                                MetricChip("Strong Base-2", "${ps.strongBase2Pseudoprimes.size}", palette.cyan, Modifier.weight(1f))
                            }
                            Text("Carmichael numbers: ${ps.carmichaelNumbers.joinToString(", ")}", style = MonoMetricSmall, color = palette.rose)
                            Text("Fermat base-2 pseudoprimes: ${ps.fermatBase2Pseudoprimes.joinToString(", ")}", style = MonoMetricSmall, color = MaterialTheme.colorScheme.onSurface)
                            Text("Strong base-2 pseudoprimes: ${ps.strongBase2Pseudoprimes.joinToString(", ")}", style = MonoMetricSmall, color = palette.cyan)
                        }
                    }
                }

                // Feature #20: Wieferich & Wilson Primes
                item(key = "wieferich_card") {
                    val ps = state.pseudoprimeLab
                    AnalysisCard(
                        indexTag = "20",
                        title = "Wieferich & Wilson Special Congruence Primes",
                        formula = "Wieferich: 2^(p−1) ≡ 1 (mod p²)  |  Wilson: (p−1)! ≡ −1 (mod p²)",
                        insight = "Only TWO Wieferich primes (1093, 3511) are known below 6.7×10¹⁵, and only THREE Wilson primes (5, 13, 563) below 2×10¹³ — all verified live here!"
                    ) {
                        if (ps != null) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                MetricChip("Wieferich (≤4k)", ps.wieferichPrimes.joinToString(", "), palette.gold, Modifier.weight(1f))
                                MetricChip("Wilson (≤600)", ps.wilsonPrimes.joinToString(", "), palette.emerald, Modifier.weight(1f))
                            }
                        }
                    }
                }
                item { Spacer(Modifier.height(12.dp)) }
            }

            3 -> StatsScreen(
                state = state,
                onRunBenchmark = onRunPrimalityBenchmark,
                modifier = Modifier.fillMaxSize()
            )

            else -> FamiliesScreen(
                state = state,
                onToggleAllowedDigit = onToggleAllowedDigit,
                onSelectDigitPreset = onSelectDigitPreset,
                onSelectBase = onSelectBase,
                onSelectHammingWeight = onSelectHammingWeight,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}
