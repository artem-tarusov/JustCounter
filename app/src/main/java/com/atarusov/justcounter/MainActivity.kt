package com.atarusov.justcounter

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.atarusov.justcounter.navigation.SetupNavGraph
import com.atarusov.justcounter.shared_features.vibration.presentation.ProvideVibrationSettings
import com.atarusov.justcounter.shared_features.vibration.presentation.VibrationError
import com.atarusov.justcounter.shared_features.vibration.presentation.VibrationViewModel
import com.atarusov.justcounter.ui.theme.JustCounterTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val vibrationViewModel: VibrationViewModel by viewModels()

    lateinit var navController: NavHostController

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                vibrationViewModel.errors.collect { error ->
                    val message = when (error) {
                        VibrationError.Read -> R.string.vibration_read_error
                        VibrationError.Write -> R.string.vibration_write_error
                    }
                    Toast.makeText(this@MainActivity, message, Toast.LENGTH_LONG).show()
                }
            }
        }

        enableEdgeToEdge()
        setContent {
            JustCounterTheme {
                ProvideVibrationSettings(
                    enabled = vibrationViewModel.enabled,
                    onToggle = vibrationViewModel::toggle
                ) {
                    navController = rememberNavController()
                    SetupNavGraph(navController)
                }
            }
        }
    }

}
