package com.example.math

import androidx.compose.runtime.Immutable
import java.math.BigInteger
import kotlin.math.abs
import kotlin.math.sqrt

// --- 8 & 18. Modular Arithmetic, Quadratic Reciprocity & Primitive Roots ---

@Immutable
data class ModularLabResult(
    val baseA: Long,
    val expE: Long,
    val modP: Long,
    val modQ: Long,
    val modPowResult: Long,
    val modInverse: Long?,
    val legendreAP: Int,
    val jacobiAQ: Int,
    val eulerCriterionValue: Long,
    val modularSqrt: Long?,
    val reciprocityLeft: Int,
    val reciprocityRight: Int,
    val reciprocityHolds: Boolean,
    val primitiveRoots: List<Int>,
    val primitiveRootCount: Int,
    val primitiveRootFrequencyPct: Double
)

// --- 9 & 27. Gaussian & Eisenstein Primes ---

@Immutable
data class LatticePrimePoint(
    val a: Int,
    val b: Int,
    val norm: Int,
    val isInertAxis: Boolean
)

// --- 10. Quadratic Fields & Class Numbers ---

@Immutable
data class PrimeSplittingEntry(
    val prime: Int,
    val behavior: String, // "Splits", "Inert", "Ramifies"
    val formRepresentation: String
)

@Immutable
data class QuadraticFieldResult(
    val d: Int,
    val discriminant: Int,
    val isImaginary: Boolean,
    val classNumber: Int?,
    val reducedForms: List<String>,
    val splittingTable: List<PrimeSplittingEntry>
)

// --- 11. Elliptic Curves over F_p ---

@Immutable
data class EllipticCurveResult(
    val a: Int,
    val b: Int,
    val p: Int,
    val discriminantModP: Int,
    val isSingular: Boolean,
    val points: List<Pair<Int, Int>>,
    val groupOrder: Int,
    val frobeniusTrace: Int,
    val hasseBound: Double,
    val hasseTraceCurve: List<Triple<Float, Float, Float>> // (prime, a_p, 2*sqrt(p))
)

// --- 12. p-adic Number Theory & Hensel Lifting ---

@Immutable
data class HenselStep(
    val powerK: Int,
    val modulus: Long,
    val root: Long,
    val residualModNext: Long
)

@Immutable
data class PAdicResult(
    val p: Int,
    val n: Long,
    val valuation: Int,
    val pAdicNormLabel: String,
    val pAdicExpansion: String,
    val henselTargetA: Long,
    val henselLiftSteps: List<HenselStep>,
    val henselNote: String
)

// --- 21 & 22. Fibonacci/Lucas Primes & Cyclotomic Polynomials ---

@Immutable
data class RecurrencePrimeEntry(
    val index: Int,
    val value: Long,
    val indexIsPrime: Boolean
)

@Immutable
data class CyclotomicResult(
    val n: Int,
    val degreePhi: Int,
    val coefficients: List<Int>, // constant term first -> x^k
    val formattedPolynomial: String,
    val evalAt2: Long,
    val primeDivisorsOfEval2: List<Long>
)

object AlgebraicNumberTheoryEngine {

    fun modPow(base: Long, exp: Long, mod: Long): Long {
        if (mod <= 1L) return 0L
        var result = 1L
        var b = ((base % mod) + mod) % mod
        var e = exp
        while (e > 0L) {
            if ((e and 1L) == 1L) {
                result = BigInteger.valueOf(result).multiply(BigInteger.valueOf(b)).mod(BigInteger.valueOf(mod)).toLong()
            }
            b = BigInteger.valueOf(b).multiply(BigInteger.valueOf(b)).mod(BigInteger.valueOf(mod)).toLong()
            e = e ushr 1
        }
        return result
    }

    fun modInverse(a: Long, m: Long): Long? {
        if (m <= 1L) return null
        var t = 0L
        var newT = 1L
        var r = m
        var newR = ((a % m) + m) % m
        while (newR != 0L) {
            val q = r / newR
            val tmpT = t - q * newT
            t = newT
            newT = tmpT
            val tmpR = r - q * newR
            r = newR
            newR = tmpR
        }
        if (r != 1L) return null
        return if (t < 0L) t + m else t
    }

