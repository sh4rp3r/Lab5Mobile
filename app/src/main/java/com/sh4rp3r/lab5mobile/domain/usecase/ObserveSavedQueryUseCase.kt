package com.sh4rp3r.lab5mobile.domain.usecase

import com.sh4rp3r.lab5mobile.domain.repository.FlightSearchRepository
import kotlinx.coroutines.flow.Flow

class ObserveSavedQueryUseCase(private val repository: FlightSearchRepository) {
    operator fun invoke(): Flow<String> {
        return repository.observeSavedAirportCode()
    }
}
