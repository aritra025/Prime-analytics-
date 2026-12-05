package com.example.math

import androidx.compose.runtime.Immutable
import java.math.BigInteger
import kotlin.math.abs
import kotlin.math.ln
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sqrt

// --- 4. Goldbach Conjecture Lab ---

@Immutable
data class GoldbachResult(
    val targetEven: Int,
    val pairs: List<Pair<Int, Int>>,
    val pairCount: Int,
    val cometPoints: List<Pair<Float, Float>>, // (2n, G(2n))
    val heuristicCurve: List<Pair<Float, Float>>,
    val maxRecordEven: Int,
    val maxRecordCount: Int,
    val minRecordEven: Int,
    val minRecordCount: Int
)

// --- 5. Prime Constellations & Hardy-Littlewood ---

@Immutable
data class ConstellationPatternResult(
    val offsets: List<Int>,
    val isAdmissible: Boolean,
    val blockingPrime: Int?,
    val singularSeries: Double,
    val observedCount: Int,
    val hlEstimate: Double,
    val samples: List<List<Long>>,
    val tripletCount: Int,
    val quadrupletCount: Int
)

// --- 14. Factorization Lab ---

@Immutable
data class FactorizationMethodResult(
    val methodName: String,
    val complexity: String,
    val factors: List<Long>,
    val micros: Double,
    val note: String
)

// --- 15. Sieve Algorithm Benchmark ---

@Immutable
data class SieveBenchmarkRow(
    val name: String,
    val complexity: String,
    val primesFound: Int,
    val micros: Double,
    val relativeCost: Float,
    val summary: String
)

// --- 19 & 20. Carmichael, Pseudoprimes & Wieferich ---

@Immutable
data class PseudoprimeLabResult(
    val carmichaelNumbers: List<Int>,
    val fermatBase2Pseudoprimes: List<Int>,
    val strongBase2Pseudoprimes: List<Int>,
    val wieferichPrimes: List<Int>,
    val wilsonPrimes: List<Int>
)

// --- Section 4: Dedicated 10-Conjecture Testing Laboratory ---

@Immutable
data class ConjectureTestReport(
    val id: String,
    val name: String,
    val statement: String,
    val status: String, // "Open Conjecture" | "Open Problem (Millennium)"
    val rangeLabel: String,
    val verifiedCount: Int,
    val counterexampleFound: Boolean,
    val firstExample: String,
    val largestExample: String,
    val chartPoints: List<Pair<Float, Float>>,
    val chartYLabel: String,
    val limitationNote: String
)

object ComputationalAndConjectureEngine {

    // 4. Goldbach Conjecture & Additive Representations
    fun computeGoldbachLab(targetEvenIn: Int, cometLimitIn: Int = 2000): GoldbachResult {
        val target = ((targetEvenIn.coerceIn(4, 100_000)) / 2) * 2
        val cometLimit = cometLimitIn.coerceIn(100, 4_000)
        val sieveMax = max(target, cometLimit)
        val ds = PrimeSieveEngine.generateDataset(sieveMax.toLong())
        val isP = ds.smallIsPrime

        val pairs = ArrayList<Pair<Int, Int>>()
        for (p in 2..(target / 2)) {
            if (isP[p] && isP[target - p]) {
                pairs.add(p to (target - p))
            }
        }

        // Goldbach Comet G(2n) for 2n in [4..cometLimit]
        val cometPts = ArrayList<Pair<Float, Float>>(cometLimit / 2)
        val heuristicPts = ArrayList<Pair<Float, Float>>(64)
        var maxEven = 4
        var maxCnt = 0
        var minEven = 4
        var minCnt = Int.MAX_VALUE
        val c2 = 0.6601618158 // Twin prime constant

        val step = max(2, (cometLimit / 160) * 2)
        var n2 = 4
        while (n2 <= cometLimit) {
            var cnt = 0
            for (p in 2..(n2 / 2)) {
                if (isP[p] && isP[n2 - p]) cnt++
            }
            cometPts.add(n2.toFloat() to cnt.toFloat())
            if (cnt > maxCnt) {
                maxCnt = cnt
                maxEven = n2
            }
            if (n2 >= 10 && cnt < minCnt) {
                minCnt = cnt
                minEven = n2
            }
            val lnN = ln(max(n2, 4).toDouble())
            // Hardy-Littlewood smooth baseline 2*C2 * (n2 / (ln n2)^2) * (1/2 for unordered pairs)
            val hlBase = c2 * n2 / (lnN * lnN)
            heuristicPts.add(n2.toFloat() to hlBase.toFloat())
            n2 += step
        }

        return GoldbachResult(
            targetEven = target,
            pairs = pairs.take(40),
            pairCount = pairs.size,
            cometPoints = cometPts,
            heuristicCurve = heuristicPts,
            maxRecordEven = maxEven,
            maxRecordCount = maxCnt,
            minRecordEven = minEven,
            minRecordCount = if (minCnt == Int.MAX_VALUE) 0 else minCnt
        )
    }

