package com.sh4rp3r.lab5mobile.ui.state

import com.sh4rp3r.lab5mobile.domain.model.Airport
import com.sh4rp3r.lab5mobile.domain.model.FavoriteFlight
import com.sh4rp3r.lab5mobile.domain.model.Flight

data class FlightSearchUiState(
    val query: String = "",
    val selectedAirportCode: String? = null,
    val suggestions: List<Airport> = emptyList(),
    val flights: List<Flight> = emptyList(),
    val favoriteFlights: List<FavoriteFlight> = emptyList(),
    val isLoading: Boolean = true,
    val hasStorageError: Boolean = false
)
