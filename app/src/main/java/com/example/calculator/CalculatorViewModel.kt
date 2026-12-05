package com.example.calculator

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CalculatorUiState(
    val rawExpression: String = "",
    val formattedExpression: String = "0",
    val resultText: String = "",
    val isError: Boolean = false,
    val isDivideByZero: Boolean = false,
    val hasEvaluated: Boolean = false,
    val history: List<HistoryEntry> = emptyList(),
    val isHistoryOpen: Boolean = false
) {
    val latestHistoryEntry: HistoryEntry?
        get() = history.firstOrNull()
}

class CalculatorViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = HistoryRepository(application.applicationContext)

    private val _uiState = MutableStateFlow(CalculatorUiState())
    val uiState: StateFlow<CalculatorUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val restored = repository.loadInitialState()
            _uiState.update { current ->
                computeDisplayState(
                    base = current.copy(
                        history = restored.history,
                        hasEvaluated = restored.hasEvaluated
                    ),
                    rawExpression = restored.currentExpression,
                    hasEvaluated = restored.hasEvaluated,
                    explicitEquals = restored.hasEvaluated
                )
            }
        }
    }

    fun onDigit(digit: Char) {
        if (digit !in '0'..'9') return
        _uiState.update { state ->
            val baseExpr = if (state.hasEvaluated || state.isError) "" else state.rawExpression
            val nextExpr = appendDigit(baseExpr, digit)
            val updated = computeDisplayState(
                base = state,
                rawExpression = nextExpr,
                hasEvaluated = false,
                explicitEquals = false
            )
            persistAsync(updated)
            updated
        }
    }

    fun onDecimal() {
        _uiState.update { state ->
            val baseExpr = if (state.hasEvaluated || state.isError) "" else state.rawExpression
            val nextExpr = appendDecimal(baseExpr)
            val updated = computeDisplayState(
                base = state,
                rawExpression = nextExpr,
                hasEvaluated = false,
                explicitEquals = false
            )
            persistAsync(updated)
            updated
        }
    }

    fun onOperator(operator: Char) {
        val op = ArithmeticEngine.normalizeOperator(operator)
        if (!ArithmeticEngine.isOperator(op)) return

        _uiState.update { state ->
            if (state.isError) return@update state

            var baseExpr = state.rawExpression
            if (state.hasEvaluated) {
                // Chain calculation from previous result
                val eval = ArithmeticEngine.evaluate(baseExpr)
                baseExpr = if (eval is EvaluationResult.Success) {
                    eval.rawValue.stripTrailingZeros().toPlainString().replace('-', '−')
                } else {
                    ""
                }
            }

            val nextExpr = appendOperator(baseExpr, op)
            val updated = computeDisplayState(
                base = state,
                rawExpression = nextExpr,
                hasEvaluated = false,
                explicitEquals = false
            )
            persistAsync(updated)
            updated
        }
    }

    fun onBackspace() {
        _uiState.update { state ->
            if (state.isError || state.hasEvaluated) {
                val cleared = computeDisplayState(
                    base = state,
                    rawExpression = "",
                    hasEvaluated = false,
                    explicitEquals = false
                )
                persistAsync(cleared)
                return@update cleared
            }

            if (state.rawExpression.isEmpty()) return@update state
            val nextExpr = state.rawExpression.dropLast(1)
            val updated = computeDisplayState(
                base = state,
                rawExpression = nextExpr,
                hasEvaluated = false,
                explicitEquals = false
            )
            persistAsync(updated)
            updated
        }
    }

    fun onClear() {
        _uiState.update { state ->
            val updated = computeDisplayState(
                base = state,
                rawExpression = "",
                hasEvaluated = false,
                explicitEquals = false
            )
            persistAsync(updated)
            updated
        }
    }

    fun onEquals() {
        _uiState.update { state ->
            if (state.rawExpression.isEmpty()) return@update state

            val trimmed = trimTrailingOperators(state.rawExpression)
            if (trimmed.isEmpty()) return@update state

            when (val eval = ArithmeticEngine.evaluate(trimmed)) {
                is EvaluationResult.Success -> {
                    val displayExpr = ArithmeticEngine.formatExpressionForDisplay(trimmed)
                    val shouldRecord = ArithmeticEngine.hasBinaryOperation(trimmed)
                    val updatedHistory = if (shouldRecord) {
                        val latest = state.history.firstOrNull()
                        if (latest != null && latest.expression == displayExpr && latest.result == eval.formattedValue) {
                            state.history
                        } else {
                            val entry = HistoryEntry(
                                id = System.currentTimeMillis(),
                                expression = displayExpr,
                                result = eval.formattedValue,
                                rawResult = eval.rawValue.stripTrailingZeros().toPlainString().replace('-', '−')
                            )
                            listOf(entry) + state.history
                        }
                    } else {
                        state.history
                    }

                    val updated = state.copy(
                        rawExpression = trimmed,
                        formattedExpression = displayExpr,
                        resultText = eval.formattedValue,
                        isError = false,
                        isDivideByZero = false,
                        hasEvaluated = true,
                        history = updatedHistory
                    )
                    persistAsync(updated)
                    updated
                }

                EvaluationResult.DivideByZero -> {
                    state.copy(
                        isError = true,
                        isDivideByZero = true,
                        resultText = "",
                        hasEvaluated = false
                    )
                }

                EvaluationResult.Invalid -> {
                    state.copy(
                        isError = true,
                        isDivideByZero = false,
                        resultText = "",
                        hasEvaluated = false
                    )
                }

                EvaluationResult.Incomplete -> state
            }
        }
    }

    fun openHistory() {
        _uiState.update { it.copy(isHistoryOpen = true) }
    }

    fun closeHistory() {
        _uiState.update { it.copy(isHistoryOpen = false) }
    }

    fun clearHistory() {
        _uiState.update { state ->
            val updated = state.copy(history = emptyList())
            viewModelScope.launch {
                repository.clearHistory(updated.rawExpression, updated.hasEvaluated)
            }
            updated
        }
    }

    fun useHistoryEntry(entry: HistoryEntry) {
        _uiState.update { state ->
            val raw = entry.rawResult
            val updated = computeDisplayState(
                base = state.copy(isHistoryOpen = false),
                rawExpression = raw,
                hasEvaluated = false,
                explicitEquals = false
            )
            persistAsync(updated)
            updated
        }
    }

    fun persistOnExit() {
        val snapshot = _uiState.value
        viewModelScope.launch {
            repository.saveState(
                history = snapshot.history,
                currentExpression = snapshot.rawExpression,
                hasEvaluated = snapshot.hasEvaluated
            )
        }
    }

    private fun persistAsync(state: CalculatorUiState) {
        viewModelScope.launch {
            repository.saveState(
                history = state.history,
                currentExpression = state.rawExpression,
                hasEvaluated = state.hasEvaluated
            )
        }
    }

    private fun computeDisplayState(
        base: CalculatorUiState,
        rawExpression: String,
        hasEvaluated: Boolean,
        explicitEquals: Boolean
    ): CalculatorUiState {
        if (rawExpression.isEmpty()) {
            return base.copy(
                rawExpression = "",
                formattedExpression = "0",
                resultText = "",
                isError = false,
                isDivideByZero = false,
                hasEvaluated = false
            )
        }

        val formattedExpr = ArithmeticEngine.formatExpressionForDisplay(rawExpression)
        val evaluableExpr = trimTrailingOperators(rawExpression)
        val hasOp = evaluableExpr.isNotEmpty() && ArithmeticEngine.hasBinaryOperation(evaluableExpr)

        if (!hasOp && !explicitEquals) {
            return base.copy(
                rawExpression = rawExpression,
                formattedExpression = formattedExpr,
                resultText = "",
                isError = false,
                isDivideByZero = false,
                hasEvaluated = false
            )
        }

        return when (val eval = ArithmeticEngine.evaluate(evaluableExpr)) {
            is EvaluationResult.Success -> base.copy(
                rawExpression = rawExpression,
                formattedExpression = formattedExpr,
                resultText = eval.formattedValue,
                isError = false,
                isDivideByZero = false,
                hasEvaluated = hasEvaluated
            )

            EvaluationResult.DivideByZero -> base.copy(
                rawExpression = rawExpression,
                formattedExpression = formattedExpr,
                resultText = "",
                isError = true,
                isDivideByZero = true,
                hasEvaluated = false
            )

            EvaluationResult.Incomplete -> base.copy(
                rawExpression = rawExpression,
                formattedExpression = formattedExpr,
                resultText = "",
                isError = false,
                isDivideByZero = false,
                hasEvaluated = false
            )

            EvaluationResult.Invalid -> base.copy(
                rawExpression = rawExpression,
                formattedExpression = formattedExpr,
                resultText = "",
                isError = true,
                isDivideByZero = false,
                hasEvaluated = false
            )
        }
    }

    private fun appendDigit(expr: String, digit: Char): String {
        val lastNumber = currentNumberToken(expr)
        // Avoid leading multiple zeros like 00, replace single leading 0 with digit
        if (lastNumber == "0") {
            return expr.dropLast(1) + digit
        }
        return expr + digit
    }

    private fun appendDecimal(expr: String): String {
        if (expr.isEmpty() || ArithmeticEngine.isOperator(expr.last())) {
            return "${expr}0."
        }
        val lastNumber = currentNumberToken(expr)
        if (lastNumber.contains('.')) return expr
        return "$expr."
    }

    private fun appendOperator(expr: String, op: Char): String {
        if (expr.isEmpty()) {
            return if (op == '−') "−" else ""
        }
        val last = expr.last()
        if (last == '.') {
            return expr.dropLast(1) + op
        }
        if (ArithmeticEngine.isOperator(last)) {
            // Allow negative number after × or ÷ (e.g., 5 × −3)
            if (op == '−' && (last == '×' || last == '÷')) {
                return expr + op
            }
            // If expression has trailing unary minus after × or ÷ (e.g., 5 × −) and user taps +, replace both operators
            if (expr.length >= 2 && last == '−' && ArithmeticEngine.isOperator(expr[expr.length - 2])) {
                return expr.dropLast(2) + op
            }
            // Don't allow replacing a lone leading minus with +/×/÷
            if (expr.length == 1 && last == '−') {
                return expr
            }
            return expr.dropLast(1) + op
        }
        return expr + op
    }

    private fun currentNumberToken(expr: String): String {
        var idx = expr.length - 1
        while (idx >= 0 && !ArithmeticEngine.isOperator(expr[idx])) {
            idx--
        }
        return expr.substring(idx + 1)
    }

    private fun trimTrailingOperators(expr: String): String {
        var result = expr
        while (result.isNotEmpty() && (ArithmeticEngine.isOperator(result.last()) || result.last() == '.')) {
            result = result.dropLast(1)
        }
        return result
    }
}
