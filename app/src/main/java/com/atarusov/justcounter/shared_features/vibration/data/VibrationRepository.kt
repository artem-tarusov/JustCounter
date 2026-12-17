package com.atarusov.justcounter.shared_features.vibration.data

interface VibrationRepository {
    suspend fun readEnabled(): Boolean
    suspend fun setEnabled(enabled: Boolean)
}
