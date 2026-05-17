package com.sh4rp3r.lab5mobile.domain.model

data class Flight(
    val flightId: String,
    val departureAirportId: Int,
    val departureCode: String,
    val departureName: String,
    val arrivalAirportId: Int,
    val arrivalCode: String,
    val arrivalName: String,
    val isFavorite: Boolean
)
