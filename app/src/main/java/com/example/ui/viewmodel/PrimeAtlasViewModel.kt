package com.example.ui.viewmodel

import android.app.Application
import androidx.compose.runtime.Immutable
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.NotebookEntry
import com.example.data.ResearchNotebookRepository
import com.example.math.AlgebraicNumberTheoryEngine
import com.example.math.AlgorithmBenchmark
import com.example.math.AnalysisMatrixRow
import com.example.math.AnalyticNumberTheoryEngine
import com.example.math.ArithmeticProgressionResult
import com.example.math.BasePropertiesAnalysis
import com.example.math.BenfordAnalysis
import com.example.math.ComputationalAndConjectureEngine
import com.example.math.ConjectureTestReport
import com.example.math.ConstellationDensityAnalysis
import com.example.math.ConstellationPatternResult
import com.example.math.CyclotomicResult
import com.example.math.DensityCurveAnalysis
import com.example.math.DigitConstrainedAnalysis
import com.example.math.DigitFeatureAnalysis
import com.example.math.EllipticCurveResult
import com.example.math.EntropyAnalysis
import com.example.math.FactorizationMethodResult
import com.example.math.FilteredPrimeItem
import com.example.math.GapHeatmapCell
import com.example.math.GoldbachResult
import com.example.math.KolmogorovAnalysis
import com.example.math.LatticePrimePoint
import com.example.math.LempelZivAnalysis
import com.example.math.MetaFamilyRow
import com.example.math.ModularChord
import com.example.math.ModularLabResult
import com.example.math.ModuloHistogramAnalysis
import com.example.math.MultiplicativeResult
import com.example.math.PAdicResult
import com.example.math.PntLabResult
import com.example.math.PrimeDataset
import com.example.math.PrimeFilterQuery
import com.example.math.PrimeGapsAnalysis
import com.example.math.PrimeSieveEngine
import com.example.math.PrimeStatsAndFamiliesEngine
import com.example.math.PseudoprimeLabResult
import com.example.math.QuadraticFieldResult
import com.example.math.QuadraticResidueAnalysis
import com.example.math.RandomnessTestsAnalysis
import com.example.math.RecurrencePrimeEntry
import com.example.math.SieveBenchmarkRow
import com.example.math.SlidingWindowAnalysis
import com.example.math.SophieSafeAnalysis
import com.example.math.SuperPrimeAnalysis
import com.example.math.ZetaExplorerResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@Immutable
data class PrimeAtlasUiState(
    val upperBoundN: Long = 10_000L,
    val isComputing: Boolean = true,
    val darkTheme: Boolean = true,
    val selectedTab: Int = 0,
    val dataset: PrimeDataset = PrimeSieveEngine.generateDataset(1_000L),

    // Original interactive controls
    val windowWidth: Int = 200,
    val moduloN: Int = 4,
    val quadraticModPrime: Int = 7,
    val modularPlotMod: Int = 12,
    val allowedDigits: Set<Int> = setOf(1, 3, 7, 9),
    val selectedBase: Int = 2,
    val selectedHammingWeight: Int? = null,
    val filterQuery: PrimeFilterQuery = PrimeFilterQuery(),

    // Original computed payloads (23 analyses)
    val gaps: PrimeGapsAnalysis? = null,
    val density: DensityCurveAnalysis? = null,
    val slidingWindows: SlidingWindowAnalysis? = null,
    val moduloHistogram: ModuloHistogramAnalysis? = null,
    val quadraticResidues: QuadraticResidueAnalysis? = null,
    val modularChords: List<ModularChord> = emptyList(),
    val gapHeatmap: List<GapHeatmapCell> = emptyList(),
    val entropy: EntropyAnalysis? = null,
    val benford: BenfordAnalysis? = null,
    val randomness: RandomnessTestsAnalysis? = null,
    val constellations: ConstellationDensityAnalysis? = null,
    val sophieSafe: SophieSafeAnalysis? = null,
    val digitFeatures: DigitFeatureAnalysis? = null,
    val kolmogorov: KolmogorovAnalysis? = null,
    val benchmarks: List<AlgorithmBenchmark> = emptyList(),
    val isBenchmarking: Boolean = false,
    val lempelZiv: LempelZivAnalysis? = null,
    val superPrimes: SuperPrimeAnalysis? = null,
    val digitConstrained: DigitConstrainedAnalysis? = null,
    val baseProperties: BasePropertiesAnalysis? = null,
    val filteredTotalCount: Int = 0,
    val filteredItems: List<FilteredPrimeItem> = emptyList(),
    val metaTable: List<MetaFamilyRow> = emptyList(),
    val evaluationMatrix: List<AnalysisMatrixRow> = PrimeStatsAndFamiliesEngine.getAnalysisEvaluationMatrix(),

    // --- NEW: Analytic Number Theory (Features #1, #2, #3, #6, #7, #17) ---
    val pntLab: PntLabResult? = null,
    val apA: Int = 4,
    val apB: Int = 1,
    val arithmeticProgression: ArithmeticProgressionResult? = null,
    val zetaZeroCount: Int = 10,
    val zetaExplorer: ZetaExplorerResult? = null,
    val multiplicativeLimit: Int = 1_000,
    val multiplicativeResult: MultiplicativeResult? = null,

    // --- NEW: Algebraic Number Theory (Features #8, #9, #10, #11, #12, #18, #21, #22, #27) ---
    val modA: Long = 5L,
    val modE: Long = 11L,
    val modP: Int = 29,
    val modQ: Int = 17,
    val modularLab: ModularLabResult? = null,
    val gaussianPrimes: List<LatticePrimePoint> = emptyList(),
    val eisensteinPrimes: List<LatticePrimePoint> = emptyList(),
    val quadFieldD: Int = -23,
    val quadraticField: QuadraticFieldResult? = null,
    val ecA: Int = 1,
    val ecB: Int = 1,
    val ecP: Int = 37,
    val ellipticCurve: EllipticCurveResult? = null,
    val padicP: Int = 5,
    val padicN: Long = 350L,
    val padicTargetA: Long = 6L,
    val pAdicResult: PAdicResult? = null,
    val fibPrimes: List<RecurrencePrimeEntry> = emptyList(),
    val lucasPrimes: List<RecurrencePrimeEntry> = emptyList(),
    val cyclotomicN: Int = 12,
    val cyclotomicResult: CyclotomicResult? = null,

    // --- NEW: Computational, Goldbach, Constellations, Sieves, Factoring, Pseudoprimes (#4, #5, #14, #15, #19, #20) ---
    val goldbachTarget: Int = 100,
    val goldbachResult: GoldbachResult? = null,
    val constellationOffsets: List<Int> = listOf(0, 2, 6),
    val constellationPattern: ConstellationPatternResult? = null,
    val factorTargetN: Long = 1_040_399L,
    val factorizationResults: List<FactorizationMethodResult> = emptyList(),
    val isFactoring: Boolean = false,
    val sieveBenchLimit: Int = 50_000,
    val sieveBenchmarks: List<SieveBenchmarkRow> = emptyList(),
    val isSieveBenchmarking: Boolean = false,
    val pseudoprimeLab: PseudoprimeLabResult? = null,

    // --- NEW: 10-Conjecture Lab & Research Notebook ---
    val conjectureBound: Int = 5_000,
    val polignacGap: Int = 6,
    val isTestingConjectures: Boolean = false,
    val conjectureReports: List<ConjectureTestReport> = emptyList(),
    val notebookEntries: List<NotebookEntry> = emptyList(),
    val lastSavedBanner: String? = null
)

