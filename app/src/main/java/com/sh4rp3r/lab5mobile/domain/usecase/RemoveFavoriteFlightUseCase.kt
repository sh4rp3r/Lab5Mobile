package com.sh4rp3r.lab5mobile.domain.usecase

import com.sh4rp3r.lab5mobile.domain.repository.FlightSearchRepository

class RemoveFavoriteFlightUseCase(private val repository: FlightSearchRepository) {
    suspend operator fun invoke(departureCode: String, destinationCode: String) {
        repository.removeFavoriteFlight(departureCode, destinationCode)
    }
}