    /**
     * Exact Jacobi symbol (a / n) for odd positive n. Equals Legendre symbol when n is an odd prime.
     */
    fun jacobiSymbol(aIn: Long, nIn: Long): Int {
        if (nIn <= 0L || nIn % 2L == 0L) return 0
        var a = ((aIn % nIn) + nIn) % nIn
        var n = nIn
        var result = 1
        while (a != 0L) {
            while ((a and 1L) == 0L) {
                a = a ushr 1
                val nMod8 = n and 7L
                if (nMod8 == 3L || nMod8 == 5L) result = -result
            }
            val tmp = a
            a = n
            n = tmp
            if ((a and 3L) == 3L && (n and 3L) == 3L) result = -result
            a %= n
        }
        return if (n == 1L) result else 0
    }

    /**
     * Tonelli–Shanks algorithm for modular square root x^2 ≡ n (mod p) for odd prime p.
     */
    fun tonelliShanks(nIn: Long, p: Long): Long? {
        val n = ((nIn % p) + p) % p
        if (n == 0L) return 0L
        if (p == 2L) return n
        if (jacobiSymbol(n, p) != 1) return null
        if (p % 4L == 3L) return modPow(n, (p + 1L) / 4L, p)

        var q = p - 1L
        var s = 0
        while ((q and 1L) == 0L) {
            q = q ushr 1
            s++
        }
        var z = 2L
        while (jacobiSymbol(z, p) != -1) z++

        var m = s
        var c = modPow(z, q, p)
        var t = modPow(n, q, p)
        var r = modPow(n, (q + 1L) / 2L, p)
        while (t != 1L) {
            var i = 1
            var temp = modPow(t, 2L, p)
            while (temp != 1L && i < m) {
                temp = modPow(temp, 2L, p)
                i++
            }
            val b = modPow(c, 1L shl (m - i - 1), p)
            m = i
            c = (b * b) % p
            t = (t * c) % p
            r = (r * b) % p
        }
        return r
    }

    fun findPrimitiveRoots(p: Int): List<Int> {
        if (p < 2 || !PrimeSieveEngine.isPrime64(p.toLong())) return emptyList()
        if (p == 2) return listOf(1)
        val phi = p - 1
        val primeFactors = ArrayList<Int>()
        var rem = phi
        var d = 2
        while (d * d <= rem) {
            if (rem % d == 0) {
                primeFactors.add(d)
                while (rem % d == 0) rem /= d
            }
            d++
        }
        if (rem > 1) primeFactors.add(rem)

        val roots = ArrayList<Int>()
        for (g in 2 until p) {
            var isRoot = true
            for (pf in primeFactors) {
                if (modPow(g.toLong(), (phi / pf).toLong(), p.toLong()) == 1L) {
                    isRoot = false
                    break
                }
            }
            if (isRoot) roots.add(g)
        }
        return roots
    }