class PrimeAtlasViewModel(application: Application) : AndroidViewModel(application) {

    private val notebookRepo = ResearchNotebookRepository(application)
    private val _uiState = MutableStateFlow(PrimeAtlasUiState())
    val uiState: StateFlow<PrimeAtlasUiState> = _uiState.asStateFlow()

    private var computeJob: Job? = null
    private var conjectureJob: Job? = null

    init {
        viewModelScope.launch(Dispatchers.IO) {
            val saved = notebookRepo.loadEntries()
            _uiState.update { it.copy(notebookEntries = saved) }
        }
        recomputeAll(limit = 10_000L)
        initializeExtendedLabs()
    }

    fun selectTab(index: Int) {
        _uiState.update { it.copy(selectedTab = index.coerceIn(0, 4)) }
    }

    fun toggleTheme() {
        _uiState.update { it.copy(darkTheme = !it.darkTheme) }
    }

    fun setUpperBound(newLimit: Long) {
        val clamped = newLimit.coerceIn(PrimeSieveEngine.MIN_UPPER_BOUND, PrimeSieveEngine.MAX_UPPER_BOUND)
        if (clamped == _uiState.value.upperBoundN && !_uiState.value.isComputing) return
        recomputeAll(clamped)
    }

    fun setWindowWidth(width: Int) {
        _uiState.update { it.copy(windowWidth = width) }
        val ds = _uiState.value.dataset
        viewModelScope.launch(Dispatchers.Default) {
            val win = PrimeSieveEngine.computeSlidingWindows(ds, width)
            _uiState.update { it.copy(slidingWindows = win) }
        }
    }

