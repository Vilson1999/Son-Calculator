package com.example.calculator

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

sealed interface EvaluationResult {
    data class Success(val formattedValue: String, val rawValue: BigDecimal) : EvaluationResult
    data object DivideByZero : EvaluationResult
    data object Incomplete : EvaluationResult
    data object Invalid : EvaluationResult
}

object ArithmeticEngine {

    private val DIVISION_CONTEXT = MathContext(12, RoundingMode.HALF_UP)
    private const val MAX_PLAIN_DIGITS = 12

    fun isOperator(ch: Char): Boolean = ch == '+' || ch == '−' || ch == '-' || ch == '×' || ch == '÷'

    fun normalizeOperator(op: Char): Char = when (op) {
        '-' -> '−'
        '*' -> '×'
        '/' -> '÷'
        else -> op
    }

    /**
     * Evaluates a basic arithmetic expression containing numbers, +, −, ×, ÷.
     * Supports standard operator precedence (×, ÷ before +, −) and leading negative numbers.
     */
    fun evaluate(expression: String): EvaluationResult {
        val cleaned = expression.replace(",", "").replace(" ", "")
        if (cleaned.isEmpty()) return EvaluationResult.Incomplete

        val tokens = tokenize(cleaned) ?: return EvaluationResult.Invalid
        if (tokens.isEmpty()) return EvaluationResult.Incomplete

        // If the expression ends with an operator, it is incomplete for live preview
        if (tokens.last() is Token.Op) return EvaluationResult.Incomplete

        // Require at least one operator to treat as a binary/computed expression
        val hasOperator = tokens.any { it is Token.Op }
        if (!hasOperator && tokens.size == 1) {
            val single = (tokens.first() as? Token.Num)?.value ?: return EvaluationResult.Invalid
            return EvaluationResult.Success(formatBigDecimal(single), single)
        }

        return try {
            val value = evaluateTokens(tokens) ?: return EvaluationResult.DivideByZero
            EvaluationResult.Success(formatBigDecimal(value), value)
        } catch (_: ArithmeticException) {
            EvaluationResult.Invalid
        }
    }

    /**
     * Returns true if the expression contains at least one arithmetic operator (+, −, ×, ÷).
     */
    fun hasBinaryOperation(expression: String): Boolean {
        val cleaned = expression.replace(",", "").replace(" ", "")
        val tokens = tokenize(cleaned) ?: return false
        return tokens.any { it is Token.Op }
    }

    /**
     * Formats an expression for display with thousand separators on integer parts.
     */
    fun formatExpressionForDisplay(expression: String): String {
        if (expression.isEmpty()) return ""
        val sb = StringBuilder()
        var i = 0
        while (i < expression.length) {
            val ch = expression[i]
            if (isOperator(ch)) {
                val isLeadingUnaryMinus = (ch == '−' || ch == '-') &&
                    (i == 0 || isOperator(expression[i - 1]))
                if (isLeadingUnaryMinus) {
                    sb.append('−')
                } else {
                    sb.append(' ').append(normalizeOperator(ch)).append(' ')
                }
                i++
            } else {
                val start = i
                while (i < expression.length && !isOperator(expression[i])) {
                    i++
                }
                val numSegment = expression.substring(start, i)
                sb.append(formatNumberSegment(numSegment))
            }
        }
        return sb.toString()
    }

    private fun formatNumberSegment(segment: String): String {
        if (segment.isEmpty() || segment == ".") return segment
        val dotIndex = segment.indexOf('.')
        val intPart = if (dotIndex >= 0) segment.substring(0, dotIndex) else segment
        val fracPart = if (dotIndex >= 0) segment.substring(dotIndex) else ""

        if (intPart.isEmpty()) return ".$fracPart".replace("..", ".")

        val formattedInt = buildString {
            var count = 0
            for (idx in intPart.length - 1 downTo 0) {
                append(intPart[idx])
                count++
                if (count % 3 == 0 && idx > 0) {
                    append(',')
                }
            }
        }.reversed()

        return formattedInt + fracPart
    }

