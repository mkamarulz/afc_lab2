package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.Fare
import com.example.data.local.Station
import com.example.data.repository.FareRepository
import com.example.domain.FareCalculator
import com.example.model.FareType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private data class SelectionState(
    val originCode: String = "",
    val destinationCode: String = "",
    val fareType: FareType = FareType.STORED_VALUE_CARD,
    val isFareTableSheetVisible: Boolean = false,
    val tableFilterStationCode: String? = null,
)

class FareCalculatorViewModel(
    private val repository: FareRepository,
) : ViewModel() {

    private val selectionState = MutableStateFlow(SelectionState())
    private val _uiState = MutableStateFlow<FareCalculatorUiState>(FareCalculatorUiState.Loading)
    val uiState: StateFlow<FareCalculatorUiState> = _uiState.asStateFlow()

    init {
        seedAndObserve()
    }

    private fun seedAndObserve() {
        viewModelScope.launch {
            _uiState.value = FareCalculatorUiState.Loading
            try {
                repository.ensureSeeded()
            } catch (throwable: Exception) {
                _uiState.value = FareCalculatorUiState.Error(
                    message = throwable.message ?: "Failed to initialize local fare database.",
                )
                return@launch
            }

            combine(
                repository.stations,
                repository.fares,
                selectionState,
            ) { stations, fares, selection ->
                buildReadyState(stations, fares, selection)
            }
                .catch { throwable ->
                    _uiState.value = FareCalculatorUiState.Error(
                        message = throwable.message ?: "Failed to read fare records.",
                    )
                }
                .collect { state ->
                    _uiState.value = state
                }
        }
    }

    private fun buildReadyState(
        stations: List<Station>,
        fares: List<Fare>,
        selection: SelectionState,
    ): FareCalculatorUiState {
        if (stations.isEmpty()) {
            return FareCalculatorUiState.Loading
        }

        val resolvedOrigin = selection.originCode.ifEmpty {
            // Default showcase journey: PY01 Kwasa Damansara -> PY23 Tun Razak Exchange
            stations.first().code
        }
        val resolvedDestination = selection.destinationCode.ifEmpty {
            stations.firstOrNull { it.code == "PY23" }?.code ?: stations.last().code
        }

        val calculator = FareCalculator(stations = stations, fares = fares)
        val result = calculator.calculate(
            originCode = resolvedOrigin,
            destinationCode = resolvedDestination,
            fareType = selection.fareType,
        )
        val comparisonResults = calculator.calculateAllTypes(
            originCode = resolvedOrigin,
            destinationCode = resolvedDestination,
        )

        return FareCalculatorUiState.Ready(
            stations = stations,
            originCode = resolvedOrigin,
            destinationCode = resolvedDestination,
            selectedFareType = selection.fareType,
            result = result,
            comparisonResults = comparisonResults,
            sampleFareRows = buildSampleFareRows(stations, fares),
            isFareTableSheetVisible = selection.isFareTableSheetVisible,
            tableFilterStationCode = selection.tableFilterStationCode,
        )
    }

    private fun buildSampleFareRows(
        stations: List<Station>,
        fares: List<Fare>,
    ): List<SampleFareRow> {
        val stationMap = stations.associateBy { it.code }
        return fares
            .groupBy { it.originCode to it.destinationCode }
            .mapNotNull { (pair, groupedFares) ->
                val origin = stationMap[pair.first] ?: return@mapNotNull null
                val destination = stationMap[pair.second] ?: return@mapNotNull null
                val byType = groupedFares.associateBy { it.fareType }
                SampleFareRow(
                    origin = origin,
                    destination = destination,
                    cashTokenSen = byType[FareType.CASH_TOKEN]?.amountSen ?: 0,
                    storedValueSen = byType[FareType.STORED_VALUE_CARD]?.amountSen ?: 0,
                    concessionSen = byType[FareType.CONCESSION]?.amountSen ?: 0,
                    isSampleTeachingData = groupedFares.all { it.isSampleTeachingData },
                )
            }
            .sortedWith(
                compareBy<SampleFareRow> { it.origin.sequenceOrder }
                    .thenBy { it.destination.sequenceOrder },
            )
    }

    fun selectOrigin(stationCode: String) {
        selectionState.update { current ->
            current.copy(originCode = stationCode)
        }
    }

    fun selectDestination(stationCode: String) {
        selectionState.update { current ->
            current.copy(destinationCode = stationCode)
        }
    }

    fun swapStations() {
        val currentState = _uiState.value as? FareCalculatorUiState.Ready ?: return
        selectionState.update { current ->
            current.copy(
                originCode = currentState.destinationCode,
                destinationCode = currentState.originCode,
            )
        }
    }

    fun selectFareType(fareType: FareType) {
        selectionState.update { current ->
            current.copy(fareType = fareType)
        }
    }

    fun setFareTableSheetVisible(visible: Boolean) {
        selectionState.update { current ->
            current.copy(isFareTableSheetVisible = visible)
        }
    }

    fun setTableFilterStationCode(stationCode: String?) {
        selectionState.update { current ->
            current.copy(tableFilterStationCode = stationCode)
        }
    }

    fun retry() {
        seedAndObserve()
    }

    companion object {
        fun provideFactory(repository: FareRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    require(modelClass.isAssignableFrom(FareCalculatorViewModel::class.java)) {
                        "Unknown ViewModel class: ${modelClass.name}"
                    }
                    return FareCalculatorViewModel(repository) as T
                }
            }
    }
}
