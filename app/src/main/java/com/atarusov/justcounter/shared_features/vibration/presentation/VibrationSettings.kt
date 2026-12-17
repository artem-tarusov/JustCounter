package com.atarusov.justcounter.shared_features.vibration.presentation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

data class VibrationSettings(
    val enabled: StateFlow<Boolean?> = MutableStateFlow(null),
    val onToggle: () -> Unit = {}
)

val LocalVibrationSettings = compositionLocalOf { VibrationSettings() }

@Composable
fun ProvideVibrationSettings(
    enabled: StateFlow<Boolean?>,
    onToggle: () -> Unit,
    content: @Composable () -> Unit
) {
    val settings = remember(enabled, onToggle) { VibrationSettings(enabled, onToggle) }
    val systemHaptics = LocalHapticFeedback.current
    val haptics = remember(enabled, systemHaptics) {
        object : HapticFeedback {
            override fun performHapticFeedback(hapticFeedbackType: HapticFeedbackType) {
                if (enabled.value == true) {
                    systemHaptics.performHapticFeedback(hapticFeedbackType)
                }
            }
        }
    }

    CompositionLocalProvider(
        LocalHapticFeedback provides haptics,
        LocalVibrationSettings provides settings,
        content = content
    )
}