    // 5. Prime Constellations & Hardy–Littlewood Singular Series S(H)
    fun analyzeConstellation(dataset: PrimeDataset, rawOffsets: List<Int>): ConstellationPatternResult {
        val offsets = (listOf(0) + rawOffsets.filter { it >= 0 }).distinct().sorted()
        val k = offsets.size

        // Admissibility check: for every prime p <= k, offsets must NOT cover all p residue classes mod p
        var blockingPrime: Int? = null
        val checkPrimes = PrimeSieveEngine.generateDataset(max(100L, k.toLong() * 4L)).smallPrimes
        var singularSeries = 1.0
        for (p in checkPrimes) {
            if (p > 200) break
            val residues = offsets.map { ((it % p) + p) % p }.toSet()
            val nuP = residues.size
            if (nuP == p) {
                blockingPrime = p
                singularSeries = 0.0
                break
            }
            val factor = (1.0 - nuP.toDouble() / p) / (1.0 - 1.0 / p).pow(k)
            singularSeries *= factor
        }

        val primes = dataset.primes
        val limit = dataset.limit
        var observed = 0
        val samples = ArrayList<List<Long>>(12)
        var triplets = 0
        var quadruplets = 0

        for (p in primes) {
            // Standard triplets (p, p+2, p+6) or (p, p+4, p+6)
            if (p + 6L <= limit && dataset.isPrimeInWindowOrMillerRabin(p + 6L)) {
                val has2 = dataset.isPrimeInWindowOrMillerRabin(p + 2L)
                val has4 = dataset.isPrimeInWindowOrMillerRabin(p + 4L)
                if (has2) triplets++
                if (has4) triplets++
                if (has2 && p + 8L <= limit && dataset.isPrimeInWindowOrMillerRabin(p + 8L)) {
                    quadruplets++
                }
            }

            if (blockingPrime == null && offsets.size >= 2) {
                var allPrime = true
                for (h in offsets) {
                    if (h == 0) continue
                    if (p + h > limit || !dataset.isPrimeInWindowOrMillerRabin(p + h)) {
                        allPrime = false
                        break
                    }
                }
                if (allPrime) {
                    observed++
                    if (samples.size < 10) {
                        samples.add(offsets.map { p + it })
                    }
                }
            }
        }

        val span = (limit - dataset.windowStart + 1L).toDouble().coerceAtLeast(10.0)
        val lnScale = ln(max(limit, 10L).toDouble())
        val hlEstimate = if (blockingPrime == null) {
            singularSeries * span / lnScale.pow(k)
        } else 0.0

        return ConstellationPatternResult(
            offsets = offsets,
            isAdmissible = blockingPrime == null,
            blockingPrime = blockingPrime,
            singularSeries = singularSeries,
            observedCount = observed,
            hlEstimate = hlEstimate,
            samples = samples,
            tripletCount = triplets,
            quadrupletCount = quadruplets
        )
    }

    // 14. Prime Factorization Laboratory (Trial Division, Pollard Rho, Pollard p-1, Fermat Congruence)
    fun runFactorizationLab(nInput: Long): List<FactorizationMethodResult> {
        val n = nInput.coerceIn(4L, 1_000_000_000_000L)

        // 1. Trial Division
        val t1 = System.nanoTime()
        val f1 = factorTrial(n)
        val us1 = (System.nanoTime() - t1) / 1_000.0

        // 2. Pollard's Rho
        val t2 = System.nanoTime()
        val f2 = factorPollardRho(n).sorted()
        val us2 = (System.nanoTime() - t2) / 1_000.0

        // 3. Pollard's p-1
        val t3 = System.nanoTime()
        val f3 = factorPollardPMinus1(n).sorted()
        val us3 = (System.nanoTime() - t3) / 1_000.0

        // 4. Fermat's Congruence of Squares (x^2 - y^2 = n, core principle of Quadratic Sieve)
        val t4 = System.nanoTime()
        val f4 = factorFermatOrFallback(n).sorted()
        val us4 = (System.nanoTime() - t4) / 1_000.0

        return listOf(
            FactorizationMethodResult("Trial Division (6k±1)", "O(√n)", f1, us1, "Guaranteed exact; scans divisors up to √n."),
            FactorizationMethodResult("Pollard's Rho (Floyd Cycle)", "O(n¹/⁴)", f2, us2, "Birthday-paradox cycle finding; excels on medium-large semiprimes."),
            FactorizationMethodResult("Pollard's p − 1 (Smoothness)", "O(B log B)", f3, us3, "Fast when p − 1 is B-smooth (only small prime factors)."),
            FactorizationMethodResult("Fermat / QS Congruence", "O(|p−q|)", f4, us4, "Searches a² ≡ b² (mod n); foundation of the Quadratic Sieve.")
        )
    }

