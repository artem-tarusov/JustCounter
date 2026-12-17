package com.atarusov.justcounter.shared_features.vibration.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.first
import javax.inject.Inject

private val Context.vibrationDataStore by preferencesDataStore(name = "vibration_prefs")

class VibrationRepositoryImpl @Inject constructor(
    @param:ApplicationContext private val context: Context
) : VibrationRepository {
    private val enabledKey = booleanPreferencesKey("counter_vibration_enabled")

    override suspend fun readEnabled(): Boolean =
        context.vibrationDataStore.data.first()[enabledKey] ?: true

    override suspend fun setEnabled(enabled: Boolean) {
        context.vibrationDataStore.edit { it[enabledKey] = enabled }
    }
}