    // 8 & 18. Modular Arithmetic, Quadratic Reciprocity & Primitive Roots Lab
    fun computeModularLab(a: Long, e: Long, p: Int, q: Int): ModularLabResult {
        val safeP = if (PrimeSieveEngine.isPrime64(p.toLong()) && p >= 3) p else 29
        val safeQ = if (PrimeSieveEngine.isPrime64(q.toLong()) && q >= 3 && q != safeP) q else if (safeP == 29) 17 else 29

        val powRes = modPow(a, e.coerceAtLeast(0L), safeP.toLong())
        val inv = modInverse(a, safeP.toLong())
        val leg = jacobiSymbol(a, safeP.toLong())
        val jac = jacobiSymbol(a, safeQ.toLong())
        val euler = modPow(a, ((safeP - 1) / 2).toLong(), safeP.toLong())
        val sqrtMod = tonelliShanks(a, safeP.toLong())

        val recLeft = jacobiSymbol(safeP.toLong(), safeQ.toLong()) * jacobiSymbol(safeQ.toLong(), safeP.toLong())
        val recRight = if (((safeP - 1) / 2) * ((safeQ - 1) / 2) % 2 == 0) 1 else -1

        val roots = if (safeP <= 500) findPrimitiveRoots(safeP) else emptyList()
        val freq = if (safeP > 1) roots.size.toDouble() / (safeP - 1) * 100.0 else 0.0

        return ModularLabResult(
            baseA = a,
            expE = e,
            modP = safeP.toLong(),
            modQ = safeQ.toLong(),
            modPowResult = powRes,
            modInverse = inv,
            legendreAP = leg,
            jacobiAQ = jac,
            eulerCriterionValue = euler,
            modularSqrt = sqrtMod,
            reciprocityLeft = recLeft,
            reciprocityRight = recRight,
            reciprocityHolds = recLeft == recRight,
            primitiveRoots = roots.take(20),
            primitiveRootCount = roots.size,
            primitiveRootFrequencyPct = freq
        )
    }

    // 9 & 27. Gaussian Primes Z[i] in [-radius, radius]^2
    fun generateGaussianPrimes(radius: Int = 22): List<LatticePrimePoint> {
        val r = radius.coerceIn(8, 32)
        val list = ArrayList<LatticePrimePoint>()
        for (a in -r..r) {
            for (b in -r..r) {
                if (a == 0 && b == 0) continue
                val norm = a * a + b * b
                val isPrime = when {
                    a == 0 -> abs(b) % 4 == 3 && PrimeSieveEngine.isPrime64(abs(b).toLong())
                    b == 0 -> abs(a) % 4 == 3 && PrimeSieveEngine.isPrime64(abs(a).toLong())
                    else -> PrimeSieveEngine.isPrime64(norm.toLong())
                }
                if (isPrime) {
                    list.add(LatticePrimePoint(a, b, norm, a == 0 || b == 0))
                }
            }
        }
        return list
    }

    // 9 & 27. Eisenstein Primes Z[ω] (norm = a^2 - ab + b^2)
    fun generateEisensteinPrimes(radius: Int = 18): List<LatticePrimePoint> {
        val r = radius.coerceIn(6, 26)
        val list = ArrayList<LatticePrimePoint>()
        for (a in -r..r) {
            for (b in -r..r) {
                if (a == 0 && b == 0) continue
                val norm = a * a - a * b + b * b
                // Associates of rational primes p ≡ 2 (mod 3) lie on the 6 unit axes: b=0, a=0, or a=b
                val isAxis = (a == 0 || b == 0 || a == b)
                val isPrime = if (isAxis) {
                    val m = maxOf(abs(a), abs(b))
                    m % 3 == 2 && PrimeSieveEngine.isPrime64(m.toLong())
                } else {
                    PrimeSieveEngine.isPrime64(norm.toLong())
                }
                if (isPrime) {
                    list.add(LatticePrimePoint(a, b, norm, isAxis))
                }
            }
        }
        return list
    }