    fun setModuloN(m: Int) {
        _uiState.update { it.copy(moduloN = m) }
        val ds = _uiState.value.dataset
        viewModelScope.launch(Dispatchers.Default) {
            val hist = PrimeSieveEngine.computeModuloHistogram(ds, m)
            _uiState.update { it.copy(moduloHistogram = hist) }
        }
    }

    fun setQuadraticModPrime(p: Int) {
        _uiState.update { it.copy(quadraticModPrime = p) }
        val ds = _uiState.value.dataset
        viewModelScope.launch(Dispatchers.Default) {
            val qr = PrimeSieveEngine.computeQuadraticResidues(ds, p)
            _uiState.update { it.copy(quadraticResidues = qr) }
        }
    }

    fun setModularPlotMod(m: Int) {
        _uiState.update { it.copy(modularPlotMod = m) }
        val ds = _uiState.value.dataset
        viewModelScope.launch(Dispatchers.Default) {
            val chords = PrimeSieveEngine.computeModularChords(ds, m)
            _uiState.update { it.copy(modularChords = chords) }
        }
    }

    fun toggleAllowedDigit(digit: Int) {
        val current = _uiState.value.allowedDigits
        val next = if (digit in current) current - digit else current + digit
        updateAllowedDigits(next)
    }

    fun setAllowedDigitPreset(digits: Set<Int>) {
        updateAllowedDigits(digits)
    }

    private fun updateAllowedDigits(digits: Set<Int>) {
        _uiState.update { it.copy(allowedDigits = digits) }
        val ds = _uiState.value.dataset
        viewModelScope.launch(Dispatchers.Default) {
            val constrained = PrimeStatsAndFamiliesEngine.computeDigitConstrained(ds, digits)
            _uiState.update { it.copy(digitConstrained = constrained) }
        }
    }

    fun setSelectedBase(base: Int) {
        _uiState.update { it.copy(selectedBase = base) }
    }

    fun setSelectedHammingWeight(weight: Int?) {
        _uiState.update { it.copy(selectedHammingWeight = weight) }
    }

    fun updateFilterQuery(transform: (PrimeFilterQuery) -> PrimeFilterQuery) {
        val next = transform(_uiState.value.filterQuery)
        _uiState.update { it.copy(filterQuery = next) }
        val ds = _uiState.value.dataset
        viewModelScope.launch(Dispatchers.Default) {
            val (count, items) = PrimeStatsAndFamiliesEngine.filterPrimes(ds, next)
            _uiState.update { it.copy(filteredTotalCount = count, filteredItems = items) }
        }
    }

    fun resetFilters() {
        updateFilterQuery { PrimeFilterQuery() }
    }

    fun runLiveBenchmark() {
        if (_uiState.value.isBenchmarking) return
        val limit = _uiState.value.upperBoundN
        _uiState.update { it.copy(isBenchmarking = true) }
        viewModelScope.launch(Dispatchers.Default) {
            val benches = PrimeStatsAndFamiliesEngine.runAlgorithmBenchmarks(limit)
            _uiState.update { it.copy(benchmarks = benches, isBenchmarking = false) }
        }
    }

    // --- Analytic Controls ---

    fun setArithmeticProgression(a: Int, b: Int) {
        val safeA = a.coerceIn(2, 60)
        val safeB = ((b % safeA) + safeA) % safeA
        _uiState.update { it.copy(apA = safeA, apB = safeB) }
        val ds = _uiState.value.dataset
        viewModelScope.launch(Dispatchers.Default) {
            val res = AnalyticNumberTheoryEngine.computeArithmeticProgression(ds, safeA, safeB)
            _uiState.update { it.copy(arithmeticProgression = res) }
        }
    }

