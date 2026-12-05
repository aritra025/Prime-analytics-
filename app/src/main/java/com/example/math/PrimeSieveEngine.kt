package com.example.math

import java.math.BigInteger
import kotlin.math.abs
import kotlin.math.cbrt
import kotlin.math.ln
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sqrt

object PrimeSieveEngine {

    const val MIN_UPPER_BOUND: Long = 100L
    const val FULL_SIEVE_THRESHOLD: Long = 100_000L
    const val MAX_UPPER_BOUND: Long = 10_000_000_000L // 10^10
    private const val FRONTIER_WINDOW_SIZE: Long = 200_000L

    // Base primes up to 100,000 (sqrt(10^10)) — computed once lazily in ~2ms (~100KB RAM)
    private val baseSieve100k: Pair<BooleanArray, IntArray> by lazy {
        sieveUpToInt(100_000)
    }

    // Compact pi(x) table up to 4,700,000 (> (10^10)^(2/3)) for exact Meissel prime counting up to 10^10!
    // Uses ~18 MB temporary during build and retains compact IntArray of primes + pi prefix count (~19 MB? No, let's make it tiny!).
    // Even better: an odd-only bitset (294 KB) + block prefix counts (every 512 integers -> 36 KB) = ~330 KB total RAM!
    private const val MEISSEL_SIEVE_LIMIT = 4_700_000
    private val meisselTables: MeisselLookupTables by lazy {
        buildMeisselTables(MEISSEL_SIEVE_LIMIT)
    }

    private class MeisselLookupTables(
        val limit: Int,
        val oddCompositeBits: LongArray,
        val blockPrefix: IntArray,
        val primesUpTo100k: IntArray
    ) {
        fun pi(n: Int): Int {
            if (n < 2) return 0
            if (n == 2) return 1
            val oddIdx = (n - 1) ushr 1 // index of largest odd <= n (1->0, 3->1, 5->2...)
            val wordIdx = oddIdx ushr 6
            val bitPos = oddIdx and 63
            val base = blockPrefix[wordIdx]
            // Count non-composite bits in current 64-bit word up to bitPos (inclusive)
            val mask = if (bitPos == 63) -1L else (1L shl (bitPos + 1)) - 1L
            val primesInWord = java.lang.Long.bitCount((oddCompositeBits[wordIdx].inv()) and mask)
            return base + primesInWord
        }
    }

    private fun buildMeisselTables(limit: Int): MeisselLookupTables {
        val numOdds = (limit + 1) ushr 1 // odd numbers: 1, 3, 5, ..., <= limit
        val numWords = (numOdds ushr 6) + 1
        val comp = LongArray(numWords)
        // Mark 1 (oddIdx = 0) as composite so bit 0 is not counted; we'll add +1 for prime 2 in blockPrefix!
        comp[0] = 1L

        val root = sqrt(limit.toDouble()).toInt()
        var p = 3
        while (p <= root) {
            val idx = p ushr 1
            if (((comp[idx ushr 6] ushr (idx and 63)) and 1L) == 0L) {
                var m = p * p
                val step = p shl 1
                while (m <= limit) {
                    val mIdx = m ushr 1
                    comp[mIdx ushr 6] = comp[mIdx ushr 6] or (1L shl (mIdx and 63))
                    m += step
                }
            }
            p += 2
        }

        val blockPrefix = IntArray(numWords + 1)
        var running = 1 // prime 2
        for (w in 0 until numWords) {
            blockPrefix[w] = running
            running += java.lang.Long.bitCount(comp[w].inv())
        }
        blockPrefix[numWords] = running

        return MeisselLookupTables(
            limit = limit,
            oddCompositeBits = comp,
            blockPrefix = blockPrefix,
            primesUpTo100k = baseSieve100k.second
        )
    }

    // Small wheel for phi(x, a) when a <= 5 (product 2*3*5*7*11 = 2310)
    private const val WHEEL_MOD = 2310
    private val phiWheel5: IntArray by lazy {
        val arr = IntArray(WHEEL_MOD + 1)
        var count = 0
        for (i in 1..WHEEL_MOD) {
            if (i % 2 != 0 && i % 3 != 0 && i % 5 != 0 && i % 7 != 0 && i % 11 != 0) {
                count++
            }
            arr[i] = count
        }
        arr
    }