    // 10. Quadratic Fields Q(sqrt(d)) & Class Numbers via Reduced Binary Quadratic Forms
    fun analyzeQuadraticField(d: Int): QuadraticFieldResult {
        val disc = if (((d % 4) + 4) % 4 == 1) d else 4 * d
        val isImag = d < 0

        val reducedForms = ArrayList<String>()
        var classNumber: Int? = null
        if (isImag) {
            // Enumerate all primitive reduced positive-definite forms ax^2 + bxy + cy^2 of discriminant D = b^2 - 4ac < 0
            // Conditions: |b| <= a <= c, and if |b|==a or a==c then b >= 0, gcd(a, |b|, c) == 1
            val absD = -disc
            val maxA = sqrt(absD / 3.0).toInt()
            var h = 0
            for (a in 1..maxA) {
                for (b in -a..a) {
                    val num = b * b + absD
                    if (num % (4 * a) != 0) continue
                    val c = num / (4 * a)
                    if (c < a) continue
                    if ((abs(b) == a || a == c) && b < 0) continue
                    if (PrimeSieveEngine.gcd(PrimeSieveEngine.gcd(a, abs(b)), c) != 1) continue
                    h++
                    if (reducedForms.size < 12) {
                        val bPart = when {
                            b == 0 -> ""
                            b == 1 -> " + xy"
                            b == -1 -> " − xy"
                            b > 0 -> " + ${b}xy"
                            else -> " − ${-b}xy"
                        }
                        val aPart = if (a == 1) "x²" else "${a}x²"
                        val cPart = if (c == 1) "y²" else "${c}y²"
                        reducedForms.add("$aPart$bPart + $cPart")
                    }
                }
            }
            classNumber = h
        }

        // Splitting behavior of small rational primes p in O_K
        val testPrimes = listOf(2, 3, 5, 7, 11, 13, 17, 19, 23, 29, 31)
        val table = testPrimes.map { p ->
            val behavior = when {
                disc % p == 0 -> "Ramifies"
                p == 2 -> {
                    val dMod8 = ((disc % 8) + 8) % 8
                    if (dMod8 == 1) "Splits" else "Inert"
                }
                else -> {
                    val kr = jacobiSymbol(disc.toLong(), p.toLong())
                    if (kr == 1) "Splits" else "Inert"
                }
            }
            val rep = if (isImag && behavior != "Inert") {
                findFormRep(p, -d) ?: "Non-principal ideal"
            } else if (!isImag && behavior == "Splits") {
                "Splits into 𝔭₁𝔭₂"
            } else "—"
            PrimeSplittingEntry(p, behavior, rep)
        }

        return QuadraticFieldResult(
            d = d,
            discriminant = disc,
            isImaginary = isImag,
            classNumber = classNumber,
            reducedForms = reducedForms,
            splittingTable = table
        )
    }

    private fun findFormRep(p: Int, k: Int): String? {
        var y = 0
        while (k * y * y <= p) {
            val rem = p - k * y * y
            val x = sqrt(rem.toDouble()).toInt()
            if (x * x == rem) return "$x² + $k·$y²"
            y++
        }
        return null
    }

    // 11. Elliptic Curve Arithmetic y^2 ≡ x^3 + a*x + b (mod p) & Hasse Bound
    fun analyzeEllipticCurve(a: Int, b: Int, p: Int): EllipticCurveResult {
        val safeP = if (PrimeSieveEngine.isPrime64(p.toLong()) && p in 5..199) p else 37
        val disc = ((4 * a * a * a + 27 * b * b) % safeP + safeP) % safeP
        val isSingular = disc == 0

        val points = ArrayList<Pair<Int, Int>>()
        if (!isSingular) {
            for (x in 0 until safeP) {
                val rhs = (((x.toLong() * x * x + a.toLong() * x + b) % safeP) + safeP) % safeP
                if (rhs == 0L) {
                    points.add(x to 0)
                } else if (jacobiSymbol(rhs, safeP.toLong()) == 1) {
                    val y = tonelliShanks(rhs, safeP.toLong())?.toInt()
                    if (y != null) {
                        points.add(x to y)
                        if (y != safeP - y) points.add(x to (safeP - y))
                    }
                }
            }
        }
        val order = points.size + 1 // + point at infinity O
        val trace = safeP + 1 - order

        // Hasse trace curve across small primes q <= 157 where curve is non-singular
        val smallPrimes = PrimeSieveEngine.generateDataset(160L).smallPrimes
        val traceCurve = ArrayList<Triple<Float, Float, Float>>()
        for (q in smallPrimes) {
            if (q < 5) continue
            val dq = ((4 * a * a * a + 27 * b * b) % q + q) % q
            if (dq == 0) continue
            var cnt = 1 // infinity
            for (x in 0 until q) {
                val rhs = (((x.toLong() * x * x + a.toLong() * x + b) % q) + q) % q
                cnt += 1 + jacobiSymbol(rhs, q.toLong())
            }
            val aq = q + 1 - cnt
            traceCurve.add(Triple(q.toFloat(), aq.toFloat(), (2.0 * sqrt(q.toDouble())).toFloat()))
        }

        return EllipticCurveResult(
            a = a,
            b = b,
            p = safeP,
            discriminantModP = disc,
            isSingular = isSingular,
            points = points,
            groupOrder = order,
            frobeniusTrace = trace,
            hasseBound = 2.0 * sqrt(safeP.toDouble()),
            hasseTraceCurve = traceCurve
        )
    }