    fun formatBigDecimal(value: BigDecimal): String {
        val normalized = if (value.compareTo(BigDecimal.ZERO) == 0) {
            BigDecimal.ZERO
        } else {
            value.stripTrailingZeros()
        }

        val absVal = normalized.abs()
        if (absVal.compareTo(BigDecimal.ZERO) != 0 &&
            (absVal >= BigDecimal("1E12") || absVal < BigDecimal("1E-9"))
        ) {
            val sciFormat = DecimalFormat("0.######E0", DecimalFormatSymbols(Locale.US))
            return sciFormat.format(normalized).replace('-', '−')
        }

        val plain = normalized.toPlainString()
        val isNegative = plain.startsWith("-")
        val unsigned = if (isNegative) plain.substring(1) else plain
        val dotIndex = unsigned.indexOf('.')
        val intPart = if (dotIndex >= 0) unsigned.substring(0, dotIndex) else unsigned
        var fracPart = if (dotIndex >= 0) unsigned.substring(dotIndex) else ""

        // Cap decimal precision cleanly for display
        if (fracPart.length > MAX_PLAIN_DIGITS + 1) {
            val rounded = normalized.setScale(MAX_PLAIN_DIGITS, RoundingMode.HALF_UP).stripTrailingZeros()
            return formatBigDecimal(rounded)
        }

        val groupedInt = buildString {
            var count = 0
            for (idx in intPart.length - 1 downTo 0) {
                append(intPart[idx])
                count++
                if (count % 3 == 0 && idx > 0) {
                    append(',')
                }
            }
        }.reversed()

        if (fracPart == ".") fracPart = ""
        return (if (isNegative) "−" else "") + groupedInt + fracPart
    }

    private sealed interface Token {
        data class Num(val value: BigDecimal) : Token
        data class Op(val symbol: Char) : Token
    }

    private fun tokenize(input: String): List<Token>? {
        val tokens = mutableListOf<Token>()
        var i = 0
        while (i < input.length) {
            val ch = input[i]
            val isUnaryMinus = (ch == '−' || ch == '-') &&
                (tokens.isEmpty() || tokens.last() is Token.Op)

            if (ch.isDigit() || ch == '.' || isUnaryMinus) {
                val start = i
                if (isUnaryMinus) i++
                var hasDot = false
                var hasDigit = false
                while (i < input.length) {
                    val c = input[i]
                    if (c.isDigit()) {
                        hasDigit = true
                        i++
                    } else if (c == '.') {
                        if (hasDot) return null
                        hasDot = true
                        i++
                    } else {
                        break
                    }
                }
                if (!hasDigit) {
                    // Trailing unary minus or lone "."
                    if (i == input.length && isUnaryMinus) {
                        tokens.add(Token.Op('−'))
                        break
                    }
                    return null
                }
                val numStr = input.substring(start, i).replace('−', '-')
                val decimal = numStr.toBigDecimalOrNull() ?: return null
                tokens.add(Token.Num(decimal))
            } else if (isOperator(ch)) {
                if (tokens.isEmpty() || tokens.last() is Token.Op) return null
                tokens.add(Token.Op(normalizeOperator(ch)))
                i++
            } else {
                return null
            }
        }
        return tokens
    }

    private fun evaluateTokens(tokens: List<Token>): BigDecimal? {
        // First pass: multiplication and division
        val reduced = mutableListOf<Token>()
        var i = 0
        while (i < tokens.size) {
            val token = tokens[i]
            if (token is Token.Op && (token.symbol == '×' || token.symbol == '÷')) {
                val left = (reduced.removeAt(reduced.lastIndex) as Token.Num).value
                val right = (tokens[i + 1] as Token.Num).value
                val res = if (token.symbol == '×') {
                    left.multiply(right)
                } else {
                    if (right.compareTo(BigDecimal.ZERO) == 0) return null
                    left.divide(right, DIVISION_CONTEXT)
                }
                reduced.add(Token.Num(res))
                i += 2
            } else {
                reduced.add(token)
                i++
            }
        }

        // Second pass: addition and subtraction
        var acc = (reduced.first() as Token.Num).value
        var j = 1
        while (j < reduced.size) {
            val op = (reduced[j] as Token.Op).symbol
            val right = (reduced[j + 1] as Token.Num).value
            acc = when (op) {
                '+' -> acc.add(right)
                '−' -> acc.subtract(right)
                else -> acc
            }
            j += 2
        }
        return acc
    }
}
