package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.GridOn
import androidx.compose.material.icons.rounded.Schema
import androidx.compose.material.icons.rounded.Timeline
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.math.LatticePrimePoint
import com.example.ui.components.AnalysisCard
import com.example.ui.components.ChapterHeader
import com.example.ui.components.LegendRow
import com.example.ui.components.LineSeries
import com.example.ui.components.MetricChip
import com.example.ui.components.MultiLineChartCanvas
import com.example.ui.components.SaveExperimentActionRow
import com.example.ui.components.SelectableChipStrip
import com.example.ui.theme.LocalChartPalette
import com.example.ui.theme.MonoMetricSmall
import com.example.ui.viewmodel.PrimeAtlasUiState
import kotlin.math.abs
import kotlin.math.min
import kotlin.math.sqrt

@Composable
fun AlgebraScreen(
    state: PrimeAtlasUiState,
    onUpdateModularLab: (Long, Long, Int, Int) -> Unit,
    onSelectQuadraticField: (Int) -> Unit,
    onUpdateEllipticCurve: (Int, Int, Int) -> Unit,
    onUpdatePAdic: (Int, Long, Long) -> Unit,
    onSelectCyclotomicN: (Int) -> Unit,
    onSaveNotebook: (module: String, title: String, params: String, formula: String, result: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalChartPalette.current
    var subModule by rememberSaveable { mutableIntStateOf(0) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("algebra_screen_list"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item(key = "algebra_submodules") {
            SelectableChipStrip(
                options = listOf(0, 1, 2, 3),
                selected = subModule,
                labelProvider = {
                    when (it) {
                        0 -> "Modular & Roots"
                        1 -> "Complex Lattices"
                        2 -> "Fields & Elliptic"
                        else -> "p-adic & Sequences"
                    }
                },
                tagPrefix = "algebra_submod",
                onSelect = { subModule = it }
            )
        }

        when (subModule) {
            0 -> {
                item(key = "mod_header") {
                    ChapterHeader(
                        numeral = "ALG · I",
                        title = "Modular Arithmetic & Primitive Roots",
                        subtitle = "Exponentiation, inverses, Legendre/Jacobi, Tonelli–Shanks, Quadratic Reciprocity & generators",
                        icon = Icons.Rounded.Calculate
                    )
                }

                // Feature #8 & #18: Modular Arithmetic, Quadratic Reciprocity & Primitive Roots
                item(key = "modular_lab_card") {
                    val m = state.modularLab
                    AnalysisCard(
                        indexTag = "08",
                        title = "Modular & Quadratic Reciprocity Lab",
                        formula = "(p/q)(q/p) = (−1)^((p−1)(q−1)/4)  |  Tonelli–Shanks √a mod p",
                        insight = if (m != null) {
                            "Euler's criterion: ${m.baseA}^(${(m.modP - 1) / 2}) ≡ ${m.eulerCriterionValue} (mod ${m.modP}), matching Legendre (${m.baseA}/${m.modP}) = ${m.legendreAP}. " +
                                "Quadratic Reciprocity holds: ${m.reciprocityLeft} = ${m.reciprocityRight}."
                        } else null
                    ) {
                        Text("Base a:", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        SelectableChipStrip(
                            options = listOf(2L, 3L, 5L, 7L, 11L, 13L, 19L),
                            selected = state.modA,
                            labelProvider = { "a=$it" },
                            tagPrefix = "mod_a",
                            onSelect = { onUpdateModularLab(it, state.modE, state.modP, state.modQ) }
                        )
                        Text("Prime modulus p (and companion prime q for reciprocity):", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        SelectableChipStrip(
                            options = listOf(13, 17, 23, 29, 37, 43, 53, 97),
                            selected = state.modP,
                            labelProvider = { "p=$it" },
                            tagPrefix = "mod_p",
                            onSelect = { onUpdateModularLab(state.modA, state.modE, it, state.modQ) }
                        )
                        SelectableChipStrip(
                            options = listOf(11, 17, 19, 31, 41, 59),
                            selected = state.modQ,
                            labelProvider = { "q=$it" },
                            tagPrefix = "mod_q",
                            onSelect = { onUpdateModularLab(state.modA, state.modE, state.modP, it) }
                        )

                        if (m != null) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                MetricChip("${m.baseA}^${m.expE} mod ${m.modP}", "${m.modPowResult}", palette.gold, Modifier.weight(1f))
                                MetricChip("Inverse a⁻¹", m.modInverse?.toString() ?: "None", palette.cyan, Modifier.weight(1f))
                                MetricChip("Tonelli √a", m.modularSqrt?.let { "±$it" } ?: "No root", palette.emerald, Modifier.weight(1f))
                            }
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                MetricChip("Legendre (a/p)", "${m.legendreAP}", palette.violet, Modifier.weight(1f))
                                MetricChip("Jacobi (a/q)", "${m.jacobiAQ}", palette.cyan, Modifier.weight(1f))
                                MetricChip("QR Law", if (m.reciprocityHolds) "Verified (${m.reciprocityLeft})" else "Fail", palette.emerald, Modifier.weight(1f))
                            }
                        }
                    }
                }

                item(key = "primitive_roots_card") {
                    val m = state.modularLab
                    AnalysisCard(
                        indexTag = "18",
                        title = "Primitive Roots Modulo p",
                        formula = "ord_p(g) = p − 1  |  Count = φ(p − 1) generators of (ℤ/pℤ)×",
                        insight = if (m != null) {
                            "Mod ${m.modP} has ${m.primitiveRootCount} primitive roots (${"%.1f%%".format(m.primitiveRootFrequencyPct)} of nonzero residues). Essential for Diffie–Hellman & discrete logarithm cryptography."
                        } else null
                    ) {
                        if (m != null) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                MetricChip("Modulus p", "${m.modP}", palette.gold, Modifier.weight(1f))
                                MetricChip("φ(p − 1)", "${m.primitiveRootCount}", palette.emerald, Modifier.weight(1f))
                                MetricChip("Frequency", "%.1f%%".format(m.primitiveRootFrequencyPct), palette.cyan, Modifier.weight(1f))
                            }
                            Text(
                                text = "Smallest primitive roots: ${m.primitiveRoots.joinToString(", ")}",
                                style = MonoMetricSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            SaveExperimentActionRow(
                                tag = "save_modular_notebook",
                                onSave = {
                                    onSaveNotebook(
                                        "Modular Lab",
                                        "Modular & Primitive Roots mod ${m.modP}",
                                        "a=${m.baseA}, e=${m.expE}, p=${m.modP}, q=${m.modQ}",
                                        "Tonelli-Shanks + Quadratic Reciprocity + ord_p(g)=p-1",
                                        "a⁻¹=${m.modInverse}, √a=${m.modularSqrt ?: "none"}, QR=${m.reciprocityLeft}, φ(p-1)=${m.primitiveRootCount} roots"
                                    )
                                }
                            )
                        }
                    }
                }
            }

            1 -> {
                item(key = "lattice_header") {
                    ChapterHeader(
                        numeral = "ALG · II",
                        title = "Complex Prime Lattices",
                        subtitle = "Gaussian primes in ℤ[i] (4-fold symmetry) & Eisenstein primes in ℤ[ω] (6-fold symmetry)",
                        icon = Icons.Rounded.GridOn
                    )
                }

                // Feature #9 & #27A: Gaussian Primes Z[i]
                item(key = "gaussian_lattice") {
                    AnalysisCard(
                        indexTag = "09A",
                        title = "Gaussian Primes in ℤ[i]",
                        formula = "N(a + bi) = a² + b²  |  p ≡ 1 (mod 4) splits; p ≡ 3 (mod 4) stays inert on axes",
                        insight = "Showing ${state.gaussianPrimes.size} Gaussian primes in [-22, 22]². Notice the 8-fold symmetry and empty 'moats' motivating the Gaussian Moat problem."
                    ) {
                        GaussianLatticeCanvas(
                            points = state.gaussianPrimes,
                            radius = 22,
                            modifier = Modifier.fillMaxWidth().aspectRatio(1f)
                        )
                        LegendRow(
                            items = listOf(
                                "Split Prime (a²+b² prime)" to palette.gold,
                                "Inert Axis Prime (p ≡ 3 mod 4)" to palette.cyan
                            )
                        )
                    }
                }

                // Feature #9 & #27B: Eisenstein Primes Z[omega]
                item(key = "eisenstein_lattice") {
                    AnalysisCard(
                        indexTag = "09B",
                        title = "Eisenstein Primes in ℤ[ω]",
                        formula = "ω = e^(2πi/3)  |  N(a + bω) = a² − ab + b²  |  60° hexagonal lattice",
                        insight = "Showing ${state.eisensteinPrimes.size} Eisenstein primes. Rational primes p ≡ 2 (mod 3) stay inert along the 6 unit rays; p ≡ 1 (mod 3) split."
                    ) {
                        EisensteinLatticeCanvas(
                            points = state.eisensteinPrimes,
                            radius = 16,
                            modifier = Modifier.fillMaxWidth().aspectRatio(1f)
                        )
                        LegendRow(
                            items = listOf(
                                "Split Eisenstein Prime" to palette.violet,
                                "Inert Ray Prime (p ≡ 2 mod 3)" to palette.emerald
                            )
                        )
                    }
                }
            }

            2 -> {
                item(key = "fields_header") {
                    ChapterHeader(
                        numeral = "ALG · III",
                        title = "Quadratic Fields & Elliptic Curves",
                        subtitle = "Class numbers h(d), ideal splitting, E(𝔽_p) group orders, and Hasse's bound",
                        icon = Icons.Rounded.Schema
                    )
                }

                // Feature #10: Quadratic Fields Q(sqrt(d)) & Class Numbers
                item(key = "quadratic_field_card") {
                    val qf = state.quadraticField
                    AnalysisCard(
                        indexTag = "10",
                        title = "Quadratic Field ℚ(√d) & Class Number",
                        formula = "Δ_K = d (d≡1 mod 4) or 4d  |  h(d) counts reduced binary quadratic forms",
                        insight = if (qf != null && qf.isImaginary) {
                            if (qf.classNumber == 1) "Heegner number d = ${qf.d}: class number h(${qf.d}) = 1 implies unique factorization in 𝒪_K!"
                            else "Class number h(${qf.d}) = ${qf.classNumber} measures failure of unique factorization in 𝒪_K."
                        } else "Real quadratic field ℚ(√${qf?.d ?: 2}): prime splitting is governed by the Kronecker symbol (Δ_K / p)."
                    ) {
                        SelectableChipStrip(
                            options = listOf(-1, -2, -3, -5, -7, -11, -19, -23, -43, -67, -163, 2, 5, 13),
                            selected = state.quadFieldD,
                            labelProvider = { "d=$it" },
                            tagPrefix = "qf_d",
                            onSelect = onSelectQuadraticField
                        )
                        if (qf != null) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                MetricChip("Field", "ℚ(√${qf.d})", palette.gold, Modifier.weight(1f))
                                MetricChip("Disc Δ_K", "${qf.discriminant}", palette.cyan, Modifier.weight(1f))
                                MetricChip("Class h(d)", qf.classNumber?.toString() ?: "Real", palette.emerald, Modifier.weight(1f))
                            }
                            if (qf.reducedForms.isNotEmpty()) {
                                Text(
                                    text = "Reduced forms: ${qf.reducedForms.joinToString("  ·  ")}",
                                    style = MonoMetricSmall,
                                    color = palette.violet
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text("PRIME SPLITTING IN 𝒪_K", style = MaterialTheme.typography.labelSmall, color = palette.gold)
                                    qf.splittingTable.forEach { row ->
                                        val bColor = when (row.behavior) {
                                            "Splits" -> palette.emerald
                                            "Ramifies" -> palette.gold
                                            else -> palette.rose
                                        }
                                        Row(Modifier.fillMaxWidth()) {
                                            Text("p = ${row.prime}", style = MonoMetricSmall, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(0.7f))
                                            Text(row.behavior, style = MaterialTheme.typography.labelMedium, color = bColor, modifier = Modifier.weight(0.9f))
                                            Text(row.formRepresentation, style = MonoMetricSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1.4f))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Feature #11: Elliptic Curves over F_p & Hasse Bound
                item(key = "elliptic_curve_card") {
                    val ec = state.ellipticCurve
                    AnalysisCard(
                        indexTag = "11",
                        title = "Elliptic Curve E(𝔽_p) & Hasse Bound",
                        formula = "E: y² ≡ x³ + ${state.ecA}x + ${state.ecB} (mod ${state.ecP})  |  |p + 1 − #E| ≤ 2√p",
                        insight = if (ec != null) {
                            "Group order #E(𝔽_${ec.p}) = ${ec.groupOrder} (incl. ∞), Frobenius trace a_p = ${ec.frobeniusTrace}, Hasse bound ±${"%.2f".format(ec.hasseBound)}. " +
                                "Elliptic curves over finite fields power ECPP primality proofs and modern ECC cryptography."
                        } else null
                    ) {
                        Text("Curve preset (a, b) & prime field p:", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        SelectableChipStrip(
                            options = listOf(1 to 1, 0 to 7, -1 to 0, 2 to 3, -3 to 5),
                            selected = state.ecA to state.ecB,
                            labelProvider = { (a, b) -> "y²=x³${if (a >= 0) "+${a}x" else "${a}x"}${if (b >= 0) "+$b" else "$b"}" },
                            tagPrefix = "ec_ab",
                            onSelect = { (a, b) -> onUpdateEllipticCurve(a, b, state.ecP) }
                        )
                        SelectableChipStrip(
                            options = listOf(17, 29, 37, 53, 71, 97),
                            selected = state.ecP,
                            labelProvider = { "𝔽_$it" },
                            tagPrefix = "ec_p",
                            onSelect = { p -> onUpdateEllipticCurve(state.ecA, state.ecB, p) }
                        )

                        if (ec != null) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                MetricChip("#E(𝔽_p)", "${ec.groupOrder}", palette.gold, Modifier.weight(1f))
                                MetricChip("Trace a_p", "${ec.frobeniusTrace}", palette.cyan, Modifier.weight(1f))
                                MetricChip("2√p Bound", "%.2f".format(ec.hasseBound), palette.emerald, Modifier.weight(1f))
                            }

                            EllipticCurvePointsCanvas(
                                p = ec.p,
                                points = ec.points,
                                modifier = Modifier.fillMaxWidth().height(190.dp)
                            )

                            val tracePts = remember(ec.hasseTraceCurve) { ec.hasseTraceCurve.map { it.first to it.second } }
                            val upperPts = remember(ec.hasseTraceCurve) { ec.hasseTraceCurve.map { it.first to it.third } }
                            val lowerPts = remember(ec.hasseTraceCurve) { ec.hasseTraceCurve.map { it.first to -it.third } }
                            MultiLineChartCanvas(
                                series = listOf(
                                    LineSeries("Frobenius Trace a_p", palette.gold, tracePts),
                                    LineSeries("+2√p Hasse", palette.emerald, upperPts, dashed = true),
                                    LineSeries("−2√p Hasse", palette.rose, lowerPts, dashed = true)
                                ),
                                xStartLabel = "p = 5",
                                xEndLabel = "p ≤ 157",
                                yTopLabel = "+25",
                                yBottomLabel = "−25",
                                height = 148.dp
                            )

                            SaveExperimentActionRow(
                                tag = "save_ec_notebook",
                                onSave = {
                                    onSaveNotebook(
                                        "Elliptic Curves",
                                        "E: y²=x³+${ec.a}x+${ec.b} over 𝔽_${ec.p}",
                                        "a=${ec.a}, b=${ec.b}, p=${ec.p}",
                                        "|p + 1 − #E(𝔽_p)| ≤ 2√p",
                                        "#E = ${ec.groupOrder}, a_p = ${ec.frobeniusTrace}, Hasse bound = ${"%.2f".format(ec.hasseBound)}"
                                    )
                                }
                            )
                        }
                    }
                }
            }

            else -> {
                item(key = "padic_header") {
                    ChapterHeader(
                        numeral = "ALG · IV",
                        title = "p-adic Analysis, Recurrences & Cyclotomics",
                        subtitle = "p-adic norms, Hensel root lifting, Fibonacci/Lucas primes & Φₙ(x)",
                        icon = Icons.Rounded.Timeline
                    )
                }

                // Feature #12: p-adic Number Theory Lab
                item(key = "padic_card") {
                    val pa = state.pAdicResult
                    AnalysisCard(
                        indexTag = "12",
                        title = "p-adic Valuation & Hensel's Lemma",
                        formula = "v_p(n) = max{k : pᵏ | n}  |  |n|_p = p^(−v_p(n))  |  Lift x² ≡ a (mod pᵏ)",
                        insight = pa?.henselNote
                    ) {
                        SelectableChipStrip(
                            options = listOf(3, 5, 7, 11),
                            selected = state.padicP,
                            labelProvider = { "p=$it" },
                            tagPrefix = "padic_p",
                            onSelect = { onUpdatePAdic(it, state.padicN, state.padicTargetA) }
                        )
                        SelectableChipStrip(
                            options = listOf(45L, 125L, 350L, 1029L, 2401L),
                            selected = state.padicN,
                            labelProvider = { "n=$it" },
                            tagPrefix = "padic_n",
                            onSelect = { onUpdatePAdic(state.padicP, it, state.padicTargetA) }
                        )
                        SelectableChipStrip(
                            options = listOf(2L, 4L, 6L, 11L, 14L),
                            selected = state.padicTargetA,
                            labelProvider = { "√$it" },
                            tagPrefix = "padic_a",
                            onSelect = { onUpdatePAdic(state.padicP, state.padicN, it) }
                        )
                        if (pa != null) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                MetricChip("v_${pa.p}(${pa.n})", "${pa.valuation}", palette.gold, Modifier.weight(1f))
                                MetricChip("|n|_${pa.p}", pa.pAdicNormLabel, palette.cyan, Modifier.weight(1.4f))
                            }
                            Text("Base-${pa.p} expansion: ${pa.pAdicExpansion}", style = MonoMetricSmall, color = MaterialTheme.colorScheme.onSurface)
                            if (pa.henselLiftSteps.isNotEmpty()) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text("HENSEL LIFT CHAIN FOR x² ≡ ${pa.henselTargetA} (mod ${pa.p}ᵏ)", style = MaterialTheme.typography.labelSmall, color = palette.emerald)
                                        pa.henselLiftSteps.forEach { st ->
                                            Text(
                                                text = "mod ${pa.p}^${st.powerK} (${st.modulus}):  r = ${st.root}   [r² − ${pa.henselTargetA} ≡ 0]",
                                                style = MonoMetricSmall,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Feature #21: Fibonacci & Lucas Prime Explorer
                item(key = "fib_lucas_card") {
                    AnalysisCard(
                        indexTag = "21",
                        title = "Fibonacci & Lucas Prime Explorer",
                        formula = "F_n prime (n > 4) ⇒ n is prime  |  L_n prime ⇒ n = 0, prime, or 2ᵏ",
                        insight = "Every Fibonacci prime beyond F₄ = 3 has prime index n (converse fails at F₁₉ vs composite F₁₁? Actually F₁₉=4181=37×113 is composite!)."
                    ) {
                        Text("FIBONACCI PRIMES (n ≤ 90)", style = MaterialTheme.typography.labelSmall, color = palette.gold)
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            state.fibPrimes.forEach { e ->
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("F_${e.index} = ${"%,d".format(e.value)}", style = MonoMetricSmall, color = MaterialTheme.colorScheme.onSurface)
                                    Text(if (e.indexIsPrime) "prime idx" else "n=4 exc.", style = MaterialTheme.typography.labelSmall, color = if (e.indexIsPrime) palette.emerald else palette.rose)
                                }
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                        Text("LUCAS PRIMES (n ≤ 86)", style = MaterialTheme.typography.labelSmall, color = palette.cyan)
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            state.lucasPrimes.take(12).forEach { e ->
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("L_${e.index} = ${"%,d".format(e.value)}", style = MonoMetricSmall, color = MaterialTheme.colorScheme.onSurface)
                                    Text(if (e.indexIsPrime) "prime idx" else "power of 2 / 0", style = MaterialTheme.typography.labelSmall, color = palette.violet)
                                }
                            }
                        }
                    }
                }

                // Feature #22: Cyclotomic Polynomial Explorer
                item(key = "cyclotomic_card") {
                    val cyc = state.cyclotomicResult
                    AnalysisCard(
                        indexTag = "22",
                        title = "Cyclotomic Polynomial Explorer Φₙ(x)",
                        formula = "xⁿ − 1 = Π_{d|n} Φ_d(x)  |  deg Φₙ = φ(n)",
                        insight = "Every prime divisor p ∤ n of Φₙ(a) satisfies p ≡ 1 (mod n) — a cornerstone of elementary proofs of Dirichlet's theorem!"
                    ) {
                        SelectableChipStrip(
                            options = listOf(3, 4, 5, 6, 8, 9, 10, 12, 15, 18, 20, 24),
                            selected = state.cyclotomicN,
                            labelProvider = { "Φ_$it" },
                            tagPrefix = "cyclo_n",
                            onSelect = onSelectCyclotomicN
                        )
                        if (cyc != null) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                MetricChip("deg = φ(${cyc.n})", "${cyc.degreePhi}", palette.gold, Modifier.weight(1f))
                                MetricChip("Φ_${cyc.n}(2)", "%,d".format(cyc.evalAt2), palette.cyan, Modifier.weight(1.3f))
                            }
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "Φ_${cyc.n}(x) = ${cyc.formattedPolynomial}",
                                    style = MonoMetricSmall.copy(fontWeight = FontWeight.Bold),
                                    color = palette.emerald,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                            Text(
                                text = "Prime divisors of Φ_${cyc.n}(2): ${cyc.primeDivisorsOfEval2.joinToString(", ")}",
                                style = MonoMetricSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(12.dp)) }
    }
}

@Composable
private fun GaussianLatticeCanvas(
    points: List<LatticePrimePoint>,
    radius: Int,
    modifier: Modifier = Modifier
) {
    val palette = LocalChartPalette.current
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(palette.canvasBg)
            .border(1.dp, palette.gridLine, RoundedCornerShape(16.dp))
            .padding(10.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val step = min(size.width, size.height) / (2f * radius + 2f)

            // Axes
            drawLine(palette.gridLine, Offset(0f, cy), Offset(size.width, cy), 1.5f)
            drawLine(palette.gridLine, Offset(cx, 0f), Offset(cx, size.height), 1.5f)

            val dotR = (step * 0.36f).coerceAtLeast(1.8f)
            points.forEach { pt ->
                val x = cx + pt.a * step
                val y = cy - pt.b * step
                drawCircle(
                    color = if (pt.isInertAxis) palette.cyan else palette.gold,
                    radius = if (pt.isInertAxis) dotR * 1.15f else dotR,
                    center = Offset(x, y)
                )
            }
            drawCircle(palette.rose, radius = dotR * 1.1f, center = Offset(cx, cy))
        }
    }
}

@Composable
private fun EisensteinLatticeCanvas(
    points: List<LatticePrimePoint>,
    radius: Int,
    modifier: Modifier = Modifier
) {
    val palette = LocalChartPalette.current
    val sqrt3Over2 = (sqrt(3.0) / 2.0).toFloat()
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(palette.canvasBg)
            .border(1.dp, palette.gridLine, RoundedCornerShape(16.dp))
            .padding(10.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val scale = min(size.width, size.height) / (2.2f * radius + 2f)

            drawLine(palette.gridLine, Offset(0f, cy), Offset(size.width, cy), 1.2f)
            drawLine(palette.gridLine, Offset(cx, 0f), Offset(cx, size.height), 1.2f)

            val dotR = (scale * 0.34f).coerceAtLeast(1.8f)
            points.forEach { pt ->
                // z = a + b*omega where omega = -1/2 + i*sqrt(3)/2
                val re = pt.a - 0.5f * pt.b
                val im = pt.b * sqrt3Over2
                val x = cx + re * scale
                val y = cy - im * scale
                if (x in 4f..(size.width - 4f) && y in 4f..(size.height - 4f)) {
                    drawCircle(
                        color = if (pt.isInertAxis) palette.emerald else palette.violet,
                        radius = if (pt.isInertAxis) dotR * 1.15f else dotR,
                        center = Offset(x, y)
                    )
                }
            }
            drawCircle(palette.gold, radius = dotR * 1.1f, center = Offset(cx, cy))
        }
    }
}

@Composable
private fun EllipticCurvePointsCanvas(
    p: Int,
    points: List<Pair<Int, Int>>,
    modifier: Modifier = Modifier
) {
    val palette = LocalChartPalette.current
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(palette.canvasBg)
            .border(1.dp, palette.gridLine, RoundedCornerShape(14.dp))
            .padding(12.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val denom = (p - 1).coerceAtLeast(1).toFloat()

            // Horizontal symmetry axis y = p/2
            drawLine(palette.gridLine, Offset(0f, h / 2f), Offset(w, h / 2f), 1.2f)
            for (g in 1..3) {
                val xG = w * g / 4f
                drawLine(palette.gridLine.copy(alpha = 0.5f), Offset(xG, 0f), Offset(xG, h), 1f)
            }

            val dotR = if (p <= 40) 4.2f else 2.8f
            points.forEach { (x, y) ->
                val px = (x / denom) * w
                val py = h - (y / denom) * h
                val nearCenter = abs(y - p / 2f) < p * 0.12f
                drawCircle(
                    color = if (nearCenter) palette.cyan else palette.gold,
                    radius = dotR,
                    center = Offset(px, py)
                )
            }
        }
    }
}