    fun setZetaZeroCount(count: Int) {
        val clamped = count.coerceIn(1, AnalyticNumberTheoryEngine.KNOWN_ZETA_ZEROS.size)
        _uiState.update { it.copy(zetaZeroCount = clamped) }
        viewModelScope.launch(Dispatchers.Default) {
            val res = AnalyticNumberTheoryEngine.computeZetaExplorer(clamped)
            _uiState.update { it.copy(zetaExplorer = res) }
        }
    }

    fun setMultiplicativeLimit(limit: Int) {
        val clamped = limit.coerceIn(100, 2_000)
        _uiState.update { it.copy(multiplicativeLimit = clamped) }
        viewModelScope.launch(Dispatchers.Default) {
            val res = AnalyticNumberTheoryEngine.computeMultiplicativeFunctions(clamped)
            _uiState.update { it.copy(multiplicativeResult = res) }
        }
    }

    // --- Algebraic Controls ---

    fun updateModularLab(a: Long, e: Long, p: Int, q: Int) {
        _uiState.update { it.copy(modA = a, modE = e, modP = p, modQ = q) }
        viewModelScope.launch(Dispatchers.Default) {
            val res = AlgebraicNumberTheoryEngine.computeModularLab(a, e, p, q)
            _uiState.update { it.copy(modularLab = res) }
        }
    }

    fun selectQuadraticField(d: Int) {
        _uiState.update { it.copy(quadFieldD = d) }
        viewModelScope.launch(Dispatchers.Default) {
            val res = AlgebraicNumberTheoryEngine.analyzeQuadraticField(d)
            _uiState.update { it.copy(quadraticField = res) }
        }
    }

    fun updateEllipticCurve(a: Int, b: Int, p: Int) {
        _uiState.update { it.copy(ecA = a, ecB = b, ecP = p) }
        viewModelScope.launch(Dispatchers.Default) {
            val res = AlgebraicNumberTheoryEngine.analyzeEllipticCurve(a, b, p)
            _uiState.update { it.copy(ellipticCurve = res) }
        }
    }

    fun updatePAdic(p: Int, n: Long, targetA: Long) {
        _uiState.update { it.copy(padicP = p, padicN = n, padicTargetA = targetA) }
        viewModelScope.launch(Dispatchers.Default) {
            val res = AlgebraicNumberTheoryEngine.analyzePAdic(p, n, targetA)
            _uiState.update { it.copy(pAdicResult = res) }
        }
    }

    fun selectCyclotomicN(n: Int) {
        val clamped = n.coerceIn(1, 30)
        _uiState.update { it.copy(cyclotomicN = clamped) }
        viewModelScope.launch(Dispatchers.Default) {
            val res = AlgebraicNumberTheoryEngine.computeCyclotomicPolynomial(clamped)
            _uiState.update { it.copy(cyclotomicResult = res) }
        }
    }

    // --- Computational Controls (Goldbach, Constellations, Factoring, Sieves) ---

    fun setGoldbachTarget(evenTarget: Int) {
        val safeEven = ((evenTarget.coerceIn(4, 100_000)) / 2) * 2
        _uiState.update { it.copy(goldbachTarget = safeEven) }
        viewModelScope.launch(Dispatchers.Default) {
            val res = ComputationalAndConjectureEngine.computeGoldbachLab(safeEven, 2_000)
            _uiState.update { it.copy(goldbachResult = res) }
        }
    }

    fun setConstellationOffsets(offsets: List<Int>) {
        val cleaned = (listOf(0) + offsets.filter { it >= 0 }).distinct().sorted()
        _uiState.update { it.copy(constellationOffsets = cleaned) }
        val ds = _uiState.value.dataset
        viewModelScope.launch(Dispatchers.Default) {
            val res = ComputationalAndConjectureEngine.analyzeConstellation(ds, cleaned)
            _uiState.update { it.copy(constellationPattern = res) }
        }
    }

    fun runFactorization(targetN: Long) {
        val clamped = targetN.coerceIn(4L, 1_000_000_000_000L)
        _uiState.update { it.copy(factorTargetN = clamped, isFactoring = true) }
        viewModelScope.launch(Dispatchers.Default) {
            val res = ComputationalAndConjectureEngine.runFactorizationLab(clamped)
            _uiState.update { it.copy(factorizationResults = res, isFactoring = false) }
        }
    }