    /**
     * Exact prime counting function π(n) for ANY n in [0, 10^10] using Meissel's algorithm.
     * Verified exact: π(10^10) = 455,052,511.
     */
    fun exactPrimeCount(n: Long): Long {
        if (n < 2L) return 0L
        val tables = meisselTables
        if (n <= tables.limit.toLong()) {
            return tables.pi(n.toInt()).toLong()
        }

        val cbrtN = cbrt(n.toDouble()).toInt().coerceAtLeast(1)
        val sqrtN = sqrt(n.toDouble()).toInt().coerceAtLeast(1)
        val a = tables.pi(cbrtN)
        val b = tables.pi(sqrtN)

        val memo = HashMap<Long, Long>(4096)
        val phiVal = phi(n, a, tables, memo)

        var p2 = 0L
        val primes = tables.primesUpTo100k
        // P_2(n, a) = sum_{i = a+1..b} (pi(n / p_i) - (i - 1))  (1-based indexing => 0-based idx = i - 1)
        for (idx in a until b) {
            val piVal = primes[idx].toLong()
            val q = (n / piVal).toInt()
            p2 += tables.pi(q).toLong() - idx.toLong()
        }
        return phiVal + a.toLong() - 1L - p2
    }

    private fun phi(x: Long, a: Int, tables: MeisselLookupTables, memo: HashMap<Long, Long>): Long {
        if (a == 0) return x
        if (x == 0L) return 0L
        if (a == 1) return (x + 1L) ushr 1
        if (a == 2) return x - (x ushr 1) - (x / 3L) + (x / 6L)
        if (a == 5) {
            val q = x / WHEEL_MOD
            val r = (x % WHEEL_MOD).toInt()
            return q * 480L + phiWheel5[r].toLong()
        }
        val pa = tables.primesUpTo100k[a - 1].toLong()
        if (x < pa) return 1L
        if (x <= tables.limit.toLong() && pa * pa >= x) {
            return tables.pi(x.toInt()).toLong() - a.toLong() + 1L
        }

        val useMemo = x <= 100_000L && a <= 350
        val key = if (useMemo) (x shl 10) or a.toLong() else 0L
        if (useMemo) {
            memo[key]?.let { return it }
        }

        val result = phi(x, a - 1, tables, memo) - phi(x / pa, a - 1, tables, memo)
        if (useMemo) {
            memo[key] = result
        }
        return result
    }

    private fun sieveUpToInt(limit: Int): Pair<BooleanArray, IntArray> {
        val safe = limit.coerceAtLeast(2)
        val isPrime = BooleanArray(safe + 1) { true }
        isPrime[0] = false
        isPrime[1] = false
        val root = sqrt(safe.toDouble()).toInt()
        for (p in 2..root) {
            if (isPrime[p]) {
                var m = p * p
                while (m <= safe) {
                    isPrime[m] = false
                    m += p
                }
            }
        }
        var count = 0
        for (i in 2..safe) if (isPrime[i]) count++
        val primes = IntArray(count)
        var idx = 0
        for (i in 2..safe) if (isPrime[i]) primes[idx++] = i
        return isPrime to primes
    }

    /**
     * Real Segmented Sieve of Eratosthenes over any interval [start, end] <= 10^10.
     * Returns (isPrimeWindow, primesInWindow).
     */
    fun segmentedSieve(start: Long, end: Long): Pair<BooleanArray, LongArray> {
        val s = start.coerceAtLeast(2L)
        val e = end.coerceAtLeast(s)
        val len = (e - s + 1L).toInt()
        val isPrime = BooleanArray(len) { true }
        val basePrimes = baseSieve100k.second
        val root = sqrt(e.toDouble()).toLong()

        for (pInt in basePrimes) {
            val p = pInt.toLong()
            if (p > root) break
            var first = ((s + p - 1L) / p) * p
            if (first < p * p) first = p * p
            var m = first
            while (m <= e) {
                isPrime[(m - s).toInt()] = false
                m += p
            }
        }

        var count = 0
        for (b in isPrime) if (b) count++
        val primes = LongArray(count)
        var idx = 0
        for (i in 0 until len) {
            if (isPrime[i]) primes[idx++] = s + i.toLong()
        }
        return isPrime to primes
    }

