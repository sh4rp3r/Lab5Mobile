package com.sh4rp3r.lab5mobile.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sh4rp3r.lab5mobile.domain.model.Airport
import com.sh4rp3r.lab5mobile.domain.model.FavoriteFlight
import com.sh4rp3r.lab5mobile.domain.model.Flight
import com.sh4rp3r.lab5mobile.domain.repository.FlightSearchRepository
import com.sh4rp3r.lab5mobile.domain.usecase.ObserveFavoriteFlightsUseCase
import com.sh4rp3r.lab5mobile.domain.usecase.ObserveFlightsUseCase
import com.sh4rp3r.lab5mobile.domain.usecase.ObserveSavedQueryUseCase
import com.sh4rp3r.lab5mobile.domain.usecase.RemoveFavoriteFlightUseCase
import com.sh4rp3r.lab5mobile.domain.usecase.SaveSearchQueryUseCase
import com.sh4rp3r.lab5mobile.domain.usecase.SearchAirportsUseCase
import com.sh4rp3r.lab5mobile.domain.usecase.ToggleFavoriteFlightUseCase
import com.sh4rp3r.lab5mobile.ui.state.FlightSearchUiState
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(FlowPreview::class, kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class FlightSearchViewModel(repository: FlightSearchRepository) : ViewModel() {
    private val searchAirports = SearchAirportsUseCase(repository)
    private val observeFlights = ObserveFlightsUseCase(repository)
    private val observeFavoriteFlights = ObserveFavoriteFlightsUseCase(repository)
    private val observeSavedQuery = ObserveSavedQueryUseCase(repository)
    private val saveSearchQuery = SaveSearchQueryUseCase(repository)
    private val toggleFavoriteFlight = ToggleFavoriteFlightUseCase(repository)
    private val removeFavoriteFlight = RemoveFavoriteFlightUseCase(repository)
    private val query = MutableStateFlow("")
    private val selectedAirportCode = MutableStateFlow<String?>(null)
    private val isLoading = MutableStateFlow(true)
    private val hasStorageError = MutableStateFlow(false)

    private val suggestions = combine(
        query.debounce(250).distinctUntilChanged(),
        selectedAirportCode
    ) { input, selectedCode -> input to selectedCode }
        .flatMapLatest { pair ->
            val input = pair.first
            val selectedCode = pair.second
            if (input.isBlank() || selectedCode != null) {
                flowOf(emptyList())
            } else {
                searchAirports(input)
            }
        }
        .catch {
            hasStorageError.value = true
            emit(emptyList())
        }

    private val flights = selectedAirportCode
        .flatMapLatest { code -> observeFlights(code) }
        .catch {
            hasStorageError.value = true
            emit(emptyList())
        }

    private val favorites = observeFavoriteFlights()
        .catch {
            hasStorageError.value = true
            emit(emptyList())
        }

    private val contentState = combine(
        query,
        selectedAirportCode,
        suggestions,
        flights,
        favorites
    ) { query, selectedAirportCode, suggestions, flights, favorites ->
        FlightSearchUiState(
            query = query,
            selectedAirportCode = selectedAirportCode,
            suggestions = suggestions,
            flights = flights,
            favoriteFlights = favorites
        )
    }

    val uiState = combine(
        contentState,
        isLoading,
        hasStorageError
    ) { state, isLoading, hasStorageError ->
        state.copy(
            isLoading = isLoading,
            hasStorageError = hasStorageError
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = FlightSearchUiState()
    )

    init {
        viewModelScope.launch {
            val savedCode = observeSavedQuery().first().trim().uppercase()
            query.value = savedCode
            selectedAirportCode.value = savedCode.ifBlank { null }
            isLoading.value = false
        }
    }

    fun onQueryChanged(value: String) {
        query.value = value
        selectedAirportCode.value = null
        if (value.isBlank()) {
            viewModelScope.launch {
                saveSearchQuery("")
            }
        }
    }

    fun onAirportSelected(airport: Airport) {
        val airportCode = airport.iataCode.uppercase()
        query.value = airportCode
        selectedAirportCode.value = airportCode
        viewModelScope.launch {
            saveSearchQuery(airportCode)
        }
    }

    fun onSearch() {
        val input = query.value.trim()
        if (input.isBlank()) {
            selectedAirportCode.value = null
            viewModelScope.launch {
                saveSearchQuery("")
            }
            return
        }
        viewModelScope.launch {
            val airport = searchAirports(input).first().firstOrNull { airport ->
                airport.iataCode.equals(input, ignoreCase = true)
            } ?: searchAirports(input).first().firstOrNull()
            if (airport == null) {
                selectedAirportCode.value = null
            } else {
                onAirportSelected(airport)
            }
        }
    }

    fun onToggleFavorite(flight: Flight) {
        viewModelScope.launch {
            toggleFavoriteFlight(flight.departureCode, flight.arrivalCode)
        }
    }

    fun onRemoveFavorite(favoriteFlight: FavoriteFlight) {
        viewModelScope.launch {
            removeFavoriteFlight(favoriteFlight.departureCode, favoriteFlight.destinationCode)
        }
    }
}
