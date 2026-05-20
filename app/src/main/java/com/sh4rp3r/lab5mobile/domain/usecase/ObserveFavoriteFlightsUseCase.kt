package com.sh4rp3r.lab5mobile.domain.usecase

import com.sh4rp3r.lab5mobile.domain.model.FavoriteFlight
import com.sh4rp3r.lab5mobile.domain.repository.FlightSearchRepository
import kotlinx.coroutines.flow.Flow

class ObserveFavoriteFlightsUseCase(private val repository: FlightSearchRepository) {
    operator fun invoke(): Flow<List<FavoriteFlight>> {
        return repository.observeFavoriteFlights()
    }
}
