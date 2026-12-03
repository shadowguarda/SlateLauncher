package com.slate.launcher.feature.search

import com.slate.launcher.core.model.MathEvaluationResult
import java.text.DecimalFormat
import kotlin.math.pow

/**
 * Pure-Kotlin math & unit conversion evaluator for Omni-Search.
 */
object MathEvaluator {

    private val numberFormat = DecimalFormat("#,##0.######")
    private val unitPattern = Regex(
        """^\s*(-?\d+(?:\.\d+)?)\s*([a-zA-Z]+)\s+(?:to|in)\s+([a-zA-Z]+)\s*$""",
    )

    fun evaluate(rawQuery: String): MathEvaluationResult? {
        val query = rawQuery.trim()
        if (query.isEmpty()) return null

        evaluateUnitConversion(query)?.let { return it }

        // Require at least one operator or parentheses so plain numbers don't trigger calculator
        if (!query.any { it in charArrayOf('+', '-', '*', '/', '%', '^', '(') }) {
            return null
        }

        val value = runCatching { Parser(query).parseExpression() }.getOrNull() ?: return null
        if (value.isNaN() || value.isInfinite()) return null

        return MathEvaluationResult(
            expression = query,
            result = numberFormat.format(value),
        )
    }

    private fun evaluateUnitConversion(query: String): MathEvaluationResult? {
        val match = unitPattern.matchEntire(query) ?: return null
        val amount = match.groupValues[1].toDoubleOrNull() ?: return null
        val from = match.groupValues[2].lowercase()
        val to = match.groupValues[3].lowercase()

        val converted: Double? = when (from to to) {
            "km" to "mi" -> amount * 0.621371
            "mi" to "km" -> amount * 1.609344
            "m" to "ft" -> amount * 3.28084
            "ft" to "m" -> amount * 0.3048
            "cm" to "in" -> amount * 0.393701
            "in" to "cm" -> amount * 2.54
            "kg" to "lb", "kg" to "lbs" -> amount * 2.20462
            "lb" to "kg", "lbs" to "kg" -> amount * 0.453592
            "c" to "f" -> (amount * 9.0 / 5.0) + 32.0
            "f" to "c" -> (amount - 32.0) * 5.0 / 9.0
            "gb" to "mb" -> amount * 1024.0
            "mb" to "gb" -> amount / 1024.0
            "tb" to "gb" -> amount * 1024.0
            "gb" to "tb" -> amount / 1024.0
            else -> null
        }

        return converted?.let {
            MathEvaluationResult(
                expression = query,
                result = "${numberFormat.format(it)} $to",
                unitNote = "$amount $from → $to",
            )
        }
    }

    private class Parser(private val input: String) {
        private var pos = -1
        private var ch = 0

        private fun nextChar() {
            ch = if (++pos < input.length) input[pos].code else -1
        }

        private fun eat(charToEat: Int): Boolean {
            while (ch == ' '.code) nextChar()
            if (ch == charToEat) {
                nextChar()
                return true
            }
            return false
        }

        fun parseExpression(): Double {
            nextChar()
            val x = parseAddSub()
            while (ch == ' '.code) nextChar()
            if (pos < input.length) throw IllegalArgumentException("Unexpected char")
            return x
        }

        private fun parseAddSub(): Double {
            var x = parseMulDiv()
            while (true) {
                when {
                    eat('+'.code) -> x += parseMulDiv()
                    eat('-'.code) -> x -= parseMulDiv()
                    else -> return x
                }
            }
        }

        private fun parseMulDiv(): Double {
            var x = parseFactor()
            while (true) {
                when {
                    eat('*'.code) -> x *= parseFactor()
                    eat('/'.code) -> x /= parseFactor()
                    eat('%'.code) -> x %= parseFactor()
                    else -> return x
                }
            }
        }

        private fun parseFactor(): Double {
            if (eat('+'.code)) return parseFactor()
            if (eat('-'.code)) return -parseFactor()

            var x: Double
            val startPos = pos
            if (eat('('.code)) {
                x = parseAddSub()
                if (!eat(')'.code)) throw IllegalArgumentException("Missing ')'")
            } else if (ch in '0'.code..'9'.code || ch == '.'.code) {
                while (ch in '0'.code..'9'.code || ch == '.'.code) nextChar()
                x = input.substring(startPos, pos).toDouble()
            } else {
                throw IllegalArgumentException("Unexpected char")
            }

            if (eat('^'.code)) x = x.pow(parseFactor())
            return x
        }
    }
}