    private fun factorTrial(nIn: Long): List<Long> {
        var n = nIn
        val out = ArrayList<Long>()
        while (n % 2L == 0L) { out.add(2L); n /= 2L }
        while (n % 3L == 0L) { out.add(3L); n /= 3L }
        var d = 5L
        while (d * d <= n) {
            while (n % d == 0L) { out.add(d); n /= d }
            while (n % (d + 2L) == 0L) { out.add(d + 2L); n /= (d + 2L) }
            d += 6L
        }
        if (n > 1L) out.add(n)
        return out
    }

    private fun gcdLong(aIn: Long, bIn: Long): Long {
        var a = abs(aIn)
        var b = abs(bIn)
        while (b != 0L) {
            val t = a % b
            a = b
            b = t
        }
        return a
    }

    private fun pollardRhoSplit(n: Long): Long {
        if (n % 2L == 0L) return 2L
        for (c in 1L..25L) {
            var x = 2L
            var y = 2L
            var d = 1L
            var iter = 0
            while (d == 1L && iter < 50_000) {
                x = (BigInteger.valueOf(x).multiply(BigInteger.valueOf(x)).add(BigInteger.valueOf(c)).mod(BigInteger.valueOf(n))).toLong()
                y = (BigInteger.valueOf(y).multiply(BigInteger.valueOf(y)).add(BigInteger.valueOf(c)).mod(BigInteger.valueOf(n))).toLong()
                y = (BigInteger.valueOf(y).multiply(BigInteger.valueOf(y)).add(BigInteger.valueOf(c)).mod(BigInteger.valueOf(n))).toLong()
                d = gcdLong(abs(x - y), n)
                iter++
            }
            if (d in 2L until n) return d
        }
        return n
    }

    private fun factorPollardRho(n: Long): List<Long> {
        if (n <= 1L) return emptyList()
        if (PrimeSieveEngine.isPrime64(n)) return listOf(n)
        val d = pollardRhoSplit(n)
        if (d == n) return factorTrial(n)
        return factorPollardRho(d) + factorPollardRho(n / d)
    }

    private fun factorPollardPMinus1(n: Long): List<Long> {
        if (n <= 1L) return emptyList()
        if (PrimeSieveEngine.isPrime64(n)) return listOf(n)
        if (n % 2L == 0L) return listOf(2L) + factorPollardPMinus1(n / 2L)
        var a = 2L
        for (j in 2L..250L) {
            a = AlgebraicNumberTheoryEngine.modPow(a, j, n)
            val d = gcdLong(a - 1L, n)
            if (d in 2L until n) {
                return factorPollardPMinus1(d) + factorPollardPMinus1(n / d)
            }
        }
        return factorPollardRho(n)
    }

    private fun factorFermatOrFallback(n: Long): List<Long> {
        if (n <= 1L) return emptyList()
        if (PrimeSieveEngine.isPrime64(n)) return listOf(n)
        if (n % 2L == 0L) return listOf(2L) + factorFermatOrFallback(n / 2L)
        var a = sqrt(n.toDouble()).toLong()
        if (a * a < n) a++
        var steps = 0
        while (steps < 40_000) {
            val b2 = a * a - n
            val b = sqrt(b2.toDouble()).toLong()
            if (b * b == b2) {
                val p = a - b
                val q = a + b
                if (p > 1L && q > 1L) {
                    return factorFermatOrFallback(p) + factorFermatOrFallback(q)
                }
            }
            a++
            steps++
        }
        return factorPollardRho(n)
    }

