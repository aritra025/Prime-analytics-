package com.example

import com.example.math.DigitPatternFilter
import com.example.math.PrimeFilterQuery
import com.example.math.PrimeSieveEngine
import com.example.math.PrimeStatsAndFamiliesEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PrimeMathEngineTest {

    @Test
    fun exactMeisselPrimeCountingMatchesPublishedValuesUpToTenBillion() {
        assertEquals(168L, PrimeSieveEngine.exactPrimeCount(1_000L))
        assertEquals(1_229L, PrimeSieveEngine.exactPrimeCount(10_000L))
        assertEquals(9_592L, PrimeSieveEngine.exactPrimeCount(100_000L))
        assertEquals(78_498L, PrimeSieveEngine.exactPrimeCount(1_000_000L))
        assertEquals(664_579L, PrimeSieveEngine.exactPrimeCount(10_000_000L))
        assertEquals(5_761_455L, PrimeSieveEngine.exactPrimeCount(100_000_000L))
        assertEquals(50_847_534L, PrimeSieveEngine.exactPrimeCount(1_000_000_000L))
        assertEquals(455_052_511L, PrimeSieveEngine.exactPrimeCount(10_000_000_000L))
    }

    @Test
    fun tenBillionDatasetProducesRealTenDigitFrontierPrimesAndAnalytics() {
        val ds = PrimeSieveEngine.generateDataset(10_000_000_000L)
        assertEquals(455_052_511L, ds.exactTotalCount)
        assertTrue(ds.isSegmentedMode)
        // Largest prime below 10^10 is 9,999,999,967
        assertEquals(9_999_999_967L, ds.primes.last())
        assertTrue(ds.primes.size > 8_000)

        val gaps = PrimeSieveEngine.computePrimeGaps(ds)
        assertTrue(gaps.meanGap in 20.0..26.0) // ln(10^10) ≈ 23.02585
        assertTrue(gaps.maxGap >= 100)

        val density = PrimeSieveEngine.computeCumulativeDensity(ds)
        assertTrue(density.finalActual in 0.0454..0.0456)

        val win = PrimeSieveEngine.computeSlidingWindows(ds, 500)
        assertEquals(500, win.windowWidth)
        assertTrue(win.meanCount > 15.0)

        val benford = PrimeStatsAndFamiliesEngine.computeBenfordAnalysis(ds)
        assertEquals(9, benford.rows.size)
        // Multi-scale Benford sampling ensures digits 1..9 are all represented
        assertTrue(benford.rows.all { it.actualPct > 0.0 })
    }

    @Test
    fun primeGapsAndModuloComputationsAreAccurate() {
        val ds = PrimeSieveEngine.generateDataset(1_000L)
        val gaps = PrimeSieveEngine.computePrimeGaps(ds)
        assertEquals(20, gaps.maxGap)
        assertEquals(887L, gaps.maxGapStartPrime)

        val mod4 = PrimeSieveEngine.computeModuloHistogram(ds, 4)
        assertEquals(2, mod4.coprimeClasses)
        assertEquals(80, mod4.buckets[1].count)
        assertEquals(87, mod4.buckets[3].count)
    }

    @Test
    fun statsComplexityAndFamiliesProduceValidMetrics() {
        val ds = PrimeSieveEngine.generateDataset(5_000L)
        val entropy = PrimeStatsAndFamiliesEngine.computeDigitEntropy(ds)
        assertTrue(entropy.allDigitsEntropy in 2.5..3.33)
        assertTrue(entropy.lastDigitEntropy in 1.9..2.15)

        val superPrimes = PrimeStatsAndFamiliesEngine.computeSuperPrimes(ds)
        assertEquals(listOf(3L, 5L, 11L, 17L, 31L), superPrimes.sampleList.take(5))

        val kol = PrimeStatsAndFamiliesEngine.computeKolmogorov(ds)
        assertTrue(kol.indicatorRatio > kol.periodicBaselineRatio)

        val lz = PrimeStatsAndFamiliesEngine.computeLempelZiv(ds)
        assertTrue(lz.primeDigitsNormalized > lz.periodicNormalized)

        val (_, palItems) = PrimeStatsAndFamiliesEngine.filterPrimes(
            ds,
            PrimeFilterQuery(pattern = DigitPatternFilter.PALINDROME_10)
        )
        assertTrue(palItems.all { it.isPalindrome10 })
        assertTrue(palItems.any { it.value == 131L })
    }

    @Test
    fun analyticEngineRiemannRZetaZerosAndMertensAreAccurate() {
        val ds = PrimeSieveEngine.generateDataset(10_000L)
        val pnt = com.example.math.AnalyticNumberTheoryEngine.computePntLab(ds)
        assertEquals(1_229L, pnt.exactPi)
        assertTrue(pnt.riemannAbsError < pnt.liAbsError)
        assertTrue(pnt.andricaMax < 1.0)

        // First nontrivial zeta zero 1/2 + 14.134725i
        val z1 = com.example.math.AnalyticNumberTheoryEngine.riemannZeta(
            com.example.math.Complex(0.5, 14.134725)
        )
        assertTrue("Expected |ζ(1/2+14.134725i)| < 0.01, got ${z1.abs()}", z1.abs() < 0.01)

        // Mertens M(100) = 1 and Möbius mu(30) = -1, mu(12) = 0
        val mu = com.example.math.AnalyticNumberTheoryEngine.computeMobiusArray(100)
        assertEquals(-1, mu[30])
        assertEquals(0, mu[12])
        assertEquals(1, (1..100).sumOf { mu[it] })

        val ap = com.example.math.AnalyticNumberTheoryEngine.computeArithmeticProgression(ds, 4, 1)
        assertTrue(ap.isCoprime)
        assertTrue(kotlin.math.abs(ap.lFunctionAt1 - Math.PI / 4.0) < 0.01)
    }

    @Test
    fun algebraicEngineModularFieldsEllipticHenselAndCyclotomicAreAccurate() {
        val modLab = com.example.math.AlgebraicNumberTheoryEngine.computeModularLab(5L, 11L, 29, 17)
        assertTrue(modLab.reciprocityHolds)
        assertEquals(listOf(3, 5), com.example.math.AlgebraicNumberTheoryEngine.findPrimitiveRoots(7))

        // Tonelli-Shanks: x^2 ≡ 5 (mod 29) -> 11^2 = 121 ≡ 5 (mod 29)
        val root = modLab.modularSqrt!!
        assertEquals(5L, (root * root) % 29L)

        // Imaginary quadratic field class numbers
        assertEquals(1, com.example.math.AlgebraicNumberTheoryEngine.analyzeQuadraticField(-163).classNumber)
        assertEquals(3, com.example.math.AlgebraicNumberTheoryEngine.analyzeQuadraticField(-23).classNumber)
        assertEquals(2, com.example.math.AlgebraicNumberTheoryEngine.analyzeQuadraticField(-5).classNumber)

        // Elliptic curve Hasse bound |a_p| <= 2*sqrt(p)
        val ec = com.example.math.AlgebraicNumberTheoryEngine.analyzeEllipticCurve(1, 1, 37)
        assertTrue(kotlin.math.abs(ec.frobeniusTrace) <= ec.hasseBound)

        // Hensel lifting x^2 ≡ 6 (mod 5^4 = 625)
        val padic = com.example.math.AlgebraicNumberTheoryEngine.analyzePAdic(5, 350L, 6L)
        assertEquals(2, padic.valuation) // 350 = 25 * 14 -> v_5(350) = 2
        val lift4 = padic.henselLiftSteps.last()
        assertEquals(625L, lift4.modulus)
        assertEquals(0L, (lift4.root * lift4.root - 6L) % 625L)

        // Cyclotomic Φ_6(x) = x^2 - x + 1
        val phi6 = com.example.math.AlgebraicNumberTheoryEngine.computeCyclotomicPolynomial(6)
        assertEquals(listOf(1, -1, 1), phi6.coefficients)
    }

    @Test
    fun computationalGoldbachFactoringSievesPseudoprimesAndConjecturesAreAccurate() {
        // Goldbach G(100) = 6 pairs: (3,97),(11,89),(17,83),(29,71),(41,59),(47,53)
        val gb = com.example.math.ComputationalAndConjectureEngine.computeGoldbachLab(100, 500)
        assertEquals(6, gb.pairCount)

        // Constellation admissibility: (0,2,4) blocked by p=3; (0,2,6) admissible
        val ds = PrimeSieveEngine.generateDataset(2_000L)
        val bad = com.example.math.ComputationalAndConjectureEngine.analyzeConstellation(ds, listOf(0, 2, 4))
        assertEquals(false, bad.isAdmissible)
        assertEquals(3, bad.blockingPrime)
        val good = com.example.math.ComputationalAndConjectureEngine.analyzeConstellation(ds, listOf(0, 2, 6))
        assertTrue(good.isAdmissible)
        assertTrue(good.observedCount > 10)

        // All 4 factorization methods agree on 1,040,399 = 13 × 79 × 1013
        val factRes = com.example.math.ComputationalAndConjectureEngine.runFactorizationLab(1_040_399L)
        assertEquals(4, factRes.size)
        val expected = factRes.first().factors
        assertTrue(factRes.all { it.factors == expected })
        assertEquals(1_040_399L, expected.fold(1L) { acc, v -> acc * v })

        // All 4 sieves agree on π(10,000) = 1,229
        val sieves = com.example.math.ComputationalAndConjectureEngine.runSieveBenchmarks(10_000)
        assertEquals(4, sieves.size)
        assertTrue(sieves.all { it.primesFound == 1_229 })

        // Carmichael, Wieferich & Wilson primes verified live
        val pseudo = com.example.math.ComputationalAndConjectureEngine.computePseudoprimeAndSpecialLab(5_000)
        assertTrue(561 in pseudo.carmichaelNumbers)
        assertTrue(1729 in pseudo.carmichaelNumbers)
        assertEquals(listOf(1093, 3511), pseudo.wieferichPrimes)
        assertEquals(listOf(5, 13, 563), pseudo.wilsonPrimes)

        // All 10 conjecture tests complete with zero counterexamples
        val conjectures = com.example.math.ComputationalAndConjectureEngine.runAllConjectureTests(2_000, 6)
        assertEquals(10, conjectures.size)
        assertTrue(conjectures.none { it.counterexampleFound })
    }
}

