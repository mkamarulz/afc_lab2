package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.TableChart
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.FareType
import com.example.ui.components.FareResultTicket
import com.example.ui.components.FareTypeSelector
import com.example.ui.components.HeroHeader
import com.example.ui.components.LinePreviewStrip
import com.example.ui.components.RouteSelectorCard
import com.example.ui.components.SampleFareTableSheet

@Composable
fun FareCalculatorScreen(
    uiState: FareCalculatorUiState,
    onOriginSelected: (String) -> Unit,
    onDestinationSelected: (String) -> Unit,
    onSwapStations: () -> Unit,
    onFareTypeSelected: (FareType) -> Unit,
    onOpenFareTable: () -> Unit,
    onCloseFareTable: () -> Unit,
    onTableFilterSelected: (String?) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
    ) { innerPadding ->
        when (uiState) {
            is FareCalculatorUiState.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                        Text(
                            text = stringResource(R.string.loading_stations),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            is FareCalculatorUiState.Error -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(24.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.widthIn(max = 400.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ErrorOutline,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(40.dp),
                        )
                        Text(
                            text = stringResource(R.string.error_load_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Text(
                            text = uiState.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                        )
                        Button(
                            onClick = onRetry,
                            modifier = Modifier.testTag("retry_button"),
                        ) {
                            Text(text = stringResource(R.string.action_retry))
                        }
                    }
                }
            }

            is FareCalculatorUiState.Ready -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 600.dp)
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        HeroHeader()

                        RouteSelectorCard(
                            stations = uiState.stations,
                            originCode = uiState.originCode,
                            destinationCode = uiState.destinationCode,
                            onOriginSelected = onOriginSelected,
                            onDestinationSelected = onDestinationSelected,
                            onSwapStations = onSwapStations,
                        )

                        FareTypeSelector(
                            selectedFareType = uiState.selectedFareType,
                            onFareTypeSelected = onFareTypeSelected,
                        )

                        FareResultTicket(
                            result = uiState.result,
                            comparisonResults = uiState.comparisonResults,
                            selectedFareType = uiState.selectedFareType,
                            onSelectFareType = onFareTypeSelected,
                        )

                        LinePreviewStrip(
                            stations = uiState.stations,
                            originCode = uiState.originCode,
                            destinationCode = uiState.destinationCode,
                            onSetOrigin = onOriginSelected,
                            onSetDestination = onDestinationSelected,
                        )

                        OutlinedButton(
                            onClick = onOpenFareTable,
                            shape = MaterialTheme.shapes.medium,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("open_fare_table_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.TableChart,
                                contentDescription = stringResource(R.string.cd_table_icon),
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.action_view_fare_table),
                                style = MaterialTheme.typography.labelLarge,
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                    }
                }

                if (uiState.isFareTableSheetVisible) {
                    SampleFareTableSheet(
                        stations = uiState.stations,
                        rows = uiState.sampleFareRows,
                        selectedFilterCode = uiState.tableFilterStationCode,
                        onSelectFilterCode = onTableFilterSelected,
                        onSelectPair = { origin, destination ->
                            onOriginSelected(origin)
                            onDestinationSelected(destination)
                        },
                        onDismiss = onCloseFareTable,
                    )
                }
            }
        }
    }
}
