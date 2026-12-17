package com.fieldnote

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.map

private val Context.preferences by preferencesDataStore("demo")

class SyncPreferences(context: Context) {
    private val store = context.preferences
    private val key = booleanPreferencesKey("simulate_failure")
    private val ink = stringPreferencesKey("journal_ink")
    val palette = store.data.map { it[ink] ?: "Indigo" }

    suspend fun setPalette(name: String) {
        store.edit { it[ink] = name }
    }

    val failure = store.data.map { it[key] ?: false }
    suspend fun setFailure(enabled: Boolean) {
        store.edit { it[key] = enabled }
    }
}