    // 12. p-adic Valuation, Expansion & Hensel's Lemma (lifting x^2 ≡ targetA mod p^k)
    fun analyzePAdic(p: Int, n: Long, targetA: Long): PAdicResult {
        val safeP = if (PrimeSieveEngine.isPrime64(p.toLong()) && p >= 2) p else 5
        val absN = abs(n).coerceAtLeast(1L)
        var tmp = absN
        var v = 0
        while (tmp % safeP == 0L) {
            tmp /= safeP
            v++
        }
        val normLabel = if (v == 0) "1" else "$safeP⁻$v (≈ ${"%.5f".format(Math.pow(safeP.toDouble(), -v.toDouble()))})"

        // Base-p expansion (least significant digit first: a_0 + a_1 p + a_2 p^2 + ...)
        val digits = ArrayList<Int>()
        var rem = absN
        while (rem > 0L) {
            digits.add((rem % safeP).toInt())
            rem /= safeP
        }
        val expansion = digits.mapIndexed { idx, d -> if (idx == 0) "$d" else "$d·$safeP^$idx" }.joinToString(" + ")

        // Hensel lifting for f(x) = x^2 - targetA ≡ 0 (mod p^k)
        val steps = ArrayList<HenselStep>()
        val safeTarget = targetA.coerceAtLeast(1L)
        val r0 = if (safeP >= 3) tonelliShanks(safeTarget, safeP.toLong()) else if (safeTarget % 2L == 1L) 1L else null
        val note: String
        if (r0 == null || safeP == 2) {
            note = if (safeP == 2) "Hensel lift shown for odd primes p ≥ 3 (f'(r) = 2r ≢ 0 mod p)."
            else "$safeTarget is not a quadratic residue mod $safeP, so x² ≡ $safeTarget has no root in ℤ_$safeP."
        } else {
            var root: Long = r0
            var mod = safeP.toLong()
            for (k in 1..4) {
                val nextMod = mod * safeP
                val fVal = root * root - safeTarget
                val residual = ((fVal % nextMod) + nextMod) % nextMod
                steps.add(HenselStep(powerK = k, modulus = mod, root = root, residualModNext = residual))
                if (k < 4) {
                    // Newton-Hensel step: r_{k+1} = r_k - f(r_k) * inv(f'(r_k), p) mod p^{k+1}
                    val invDeriv = modInverse((2L * root) % safeP, safeP.toLong()) ?: break
                    val t = ((-(fVal / mod) * invDeriv) % safeP + safeP) % safeP
                    root = (root + t * mod) % nextMod
                    mod = nextMod
                }
            }
            note = "Unique lift of √$safeTarget in ℤ_$safeP via f'(r) = 2r ≢ 0 (mod $safeP)."
        }

        return PAdicResult(
            p = safeP,
            n = n,
            valuation = v,
            pAdicNormLabel = normLabel,
            pAdicExpansion = expansion,
            henselTargetA = safeTarget,
            henselLiftSteps = steps,
            henselNote = note
        )
    }

