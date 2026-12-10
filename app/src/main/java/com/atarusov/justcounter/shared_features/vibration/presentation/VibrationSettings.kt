package com.atarusov.justcounter.shared_features.vibration.presentation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import com.atarusov.justcounter.shared_features.vibration.data.VibrationRepository

val LocalVibrationRepository = compositionLocalOf<VibrationRepository?> { null }

@Composable
fun ProvideVibrationSettings(
    repository: VibrationRepository,
    content: @Composable () -> Unit
) {
    val systemHaptics = LocalHapticFeedback.current
    val haptics = remember(repository, systemHaptics) {
        object : HapticFeedback {
            override fun performHapticFeedback(hapticFeedbackType: HapticFeedbackType) {
                if (repository.enabled.value == true) {
                    systemHaptics.performHapticFeedback(hapticFeedbackType)
                }
            }
        }
    }

    CompositionLocalProvider(
        LocalHapticFeedback provides haptics,
        LocalVibrationRepository provides repository,
        content = content
    )
}