    // 15. Sieve Algorithm Benchmark: Eratosthenes, Atkin, Sundaram, Wheel-30
    fun runSieveBenchmarks(limitIn: Int = 50_000): List<SieveBenchmarkRow> {
        val lim = limitIn.coerceIn(5_000, 100_000)

        // 1. Classic Eratosthenes
        val t1 = System.nanoTime()
        val c1 = sieveEratosthenesCount(lim)
        val u1 = (System.nanoTime() - t1) / 1_000.0

        // 2. Sieve of Atkin
        val t2 = System.nanoTime()
        val c2 = sieveAtkinCount(lim)
        val u2 = (System.nanoTime() - t2) / 1_000.0

        // 3. Sieve of Sundaram
        val t3 = System.nanoTime()
        val c3 = sieveSundaramCount(lim)
        val u3 = (System.nanoTime() - t3) / 1_000.0

        // 4. Wheel-30 Sieve (skips multiples of 2, 3, 5)
        val t4 = System.nanoTime()
        val c4 = sieveWheel30Count(lim)
        val u4 = (System.nanoTime() - t4) / 1_000.0

        val maxU = maxOf(u1, u2, u3, u4, 1.0)
        return listOf(
            SieveBenchmarkRow("Sieve of Eratosthenes", "O(N log log N)", c1, u1, (u1 / maxU).toFloat(), "Simple, cache-friendly baseline crossing out odd multiples."),
            SieveBenchmarkRow("Wheel-30 Factorization", "O(N log log N) × 4/15", c4, u4, (u4 / maxU).toFloat(), "Skips 73.3% of integers divisible by 2, 3, or 5 automatically."),
            SieveBenchmarkRow("Sieve of Sundaram", "O(N log N)", c3, u3, (u3 / maxU).toFloat(), "Eliminates indices i + j + 2ij; yields odd primes 2k + 1."),
            SieveBenchmarkRow("Sieve of Atkin", "O(N / log log N)", c2, u2, (u2 / maxU).toFloat(), "Quadratic-form bit flips mod 12; asymptotically optimal.")
        )
    }

    private fun sieveEratosthenesCount(n: Int): Int {
        val comp = BooleanArray(n + 1)
        val r = sqrt(n.toDouble()).toInt()
        for (p in 2..r) {
            if (!comp[p]) {
                var m = p * p
                while (m <= n) { comp[m] = true; m += p }
            }
        }
        var c = 0
        for (i in 2..n) if (!comp[i]) c++
        return c
    }

    private fun sieveAtkinCount(limit: Int): Int {
        if (limit < 2) return 0
        val sieve = BooleanArray(limit + 1)
        if (limit >= 2) sieve[2] = true
        if (limit >= 3) sieve[3] = true
        val root = sqrt(limit.toDouble()).toInt()
        for (x in 1..root) {
            val x2 = x * x
            for (y in 1..root) {
                val y2 = y * y
                var n = 4 * x2 + y2
                if (n <= limit && (n % 12 == 1 || n % 12 == 5)) sieve[n] = !sieve[n]
                n = 3 * x2 + y2
                if (n <= limit && n % 12 == 7) sieve[n] = !sieve[n]
                if (x > y) {
                    n = 3 * x2 - y2
                    if (n <= limit && n % 12 == 11) sieve[n] = !sieve[n]
                }
            }
        }
        for (r in 5..root) {
            if (sieve[r]) {
                val r2 = r * r
                var m = r2
                while (m <= limit) { sieve[m] = false; m += r2 }
            }
        }
        var c = 0
        for (i in 2..limit) if (sieve[i]) c++
        return c
    }

    private fun sieveSundaramCount(limit: Int): Int {
        if (limit < 2) return 0
        val k = (limit - 1) / 2
        val marked = BooleanArray(k + 1)
        for (i in 1..k) {
            var j = i
            while (i + j + 2L * i * j <= k) {
                marked[(i + j + 2L * i * j).toInt()] = true
                j++
            }
        }
        var c = 1 // prime 2
        for (i in 1..k) if (!marked[i]) c++
        return c
    }

    private fun sieveWheel30Count(limit: Int): Int {
        if (limit < 7) return sieveEratosthenesCount(limit)
        val comp = BooleanArray(limit + 1)
        val wheelIncrements = intArrayOf(4, 2, 4, 2, 4, 6, 2, 6)
        val root = sqrt(limit.toDouble()).toInt()
        var p = 7
        var wi = 0
        while (p <= root) {
            if (!comp[p]) {
                var m = p * p
                val step = p * 2
                while (m <= limit) {
                    comp[m] = true
                    m += step
                }
            }
            p += wheelIncrements[wi]
            wi = (wi + 1) and 7
        }
        var count = 3 // 2, 3, 5
        var x = 7
        wi = 0
        while (x <= limit) {
            if (!comp[x]) count++
            x += wheelIncrements[wi]
            wi = (wi + 1) and 7
        }
        return count
    }

