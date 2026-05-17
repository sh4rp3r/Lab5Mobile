package com.sh4rp3r.lab5mobile.domain.usecase

import com.sh4rp3r.lab5mobile.domain.model.Flight
import com.sh4rp3r.lab5mobile.domain.repository.FlightSearchRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

class ObserveFlightsUseCase(private val repository: FlightSearchRepository) {
    operator fun invoke(departureCode: String?): Flow<List<Flight>> {
        val normalizedCode = departureCode.orEmpty().trim()
        return if (normalizedCode.isBlank()) {
            flowOf(emptyList())
        } else {
            repository.observeFlightsFromAirport(normalizedCode)
        }
    }
}
