package com.atarusov.justcounter.shared_features.vibration.presentation

import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.atarusov.justcounter.R
import com.atarusov.justcounter.ui.theme.Dimensions

@Composable
fun VibrationToggleButton(modifier: Modifier = Modifier) {
    val repository = LocalVibrationRepository.current
    val vibrationEnabled = repository?.enabled?.collectAsStateWithLifecycle()?.value
    val vibrationState = stringResource(
        if (vibrationEnabled == true) R.string.vibration_on else R.string.vibration_off
    )
    IconToggleButton(
        checked = vibrationEnabled == true,
        onCheckedChange = { repository?.toggle() },
        enabled = vibrationEnabled != null,
        modifier = modifier.semantics { stateDescription = vibrationState }
    ) {
        Icon(
            painter = painterResource(
                if (vibrationEnabled == true) R.drawable.ic_vibration
                else R.drawable.ic_vibration_off
            ),
            contentDescription = stringResource(R.string.counter_vibration),
            modifier = Modifier.size(Dimensions.Size.small),
            tint = MaterialTheme.colorScheme.onSurface
        )
    }
}