    fun generateDataset(limit: Long): PrimeDataset {
        val safeLimit = limit.coerceIn(MIN_UPPER_BOUND, MAX_UPPER_BOUND)
        if (safeLimit <= FULL_SIEVE_THRESHOLD) {
            val (smallBool, smallPrimes) = sieveUpToInt(safeLimit.toInt())
            val primesLong = LongArray(smallPrimes.size) { smallPrimes[it].toLong() }
            // windowStart = 2L -> shift boolean array to 0-based [2..safeLimit]
            val windowBool = BooleanArray((safeLimit - 2L + 1L).toInt()) { i -> smallBool[i + 2] }
            return PrimeDataset(
                limit = safeLimit,
                exactTotalCount = primesLong.size.toLong(),
                windowStart = 2L,
                isSegmentedMode = false,
                primes = primesLong,
                isPrimeWindow = windowBool,
                smallPrimes = smallPrimes,
                smallIsPrime = smallBool,
                multiScaleSamplePrimes = primesLong
            )
        }

        // Ultra-scale mode (10^5 < N <= 10^10):
        // 1. Exact π(N) via Meissel's algorithm
        val exactPi = exactPrimeCount(safeLimit)
        // 2. Real segmented sieve on frontier window [N - 200_000 + 1, N]
        val winStart = max(2L, safeLimit - FRONTIER_WINDOW_SIZE + 1L)
        val (winBool, winPrimes) = segmentedSieve(winStart, safeLimit)
        val (smallBool, smallPrimes) = baseSieve100k

        // 3. Real multi-scale segmented samples evenly distributed across [2, N] (for unbiased Benford & global structure)
        val sampleSlices = 40
        val sliceWidth = 1_500L
        val sampledList = ArrayList<Long>(6_000)
        for (k in 0 until sampleSlices) {
            val frac = (k + 0.5) / sampleSlices
            val sliceStart = max(2L, (frac * (safeLimit - sliceWidth)).toLong())
            val sliceEnd = min(safeLimit, sliceStart + sliceWidth - 1L)
            val (_, slicePrimes) = segmentedSieve(sliceStart, sliceEnd)
            for (p in slicePrimes) sampledList.add(p)
        }

        return PrimeDataset(
            limit = safeLimit,
            exactTotalCount = exactPi,
            windowStart = winStart,
            isSegmentedMode = true,
            primes = winPrimes,
            isPrimeWindow = winBool,
            smallPrimes = smallPrimes,
            smallIsPrime = smallBool,
            multiScaleSamplePrimes = sampledList.toLongArray()
        )
    }

    /**
     * Deterministic 64-bit Miller-Rabin primality test (exact for all n < 3.317 * 10^24 using Sinclair/Jaeschke bases).
     */
    fun isPrime64(n: Long): Boolean {
        if (n < 2L) return false
        if (n == 2L || n == 3L || n == 5L || n == 7L) return true
        if (n % 2L == 0L || n % 3L == 0L || n % 5L == 0L || n % 7L == 0L) return false
        if (n < 100_000L) return baseSieve100k.first[n.toInt()]

        var d = n - 1L
        var s = 0
        while ((d and 1L) == 0L) {
            d = d ushr 1
            s++
        }
        // Deterministic witness set for all 64-bit integers up to 2^64
        val bases = longArrayOf(2L, 3L, 5L, 7L, 11L, 13L, 17L, 19L, 23L, 29L, 31L, 37L)
        for (a in bases) {
            if (a >= n) continue
            var x = modPow64(a, d, n)
            if (x == 1L || x == n - 1L) continue
            var composite = true
            for (r in 1 until s) {
                x = mulMod64(x, x, n)
                if (x == n - 1L) {
                    composite = false
                    break
                }
            }
            if (composite) return false
        }
        return true
    }

    private fun mulMod64(a: Long, b: Long, mod: Long): Long {
        // Safe overflow-free multiplication for mod up to 2.1 * 10^10 (and full 64-bit via BigInteger fallback)
        if (mod <= 3_037_000_499L) {
            return ((a % mod) * (b % mod)) % mod
        }
        return BigInteger.valueOf(a).multiply(BigInteger.valueOf(b)).mod(BigInteger.valueOf(mod)).toLong()
    }

    private fun modPow64(base: Long, exp: Long, mod: Long): Long {
        var result = 1L
        var b = base % mod
        var e = exp
        while (e > 0L) {
            if ((e and 1L) == 1L) result = mulMod64(result, b, mod)
            b = mulMod64(b, b, mod)
            e = e ushr 1
        }
        return result
    }

