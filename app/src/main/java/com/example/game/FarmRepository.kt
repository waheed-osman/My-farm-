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

private val Context.farmWorldDataStore: DataStore<Preferences> by preferencesDataStore(name = "hay_farm_world_v2")

class FarmRepository(private val context: Context) {

    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val stateAdapter = moshi.adapter(FarmWorldState::class.java)
    private val stateKey = stringPreferencesKey("farm_world_state_json")

    suspend fun loadWorldState(): FarmWorldState {
        return try {
            val json = context.farmWorldDataStore.data.map { prefs -> prefs[stateKey] }.first()
            if (json.isNullOrBlank()) {
                GameLogic.createInitialState()
            } else {
                val parsed = stateAdapter.fromJson(json)
                if (parsed != null && parsed.plots.isNotEmpty()) {
                    val now = System.currentTimeMillis()
                    val elapsedSec = if (parsed.lastSavedEpochMs > 0L && now > parsed.lastSavedEpochMs) {
                        ((now - parsed.lastSavedEpochMs) / 1000L).toInt().coerceIn(0, 3600)
                    } else {
                        0
                    }
                    GameLogic.advanceTimers(
                        state = parsed.copy(lastSavedEpochMs = now),
                        deltaSeconds = elapsedSec,
                        wanderAnimals = false
                    )
                } else {
                    GameLogic.createInitialState()
                }
            }
        } catch (_: Exception) {
            GameLogic.createInitialState()
        }
    }

    suspend fun saveWorldState(state: FarmWorldState) {
        try {
            val stamped = state.copy(lastSavedEpochMs = System.currentTimeMillis())
            val json = stateAdapter.toJson(stamped)
            context.farmWorldDataStore.edit { prefs ->
                prefs[stateKey] = json
            }
        } catch (_: Exception) {
        }
    }

    suspend fun resetWorldState(): FarmWorldState {
        val fresh = GameLogic.createInitialState()
        saveWorldState(fresh)
        return fresh
    }
}
