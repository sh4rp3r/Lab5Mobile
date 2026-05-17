package com.sh4rp3r.lab5mobile.domain.usecase

import com.sh4rp3r.lab5mobile.domain.repository.FlightSearchRepository

class SaveSearchQueryUseCase(private val repository: FlightSearchRepository) {
    suspend operator fun invoke(airportCode: String) {
        repository.saveAirportCode(airportCode)
    }
}