    fun runSieveBenchmarks(limit: Int = _uiState.value.sieveBenchLimit) {
        val clamped = limit.coerceIn(5_000, 100_000)
        _uiState.update { it.copy(sieveBenchLimit = clamped, isSieveBenchmarking = true) }
        viewModelScope.launch(Dispatchers.Default) {
            val res = ComputationalAndConjectureEngine.runSieveBenchmarks(clamped)
            _uiState.update { it.copy(sieveBenchmarks = res, isSieveBenchmarking = false) }
        }
    }

    // --- Conjecture Lab & Research Notebook Controls ---

    fun runConjectureTests(bound: Int = _uiState.value.conjectureBound, polignacGap: Int = _uiState.value.polignacGap) {
        val clampedBound = bound.coerceIn(200, 20_000)
        val clampedGap = ((polignacGap.coerceIn(2, 60)) / 2) * 2
        conjectureJob?.cancel()
        _uiState.update {
            it.copy(
                conjectureBound = clampedBound,
                polignacGap = clampedGap,
                isTestingConjectures = true
            )
        }
        conjectureJob = viewModelScope.launch(Dispatchers.Default) {
            val reports = ComputationalAndConjectureEngine.runAllConjectureTests(clampedBound, clampedGap)
            _uiState.update { it.copy(conjectureReports = reports, isTestingConjectures = false) }
        }
    }

    fun saveNotebookEntry(
        module: String,
        title: String,
        parameters: String,
        formula: String,
        resultSummary: String,
        notes: String = ""
    ) {
        val entry = NotebookEntry(
            module = module,
            title = title,
            parameters = parameters,
            formula = formula,
            resultSummary = resultSummary,
            notes = notes
        )
        val updated = listOf(entry) + _uiState.value.notebookEntries
        _uiState.update { it.copy(notebookEntries = updated, lastSavedBanner = "Saved \"$title\" to Research Notebook") }
        viewModelScope.launch(Dispatchers.IO) {
            notebookRepo.saveEntries(updated)
        }
    }

    fun deleteNotebookEntry(id: String) {
        val updated = _uiState.value.notebookEntries.filterNot { it.id == id }
        _uiState.update { it.copy(notebookEntries = updated) }
        viewModelScope.launch(Dispatchers.IO) {
            notebookRepo.saveEntries(updated)
        }
    }

    fun clearSavedBanner() {
        _uiState.update { it.copy(lastSavedBanner = null) }
    }

    fun buildNotebookMarkdownReport(): String {
        val snap = _uiState.value
        return notebookRepo.buildMarkdownReport(
            entries = snap.notebookEntries,
            currentLimitLabel = PrimeSieveEngine.formatCompact(snap.upperBoundN)
        )
    }

    private fun initializeExtendedLabs() {
        viewModelScope.launch(Dispatchers.Default) {
            val snap = _uiState.value
            val zeta = AnalyticNumberTheoryEngine.computeZetaExplorer(snap.zetaZeroCount)
            val mult = AnalyticNumberTheoryEngine.computeMultiplicativeFunctions(snap.multiplicativeLimit)
            val modLab = AlgebraicNumberTheoryEngine.computeModularLab(snap.modA, snap.modE, snap.modP, snap.modQ)
            val gaussian = AlgebraicNumberTheoryEngine.generateGaussianPrimes(22)
            val eisenstein = AlgebraicNumberTheoryEngine.generateEisensteinPrimes(16)
            val qField = AlgebraicNumberTheoryEngine.analyzeQuadraticField(snap.quadFieldD)
            val ec = AlgebraicNumberTheoryEngine.analyzeEllipticCurve(snap.ecA, snap.ecB, snap.ecP)
            val padic = AlgebraicNumberTheoryEngine.analyzePAdic(snap.padicP, snap.padicN, snap.padicTargetA)
            val (fibs, lucas) = AlgebraicNumberTheoryEngine.computeFibonacciAndLucasPrimes()
            val cyclo = AlgebraicNumberTheoryEngine.computeCyclotomicPolynomial(snap.cyclotomicN)
            val goldbach = ComputationalAndConjectureEngine.computeGoldbachLab(snap.goldbachTarget, 2_000)
            val factoring = ComputationalAndConjectureEngine.runFactorizationLab(snap.factorTargetN)
            val sieves = ComputationalAndConjectureEngine.runSieveBenchmarks(snap.sieveBenchLimit)
            val pseudo = ComputationalAndConjectureEngine.computePseudoprimeAndSpecialLab(15_000)
            val conjectures = ComputationalAndConjectureEngine.runAllConjectureTests(snap.conjectureBound, snap.polignacGap)

            _uiState.update {
                it.copy(
                    zetaExplorer = zeta,
                    multiplicativeResult = mult,
                    modularLab = modLab,
                    gaussianPrimes = gaussian,
                    eisensteinPrimes = eisenstein,
                    quadraticField = qField,
                    ellipticCurve = ec,
                    pAdicResult = padic,
                    fibPrimes = fibs,
                    lucasPrimes = lucas,
                    cyclotomicResult = cyclo,
                    goldbachResult = goldbach,
                    factorizationResults = factoring,
                    sieveBenchmarks = sieves,
                    pseudoprimeLab = pseudo,
                    conjectureReports = conjectures
                )
            }
        }
    }

