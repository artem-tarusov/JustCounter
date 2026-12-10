package com.atarusov.justcounter.shared_features.vibration.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

private val Context.vibrationDataStore by preferencesDataStore(name = "vibration_prefs")

@Singleton
class VibrationRepository @Inject constructor(
    @param:ApplicationContext private val context: Context
) {
    private val enabledKey = booleanPreferencesKey("counter_vibration_enabled")
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val updates = Channel<Boolean>(Channel.CONFLATED)
    private val _enabled = MutableStateFlow<Boolean?>(null)
    val enabled = _enabled.asStateFlow()

    init {
        scope.launch {
            _enabled.value = context.vibrationDataStore.data.first()[enabledKey] ?: true
            // Serialize writes; intermediate choices can be skipped during rapid taps.
            for (value in updates) {
                context.vibrationDataStore.edit { preferences ->
                    preferences[enabledKey] = value
                }
            }
        }
    }

    fun toggle() {
        val current = _enabled.value ?: return
        val next = !current
        _enabled.value = next
        updates.trySend(next)
    }
}
