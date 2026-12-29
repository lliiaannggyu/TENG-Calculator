package com.tengwear.calculator.logic

import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToLong

/** 函数绘图「分析」页数据：奇偶性、定义域、增减性、单调区间、最高/最低点。 */
data class FunctionAnalysis(
    val parity: String,
    val domain: String,
    val monotonicity: String,
    val increasing: List<String>,
    val decreasing: List<String>,
    val maxPoint: String,
    val minPoint: String,
)

object FunctionAnalyzer {

    private const val SCAN_MIN = -100.0
    private const val SCAN_MAX = 100.0
    private const val SAMPLES = 4000

    private data class DomainPiece(
        val left: Double?,
        val right: Double?,
        val leftClosed: Boolean,
        val rightClosed: Boolean,
    )

    fun analyze(expression: String): FunctionAnalysis {
        val mono: MonotonicityResult? = try {
            MonotonicitySolver.solve(expression)
        } catch (_: Exception) {
            null
        }

        val domain = domainPieces(expression)
        val intervals = mono?.intervals ?: emptyList()
        val inc = intervals.filter { it.increasing }
        val dec = intervals.filter { !it.increasing }
        val monoLabel = when {
            intervals.isEmpty() -> "常函数（无单调性）"
            dec.isEmpty() -> "单调递增"
            inc.isEmpty() -> "单调递减"
            else -> "有增有减"
        }
        val (maxText, minText) = extremePoints(expression, mono, domain)

        return FunctionAnalysis(
            parity = parity(expression),
            domain = formatDomain(domain),
            monotonicity = monoLabel,
            increasing = inc.map { MonotonicitySolver.intervalDisplay(it) },
            decreasing = dec.map { MonotonicitySolver.intervalDisplay(it) },
            maxPoint = maxText,
            minPoint = minText,
        )
    }

    // ============ 奇偶性（数值判定） ============

    private fun parity(expr: String): String {
        val probes = doubleArrayOf(
            0.137, 0.31, 0.5, 0.777, 1.0, 1.234, 1.9, 2.5,
            3.14159, 4.2, 5.7, 7.3, 9.9, 12.5, 17.0, 23.3, 31.0, 47.0
        )
        var evaluated = 0
        var even = true
        var odd = true
        for (x in probes) {
            val fx = ExpressionEvaluator.evaluate(expr, x)?.takeIf { it.isFinite() }
            val fm = ExpressionEvaluator.evaluate(expr, -x)?.takeIf { it.isFinite() }
            if (fx == null && fm == null) continue
            if (fx == null || fm == null) return "非奇非偶（定义域不关于原点对称）"
            evaluated++
            val scale = maxOf(1.0, abs(fx), abs(fm))
            if (abs(fm - fx) > 1e-6 * scale) even = false
            if (abs(fm + fx) > 1e-6 * scale) odd = false
            if (!even && !odd) return "非奇非偶"
        }
        if (evaluated == 0) return "无法判断"
        return when {
            even && odd -> "既是奇函数又是偶函数（f(x)=0）"
            even -> "偶函数（关于 y 轴对称）"
            odd -> "奇函数（关于原点对称）"
            else -> "非奇非偶"
        }
    }

    // ============ 定义域（数值扫描 + 边界二分） ============

    private fun isDefined(expr: String, x: Double): Boolean {
        val v = ExpressionEvaluator.evaluate(expr, x) ?: return false
        return v.isFinite()
    }