    // 21. Fibonacci & Lucas Prime Explorer (up to F_92 / L_88 fitting in 64-bit Long)
    fun computeFibonacciAndLucasPrimes(): Pair<List<RecurrencePrimeEntry>, List<RecurrencePrimeEntry>> {
        val fibPrimes = ArrayList<RecurrencePrimeEntry>()
        var f0 = 0L
        var f1 = 1L
        for (n in 1..90) {
            if (PrimeSieveEngine.isPrime64(f1)) {
                fibPrimes.add(RecurrencePrimeEntry(n, f1, PrimeSieveEngine.isPrime64(n.toLong())))
            }
            val next = f0 + f1
            if (next < 0L) break
            f0 = f1
            f1 = next
        }

        val lucasPrimes = ArrayList<RecurrencePrimeEntry>()
        var l0 = 2L
        var l1 = 1L
        for (n in 0..86) {
            val cur = if (n == 0) l0 else l1
            if (PrimeSieveEngine.isPrime64(cur)) {
                lucasPrimes.add(RecurrencePrimeEntry(n, cur, PrimeSieveEngine.isPrime64(n.toLong())))
            }
            if (n >= 1) {
                val next = l0 + l1
                if (next < 0L) break
                l0 = l1
                l1 = next
            }
        }
        return fibPrimes to lucasPrimes
    }

    // 22. Cyclotomic Polynomial Φ_n(x) via recursive exact polynomial division over Z[x]
    fun computeCyclotomicPolynomial(n: Int): CyclotomicResult {
        val safeN = n.coerceIn(1, 30)
        // Compute Φ_d(x) for all divisors d of safeN
        val divisors = (1..safeN).filter { safeN % it == 0 }
        val cache = HashMap<Int, IntArray>()
        for (d in divisors) {
            // Start with x^d - 1
            var poly = IntArray(d + 1)
            poly[0] = -1
            poly[d] = 1
            for (k in divisors) {
                if (k < d && d % k == 0) {
                    poly = divideExactPoly(poly, cache[k]!!)
                }
            }
            cache[d] = poly
        }
        val coeffs = cache[safeN]!!
        val deg = coeffs.size - 1
        val formatted = formatPoly(coeffs)

        // Evaluate Φ_n(2) and factor it to show prime divisors p ≡ 1 (mod n)
        var eval2 = 0L
        var pow2 = 1L
        for (c in coeffs) {
            eval2 += c.toLong() * pow2
            pow2 *= 2L
        }
        val primeDivs = factorSmallLong(abs(eval2)).distinct()

        return CyclotomicResult(
            n = safeN,
            degreePhi = deg,
            coefficients = coeffs.toList(),
            formattedPolynomial = formatted,
            evalAt2 = eval2,
            primeDivisorsOfEval2 = primeDivs
        )
    }

    private fun divideExactPoly(num: IntArray, den: IntArray): IntArray {
        val rem = num.copyOf()
        val degN = num.size - 1
        val degD = den.size - 1
        val q = IntArray(degN - degD + 1)
        for (i in degN downTo degD) {
            val lead = rem[i] / den[degD]
            q[i - degD] = lead
            if (lead != 0) {
                for (j in 0..degD) {
                    rem[i - degD + j] -= lead * den[j]
                }
            }
        }
        return q
    }

    private fun formatPoly(coeffs: IntArray): String {
        val parts = ArrayList<String>()
        for (deg in coeffs.lastIndex downTo 0) {
            val c = coeffs[deg]
            if (c == 0) continue
            val sign = if (parts.isEmpty()) {
                if (c < 0) "−" else ""
            } else {
                if (c < 0) " − " else " + "
            }
            val absC = abs(c)
            val term = when {
                deg == 0 -> "$absC"
                deg == 1 -> if (absC == 1) "x" else "${absC}x"
                else -> if (absC == 1) "x^$deg" else "${absC}x^$deg"
            }
            parts.add("$sign$term")
        }
        return parts.joinToString("").ifEmpty { "0" }
    }

    private fun factorSmallLong(nIn: Long): List<Long> {
        var n = nIn
        val factors = ArrayList<Long>()
        if (n < 2L) return factors
        var d = 2L
        while (d * d <= n) {
            while (n % d == 0L) {
                factors.add(d)
                n /= d
            }
            d = if (d == 2L) 3L else d + 2L
        }
        if (n > 1L) factors.add(n)
        return factors
    }
}
