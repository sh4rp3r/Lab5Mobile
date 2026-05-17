package com.sh4rp3r.lab5mobile.domain.usecase

import com.sh4rp3r.lab5mobile.domain.model.Airport
import com.sh4rp3r.lab5mobile.domain.repository.FlightSearchRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

class SearchAirportsUseCase(private val repository: FlightSearchRepository) {
    operator fun invoke(query: String): Flow<List<Airport>> {
        val normalizedQuery = query.trim()
        return if (normalizedQuery.isBlank()) {
            flowOf(emptyList())
        } else {
            repository.searchAirports(normalizedQuery)
        }
    }
}
