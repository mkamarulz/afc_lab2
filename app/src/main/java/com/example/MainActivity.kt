package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.FareCalculatorScreen
import com.example.ui.FareCalculatorViewModel
import com.example.ui.theme.PyFareCalculatorTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val appContainer = (application as PyFareApplication).appContainer

        setContent {
            PyFareCalculatorTheme {
                val viewModel: FareCalculatorViewModel = viewModel(
                    factory = FareCalculatorViewModel.provideFactory(appContainer.fareRepository),
                )
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()

                FareCalculatorScreen(
                    uiState = uiState,
                    onOriginSelected = viewModel::selectOrigin,
                    onDestinationSelected = viewModel::selectDestination,
                    onSwapStations = viewModel::swapStations,
                    onFareTypeSelected = viewModel::selectFareType,
                    onOpenFareTable = { viewModel.setFareTableSheetVisible(true) },
                    onCloseFareTable = { viewModel.setFareTableSheetVisible(false) },
                    onTableFilterSelected = viewModel::setTableFilterStationCode,
                    onRetry = viewModel::retry,
                )
            }
        }
    }
}
