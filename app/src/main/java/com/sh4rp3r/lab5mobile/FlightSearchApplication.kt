package com.sh4rp3r.lab5mobile

import android.app.Application
import com.sh4rp3r.lab5mobile.data.local.database.FlightSearchDatabase
import com.sh4rp3r.lab5mobile.data.preferences.SearchPreferencesDataSource
import com.sh4rp3r.lab5mobile.data.repository.DefaultFlightSearchRepository
import com.sh4rp3r.lab5mobile.domain.repository.FlightSearchRepository

class FlightSearchApplication : Application() {
    val repository: FlightSearchRepository by lazy {
        DefaultFlightSearchRepository(
            dao = FlightSearchDatabase.getDatabase(this).flightSearchDao(),
            preferencesDataSource = SearchPreferencesDataSource(this)
        )
    }
}
