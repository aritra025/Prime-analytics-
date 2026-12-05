package com.example.ui.screens

import android.content.Intent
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Book
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.math.ConjectureTestReport
import com.example.math.PrimeFilterQuery
import com.example.ui.components.AnalysisCard
import com.example.ui.components.ChapterHeader
import com.example.ui.components.LineSeries
import com.example.ui.components.MetricChip
import com.example.ui.components.MultiLineChartCanvas
import com.example.ui.components.SaveExperimentActionRow
import com.example.ui.components.SelectableChipStrip
import com.example.ui.theme.LocalChartPalette
import com.example.ui.theme.MonoMetricSmall
import com.example.ui.viewmodel.PrimeAtlasUiState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ResearchScreen(
    state: PrimeAtlasUiState,
    onRunConjectures: (bound: Int, polignacGap: Int) -> Unit,
    onSaveNotebook: (module: String, title: String, params: String, formula: String, result: String, notes: String) -> Unit,
    onDeleteNotebookEntry: (String) -> Unit,
    onBuildMarkdownReport: () -> String,
    onUpdateFilterQuery: ((PrimeFilterQuery) -> PrimeFilterQuery) -> Unit,
    onResetFilters: () -> Unit,
    onJumpToTab: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalChartPalette.current
    val context = LocalContext.current
    var subModule by rememberSaveable { mutableIntStateOf(0) } // 0: Conjecture Lab, 1: Research Notebook, 2: Filter & Meta

    var customTitle by rememberSaveable { mutableStateOf("") }
    var customNotes by rememberSaveable { mutableStateOf("") }
    val dateFmt = remember { SimpleDateFormat("MMM dd, HH:mm", Locale.US) }

    Column(modifier = modifier.fillMaxSize()) {
        SelectableChipStrip(
            options = listOf(0, 1, 2),
            selected = subModule,
            labelProvider = {
                when (it) {
                    0 -> "Conjecture Lab (10)"
                    1 -> "Notebook (${state.notebookEntries.size})"
                    else -> "Filter & Meta"
                }
            },
            tagPrefix = "research_submod",
            onSelect = { subModule = it },
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )

        when (subModule) {
            0 -> LazyColumn(
                modifier = Modifier.fillMaxSize().testTag("conjecture_lab_list"),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item(key = "conj_header") {
                    ChapterHeader(
                        numeral = "LAB · 10",
                        title = "Dedicated Conjecture Testing Lab",
                        subtitle = "Empirical verification, counterexample search, and visual trends across 10 open problems",
                        icon = Icons.Rounded.Science
                    )
                }

                item(key = "conj_safeguard") {
                    Surface(
                        color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.45f),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, palette.rose.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "MATHEMATICAL SAFEGUARD",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = palette.rose
                            )
                            Text(
                                text = "All 10 conjectures below remain mathematically OPEN. Computational verification over a finite search range confirms absence of counterexamples up to the selected bound and NEVER constitutes a formal proof.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                item(key = "conj_controls") {
                    Surface(
                        shape = MaterialTheme.shapes.large,
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("SEARCH RANGE & POLIGNAC GAP", style = MaterialTheme.typography.labelSmall, color = palette.gold)
                                if (state.isTestingConjectures) {
                                    CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp, color = palette.gold)
                                }
                            }
                            SelectableChipStrip(
                                options = listOf(1_000, 2_500, 5_000, 10_000, 20_000),
                                selected = state.conjectureBound,
                                labelProvider = { "Bound %,d".format(it) },
                                tagPrefix = "conj_bound",
                                onSelect = { onRunConjectures(it, state.polignacGap) }
                            )
                            SelectableChipStrip(
                                options = listOf(2, 4, 6, 8, 12, 18),
                                selected = state.polignacGap,
                                labelProvider = { "Polignac 2k=$it" },
                                tagPrefix = "polignac_gap",
                                onSelect = { onRunConjectures(state.conjectureBound, it) }
                            )
                        }
                    }
                }

                items(state.conjectureReports, key = { it.id }) { report ->
                    ConjectureCard(
                        report = report,
                        onSave = {
                            onSaveNotebook(
                                "Conjecture Lab",
                                report.name,
                                report.rangeLabel,
                                report.statement,
                                "Verified ${report.verifiedCount} cases; counterexample=${if (report.counterexampleFound) "YES" else "None"}; largest=${report.largestExample}",
                                report.limitationNote
                            )
                        }
                    )
                }

                item { Spacer(Modifier.height(12.dp)) }
            }

            1 -> LazyColumn(
                modifier = Modifier.fillMaxSize().testTag("research_notebook_list"),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item(key = "nb_header") {
                    ChapterHeader(
                        numeral = "LOG",
                        title = "Mathematical Research Notebook",
                        subtitle = "Persistent local experiment log with Markdown report export",
                        icon = Icons.Rounded.Book
                    )
                }

                item(key = "nb_export_and_add") {
                    Surface(
                        shape = MaterialTheme.shapes.large,
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = {
                                    val md = onBuildMarkdownReport()
                                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_SUBJECT, "Prime Atlas — Research Notebook Report")
                                        putExtra(Intent.EXTRA_TEXT, md)
                                    }
                                    context.startActivity(Intent.createChooser(shareIntent, "Export Markdown Report"))
                                },
                                modifier = Modifier.fillMaxWidth().testTag("export_markdown_btn")
                            ) {
                                Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.size(8.dp))
                                Text("Export Markdown Research Report")
                            }

                            OutlinedTextField(
                                value = customTitle,
                                onValueChange = { customTitle = it.take(80) },
                                label = { Text("New observation title") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("notebook_title_input")
                            )
                            OutlinedTextField(
                                value = customNotes,
                                onValueChange = { customNotes = it.take(280) },
                                label = { Text("Mathematical notes / conjecture hypothesis") },
                                minLines = 2,
                                maxLines = 4,
                                modifier = Modifier.fillMaxWidth().testTag("notebook_notes_input")
                            )
                            FilledTonalButton(
                                onClick = {
                                    if (customTitle.isNotBlank()) {
                                        onSaveNotebook(
                                            "Manual Note",
                                            customTitle.trim(),
                                            "N = ${com.example.math.PrimeSieveEngine.formatCompact(state.upperBoundN)}",
                                            "Custom Researcher Observation",
                                            customNotes.trim().ifBlank { "Recorded during prime exploration." },
                                            ""
                                        )
                                        customTitle = ""
                                        customNotes = ""
                                    }
                                },
                                modifier = Modifier.align(Alignment.End).testTag("notebook_add_btn")
                            ) {
                                Text("Add Note")
                            }
                        }
                    }
                }

                if (state.notebookEntries.isEmpty()) {
                    item(key = "nb_empty") {
                        Surface(
                            shape = MaterialTheme.shapes.large,
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("No saved experiments yet", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                                Text(
                                    text = "Tap '+ Save to Research Notebook' inside PNT Lab, Riemann Zeta, Modular Lab, Elliptic Curves, Goldbach, or any of the 10 Conjecture cards to log reproducible experiments.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                } else {
                    items(state.notebookEntries, key = { it.id }) { entry ->
                        Surface(
                            shape = MaterialTheme.shapes.large,
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Surface(
                                            color = MaterialTheme.colorScheme.primaryContainer,
                                            shape = RoundedCornerShape(6.dp)
                                        ) {
                                            Text(
                                                text = entry.module,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                        Text(
                                            text = dateFmt.format(Date(entry.timestampMs)),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    IconButton(
                                        onClick = { onDeleteNotebookEntry(entry.id) },
                                        modifier = Modifier.size(48.dp).testTag("delete_nb_${entry.id}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.DeleteOutline,
                                            contentDescription = "Delete notebook entry",
                                            tint = palette.rose
                                        )
                                    }
                                }
                                Text(entry.title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                                if (entry.parameters.isNotBlank()) {
                                    Text("Params: ${entry.parameters}", style = MonoMetricSmall, color = palette.cyan)
                                }
                                if (entry.formula.isNotBlank()) {
                                    Text(entry.formula, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Text(entry.resultSummary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                                if (entry.notes.isNotBlank()) {
                                    Text(entry.notes, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }

                item { Spacer(Modifier.height(12.dp)) }
            }

            else -> LabScreen(
                state = state,
                onUpdateQuery = onUpdateFilterQuery,
                onResetFilters = onResetFilters,
                onJumpToTab = onJumpToTab,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@Composable
private fun ConjectureCard(
    report: ConjectureTestReport,
    onSave: () -> Unit
) {
    val palette = LocalChartPalette.current
    AnalysisCard(
        indexTag = report.status.take(4).uppercase(),
        title = report.name,
        formula = "${report.status}  ·  ${report.rangeLabel}",
        insight = report.limitationNote
    ) {
        Text(
            text = report.statement,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface
        )

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MetricChip("Verified", "%,d".format(report.verifiedCount), palette.emerald, Modifier.weight(1f))
            MetricChip(
                "Counterexample",
                if (report.counterexampleFound) "FOUND" else "None",
                if (report.counterexampleFound) palette.rose else palette.cyan,
                Modifier.weight(1f)
            )
        }

        Surface(
            shape = RoundedCornerShape(10.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text("First: ${report.firstExample}", style = MonoMetricSmall, color = MaterialTheme.colorScheme.onSurface)
                Text("Largest: ${report.largestExample}", style = MonoMetricSmall, color = palette.gold)
            }
        }

        if (report.chartPoints.size >= 2) {
            MultiLineChartCanvas(
                series = listOf(LineSeries(report.chartYLabel, palette.gold, report.chartPoints, fillUnder = true)),
                xStartLabel = "%.0f".format(report.chartPoints.first().first),
                xEndLabel = "%.0f".format(report.chartPoints.last().first),
                yTopLabel = "%.2f".format(report.chartPoints.maxOf { it.second }),
                yBottomLabel = "0",
                height = 128.dp
            )
        }

        SaveExperimentActionRow(
            tag = "save_conj_${report.id}",
            onSave = onSave
        )
    }
}
