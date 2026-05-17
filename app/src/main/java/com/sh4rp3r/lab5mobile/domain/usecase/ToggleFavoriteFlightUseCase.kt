package com.sh4rp3r.lab5mobile.domain.usecase

import com.sh4rp3r.lab5mobile.domain.repository.FlightSearchRepository

class ToggleFavoriteFlightUseCase(private val repository: FlightSearchRepository) {
    suspend operator fun invoke(departureCode: String, destinationCode: String) {
        repository.toggleFavoriteFlight(departureCode, destinationCode)
    }
}