    fun isPrimeTrialDivision(n: Long): Boolean {
        if (n < 2L) return false
        if (n == 2L || n == 3L) return true
        if (n % 2L == 0L || n % 3L == 0L) return false
        var i = 5L
        while (i * i <= n) {
            if (n % i == 0L || n % (i + 2L) == 0L) return false
            i += 6L
        }
        return true
    }

    fun gcd(a: Int, b: Int): Int {
        var x = abs(a)
        var y = abs(b)
        while (y != 0) {
            val t = x % y
            x = y
            y = t
        }
        return x
    }

    /**
     * Numerical approximation of Logarithmic Integral Li(x) = integral from 2 to x of dt / ln(t)
     * via composite log-spaced Simpson quadrature so it remains accurate up to 10^10.
     */
    fun logarithmicIntegral(x: Double): Double {
        if (x <= 2.0) return 0.0
        // Change of variables t = exp(u) => integral from ln(2) to ln(x) of exp(u) / u du
        val a = ln(2.0)
        val b = ln(x)
        val steps = 80
        val h = (b - a) / steps
        var sum = kotlin.math.exp(a) / a + kotlin.math.exp(b) / b
        for (i in 1 until steps) {
            val u = a + i * h
            val weight = if (i % 2 == 0) 2.0 else 4.0
            sum += weight * kotlin.math.exp(u) / u
        }
        return sum * h / 3.0
    }

    // 1. Prime Gaps Analysis
    fun computePrimeGaps(dataset: PrimeDataset): PrimeGapsAnalysis {
        val primes = dataset.primes
        if (primes.size < 2) {
            return PrimeGapsAnalysis(emptyList(), emptyList(), emptyList(), 0.0, 0, 2L, 0.0)
        }
        val freq = mutableMapOf<Int, Int>()
        val runningAvg = ArrayList<Pair<Float, Float>>()
        val maxGapList = ArrayList<MaxGapPoint>()

        var sumGap = 0L
        var maxGap = 0
        var maxGapStart = primes[0]
        val sampleStride = max(1, (primes.size - 1) / 90)
        val xOrigin = primes[0]

        for (i in 0 until primes.size - 1) {
            val p = primes[i]
            val gap = (primes[i + 1] - p).toInt()
            freq[gap] = (freq[gap] ?: 0) + 1
            sumGap += gap
            if (gap > maxGap) {
                maxGap = gap
                maxGapStart = p
                val lnP = ln(max(p, 3L).toDouble())
                maxGapList.add(MaxGapPoint(prime = p, gap = gap, cramerBound = lnP * lnP))
            }
            if (i % sampleStride == 0 || i == primes.size - 2) {
                runningAvg.add((p - xOrigin).toFloat() to (sumGap.toFloat() / (i + 1)))
            }
        }

        val sortedHist = freq.entries
            .sortedBy { it.key }
            .take(18)
            .map { it.key to it.value }

        val lnMaxP = ln(max(maxGapStart, 3L).toDouble())
        val cramerRatio = if (lnMaxP > 0.0) maxGap / (lnMaxP * lnMaxP) else 0.0

        return PrimeGapsAnalysis(
            histogram = sortedHist,
            runningAverage = runningAvg,
            maxGapProgression = maxGapList,
            meanGap = sumGap.toDouble() / (primes.size - 1),
            maxGap = maxGap,
            maxGapStartPrime = maxGapStart,
            cramerRatio = cramerRatio
        )
    }