    private fun recomputeAll(limit: Long) {
        computeJob?.cancel()
        val snap = _uiState.value
        _uiState.update { it.copy(upperBoundN = limit, isComputing = true) }

        computeJob = viewModelScope.launch(Dispatchers.Default) {
            val ds = PrimeSieveEngine.generateDataset(limit)
            val gaps = PrimeSieveEngine.computePrimeGaps(ds)
            val density = PrimeSieveEngine.computeCumulativeDensity(ds)
            val pntLab = AnalyticNumberTheoryEngine.computePntLab(ds)
            val ap = AnalyticNumberTheoryEngine.computeArithmeticProgression(ds, snap.apA, snap.apB)
            val sliding = PrimeSieveEngine.computeSlidingWindows(ds, snap.windowWidth)
            val modHist = PrimeSieveEngine.computeModuloHistogram(ds, snap.moduloN)
            val qr = PrimeSieveEngine.computeQuadraticResidues(ds, snap.quadraticModPrime)
            val chords = PrimeSieveEngine.computeModularChords(ds, snap.modularPlotMod)
            val heatmap = PrimeSieveEngine.computeGapHeatmap(ds, 64)

            val entropy = PrimeStatsAndFamiliesEngine.computeDigitEntropy(ds)
            val benford = PrimeStatsAndFamiliesEngine.computeBenfordAnalysis(ds)
            val randomness = PrimeStatsAndFamiliesEngine.computeRandomnessTests(ds)
            val constellations = PrimeStatsAndFamiliesEngine.computeConstellationDensity(ds)
            val customConstellation = ComputationalAndConjectureEngine.analyzeConstellation(ds, snap.constellationOffsets)
            val sophieSafe = PrimeStatsAndFamiliesEngine.computeSophieSafe(ds)
            val digitFeatures = PrimeStatsAndFamiliesEngine.computeDigitFeatures(ds)
            val kolmogorov = PrimeStatsAndFamiliesEngine.computeKolmogorov(ds)
            val benchmarks = PrimeStatsAndFamiliesEngine.runAlgorithmBenchmarks(limit)
            val lz = PrimeStatsAndFamiliesEngine.computeLempelZiv(ds)
            val superPrimes = PrimeStatsAndFamiliesEngine.computeSuperPrimes(ds)
            val constrained = PrimeStatsAndFamiliesEngine.computeDigitConstrained(ds, snap.allowedDigits)
            val baseProps = PrimeStatsAndFamiliesEngine.computeBaseProperties(ds)
            val (filteredCount, filteredItems) = PrimeStatsAndFamiliesEngine.filterPrimes(ds, snap.filterQuery)
            val meta = PrimeStatsAndFamiliesEngine.computeMetaComparativeTable(ds)

            _uiState.update {
                it.copy(
                    isComputing = false,
                    dataset = ds,
                    gaps = gaps,
                    density = density,
                    pntLab = pntLab,
                    arithmeticProgression = ap,
                    slidingWindows = sliding,
                    moduloHistogram = modHist,
                    quadraticResidues = qr,
                    modularChords = chords,
                    gapHeatmap = heatmap,
                    entropy = entropy,
                    benford = benford,
                    randomness = randomness,
                    constellations = constellations,
                    constellationPattern = customConstellation,
                    sophieSafe = sophieSafe,
                    digitFeatures = digitFeatures,
                    kolmogorov = kolmogorov,
                    benchmarks = benchmarks,
                    lempelZiv = lz,
                    superPrimes = superPrimes,
                    digitConstrained = constrained,
                    baseProperties = baseProps,
                    filteredTotalCount = filteredCount,
                    filteredItems = filteredItems,
                    metaTable = meta
                )
            }
        }
    }
}