    private fun domainPieces(expr: String): List<DomainPiece> {
        val n = SAMPLES
        val xs = DoubleArray(n + 1)
        val def = BooleanArray(n + 1)
        for (i in 0..n) {
            val raw = SCAN_MIN + (SCAN_MAX - SCAN_MIN) * i / n
            val x = Math.round(raw * 1e6) / 1e6
            xs[i] = x
            def[i] = isDefined(expr, x)
        }
        val pieces = ArrayList<DomainPiece>()
        var i = 0
        while (i <= n) {
            if (!def[i]) {
                i++
                continue
            }
            val start = i
            while (i <= n && def[i]) i++
            val end = i - 1

            var left: Double? = null
            var leftClosed = true
            if (start > 0) {
                var lo = xs[start - 1]
                var hi = xs[start]
                repeat(60) {
                    val mid = (lo + hi) / 2
                    if (isDefined(expr, mid)) hi = mid else lo = mid
                }
                val b = roundBoundary((lo + hi) / 2)
                left = b
                leftClosed = isDefined(expr, b)
            }
            var right: Double? = null
            var rightClosed = true
            if (end < n) {
                var lo = xs[end]
                var hi = xs[end + 1]
                repeat(60) {
                    val mid = (lo + hi) / 2
                    if (isDefined(expr, mid)) lo = mid else hi = mid
                }
                val b = roundBoundary((lo + hi) / 2)
                right = b
                rightClosed = isDefined(expr, b)
            }
            pieces.add(DomainPiece(left, right, leftClosed, rightClosed))
        }
        return pieces
    }

    private fun roundBoundary(v: Double): Double {
        val r = Math.round(v * 1e6) / 1e6
        return if (abs(r - r.roundToLong()) < 1e-9) r.roundToLong().toDouble() else r
    }

    private fun fmt(v: Double): String {
        val r = Math.round(v * 1e6) / 1e6
        if (abs(r - r.roundToLong()) < 1e-9) return r.roundToLong().toString()
        return String.format(Locale.US, "%.6f", r).trimEnd('0').trimEnd('.')
    }

    private fun formatDomain(pieces: List<DomainPiece>): String {
        if (pieces.isEmpty()) return "不存在（无实数定义）"
        if (pieces.size == 1 && pieces[0].left == null && pieces[0].right == null) {
            return "R（全体实数）"
        }
        return pieces.joinToString(" \u222A ") { p ->
            val leftText = if (p.left == null) "(-\u221E" else
                (if (p.leftClosed) "[" else "(") + fmt(p.left)
            val rightText = if (p.right == null) "+\u221E)" else
                fmt(p.right) + (if (p.rightClosed) "]" else ")")
            "$leftText, $rightText"
        }
    }

    // ============ 最高点 / 最低点 ============

    private fun num(v: Double): String = MonotonicitySolver.num(v)

