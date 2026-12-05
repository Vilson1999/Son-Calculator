package com.example.calculator

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.calculatorDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "calculator_state"
)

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

class HistoryRepository(private val context: Context) {

    private object Keys {
        val HISTORY_JSON = stringPreferencesKey("history_json")
        val CURRENT_EXPRESSION = stringPreferencesKey("current_expression")
        val HAS_EVALUATED = booleanPreferencesKey("has_evaluated")
    }

    val stateFlow: Flow<PersistedCalculatorState> = context.calculatorDataStore.data.map { prefs ->
        PersistedCalculatorState(
            history = decodeHistory(prefs[Keys.HISTORY_JSON]),
            currentExpression = prefs[Keys.CURRENT_EXPRESSION] ?: "",
            hasEvaluated = prefs[Keys.HAS_EVALUATED] ?: false
        )
    }

    suspend fun loadInitialState(): PersistedCalculatorState {
        return stateFlow.first()
    }

    suspend fun saveState(
        history: List<HistoryEntry>,
        currentExpression: String,
        hasEvaluated: Boolean
    ) {
        context.calculatorDataStore.edit { prefs ->
            prefs[Keys.HISTORY_JSON] = encodeHistory(history.take(MAX_HISTORY_ITEMS))
            prefs[Keys.CURRENT_EXPRESSION] = currentExpression
            prefs[Keys.HAS_EVALUATED] = hasEvaluated
        }
    }

    suspend fun clearHistory(currentExpression: String, hasEvaluated: Boolean) {
        context.calculatorDataStore.edit { prefs ->
            prefs[Keys.HISTORY_JSON] = "[]"
            prefs[Keys.CURRENT_EXPRESSION] = currentExpression
            prefs[Keys.HAS_EVALUATED] = hasEvaluated
        }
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
        private const val MAX_HISTORY_ITEMS = 100
    }
}
