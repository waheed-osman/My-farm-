package com.example.game

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.farmDataStore: DataStore<Preferences> by preferencesDataStore(name = "eco_farm_state")

/**
 * Persists the full farm state locally as JSON in DataStore (Android equivalent of localStorage).
 */
class FarmRepository(private val context: Context) {

    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val stateAdapter = moshi.adapter(FarmGameState::class.java)
    private val stateKey = stringPreferencesKey("farm_game_state_json")

    suspend fun loadGameState(): FarmGameState {
        return try {
            val json = context.farmDataStore.data.map { prefs -> prefs[stateKey] }.first()
            if (json.isNullOrBlank()) {
                GameLogic.createInitialState()
            } else {
                val parsed = stateAdapter.fromJson(json)
                if (parsed != null && parsed.plots.size == GameLogic.TOTAL_PLOTS) {
                    parsed
                } else {
                    GameLogic.createInitialState()
                }
            }
        } catch (_: Exception) {
            GameLogic.createInitialState()
        }
    }

    suspend fun saveGameState(state: FarmGameState) {
        try {
            val json = stateAdapter.toJson(state)
            context.farmDataStore.edit { prefs ->
                prefs[stateKey] = json
            }
        } catch (_: Exception) {
            // Avoid crashing gameplay loop on transient storage I/O issues
        }
    }

    suspend fun resetGameState(): FarmGameState {
        val fresh = GameLogic.createInitialState()
        saveGameState(fresh)
        return fresh
    }
}
