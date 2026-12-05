package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.FilterAlt
import androidx.compose.material.icons.rounded.FilterAltOff
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.RemoveCircleOutline
import androidx.compose.material.icons.rounded.TableChart
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.math.DigitPatternFilter
import com.example.math.FilteredPrimeItem
import com.example.math.PrimeFilterQuery
import com.example.math.ResidueFilterMode
import com.example.ui.components.AnalysisCard
import com.example.ui.components.ChapterHeader
import com.example.ui.components.MetricChip
import com.example.ui.components.SelectableChipStrip
import com.example.ui.theme.LocalChartPalette
import com.example.ui.theme.MonoMetricSmall
import com.example.ui.viewmodel.PrimeAtlasUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LabScreen(
    state: PrimeAtlasUiState,
    onUpdateQuery: ((PrimeFilterQuery) -> PrimeFilterQuery) -> Unit,
    onResetFilters: () -> Unit,
    onJumpToTab: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalChartPalette.current
    val q = state.filterQuery
    var matrixFilter by rememberSaveable { mutableIntStateOf(0) } // 0=All, 1=ML Useful, 2=Visual, 3=Metric

    val moduloPresets = listOf<Pair<String, Pair<Int?, Int?>>>(
        "Any Mod" to (null to null),
        "1 mod 4" to (4 to 1),
        "3 mod 4" to (4 to 3),
        "1 mod 6" to (6 to 1),
        "5 mod 6" to (6 to 5),
        "1 mod 10" to (10 to 1),
        "7 mod 10" to (10 to 7)
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("lab_screen_list"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Chapter VIII · 21 Interactive Filtering
        item(key = "chapter_8_lab") {
            ChapterHeader(
                numeral = "VIII · 21",
                title = "Interactive Prime Filter Lab",
                subtitle = "Query primes dynamically by length, gap, modulo class, residue status, and patterns",
                icon = Icons.Rounded.FilterAlt
            )
        }

        item(key = "analysis_21") {
            val scopeFormula = if (state.dataset.isSegmentedMode) {
                "Filtering %,d frontier primes in [%,d .. %,d]".format(
                    state.dataset.primes.size,
                    state.dataset.windowStart,
                    state.dataset.limit
                )
            } else {
                "Real-time sieve filter across π(${state.upperBoundN}) = ${state.dataset.count} primes"
            }
            AnalysisCard(
                indexTag = "21",
                title = "Dynamic Prime Query Engine",
                formula = scopeFormula
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val denom = state.dataset.primes.size.coerceAtLeast(1)
                    val share = state.filteredTotalCount.toDouble() / denom * 100.0
                    MetricChip("Matches", "%,d".format(state.filteredTotalCount), palette.gold, Modifier.weight(1f))
                    MetricChip("Window Share", "%.2f%%".format(share), palette.cyan, Modifier.weight(1f))
                    MetricChip("Showing", "${state.filteredItems.size}", palette.emerald, Modifier.weight(1f))
                }

                // Digit Length (1..10 digits for up to 10^10!)
                Text("Digit Length", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                SelectableChipStrip(
                    options = listOf<Int?>(null, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10),
                    selected = q.digitLength,
                    labelProvider = { if (it == null) "Any" else "$it-digit" },
                    tagPrefix = "filter_len",
                    onSelect = { len -> onUpdateQuery { it.copy(digitLength = len) } }
                )

                // Gap Size Range Slider (0..200 for gaps near 10^10)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Gap to Next Prime", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("${q.minGap} .. ${q.maxGap}", style = MonoMetricSmall, color = palette.gold)
                }
                RangeSlider(
                    value = q.minGap.toFloat()..q.maxGap.toFloat().coerceAtMost(300f),
                    onValueChange = { range ->
                        onUpdateQuery {
                            it.copy(
                                minGap = range.start.toInt(),
                                maxGap = range.endInclusive.toInt()
                            )
                        }
                    },
                    valueRange = 0f..300f,
                    modifier = Modifier.testTag("filter_gap_slider")
                )

                // Modulo Class
                Text("Modulo Class", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    moduloPresets.forEach { (label, pair) ->
                        val selected = q.moduloN == pair.first && q.moduloR == pair.second
                        FilterChip(
                            selected = selected,
                            onClick = { onUpdateQuery { it.copy(moduloN = pair.first, moduloR = pair.second) } },
                            label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                            modifier = Modifier.testTag("filter_mod_$label")
                        )
                    }
                }

                // Quadratic Residue Status
                Text("Quadratic Residue Status (mod ${q.residueModPrime})", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ResidueFilterMode.entries.forEach { mode ->
                        FilterChip(
                            selected = q.residueMode == mode,
                            onClick = { onUpdateQuery { it.copy(residueMode = mode) } },
                            label = { Text(mode.label, style = MaterialTheme.typography.labelSmall) },
                            modifier = Modifier.testTag("filter_qr_${mode.name}")
                        )
                    }
                    listOf(7, 11, 13).forEach { p ->
                        FilterChip(
                            selected = q.residueModPrime == p,
                            onClick = { onUpdateQuery { it.copy(residueModPrime = p) } },
                            label = { Text("p=$p", style = MaterialTheme.typography.labelSmall) },
                            modifier = Modifier.testTag("filter_qr_p_$p")
                        )
                    }
                }

                // Digit / Family Patterns
                Text("Digit & Family Pattern", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                SelectableChipStrip(
                    options = DigitPatternFilter.entries,
                    selected = q.pattern,
                    labelProvider = { it.label },
                    tagPrefix = "filter_pat",
                    onSelect = { pat -> onUpdateQuery { it.copy(pattern = pat) } }
                )

                // Substring search + Reset
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = q.containsSubstring,
                        onValueChange = { txt ->
                            val clean = txt.filter { it.isDigit() }.take(10)
                            onUpdateQuery { it.copy(containsSubstring = clean) }
                        },
                        label = { Text("Contains digits (e.g. 9997)") },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("filter_substring_input")
                    )
                    OutlinedButton(
                        onClick = onResetFilters,
                        modifier = Modifier.testTag("reset_filters_button")
                    ) {
                        Text(stringResource(R.string.reset_filters))
                    }
                }
            }
        }

        // Filtered Prime Results Inspector
        if (state.filteredItems.isEmpty()) {
            item(key = "empty_filter") {
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.FilterAltOff,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(36.dp)
                        )
                        Text(
                            text = stringResource(R.string.empty_filter_title),
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = stringResource(R.string.empty_filter_hint),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(
                items = state.filteredItems.take(24),
                key = { "prime_${it.value}" }
            ) { item ->
                FilteredPrimeInspectorCard(item = item)
            }
        }

        // Chapter VIII · 23 Meta-Comparative Tables
        item(key = "chapter_8_meta") {
            ChapterHeader(
                numeral = "VIII · 23",
                title = "Meta-Comparative Tables",
                subtitle = "Regular, Twin, Safe, and Gaussian Primes (ℤ[i]) compared side-by-side",
                icon = Icons.Rounded.TableChart
            )
        }

        item(key = "analysis_23") {
            AnalysisCard(
                indexTag = "23",
                title = "Prime Families Comparative Table",
                formula = "Computed live for N = ${com.example.math.PrimeSieveEngine.formatCompact(state.upperBoundN)} (Gaussian norm a²+b² ≤ N)"
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    state.metaTable.forEachIndexed { idx, row ->
                        val accent = when (idx) {
                            0 -> palette.gold
                            1 -> palette.cyan
                            2 -> palette.emerald
                            else -> palette.violet
                        }
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            border = BorderStroke(1.dp, accent.copy(alpha = 0.3f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = row.family,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = accent
                                    )
                                    Text(
                                        text = "%,d".format(row.count),
                                        style = MonoMetricSmall.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Column(Modifier.weight(1f)) {
                                        Text("Density", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text(row.densityLabel, style = MaterialTheme.typography.labelMedium)
                                    }
                                    Column(Modifier.weight(1f)) {
                                        Text("Mod-4 / Structure", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text(row.mod4Summary, style = MaterialTheme.typography.labelMedium)
                                    }
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Column(Modifier.weight(1f)) {
                                        Text("Max Gap", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text(row.maxGapLabel, style = MaterialTheme.typography.labelMedium)
                                    }
                                    Column(Modifier.weight(1f)) {
                                        Text("Mean Digit Sum", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text(row.meanDigitSum, style = MaterialTheme.typography.labelMedium)
                                    }
                                }
                                Text(
                                    text = row.highlight,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        // Final Notes: Analysis Evaluation Matrix
        item(key = "chapter_matrix") {
            ChapterHeader(
                numeral = "META",
                title = "Analysis Value Matrix",
                subtitle = "Visualizability, metric strength, interpretability, and ML feature utility (tap any row to jump)",
                icon = Icons.Rounded.GridView
            )
        }

        item(key = "evaluation_matrix") {
            val filteredMatrix = state.evaluationMatrix.filter { row ->
                when (matrixFilter) {
                    1 -> row.usefulInMl
                    2 -> row.visual
                    3 -> row.metric
                    else -> true
                }
            }
            AnalysisCard(
                indexTag = "MAP",
                title = "23-Analysis Capability Matrix",
                formula = "Visual?  ·  Metric?  ·  Interpretable?  ·  Useful in ML?"
            ) {
                SelectableChipStrip(
                    options = listOf(0, 1, 2, 3),
                    selected = matrixFilter,
                    labelProvider = {
                        when (it) {
                            1 -> "ML Useful"
                            2 -> "Visual"
                            3 -> "Metric"
                            else -> "All (16)"
                        }
                    },
                    tagPrefix = "matrix_filter",
                    onSelect = { matrixFilter = it }
                )

                // Header Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Analysis", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(2.2f))
                    Text("Vis", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(0.6f))
                    Text("Met", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(0.6f))
                    Text("Int", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(0.8f))
                    Text("ML", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(0.6f))
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    filteredMatrix.forEachIndexed { idx, row ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onJumpToTab(row.targetTabIndex) }
                                .padding(horizontal = 4.dp, vertical = 10.dp)
                                .testTag("matrix_row_$idx"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(2.2f)) {
                                Text(
                                    text = row.analysisType,
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = row.chapter,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            BooleanDotCell(row.visual, palette.emerald, Modifier.weight(0.6f))
                            BooleanDotCell(row.metric, palette.cyan, Modifier.weight(0.6f))
                            Text(
                                text = row.interpretable,
                                style = MaterialTheme.typography.labelSmall,
                                color = when (row.interpretable) {
                                    "High" -> palette.emerald
                                    "Semi" -> palette.gold
                                    else -> palette.rose
                                },
                                modifier = Modifier.weight(0.8f)
                            )
                            BooleanDotCell(row.usefulInMl, palette.gold, Modifier.weight(0.6f))
                        }
                        if (idx < filteredMatrix.lastIndex) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(12.dp)) }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FilteredPrimeInspectorCard(item: FilteredPrimeItem) {
    val palette = LocalChartPalette.current
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("prime_card_${item.value}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "p = %,d".format(item.value),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = palette.gold
                )
                Text(
                    text = "gap +${item.gapToNext}  ·  Σd=${item.digitSum}  ·  w₂=${item.hammingWeight}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Text(
                text = "bin: ${item.value.toString(2)}   |   oct: ${item.value.toString(8)}   |   hex: 0x${item.value.toString(16).uppercase()}",
                style = MaterialTheme.typography.labelSmall,
                color = palette.cyan
            )

            val badges = buildList {
                if (item.isTwin) add("Twin" to palette.gold)
                if (item.isSafe) add("Safe" to palette.emerald)
                if (item.isSophieGermain) add("Sophie Germain" to palette.violet)
                if (item.isPalindrome10) add("Pal-10" to palette.cyan)
                if (item.isPalindrome2) add("Pal-2" to palette.rose)
                add("mod 4 = ${item.value % 4}" to MaterialTheme.colorScheme.onSurfaceVariant)
            }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                badges.forEach { (label, color) ->
                    Surface(
                        color = color.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall,
                            color = color,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BooleanDotCell(
    value: Boolean,
    trueColor: Color,
    modifier: Modifier = Modifier
) {
    Icon(
        imageVector = if (value) Icons.Rounded.CheckCircle else Icons.Rounded.RemoveCircleOutline,
        contentDescription = if (value) "Yes" else "No",
        tint = if (value) trueColor else MaterialTheme.colorScheme.outline,
        modifier = modifier.size(18.dp)
    )
}
