package com.example.math

import androidx.compose.runtime.Immutable

@Immutable
class PrimeDataset(
    val limit: Long,
    val exactTotalCount: Long,
    val windowStart: Long,
    val isSegmentedMode: Boolean,
    val primes: LongArray,
    val isPrimeWindow: BooleanArray,
    val smallPrimes: IntArray,
    val smallIsPrime: BooleanArray,
    val multiScaleSamplePrimes: LongArray
) {
    val count: Long get() = exactTotalCount
    val density: Double get() = if (limit > 0L) exactTotalCount.toDouble() / limit.toDouble() else 0.0

    fun isPrimeInWindowOrMillerRabin(n: Long): Boolean {
        if (n < 2L) return false
        if (n < smallIsPrime.size) return smallIsPrime[n.toInt()]
        if (n in windowStart..limit) {
            return isPrimeWindow[(n - windowStart).toInt()]
        }
        return PrimeSieveEngine.isPrime64(n)
    }
}

// --- I. Structural and Distributional Analyses ---

@Immutable
data class MaxGapPoint(
    val prime: Long,
    val gap: Int,
    val cramerBound: Double
)

@Immutable
data class PrimeGapsAnalysis(
    val histogram: List<Pair<Int, Int>>,
    val runningAverage: List<Pair<Float, Float>>,
    val maxGapProgression: List<MaxGapPoint>,
    val meanGap: Double,
    val maxGap: Int,
    val maxGapStartPrime: Long,
    val cramerRatio: Double
)

@Immutable
data class DensityPoint(
    val x: Float,
    val actualDensity: Float,
    val pntDensity: Float,
    val liDensity: Float
)

@Immutable
data class DensityCurveAnalysis(
    val points: List<DensityPoint>,
    val finalActual: Double,
    val finalPnt: Double,
    val finalLi: Double,
    val relativeErrorPct: Double
)

@Immutable
data class SlidingWindowAnalysis(
    val windowWidth: Int,
    val bins: List<Pair<Long, Int>>,
    val meanCount: Double,
    val stdDev: Double,
    val trendSlope: Double,
    val minCount: Int,
    val maxCount: Int
)

// --- II. Residue Class & Modulo Behavior ---

@Immutable
data class ModuloBucket(
    val residue: Int,
    val count: Int,
    val isCoprime: Boolean
)

@Immutable
data class ModuloHistogramAnalysis(
    val modulus: Int,
    val buckets: List<ModuloBucket>,
    val expectedPerCoprime: Double,
    val maxImbalancePct: Double,
    val coprimeClasses: Int,
    val biasNote: String
)

@Immutable
data class QuadraticResidueAnalysis(
    val modulusPrime: Int,
    val quadraticResidues: Set<Int>,
    val qrCount: Int,
    val qnrCount: Int,
    val qrRatio: Double,
    val residueCounts: List<Pair<Int, Int>>
)

// --- III & VIII.22 Geometry & Heatmaps ---

@Immutable
data class GapHeatmapCell(
    val rangeStart: Long,
    val rangeEnd: Long,
    val avgGap: Float,
    val maxGap: Int,
    val primeCount: Int
)

@Immutable
data class ModularChord(
    val fromResidue: Int,
    val toResidue: Int,
    val weight: Int
)

// --- IV. Statistical & Probabilistic Analyses ---

@Immutable
data class EntropyAnalysis(
    val allDigitsEntropy: Double,
    val lastDigitEntropy: Double,
    val maxUniformBits: Double,
    val efficiencyPct: Double,
    val allDigitProbs: List<Pair<Int, Double>>,
    val lastDigitProbs: List<Pair<Int, Double>>
)

@Immutable
data class BenfordDigitRow(
    val digit: Int,
    val actualPct: Double,
    val benfordPct: Double
)

@Immutable
data class BenfordAnalysis(
    val rows: List<BenfordDigitRow>,
    val maxDeviationPct: Double,
    val chiSquare: Double,
    val obeysBenford: Boolean,
    val interpretation: String
)

@Immutable
data class KsPoint(
    val normalizedGap: Float,
    val empiricalCdf: Float,
    val exponentialCdf: Float
)

@Immutable
data class RandomnessTestsAnalysis(
    val ksStatistic: Double,
    val ksCritical95: Double,
    val ksCurve: List<KsPoint>,
    val digitChiSquare: Double,
    val digitChiCritical95: Double,
    val spectralBins: List<Pair<Float, Float>>,
    val spectralPeakFreq: Float,
    val spectralFlatness: Double
)

// --- V. Exploratory & Comparative Analyses ---

@Immutable
data class ConstellationPoint(
    val x: Float,
    val twinDensity: Float,
    val cousinDensity: Float,
    val sexyDensity: Float
)

