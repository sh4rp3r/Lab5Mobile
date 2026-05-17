package com.sh4rp3r.lab5mobile.domain.repository

import com.sh4rp3r.lab5mobile.domain.model.Airport
import com.sh4rp3r.lab5mobile.domain.model.FavoriteFlight
import com.sh4rp3r.lab5mobile.domain.model.Flight
import kotlinx.coroutines.flow.Flow

interface FlightSearchRepository {
    fun searchAirports(query: String): Flow<List<Airport>>
    fun observeFlightsFromAirport(departureCode: String): Flow<List<Flight>>
    fun observeFavoriteFlights(): Flow<List<FavoriteFlight>>
    fun observeSavedAirportCode(): Flow<String>
    suspend fun toggleFavoriteFlight(departureCode: String, destinationCode: String)
    suspend fun removeFavoriteFlight(departureCode: String, destinationCode: String)
    suspend fun saveAirportCode(airportCode: String)
}
