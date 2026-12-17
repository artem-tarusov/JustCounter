package com.atarusov.justcounter.shared_features.vibration.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.atarusov.justcounter.shared_features.vibration.data.VibrationRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import java.io.IOException
import javax.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

enum class VibrationError { Read, Write }

@HiltViewModel
class VibrationViewModel @Inject constructor(
    private val repository: VibrationRepository
) : ViewModel() {
    private val _enabled = MutableStateFlow<Boolean?>(null)
    val enabled = _enabled.asStateFlow()

    private val errorEvents = Channel<VibrationError>(Channel.BUFFERED)
    val errors = errorEvents.receiveAsFlow()

    private val updates = Channel<Boolean>(Channel.CONFLATED)

    init {
        viewModelScope.launch {
            _enabled.value = try {
                repository.readEnabled()
            } catch (_: IOException) {
                errorEvents.send(VibrationError.Read)
                false
            }

            for (value in updates) {
                try {
                    repository.setEnabled(value)
                } catch (_: IOException) {
                    errorEvents.send(VibrationError.Write)
                }
            }
        }
    }

    fun toggle() {
        val next = !(_enabled.value ?: return)
        _enabled.value = next
        updates.trySend(next)
    }
}