    // 19 & 20. Carmichael Numbers, Fermat/Strong Pseudoprimes & Wieferich/Wilson Primes
    fun computePseudoprimeAndSpecialLab(searchLimit: Int = 15_000): PseudoprimeLabResult {
        val lim = searchLimit.coerceIn(1_000, 20_000)
        val ds = PrimeSieveEngine.generateDataset(lim.toLong())
        val isP = ds.smallIsPrime

        val carmichaels = ArrayList<Int>()
        val fermat2 = ArrayList<Int>()
        val strong2 = ArrayList<Int>()

        for (n in 9..lim step 2) {
            if (isP[n]) continue
            if (AlgebraicNumberTheoryEngine.modPow(2L, (n - 1).toLong(), n.toLong()) == 1L) {
                fermat2.add(n)
                if (isStrongPseudoprimeBase2(n)) strong2.add(n)
                if (isCarmichaelKorselt(n)) carmichaels.add(n)
            }
        }

        // Verify Wieferich primes 2^(p-1) ≡ 1 (mod p^2) up to 4000 (hits 1093 and 3511!)
        val wieferich = ArrayList<Int>()
        for (p in ds.smallPrimes) {
            if (p > 4_000) break
            val p2 = p.toLong() * p.toLong()
            if (AlgebraicNumberTheoryEngine.modPow(2L, (p - 1).toLong(), p2) == 1L) {
                wieferich.add(p)
            }
        }

        // Verify Wilson primes (p-1)! ≡ -1 (mod p^2) up to 600 (hits 5, 13, 563!)
        val wilson = ArrayList<Int>()
        for (p in ds.smallPrimes) {
            if (p > 600) break
            val p2 = p.toLong() * p.toLong()
            var fact = 1L
            for (k in 2 until p) {
                fact = (fact * k.toLong()) % p2
            }
            if (fact == p2 - 1L) wilson.add(p)
        }

        return PseudoprimeLabResult(
            carmichaelNumbers = carmichaels,
            fermatBase2Pseudoprimes = fermat2.take(18),
            strongBase2Pseudoprimes = strong2.take(12),
            wieferichPrimes = wieferich,
            wilsonPrimes = wilson
        )
    }

    private fun isStrongPseudoprimeBase2(n: Int): Boolean {
        var d = n - 1
        var s = 0
        while (d % 2 == 0) { d /= 2; s++ }
        var x = AlgebraicNumberTheoryEngine.modPow(2L, d.toLong(), n.toLong())
        if (x == 1L || x == (n - 1).toLong()) return true
        for (r in 1 until s) {
            x = (x * x) % n.toLong()
            if (x == (n - 1).toLong()) return true
        }
        return false
    }

    private fun isCarmichaelKorselt(n: Int): Boolean {
        var tmp = n
        var distinct = 0
        var d = 3
        while (d * d <= tmp) {
            if (tmp % d == 0) {
                distinct++
                tmp /= d
                if (tmp % d == 0) return false // not square-free
                if ((n - 1) % (d - 1) != 0) return false
            }
            d += 2
        }
        if (tmp > 1) {
            distinct++
            if ((n - 1) % (tmp - 1) != 0) return false
        }
        return distinct >= 3
    }

