package com.atarusov.justcounter.features.counter_full_screen.presentation

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.atarusov.justcounter.R
import com.atarusov.justcounter.common.Counter
import com.atarusov.justcounter.features.counter_full_screen.presentation.components.CounterFullScreenCard
import com.atarusov.justcounter.features.counter_full_screen.presentation.mvi.entities.Action
import com.atarusov.justcounter.features.counter_full_screen.presentation.mvi.entities.OneTimeEvent
import com.atarusov.justcounter.features.counter_full_screen.presentation.mvi.entities.State
import com.atarusov.justcounter.shared_features.vibration.presentation.LocalVibrationSettings
import com.atarusov.justcounter.shared_features.vibration.presentation.VibrationToggleButton
import com.atarusov.justcounter.ui.theme.Dimensions
import com.atarusov.justcounter.ui.theme.JustCounterTheme
import com.atarusov.justcounter.ui.theme.dangerRed

@Composable
fun CounterFullScreen(
    onNavigateBack: () -> Unit,
    onNavigateToEditDialog: (counter: Counter) -> Unit,
    viewModel: CounterFullScreenViewModel = hiltViewModel()
) {
    val stateVM by viewModel.screenState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.screenEvents.collect { event ->
            when (event) {
                OneTimeEvent.NavigateBack -> onNavigateBack()
                is OneTimeEvent.OpenEditCounterDialog -> onNavigateToEditDialog(event.counter)
            }
        }
    }

    when (val state = stateVM) {
        is State.Loading -> {}
        is State.Loaded -> CounterFullScreenUI(state, viewModel::onAction)
        is State.ItemRemoved -> {}
    }
}

@Composable
fun CounterFullScreenUI(
    state: State.Loaded,
    onAction: (Action) -> Unit,
) {
    Scaffold(
        topBar = {
            CounterFullScreenTopAppBar(
                title = state.categoryName ?: stringResource(R.string.app_name),
                removeMode = state.removeMode,
                onBackPressed = { onAction(Action.BackPressed) },
                onRemoveModeSwitch = { onAction(Action.SwitchRemoveMode) }
            )
        },
    ) { paddingValues ->
        val counterFullScreenCallbacks = CounterFullScreenCallbacks(
            onPLusClick = { step ->
                onAction(Action.PlusClick(state.counter.id, state.counter.value, step))
            },
            onMinusClick = { step ->
                onAction(Action.MinusClick(state.counter.id, state.counter.value, step))
            },
            onShrinkClick = { onAction(Action.BackPressed) },
            onEditClick = { onAction(Action.OpenCounterEditDialog(state.counter)) },
            onRemoveClick = { onAction(Action.RemoveCounter(state.counter.id)) },
        )

        CounterFullScreenCard(
            state = state.counter,
            removeMode = state.removeMode,
            callbacks = counterFullScreenCallbacks,
            modifier = Modifier.padding(paddingValues)
        )
    }
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
private fun CounterFullScreenTopAppBar(
    title: String,
    removeMode: Boolean,
    onBackPressed: () -> Unit,
    onRemoveModeSwitch: () -> Unit
) {
    val vibration = LocalVibrationSettings.current
    val vibrationEnabled by vibration.enabled.collectAsStateWithLifecycle()

    var isNavigatingBack by remember { mutableStateOf(false) }

    TopAppBar(
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineLarge
            )
        },
        modifier = Modifier.shadow(Dimensions.Elevation.topAppBar),
        navigationIcon = {
            IconButton(
                onClick = {
                    onBackPressed()
                    isNavigatingBack = true
                },
                modifier = Modifier
                    .padding(horizontal = Dimensions.Spacing.small)
                    .size(Dimensions.Size.medium),
                enabled = !isNavigatingBack
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_back_arrow),
                    contentDescription = stringResource(R.string.counter_full_screen_back_btn_description),
                    modifier = Modifier.size(Dimensions.Size.small)
                )
            }
        },
        actions = {
            VibrationToggleButton(
                vibrationEnabled = vibrationEnabled,
                onToggle = vibration.onToggle,
                modifier = Modifier
                    .padding(end = Dimensions.Spacing.small)
                    .size(Dimensions.Size.medium)
            )
            IconButton(
                onClick = onRemoveModeSwitch,
                modifier = Modifier
                    .padding(end = Dimensions.Spacing.small)
                    .size(Dimensions.Size.medium),
                colors = IconButtonDefaults.iconButtonColors(
                    contentColor = if (removeMode) dangerRed else MaterialTheme.colorScheme.onSurface
                )
            ) {
                Icon(
                    painter = painterResource(
                        if (removeMode) R.drawable.ic_trash_can_opened
                        else R.drawable.ic_trash_can
                    ),
                    contentDescription = stringResource(R.string.counter_list_screen_trash_can_btn_description),
                    modifier = Modifier.size(Dimensions.Size.small)
                )
            }
        }
    )
}

@Preview
@Composable
fun CounterFullScreenPreview() {
    JustCounterTheme {
        CounterFullScreenUI(State.getPreviewState(false)) {}
    }
}