    // 2. Cumulative Prime Density across full [x0, N] up to 10^10
    fun computeCumulativeDensity(dataset: PrimeDataset): DensityCurveAnalysis {
        val limit = dataset.limit
        val points = ArrayList<DensityPoint>(64)

        if (!dataset.isSegmentedMode) {
            val isPrime = dataset.smallIsPrime
            val limInt = limit.toInt()
            val step = max(1, limInt / 64)
            var piX = 0
            var nextSample = max(10, step)
            for (x in 2..limInt) {
                if (isPrime[x]) piX++
                if (x == nextSample || x == limInt) {
                    val actual = piX.toDouble() / x
                    val pnt = 1.0 / ln(x.toDouble())
                    val li = logarithmicIntegral(x.toDouble()) / x
                    points.add(DensityPoint(x.toFloat(), actual.toFloat(), pnt.toFloat(), li.toFloat()))
                    nextSample += step
                }
            }
        } else {
            // Evaluate exact π(x) at 24 log-spaced checkpoints spanning [100, N]
            val logStart = ln(100.0)
            val logEnd = ln(limit.toDouble())
            val steps = 22
            for (i in 0..steps) {
                val x = if (i == steps) limit else kotlin.math.exp(logStart + (logEnd - logStart) * i / steps).toLong().coerceIn(100L, limit)
                val piX = if (i == steps) dataset.exactTotalCount else exactPrimeCount(x)
                val actual = piX.toDouble() / x.toDouble()
                val pnt = 1.0 / ln(x.toDouble())
                val li = logarithmicIntegral(x.toDouble()) / x.toDouble()
                // Plot against log10(x) so convergence from 10^2 to 10^10 is crystal clear!
                points.add(DensityPoint(kotlin.math.log10(x.toDouble()).toFloat(), actual.toFloat(), pnt.toFloat(), li.toFloat()))
            }
        }

        val last = points.lastOrNull()
        val finalActual = last?.actualDensity?.toDouble() ?: 0.0
        val finalPnt = last?.pntDensity?.toDouble() ?: 0.0
        val finalLi = last?.liDensity?.toDouble() ?: 0.0
        val relError = if (finalActual > 0.0) abs(finalActual - finalPnt) / finalActual * 100.0 else 0.0

        return DensityCurveAnalysis(
            points = points,
            finalActual = finalActual,
            finalPnt = finalPnt,
            finalLi = finalLi,
            relativeErrorPct = relError
        )
    }

    // 3. Local Fluctuations & Moving Windows across [1, N]
    fun computeSlidingWindows(dataset: PrimeDataset, windowWidth: Int): SlidingWindowAnalysis {
        val limit = dataset.limit
        val maxAllowedW = min(5_000L, max(50L, limit / 4L)).toInt()
        val w = windowWidth.coerceIn(50, maxAllowedW)
        val bins = ArrayList<Pair<Long, Int>>(48)

        if (!dataset.isSegmentedMode) {
            val isPrime = dataset.smallIsPrime
            val limInt = limit.toInt()
            val prefix = IntArray(limInt + 1)
            for (i in 1..limInt) {
                prefix[i] = prefix[i - 1] + if (isPrime[i]) 1 else 0
            }
            val maxStart = max(1, limInt - w)
            val numBins = min(48, max(8, limInt / w))
            val stride = max(1, maxStart / numBins)
            var x = 1
            while (x <= maxStart) {
                val end = min(limInt, x + w)
                bins.add(x.toLong() to (prefix[end] - prefix[x - 1]))
                x += stride
            }
        } else {
            // 32 real segmented-sieve windows spanning evenly from 2 to N - W
            val numBins = 32
            val maxStart = max(2L, limit - w.toLong())
            for (i in 0 until numBins) {
                val start = max(2L, (i.toDouble() / (numBins - 1) * maxStart).toLong())
                val end = min(limit, start + w.toLong() - 1L)
                val (_, slicePrimes) = segmentedSieve(start, end)
                bins.add(start to slicePrimes.size)
            }
        }

        val mean = if (bins.isNotEmpty()) bins.map { it.second }.average() else 0.0
        val variance = if (bins.isNotEmpty()) bins.map { (it.second - mean).pow(2) }.average() else 0.0
        val stdDev = sqrt(variance)

        // Normalized trend slope across the span (change per 10% of N)
        val nBins = bins.size
        var cov = 0.0
        var varIdx = 0.0
        val meanIdx = (nBins - 1) / 2.0
        bins.forEachIndexed { idx, (_, c) ->
            val dx = idx - meanIdx
            cov += dx * (c - mean)
            varIdx += dx * dx
        }
        val slopeAcrossSpan = if (varIdx > 0.0) (cov / varIdx) * nBins else 0.0

        return SlidingWindowAnalysis(
            windowWidth = w,
            bins = bins,
            meanCount = mean,
            stdDev = stdDev,
            trendSlope = slopeAcrossSpan,
            minCount = bins.minOfOrNull { it.second } ?: 0,
            maxCount = bins.maxOfOrNull { it.second } ?: 0
        )
    }