    // Section 4: Dedicated 10-Conjecture Testing Laboratory
    fun runAllConjectureTests(searchBound: Int = 5_000, polignacGap: Int = 6): List<ConjectureTestReport> {
        val lim = searchBound.coerceIn(200, 20_000)
        val ds = PrimeSieveEngine.generateDataset(lim.toLong())
        val primes = ds.smallPrimes
        val isP = ds.smallIsPrime
        val reports = ArrayList<ConjectureTestReport>(10)

        // 1. Twin Prime Conjecture
        val twinPts = ArrayList<Pair<Float, Float>>()
        var twinCount = 0
        var firstTwin = "—"
        var lastTwin = "—"
        for (i in primes.indices) {
            val p = primes[i]
            if (p + 2 <= lim && isP[p + 2]) {
                twinCount++
                if (firstTwin == "—") firstTwin = "($p, ${p + 2})"
                lastTwin = "($p, ${p + 2})"
            }
            if (i % max(1, primes.size / 30) == 0 || i == primes.lastIndex) {
                twinPts.add(p.toFloat() to twinCount.toFloat())
            }
        }
        reports.add(
            ConjectureTestReport(
                id = "twin_prime",
                name = "Twin Prime Conjecture",
                statement = "There exist infinitely many primes p such that p + 2 is also prime.",
                status = "Open Conjecture",
                rangeLabel = "p ≤ %,d".format(lim),
                verifiedCount = twinCount,
                counterexampleFound = false,
                firstExample = firstTwin,
                largestExample = lastTwin,
                chartPoints = twinPts,
                chartYLabel = "π₂(x)",
                limitationNote = "Finite enumeration confirms dense pairs up to $lim; Zhang/Maynard proved bounded gaps ≤ 246, not yet 2."
            )
        )

        // 2. Goldbach Conjecture
        var gbChecked = 0
        var gbCounter = false
        var lastGb = "—"
        val gbPts = ArrayList<Pair<Float, Float>>()
        val gbMax = min(lim, 4_000)
        val gbStride = max(2, (gbMax / 40) * 2)
        for (n2 in 4..gbMax step 2) {
            var count = 0
            var witness = 0
            for (p in 2..(n2 / 2)) {
                if (isP[p] && isP[n2 - p]) {
                    count++
                    if (witness == 0) witness = p
                }
            }
            if (count == 0) gbCounter = true
            else {
                gbChecked++
                if (n2 == gbMax) lastGb = "$n2 = $witness + ${n2 - witness}"
            }
            if (n2 % gbStride == 0) gbPts.add(n2.toFloat() to count.toFloat())
        }
        reports.add(
            ConjectureTestReport(
                id = "goldbach",
                name = "Goldbach's Conjecture",
                statement = "Every even integer 2n ≥ 4 can be written as the sum of two primes p + q.",
                status = "Open Conjecture",
                rangeLabel = "4 ≤ 2n ≤ %,d".format(gbMax),
                verifiedCount = gbChecked,
                counterexampleFound = gbCounter,
                firstExample = "4 = 2 + 2",
                largestExample = lastGb,
                chartPoints = gbPts,
                chartYLabel = "G(2n)",
                limitationNote = "Verified computationally to 4×10¹⁸ globally; finite checking cannot prove truth for all even integers."
            )
        )

        // 3. Riemann Hypothesis
        val rhPts = AnalyticNumberTheoryEngine.KNOWN_ZETA_ZEROS.mapIndexed { idx, g ->
            (idx + 1).toFloat() to g.toFloat()
        }
        reports.add(
            ConjectureTestReport(
                id = "riemann_hypothesis",
                name = "Riemann Hypothesis",
                statement = "All nontrivial zeros ρ of ζ(s) lie on the critical line Re(s) = 1/2.",
                status = "Open Problem (Millennium)",
                rangeLabel = "First 15 zeros (Im(s) ≤ 65.11)",
                verifiedCount = AnalyticNumberTheoryEngine.KNOWN_ZETA_ZEROS.size,
                counterexampleFound = false,
                firstExample = "1/2 + 14.134725i",
                largestExample = "1/2 + 65.112544i",
                chartPoints = rhPts,
                chartYLabel = "γₙ",
                limitationNote = "Numerical evaluation of zeros verifies finite height T only and cannot constitute a proof of RH."
            )
        )

        // 4. Legendre's Conjecture (prime between n^2 and (n+1)^2)
        val maxNLeg = sqrt(lim.toDouble()).toInt() - 1
        var legVerified = 0
        var legCounter = false
        var firstLeg = "—"
        var lastLeg = "—"
        val legPts = ArrayList<Pair<Float, Float>>()
        for (n in 1..max(1, maxNLeg)) {
            val lo = n * n + 1
            val hi = (n + 1) * (n + 1) - 1
            var cnt = 0
            var firstP = 0
            for (x in lo..min(hi, lim)) {
                if (isP[x]) {
                    cnt++
                    if (firstP == 0) firstP = x
                }
            }
            if (cnt == 0) legCounter = true else {
                legVerified++
                if (firstLeg == "—") firstLeg = "n=$n: p=$firstP ∈ (${n * n}, ${(n + 1) * (n + 1)})"
                lastLeg = "n=$n: $cnt primes (e.g. $firstP)"
            }
            if (n % max(1, maxNLeg / 32) == 0 || n == maxNLeg) legPts.add(n.toFloat() to cnt.toFloat())
        }
        reports.add(
            ConjectureTestReport(
                id = "legendre",
                name = "Legendre's Conjecture",
                statement = "For every positive integer n, there is at least one prime strictly between n² and (n+1)².",
                status = "Open Conjecture",
                rangeLabel = "1 ≤ n ≤ $maxNLeg",
                verifiedCount = legVerified,
                counterexampleFound = legCounter,
                firstExample = firstLeg,
                largestExample = lastLeg,
                chartPoints = legPts,
                chartYLabel = "Primes",
                limitationNote = "Implied by Cramér's conjecture for large n, yet still unproved even assuming RH."
            )
        )

        // 5. Andrica's Conjecture: sqrt(p_{n+1}) - sqrt(p_n) < 1
        var andricaOk = 0
        var andricaFail = false
        var maxA = 0.0
        var maxAPair = "—"
        val andricaPts = ArrayList<Pair<Float, Float>>()
        for (i in 0 until primes.size - 1) {
            val aVal = sqrt(primes[i + 1].toDouble()) - sqrt(primes[i].toDouble())
            if (aVal < 1.0) andricaOk++ else andricaFail = true
            if (aVal > maxA) {
                maxA = aVal
                maxAPair = "(${primes[i]}, ${primes[i + 1]}) → ${"%.4f".format(aVal)}"
            }
            if (i % max(1, primes.size / 36) == 0) andricaPts.add(primes[i].toFloat() to aVal.toFloat())
        }
        reports.add(
            ConjectureTestReport(
                id = "andrica",
                name = "Andrica's Conjecture",
                statement = "For all consecutive primes, Aₙ = √pₙ₊₁ − √pₙ < 1.",
                status = "Open Conjecture",
                rangeLabel = "p ≤ %,d".format(lim),
                verifiedCount = andricaOk,
                counterexampleFound = andricaFail,
                firstExample = "(7, 11) → 0.6709 (global peak)",
                largestExample = "Peak in range: $maxAPair",
                chartPoints = andricaPts,
                chartYLabel = "Aₙ",
                limitationNote = "Decays roughly like gₙ / (2√pₙ); no counterexample exists below 1.3×10¹⁶."
            )
        )

        // 6. Cramér's Conjecture: g_n / (ln p_n)^2 <= 1
        var cramerOk = 0
        var cramerMax = 0.0
        var cramerPeak = "—"
        val cramerPts = ArrayList<Pair<Float, Float>>()
        for (i in 0 until primes.size - 1) {
            val p = primes[i]
            val g = primes[i + 1] - p
            val lnP = ln(max(p, 3).toDouble())
            val ratio = g / (lnP * lnP)
            if (ratio <= 1.0) cramerOk++
            if (ratio > cramerMax) {
                cramerMax = ratio
                cramerPeak = "p=$p, g=$g (${"%.3f".format(ratio)})"
            }
            if (i % max(1, primes.size / 36) == 0) cramerPts.add(p.toFloat() to ratio.toFloat())
        }
        reports.add(
            ConjectureTestReport(
                id = "cramer",
                name = "Cramér's Conjecture",
                statement = "Prime gaps satisfy lim sup gₙ / (ln pₙ)² = 1 (Granville refined constant to ≈ 1.1229).",
                status = "Open Conjecture",
                rangeLabel = "p ≤ %,d".format(lim),
                verifiedCount = cramerOk,
                counterexampleFound = false,
                firstExample = "p=7, g=4 (ratio 1.056)",
                largestExample = "Max ratio: $cramerPeak",
                chartPoints = cramerPts,
                chartYLabel = "g/(ln p)²",
                limitationNote = "Small primes (p=7) slightly exceed 1.0; asymptotic lim sup remains open."
            )
        )

        // 7. Oppermann's Conjecture (prime in (n^2-n, n^2) AND (n^2, n^2+n) for n > 1)
        val maxNOpp = sqrt(lim.toDouble()).toInt() - 1
        var oppVerified = 0
        var oppFail = false
        var lastOpp = "—"
        val oppPts = ArrayList<Pair<Float, Float>>()
        for (n in 2..max(2, maxNOpp)) {
            val n2 = n * n
            var cLeft = 0
            var cRight = 0
            for (x in (n2 - n + 1) until n2) if (x <= lim && isP[x]) cLeft++
            for (x in (n2 + 1) until min(n2 + n, lim + 1)) if (isP[x]) cRight++
            if (cLeft > 0 && cRight > 0) {
                oppVerified++
                lastOpp = "n=$n: $cLeft left / $cRight right"
            } else oppFail = true
            if (n % max(1, maxNOpp / 30) == 0 || n == maxNOpp) oppPts.add(n.toFloat() to min(cLeft, cRight).toFloat())
        }
        reports.add(
            ConjectureTestReport(
                id = "oppermann",
                name = "Oppermann's Conjecture",
                statement = "For every n > 1, there is a prime in (n²−n, n²) and another in (n², n²+n).",
                status = "Open Conjecture",
                rangeLabel = "2 ≤ n ≤ $maxNOpp",
                verifiedCount = oppVerified,
                counterexampleFound = oppFail,
                firstExample = "n=2: 3 ∈ (2,4) & 5 ∈ (4,6)",
                largestExample = lastOpp,
                chartPoints = oppPts,
                chartYLabel = "Min Half",
                limitationNote = "Stronger than both Legendre's and Brocard's conjectures."
            )
        )

        // 8. Brocard's Conjecture (>= 4 primes between p_n^2 and p_{n+1}^2 for n >= 2)
        var brocVerified = 0
        var brocFail = false
        var lastBroc = "—"
        val brocPts = ArrayList<Pair<Float, Float>>()
        for (i in 1 until primes.size - 1) {
            val lo = primes[i].toLong() * primes[i].toLong()
            val hi = primes[i + 1].toLong() * primes[i + 1].toLong()
            if (hi > lim.toLong()) break
            var cnt = 0
            for (x in (lo.toInt() + 1) until hi.toInt()) if (isP[x]) cnt++
            if (cnt >= 4) {
                brocVerified++
                lastBroc = "(${primes[i]}², ${primes[i + 1]}²): $cnt primes"
            } else brocFail = true
            brocPts.add(primes[i].toFloat() to cnt.toFloat())
        }
        reports.add(
            ConjectureTestReport(
                id = "brocard",
                name = "Brocard's Conjecture",
                statement = "There are at least 4 primes between pₙ² and pₙ₊₁² for all n ≥ 2 (pₙ ≥ 3).",
                status = "Open Conjecture",
                rangeLabel = "pₙ₊₁² ≤ %,d".format(lim),
                verifiedCount = brocVerified,
                counterexampleFound = brocFail,
                firstExample = "(3², 5²) = (9, 25): 4 primes (11,13,17,19)",
                largestExample = lastBroc,
                chartPoints = brocPts,
                chartYLabel = "Count",
                limitationNote = "Rapidly grows with pₙ; bounded here by pₙ₊₁² ≤ search limit."
            )
        )

        // 9. Polignac's Conjecture (recurring even gap 2k)
        val safeGap = ((polignacGap.coerceIn(2, 60)) / 2) * 2
        var polCount = 0
        var firstPol = "—"
        var lastPol = "—"
        val polPts = ArrayList<Pair<Float, Float>>()
        for (i in 0 until primes.size - 1) {
            if (primes[i + 1] - primes[i] == safeGap) {
                polCount++
                if (firstPol == "—") firstPol = "(${primes[i]}, ${primes[i + 1]})"
                lastPol = "(${primes[i]}, ${primes[i + 1]})"
            }
            if (i % max(1, primes.size / 30) == 0) polPts.add(primes[i].toFloat() to polCount.toFloat())
        }
        reports.add(
            ConjectureTestReport(
                id = "polignac",
                name = "Polignac's Conjecture (Gap $safeGap)",
                statement = "For every even 2k > 0, there are infinitely many consecutive prime pairs with pₙ₊₁ − pₙ = 2k.",
                status = "Open Conjecture",
                rangeLabel = "gap = $safeGap, p ≤ %,d".format(lim),
                verifiedCount = polCount,
                counterexampleFound = false,
                firstExample = firstPol,
                largestExample = lastPol,
                chartPoints = polPts,
                chartYLabel = "Hits",
                limitationNote = "Generalizes the Twin Prime Conjecture (2k = 2) to every positive even integer."
            )
        )

        // 10. Sophie Germain Prime Infinitude
        var sgCount = 0
        var firstSg = "—"
        var lastSg = "—"
        val sgPts = ArrayList<Pair<Float, Float>>()
        for (i in primes.indices) {
            val p = primes[i]
            if (PrimeSieveEngine.isPrime64(2L * p + 1L)) {
                sgCount++
                if (firstSg == "—") firstSg = "$p → ${2 * p + 1}"
                lastSg = "$p → ${2 * p + 1}"
            }
            if (i % max(1, primes.size / 30) == 0) sgPts.add(p.toFloat() to sgCount.toFloat())
        }
        reports.add(
            ConjectureTestReport(
                id = "sophie_germain",
                name = "Sophie Germain Prime Infinitude",
                statement = "There exist infinitely many primes p such that 2p + 1 is also prime.",
                status = "Open Conjecture",
                rangeLabel = "p ≤ %,d".format(lim),
                verifiedCount = sgCount,
                counterexampleFound = false,
                firstExample = firstSg,
                largestExample = lastSg,
                chartPoints = sgPts,
                chartYLabel = "Count",
                limitationNote = "Heuristic density ~ 2 C₂ x / (ln x)² matches observed decay; infinitude remains unproved."
            )
        )

        return reports
    }
}
