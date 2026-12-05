package com.example.data

import android.content.Context
import androidx.compose.runtime.Immutable
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

@Immutable
data class NotebookEntry(
    val id: String = UUID.randomUUID().toString(),
    val timestampMs: Long = System.currentTimeMillis(),
    val module: String,
    val title: String,
    val parameters: String,
    val formula: String,
    val resultSummary: String,
    val notes: String = ""
)

class ResearchNotebookRepository(context: Context) {

    private val storageFile = File(context.applicationContext.filesDir, "prime_atlas_notebook.json")

    fun loadEntries(): List<NotebookEntry> {
        if (!storageFile.exists()) return emptyList()
        return runCatching {
            val raw = storageFile.readText(Charsets.UTF_8)
            if (raw.isBlank()) return emptyList()
            val arr = JSONArray(raw)
            buildList(arr.length()) {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    add(
                        NotebookEntry(
                            id = obj.optString("id", UUID.randomUUID().toString()),
                            timestampMs = obj.optLong("timestampMs", System.currentTimeMillis()),
                            module = obj.optString("module", "General"),
                            title = obj.optString("title", "Observation"),
                            parameters = obj.optString("parameters", ""),
                            formula = obj.optString("formula", ""),
                            resultSummary = obj.optString("resultSummary", ""),
                            notes = obj.optString("notes", "")
                        )
                    )
                }
            }.sortedByDescending { it.timestampMs }
        }.getOrElse { emptyList() }
    }

    fun saveEntries(entries: List<NotebookEntry>) {
        runCatching {
            val arr = JSONArray()
            entries.forEach { e ->
                arr.put(
                    JSONObject().apply {
                        put("id", e.id)
                        put("timestampMs", e.timestampMs)
                        put("module", e.module)
                        put("title", e.title)
                        put("parameters", e.parameters)
                        put("formula", e.formula)
                        put("resultSummary", e.resultSummary)
                        put("notes", e.notes)
                    }
                )
            }
            storageFile.writeText(arr.toString(2), Charsets.UTF_8)
        }
    }

    fun buildMarkdownReport(entries: List<NotebookEntry>, currentLimitLabel: String): String {
        val df = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US)
        return buildString {
            appendLine("# Prime Atlas — Number Theory Research Notebook")
            appendLine()
            appendLine("- **Exported:** ${df.format(Date())}")
            appendLine("- **Active Upper Bound N:** $currentLimitLabel")
            appendLine("- **Saved Experiments:** ${entries.size}")
            appendLine()
            appendLine("> *Mathematical Safeguard:* Computational observations and finite verifications do not constitute formal proofs of open conjectures.")
            appendLine()
            if (entries.isEmpty()) {
                appendLine("_No saved entries yet._")
            } else {
                entries.forEachIndexed { idx, e ->
                    appendLine("## ${idx + 1}. [${e.module}] ${e.title}")
                    appendLine("- **Recorded:** ${df.format(Date(e.timestampMs))}")
                    if (e.parameters.isNotBlank()) appendLine("- **Parameters:** `${e.parameters}`")
                    if (e.formula.isNotBlank()) appendLine("- **Formula / Method:** ${e.formula}")
                    appendLine("- **Observed Result:** ${e.resultSummary}")
                    if (e.notes.isNotBlank()) appendLine("- **Researcher Notes:** ${e.notes}")
                    appendLine()
                }
            }
        }
    }
}
