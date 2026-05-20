package com.sh4rp3r.lab5mobile.data.repository

import com.sh4rp3r.lab5mobile.data.local.dao.FlightSearchDao
import com.sh4rp3r.lab5mobile.data.local.entity.FavoriteFlightEntity
import com.sh4rp3r.lab5mobile.data.preferences.SearchPreferencesDataSource
import com.sh4rp3r.lab5mobile.domain.model.Airport
import com.sh4rp3r.lab5mobile.domain.model.FavoriteFlight
import com.sh4rp3r.lab5mobile.domain.model.Flight
import com.sh4rp3r.lab5mobile.domain.repository.FlightSearchRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class DefaultFlightSearchRepository(
    private val dao: FlightSearchDao,
    private val preferencesDataSource: SearchPreferencesDataSource
) : FlightSearchRepository {
    override fun searchAirports(query: String): Flow<List<Airport>> {
        return dao.searchAirports(query.trim()).map { airports ->
            airports.map { airport -> airport.toDomain() }
        }
    }

    override fun observeFlightsFromAirport(departureCode: String): Flow<List<Flight>> {
        return dao.observeFlightsFromAirport(departureCode.trim().uppercase()).map { flights ->
            flights.map { flight -> flight.toDomain() }
        }
    }

    override fun observeFavoriteFlights(): Flow<List<FavoriteFlight>> {
        return dao.observeFavoriteFlights().map { flights ->
            flights.map { flight -> flight.toDomain() }
        }
    }

    override fun observeSavedAirportCode(): Flow<String> {
        return preferencesDataSource.savedAirportCode
    }

    override suspend fun toggleFavoriteFlight(departureCode: String, destinationCode: String) {
        val normalizedDepartureCode = departureCode.trim().uppercase()
        val normalizedDestinationCode = destinationCode.trim().uppercase()
        val favoriteId = dao.findFavoriteId(normalizedDepartureCode, normalizedDestinationCode)
        if (favoriteId == null) {
            dao.insertFavorite(
                FavoriteFlightEntity(
                    departureCode = normalizedDepartureCode,
                    destinationCode = normalizedDestinationCode
                )
            )
        } else {
            dao.deleteFavoriteById(favoriteId)
        }
    }

    override suspend fun removeFavoriteFlight(departureCode: String, destinationCode: String) {
        dao.deleteFavoriteByRoute(
            departureCode = departureCode.trim().uppercase(),
            destinationCode = destinationCode.trim().uppercase()
        )
    }

    override suspend fun saveAirportCode(airportCode: String) {
        preferencesDataSource.saveAirportCode(airportCode.trim().uppercase())
    }
}