@Immutable
data class ConstellationDensityAnalysis(
    val twinCount: Int,
    val cousinCount: Int,
    val sexyCount: Int,
    val twinSharePct: Double,
    val cousinSharePct: Double,
    val sexySharePct: Double,
    val decayCurve: List<ConstellationPoint>
)

@Immutable
data class SophieSafePoint(
    val x: Float,
    val sophieDensity: Float,
    val safeDensity: Float
)

@Immutable
data class SophieSafeAnalysis(
    val sophieCount: Int,
    val safeCount: Int,
    val overlapCount: Int,
    val sophieSamples: List<Long>,
    val safeSamples: List<Long>,
    val overlapSamples: List<Long>,
    val decayCurve: List<SophieSafePoint>
)

@Immutable
data class DigitFeatureAnalysis(
    val digitSumHistogram: List<Pair<Int, Int>>,
    val digitFrequency: List<Pair<Int, Int>>,
    val palindromicPrimes: List<Long>,
    val meanDigitSum: Double,
    val mostCommonDigit: Int
)

// --- VI. Cognitive & Complexity Analyses ---

@Immutable
data class KolmogorovAnalysis(
    val indicatorRatio: Double,
    val gapStreamRatio: Double,
    val digitStreamRatio: Double,
    val randomBaselineRatio: Double,
    val periodicBaselineRatio: Double,
    val indicatorRawBytes: Int,
    val indicatorCompressedBytes: Int
)

@Immutable
data class AlgorithmBenchmark(
    val name: String,
    val timeComplexity: String,
    val classTag: String,
    val measuredMicros: Double,
    val relativeCost: Float,
    val summary: String
)

@Immutable
data class LempelZivAnalysis(
    val primeDigitsCount: Int,
    val primeDigitsNormalized: Double,
    val primeGapsCount: Int,
    val primeGapsNormalized: Double,
    val randomNormalized: Double,
    val periodicNormalized: Double,
    val sampleLength: Int
)

// --- VII. Sequence & Generation Analyses ---

@Immutable
data class SuperPrimePoint(
    val n: Int,
    val value: Long,
    val asymptoticApprox: Float
)

@Immutable
data class SuperPrimeAnalysis(
    val count: Int,
    val points: List<SuperPrimePoint>,
    val convexityPositivePct: Double,
    val largestSuperPrime: Long,
    val sampleList: List<Long>
)

@Immutable
data class DigitConstrainedAnalysis(
    val allowedDigits: Set<Int>,
    val count: Int,
    val shareOfPrimesPct: Double,
    val samples: List<Long>,
    val largestMatch: Long?
)

@Immutable
data class BasePropertiesAnalysis(
    val base2Palindromes: List<Long>,
    val base8Palindromes: List<Long>,
    val base10Palindromes: List<Long>,
    val base16Palindromes: List<Long>,
    val dualBase2And10: List<Long>,
    val hammingHistogram: List<Pair<Int, Int>>
)

// --- VIII. Interactive Filtering & Meta-Comparative Tables ---

enum class ResidueFilterMode(val label: String) {
    ANY("Any"),
    QR_ONLY("QR Only"),
    QNR_ONLY("QNR Only")
}

enum class DigitPatternFilter(val label: String) {
    ANY("Any"),
    PALINDROME_10("Base-10 Palindrome"),
    PALINDROME_2("Binary Palindrome"),
    ONLY_ODD_DIGITS("Odd Digits Only"),
    TWIN_PRIME("Twin Prime"),
    SAFE_PRIME("Safe Prime"),
    SOPHIE_GERMAIN("Sophie Germain")
}

@Immutable
data class PrimeFilterQuery(
    val digitLength: Int? = null,
    val minGap: Int = 0,
    val maxGap: Int = 300,
    val moduloN: Int? = null,
    val moduloR: Int? = null,
    val residueModPrime: Int = 7,
    val residueMode: ResidueFilterMode = ResidueFilterMode.ANY,
    val pattern: DigitPatternFilter = DigitPatternFilter.ANY,
    val containsSubstring: String = ""
)

@Immutable
data class FilteredPrimeItem(
    val value: Long,
    val gapToNext: Int,
    val digitLength: Int,
    val digitSum: Int,
    val isTwin: Boolean,
    val isSafe: Boolean,
    val isSophieGermain: Boolean,
    val isPalindrome10: Boolean,
    val isPalindrome2: Boolean,
    val hammingWeight: Int
)

@Immutable
data class MetaFamilyRow(
    val family: String,
    val count: Long,
    val densityLabel: String,
    val mod4Summary: String,
    val maxGapLabel: String,
    val meanDigitSum: String,
    val highlight: String
)

@Immutable
data class AnalysisMatrixRow(
    val analysisType: String,
    val chapter: String,
    val visual: Boolean,
    val metric: Boolean,
    val interpretable: String,
    val usefulInMl: Boolean,
    val targetTabIndex: Int
)
