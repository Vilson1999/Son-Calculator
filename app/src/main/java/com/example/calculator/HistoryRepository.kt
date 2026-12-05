package com.example.calculator

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

data class HistoryEntry(
    val id: Long,
    val expression: String,
    val result: String,
    val rawResult: String
)

data class PersistedCalculatorState(
    val history: List<HistoryEntry> = emptyList(),
    val currentExpression: String = "",
    val hasEvaluated: Boolean = false
)

class HistoryRepository(context: Context) {

    private val prefs = context.applicationContext.getSharedPreferences(
        PREFS_NAME,
        Context.MODE_PRIVATE
    )

    suspend fun loadInitialState(): PersistedCalculatorState = withContext(Dispatchers.IO) {
        PersistedCalculatorState(
            history = decodeHistory(prefs.getString(KEY_HISTORY_JSON, null)),
            currentExpression = prefs.getString(KEY_CURRENT_EXPRESSION, "") ?: "",
            hasEvaluated = prefs.getBoolean(KEY_HAS_EVALUATED, false)
        )
    }

    suspend fun saveState(
        history: List<HistoryEntry>,
        currentExpression: String,
        hasEvaluated: Boolean
    ) = withContext(Dispatchers.IO) {
        saveStateSync(history, currentExpression, hasEvaluated)
    }

    fun saveStateSync(
        history: List<HistoryEntry>,
        currentExpression: String,
        hasEvaluated: Boolean
    ) {
        prefs.edit()
            .putString(KEY_HISTORY_JSON, encodeHistory(history.take(MAX_HISTORY_ITEMS)))
            .putString(KEY_CURRENT_EXPRESSION, currentExpression)
            .putBoolean(KEY_HAS_EVALUATED, hasEvaluated)
            .commit()
    }

    suspend fun clearHistory(currentExpression: String, hasEvaluated: Boolean) =
        withContext(Dispatchers.IO) {
            prefs.edit()
                .putString(KEY_HISTORY_JSON, "[]")
                .putString(KEY_CURRENT_EXPRESSION, currentExpression)
                .putBoolean(KEY_HAS_EVALUATED, hasEvaluated)
                .apply()
        }

    private fun encodeHistory(entries: List<HistoryEntry>): String {
        val array = JSONArray()
        for (entry in entries) {
            val obj = JSONObject()
            obj.put("id", entry.id)
            obj.put("expression", entry.expression)
            obj.put("result", entry.result)
            obj.put("rawResult", entry.rawResult)
            array.put(obj)
        }
        return array.toString()
    }

    private fun decodeHistory(json: String?): List<HistoryEntry> {
        if (json.isNullOrBlank()) return emptyList()
        return try {
            val array = JSONArray(json)
            buildList(array.length()) {
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    add(
                        HistoryEntry(
                            id = obj.optLong("id", i.toLong()),
                            expression = obj.optString("expression", ""),
                            result = obj.optString("result", ""),
                            rawResult = obj.optString("rawResult", "")
                        )
                    )
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    companion object {
        private const val PREFS_NAME = "calculator_state"
        private const val KEY_HISTORY_JSON = "history_json"
        private const val KEY_CURRENT_EXPRESSION = "current_expression"
        private const val KEY_HAS_EVALUATED = "has_evaluated"
        private const val MAX_HISTORY_ITEMS = 100
    }
}