    private fun extremePoints(
        expr: String,
        mono: MonotonicityResult?,
        domain: List<DomainPiece>,
    ): Pair<String, String> {
        // 多项式：由次数与首项系数可严格判断两端走向
        val poly = try {
            PolynomialSolver.fit(expr, maxDeg = 4)
        } catch (_: Exception) {
            null
        }
        if (poly != null) return polyExtremes(poly, mono)

        // ---- 一般函数：数值采样 ----
        var maxVal = Double.NEGATIVE_INFINITY
        var maxAt = 0.0
        var minVal = Double.POSITIVE_INFINITY
        var minAt = 0.0
        var found = false
        val n = 2000
        for (i in 0..n) {
            val x = SCAN_MIN + (SCAN_MAX - SCAN_MIN) * i / n
            val y = ExpressionEvaluator.evaluate(expr, x) ?: continue
            if (!y.isFinite()) continue
            found = true
            if (y > maxVal) {
                maxVal = y
                maxAt = x
            }
            if (y < minVal) {
                minVal = y
                minAt = x
            }
        }
        if (!found) return "\u2014" to "\u2014"

        // 候选极值：采样最大值/最小值 + 数值求解器给出的局部极值
        val maxCandidates = ArrayList<Pair<Double, Double>>() // x to y
        val minCandidates = ArrayList<Pair<Double, Double>>()
        maxCandidates.add(Pair(maxAt, maxVal))
        minCandidates.add(Pair(minAt, minVal))
        mono?.extrema?.forEach { ex ->
            if (ex.isMax) maxCandidates.add(Pair(ex.x, ex.y)) else minCandidates.add(Pair(ex.x, ex.y))
        }
        // 取最高（最低）的值；同值有多个时取 |x| 最小的那个
        // （如 sin 的最高点取 x = 1.5708，而不是 45.5531）
        val bestMax = maxCandidates.maxOf { it.second }
        val bestMaxAt = maxCandidates
            .filter { it.second >= bestMax - 1e-7 }
            .minByOrNull { abs(it.first) }?.first ?: maxAt
        val bestMin = minCandidates.minOf { it.second }
        val bestMinAt = minCandidates
            .filter { it.second <= bestMin + 1e-7 }
            .minByOrNull { abs(it.first) }?.first ?: minAt

        var unboundedAbove = false
        var unboundedBelow = false

        // 远端正负方向是否发散（如 x^3、e^x、√x）
        val farSamples = doubleArrayOf(1e2, 1e3, 1e4, 1e5)
        for (sign in doubleArrayOf(1.0, -1.0)) {
            val vals = ArrayList<Double>()
            for (d in farSamples) {
                val v = ExpressionEvaluator.evaluate(expr, sign * d) ?: continue
                if (v.isFinite()) vals.add(v)
            }
            if (vals.size >= 2) {
                val increasing = vals.zipWithNext().all { (a, b) -> b > a }
                val decreasing = vals.zipWithNext().all { (a, b) -> b < a }
                if (increasing && vals.last() > maxOf(1.0, abs(bestMax)) * 10) unboundedAbove = true
                if (decreasing && vals.last() < -maxOf(1.0, abs(bestMin)) * 10) unboundedBelow = true
                if (vals.any { it > 1e7 }) unboundedAbove = true
                if (vals.any { it < -1e7 }) unboundedBelow = true
            }
        }

        // 定义域开边界附近是否发散（如 1/x 在 0 附近）
        for (p in domain) {
            p.left?.let { b ->
                if (!p.leftClosed) {
                    for (eps in doubleArrayOf(1e-3, 1e-5, 1e-7, 1e-9)) {
                        val v = ExpressionEvaluator.evaluate(expr, b + eps) ?: continue
                        if (v > 1e5) unboundedAbove = true
                        if (v < -1e5) unboundedBelow = true
                    }
                }
            }
            p.right?.let { b ->
                if (!p.rightClosed) {
                    for (eps in doubleArrayOf(1e-3, 1e-5, 1e-7, 1e-9)) {
                        val v = ExpressionEvaluator.evaluate(expr, b - eps) ?: continue
                        if (v > 1e5) unboundedAbove = true
                        if (v < -1e5) unboundedBelow = true
                    }
                }
            }
        }

        val maxText = if (unboundedAbove) "\u221E（无最高点）"
        else "y = ${num(bestMax)}（x = ${num(bestMaxAt)}）"
        val minText = if (unboundedBelow) "-\u221E（无最低点）"
        else "y = ${num(bestMin)}（x = ${num(bestMinAt)}）"
        return maxText to minText
    }

    private fun polyExtremes(poly: PolyCoeffs, mono: MonotonicityResult?): Pair<String, String> {
        val c = poly.coeffs
        var deg = c.size - 1
        while (deg > 0 && abs(c[deg]) < 1e-12) deg--
        if (deg == 0) {
            val v = num(c[0])
            return "y = $v（常数函数）" to "y = $v（常数函数）"
        }
        if (deg % 2 == 1) {
            // 奇数次：两端一正一负无穷
            return "\u221E（无最高点）" to "-\u221E（无最低点）"
        }
        val ext = mono?.extrema ?: emptyList()
        return if (c[deg] > 0) {
            val mins = ext.filter { !it.isMax }
            val best = mins.minByOrNull { it.y }
            val minText = if (best != null) "y = ${num(best.y)}（x = ${num(best.x)}）" else "\u2014"
            "\u221E（无最高点）" to minText
        } else {
            val maxes = ext.filter { it.isMax }
            val best = maxes.maxByOrNull { it.y }
            val maxText = if (best != null) "y = ${num(best.y)}（x = ${num(best.x)}）" else "\u2014"
            maxText to "-\u221E（无最低点）"
        }
    }
}