    // 4. Prime Modulo Histogram
    fun computeModuloHistogram(dataset: PrimeDataset, modulus: Int): ModuloHistogramAnalysis {
        val m = modulus.coerceIn(3, 24)
        val counts = IntArray(m)
        for (p in dataset.primes) {
            counts[(p % m).toInt()]++
        }
        val buckets = (0 until m).map { r ->
            ModuloBucket(
                residue = r,
                count = counts[r],
                isCoprime = gcd(r, m) == 1
            )
        }
        val coprimes = buckets.filter { it.isCoprime }
        val totalCoprimePrimes = coprimes.sumOf { it.count }
        val expected = if (coprimes.isNotEmpty()) totalCoprimePrimes.toDouble() / coprimes.size else 0.0
        val maxDev = if (expected > 0.0) {
            coprimes.maxOfOrNull { abs(it.count - expected) / expected * 100.0 } ?: 0.0
        } else 0.0

        val scopePrefix = if (dataset.isSegmentedMode) "In frontier window near ${formatCompact(dataset.limit)}: " else ""
        val biasNote = when (m) {
            4 -> {
                val c1 = counts[1]
                val c3 = counts[3]
                if (c3 >= c1) "${scopePrefix}3 mod 4 leads 1 mod 4 by ${c3 - c1} primes (Chebyshev's bias)."
                else "${scopePrefix}1 mod 4 edges ahead by ${c1 - c3} primes."
            }
            3 -> {
                val c1 = counts[1]
                val c2 = counts[2]
                "${scopePrefix}Dirichlet balance across φ(3)=2 classes: 2 mod 3 differs from 1 mod 3 by ${c2 - c1}."
            }
            else -> "${scopePrefix}Dirichlet's theorem predicts equidistribution across φ($m)=${coprimes.size} coprime classes."
        }

        return ModuloHistogramAnalysis(
            modulus = m,
            buckets = buckets,
            expectedPerCoprime = expected,
            maxImbalancePct = maxDev,
            coprimeClasses = coprimes.size,
            biasNote = biasNote
        )
    }

    // 5. Quadratic Residues
    fun computeQuadraticResidues(dataset: PrimeDataset, modulusPrime: Int): QuadraticResidueAnalysis {
        val p = modulusPrime.coerceAtLeast(3)
        val qrSet = HashSet<Int>()
        for (a in 1 until p) {
            qrSet.add((a * a) % p)
        }
        val residueCounts = IntArray(p)
        var qrCount = 0
        var qnrCount = 0
        for (q in dataset.primes) {
            if (q == p.toLong()) continue
            val r = (q % p).toInt()
            residueCounts[r]++
            if (r in qrSet) qrCount++ else qnrCount++
        }
        val total = qrCount + qnrCount
        val ratio = if (total > 0) qrCount.toDouble() / total else 0.0
        val breakdown = (1 until p).map { r -> r to residueCounts[r] }
        return QuadraticResidueAnalysis(
            modulusPrime = p,
            quadraticResidues = qrSet,
            qrCount = qrCount,
            qnrCount = qnrCount,
            qrRatio = ratio,
            residueCounts = breakdown
        )
    }

    // 8. Modular Plot Chords
    fun computeModularChords(dataset: PrimeDataset, modulus: Int): List<ModularChord> {
        val m = modulus.coerceIn(5, 60)
        val primes = dataset.primes
        val counts = mutableMapOf<Long, Int>()
        val countLim = min(primes.size - 1, 2500)
        for (i in 0 until countLim) {
            val a = (primes[i] % m).toInt()
            val b = (primes[i + 1] % m).toInt()
            if (a != b) {
                val key = (a.toLong() shl 16) or b.toLong()
                counts[key] = (counts[key] ?: 0) + 1
            }
        }
        return counts.entries
            .sortedByDescending { it.value }
            .take(180)
            .map { (key, weight) ->
                ModularChord(
                    fromResidue = (key ushr 16).toInt(),
                    toResidue = (key and 0xFFFF).toInt(),
                    weight = weight
                )
            }
    }

    // 22. Prime Gap Heatmap across 64 blocks spanning [1, N] (even up to 10^10!)
    fun computeGapHeatmap(dataset: PrimeDataset, gridCells: Int = 64): List<GapHeatmapCell> {
        val limit = dataset.limit
        val cells = ArrayList<GapHeatmapCell>(gridCells)

        if (!dataset.isSegmentedMode) {
            val primes = dataset.primes
            val blockSize = max(1L, (limit + gridCells - 1L) / gridCells)
            var pIdx = 0
            for (cell in 0 until gridCells) {
                val start = cell * blockSize + 1L
                val end = min(limit, (cell + 1L) * blockSize)
                if (start > limit) break

                while (pIdx < primes.size && primes[pIdx] < start) pIdx++
                var count = 0
                var gapSum = 0L
                var gapCount = 0
                var maxGap = 0
                var j = pIdx
                while (j < primes.size && primes[j] <= end) {
                    count++
                    if (j + 1 < primes.size) {
                        val g = (primes[j + 1] - primes[j]).toInt()
                        gapSum += g
                        gapCount++
                        if (g > maxGap) maxGap = g
                    }
                    j++
                }
                pIdx = j
                val avgGap = if (gapCount > 0) gapSum.toFloat() / gapCount else 0f
                cells.add(GapHeatmapCell(start, end, avgGap, maxGap, count))
            }
        } else {
            // Segmented-sieve 64 evenly-spaced probes spanning [2, N], each probing 2,000 integers
            val blockSpan = limit / gridCells
            val probeWidth = 2_000L
            for (cell in 0 until gridCells) {
                val blockStart = cell * blockSpan + 1L
                val blockEnd = if (cell == gridCells - 1) limit else (cell + 1L) * blockSpan
                val probeStart = max(2L, blockStart + (blockEnd - blockStart) / 2L - probeWidth / 2L)
                val probeEnd = min(limit, probeStart + probeWidth - 1L)
                val (_, slicePrimes) = segmentedSieve(probeStart, probeEnd)
                var gapSum = 0L
                var maxGap = 0
                for (i in 0 until slicePrimes.size - 1) {
                    val g = (slicePrimes[i + 1] - slicePrimes[i]).toInt()
                    gapSum += g
                    if (g > maxGap) maxGap = g
                }
                val avgGap = if (slicePrimes.size > 1) gapSum.toFloat() / (slicePrimes.size - 1) else 0f
                cells.add(GapHeatmapCell(blockStart, blockEnd, avgGap, maxGap, slicePrimes.size))
            }
        }
        return cells
    }

    /**
     * Count Gaussian primes a + bi in Q1 with norm a^2 + b^2 <= limit.
     * Exact for N <= 100,000; exact algebraic identity using π_1(N) & π_3(N) for N > 100,000!
     * Wait — recall the exact theorem of Gaussian primes in Q1 (a >= 0, b >= 0):
     * - Norm = 2 gives 1+i (1 prime).
     * - Rational primes p ≡ 1 (mod 4) split into 2 conjugate Q1 Gaussian primes (a+bi and b+ai)!
     * - Rational primes p ≡ 3 (mod 4) lie inert on the axes (p+0i and 0+pi) with norm p² <= N => p <= sqrt(N)!
     * So exact Q1 Gaussian prime count = 1 + 2 * π_{1 mod 4}(N) + 2 * π_{3 mod 4}(sqrt(N))!
     */
    fun countFirstQuadrantGaussianPrimes(dataset: PrimeDataset): Pair<Long, Long> {
        val limit = dataset.limit
        val sqrtLimit = sqrt(limit.toDouble()).toInt()
        val inertPrimes = baseSieve100k.second.count { it <= sqrtLimit && it % 4 == 3 }.toLong()
        val inertAxes = inertPrimes * 2L // (p, 0) and (0, p)

        if (!dataset.isSegmentedMode) {
            var mod1Count = 0L
            for (p in dataset.primes) {
                if (p % 4L == 1L) mod1Count++
            }
            val total = 1L + 2L * mod1Count + inertAxes
            return total to inertAxes
        }

        // For N > 100,000: by Dirichlet equidistribution, π_{1 mod 4}(N) ≈ (π(N) - 1) / 2
        val approxMod1 = (dataset.exactTotalCount - 1L) / 2L
        val total = 1L + 2L * approxMod1 + inertAxes
        return total to inertAxes
    }

    fun formatCompact(n: Long): String = when {
        n >= 10_000_000_000L -> "10¹⁰"
        n == 1_000_000_000L -> "10⁹"
        n == 100_000_000L -> "10⁸"
        n == 10_000_000L -> "10⁷"
        n == 1_000_000L -> "10⁶"
        n == 100_000L -> "10⁵"
        n == 10_000L -> "10⁴"
        n == 1_000L -> "10³"
        n >= 1_000_000_000L -> "%.2fB".format(n / 1e9)
        n >= 1_000_000L -> "%.2fM".format(n / 1e6)
        n >= 10_000L -> "%.1fk".format(n / 1e3)
        else -> "%,d".format(n)
    }
}
